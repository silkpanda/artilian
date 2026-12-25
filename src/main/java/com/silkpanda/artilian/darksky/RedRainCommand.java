package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** {@code /artilian redrain}: start the red rain now, for grown-ups who do not want to wait for it. Needs cheats. */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class RedRainCommand {
    private RedRainCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("artilian")
                .then(Commands.literal("redrain")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> start(context.getSource()))));
    }

    private static int start(CommandSourceStack source) {
        RedRainPayload payload = new RedRainPayload(source.getLevel().getGameTime(), DarkSkyWeather.RED_MIN_TICKS);
        int told = 0;
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            if (player.level().dimension() == ThirdRealmDimension.THIRD_REALM_LEVEL
                    && player.connection.hasChannel(RedRainPayload.TYPE)) {
                PacketDistributor.sendToPlayer(player, payload);
                told++;
            }
        }
        if (told == 0) {
            source.sendFailure(Component.translatable("commands.artilian.redrain.nobody"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("commands.artilian.redrain.started"), true);
        return told;
    }
}
