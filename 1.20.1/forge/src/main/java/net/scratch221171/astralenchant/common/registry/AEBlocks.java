package net.scratch221171.astralenchant.common.registry;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.block.EnchantersWorkbenchBlock;

public class AEBlocks {
    public static final DeferredRegister<Block> REGISTER =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MODID);
    public static final RegistryObject<Block> ARCANIUM_BLOCK = registerBlock(
            ID.ARCANIUM_BLOCK,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));
    public static final RegistryObject<EnchantersWorkbenchBlock> ENCHANTERS_WORKBENCH = registerBlock(
            ID.ENCHANTERS_WORKBENCH,
            () -> new EnchantersWorkbenchBlock(BlockBehaviour.Properties.copy(Blocks.ENCHANTING_TABLE)));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier) {
        var holder = REGISTER.register(name, supplier);
        AEItems.REGISTER.register(name, () -> new BlockItem(holder.get(), new Item.Properties()));
        return holder;
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
