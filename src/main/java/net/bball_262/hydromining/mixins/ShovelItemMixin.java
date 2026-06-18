package net.bball_262.hydromining.mixins;

import net.bball_262.hydromining.blocks.ModBlocks;
import net.bball_262.hydromining.blocks.block.DirtLayerBlock;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShovelItem.class)
public class ShovelItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    public void useOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Direction direction = context.getClickedFace();
        Player player = context.getPlayer();
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        Level level = context.getLevel();

        if (direction == Direction.UP) {
            assert player != null;
            if (player.isShiftKeyDown()) {
                if (blockState.is(Blocks.DIRT) || blockState.is(Blocks.GRASS_BLOCK) || blockState.is(Blocks.DIRT_PATH)) {
                    level.destroyBlock(context.getClickedPos(), false);
                    level.setBlock(context.getClickedPos(), ModBlocks.DIRT_LAYER.get().defaultBlockState()
                                    .setValue(DirtLayerBlock.LAYERS, 7), 3);

                    if (!player.isCreative()) {
                        RandomSource random = RandomSource.create();

                        ItemEntity dirtEntity = new ItemEntity(level,
                                context.getClickedPos().getX() + 0.5F,
                                context.getClickedPos().getY() + 0.5F,
                                context.getClickedPos().getZ() + 0.5F,
                                new ItemStack(ModBlocks.DIRT_LAYER),
                                Mth.randomBetween(random, -1, 1) * 0.1D,
                                Mth.randomBetween(random, -1, 1) * 0.1D,
                                Mth.randomBetween(random, -1, 1) * 0.1D);

                        level.addFreshEntity(dirtEntity);
                    }

                    cir.setReturnValue(InteractionResult.SUCCESS);
                } else if (blockState.is(ModBlocks.DIRT_LAYER)) {
                    level.destroyBlock(context.getClickedPos(), false);

                    if ((blockState.getValue(DirtLayerBlock.LAYERS) - 1) == 0) {
                        level.setBlock(context.getClickedPos(), Blocks.AIR.defaultBlockState(), 3);
                    } else {
                        level.setBlock(context.getClickedPos(), blockState.setValue(DirtLayerBlock.LAYERS, Math.max(blockState.getValue(DirtLayerBlock.LAYERS) - 1, 0))
                                .setValue(DirtLayerBlock.WATERLOGGED, blockState.getValue(DirtLayerBlock.WATERLOGGED)), 3);
                    }

                    if (!player.isCreative()) {
                        RandomSource random = RandomSource.create();

                        ItemEntity dirtEntity = new ItemEntity(level,
                                context.getClickedPos().getX() + 0.5F,
                                context.getClickedPos().getY() + 1F,
                                context.getClickedPos().getZ() + 0.5F,
                                new ItemStack(ModBlocks.DIRT_LAYER),
                                Mth.randomBetween(random, -1, 1) * 0.1D,
                                Mth.randomBetween(random, -1, 1) * 0.1D,
                                Mth.randomBetween(random, -1, 1) * 0.1D);

                        level.addFreshEntity(dirtEntity);
                    }

                    cir.setReturnValue(InteractionResult.SUCCESS);
                }
            }
        }
    }
}