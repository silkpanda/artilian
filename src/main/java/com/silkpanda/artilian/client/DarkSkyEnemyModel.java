package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.enemy.DarkSkyEnemyEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** Parameterized GeckoLib model for Dark Sky enemies with cutout sheets. */
public class DarkSkyEnemyModel<T extends DarkSkyEnemyEntity> extends GeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animations;

    public DarkSkyEnemyModel(String entityId) {
        this.model = ArtilianMod.id("geo/entity/" + entityId + ".geo.json");
        this.texture = ArtilianMod.id("textures/entity/" + entityId + ".png");
        this.animations = ArtilianMod.id("animations/entity/" + entityId + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T entity) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(T entity) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T entity) {
        return this.animations;
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
