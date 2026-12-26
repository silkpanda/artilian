package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.VinerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VinerModel extends GeoModel<VinerEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/viner.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/viner.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/viner.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/viner_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/viner_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/viner_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(VinerEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(VinerEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(VinerEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(VinerEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
