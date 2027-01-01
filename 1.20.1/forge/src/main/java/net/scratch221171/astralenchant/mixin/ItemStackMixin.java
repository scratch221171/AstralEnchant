package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeItemStack;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.AlmightyHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.EngineeringHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverloadHandler;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.item.IEnchantmentKeeper;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IForgeItemStack {
    @Unique private static final String astralenchant$ENCHANTMENTS = "Enchantments";

    @Shadow
    public abstract ListTag getEnchantmentTags();

    @Shadow
    public abstract Item getItem();

    // 「IForgeItemStack.super」はMixinが正しく変換できないため、本来の処理と同じくアイテムのメソッドを直接呼ぶ
    @Override
    public int getEnchantmentLevel(Enchantment enchantment) {
        return OverloadHandler.modifyLevel(
                (ItemStack) (Object) this,
                enchantment,
                getItem().getEnchantmentLevel((ItemStack) (Object) this, enchantment));
    }

    @Override
    public Map<Enchantment, Integer> getAllEnchantments() {
        return OverloadHandler.modifyLevels(
                (ItemStack) (Object) this, getItem().getAllEnchantments((ItemStack) (Object) this));
    }

    @Override
    public boolean isBookEnchantable(ItemStack book) {
        if (AEUtil.getStoredEnchantmentLevel(AEEnchantments.AFFINITY, book) > 0
                || AffinityHandler.hasAffinity((ItemStack) (Object) this)) return true;
        return getItem().isBookEnchantable((ItemStack) (Object) this, book);
    }

    @WrapMethod(method = "enchant")
    private void astralenchant$onEnchant(Enchantment enchantment, int level, Operation<Void> original) {
        var enchantments = EnchantmentHelper.deserializeEnchantments(getEnchantmentTags());
        enchantments.put(enchantment, level);
        if (astralenchant$canSetEnchantments(enchantments)) original.call(enchantment, level);
    }

    @WrapMethod(method = "addTagElement")
    private void astralenchant$onEnchantmentsReplaced(String key, Tag tag, Operation<Void> original) {
        if (key.equals(astralenchant$ENCHANTMENTS)
                && tag instanceof ListTag list
                && !astralenchant$canSetEnchantments(EnchantmentHelper.deserializeEnchantments(list))) return;
        original.call(key, tag);
    }

    @WrapMethod(method = "removeTagKey")
    private void astralenchant$onEnchantmentsRemoved(String key, Operation<Void> original) {
        if (key.equals(astralenchant$ENCHANTMENTS)
                && !getEnchantmentTags().isEmpty()
                && !astralenchant$canSetEnchantments(Map.of())) return;
        original.call(key);
    }

    @Unique private boolean astralenchant$canSetEnchantments(Map<Enchantment, Integer> enchantments) {
        return !MinecraftForge.EVENT_BUS.post(new ItemSetEnchantmentEvent((ItemStack) (Object) this, enchantments));
    }

    @ModifyReturnValue(method = "is(Lnet/minecraft/tags/TagKey;)Z", at = @At("RETURN"))
    private boolean astralenchant$actAsWrench(boolean original, TagKey<Item> tag) {
        return original || EngineeringHandler.isWrench((ItemStack) (Object) this, tag);
    }

    @ModifyReturnValue(method = "isCorrectToolForDrops", at = @At("RETURN"))
    private boolean astralenchant$forceCorrectTool(boolean original, BlockState state) {
        return original || AlmightyHandler.isAlmightyCorrectTool((ItemStack) (Object) this, state);
    }

    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float astralenchant$virtualSpeed(float original, BlockState state) {
        var self = (ItemStack) (Object) this;
        // 普通のツールで既にティア本来の速度が出ているときや、エンチャントの無いアイテムでは、レベルを調べるまでもない
        // ティアの速度が1以下なのは、速度をティアではなく独自に決めているツール
        float tierSpeed =
                self.getItem() instanceof TieredItem tiered ? tiered.getTier().getSpeed() : 0;
        if (tierSpeed > 1.0F ? original >= tierSpeed : !self.isEnchanted()) return original;
        if (AlmightyHandler.isBrokenToolSpeed(original)) return original;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, self) <= 0) return original;
        return Math.max(original, AlmightyHandler.getVirtualDestroySpeed(self, state));
    }

    @WrapMethod(method = "mineBlock")
    private void astralenchant$useStoredEnergy(
            Level level, BlockState state, BlockPos pos, Player player, Operation<Void> original) {
        ElectrificationHandler.mineBlock(
                (ItemStack) (Object) this, level, state, pos, player, () -> original.call(level, state, pos, player));
    }

    @WrapMethod(method = "use")
    private InteractionResultHolder<ItemStack> astralenchant$powerAttack(
            Level level, Player player, InteractionHand hand, Operation<InteractionResultHolder<ItemStack>> original) {
        return ElectrificationHandler.use(
                (ItemStack) (Object) this, level, player, () -> original.call(level, player, hand));
    }

    @WrapMethod(method = "finishUsingItem")
    private ItemStack astralenchant$powerAttack(Level level, LivingEntity user, Operation<ItemStack> original) {
        return ElectrificationHandler.use((ItemStack) (Object) this, level, user, () -> original.call(level, user));
    }

    @WrapMethod(method = "releaseUsing")
    private void astralenchant$powerAttack(Level level, LivingEntity user, int timeLeft, Operation<Void> original) {
        ElectrificationHandler.use((ItemStack) (Object) this, level, user, () -> original.call(level, user, timeLeft));
    }

    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void astralenchant$refillEnergy(Level level, Entity entity, int slot, boolean isSelected, CallbackInfo ci) {
        ElectrificationHandler.refill((ItemStack) (Object) this, level);
    }

    /** 壊れないアイテムではすぐに処理が終わってしまうので、その前に電力を払わせる */
    @WrapMethod(method = "hurtAndBreak")
    private void astralenchant$useStoredEnergy(
            int damage, LivingEntity entity, Consumer<?> onBreak, Operation<Void> original) {
        if (entity.level().isClientSide) {
            original.call(damage, entity, onBreak);
            return;
        }
        try {
            original.call(
                    ElectrificationHandler.startWearing((ItemStack) (Object) this, damage, entity), entity, onBreak);
        } finally {
            ElectrificationHandler.stopWearing();
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int astralenchant$useStoredEnergy(int damage) {
        if (EffectiveSide.get().isClient()) return damage;
        return ElectrificationHandler.multiplyDirectWear((ItemStack) (Object) this, damage);
    }

    @WrapOperation(
            method = "hurtAndBreak",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void astralenchant$dropBooksOnBreak(
            ItemStack stack, int amount, Operation<Void> original, @Local(argsOnly = true) LivingEntity entity) {
        if (stack.getItem() instanceof IEnchantmentKeeper) {
            IEnchantmentKeeper.dropBookOnBreak(stack, entity);
        }
        original.call(stack, amount);
    }

    @WrapMethod(method = "hasFoil")
    private boolean astralenchant$overrideGlint(Operation<Boolean> original) {
        Boolean hasGlint = AEItemData.getGlint((ItemStack) (Object) this);
        return hasGlint != null ? hasGlint : original.call();
    }

    // 耐久力の計算が終わって、減る量が決まった直後
    @ModifyVariable(method = "hurt", at = @At("STORE"), ordinal = 0, argsOnly = true)
    private int astralenchant$consumeExtraDurability(int postUnbreakingDamage) {
        return OverMendingHandler.consumeExtraDurability((ItemStack) (Object) this, postUnbreakingDamage);
    }
}
