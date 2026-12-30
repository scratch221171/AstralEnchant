package net.scratch221171.astralenchant.datagen.model;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.registry.AEItems;

public class AEItemModelProvider extends ItemModelProvider {
    public AEItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Constants.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        AEItems.REGISTER.getEntries().forEach(entry -> {
            if (entry.get() == AEItems.FAMILIAR_SPAWN_EGG.get()) return;
            if (entry.get() instanceof TieredItem) handheldItem(entry.get());
            else if (!(entry.get() instanceof BlockItem)) basicItem(entry.get());
        });
        withExistingParent(ID.FAMILIAR_SPAWN_EGG, mcLoc("item/template_spawn_egg"));
        mirrorInLeftHand(basicItem(AEItems.ENDER_HAND.get()));
    }

    private void handheldItem(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        singleTexture(name, mcLoc("item/handheld"), "layer0", modLoc("item/" + name));
    }

    // 平らなアイテムは、裏返すと左右が反転して見える。位置と大きさは、右手に持ったとき(minecraft:item/generated)と同じ
    private static void mirrorInLeftHand(ItemModelBuilder model) {
        model.transforms()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, 90, -25)
                .translation(1.13f, 3.2f, 1.13f)
                .scale(0.68f)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(0, 180, 0)
                .translation(0, 3, 1)
                .scale(0.55f)
                .end();
    }
}
