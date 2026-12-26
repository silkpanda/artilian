package com.silkpanda.artilian.client;

import com.silkpanda.artilian.pet.StarlightStarBrightEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class StarlightStarBrightRenderer extends GeoEntityRenderer<StarlightStarBrightEntity> {
    public static final float SCALE = 1.0F;

    public StarlightStarBrightRenderer(EntityRendererProvider.Context context) {
        super(context, new StarlightStarBrightModel());
        this.withScale(SCALE);
        this.shadowRadius = 0.50F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
