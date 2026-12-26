package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.silkpanda.artilian.pet.NightWeaverEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NightWeaverRenderer extends GeoEntityRenderer<NightWeaverEntity> {
    public NightWeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new NightWeaverModel());
        this.shadowRadius = 0.65F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            NightWeaverEntity animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour) {
        float scale = animatable.isEvolved() ? 0.62F : 0.8F;
        this.withScale(scale);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
