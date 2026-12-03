package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.CinderCragEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CinderCragModel extends GeoModel<CinderCragEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/cinder_crag.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/cinder_crag.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/cinder_crag.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/cinder_crag_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/cinder_crag_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/cinder_crag_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(CinderCragEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CinderCragEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CinderCragEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(CinderCragEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
