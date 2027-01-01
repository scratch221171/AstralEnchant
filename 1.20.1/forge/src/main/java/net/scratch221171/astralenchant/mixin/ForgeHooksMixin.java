package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.Function;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.scratch221171.astralenchant.common.enchantment.handler.LastStandHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ReprisalHandler;
import net.scratch221171.astralenchant.common.recipe.handler.GrindstoneShardHandler;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
public class ForgeHooksMixin {
    // 倒れたときに持ち物を預かるmod(The Twilight Forestなど)はイベントの最優先で防具を取り除くので、その前に復活させる
    @Inject(method = "onLivingDeath", at = @At("HEAD"), cancellable = true)
    private static void astralenchant$revivePlayer(
            LivingEntity entity, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (LastStandHandler.revivePlayer(entity, source)) {
            cir.setReturnValue(true);
        } else {
            ReprisalHandler.giveBackWeapon(entity);
        }
    }

    // GrindstoneEvent.OnTakeItemからは、砥石の場所が分からない
    @WrapMethod(method = "onGrindstoneTake")
    private static boolean astralenchant$dropShards(
            Container inputSlots,
            ContainerLevelAccess access,
            Function<Level, Integer> xpFunction,
            Operation<Boolean> original) {
        ItemStack top = inputSlots.getItem(0);
        ItemStack bottom = inputSlots.getItem(1);
        int count = GrindstoneShardHandler.countShards(top, bottom);
        boolean isHandled = original.call(inputSlots, access, xpFunction);

        boolean isCancelled = inputSlots.getItem(0) == top && inputSlots.getItem(1) == bottom;
        if (count > 0 && !isCancelled) {
            access.execute((level, pos) -> Containers.dropItemStack(
                    level,
                    pos.getX(),
                    pos.getY() + 1,
                    pos.getZ(),
                    new ItemStack(AEItems.ENCHANTMENT_SHARD.get(), count)));
        }
        return isHandled;
    }
}
