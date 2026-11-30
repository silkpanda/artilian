package com.silkpanda.artilian.guide;

import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Server-side rules for granting the starter Artilian Field Guide once per player. */
public final class FieldGuideService {
    private FieldGuideService() {}

    /**
     * Grants the player an Artilian Field Guide the first time they join. Subsequent logins
     * return {@code false} and do not add duplicates.
     */
    public static boolean handleLogin(ServerPlayer player) {
        FieldGuideData data = FieldGuideData.get(player);
        if (data.isStarterGuideGranted()) {
            return false;
        }
        ItemStack guide = new ItemStack(ArtilianItems.FIELD_GUIDE.get());
        if (!player.getInventory().add(guide)) {
            player.drop(guide, false);
        }
        data.setStarterGuideGranted(true);
        return true;
    }

    public static boolean hasGuide(ServerPlayer player) {
        return player.getInventory().hasAnyMatching(stack -> stack.is(ArtilianItems.FIELD_GUIDE.get()));
    }
}
