package com.silkpanda.artilian.client;

import com.silkpanda.artilian.pet.SolarwingEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class SolarwingRenderer extends GeoEntityRenderer<SolarwingEntity> {
    public static final float SCALE = 1.15F;

    public SolarwingRenderer(EntityRendererProvider.Context context) {
        super(context, new SolarwingModel());
        this.withScale(SCALE);
        this.shadowRadius = 0.55F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
