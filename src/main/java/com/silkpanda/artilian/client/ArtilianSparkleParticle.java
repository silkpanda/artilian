package com.silkpanda.artilian.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Fullbright translucent sparkle particle shared by custom Artilian particle types. */
public class ArtilianSparkleParticle extends TextureSheetParticle {
    private static final int FULLBRIGHT_LIGHT = 15728880;
    private final SpriteSet sprites;

    protected ArtilianSparkleParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double vx,
            double vy,
            double vz,
            SpriteSet sprites) {
        super(level, x, y, z, vx, vy, vz);
        this.sprites = sprites;
        this.lifetime = 14 + this.random.nextInt(9);
        this.xd = vx * 0.25;
        this.yd = Math.max(0.015, vy * 0.25 + 0.02);
        this.zd = vz * 0.25;
        this.quadSize = 0.16F + this.random.nextFloat() * 0.08F;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);
            float lifeRatio = (float) this.age / (float) Math.max(1, this.lifetime);
            this.alpha = Math.max(0.05F, 1.0F - lifeRatio * 0.75F);
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return FULLBRIGHT_LIGHT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz) {
            return new ArtilianSparkleParticle(level, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}
