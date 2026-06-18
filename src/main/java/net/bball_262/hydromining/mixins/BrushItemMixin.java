package net.bball_262.hydromining.mixins;

import net.bball_262.hydromining.blocks.block.DirtLayerBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BrushItem.class)
public class BrushItemMixin {
    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration, CallbackInfo ci) {
        BrushItem brush = (BrushItem)(Object)this;

        if (!level.isClientSide && remainingUseDuration >= 0 && livingEntity instanceof Player player) {
            HitResult hitResult = calculateHitResult(player);
            if (hitResult instanceof BlockHitResult blockHitResult) {
                if (blockHitResult.getDirection() == Direction.UP) {
                    BlockState blockState = level.getBlockState(blockHitResult.getBlockPos());

                    if (blockState.getBlock() instanceof DirtLayerBlock dirtLayerBlock) {
                        if (blockState.getValue(DirtLayerBlock.WATERLOGGED)) {
                            dirtLayerBlock.brush(blockHitResult, level, blockState, stack, livingEntity);
                        }
                    }
                }
            }
        }
    }

    private HitResult calculateHitResult(Player player) {
        return ProjectileUtil.getHitResultOnViewVector(player, (p_281111_) -> {
            return !p_281111_.isSpectator() && p_281111_.isPickable();
        }, player.blockInteractionRange());
    }
}