package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.scratch221171.astralenchant.common.enchantment.handler.AlmightyHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.EngineeringHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.EssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.item.IEnchantmentKeeper;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void astralenchant$onEnchantmentsRemoved(DataComponentType<?> type, CallbackInfoReturnable<Object> cir) {
        if (type != DataComponents.ENCHANTMENTS) return;

        var self = (ItemStack) (Object) this;
        if (self.getTagEnchantments().isEmpty()) return;
        if (NeoForge.EVENT_BUS
                .post(new ItemSetEnchantmentEvent(self, ItemEnchantments.EMPTY))
                .isCanceled()) {
            cir.setReturnValue(null);
        }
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

    @Override
    public boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        ItemStack self = (ItemStack) (Object) this;
        if (enchantment.is(AEEnchantments.AFFINITY) || AEUtil.getEnchantmentLevel(AEEnchantments.AFFINITY, self) > 0)
            return true;
        return IItemStackExtension.super.supportsEnchantment(enchantment)
                || enchantment.is(AEEnchantments.ELECTRIFICATION) && ElectrificationHandler.isElectricGear(self);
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
    @WrapMethod(
            method =
                    "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V")
    private void astralenchant$useStoredEnergy(
            int damage,
            ServerLevel level,
            @Nullable LivingEntity entity,
            Consumer<Item> onBreak,
            Operation<Void> original) {
        try {
            original.call(
                    ElectrificationHandler.startWearing((ItemStack) (Object) this, damage, entity),
                    level,
                    entity,
                    onBreak);
        } finally {
            ElectrificationHandler.stopWearing();
        }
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
        if (stack.getItem() instanceof IEnchantmentKeeper) {
            IEnchantmentKeeper.dropBookOnBreak(stack, entity);
        }

        original.call(stack, amount);
    }
}
