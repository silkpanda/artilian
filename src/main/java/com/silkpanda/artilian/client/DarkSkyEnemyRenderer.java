package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.silkpanda.artilian.enemy.DarkSkyEnemyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Scaled GeckoLib renderer for Dark Sky enemies with emissive glowmasks. */
public class DarkSkyEnemyRenderer<T extends DarkSkyEnemyEntity> extends GeoEntityRenderer<T> {
    private final float modelScale;

    public DarkSkyEnemyRenderer(
            EntityRendererProvider.Context context, String entityId, float shadowRadius, float modelScale) {
        super(context, new DarkSkyEnemyModel<>(entityId));
        this.shadowRadius = shadowRadius;
        this.modelScale = modelScale;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            T animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour) {
        this.withScale(this.modelScale);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
