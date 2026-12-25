package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Watches for a Brimstone Doubloon thrown into a lit Nether Portal and transforms that portal into a
 * {@link PrimalPortalBlock} leading to {@code artilian:dragon_jungle}. Any other {@code artilian:boss_drops}
 * item is kept from falling through to the Nether, because it is hard to earn and easy to throw in by mistake.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class PrimalPortalEvents {
    private static final double WRONG_TROPHY_MESSAGE_RANGE = 16.0;

    private PrimalPortalEvents() {}

    @SubscribeEvent
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity)
                || itemEntity.level().isClientSide
                || !itemEntity.isAlive()) {
            return;
        }
        if (!(itemEntity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        tryTransformIfDoubloonInNetherPortal(serverLevel, itemEntity);
    }

    @SubscribeEvent
    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity)
                || !(itemEntity.level() instanceof ServerLevel serverLevel)
                || !itemEntity.getItem().is(ArtilianTags.Items.BOSS_DROPS)) {
            return;
        }
        if (event.getDimension() == Level.NETHER || event.getDimension() == Level.OVERWORLD) {
            if (tryTransformIfDoubloonInNetherPortal(serverLevel, itemEntity)) {
                event.setCanceled(true);
            } else if (!itemEntity.getItem().is(ArtilianItems.BRIMSTONE_DOUBLOON.get())) {
                event.setCanceled(true);
                tellNearbyPlayersWhichTrophyIsNeeded(serverLevel, itemEntity);
            }
        }
    }

    /**
     * Checks whether {@code itemEntity} is a Brimstone Doubloon inside a Nether Portal block; if so,
     * transforms the portal and consumes 1 item from the stack.
     */
    public static boolean tryTransformIfDoubloonInNetherPortal(ServerLevel level, ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty() || !stack.is(ArtilianItems.BRIMSTONE_DOUBLOON.get())) {
            return false;
        }
        BlockPos pos = itemEntity.blockPosition();
        if (!level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
            return false;
        }
        if (PrimalPortalBlock.transformNetherPortal(level, pos) <= 0) {
            return false;
        }
        stack.shrink(1);
        if (stack.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(stack);
        }
        return true;
    }

    private static void tellNearbyPlayersWhichTrophyIsNeeded(ServerLevel level, ItemEntity trophy) {
        Component message = Component.translatable(
                "message.artilian.primal_portal.wrong_trophy", ArtilianItems.BRIMSTONE_DOUBLOON.get().getDescription());
        for (ServerPlayer player : level.players()) {
            if (player.closerThan(trophy, WRONG_TROPHY_MESSAGE_RANGE)) {
                player.displayClientMessage(message, true);
            }
        }
    }
}
