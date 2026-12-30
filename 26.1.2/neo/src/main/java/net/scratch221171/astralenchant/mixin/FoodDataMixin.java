package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @Unique private static final String astralenchant$STORED_FOOD = "astralenchant:stored_food_level";

    @Unique private static final String astralenchant$STORED_SATURATION = "astralenchant:stored_saturation_level";

    @Unique private static final String astralenchant$LAST_CAP = "astralenchant:last_food_level_cap";

    @Unique private Player astralenchant$player;

    @Unique private int astralenchant$storedFood;

    @Unique private float astralenchant$storedSaturation;

    @Unique private int astralenchant$lastCap = 20;

    @Unique private boolean astralenchant$capApplied;

    @Override
    public void astralenchant$setPlayer(Player player) {
        this.astralenchant$player = player;
    }

    @Override
    public Optional<Player> astralenchant$getPlayer() {
        return Optional.ofNullable(this.astralenchant$player);
    }

    /** 上限が下がって入りきらなくなった分を預かり、上限が上がったときに、上がった分だけ戻す */
    @Override
    public void astralenchant$update() {
        int cap = astralenchant$applyCapMultiplier(20);
        int raised = cap - this.astralenchant$lastCap;
        if (raised == 0 && this.foodLevel <= cap) return;

        this.astralenchant$lastCap = cap;
        int food = this.foodLevel;
        float saturation = this.saturationLevel;
        if (raised > 0) {
            food += Math.min(this.astralenchant$storedFood, Math.min(raised, Math.max(cap - food, 0)));
            saturation +=
                    Math.min(this.astralenchant$storedSaturation, Math.min(raised, Math.max(food - saturation, 0)));
        }
        food = Math.min(food, cap);
        saturation = Math.min(saturation, food);

        // クライアントはサーバーから届いた値を表示するだけ
        if (this.astralenchant$player != null
                && !this.astralenchant$player.level().isClientSide()) {
            this.astralenchant$storedFood += this.foodLevel - food;
            this.astralenchant$storedSaturation += this.saturationLevel - saturation;
        }
        this.foodLevel = food;
        this.saturationLevel = saturation;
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

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void astralenchant$saveStoredFood(ValueOutput tag, CallbackInfo ci) {
        if (this.astralenchant$storedFood <= 0 && this.astralenchant$storedSaturation <= 0) return;
        tag.putInt(astralenchant$STORED_FOOD, this.astralenchant$storedFood);
        tag.putFloat(astralenchant$STORED_SATURATION, this.astralenchant$storedSaturation);
        tag.putInt(astralenchant$LAST_CAP, this.astralenchant$lastCap);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void astralenchant$loadStoredFood(ValueInput tag, CallbackInfo ci) {
        this.astralenchant$storedFood = tag.getIntOr(astralenchant$STORED_FOOD, 0);
        this.astralenchant$storedSaturation = tag.getFloatOr(astralenchant$STORED_SATURATION, 0);
        this.astralenchant$lastCap = Math.max(20, tag.getIntOr(astralenchant$LAST_CAP, 20));
    }

    @Unique private int astralenchant$applyCapMultiplier(int cap) {
        if (this.astralenchant$player == null) return cap;
        return (int) (cap * this.astralenchant$player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER));
    }
}
