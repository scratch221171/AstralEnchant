package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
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
    private void astralenchant$updateOwner(Player player, CallbackInfo ci) {
        this.astralenchant$player = player;
        astralenchant$update();
    }

    // 他modが同じ箇所を変更していても共存できるように、上限値だけを差し替える
    @ModifyArg(
            method = "eat(IF)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", remap = false),
            index = 1)
    private int astralenchant$modifyFoodCap(int max) {
        return astralenchant$applyCapMultiplier(max);
    }

    @ModifyExpressionValue(method = "needsFood", at = @At(value = "CONSTANT", args = "intValue=20"))
    private int astralenchant$modifyFoodLimit(int original) {
        return astralenchant$applyCapMultiplier(original);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void astralenchant$saveStoredFood(CompoundTag tag, CallbackInfo ci) {
        if (this.astralenchant$storedFood <= 0 && this.astralenchant$storedSaturation <= 0) return;
        tag.putInt(astralenchant$STORED_FOOD, this.astralenchant$storedFood);
        tag.putFloat(astralenchant$STORED_SATURATION, this.astralenchant$storedSaturation);
        tag.putInt(astralenchant$LAST_CAP, this.astralenchant$lastCap);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void astralenchant$loadStoredFood(CompoundTag tag, CallbackInfo ci) {
        this.astralenchant$storedFood = tag.getInt(astralenchant$STORED_FOOD);
        this.astralenchant$storedSaturation = tag.getFloat(astralenchant$STORED_SATURATION);
        this.astralenchant$lastCap = Math.max(20, tag.getInt(astralenchant$LAST_CAP));
    }

    @Unique private int astralenchant$applyCapMultiplier(int cap) {
        if (this.astralenchant$player == null) return cap;
        return (int) (cap * this.astralenchant$player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER.get()));
    }
}
