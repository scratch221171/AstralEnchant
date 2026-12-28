package net.scratch221171.astralenchant.compat.appleskin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import squeek.appleskin.helpers.FoodHelper;

public final class FoodPrediction {
    private FoodPrediction() {}

    public record Result(int nutritionGain, float saturationGain) {}

    @Nullable public static Result queryHeldFood(Player player) {
        var result = query(player.getMainHandItem(), player);
        return result != null ? result : query(player.getOffhandItem(), player);
    }

    @Nullable private static Result query(ItemStack stack, Player player) {
        if (!FoodHelper.isFood(stack, player)) return null;
        var values = FoodHelper.getModifiedFoodValues(stack, player);
        return new Result(values.hunger, values.getSaturationIncrement());
    }
}
