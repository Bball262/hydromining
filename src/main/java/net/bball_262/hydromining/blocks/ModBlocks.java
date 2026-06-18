package net.bball_262.hydromining.blocks;

import net.bball_262.hydromining.Hydromining;
import net.bball_262.hydromining.blocks.block.DirtLayerBlock;
import net.bball_262.hydromining.blocks.block.SieveBlock;
import net.bball_262.hydromining.items.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Hydromining.MOD_ID);
    public static final DeferredBlock<Block> DIRT_LAYER = registerBlock("dirt_layer",
            () -> new DirtLayerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final DeferredBlock<Block> SIEVE = registerBlock("sieve",
            () -> new SieveBlock(BlockBehaviour.Properties.of().strength(1F)
                    .sound(SoundType.BAMBOO).mapColor(MapColor.STONE).noOcclusion().requiresCorrectToolForDrops()));

    public static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }
}