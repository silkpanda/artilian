package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.silkpanda.artilian.decor.TrophyPedestalBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the displayed boss trophy gently floating and rotating above {@link TrophyPedestalBlockEntity}.
 */
public class TrophyPedestalRenderer implements BlockEntityRenderer<TrophyPedestalBlockEntity> {
    private final ItemRenderer itemRenderer;

    public TrophyPedestalRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            TrophyPedestalBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {
        ItemStack trophy = blockEntity.getDisplayedTrophy();
        if (trophy.isEmpty()) {
            return;
        }
        long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;
        float bob = (float) Math.sin((gameTime + partialTick) * 0.08F) * 0.06F;
        float spin = (gameTime + partialTick) * 2.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.15D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.scale(0.85F, 0.85F, 0.85F);
        this.itemRenderer.renderStatic(
                trophy,
                ItemDisplayContext.GROUND,
                LightTexture.FULL_BRIGHT,
                packedOverlay,
                poseStack,
                bufferSource,
                blockEntity.getLevel(),
                0);
        poseStack.popPose();
    }
}
