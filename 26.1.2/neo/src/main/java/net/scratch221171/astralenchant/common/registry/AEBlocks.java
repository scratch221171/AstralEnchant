package net.scratch221171.astralenchant.common.registry;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.block.EnchantersWorkbenchBlock;

public class AEBlocks {
    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(Constants.MODID);

    public static final DeferredBlock<Block> ARCANIUM_BLOCK =
            registerSimpleBlock(ID.ARCANIUM_BLOCK, p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL));

    public static final DeferredBlock<EnchantersWorkbenchBlock> ENCHANTERS_WORKBENCH = registerBlock(
            ID.ENCHANTERS_WORKBENCH,
            EnchantersWorkbenchBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE));

    private static DeferredBlock<Block> registerSimpleBlock(
            String name, UnaryOperator<BlockBehaviour.Properties> props) {
        var holder = REGISTER.registerSimpleBlock(name, props);
        AEItems.REGISTER.registerSimpleBlockItem(holder);
        return holder;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(
            String name, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> props) {
        var holder = REGISTER.registerBlock(name, factory, props);
        AEItems.REGISTER.registerSimpleBlockItem(holder);
        return holder;
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
