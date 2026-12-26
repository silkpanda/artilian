package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.silkpanda.artilian.boss.BlackoutEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** GeckoLib renderer for The Blackout final boss with emissive eyes, grin, and lightning cracks. */
public class BlackoutRenderer extends GeoEntityRenderer<BlackoutEntity> {
    public BlackoutRenderer(EntityRendererProvider.Context context) {
        super(context, new TrainingGolemModel<>("blackout") {
            @Override
            public RenderType getRenderType(BlackoutEntity animatable, ResourceLocation texture) {
                return RenderType.entityCutoutNoCull(texture);
            }
        });
        this.shadowRadius = 2.0F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            BlackoutEntity animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour) {
        this.withScale(1.2F);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
