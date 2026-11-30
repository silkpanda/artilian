package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.mana.ManaService;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side Solar / Paladin ability service for all five Sunsteel items.
 * Every offensive skill filters targets through {@link KidSafeTargets}, Mana costs go through
 * {@link ManaService}, and temporary Sun-Lantern motes &amp; Sun-Bridge tiles only ever occupy air blocks.
 */
public final class SunsteelAbilities {
    public static final int SOLAR_GUARD_MANA = 15;
    public static final int SOLAR_GUARD_COOLDOWN = 60;
    public static final int SOLAR_GUARD_DURATION_TICKS = 60;
    public static final float SOLAR_GUARD_COUNTER_DAMAGE = 6.0F;

    public static final int SUN_LANTERN_MANA = 10;
    public static final int SUN_LANTERN_COOLDOWN = 80;
    public static final double SUN_LANTERN_RANGE = 16.0;
    public static final int SOLAR_FLARE_DURATION_TICKS = 600;
    public static final int SOLAR_FLARE_LIGHT_LEVEL = 15;

    public static final int SUNLIT_MINING_HASTE_TICKS = 60;

    public static final int SPRINGBOARD_SLAM_MANA = 15;
    public static final int SPRINGBOARD_SLAM_COOLDOWN = 80;
    public static final double SPRINGBOARD_SLAM_RANGE = 4.0;
    public static final float SPRINGBOARD_SLAM_DAMAGE = 6.0F;
    public static final int SPRINGBOARD_SLAM_SLOW_TICKS = 60;

    public static final int WARM_SCOOP_SPEED_TICKS = 50;
    public static final double WARM_SCOOP_PULL_RADIUS = 3.0;

    public static final int SUN_BRIDGE_MANA = 15;
    public static final int SUN_BRIDGE_COOLDOWN = 90;
    public static final int SUN_BRIDGE_LENGTH = 5;
    public static final int SUN_BRIDGE_DURATION_TICKS = 120;

    public static final int SUN_SPROUT_MANA = 15;
    public static final int SUN_SPROUT_COOLDOWN = 80;

    private record BlockKey(ResourceKey<Level> dimension, BlockPos pos) {}

    private record PendingDropPull(ResourceKey<Level> dimension, UUID minerId, BlockPos pos) {}

    private static final Map<UUID, Long> SOLAR_GUARD_UNTIL = new ConcurrentHashMap<>();
    private static final Map<BlockKey, Long> TEMPORARY_LIGHTS = new ConcurrentHashMap<>();
    private static final Map<BlockKey, Long> TEMPORARY_BRIDGES = new ConcurrentHashMap<>();
    private static final List<PendingDropPull> PENDING_DROP_PULLS = new ArrayList<>();

    private SunsteelAbilities() {}

    /** Consumes Mana for an ability in Survival (with Twin-Star 4-piece -25% discount), or succeeds freely in Creative. */
    public static boolean consumeAbilityMana(Player player, int cost) {
        if (player.isCreative()) {
            return true;
        }
        int effectiveCost = ArtilianArmorItem.hasFullSet(player, "twin_star")
                ? Math.max(1, (int) Math.round(cost * 0.75))
                : cost;
        return ManaService.tryConsumeMana(player, effectiveCost);
    }

    /**
     * Sunsteel Sword active: raises a 3s golden Solar Guard (Absorption II + Resistance I)
     * that bounces back the next attacker with radiant sparks and counter damage.
     */
    public static boolean castSolarGuard(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!consumeAbilityMana(player, SOLAR_GUARD_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, SOLAR_GUARD_COOLDOWN);

        SOLAR_GUARD_UNTIL.put(player.getUUID(), level.getGameTime() + SOLAR_GUARD_DURATION_TICKS);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, SOLAR_GUARD_DURATION_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SOLAR_GUARD_DURATION_TICKS, 0));

        for (int i = 0; i < 14; i++) {
            double angle = (Math.PI * 2.0 * i) / 14.0;
            double px = player.getX() + Math.cos(angle) * 1.1;
            double pz = player.getZ() + Math.sin(angle) * 1.1;
            level.sendParticles(ParticleTypes.WAX_ON, px, player.getY(0.6), pz, 2, 0.08, 0.15, 0.08, 0.01);
            level.sendParticles(ParticleTypes.FLAME, px, player.getY(0.45), pz, 1, 0.05, 0.08, 0.05, 0.01);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9F, 1.2F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
        return true;
    }

    /** True while {@code player} has an active Solar Guard barrier. */
    public static boolean hasSolarGuard(ServerLevel level, Player player) {
        Long until = SOLAR_GUARD_UNTIL.get(player.getUUID());
        return until != null && level.getGameTime() <= until;
    }

    /**
     * Reactive counter when a Solar Guarded player takes incoming damage: consumes the barrier
     * and bounces back a {@link KidSafeTargets}-valid hostile attacker.
     */
    public static boolean handleSolarGuardHit(ServerLevel level, Player defender, Entity attacker) {
        Long until = SOLAR_GUARD_UNTIL.get(defender.getUUID());
        if (until == null) {
            return false;
        }
        if (level.getGameTime() > until) {
            SOLAR_GUARD_UNTIL.remove(defender.getUUID(), until);
            return false;
        }
        SOLAR_GUARD_UNTIL.remove(defender.getUUID());

        if (!(attacker instanceof LivingEntity hostile) || !KidSafeTargets.isValidOffensiveTarget(defender, hostile)) {
            return false;
        }

        hostile.hurt(level.damageSources().playerAttack(defender), SOLAR_GUARD_COUNTER_DAMAGE);
        hostile.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));

        double rx = hostile.getX() - defender.getX();
        double rz = hostile.getZ() - defender.getZ();
        double horiz = Math.hypot(rx, rz);
        double dirX = horiz > 1.0E-4 ? rx / horiz : 1.0;
        double dirZ = horiz > 1.0E-4 ? rz / horiz : 0.0;
        hostile.setDeltaMovement(dirX * 0.85, Math.max(hostile.getDeltaMovement().y, 0.35), dirZ * 0.85);
        hostile.hurtMarked = true;
        hostile.hasImpulse = true;

        level.sendParticles(ParticleTypes.WAX_ON,
                hostile.getX(), hostile.getY(0.6), hostile.getZ(), 12, 0.3, 0.3, 0.3, 0.04);
        level.sendParticles(ParticleTypes.FLAME,
                hostile.getX(), hostile.getY(0.6), hostile.getZ(), 8, 0.25, 0.25, 0.25, 0.03);
        level.playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.45F);
        return true;
    }

    /** Sunsteel Pickaxe passive: mining ores or dark-cave pickaxe blocks (< light 8) grants Haste I (60t). */
    public static void onSunlitMining(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        boolean isOre = state.is(Tags.Blocks.ORES);
        boolean isDarkMine = state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                && level.getMaxLocalRawBrightness(pos) < 8;
        if (!isOre && !isDarkMine) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, SUNLIT_MINING_HASTE_TICKS, 0));
        level.sendParticles(ParticleTypes.WAX_ON,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                6, 0.25, 0.25, 0.25, 0.02);
    }

    /**
     * Sunsteel Pickaxe active: shoots a floating golden light orb up to 16 blocks along the look ray
     * (stopping before solid blocks), placing a temporary level-15 light mote in air only for 30s.
     */
    public static boolean castSunLantern(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        Vec3 origin = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        BlockPos bestAirPos = null;

        for (double step = 1.0; step <= SUN_LANTERN_RANGE; step += 0.5) {
            Vec3 point = origin.add(look.scale(step));
            BlockPos pos = BlockPos.containing(point);
            if (!level.isInWorldBounds(pos)) {
                break;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() || level.getBlockEntity(pos) != null) {
                break;
            }
            bestAirPos = pos.immutable();
            level.sendParticles(ParticleTypes.WAX_ON, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.01);
        }

        if (bestAirPos == null) {
            return false;
        }
        return castSolarFlare(level, player, item, bestAirPos);
    }

    /** Places a temporary level-15 {@code minecraft:light} mote at {@code targetPos} in air only (30s). */
    public static boolean castSolarFlare(ServerLevel level, Player player, Item item, BlockPos targetPos) {
        if (!level.isInWorldBounds(targetPos)
                || !level.getBlockState(targetPos).isAir()
                || level.getBlockEntity(targetPos) != null) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!consumeAbilityMana(player, SUN_LANTERN_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, SUN_LANTERN_COOLDOWN);

        BlockPos immutablePos = targetPos.immutable();
        level.setBlock(immutablePos,
                Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, SOLAR_FLARE_LIGHT_LEVEL), 3);
        TEMPORARY_LIGHTS.put(
                new BlockKey(level.dimension(), immutablePos),
                level.getGameTime() + SOLAR_FLARE_DURATION_TICKS);

        level.sendParticles(ParticleTypes.WAX_ON,
                immutablePos.getX() + 0.5, immutablePos.getY() + 0.5, immutablePos.getZ() + 0.5,
                10, 0.25, 0.25, 0.25, 0.03);
        level.sendParticles(ParticleTypes.FLAME,
                immutablePos.getX() + 0.5, immutablePos.getY() + 0.5, immutablePos.getZ() + 0.5,
                5, 0.15, 0.15, 0.15, 0.02);
        level.playSound(null, immutablePos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);
        return true;
    }

    /**
     * Sunsteel Axe active: Springboard Slam launches the caster upward/forward with Slow Falling
     * and stuns nearby KidSafeTargets hostiles within 4.0 blocks (6.0 dmg + Slowness II).
     */
    public static boolean castSpringboardSlam(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!consumeAbilityMana(player, SPRINGBOARD_SLAM_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, SPRINGBOARD_SLAM_COOLDOWN);

        double maxDistSqr = SPRINGBOARD_SLAM_RANGE * SPRINGBOARD_SLAM_RANGE;
        AABB searchBox = player.getBoundingBox().inflate(SPRINGBOARD_SLAM_RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.distanceToSqr(player) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));

        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), SPRINGBOARD_SLAM_DAMAGE);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SPRINGBOARD_SLAM_SLOW_TICKS, 1));
        }

        Vec3 look = player.getLookAngle();
        double horizLen = Math.hypot(look.x, look.z);
        double hx = horizLen > 1.0E-4 ? look.x / horizLen : 0.0;
        double hz = horizLen > 1.0E-4 ? look.z / horizLen : 0.0;

        player.setDeltaMovement(hx * 0.55, 0.72, hz * 0.55);
        player.hurtMarked = true;
        player.hasImpulse = true;
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0));

        for (int i = 0; i < 14; i++) {
            double angle = (Math.PI * 2.0 * i) / 14.0;
            double px = player.getX() + Math.cos(angle) * 2.4;
            double pz = player.getZ() + Math.sin(angle) * 2.4;
            level.sendParticles(ParticleTypes.WAX_ON, px, player.getY(0.25), pz, 2, 0.12, 0.1, 0.12, 0.03);
            level.sendParticles(ParticleTypes.FLAME, px, player.getY(0.25), pz, 1, 0.1, 0.08, 0.1, 0.02);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 1.15F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
        return true;
    }

    /** Sunsteel Shovel passive: breaking shovel-mineable blocks grants Speed I and pulls drops. */
    public static void onWarmScoop(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, WARM_SCOOP_SPEED_TICKS, 0));
        pullNearbyDrops(level, miner, pos);
        synchronized (PENDING_DROP_PULLS) {
            PENDING_DROP_PULLS.add(new PendingDropPull(level.dimension(), miner.getUUID(), pos.immutable()));
        }
        level.sendParticles(ParticleTypes.WAX_ON,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                5, 0.25, 0.2, 0.25, 0.02);
    }

    /**
     * Sunsteel Shovel active: places up to 5 temporary glowing yellow stained-glass bridge blocks
     * in air only ahead of the player's feet, lasting 6 seconds (120 ticks).
     */
    public static boolean castSunBridge(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }

        Direction facing = player.getDirection();
        BlockPos feetBelow = player.blockPosition().below();
        List<BlockPos> candidates = new ArrayList<>();
        for (int i = 1; i <= SUN_BRIDGE_LENGTH; i++) {
            BlockPos candidate = feetBelow.relative(facing, i).immutable();
            if (level.isInWorldBounds(candidate)
                    && level.getBlockState(candidate).isAir()
                    && level.getBlockEntity(candidate) == null) {
                candidates.add(candidate);
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        if (!consumeAbilityMana(player, SUN_BRIDGE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, SUN_BRIDGE_COOLDOWN);

        long expiresAt = level.getGameTime() + SUN_BRIDGE_DURATION_TICKS;
        for (BlockPos pos : candidates) {
            level.setBlock(pos, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), 3);
            TEMPORARY_BRIDGES.put(new BlockKey(level.dimension(), pos), expiresAt);
            level.sendParticles(ParticleTypes.WAX_ON,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    4, 0.2, 0.1, 0.2, 0.02);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.PLAYERS, 0.9F, 1.35F);
        return true;
    }

    /** True when the block is a crop, sapling, stem, berry bush, grass block, or dirt eligible for Sun-Sprout. */
    public static boolean isSunSproutTarget(BlockState state) {
        return isSunburstTarget(state) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT);
    }

    /**
     * Sunsteel Hoe active: on crops/saplings applies a 3x3 bone-meal growth pulse; on grass/dirt
     * sprouts up to 4 golden dandelions in air and heals caster &amp; nearby friendly allies.
     */
    public static boolean castSunSprout(ServerLevel level, Player player, Item item, BlockPos centerPos) {
        BlockState centerState = level.getBlockState(centerPos);
        if (!isSunSproutTarget(centerState)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!consumeAbilityMana(player, SUN_SPROUT_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, SUN_SPROUT_COOLDOWN);

        if (isSunburstTarget(centerState)) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos target = centerPos.offset(dx, 0, dz);
                    BlockState state = level.getBlockState(target);
                    if (isSunburstTarget(state) && state.getBlock() instanceof BonemealableBlock bonemealable
                            && bonemealable.isValidBonemealTarget(level, target, state)) {
                        bonemealable.performBonemeal(level, level.random, target, state);
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                target.getX() + 0.5, target.getY() + 0.4, target.getZ() + 0.5,
                                4, 0.25, 0.2, 0.25, 0.02);
                        level.sendParticles(ParticleTypes.WAX_ON,
                                target.getX() + 0.5, target.getY() + 0.4, target.getZ() + 0.5,
                                2, 0.2, 0.2, 0.2, 0.02);
                    }
                }
            }
            level.playSound(null, centerPos, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1.0F, 1.1F);
            return true;
        }

        int flowersPlaced = 0;
        for (int dx = -1; dx <= 1 && flowersPlaced < 4; dx++) {
            for (int dz = -1; dz <= 1 && flowersPlaced < 4; dz++) {
                BlockPos groundPos = centerPos.offset(dx, 0, dz);
                BlockPos abovePos = groundPos.above();
                BlockState groundState = level.getBlockState(groundPos);
                if ((groundState.is(Blocks.GRASS_BLOCK) || groundState.is(Blocks.DIRT))
                        && level.isInWorldBounds(abovePos)
                        && level.getBlockState(abovePos).isAir()
                        && level.getBlockEntity(abovePos) == null) {
                    level.setBlock(abovePos, Blocks.DANDELION.defaultBlockState(), 3);
                    flowersPlaced++;
                    level.sendParticles(ParticleTypes.WAX_ON,
                            abovePos.getX() + 0.5, abovePos.getY() + 0.4, abovePos.getZ() + 0.5,
                            4, 0.2, 0.2, 0.2, 0.02);
                }
            }
        }

        AABB healBox = player.getBoundingBox().inflate(4.0);
        List<LivingEntity> allies = level.getEntitiesOfClass(
                LivingEntity.class,
                healBox,
                entity -> entity.isAlive()
                        && entity.distanceToSqr(player) <= 16.0
                        && isFriendlyAlly(entity));
        for (LivingEntity ally : allies) {
            ally.heal(2.0F);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
            level.sendParticles(ParticleTypes.HEART,
                    ally.getX(), ally.getY(0.85), ally.getZ(), 3, 0.2, 0.2, 0.2, 0.02);
        }

        level.playSound(null, centerPos, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.9F, 1.25F);
        level.playSound(null, centerPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.35F);
        return true;
    }

    private static boolean isFriendlyAlly(LivingEntity entity) {
        if (entity instanceof Player || entity instanceof ChesterEntity) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            return true;
        }
        return entity instanceof TamableAnimal tamable && tamable.isTame();
    }

    /** True when the block is a crop, sapling, stem, or berry bush eligible for crop bonemeal. */
    public static boolean isSunburstTarget(BlockState state) {
        if (!(state.getBlock() instanceof BonemealableBlock)) {
            return false;
        }
        return state.is(BlockTags.CROPS)
                || state.is(BlockTags.SAPLINGS)
                || state.getBlock() instanceof CropBlock
                || state.getBlock() instanceof SaplingBlock
                || state.getBlock() instanceof StemBlock
                || state.getBlock() instanceof SweetBerryBushBlock;
    }

    /** Expires temporary Sun-Lantern lights, Sun-Bridge tiles, and processes queued drop pulls. */
    public static void tickServerLevel(ServerLevel level) {
        long gameTime = level.getGameTime();
        ResourceKey<Level> dimension = level.dimension();

        Iterator<Map.Entry<BlockKey, Long>> lightIt = TEMPORARY_LIGHTS.entrySet().iterator();
        while (lightIt.hasNext()) {
            Map.Entry<BlockKey, Long> entry = lightIt.next();
            BlockKey key = entry.getKey();
            if (!key.dimension().equals(dimension)) {
                continue;
            }
            if (gameTime >= entry.getValue()) {
                lightIt.remove();
                if (level.isLoaded(key.pos()) && level.getBlockState(key.pos()).is(Blocks.LIGHT)) {
                    level.setBlock(key.pos(), Blocks.AIR.defaultBlockState(), 3);
                }
            } else if (gameTime % 15 == 0 && level.isLoaded(key.pos())) {
                level.sendParticles(ParticleTypes.WAX_ON,
                        key.pos().getX() + 0.5, key.pos().getY() + 0.5, key.pos().getZ() + 0.5,
                        1, 0.1, 0.1, 0.1, 0.01);
            }
        }

        Iterator<Map.Entry<BlockKey, Long>> bridgeIt = TEMPORARY_BRIDGES.entrySet().iterator();
        while (bridgeIt.hasNext()) {
            Map.Entry<BlockKey, Long> entry = bridgeIt.next();
            BlockKey key = entry.getKey();
            if (!key.dimension().equals(dimension)) {
                continue;
            }
            if (gameTime >= entry.getValue()) {
                bridgeIt.remove();
                if (level.isLoaded(key.pos()) && level.getBlockState(key.pos()).is(Blocks.YELLOW_STAINED_GLASS)) {
                    level.setBlock(key.pos(), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        List<PendingDropPull> pulls = List.of();
        synchronized (PENDING_DROP_PULLS) {
            if (!PENDING_DROP_PULLS.isEmpty()) {
                List<PendingDropPull> remaining = new ArrayList<>();
                List<PendingDropPull> due = new ArrayList<>();
                for (PendingDropPull pull : PENDING_DROP_PULLS) {
                    if (pull.dimension().equals(dimension)) {
                        due.add(pull);
                    } else {
                        remaining.add(pull);
                    }
                }
                PENDING_DROP_PULLS.clear();
                PENDING_DROP_PULLS.addAll(remaining);
                pulls = due;
            }
        }
        for (PendingDropPull pull : pulls) {
            Entity entity = level.getEntity(pull.minerId());
            if (entity instanceof LivingEntity miner && miner.isAlive()) {
                pullNearbyDrops(level, miner, pull.pos());
            }
        }
    }

    private static void pullNearbyDrops(ServerLevel level, LivingEntity miner, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(WARM_SCOOP_PULL_RADIUS);
        double maxDistSqr = WARM_SCOOP_PULL_RADIUS * WARM_SCOOP_PULL_RADIUS;
        List<ItemEntity> drops = level.getEntitiesOfClass(
                ItemEntity.class,
                box,
                item -> item.isAlive() && item.position().distanceToSqr(center) <= maxDistSqr);

        Vec3 target = miner.position().add(0.0, 0.5, 0.0);
        for (ItemEntity drop : drops) {
            Vec3 toMiner = target.subtract(drop.position());
            double dist = toMiner.length();
            if (dist > 0.05) {
                Vec3 dir = toMiner.scale(1.0 / dist);
                drop.setDeltaMovement(dir.scale(Math.min(0.45, Math.max(0.2, dist * 0.25))));
                drop.setPos(drop.position().add(dir.scale(Math.min(0.35, dist * 0.25))));
                drop.hasImpulse = true;
            }
        }
    }
}
