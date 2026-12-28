package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.scratch221171.astralenchant.common.enchantment.handler.AlmightyHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.EssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.item.AEArmorItem;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {

    // 実際のステータス計算に関わる方
    @ModifyVariable(
            method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V",
            at = @At("HEAD"),
            argsOnly = true)
    private BiConsumer<Holder<Attribute>, AttributeModifier> astralenchant$wrap(
            BiConsumer<Holder<Attribute>, AttributeModifier> original, EquipmentSlot slot) {
        return EssenceOfEnchantmentHandler.wrapConsumer((ItemStack) (Object) this, original, slot.getSerializedName());
    }

    // Tooltipなど、見た目だけ
    @ModifyVariable(
            method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            at = @At("HEAD"),
            argsOnly = true)
    private BiConsumer<Holder<Attribute>, AttributeModifier> astralenchant$wrap(
            BiConsumer<Holder<Attribute>, AttributeModifier> original, EquipmentSlotGroup slotGroup) {
        return EssenceOfEnchantmentHandler.wrapConsumer(
                (ItemStack) (Object) this, original, slotGroup.getSerializedName());
    }

    // setは耐久値の変更などでも頻繁に呼ばれるので、余計なオブジェクトを作らずに値だけを差し替える
    @SuppressWarnings("unchecked")
    @ModifyVariable(
            method = "set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;",
            at = @At("HEAD"),
            argsOnly = true)
    private <T> T astralenchant$onEnchanted(T value, DataComponentType<? super T> type) {
        if (type != DataComponents.ENCHANTMENTS || !(value instanceof ItemEnchantments enchantments)) return value;

        var self = (ItemStack) (Object) this;
        var event = new ItemSetEnchantmentEvent(self, enchantments);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            // 今の値をそのまま書き直す = 何も変わらない
            return (T) self.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        return (T) event.getEnchantments();
    }

    // コンポーネントごと消す方法でも、setと同じ条件でエンチャントを守る
    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void astralenchant$onEnchantmentsRemoved(DataComponentType<?> type, CallbackInfoReturnable<Object> cir) {
        if (type != DataComponents.ENCHANTMENTS) return;

        var self = (ItemStack) (Object) this;
        if (self.getTagEnchantments().isEmpty()) return;
        if (NeoForge.EVENT_BUS
                .post(new ItemSetEnchantmentEvent(self, ItemEnchantments.EMPTY))
                .isCanceled()) {
            cir.setReturnValue(null); // 何も取り除けなかった
        }
    }

    @ModifyReturnValue(method = "isCorrectToolForDrops", at = @At("RETURN"))
    private boolean astralenchant$forceCorrectTool(boolean original, BlockState state) {
        return original || AlmightyHandler.isAlmightyCorrectTool((ItemStack) (Object) this, state);
    }

    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float astralenchant$virtualSpeed(float original, BlockState state) {
        var self = (ItemStack) (Object) this;
        if (!(self.getItem() instanceof TieredItem tiered)) return original;

        var tier = tiered.getTier();
        // Almightyで出せる速度は最大でもティア本来の速度なので、既に出ているならエンチャントを調べるまでもない
        if (original >= Math.max(tier.getSpeed(), 1.0F)) return original;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, self) <= 0) return original;
        return Math.max(original, AlmightyHandler.getVirtualDestroySpeed(tier, state));
    }

    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        ItemStack self = (ItemStack) (Object) this;
        if (enchantment.is(AEEnchantments.AFFINITY) || AEUtil.getEnchantmentLevel(AEEnchantments.AFFINITY, self) > 0)
            return true;
        return IItemStackExtension.super.supportsEnchantment(enchantment);
    }

    @Override
    public boolean isBookEnchantable(@NonNull ItemStack book) {
        ItemStack self = (ItemStack) (Object) this;
        if (AEUtil.getEnchantmentLevel(
                                AEEnchantments.AFFINITY,
                                book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY))
                        > 0
                || AEUtil.getEnchantmentLevel(AEEnchantments.AFFINITY, self) > 0) return true;

        return IItemStackExtension.super.isBookEnchantable(book);
    }

    @WrapOperation(
            method =
                    "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void astralenchant$dropBooksOnBreak(
            ItemStack stack,
            int amount,
            Operation<Void> original,
            @Local(argsOnly = true) @Nullable LivingEntity entity) {
        if (stack.getItem() instanceof AEArmorItem) {
            AEArmorItem.dropBookOnBreak(stack, entity);
        }

        original.call(stack, amount);
    }

    @ModifyExpressionValue(
            method =
                    "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;processDurabilityChange(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"))
    private int astralenchant$consumeExtraDurability(int postUnbreakingDamage) {
        return OverMendingHandler.consumeExtraDurability((ItemStack) (Object) this, postUnbreakingDamage);
    }
}
