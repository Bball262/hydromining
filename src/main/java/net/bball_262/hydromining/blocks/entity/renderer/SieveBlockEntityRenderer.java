package net.bball_262.hydromining.blocks.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.bball_262.hydromining.blocks.entity.SieveBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class SieveBlockEntityRenderer implements BlockEntityRenderer<SieveBlockEntity> {
    public SieveBlockEntityRenderer(BlockEntityRendererProvider.Context context) {

    }

    @Override
    public void render(SieveBlockEntity sieveBlockEntity, float pPartialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int pPackedLight, int pPackedOverlay) {
        ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
        ItemStack stack = sieveBlockEntity.inventory.getStackInSlot(0);

        poseStack.pushPose();
        poseStack.scale(.5F, .5F, .5F);
        poseStack.translate(1F, 1F, 1F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90));

        renderer.renderStatic(stack, ItemDisplayContext.FIXED, getLightLevel(sieveBlockEntity.getLevel(),
                        sieveBlockEntity.getBlockPos()), OverlayTexture.NO_OVERLAY, poseStack, multiBufferSource,
                sieveBlockEntity.getLevel(), 1);
        poseStack.popPose();
    }

    private int getLightLevel(Level level, BlockPos pos) {
        int bLight = level.getBrightness(LightLayer.BLOCK, pos);
        int sLight = level.getBrightness(LightLayer.SKY, pos);
        return LightTexture.pack(bLight, sLight);
    }
}