package com.silkpanda.artilian.darksky;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * When the red rain falls and the lightning flashes in the Dark Sky.
 *
 * <p>Everything is worked out from the world's own clock, which every client already has, so all players see the same
 * storm at the same moment with nothing extra sent. It only decides what is drawn and heard: it never places a block,
 * starts a fire or hurts anyone.
 */
public final class DarkSkyWeather {
    private DarkSkyWeather() {}

    /** One storm is four minutes. */
    public static final int STORM_TICKS = 4800;
    /** Exactly one storm in every ten is red, at a random place in the ten. */
    public static final int STORMS_PER_RED = 10;
    public static final int RED_MIN_TICKS = 2400;
    public static final int RED_MAX_TICKS = 3600;
    /** The red fades in and out over five seconds. */
    public static final int RED_FADE_TICKS = 100;

    private static final int FLASH_SLOT_TICKS = 300;
    private static final int FLASH_MARGIN_TICKS = 40;
    public static final int FLASH_TICKS = 12;

    /** One far-off flash. {@code bolt} is 0 to 3, {@code face} is whether the thing in the clouds shows up. */
    public record Flash(long start, int bolt, float azimuth, boolean face) {
        /** 0 to 1. Up in two ticks, then down once: a flash never flickers. */
        public float brightness(long gameTime, float partialTick) {
            float age = gameTime - this.start + partialTick;
            if (age < 0.0F || age >= FLASH_TICKS) {
                return 0.0F;
            }
            return age < 2.0F ? age / 2.0F : 1.0F - (age - 2.0F) / (FLASH_TICKS - 2.0F);
        }
    }

    /** How red the rain is, 0 to 1. */
    public static float redStrength(long gameTime, float partialTick) {
        long cycleTicks = (long) STORM_TICKS * STORMS_PER_RED;
        long cycle = Math.floorDiv(gameTime, cycleTicks);
        int length = redLength(cycle);
        return windowStrength(redStart(cycle), length, gameTime, partialTick);
    }

    /** The tick the red rain starts in one stretch of ten storms. */
    public static long redStart(long cycle) {
        int storm = pick(cycle, 1, STORMS_PER_RED);
        int offset = pick(cycle, 2, STORM_TICKS - redLength(cycle) + 1);
        return cycle * STORM_TICKS * STORMS_PER_RED + (long) storm * STORM_TICKS + offset;
    }

    public static int redLength(long cycle) {
        return RED_MIN_TICKS + pick(cycle, 3, RED_MAX_TICKS - RED_MIN_TICKS + 1);
    }

    /** 0 outside the window, 1 in the middle, sloped at both ends. */
    public static float windowStrength(long start, int length, long gameTime, float partialTick) {
        if (gameTime < start || gameTime >= start + length) {
            return 0.0F;
        }
        float age = gameTime - start + partialTick;
        return Mth.clamp(Math.min(age, length - age) / RED_FADE_TICKS, 0.0F, 1.0F);
    }

    /** The ordinary rain swells and eases but never stops. */
    public static float rainStrength(long gameTime) {
        return 0.6F + 0.2F * Mth.sin((gameTime % 48000L) * Mth.TWO_PI / 2400.0F);
    }

    /** The flash going on right now, or null. Two flashes always start at least four seconds apart. */
    @Nullable
    public static Flash flashAt(long gameTime) {
        long slot = Math.floorDiv(gameTime, FLASH_SLOT_TICKS);
        if (pick(slot, 4, 10) >= 6) {
            return null;
        }
        long start = slot * FLASH_SLOT_TICKS + FLASH_MARGIN_TICKS
                + pick(slot, 5, FLASH_SLOT_TICKS - 2 * FLASH_MARGIN_TICKS);
        if (gameTime < start || gameTime >= start + FLASH_TICKS) {
            return null;
        }
        return new Flash(start, pick(slot, 6, 4), pick(slot, 7, 360), pick(slot, 8, 5) == 0);
    }

    /** A steady random number from 0 to {@code bound - 1} for this slot. The same on every computer. */
    private static int pick(long slot, int what, int bound) {
        long h = slot * 0x9E3779B97F4A7C15L + what * 0xD1B54A32D192ED03L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) Math.floorMod(h ^ (h >>> 31), (long) bound);
    }
}
