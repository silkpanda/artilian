package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.NightLionEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightLionModel extends GeoModel<NightLionEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/night_lion.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/night_lion.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/night_lion.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/night_lion_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/night_lion_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/night_lion_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(NightLionEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(NightLionEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(NightLionEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(NightLionEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
