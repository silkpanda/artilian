package com.silkpanda.artilian.vfx;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Server-safe custom soundscape and geometric particle VFX helper (Phase 9 Stage 4). */
public final class ArtilianVfx {
    private ArtilianVfx() {}

    /** Primary control for custom soundscape resolution; toggled in red-proofs. */
    public static boolean isCustomSoundscapeEnabled() {
        return true;
    }

    /** Returns {@code customSound} when custom soundscape is enabled, otherwise {@code fallbackSound}. */
    public static SoundEvent resolveSound(SoundEvent customSound, SoundEvent fallbackSound) {
        return isCustomSoundscapeEnabled() ? customSound : fallbackSound;
    }

    /** Plays the resolved sound at {@code (x, y, z)}. */
    public static void playSound(
            Level level,
            double x,
            double y,
            double z,
            SoundEvent customSound,
            SoundEvent fallbackSound,
            SoundSource source,
            float volume,
            float pitch) {
        SoundEvent chosen = resolveSound(customSound, fallbackSound);
        level.playSound(null, x, y, z, chosen, source, volume, pitch);
    }

    /** Spawns a horizontal ring of particles around {@code center}. */
    public static void spawnRing(
            ServerLevel level,
            ParticleOptions particle,
            Vec3 center,
            double radius,
            int points,
            double yOffset) {
        int count = Math.max(1, points);
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double px = center.x + Math.cos(angle) * radius;
            double pz = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, px, center.y + yOffset, pz, 1, 0.04, 0.04, 0.04, 0.01);
        }
    }

    /** Spawns a rising spiral of particles around {@code center}. */
    public static void spawnSpiral(
            ServerLevel level,
            ParticleOptions particle,
            Vec3 center,
            double radius,
            double height,
            int points) {
        int count = Math.max(1, points);
        for (int i = 0; i < count; i++) {
            double progress = (double) i / count;
            double angle = progress * Math.PI * 4.0;
            double r = radius * (1.0 - progress * 0.45);
            double px = center.x + Math.cos(angle) * r;
            double py = center.y + 0.2 + progress * height;
            double pz = center.z + Math.sin(angle) * r;
            level.sendParticles(particle, px, py, pz, 1, 0.03, 0.03, 0.03, 0.015);
        }
    }
}
