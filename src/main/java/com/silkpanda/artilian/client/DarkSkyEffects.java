package com.silkpanda.artilian.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.darksky.DarkSkyWeather;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianParticles;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Dark Sky storm: a near-black dome, two drifting cloud decks, far-off lightning, and rain that is sometimes red.
 * All of it is drawn, none of it is real weather, so nothing here can hurt a player or a build.
 */
public class DarkSkyEffects extends DimensionSpecialEffects {
    private static final ResourceLocation CLOUDS = ArtilianMod.id("textures/environment/storm_clouds.png");
    private static final ResourceLocation BOLTS = ArtilianMod.id("textures/environment/lightning_bolts.png");
    private static final ResourceLocation FACE = ArtilianMod.id("textures/environment/cloud_face.png");
    private static final ResourceLocation RAIN = ArtilianMod.id("textures/environment/glowing_rain.png");
    private static final ResourceLocation RED_RAIN = ArtilianMod.id("textures/environment/red_rain.png");

    private static final Vector3f ZENITH = rgb(9, 10, 12);
    private static final Vector3f HORIZON = rgb(54, 58, 60);
    private static final Vector3f RED_HORIZON = rgb(84, 12, 18);
    private static final Vector3f FLASH = rgb(104, 116, 134);
    private static final Vector3f RED_FLASH = rgb(150, 70, 72);

    private static final int SEGMENTS = 24;
    private static final float[] DOME_DEGREES = {-90.0F, 0.0F, 12.0F, 26.0F, 45.0F, 90.0F};
    private static final float[] DECK_RADIUS = {0.0F, 25.0F, 55.0F, 90.0F, 130.0F};
    private static final float[] DECK_ALPHA = {1.0F, 1.0F, 0.95F, 0.6F, 0.0F};

    public DarkSkyEffects() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    private static Vector3f rgb(int r, int g, int b) {
        return new Vector3f(r / 255.0F, g / 255.0F, b / 255.0F);
    }

    private static float partialTick() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    private static Vector3f horizon(ClientLevel level, float partialTick) {
        float red = DarkSkyClient.red(level, partialTick);
        Vector3f flash = new Vector3f(FLASH).lerp(RED_FLASH, red).mul(0.22F * DarkSkyClient.glow(level, partialTick));
        return new Vector3f(HORIZON).lerp(RED_HORIZON, red).add(flash);
    }

    /** The fog is the same color as the bottom of the sky, so the land fades into it with no line. */
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? fogColor : new Vec3(horizon(level, partialTick()));
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    @Override
    public boolean renderClouds(
            ClientLevel level,
            int ticks,
            float partialTick,
            PoseStack poseStack,
            double camX,
            double camY,
            double camZ,
            Matrix4f modelViewMatrix,
            Matrix4f projectionMatrix) {
        return true;
    }

    @Override
    public void adjustLightmapColors(
            ClientLevel level,
            float partialTicks,
            float skyDarken,
            float blockLightRedFlicker,
            float skyLight,
            int pixelX,
            int pixelY,
            Vector3f colors) {
        float outdoors = pixelY / 15.0F;
        float red = DarkSkyClient.red(level, partialTicks) * outdoors;
        float glow = DarkSkyClient.glow(level, partialTicks) * outdoors * 0.16F;
        colors.mul(1.0F + 0.20F * red, 1.0F - 0.22F * red, 1.0F - 0.22F * red);
        colors.add(glow, glow * (1.0F - 0.5F * red), glow * (1.1F - 0.6F * red));
        colors.set(Mth.clamp(colors.x, 0.0F, 1.0F), Mth.clamp(colors.y, 0.0F, 1.0F), Mth.clamp(colors.z, 0.0F, 1.0F));
    }

    // ---- Sky

    @Override
    public boolean renderSky(
            ClientLevel level,
            int ticks,
            float partialTick,
            Matrix4f modelViewMatrix,
            Camera camera,
            Matrix4f projectionMatrix,
            boolean isFoggy,
            Runnable setupFog) {
        setupFog.run();
        if (isFoggy) {
            return true;
        }
        float red = DarkSkyClient.red(level, partialTick);
        float glow = DarkSkyClient.glow(level, partialTick);
        long now = level.getGameTime();
        DarkSkyWeather.Flash flash = DarkSkyWeather.flashAt(now);

        PoseStack pose = new PoseStack();
        pose.mulPose(modelViewMatrix);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        drawDome(pose.last().pose(), horizon(level, partialTick));

        Vector3f tint = new Vector3f(1.0F, 1.0F, 1.0F).lerp(new Vector3f(1.0F, 0.30F, 0.32F), red);
        // Every drift below makes whole turns in this many ticks, so the clouds never jump when it starts over
        float drift = ((now % 480000L) + partialTick) / 480000.0F;
        drawDeck(pose.last().pose(), 30.0F, 110.0F, drift * 53.0F, drift * 23.0F, tint, 1.0F);
        if (flash != null && glow > 0.0F) {
            drawGlow(pose, flash.azimuth(), 16.0F, 62.0F, new Vector3f(FLASH).lerp(RED_FLASH, red), glow * 0.85F);
        }
        drawDeck(pose.last().pose(), 17.0F, 70.0F, drift * 92.0F, -drift * 32.0F, tint, 0.62F);

        if (flash != null) {
            float bright = flash.brightness(now, partialTick);
            if (flash.face() && ArtilianConfig.showDarkSkyScares()) {
                float dim = 1.0F - 0.66F * red;
                drawPicture(pose, FACE, flash.azimuth() + 38.0F, 34.0F, 34.0F, 34.0F, 0.0F, 1.0F, dim, bright);
            }
            float u = flash.bolt() * 0.25F;
            drawPicture(pose, BOLTS, flash.azimuth(), 19.0F, 17.0F, 34.0F, u, u + 0.25F, 1.0F - 0.35F * red, bright);
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        return true;
    }

    private static void drawDome(Matrix4f pose, Vector3f horizon) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int ring = 0; ring < DOME_DEGREES.length - 1; ring++) {
            float low = DOME_DEGREES[ring];
            float high = DOME_DEGREES[ring + 1];
            Vector3f lowColor = domeColor(low, horizon);
            Vector3f highColor = domeColor(high, horizon);
            for (int i = 0; i < SEGMENTS; i++) {
                domeVertex(buffer, pose, i, low, lowColor);
                domeVertex(buffer, pose, i + 1, low, lowColor);
                domeVertex(buffer, pose, i + 1, high, highColor);
                domeVertex(buffer, pose, i, high, highColor);
            }
        }
        draw(buffer);
    }

    private static Vector3f domeColor(float degrees, Vector3f horizon) {
        float up = Mth.clamp(degrees / 60.0F, 0.0F, 1.0F);
        return new Vector3f(horizon).lerp(ZENITH, 1.0F - (float) Math.pow(1.0F - up, 1.6));
    }

    private static void domeVertex(BufferBuilder buffer, Matrix4f pose, int segment, float degrees, Vector3f color) {
        float around = segment * Mth.TWO_PI / SEGMENTS;
        float up = degrees * Mth.DEG_TO_RAD;
        float flat = 100.0F * Mth.cos(up);
        buffer.addVertex(pose, flat * Mth.cos(around), 100.0F * Mth.sin(up), flat * Mth.sin(around))
                .setColor(color.x, color.y, color.z, 1.0F);
    }

    /** One flat sheet of cloud overhead that thins out toward the horizon. */
    private static void drawDeck(
            Matrix4f pose, float height, float tile, float driftU, float driftV, Vector3f tint, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, CLOUDS);
        BufferBuilder buffer =
                Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int ring = 0; ring < DECK_RADIUS.length - 1; ring++) {
            for (int i = 0; i < SEGMENTS; i++) {
                deckVertex(buffer, pose, i, ring, height, tile, driftU, driftV, tint, alpha);
                deckVertex(buffer, pose, i + 1, ring, height, tile, driftU, driftV, tint, alpha);
                deckVertex(buffer, pose, i + 1, ring + 1, height, tile, driftU, driftV, tint, alpha);
                deckVertex(buffer, pose, i, ring + 1, height, tile, driftU, driftV, tint, alpha);
            }
        }
        draw(buffer);
    }

    private static void deckVertex(
            BufferBuilder buffer, Matrix4f pose, int segment, int ring,
            float height, float tile, float driftU, float driftV, Vector3f tint, float alpha) {
        float around = segment * Mth.TWO_PI / SEGMENTS;
        float x = DECK_RADIUS[ring] * Mth.cos(around);
        float z = DECK_RADIUS[ring] * Mth.sin(around);
        buffer.addVertex(pose, x, height, z)
                .setUv(x / tile + driftU, z / tile + driftV)
                .setColor(tint.x, tint.y, tint.z, alpha * DECK_ALPHA[ring]);
    }

    /** A soft round light added on top of the sky, brightest in the middle. */
    private static void drawGlow(PoseStack pose, float azimuth, float up, float radius, Vector3f color, float alpha) {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f at = aim(pose, azimuth, up);
        BufferBuilder buffer =
                Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(at, 0.0F, 0.0F, -90.0F).setColor(color.x, color.y, color.z, alpha);
        for (int i = 0; i <= SEGMENTS; i++) {
            float around = i * Mth.TWO_PI / SEGMENTS;
            buffer.addVertex(at, radius * Mth.cos(around), radius * Mth.sin(around), -90.0F)
                    .setColor(color.x, color.y, color.z, 0.0F);
        }
        draw(buffer);
        RenderSystem.defaultBlendFunc();
    }

    /** {@code dim} takes green and blue out, for the red storm. */
    private static void drawPicture(
            PoseStack pose, ResourceLocation texture, float azimuth, float up, float halfWidth, float halfHeight,
            float u0, float u1, float dim, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        Matrix4f at = aim(pose, azimuth, up);
        BufferBuilder buffer =
                Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(at, -halfWidth, halfHeight, -88.0F).setUv(u0, 0.0F).setColor(1.0F, dim, dim, alpha);
        buffer.addVertex(at, -halfWidth, -halfHeight, -88.0F).setUv(u0, 1.0F).setColor(1.0F, dim, dim, alpha);
        buffer.addVertex(at, halfWidth, -halfHeight, -88.0F).setUv(u1, 1.0F).setColor(1.0F, dim, dim, alpha);
        buffer.addVertex(at, halfWidth, halfHeight, -88.0F).setUv(u1, 0.0F).setColor(1.0F, dim, dim, alpha);
        draw(buffer);
    }

    /** Turns so that straight ahead (-Z) points at this compass direction and this many degrees up. */
    private static Matrix4f aim(PoseStack pose, float azimuth, float up) {
        return new Matrix4f(pose.last().pose())
                .rotate(Axis.YP.rotationDegrees(180.0F - azimuth))
                .rotate(Axis.XP.rotationDegrees(up));
    }

    private static void draw(BufferBuilder buffer) {
        MeshData mesh = buffer.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    // ---- Rain

    /** Minecraft's own way of drawing rain, with our two rain pictures fading into each other. */
    @Override
    public boolean renderSnowAndRain(
            ClientLevel level,
            int ticks,
            float partialTick,
            LightTexture lightTexture,
            double camX,
            double camY,
            double camZ) {
        float red = DarkSkyClient.red(level, partialTick);
        float strength = DarkSkyWeather.rainStrength(level.getGameTime());
        lightTexture.turnOnLightLayer();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.setShader(GameRenderer::getParticleShader);
        drawRain(level, ticks, partialTick, RAIN, strength * (1.0F - red), camX, camY, camZ);
        drawRain(level, ticks, partialTick, RED_RAIN, red, camX, camY, camZ);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        lightTexture.turnOffLightLayer();
        return true;
    }

    private static void drawRain(
            ClientLevel level,
            int ticks,
            float partialTick,
            ResourceLocation texture,
            float strength,
            double camX,
            double camY,
            double camZ) {
        if (strength < 0.01F) {
            return;
        }
        int centerX = Mth.floor(camX);
        int centerY = Mth.floor(camY);
        int centerZ = Mth.floor(camZ);
        int reach = Minecraft.useFancyGraphics() ? 10 : 5;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        for (int z = centerZ - reach; z <= centerZ + reach; z++) {
            for (int x = centerX - reach; x <= centerX + reach; x++) {
                int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                int bottom = Math.max(centerY - reach, ground);
                int top = Math.max(centerY + reach, ground);
                if (bottom == top) {
                    continue;
                }
                // Each sheet of rain turns its flat side to the player
                float awayX = x - centerX;
                float awayZ = z - centerZ;
                float away = Mth.sqrt(awayX * awayX + awayZ * awayZ);
                double sideX = away == 0.0F ? 0.5 : -awayZ / away * 0.5;
                double sideZ = away == 0.0F ? 0.0 : awayX / away * 0.5;

                int seed = x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761;
                float speed = 3.0F + RandomSource.create(seed).nextFloat();
                float fall = -((ticks & 131071) + (seed & 0xFF) + partialTick) / 32.0F * speed % 32.0F;
                double offX = x + 0.5 - camX;
                double offZ = z + 0.5 - camZ;
                float edge = (float) (offX * offX + offZ * offZ) / (reach * reach);
                float alpha = Mth.clamp((1.0F - edge) * 0.5F + 0.5F, 0.0F, 1.0F) * strength;
                int light = LevelRenderer.getLightColor(level, pos.set(x, Math.max(ground, centerY), z));
                // The rain glows a little, so it still shows against a black sky
                light = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));

                float x0 = (float) (offX - sideX);
                float x1 = (float) (offX + sideX);
                float z0 = (float) (offZ - sideZ);
                float z1 = (float) (offZ + sideZ);
                float y0 = (float) (bottom - camY);
                float y1 = (float) (top - camY);
                float v0 = bottom * 0.25F + fall;
                float v1 = top * 0.25F + fall;
                buffer.addVertex(x0, y1, z0).setUv(0.0F, v0).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(x1, y1, z1).setUv(1.0F, v0).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(x1, y0, z1).setUv(1.0F, v1).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(x0, y0, z0).setUv(0.0F, v1).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
            }
        }
        draw(buffer);
    }

    /** Splashes on the ground and on top of the pools. The game's own Particles setting thins them out. */
    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
        RandomSource random = RandomSource.create(ticks * 312987231L);
        float red = DarkSkyClient.red(level, 1.0F);
        float strength = Math.max(DarkSkyWeather.rainStrength(level.getGameTime()), red);
        int drops = (int) ((Minecraft.useFancyGraphics() ? 60 : 30) * strength);
        BlockPos center = BlockPos.containing(camera.getPosition());
        for (int i = 0; i < drops; i++) {
            BlockPos above = level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING,
                    center.offset(random.nextInt(21) - 10, 0, random.nextInt(21) - 10));
            if (above.getY() <= level.getMinBuildHeight() || Math.abs(above.getY() - center.getY()) > 10) {
                continue;
            }
            double x = random.nextDouble();
            double z = random.nextDouble();
            BlockPos ground = above.below();
            double y = level.getBlockState(above).is(ArtilianBlocks.BLACK_POOL.get())
                    ? above.getY() + 0.875
                    : ground.getY() + level.getBlockState(ground)
                            .getCollisionShape(level, ground).max(Direction.Axis.Y, x, z);
            if (Double.isInfinite(y)) {
                continue;
            }
            SimpleParticleType splash = random.nextFloat() < red
                    ? ArtilianParticles.RED_SPLASH.get()
                    : ArtilianParticles.RAIN_SPLASH.get();
            level.addParticle(splash, above.getX() + x, y + 0.06, above.getZ() + z, 0.0, 0.0, 0.0);
        }
        return true;
    }
}
