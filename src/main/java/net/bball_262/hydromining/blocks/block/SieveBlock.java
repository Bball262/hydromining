package net.bball_262.hydromining.blocks.block;

import com.mojang.serialization.MapCodec;
import net.bball_262.hydromining.Hydromining;
import net.bball_262.hydromining.blocks.entity.SieveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SieveBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE_FS = Block.box(6.5, 0, 0, 9.5, 16, 16);
    public static final VoxelShape SHAPE_RL = Block.box(0, 0, 6.5, 16, 16, 9.5);
    public static final MapCodec<SieveBlock> CODEC = simpleCodec(SieveBlock::new);
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty UP_L = BooleanProperty.create("up_l");
    public static final BooleanProperty UP_R = BooleanProperty.create("up_r");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty DOWN_L = BooleanProperty.create("down_l");
    public static final BooleanProperty DOWN_R = BooleanProperty.create("down_r");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public SieveBlock(Properties properties) {
        super(properties.randomTicks());
        this.registerDefaultState(this.defaultBlockState()
                .setValue(UP, false)
                .setValue(UP_L, false)
                .setValue(UP_R, false)
                .setValue(LEFT, false)
                .setValue(RIGHT, false)
                .setValue(DOWN, false)
                .setValue(DOWN_L, false)
                .setValue(DOWN_R, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(FACING) == Direction.NORTH || state.getValue(FACING) ==  Direction.SOUTH) {
            return SHAPE_RL;
        } else {
            return SHAPE_FS;
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new SieveBlockEntity(blockPos, blockState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, UP_L, UP_R, LEFT, RIGHT, DOWN, DOWN_L, DOWN_R, FACING, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());

        BlockState state = checkAround(facing, null, context.getClickedPos(), context.getLevel());
        return state.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    private BlockState checkAround(Direction facing, @Nullable BlockState state, BlockPos pos, LevelAccessor level) {
        state = state != null ? state.setValue(FACING, facing) : this.defaultBlockState().setValue(FACING, facing);

        if (facing.equals(Direction.NORTH)) {
            BlockPos up = pos.above();
            BlockPos down = pos.below();
            BlockPos east = pos.east();
            BlockPos west = pos.west();

            BlockPos up_l = up.west();
            BlockPos up_r = up.east();
            BlockPos down_l = down.east();
            BlockPos down_r = down.west();

            state = checkAround(state, level, facing, up, down, east, west, up_l, up_r, down_l, down_r);
        } else if (facing.equals(Direction.EAST)) {
            BlockPos up = pos.above();
            BlockPos down = pos.below();
            BlockPos east = pos.south();
            BlockPos west = pos.north();

            BlockPos up_l = up.north();
            BlockPos up_r = up.south();
            BlockPos down_l = down.south();
            BlockPos down_r = down.north();

            state = checkAround(state, level, facing, up, down, east, west, up_l, up_r, down_l, down_r);
        } else if (facing.equals(Direction.SOUTH)) {
            BlockPos up = pos.above();
            BlockPos down = pos.below();
            BlockPos east = pos.west();
            BlockPos west = pos.east();

            BlockPos up_l = up.east();
            BlockPos up_r = up.west();
            BlockPos down_l = down.west();
            BlockPos down_r = down.east();

            state = checkAround(state, level, facing, up, down, east, west, up_l, up_r, down_l, down_r);
        } else if (facing.equals(Direction.WEST)) {
            BlockPos up = pos.above();
            BlockPos down = pos.below();
            BlockPos east = pos.north();
            BlockPos west = pos.south();

            BlockPos up_l = up.south();
            BlockPos up_r = up.north();
            BlockPos down_l = down.north();
            BlockPos down_r = down.south();

            state = checkAround(state, level, facing, up, down, east, west, up_l, up_r, down_l, down_r);
        }

        return state;
    }

    private BlockState checkAround(BlockState state, LevelAccessor level, Direction facing, BlockPos up, BlockPos down, BlockPos east, BlockPos west, BlockPos up_l, BlockPos up_r, BlockPos down_l, BlockPos down_r) {
        if (connectsTo(level.getBlockState(up), facing)) {
            state = state.setValue(UP, true);
        } else {
            state = state.setValue(UP, false);
        }
        if (connectsTo(level.getBlockState(down), facing)) {
            state = state.setValue(DOWN, true);
        } else {
            state = state.setValue(DOWN, false);
        }
        if (connectsTo(level.getBlockState(east), facing)) {
            state = state.setValue(RIGHT, true);
        } else {
            state = state.setValue(RIGHT, false);
        }
        if (connectsTo(level.getBlockState(west), facing)) {
            state = state.setValue(LEFT, true);
        } else {
            state = state.setValue(LEFT, false);
        }

        if (connectsTo(level.getBlockState(up_l), facing) && state.getValue(UP) && state.getValue(LEFT)) {
            state = state.setValue(UP_L, true);
        } else {
            state = state.setValue(UP_L, false);
        }
        if (connectsTo(level.getBlockState(up_r), facing) && state.getValue(UP) && state.getValue(RIGHT)) {
            state = state.setValue(UP_R, true);
        } else {
            state = state.setValue(UP_R, false);
        }
        if (connectsTo(level.getBlockState(down_l), facing) && state.getValue(DOWN) && state.getValue(RIGHT)) {
            state = state.setValue(DOWN_L, true);
        } else {
            state = state.setValue(DOWN_L, false);
        }
        if (connectsTo(level.getBlockState(down_r), facing) && state.getValue(DOWN) && state.getValue(LEFT)) {
            state = state.setValue(DOWN_R, true);
        } else {
            state = state.setValue(DOWN_R, false);
        }

        return state;
    }

    private boolean connectsTo(BlockState state, Direction direction) {
        boolean isBlock = state.is(this.asBlock());
        if (isBlock) {
            boolean facing = state.getValue(FACING).equals(direction);
            boolean facingOpposite = state.getValue(FACING).equals(direction.getOpposite());

            return facing || facingOpposite;
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState newState = checkAround(state.getValue(FACING), state, pos, level);
        return newState;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        level.setBlockAndUpdate(pos, checkAround(state.getValue(FACING), state, pos, level));
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            SieveBlockEntity entity = (SieveBlockEntity) level.getBlockEntity(pos);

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

            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .create(LootContextParamSets.CHEST);

            List<ItemStack> loot = table.getRandomItems(params);

            for (ItemStack stack : loot) {
                if (entity.inventory.getStackInSlot(0).isEmpty() || entity.inventory.getStackInSlot(0).getItem().equals(stack.getItem())) {
                    entity.inventory.insertItem(0, stack, false);
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                    entity.setChanged();
                }
            }
        }

        super.randomTick(state, level, pos, random);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            SieveBlockEntity entity = (SieveBlockEntity) level.getBlockEntity(pos);
            ItemStack extractedItem = entity.inventory.extractItem(0, 64, false);
            player.addItem(extractedItem);
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        if (!level.isClientSide) {
            SieveBlockEntity entity = (SieveBlockEntity) level.getBlockEntity(pos);

            entity.drops();
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }
}