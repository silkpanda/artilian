package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.SolarwingEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SolarwingModel extends GeoModel<SolarwingEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/solarwing.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/solarwing.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/solarwing.animation.json");

    @Override
    public ResourceLocation getModelResource(SolarwingEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SolarwingEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SolarwingEntity entity) {
        return ANIMATIONS;
    }
}
