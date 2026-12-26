package com.silkpanda.artilian.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.darksky.DarkSkyWeather;
import com.silkpanda.artilian.darksky.RedRainPayload;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.jetbrains.annotations.Nullable;

/** What one player sees and hears of the Dark Sky storm: how red it is, the rain, the thunder, the fog and the pools. */
@EventBusSubscriber(modid = ArtilianMod.MODID, value = Dist.CLIENT)
public final class DarkSkyClient {
    private DarkSkyClient() {}

    /** Thunder follows its flash by two seconds, so the lightning feels far away. */
    private static final int THUNDER_DELAY_TICKS = 40;
    private static final float FOG_START = 0.12F;
    private static final float FOG_END_BLOCKS = 176.0F;

    @Nullable
    private static RedRainPayload forced;
    private static long lastThunder = Long.MIN_VALUE;
    @Nullable
    private static StormLoop rain;
    @Nullable
    private static StormLoop redRain;

    /** Someone used {@code /artilian redrain}. */
    public static void startRedRain(RedRainPayload payload) {
        forced = payload;
    }

    public static boolean isInDarkSky(@Nullable ClientLevel level) {
        return level != null && level.dimension() == ThirdRealmDimension.THIRD_REALM_LEVEL;
    }

    /** How red the storm is, 0 to 1. Always 0 for a player who turned the scary parts off. */
    public static float red(ClientLevel level, float partialTick) {
        if (!ArtilianConfig.showDarkSkyScares()) {
            return 0.0F;
        }
        long now = level.getGameTime();
        float red = DarkSkyWeather.redStrength(now, partialTick);
        return forced == null ? red
                : Math.max(red, DarkSkyWeather.windowStrength(forced.start(), forced.length(), now, partialTick));
    }

    /** How brightly a flash lights the world, 0 to 1. Always 0 when Minecraft's own setting hides lightning flashes. */
    public static float glow(ClientLevel level, float partialTick) {
        if (Minecraft.getInstance().options.hideLightningFlash().get()) {
            return 0.0F;
        }
        DarkSkyWeather.Flash flash = DarkSkyWeather.flashAt(level.getGameTime());
        return flash == null ? 0.0F : flash.brightness(level.getGameTime(), partialTick);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (!isInDarkSky(level) || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        if (minecraft.player.tickCount % 10 == 0) {
            rain = keepPlaying(minecraft, rain, ArtilianSounds.STORM_RAIN.get(), false);
            redRain = keepPlaying(minecraft, redRain, ArtilianSounds.STORM_RED_RAIN.get(), true);
        }

        DarkSkyWeather.Flash flash = DarkSkyWeather.flashAt(level.getGameTime() - THUNDER_DELAY_TICKS);
        if (flash != null && flash.start() != lastThunder) {
            lastThunder = flash.start();
            Vec3 from = minecraft.player.getEyePosition()
                    .add(Vec3.directionFromRotation(0.0F, flash.azimuth()).scale(16.0));
            level.playLocalSound(from.x, from.y, from.z, ArtilianSounds.STORM_THUNDER.get(), SoundSource.WEATHER,
                    isSheltered(minecraft) ? 1.5F : 4.0F, 0.85F + 0.3F * level.random.nextFloat(), false);
        }

        boolean blood = red(level, 1.0F) >= 0.5F;
        if (blood != DarkSkyPoolModel.showsBlood()) {
            DarkSkyPoolModel.setBlood(blood);
            redrawPools(minecraft, level);
        }
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        forced = null;
        lastThunder = Long.MIN_VALUE;
        DarkSkyPoolModel.setBlood(false);
    }

    /** The far peaks sink into the storm instead of ending at a hard edge. */
    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        boolean openAir = event.getMode() == FogRenderer.FogMode.FOG_TERRAIN && event.getType() == FogType.NONE
                // Blindness and the like already start their fog close by: leave those alone
                && event.getNearPlaneDistance() > event.getFarPlaneDistance() * 0.5F;
        if (openAir && isInDarkSky(Minecraft.getInstance().level)) {
            float end = Math.min(event.getFarPlaneDistance(), FOG_END_BLOCKS);
            event.setNearPlaneDistance(end * FOG_START);
            event.setFarPlaneDistance(end);
            event.setFogShape(FogShape.SPHERE);
            event.setCanceled(true);
        }
    }

    private static boolean isSheltered(Minecraft minecraft) {
        BlockPos eyes = BlockPos.containing(minecraft.player.getEyePosition());
        return minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, eyes.getX(), eyes.getZ()) > eyes.getY();
    }

    private static StormLoop keepPlaying(Minecraft minecraft, @Nullable StormLoop loop, SoundEvent sound, boolean red) {
        if (loop != null && !loop.isStopped() && minecraft.getSoundManager().isActive(loop)) {
            return loop;
        }
        StormLoop started = new StormLoop(sound, red);
        minecraft.getSoundManager().play(started);
        return started;
    }

    /** Redraws only the 16-block sections that hold a pool. */
    private static void redrawPools(Minecraft minecraft, ClientLevel level) {
        int chunks = minecraft.options.getEffectiveRenderDistance() + 1;
        SectionPos middle = SectionPos.of(minecraft.player);
        for (int x = middle.x() - chunks; x <= middle.x() + chunks; x++) {
            for (int z = middle.z() - chunks; z <= middle.z() + chunks; z++) {
                ChunkAccess chunk = level.getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) {
                    continue;
                }
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    LevelChunkSection section = chunk.getSection(i);
                    if (!section.hasOnlyAir() && section.maybeHas(state -> state.is(ArtilianBlocks.BLACK_POOL.get()))) {
                        minecraft.levelRenderer.setSectionDirty(x, chunk.getSectionYFromSectionIndex(i), z);
                    }
                }
            }
        }
    }

    /** A rain loop that fades with the storm, drops indoors, and ends when the player leaves the Dark Sky. */
    private static final class StormLoop extends AbstractTickableSoundInstance {
        private final boolean red;

        private StormLoop(SoundEvent sound, boolean red) {
            super(sound, SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            this.red = red;
            this.looping = true;
            this.delay = 0;
            this.relative = true;
            this.attenuation = Attenuation.NONE;
            this.volume = 0.0F;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (!isInDarkSky(level) || minecraft.player == null) {
                this.volume -= 0.05F;
                if (this.volume <= 0.0F) {
                    this.stop();
                }
                return;
            }
            float strength = DarkSkyClient.red(level, 1.0F);
            float target = this.red ? 0.75F * strength
                    : 0.6F * DarkSkyWeather.rainStrength(level.getGameTime()) * (1.0F - 0.7F * strength);
            if (isSheltered(minecraft)) {
                target *= 0.35F;
            }
            this.volume = Mth.lerp(0.08F, this.volume, target);
        }
    }
}
