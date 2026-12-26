package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.NightWeaverEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightWeaverModel extends GeoModel<NightWeaverEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/night_weaver.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/night_weaver.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/night_weaver.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/night_weaver_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/night_weaver_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/night_weaver_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(NightWeaverEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(NightWeaverEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(NightWeaverEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(NightWeaverEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
