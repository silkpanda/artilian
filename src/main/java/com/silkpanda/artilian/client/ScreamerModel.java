package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.enemy.ScreamerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** Swaps between the Screamer's calm and screaming GeckoLib models at runtime. */
public class ScreamerModel extends GeoModel<ScreamerEntity> {
    private static final ResourceLocation NICE_MODEL = ArtilianMod.id("geo/entity/screamer_nice.geo.json");
    private static final ResourceLocation NICE_TEXTURE = ArtilianMod.id("textures/entity/screamer_nice.png");
    private static final ResourceLocation NICE_ANIMATIONS = ArtilianMod.id("animations/entity/screamer_nice.animation.json");
    private static final ResourceLocation MAD_MODEL = ArtilianMod.id("geo/entity/screamer_mad.geo.json");
    private static final ResourceLocation MAD_TEXTURE = ArtilianMod.id("textures/entity/screamer_mad.png");
    private static final ResourceLocation MAD_ANIMATIONS = ArtilianMod.id("animations/entity/screamer_mad.animation.json");

    @Override
    public ResourceLocation getModelResource(ScreamerEntity entity) {
        return entity.isScreaming() ? MAD_MODEL : NICE_MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ScreamerEntity entity) {
        return entity.isScreaming() ? MAD_TEXTURE : NICE_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ScreamerEntity entity) {
        return entity.isScreaming() ? MAD_ANIMATIONS : NICE_ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(ScreamerEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
