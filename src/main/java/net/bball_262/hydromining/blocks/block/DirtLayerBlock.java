package net.bball_262.hydromining.blocks.block;

import net.bball_262.hydromining.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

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

        if (blockState.getFluidState() != Fluids.EMPTY.defaultFluidState()) {
            blockState = blockState.trySetValue(WATERLOGGED, true);
        }

        if (blockState.is(this)) {
            BlockState newBlockState = blockState.setValue(LAYERS, Math.min(8, blockState.getValue(LAYERS) + 1));

            if (newBlockState.getValue(LAYERS) > 5) {
                newBlockState = newBlockState.setValue(WATERLOGGED, false);
            }

            if (newBlockState.getValue(LAYERS) > 7) {
                return Blocks.DIRT.defaultBlockState();
            }

            return newBlockState;
        }

        return super.getStateForPlacement(context);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public void brush(BlockHitResult blockHitResult, Level level, BlockState blockState) {
        if (!level.isClientSide) {
            this.ticksToBrush++;

            if (this.ticksToBrush >= 20) {
                this.ticksToBrush = 0;
                level.destroyBlock(blockHitResult.getBlockPos(), false);
                if (blockState.getValue(DirtLayerBlock.LAYERS) > 1) {
                    BlockState newBlockState = blockState.setValue(DirtLayerBlock.LAYERS,
                            Math.max((blockState.getValue(DirtLayerBlock.LAYERS) - 1), 1));
                    level.setBlock(blockHitResult.getBlockPos(), newBlockState, 3);
                }
            }
        }
    }

    static {
        LAYERS = BlockStateProperties.LAYERS;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_BY_LAYER = new VoxelShape[]{Shapes.empty(), Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 0, 0, 16, 10, 16), Block.box(0, 0, 0, 16, 12, 16), Block.box(0, 0, 0, 16, 14, 16), Block.box(0, 0, 0, 16, 16, 16)};
    }
}