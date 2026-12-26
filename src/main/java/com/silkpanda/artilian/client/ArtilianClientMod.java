package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Puts a Config button for Artilian in Minecraft's own Mods screen. */
@Mod(value = ArtilianMod.MODID, dist = Dist.CLIENT)
public final class ArtilianClientMod {
    public ArtilianClientMod(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
