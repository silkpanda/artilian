package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.FlurrywingEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlurrywingModel extends GeoModel<FlurrywingEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/flurrywing.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/flurrywing.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/flurrywing.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/flurrywing_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/flurrywing_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/flurrywing_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(FlurrywingEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(FlurrywingEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(FlurrywingEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(FlurrywingEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
