package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.registry.ArtilianEffects;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import org.joml.Vector3f;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side 2-piece and 4-piece passive, visual, and reactive armor set bonuses across all
 * Artilian armor sets (Sunsteel, Starlight, Prismatic, Dragonscale, Watcherglass, Twin-Star).
 *
 * <p>All offensive damage/knockback/debuff skills filter strictly through {@link KidSafeTargets},
 * place zero fire blocks, break zero blocks, and only place {@code minecraft:light} in air.
 */
public final class ArmorSetBonuses {
    public static final int SOLAR_NOVA_COOLDOWN_TICKS = 200;
    public static final double SOLAR_NOVA_RADIUS = 5.0;
    public static final float SOLAR_NOVA_DAMAGE = 5.0F;

    public static final int METEOR_SLAM_COOLDOWN_TICKS = 140;
    public static final double METEOR_SLAM_RADIUS = 5.5;
    public static final float METEOR_SLAM_DAMAGE = 6.0F;

    public static final int PRISM_ZAP_INTERVAL_TICKS = 30;
    public static final double PRISM_ZAP_RADIUS = 5.5;
    public static final float PRISM_ZAP_DAMAGE = 3.5F;

    public static final int PRISM_DOME_COOLDOWN_TICKS = 140;
    public static final double PRISM_DOME_RADIUS = 5.0;
    public static final float PRISM_DOME_DAMAGE = 5.5F;

    public static final int DRAGON_VORTEX_COOLDOWN_TICKS = 200;
    public static final double DRAGON_VORTEX_RADIUS = 6.0;
    public static final float DRAGON_VORTEX_DAMAGE = 7.0F;
    public static final double DRAGON_PET_PROTECT_RADIUS = 10.0;

    public static final double HUNTER_SENSE_RADIUS = 20.0;
    public static final int SNEAK_TO_HIDE_TICKS = 30;
    public static final int HIDE_AFTER_ATTACK_TICKS = 60;
    public static final int HUNDRED_EYES_COOLDOWN_TICKS = 200;
    public static final double HUNDRED_EYES_RADIUS = 6.0;
    public static final float HUNDRED_EYES_DAMAGE = 7.0F;
    public static final int HUNDRED_EYES_HIDE_TICKS = 60;

    public static final int TWIN_STAR_SUPERNOVA_COOLDOWN_TICKS = 200;
    public static final double TWIN_STAR_SUPERNOVA_RADIUS = 7.0;
    public static final float TWIN_STAR_SUPERNOVA_DAMAGE = 8.0F;
    public static final float TWIN_STAR_SUPERNOVA_HEAL = 4.0F;

    private static final DustParticleOptions GOLD_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.18F), 1.25F);
    private static final DustParticleOptions CYAN_DUST =
            new DustParticleOptions(new Vector3f(0.22F, 0.85F, 0.85F), 1.25F);
    private static final DustParticleOptions VIOLET_DUST =
            new DustParticleOptions(new Vector3f(0.68F, 0.32F, 0.98F), 1.3F);
    private static final DustParticleOptions EMERALD_DUST =
            new DustParticleOptions(new Vector3f(0.13F, 0.77F, 0.37F), 1.35F);
    private static final DustParticleOptions AMBER_DUST =
            new DustParticleOptions(new Vector3f(0.98F, 0.45F, 0.09F), 1.35F);
    private static final DustParticleOptions[] RAINBOW_DUST = new DustParticleOptions[] {
            new DustParticleOptions(new Vector3f(0.96F, 0.24F, 0.24F), 1.3F),
            new DustParticleOptions(new Vector3f(0.98F, 0.62F, 0.16F), 1.3F),
            new DustParticleOptions(new Vector3f(0.98F, 0.88F, 0.22F), 1.3F),
            new DustParticleOptions(new Vector3f(0.22F, 0.85F, 0.75F), 1.3F),
            new DustParticleOptions(new Vector3f(0.65F, 0.34F, 0.96F), 1.3F)
    };

    private record LightKey(ResourceKey<Level> dimension, BlockPos pos) {}

    private static final Map<UUID, LightKey> WALKING_SUN_LIGHTS = new ConcurrentHashMap<>();
    private static final Set<UUID> COMET_DIVING = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> SOLAR_NOVA_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> METEOR_SLAM_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PRISM_DOME_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PRISM_ZAP_NEXT_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> DRAGON_VORTEX_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HUNDRED_EYES_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    /** When each sneaking Watcherglass wearer may become Unseen. */
    private static final Map<UUID, Long> HIDE_AT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> TWIN_STAR_SUPERNOVA_COOLDOWN_UNTIL = new ConcurrentHashMap<>();

    /** Regeneration I heals every 50 ticks, so an effect has to run that long between refreshes. */
    private static final int EFFECT_REFRESH_AFTER_TICKS = 50;

    private ArmorSetBonuses() {}

    /**
     * Applies all active 2-piece and 4-piece armor passive/visual effects on server player tick.
     */
    public static void tickPlayerArmor(Player player) {
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!player.isAlive()) {
            clearWalkingSunLight(player);
            COMET_DIVING.remove(player.getUUID());
            return;
        }

        long gameTime = level.getGameTime();
        boolean isMoving = isMovingHorizontally(player);

        // 1. Sunsteel: 2pc Walking Sun (air-only light + golden trail)
        if (ArtilianArmorItem.hasTwoPieceSet(player, "sunsteel")) {
            updateWalkingSunLight(level, player);
            if (isMoving && gameTime % 2 == 0) {
                level.sendParticles(ParticleTypes.WAX_ON, player.getX(), player.getY() + 0.35, player.getZ(),
                        2, 0.25, 0.15, 0.25, 0.01);
                level.sendParticles(GOLD_DUST, player.getX(), player.getY() + 0.2, player.getZ(),
                        2, 0.22, 0.1, 0.22, 0.01);
            }
        } else {
            clearWalkingSunLight(player);
        }

        // 2. Starlight: 2pc Jump Boost II; 4pc Comet Dive when sneaking mid-air
        if (ArtilianArmorItem.hasTwoPieceSet(player, "starlight")) {
            refreshEffect(player, MobEffects.JUMP, 60, 1);
            if (ArtilianArmorItem.hasFullSet(player, "starlight")
                    && !player.onGround()
                    && !player.isInWater()
                    && player.isShiftKeyDown()) {
                COMET_DIVING.add(player.getUUID());
                Vec3 vel = player.getDeltaMovement();
                if (vel.y > -0.65) {
                    player.setDeltaMovement(vel.x, -0.65, vel.z);
                    player.hurtMarked = true;
                }
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.4, player.getZ(),
                        2, 0.18, 0.18, 0.18, 0.02);
                level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 0.6, player.getZ(),
                        3, 0.22, 0.25, 0.22, 0.04);
            } else if (player.onGround()) {
                COMET_DIVING.remove(player.getUUID());
            }
        } else {
            COMET_DIVING.remove(player.getUUID());
        }

        // 3. Prismatic: 2pc Fire Resistance + rainbow sprint ribbon; 4pc Orbiting Prism Crystals + auto-zap
        if (ArtilianArmorItem.hasTwoPieceSet(player, "prismatic")) {
            refreshEffect(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            if (isMoving && gameTime % 2 == 0) {
                DustParticleOptions rainbow = RAINBOW_DUST[(int) ((gameTime / 2) % RAINBOW_DUST.length)];
                level.sendParticles(rainbow, player.getX(), player.getY() + 0.25, player.getZ(),
                        3, 0.25, 0.15, 0.25, 0.01);
                level.sendParticles(ParticleTypes.GLOW, player.getX(), player.getY() + 0.5, player.getZ(),
                        1, 0.2, 0.2, 0.2, 0.01);
            }
            if (ArtilianArmorItem.hasFullSet(player, "prismatic")) {
                if (gameTime % 4 == 0) {
                    renderOrbitingPrismCrystals(level, player, gameTime);
                }
                tickPrismaticCrystalZap(level, player);
            }
        }

        // 4. Dragonscale: 2pc Fire Resistance + Dragon Wings Glide; 4pc Strength I
        if (ArtilianArmorItem.hasTwoPieceSet(player, "dragonscale")) {
            refreshEffect(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            if (!player.onGround()) {
                if (gameTime % 2 == 0) {
                    renderDragonWings(level, player);
                }
                if (player.isShiftKeyDown() && !player.isInWater()) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25, 0, true, false, true));
                    Vec3 vel = player.getDeltaMovement();
                    if (vel.y < -0.18) {
                        player.setDeltaMovement(vel.x, -0.18, vel.z);
                        player.hurtMarked = true;
                    }
                    if (gameTime % 15 == 0) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.35F, 1.15F);
                    }
                }
            }
            if (ArtilianArmorItem.hasFullSet(player, "dragonscale")) {
                refreshEffect(player, MobEffects.DAMAGE_BOOST, 60, 0);
            }
        }

        // 5. Watcherglass: 2pc Night Vision + hunters glow; 4pc Speed I + sneak to become Unseen
        if (ArtilianArmorItem.hasTwoPieceSet(player, WatcherglassAbilities.SET)) {
            refreshEffect(player, MobEffects.NIGHT_VISION, 260, 0);
            if (gameTime % 10 == 0) {
                senseHunters(level, player, gameTime % 60 == 0);
            }
        }
        if (ArtilianArmorItem.hasFullSet(player, WatcherglassAbilities.SET)) {
            refreshEffect(player, MobEffects.MOVEMENT_SPEED, 60, 0);
            tickSneakToHide(level, player, gameTime);
        } else {
            HIDE_AT.remove(player.getUUID());
        }

        // 6. Twin-Star: 2pc Night Vision + Fire Resistance + Halo + Sibling Tether; 4pc Strength I + Regen I
        if (ArtilianArmorItem.hasTwoPieceSet(player, "twin_star")) {
            refreshEffect(player, MobEffects.NIGHT_VISION, 260, 0);
            refreshEffect(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            if (gameTime % 4 == 0) {
                renderTwinStarHalo(level, player, gameTime);
            }
            if (gameTime % 8 == 0) {
                renderSiblingTether(level, player);
            }
            if (ArtilianArmorItem.hasFullSet(player, "twin_star")) {
                refreshEffect(player, MobEffects.DAMAGE_BOOST, 60, 0);
                refreshEffect(player, MobEffects.REGENERATION, 60, 0);
            }
        }
    }

    /**
     * Whether the player is actually walking. A real player's movement comes from their client and only shows up
     * in {@code getKnownMovement()}; the server-side velocity stays near zero.
     */
    public static boolean isMovingHorizontally(Player player) {
        return player.getKnownMovement().horizontalDistanceSqr() > 0.002;
    }

    /**
     * Tops up a set-bonus effect once {@link #EFFECT_REFRESH_AFTER_TICKS} ticks have run off it. Re-adding it every
     * tick would send a packet every tick, and Regeneration would never count down to its heal.
     */
    private static void refreshEffect(Player player, Holder<MobEffect> effect, int duration, int amplifier) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null
                || current.getAmplifier() < amplifier
                || current.endsWithin(duration - EFFECT_REFRESH_AFTER_TICKS)) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
        }
    }

    /** Handles Starlight 2pc jump burst and Twin-Star 4pc Shift+Jump Supernova trigger. */
    public static void handleJump(ServerLevel level, Player player) {
        if (ArtilianArmorItem.hasTwoPieceSet(player, "starlight")) {
            for (int i = 0; i < 12; i++) {
                double angle = (Math.PI * 2.0 * i) / 12.0;
                double px = player.getX() + Math.cos(angle) * 0.9;
                double pz = player.getZ() + Math.sin(angle) * 0.9;
                level.sendParticles(ParticleTypes.END_ROD, px, player.getY() + 0.1, pz, 1, 0.03, 0.04, 0.03, 0.01);
                level.sendParticles(CYAN_DUST, px, player.getY() + 0.12, pz, 1, 0.04, 0.03, 0.04, 0.01);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5F, 1.35F);
        }
        if (player.isShiftKeyDown() && ArtilianArmorItem.hasFullSet(player, "twin_star")) {
            triggerTwinStarSupernova(level, player);
        }
    }

    /** Handles Starlight 2pc fall-damage reduction and 4pc Meteor Slam landing. */
    public static void handleFall(LivingFallEvent event, ServerLevel level, Player player) {
        boolean diving = COMET_DIVING.remove(player.getUUID());
        if (diving && ArtilianArmorItem.hasFullSet(player, "starlight")) {
            if (triggerMeteorSlam(level, player)) {
                event.setDamageMultiplier(0.0F);
                return;
            }
        }
        if (ArtilianArmorItem.hasTwoPieceSet(player, "starlight")) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 0.5F);
            if (event.getDistance() >= 2.0F) {
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.15, player.getZ(),
                        10, 0.45, 0.1, 0.45, 0.04);
                level.sendParticles(CYAN_DUST, player.getX(), player.getY() + 0.15, player.getZ(),
                        12, 0.5, 0.1, 0.5, 0.02);
            }
        }
    }

    /** Handles reactive 4-piece triggers when a player or nearby owned pet takes incoming damage. */
    public static void handleIncomingDamage(ServerLevel level, LivingEntity victim) {
        if (victim instanceof Player wearer) {
            if (ArtilianArmorItem.hasFullSet(wearer, "sunsteel")) {
                triggerSolarNova(level, wearer);
            }
            if (ArtilianArmorItem.hasFullSet(wearer, "prismatic")) {
                triggerPrismFireworkDome(level, wearer);
            }
            if (ArtilianArmorItem.hasFullSet(wearer, "dragonscale")) {
                triggerDragonVortex(level, wearer);
            }
            if (ArtilianArmorItem.hasFullSet(wearer, WatcherglassAbilities.SET)) {
                triggerHundredEyes(level, wearer);
            }
            if (ArtilianArmorItem.hasFullSet(wearer, "twin_star")) {
                triggerTwinStarSupernova(level, wearer);
            }
        } else if (victim instanceof ArtilianPetEntity pet && pet.getOwnerUUID() != null) {
            AABB search = pet.getBoundingBox().inflate(DRAGON_PET_PROTECT_RADIUS);
            for (Player nearby : level.getEntitiesOfClass(Player.class, search)) {
                if (pet.getOwnerUUID().equals(nearby.getUUID())
                        && ArtilianArmorItem.hasFullSet(nearby, "dragonscale")) {
                    triggerDragonVortex(level, nearby);
                }
            }
        }
    }

    /** Sunsteel 4-piece: golden flame + firework shockwave launching hostiles back & granting Absorption II. */
    public static boolean triggerSolarNova(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "sunsteel")) {
            return false;
        }
        if (!tryStartCooldown(SOLAR_NOVA_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(), SOLAR_NOVA_COOLDOWN_TICKS)) {
            return false;
        }

        wearer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        wearer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0 * i) / 24.0;
            double px = wearer.getX() + Math.cos(angle) * 2.2;
            double pz = wearer.getZ() + Math.sin(angle) * 2.2;
            level.sendParticles(ParticleTypes.FLAME, px, wearer.getY(0.5), pz, 2, 0.25, 0.15, 0.25, 0.08);
            level.sendParticles(ParticleTypes.FIREWORK, px, wearer.getY(0.7), pz, 1, 0.2, 0.2, 0.2, 0.12);
            level.sendParticles(ParticleTypes.GLOW, px, wearer.getY(0.5), pz, 1, 0.15, 0.15, 0.15, 0.02);
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9F, 1.15F);
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.85F, 1.1F);

        AABB box = wearer.getBoundingBox().inflate(SOLAR_NOVA_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (KidSafeTargets.isValidOffensiveTarget(wearer, target)) {
                target.hurt(level.damageSources().playerAttack(wearer), SOLAR_NOVA_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                knockOutward(wearer, target, 0.85, 0.35);
            }
        }
        return true;
    }

    /** Starlight 4-piece: cyan-violet galaxy shockwave floating hostiles with Levitation II. */
    public static boolean triggerMeteorSlam(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "starlight")) {
            return false;
        }
        if (!tryStartCooldown(METEOR_SLAM_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(), METEOR_SLAM_COOLDOWN_TICKS)) {
            return false;
        }

        wearer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0));
        level.sendParticles(ParticleTypes.SONIC_BOOM, wearer.getX(), wearer.getY(0.4), wearer.getZ(),
                1, 0.0, 0.0, 0.0, 0.0);
        for (int i = 0; i < 28; i++) {
            double angle = (Math.PI * 2.0 * i) / 28.0;
            double px = wearer.getX() + Math.cos(angle) * 2.8;
            double pz = wearer.getZ() + Math.sin(angle) * 2.8;
            level.sendParticles(ParticleTypes.END_ROD, px, wearer.getY() + 0.25, pz, 2, 0.15, 0.2, 0.15, 0.06);
            level.sendParticles(ParticleTypes.PORTAL, px, wearer.getY() + 0.5, pz, 2, 0.2, 0.2, 0.2, 0.08);
            level.sendParticles(i % 2 == 0 ? CYAN_DUST : VIOLET_DUST, px, wearer.getY() + 0.2, pz, 1, 0.1, 0.1, 0.1, 0.01);
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6F, 1.3F);
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.1F);

        AABB box = wearer.getBoundingBox().inflate(METEOR_SLAM_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (KidSafeTargets.isValidOffensiveTarget(wearer, target)) {
                target.hurt(level.damageSources().playerAttack(wearer), METEOR_SLAM_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 1));
                knockOutward(wearer, target, 0.55, 0.3);
            }
        }
        return true;
    }

    /** Prismatic 4-piece: orbiting crystals auto-zap the nearest valid hostile every 30 ticks. */
    public static boolean tickPrismaticCrystalZap(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "prismatic")) {
            return false;
        }
        long gameTime = level.getGameTime();
        Long nextTick = PRISM_ZAP_NEXT_TICK.get(wearer.getUUID());
        if (nextTick != null && gameTime < nextTick) {
            return false;
        }

        AABB box = wearer.getBoundingBox().inflate(PRISM_ZAP_RADIUS);
        LivingEntity nearest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!KidSafeTargets.isValidOffensiveTarget(wearer, candidate)) {
                continue;
            }
            double distSq = wearer.distanceToSqr(candidate);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                nearest = candidate;
            }
        }
        if (nearest == null) {
            return false;
        }

        PRISM_ZAP_NEXT_TICK.put(wearer.getUUID(), gameTime + PRISM_ZAP_INTERVAL_TICKS);
        drawBeam(level, wearer.getEyePosition().subtract(0, 0.25, 0), nearest.getEyePosition(),
                RAINBOW_DUST[(int) (gameTime % RAINBOW_DUST.length)], 8);
        nearest.hurt(level.damageSources().playerAttack(wearer), PRISM_ZAP_DAMAGE);
        nearest.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        knockOutward(wearer, nearest, 0.4, 0.2);
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.5F);
        return true;
    }

    /** Prismatic 4-piece: reactive rainbow firework dome on incoming damage. */
    public static boolean triggerPrismFireworkDome(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "prismatic")) {
            return false;
        }
        if (!tryStartCooldown(PRISM_DOME_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(), PRISM_DOME_COOLDOWN_TICKS)) {
            return false;
        }

        for (int i = 0; i < 25; i++) {
            double angle = (Math.PI * 2.0 * i) / 25.0;
            double px = wearer.getX() + Math.cos(angle) * 2.4;
            double pz = wearer.getZ() + Math.sin(angle) * 2.4;
            DustParticleOptions rainbow = RAINBOW_DUST[i % RAINBOW_DUST.length];
            level.sendParticles(rainbow, px, wearer.getY(0.65), pz, 2, 0.2, 0.35, 0.2, 0.02);
            level.sendParticles(ParticleTypes.FIREWORK, px, wearer.getY(0.8), pz, 1, 0.2, 0.2, 0.2, 0.14);
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 0.9F, 1.2F);

        AABB box = wearer.getBoundingBox().inflate(PRISM_DOME_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (KidSafeTargets.isValidOffensiveTarget(wearer, target)) {
                target.hurt(level.damageSources().playerAttack(wearer), PRISM_DOME_DAMAGE);
                target.igniteForSeconds(2.0F);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                knockOutward(wearer, target, 0.7, 0.3);
            }
        }
        return true;
    }

    /** Dragonscale 4-piece: swirling Dragon's Breath Vortex protecting wearer, Chester, and pets. */
    public static boolean triggerDragonVortex(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "dragonscale")) {
            return false;
        }
        if (!tryStartCooldown(DRAGON_VORTEX_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(), DRAGON_VORTEX_COOLDOWN_TICKS)) {
            return false;
        }

        for (int i = 0; i < 28; i++) {
            double angle = (Math.PI * 2.0 * i) / 28.0;
            double px = wearer.getX() + Math.cos(angle) * 2.6;
            double pz = wearer.getZ() + Math.sin(angle) * 2.6;
            level.sendParticles(ParticleTypes.DRAGON_BREATH, px, wearer.getY(0.55), pz, 2, 0.15, 0.45, 0.15, 0.03);
            level.sendParticles(ParticleTypes.FLAME, px, wearer.getY(0.35), pz, 1, 0.1, 0.2, 0.1, 0.04);
            level.sendParticles(EMERALD_DUST, px, wearer.getY(0.75), pz, 1, 0.1, 0.2, 0.1, 0.01);
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.75F, 1.15F);

        wearer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
        AABB box = wearer.getBoundingBox().inflate(DRAGON_VORTEX_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (isFriendlyCoopAlly(wearer, target)) {
                target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
            } else if (KidSafeTargets.isValidOffensiveTarget(wearer, target)) {
                target.hurt(level.damageSources().playerAttack(wearer), DRAGON_VORTEX_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                knockOutward(wearer, target, 0.85, 0.32);
            }
        }
        return true;
    }

    /** Watcherglass 2-piece: whatever is hunting you glows through walls, and clicks if it is behind you. */
    private static void senseHunters(ServerLevel level, Player player, boolean mayClick) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(HUNTER_SENSE_RADIUS))) {
            if (mob.getTarget() != player || !KidSafeTargets.isValidOffensiveTarget(player, mob)) {
                continue;
            }
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
            if (mayClick && player instanceof ServerPlayer wearer && !WatcherglassAbilities.isFacing(player, mob)) {
                wearer.connection.send(new ClientboundSoundPacket(
                        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SCULK_CLICKING), SoundSource.PLAYERS,
                        mob.getX(), mob.getEyeY(), mob.getZ(), 0.5F, 0.8F, level.random.nextLong()));
                mayClick = false;
            }
        }
    }

    /** Watcherglass 4-piece: sneaking for 1.5 seconds makes the wearer Unseen for as long as they keep sneaking. */
    private static void tickSneakToHide(ServerLevel level, Player player, long gameTime) {
        UUID id = player.getUUID();
        long hideAt = HIDE_AT.getOrDefault(id, gameTime + SNEAK_TO_HIDE_TICKS);
        if (!player.isShiftKeyDown()) {
            if (hideAt - gameTime <= SNEAK_TO_HIDE_TICKS) {
                HIDE_AT.remove(id);
            }
            return;
        }
        HIDE_AT.put(id, hideAt);
        MobEffectInstance unseen = player.getEffect(ArtilianEffects.UNSEEN);
        if (gameTime >= hideAt && (unseen == null || unseen.endsWithin(20))) {
            Unseen.hide(level, player, 60);
        }
    }

    /** After an attack the wearer has to sneak for longer before they are Unseen again. */
    static void startWaitingToHide(Player attacker) {
        if (ArtilianArmorItem.hasFullSet(attacker, WatcherglassAbilities.SET)) {
            HIDE_AT.put(attacker.getUUID(), attacker.level().getGameTime() + HIDE_AFTER_ATTACK_TICKS);
        }
    }

    /** Watcherglass 4-piece: eyes open all around the wearer. Foes are hurt and held, and the wearer slips away. */
    public static boolean triggerHundredEyes(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, WatcherglassAbilities.SET)
                || !tryStartCooldown(HUNDRED_EYES_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(),
                        HUNDRED_EYES_COOLDOWN_TICKS)) {
            return false;
        }
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0 * i / 8.0;
            Vec3 out = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            WatcherglassAbilities.openEye(level, wearer.position().add(out.scale(2.4)).add(0, 0.8 + (i % 2) * 0.9, 0), out);
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 0.6F);
        for (LivingEntity foe : WatcherglassAbilities.foesNear(level, wearer, wearer.position(), HUNDRED_EYES_RADIUS)) {
            foe.hurt(level.damageSources().playerAttack(wearer), HUNDRED_EYES_DAMAGE);
            WatcherglassAbilities.hold(foe, 40);
        }
        wearer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
        Unseen.hide(level, wearer, HUNDRED_EYES_HIDE_TICKS);
        return true;
    }

    /** Twin-Star 4-piece: double-helix Supernova Sanctuary healing/buffing allies & blasting hostiles. */
    public static boolean triggerTwinStarSupernova(ServerLevel level, Player wearer) {
        if (!ArtilianArmorItem.hasFullSet(wearer, "twin_star")) {
            return false;
        }
        if (!tryStartCooldown(TWIN_STAR_SUPERNOVA_COOLDOWN_UNTIL, wearer.getUUID(), level.getGameTime(),
                TWIN_STAR_SUPERNOVA_COOLDOWN_TICKS)) {
            return false;
        }

        for (int i = 0; i < 32; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            double height = (i / 32.0) * 3.2;
            double px1 = wearer.getX() + Math.cos(angle) * 2.4;
            double pz1 = wearer.getZ() + Math.sin(angle) * 2.4;
            double px2 = wearer.getX() + Math.cos(angle + Math.PI) * 2.4;
            double pz2 = wearer.getZ() + Math.sin(angle + Math.PI) * 2.4;
            level.sendParticles(VIOLET_DUST, px1, wearer.getY() + height, pz1, 1, 0.08, 0.08, 0.08, 0.01);
            level.sendParticles(GOLD_DUST, px2, wearer.getY() + height, pz2, 1, 0.08, 0.08, 0.08, 0.01);
            if (i % 4 == 0) {
                level.sendParticles(ParticleTypes.FIREWORK, px1, wearer.getY() + height, pz1, 1, 0.1, 0.1, 0.1, 0.08);
                level.sendParticles(ParticleTypes.HEART, px2, wearer.getY() + height + 0.3, pz2, 1, 0.2, 0.1, 0.2, 0.02);
            }
        }
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.25F);
        level.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 0.85F, 1.15F);

        wearer.heal(TWIN_STAR_SUPERNOVA_HEAL);
        wearer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 1));
        wearer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));

        AABB box = wearer.getBoundingBox().inflate(TWIN_STAR_SUPERNOVA_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (isFriendlyCoopAlly(wearer, target)) {
                target.heal(TWIN_STAR_SUPERNOVA_HEAL);
                target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 1));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
            } else if (KidSafeTargets.isValidOffensiveTarget(wearer, target)) {
                target.hurt(level.damageSources().playerAttack(wearer), TWIN_STAR_SUPERNOVA_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                knockOutward(wearer, target, 1.0, 0.38);
            }
        }
        return true;
    }

    /** Removes any Walking Sun temporary light block owned by {@code player}. */
    public static void clearWalkingSunLight(Player player) {
        LightKey previous = WALKING_SUN_LIGHTS.remove(player.getUUID());
        if (previous == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        ServerLevel prevLevel = server != null ? server.getLevel(previous.dimension()) : null;
        if (prevLevel == null && player.level() instanceof ServerLevel local && local.dimension().equals(previous.dimension())) {
            prevLevel = local;
        }
        if (prevLevel != null && prevLevel.isLoaded(previous.pos())
                && prevLevel.getBlockState(previous.pos()).is(Blocks.LIGHT)) {
            prevLevel.removeBlock(previous.pos(), false);
        }
    }

    private static void updateWalkingSunLight(ServerLevel level, Player player) {
        LightKey previous = WALKING_SUN_LIGHTS.get(player.getUUID());
        BlockPos feet = player.blockPosition();
        if (previous != null && previous.dimension().equals(level.dimension())
                && (previous.pos().equals(feet.above()) || previous.pos().equals(feet))
                && level.getBlockState(previous.pos()).is(Blocks.LIGHT)) {
            // Our own light isn't air, so searching again would bounce it between head and feet every tick.
            return;
        }
        BlockPos desired = chooseAirLightPos(level, feet);
        if (desired == null) {
            clearWalkingSunLight(player);
            return;
        }
        clearWalkingSunLight(player);
        BlockState targetState = level.getBlockState(desired);
        if (targetState.isAir() && level.getBlockEntity(desired) == null) {
            level.setBlock(desired, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14), 3);
            WALKING_SUN_LIGHTS.put(player.getUUID(), new LightKey(level.dimension(), desired.immutable()));
        }
    }

    private static BlockPos chooseAirLightPos(ServerLevel level, BlockPos feetPos) {
        BlockPos headPos = feetPos.above();
        if (level.getBlockState(headPos).isAir() && level.getBlockEntity(headPos) == null) {
            return headPos;
        }
        if (level.getBlockState(feetPos).isAir() && level.getBlockEntity(feetPos) == null) {
            return feetPos;
        }
        return null;
    }

    private static void renderOrbitingPrismCrystals(ServerLevel level, Player player, long gameTime) {
        double baseAngle = gameTime * 0.16;
        for (int i = 0; i < 3; i++) {
            double angle = baseAngle + (Math.PI * 2.0 * i) / 3.0;
            double px = player.getX() + Math.cos(angle) * 1.15;
            double py = player.getY(0.55) + Math.sin(gameTime * 0.12 + i) * 0.22;
            double pz = player.getZ() + Math.sin(angle) * 1.15;
            DustParticleOptions rainbow = RAINBOW_DUST[(int) ((gameTime / 4 + i) % RAINBOW_DUST.length)];
            level.sendParticles(rainbow, px, py, pz, 1, 0.02, 0.02, 0.02, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private static void renderDragonWings(ServerLevel level, Player player) {
        double yawRad = Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad)).normalize();
        Vec3 right = new Vec3(forward.z, 0, -forward.x).normalize();
        Vec3 backBase = player.position().add(0, 1.15, 0).subtract(forward.scale(0.35));

        for (int side = -1; side <= 1; side += 2) {
            for (int step = 1; step <= 4; step++) {
                double span = step * 0.42;
                double lift = Math.sin((step / 4.0) * Math.PI * 0.7) * 0.55;
                Vec3 wingPoint = backBase.add(right.scale(side * span)).add(0, lift, 0).subtract(forward.scale(step * 0.1));
                DustParticleOptions dust = step <= 2 ? EMERALD_DUST : AMBER_DUST;
                level.sendParticles(dust, wingPoint.x, wingPoint.y, wingPoint.z, 1, 0.03, 0.03, 0.03, 0.0);
                if (step == 4) {
                    level.sendParticles(ParticleTypes.FLAME, wingPoint.x, wingPoint.y, wingPoint.z, 1, 0.02, 0.02, 0.02, 0.01);
                }
            }
        }
    }

    private static void renderTwinStarHalo(ServerLevel level, Player player, long gameTime) {
        double baseAngle = gameTime * 0.14;
        for (int i = 0; i < 4; i++) {
            double angle = baseAngle + (Math.PI * 0.5 * i);
            double px = player.getX() + Math.cos(angle) * 0.65;
            double py = player.getY() + player.getBbHeight() + 0.35;
            double pz = player.getZ() + Math.sin(angle) * 0.65;
            level.sendParticles(i % 2 == 0 ? GOLD_DUST : VIOLET_DUST, px, py, pz, 1, 0.01, 0.01, 0.01, 0.0);
        }
    }

    private static void renderSiblingTether(ServerLevel level, Player player) {
        AABB box = player.getBoundingBox().inflate(10.0);
        Vec3 start = player.getEyePosition().subtract(0, 0.3, 0);
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (isFriendlyCoopAlly(player, ally)) {
                drawBeam(level, start, ally.getEyePosition(), GOLD_DUST, 6);
            }
        }
    }

    private static void drawBeam(ServerLevel level, Vec3 from, Vec3 to, DustParticleOptions dust, int steps) {
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / (double) (steps + 1);
            Vec3 p = from.lerp(to, t);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(dust, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private static boolean isFriendlyCoopAlly(Player wearer, LivingEntity target) {
        if (target == wearer || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        return AbilityTargets.isFriendlyAlly(target);
    }

    private static void knockOutward(Player center, LivingEntity target, double horiz, double vert) {
        double dx = target.getX() - center.getX();
        double dz = target.getZ() - center.getZ();
        double dist = Math.hypot(dx, dz);
        double dirX = dist > 1.0E-4 ? dx / dist : 1.0;
        double dirZ = dist > 1.0E-4 ? dz / dist : 0.0;
        target.push(dirX * horiz, vert, dirZ * horiz);
        target.hurtMarked = true;
    }

    private static boolean tryStartCooldown(Map<UUID, Long> map, UUID playerId, long gameTime, int cooldownTicks) {
        Long until = map.get(playerId);
        if (until != null && gameTime < until) {
            return false;
        }
        map.put(playerId, gameTime + cooldownTicks);
        return true;
    }

    /** Clears all tracked cooldowns/lights for tests or player cleanup. */
    public static void clearPlayerState(Player player) {
        clearWalkingSunLight(player);
        UUID id = player.getUUID();
        COMET_DIVING.remove(id);
        SOLAR_NOVA_COOLDOWN_UNTIL.remove(id);
        METEOR_SLAM_COOLDOWN_UNTIL.remove(id);
        PRISM_DOME_COOLDOWN_UNTIL.remove(id);
        PRISM_ZAP_NEXT_TICK.remove(id);
        DRAGON_VORTEX_COOLDOWN_UNTIL.remove(id);
        HUNDRED_EYES_COOLDOWN_UNTIL.remove(id);
        HIDE_AT.remove(id);
        TWIN_STAR_SUPERNOVA_COOLDOWN_UNTIL.remove(id);
    }

    /** Takes every Walking Sun light out of the world before it is saved. */
    static void removeWalkingSunLights(MinecraftServer server) {
        for (LightKey key : WALKING_SUN_LIGHTS.values()) {
            ServerLevel level = server.getLevel(key.dimension());
            if (level != null && level.getBlockState(key.pos()).is(Blocks.LIGHT)) {
                level.removeBlock(key.pos(), false);
            }
        }
        WALKING_SUN_LIGHTS.clear();
    }

    /** Forgets all per-player state when the server stops. */
    static void clearState() {
        WALKING_SUN_LIGHTS.clear();
        COMET_DIVING.clear();
        SOLAR_NOVA_COOLDOWN_UNTIL.clear();
        METEOR_SLAM_COOLDOWN_UNTIL.clear();
        PRISM_DOME_COOLDOWN_UNTIL.clear();
        PRISM_ZAP_NEXT_TICK.clear();
        DRAGON_VORTEX_COOLDOWN_UNTIL.clear();
        HUNDRED_EYES_COOLDOWN_UNTIL.clear();
        HIDE_AT.clear();
        TWIN_STAR_SUPERNOVA_COOLDOWN_UNTIL.clear();
    }
}
