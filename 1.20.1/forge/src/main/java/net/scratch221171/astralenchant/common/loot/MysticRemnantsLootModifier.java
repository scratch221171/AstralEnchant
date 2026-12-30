package net.scratch221171.astralenchant.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.ref.WeakReference;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jetbrains.annotations.NotNull;

public class MysticRemnantsLootModifier extends LootModifier {
    public static final Codec<MysticRemnantsLootModifier> CODEC = RecordCodecBuilder.create(inst -> codecStart(inst)
            .and(inst.group(
                    ResourceLocation.CODEC.fieldOf("table").forGetter(m -> m.table),
                    Codec.FLOAT.fieldOf("chance_per_level").forGetter(m -> m.chancePerLevel),
                    Codec.FLOAT.optionalFieldOf("chance_when_disabled", 0F).forGetter(m -> m.chanceWhenDisabled)))
            .apply(inst, MysticRemnantsLootModifier::new));

    private final ResourceLocation table;
    private final float chancePerLevel;
    private final float chanceWhenDisabled;
    /** 自分の中身を足すときに、元の戦利品表への処理をもう一度呼ぶmodがあるので、同じ抽選では1度だけにする */
    private WeakReference<LootContext> lastRoll = new WeakReference<>(null);

    public MysticRemnantsLootModifier(
            LootItemCondition[] conditions, ResourceLocation table, float chancePerLevel, float chanceWhenDisabled) {
        super(conditions);
        this.table = table;
        this.chancePerLevel = chancePerLevel;
        this.chanceWhenDisabled = chanceWhenDisabled;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(
            ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (lastRoll.refersTo(context)) return generatedLoot;
        lastRoll = new WeakReference<>(context);
        float chance = getChance(context);
        if (chance <= 0 || context.getRandom().nextFloat() >= chance) return generatedLoot;
        // getRandomItemsと違い、追加した中身にはこの処理が適用されない(無限に繰り返さない)
        context.getResolver()
                .getLootTable(table)
                .getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add));
        return generatedLoot;
    }

    private float getChance(LootContext context) {
        if (!EnchantmentToggles.isEnabled(AEEnchantments.MYSTIC_REMNANTS)) {
            return context.hasParam(LootContextParams.LAST_DAMAGE_PLAYER) ? chanceWhenDisabled : 0;
        }
        return context.getParamOrNull(LootContextParams.KILLER_ENTITY) instanceof LivingEntity killer
                ? AEUtil.getEnchantmentLevel(AEEnchantments.MYSTIC_REMNANTS, killer) * chancePerLevel
                : 0;
    }
}
