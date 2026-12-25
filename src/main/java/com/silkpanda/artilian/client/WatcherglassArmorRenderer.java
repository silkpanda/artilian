package com.silkpanda.artilian.client;

import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** GeckoLib armor renderer for the Watcherglass armor set. */
public final class WatcherglassArmorRenderer extends ArtilianArmorRenderer {
    public WatcherglassArmorRenderer() {
        super("watcherglass");
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
