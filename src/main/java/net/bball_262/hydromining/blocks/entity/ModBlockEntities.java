package net.bball_262.hydromining.blocks.entity;

import net.bball_262.hydromining.Hydromining;
import net.bball_262.hydromining.blocks.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, Hydromining.MOD_ID);
    public static final Supplier<BlockEntityType<SieveBlockEntity>> SIEVE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("sieve_block_entity", () -> BlockEntityType.Builder.of(
                    SieveBlockEntity::new, ModBlocks.SIEVE.get()).build(null));
}
