package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.PetDragonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * Parameterized GeckoLib model for Phase 5 Stage 6 hatchable pet dragons and their
 * Phase 8 Stage 3 saddled adult mount forms.
 */
public class PetDragonModel<T extends PetDragonEntity> extends GeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation animations;
    private final ResourceLocation texture;
    private final ResourceLocation adultModel;
    private final ResourceLocation adultAnimations;
    private final ResourceLocation adultTexture;

    public PetDragonModel(String speciesId) {
        this.model = ArtilianMod.id("geo/entity/" + speciesId + ".geo.json");
        this.animations = ArtilianMod.id("animations/entity/" + speciesId + ".animation.json");
        this.texture = ArtilianMod.id("textures/entity/" + speciesId + ".png");
        String adultId = speciesId.replace("_dragonling", "_dragon_adult");
        this.adultModel = ArtilianMod.id("geo/entity/" + adultId + ".geo.json");
        this.adultAnimations = ArtilianMod.id("animations/entity/" + adultId + ".animation.json");
        this.adultTexture = ArtilianMod.id("textures/entity/" + adultId + ".png");
    }

    @Override
    public ResourceLocation getModelResource(T entity) {
        return entity.isAdultMount() ? this.adultModel : this.model;
    }

    @Override
    public ResourceLocation getTextureResource(T entity) {
        return entity.isAdultMount() ? this.adultTexture : this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T entity) {
        return entity.isAdultMount() ? this.adultAnimations : this.animations;
    }
}
