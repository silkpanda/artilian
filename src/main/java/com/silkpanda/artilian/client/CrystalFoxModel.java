package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CrystalFoxModel extends GeoModel<CrystalFoxEntity> {
    private static final ResourceLocation MODEL = ArtilianMod.id("geo/entity/crystal_fox.geo.json");
    private static final ResourceLocation TEXTURE = ArtilianMod.id("textures/entity/crystal_fox.png");
    private static final ResourceLocation ANIMATIONS = ArtilianMod.id("animations/entity/crystal_fox.animation.json");
    private static final ResourceLocation EVOLVED_MODEL = ArtilianMod.id("geo/entity/crystal_fox_evolved.geo.json");
    private static final ResourceLocation EVOLVED_TEXTURE = ArtilianMod.id("textures/entity/crystal_fox_evolved.png");
    private static final ResourceLocation EVOLVED_ANIMATIONS = ArtilianMod.id("animations/entity/crystal_fox_evolved.animation.json");

    @Override
    public ResourceLocation getModelResource(CrystalFoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CrystalFoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_TEXTURE : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CrystalFoxEntity entity) {
        return entity.isEvolved() ? EVOLVED_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public RenderType getRenderType(CrystalFoxEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
