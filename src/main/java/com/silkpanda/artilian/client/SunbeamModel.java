package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.SunbeamEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SunbeamModel extends GeoModel<SunbeamEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/sunbeam.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/sunbeam.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/sunbeam.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/sunbeam_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/sunbeam_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/sunbeam_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(SunbeamEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SunbeamEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SunbeamEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(SunbeamEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
