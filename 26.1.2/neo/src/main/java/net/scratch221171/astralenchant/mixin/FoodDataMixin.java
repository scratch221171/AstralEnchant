package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.util.IFoodDataExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements IFoodDataExtension {

    @Shadow
    private void add(int foodLevel, float saturationLevel) {
        throw new AssertionError();
    }

    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @Unique private Player astralenchant$player;

    /** addの上限値の差し替えが実際に働いたかどうか */
    @Unique private boolean astralenchant$capApplied;

    @Override
    public void astralenchant$setPlayer(Player player) {
        this.astralenchant$player = player;
    }

    @Override
    public Optional<Player> astralenchant$getPlayer() {
        return Optional.ofNullable(this.astralenchant$player);
    }

    @Override
    public void astralenchant$update() {
        add(0, 0);
    }

    // エンドから帰還するとFoodDataが新しいServerPlayerへそのまま引き継がれるため、所有者を更新し続ける
    @Inject(method = "tick", at = @At("HEAD"))
    private void astralenchant$updateOwner(ServerPlayer player, CallbackInfo ci) {
        this.astralenchant$player = player;
    }

    /**
     * 他modがaddを丸ごと置き換えていると、下の上限値の差し替えが効かず、満腹度が20で止まる(Saturation+など)。
     * その場合は、引き上げた分だけ満腹度を低く見せてもう一度計算させ、終わってから元に戻す。
     */
    @WrapMethod(method = "add(IF)V")
    private void astralenchant$keepRaisedCap(int foodLevel, float saturationLevel, Operation<Void> original) {
        int cap = astralenchant$applyCapMultiplier(20);
        int oldFood = this.foodLevel;
        float oldSaturation = this.saturationLevel;
        this.astralenchant$capApplied = false;
        original.call(foodLevel, saturationLevel);
        if (cap == 20 || this.astralenchant$capApplied) return;

        this.foodLevel = oldFood - (cap - 20);
        this.saturationLevel = oldSaturation;
        original.call(foodLevel, saturationLevel);
        this.foodLevel = Mth.clamp(oldFood + foodLevel, 0, cap);
        this.saturationLevel =
                Math.max(this.saturationLevel, Math.min(oldSaturation + saturationLevel, (float) this.foodLevel));
    }

    // 他modが同じ箇所を変更していても共存できるように、上限値だけを差し替える
    @ModifyArg(
            method = "add(IF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"),
            index = 2)
    private int astralenchant$modifyFoodCap(int max) {
        this.astralenchant$capApplied = true;
        return astralenchant$applyCapMultiplier(max);
    }

    @ModifyExpressionValue(method = "needsFood", at = @At(value = "CONSTANT", args = "intValue=20"))
    private int astralenchant$modifyFoodLimit(int original) {
        return astralenchant$applyCapMultiplier(original);
    }

    @Unique private int astralenchant$applyCapMultiplier(int cap) {
        if (this.astralenchant$player == null) return cap;
        return (int) (cap * this.astralenchant$player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER));
    }
}
