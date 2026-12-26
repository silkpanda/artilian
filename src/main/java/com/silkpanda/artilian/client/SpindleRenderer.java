package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.silkpanda.artilian.boss.SpindleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** GeckoLib renderer for The Spindle mini-boss with emissive eyes. */
public class SpindleRenderer extends GeoEntityRenderer<SpindleEntity> {
    public SpindleRenderer(EntityRendererProvider.Context context) {
        super(context, new TrainingGolemModel<>("spindle") {
            @Override
            public RenderType getRenderType(SpindleEntity animatable, ResourceLocation texture) {
                return RenderType.entityCutoutNoCull(texture);
            }
        });
        this.shadowRadius = 1.2F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            SpindleEntity animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour) {
        this.withScale(0.95F);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
