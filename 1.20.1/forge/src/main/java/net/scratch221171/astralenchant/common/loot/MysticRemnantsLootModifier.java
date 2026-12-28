package net.scratch221171.astralenchant.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jetbrains.annotations.NotNull;

/**
 * 神秘の残滓が付いた武器で倒したとき、(レベル×chancePerLevel)の確率で、別のルートテーブルの中身を追加する。
 * 設定で無効になっているときはレベルが0になるので、何も起こらない。
 */
public class MysticRemnantsLootModifier extends LootModifier {
    public static final Codec<MysticRemnantsLootModifier> CODEC = RecordCodecBuilder.create(inst -> codecStart(inst)
            .and(inst.group(
                    ResourceLocation.CODEC.fieldOf("table").forGetter(m -> m.table),
                    Codec.FLOAT.fieldOf("chance_per_level").forGetter(m -> m.chancePerLevel)))
            .apply(inst, MysticRemnantsLootModifier::new));

    private final ResourceLocation table;
    private final float chancePerLevel;

    public MysticRemnantsLootModifier(LootItemCondition[] conditions, ResourceLocation table, float chancePerLevel) {
        super(conditions);
        this.table = table;
        this.chancePerLevel = chancePerLevel;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(
            ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.KILLER_ENTITY) instanceof LivingEntity killer))
            return generatedLoot;
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.MYSTIC_REMNANTS, killer);
        if (level <= 0 || context.getRandom().nextFloat() >= level * chancePerLevel) return generatedLoot;
        // getRandomItemsと違い、追加した中身にはこの処理が適用されない(無限に繰り返さない)
        context.getResolver()
                .getLootTable(table)
                .getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add));
        return generatedLoot;
    }
}
