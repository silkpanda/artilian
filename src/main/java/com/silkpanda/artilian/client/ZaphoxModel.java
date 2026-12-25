package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.ZaphoxEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ZaphoxModel extends GeoModel<ZaphoxEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/zaphox.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/zaphox.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/zaphox.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/zaphox_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/zaphox_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/zaphox_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(ZaphoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ZaphoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ZaphoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(ZaphoxEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
