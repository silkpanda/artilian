package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.silkpanda.artilian.decor.DisplayRackBlock;
import com.silkpanda.artilian.decor.DisplayRackBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Renders stored weapon/wand (slot 0) and armor pieces (slots 1..4) on {@link DisplayRackBlockEntity}.
 */
public class DisplayRackRenderer implements BlockEntityRenderer<DisplayRackBlockEntity> {
    private final ItemRenderer itemRenderer;

    public DisplayRackRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            DisplayRackBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay) {
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(DisplayRackBlock.FACING)
                ? state.getValue(DisplayRackBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

        ItemStack weapon = blockEntity.getDisplayItem(DisplayRackBlockEntity.SLOT_WEAPON);
        if (!weapon.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.45D, 0.12D);
            poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            poseStack.scale(0.55F, 0.55F, 0.55F);
            this.itemRenderer.renderStatic(
                    weapon,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    bufferSource,
                    blockEntity.getLevel(),
                    0);
            poseStack.popPose();
        }

        double[] armorY = { 0.0D, 0.88D, 0.66D, 0.42D, 0.22D };
        double[] armorX = { 0.0D, -0.22D, 0.22D, -0.22D, 0.22D };
        for (int slot = 1; slot < DisplayRackBlockEntity.SLOT_COUNT; slot++) {
            ItemStack piece = blockEntity.getDisplayItem(slot);
            if (!piece.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(armorX[slot], armorY[slot], -0.06D);
                poseStack.scale(0.40F, 0.40F, 0.40F);
                this.itemRenderer.renderStatic(
                        piece,
                        ItemDisplayContext.FIXED,
                        packedLight,
                        packedOverlay,
                        poseStack,
                        bufferSource,
                        blockEntity.getLevel(),
                        slot);
                poseStack.popPose();
            }
        }

        poseStack.popPose();
    }
}
