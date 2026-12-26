package com.silkpanda.artilian.client;

import com.silkpanda.artilian.mech.ArtilianMechEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * GeckoLib renderer for {@link ArtilianMechEntity} with emissive cockpit visor, reactor core,
 * optic slit, thrusters, and shoulder Pet Co-Pilot perch.
 */
public class ArtilianMechRenderer extends GeoEntityRenderer<ArtilianMechEntity> {
    public ArtilianMechRenderer(EntityRendererProvider.Context context) {
        super(context, new ArtilianMechModel());
        this.shadowRadius = 2.2F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
