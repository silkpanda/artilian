package com.silkpanda.artilian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.silkpanda.artilian.pet.PetDragonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Parameterized GeckoLib renderer for hatchable pet dragons and adult dragon mounts with glowmasks. */
public class PetDragonRenderer<T extends PetDragonEntity> extends GeoEntityRenderer<T> {
    public PetDragonRenderer(EntityRendererProvider.Context context, String speciesId) {
        super(context, new PetDragonModel<>(speciesId));
        this.shadowRadius = 0.45F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(
            T entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight) {
        this.shadowRadius = entity.isAdultMount() ? 1.05F : 0.45F;
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
