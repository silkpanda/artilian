package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the 9.0-block-tall {@link ArtilianMechEntity}.
 */
public class ArtilianMechModel extends GeoModel<ArtilianMechEntity> {
    private static final ResourceLocation MODEL =
            ArtilianMod.id("geo/entity/artilian_mech.geo.json");
    private static final ResourceLocation TEXTURE =
            ArtilianMod.id("textures/entity/artilian_mech.png");
    private static final ResourceLocation ANIMATIONS =
            ArtilianMod.id("animations/entity/artilian_mech.animation.json");

    @Override
    public ResourceLocation getModelResource(ArtilianMechEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ArtilianMechEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ArtilianMechEntity animatable) {
        return ANIMATIONS;
    }
}
