package net.scratch221171.astralenchant.common.item;

import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.recipe.handler.TransformRecipeHandler;
import org.jetbrains.annotations.Nullable;

public class LavaproofArcaneQuartzItem extends AEItem {
    public LavaproofArcaneQuartzItem(Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(properties, descKey, style);
    }

    // ドロップしている間、毎tick呼ばれる
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        TransformRecipeHandler.handle(entity);
        return super.onEntityItemUpdate(stack, entity);
    }
}
