package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.StarlightStarBrightEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StarlightStarBrightModel extends GeoModel<StarlightStarBrightEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/starlight_star_bright.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/starlight_star_bright.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/starlight_star_bright.animation.json");

    @Override
    public ResourceLocation getModelResource(StarlightStarBrightEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StarlightStarBrightEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(StarlightStarBrightEntity entity) {
        return ANIMATIONS;
    }
}
