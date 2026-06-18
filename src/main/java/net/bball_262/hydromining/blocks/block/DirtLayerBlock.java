package net.bball_262.hydromining.blocks.block;

import net.bball_262.hydromining.Hydromining;
import net.bball_262.hydromining.blocks.ModBlocks;
import net.bball_262.hydromining.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DirtLayerBlock extends Block implements SimpleWaterloggedBlock {
    public static final IntegerProperty LAYERS;
    public static final BooleanProperty WATERLOGGED;
    public static final VoxelShape[] SHAPE_BY_LAYER;
    private int ticksToBrush = 0;

    public DirtLayerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(WATERLOGGED, false)
                .setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter reader, BlockPos pos) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        int i = (Integer)state.getValue(LAYERS);
        if (useContext.getItemInHand().is(this.asItem()) && i < 8) {
            return !useContext.replacingClickedOnBlock() || useContext.getClickedFace() == Direction.UP;
        } else {
            return i == 1;
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());

        if (blockState.getFluidState() != Fluids.EMPTY.defaultFluidState()) {
            blockState = blockState.trySetValue(WATERLOGGED, true);
        }

        if (blockState.is(this)) {
            BlockState newBlockState = blockState.setValue(LAYERS, Math.min(8, blockState.getValue(LAYERS) + 1));

            if (newBlockState.getValue(LAYERS) > 7) {
                return Blocks.DIRT.defaultBlockState();
            }

            return newBlockState;
        }

        return super.getStateForPlacement(context).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public void brush(BlockHitResult blockHitResult, Level level, BlockState blockState, ItemStack stack, LivingEntity entity) {
        if (!level.isClientSide) {
            this.ticksToBrush++;

            if (this.ticksToBrush >= 20) {
                this.ticksToBrush = 0;
                stack.hurtAndBreak(1, entity, entity.getEquipmentSlotForItem(stack));
                level.destroyBlock(blockHitResult.getBlockPos(), false);
                if (blockState.getValue(DirtLayerBlock.LAYERS) > 1) {
                    BlockState newBlockState = blockState.setValue(DirtLayerBlock.LAYERS,
                            Math.max((blockState.getValue(DirtLayerBlock.LAYERS) - 1), 1));
                    level.setBlock(blockHitResult.getBlockPos(), newBlockState, 3);
                }

                LootTable table = level.getServer()
                        .reloadableRegistries()
                        .getLootTable(
                                ResourceKey.create(
                                        Registries.LOOT_TABLE,
                                        ResourceLocation.fromNamespaceAndPath(
                                        Hydromining.MOD_ID,
                                        "blocks/dirt_pool"
                                )
                        ));

                LootParams params = new LootParams.Builder((ServerLevel) level)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockHitResult.getBlockPos()))
                        .create(LootContextParamSets.CHEST);

                List<ItemStack> loot = table.getRandomItems(params);

                for (ItemStack lootStack : loot) {
                    RandomSource random = RandomSource.create();

                    ItemEntity item = new ItemEntity(level,
                            blockHitResult.getBlockPos().getX() + 0.5F,
                            blockHitResult.getBlockPos().getY() + 0.5F,
                            blockHitResult.getBlockPos().getZ() + 0.5F,
                            lootStack,
                            Mth.randomBetween(random, -1, 1) * 0.1D,
                            Mth.randomBetween(random, -1, 1) * 0.1D,
                            Mth.randomBetween(random, -1, 1) * 0.1D);

                    level.addFreshEntity(item);
                }
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide) {
            if (!movedByPiston) {
                RandomSource source = RandomSource.create();

                int layers = state.getValue(LAYERS);
                ItemStack stack = new ItemStack(ModBlocks.DIRT_LAYER, layers);
                ItemEntity entity = new ItemEntity(level, pos.getX() +.5F, pos.getY() + .5F, pos.getZ() +.5F,
                        stack,
                        source.nextIntBetweenInclusive(-1, 1) * 0.1F,
                        0.5F,
                        source.nextIntBetweenInclusive(-1, 1) * 0.1F);

                level.addFreshEntity(entity);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    static {
        LAYERS = BlockStateProperties.LAYERS;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_BY_LAYER = new VoxelShape[]{Shapes.empty(), Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 0, 0, 16, 10, 16), Block.box(0, 0, 0, 16, 12, 16), Block.box(0, 0, 0, 16, 14, 16), Block.box(0, 0, 0, 16, 16, 16)};
    }
}