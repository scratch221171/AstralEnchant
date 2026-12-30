package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemCooldowns;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IPlayerAccessor;
import net.scratch221171.astralenchant.common.util.IPlayerExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements IPlayerExtension {

    @Shadow
    protected int enchantmentSeed;

    @Shadow
    public abstract ItemCooldowns getCooldowns();

    @Shadow
    public abstract FoodData getFoodData();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void astralenchant$init(CallbackInfo ci) {
        var self = (Player) (Object) this;
        ((IPlayerAccessor) this.getCooldowns()).astralenchant$setPlayer(self);
        ((IPlayerAccessor) this.getFoodData()).astralenchant$setPlayer(self);
    }

    /** 狭い所で匍匐になるのを防ぐ */
    @ModifyReturnValue(method = "canPlayerFitWithinBlocksAndEntitiesWhen", at = @At("RETURN"))
    private boolean astralenchant$ignoreBlocks(boolean fits) {
        var self = (Player) (Object) this;
        return fits || self.noPhysics && AEUtil.isEquippedWith(AEEnchantments.CURSE_OF_INTANGIBILITY, self);
    }

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int astralenchant$applyOverMending(int value) {
        return OverMendingHandler.repairDuringPickup((Player) (Object) this, value);
    }

    @Override
    public void astralenchant$setEnchantmentSeed(int seed) {
        this.enchantmentSeed = seed;
    }
}
