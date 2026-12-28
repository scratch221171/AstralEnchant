package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Optional;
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
    public abstract void eat(int foodLevelModifier, float saturationLevelModifier);

    @Unique private Player astralenchant$player;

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
        if (this.foodLevel > astralenchant$applyCapMultiplier(20)) eat(0, 0);
    }

    // エンドから帰還するとFoodDataが新しいServerPlayerへそのまま引き継がれるため、所有者を更新し続ける。
    // 装備を外すなどして上限が下がったときに、はみ出た満腹度を切り捨てるのもここで行う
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

    @Unique private int astralenchant$applyCapMultiplier(int cap) {
        if (this.astralenchant$player == null) return cap;
        return (int) (cap * this.astralenchant$player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER.get()));
    }
}
