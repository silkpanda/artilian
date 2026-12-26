package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.ShadowWispEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ShadowWispModel extends GeoModel<ShadowWispEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/shadow_wisp.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/shadow_wisp.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/shadow_wisp.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/shadow_wisp_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/shadow_wisp_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/shadow_wisp_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(ShadowWispEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ShadowWispEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ShadowWispEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(ShadowWispEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
