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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Server-side Cosmic / Astral ability service for all five Starlight items.
 * Every offensive and pull skill filters targets through {@link KidSafeTargets}, Mana costs go
 * through {@link ManaService}, Starstep Dash stops before solid blocks, and Constellation Pulse
 * performs a strictly read-only ore scan plus 16-block item vacuum.
 */
public final class StarlightAbilities {
    public static final int STARSTEP_DASH_MANA = 20;
    public static final int STARSTEP_DASH_COOLDOWN = 70;
    public static final double STARSTEP_DASH_RANGE = 6.0;
    public static final float STARSTEP_DASH_DAMAGE = 7.5F;
    public static final int STARSTEP_DASH_LEVITATION_TICKS = 30;
    public static final int STARSTEP_DASH_SLOW_FALLING_TICKS = 40;

    public static final int STARLIT_MAGNET_HASTE_TICKS = 80;
    public static final double STARLIT_MAGNET_PULL_RADIUS = 6.0;

    public static final int CONSTELLATION_PULSE_MANA = 15;
    public static final int CONSTELLATION_PULSE_COOLDOWN = 100;
    public static final int CONSTELLATION_PULSE_NIGHT_VISION_TICKS = 160;
    public static final int CONSTELLATION_PULSE_SCAN_RADIUS = 14;
    public static final double COSMIC_VACUUM_RADIUS = 16.0;

    public static final int GRAVITY_VORTEX_MANA = 20;
    public static final int GRAVITY_VORTEX_COOLDOWN = 90;
    public static final double GRAVITY_VORTEX_AHEAD = 3.5;
    public static final double GRAVITY_VORTEX_RADIUS = 5.0;
    public static final float GRAVITY_VORTEX_DAMAGE = 7.0F;
    public static final int GRAVITY_VORTEX_LEVITATION_TICKS = 35;

    public static final int METEOR_SCOOP_SPEED_TICKS = 60;
    public static final double METEOR_SCOOP_PULL_RADIUS = 5.0;

    public static final int MOON_BOUNCE_PAD_MANA = 15;
    public static final int MOON_BOUNCE_PAD_COOLDOWN = 90;
    public static final int MOON_BOUNCE_PAD_DURATION_TICKS = 160;
    public static final int MOON_BOUNCE_SLOW_FALLING_TICKS = 80;
    public static final int MOON_BOUNCE_JUMP_BOOST_TICKS = 60;

    public static final int STAR_SEED_MANA = 20;
    public static final int STAR_SEED_COOLDOWN = 80;
    public static final int STAR_SEED_MAX_BOUNCES = 5;
    public static final double STAR_SEED_INITIAL_RANGE = 12.0;
    public static final double STAR_SEED_HOP_RANGE = 6.0;
    public static final float STAR_SEED_DAMAGE = 5.5F;
    public static final int STAR_ROW_LENGTH = 8;

    private record PendingDropPull(ResourceKey<Level> dimension, UUID minerId, BlockPos pos, double radius) {}

    private record BouncePad(ResourceKey<Level> dimension, Vec3 center, long expiresAt) {}

    private static final List<PendingDropPull> PENDING_DROP_PULLS = new ArrayList<>();
    private static final List<BouncePad> ACTIVE_BOUNCE_PADS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, Long> LAST_BOUNCE_TICK = new ConcurrentHashMap<>();

    private StarlightAbilities() {}

    /**
     * Starlight Sword active: safe 6-block astral lunge (stopping before solid blocks),
     * dealing 7.5 damage + Levitation I (30t) to KidSafeTargets hostiles along the path and
     * granting Slow Falling (40t) to the caster.
     */
    public static boolean castStarstepDash(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, STARSTEP_DASH_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, STARSTEP_DASH_COOLDOWN);

        Vec3 start = player.position();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 safePos = start;
        Set<LivingEntity> hitTargets = new LinkedHashSet<>();

        for (double step = 0.5; step <= STARSTEP_DASH_RANGE; step += 0.5) {
            Vec3 candidate = start.add(look.scale(step));
            BlockPos footPos = BlockPos.containing(candidate.x, candidate.y, candidate.z);
            BlockPos headPos = BlockPos.containing(candidate.x, candidate.y + 1.0, candidate.z);

            if (!isPassable(level, footPos) || !isPassable(level, headPos)) {
                break;
            }
            safePos = candidate;

            AABB stepBox = new AABB(
                    candidate.x - 1.75, candidate.y - 0.5, candidate.z - 1.75,
                    candidate.x + 1.75, candidate.y + 2.0, candidate.z + 1.75);
            List<LivingEntity> candidates = level.getEntitiesOfClass(
                    LivingEntity.class,
                    stepBox,
                    entity -> KidSafeTargets.isValidOffensiveTarget(player, entity));
            hitTargets.addAll(candidates);

            level.sendParticles(ParticleTypes.END_ROD,
                    candidate.x, candidate.y + 0.9, candidate.z,
                    2, 0.15, 0.15, 0.15, 0.02);
            level.sendParticles(ParticleTypes.GLOW,
                    candidate.x, candidate.y + 0.9, candidate.z,
                    2, 0.18, 0.18, 0.18, 0.01);
        }

        for (LivingEntity target : hitTargets) {
            target.hurt(level.damageSources().playerAttack(player), STARSTEP_DASH_DAMAGE);
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, STARSTEP_DASH_LEVITATION_TICKS, 0));
        }

        player.teleportTo(safePos.x, safePos.y, safePos.z);
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, STARSTEP_DASH_SLOW_FALLING_TICKS, 0));

        level.playSound(null, safePos.x, safePos.y, safePos.z,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.35F);
        level.playSound(null, safePos.x, safePos.y, safePos.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.3F);
        return true;
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos)) {
            return false;
        }
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Starlight Pickaxe passive: mining ores grants Haste I (80t) and pulls ore drops within 6 blocks. */
    public static void onStarlitMining(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(Tags.Blocks.ORES)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, STARLIT_MAGNET_HASTE_TICKS, 0));
        pullNearbyDrops(level, miner, pos, STARLIT_MAGNET_PULL_RADIUS);
        synchronized (PENDING_DROP_PULLS) {
            PENDING_DROP_PULLS.add(new PendingDropPull(
                    level.dimension(), miner.getUUID(), pos.immutable(), STARLIT_MAGNET_PULL_RADIUS));
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                6, 0.25, 0.25, 0.25, 0.02);
        level.sendParticles(ParticleTypes.GLOW,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                4, 0.25, 0.25, 0.25, 0.01);
    }

    /**
     * Starlight Pickaxe active (Cosmic Sonar &amp; Item Vacuum): grants Night Vision (160t), performs
     * a strictly read-only 14-block ore scan marking nearby ores with cyan beacons, and vacuums
     * all loose item entities within 16 blocks into the player's inventory.
     *
     * @return number of ore blocks detected, or {@code -1} if on cooldown / insufficient Mana
     */
    public static int castConstellationPulse(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return -1;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, CONSTELLATION_PULSE_MANA)) {
            return -1;
        }
        player.getCooldowns().addCooldown(item, CONSTELLATION_PULSE_COOLDOWN);
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, CONSTELLATION_PULSE_NIGHT_VISION_TICKS, 0));

        BlockPos origin = player.blockPosition();
        int radius = CONSTELLATION_PULSE_SCAN_RADIUS;
        int radiusSqr = radius * radius;
        int oreCount = 0;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radiusSqr) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!level.isInWorldBounds(pos)) {
                        continue;
                    }
                    if (level.getBlockState(pos).is(Tags.Blocks.ORES)) {
                        oreCount++;
                        level.sendParticles(ParticleTypes.END_ROD,
                                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                2, 0.15, 0.25, 0.15, 0.01);
                        level.sendParticles(ParticleTypes.GLOW,
                                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                2, 0.2, 0.2, 0.2, 0.01);
                    }
                }
            }
        }

        double vacMaxSqr = COSMIC_VACUUM_RADIUS * COSMIC_VACUUM_RADIUS;
        AABB vacBox = player.getBoundingBox().inflate(COSMIC_VACUUM_RADIUS);
        List<ItemEntity> drops = level.getEntitiesOfClass(
                ItemEntity.class,
                vacBox,
                drop -> drop.isAlive() && drop.position().distanceToSqr(player.position()) <= vacMaxSqr);
        for (ItemEntity drop : drops) {
            ItemStack stack = drop.getItem().copy();
            level.sendParticles(ParticleTypes.END_ROD,
                    drop.getX(), drop.getY() + 0.25, drop.getZ(), 4, 0.15, 0.15, 0.15, 0.02);
            player.getInventory().add(stack);
            if (stack.isEmpty()) {
                drop.discard();
            } else {
                drop.setItem(stack);
                drop.setPos(player.getX(), player.getY() + 0.4, player.getZ());
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.45F);
        return oreCount;
    }

    /**
     * Starlight Axe active: pulls KidSafeTargets hostiles within 5 blocks inward to a point 3.5 blocks
     * ahead, dealing 7.0 damage + Levitation I (35t).
     */
    public static boolean castGravityVortex(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, GRAVITY_VORTEX_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, GRAVITY_VORTEX_COOLDOWN);

        Vec3 look = player.getLookAngle().normalize();
        Vec3 vortexCenter = player.getEyePosition().add(look.scale(GRAVITY_VORTEX_AHEAD));
        double maxDistSqr = GRAVITY_VORTEX_RADIUS * GRAVITY_VORTEX_RADIUS;
        AABB searchBox = new AABB(vortexCenter, vortexCenter).inflate(GRAVITY_VORTEX_RADIUS);

        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.position().distanceToSqr(vortexCenter) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));

        for (LivingEntity target : targets) {
            Vec3 toCenter = vortexCenter.subtract(target.position());
            double dist = toCenter.length();
            if (dist > 0.4) {
                Vec3 dir = toCenter.scale(1.0 / dist);
                target.setDeltaMovement(dir.x * 0.65, Math.max(target.getDeltaMovement().y, 0.25), dir.z * 0.65);
                target.setPos(target.position().add(dir.scale(Math.min(1.25, dist * 0.45))));
                target.hurtMarked = true;
                target.hasImpulse = true;
            }
            target.hurt(level.damageSources().playerAttack(player), GRAVITY_VORTEX_DAMAGE);
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, GRAVITY_VORTEX_LEVITATION_TICKS, 0));
        }

        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2.0 * i) / 12.0;
            double px = vortexCenter.x + Math.cos(angle) * 1.8;
            double pz = vortexCenter.z + Math.sin(angle) * 1.8;
            level.sendParticles(ParticleTypes.PORTAL, px, vortexCenter.y, pz, 3, 0.15, 0.2, 0.15, 0.05);
            level.sendParticles(ParticleTypes.END_ROD, px, vortexCenter.y, pz, 1, 0.1, 0.1, 0.1, 0.01);
        }
        level.playSound(null, vortexCenter.x, vortexCenter.y, vortexCenter.z,
                SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.0F, 1.25F);
        return true;
    }

    /** Starlight Shovel passive: breaking shovel-mineable blocks grants Speed I (60t) and pulls drops within 5 blocks. */
    public static void onMeteorScoop(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, METEOR_SCOOP_SPEED_TICKS, 0));
        pullNearbyDrops(level, miner, pos, METEOR_SCOOP_PULL_RADIUS);
        synchronized (PENDING_DROP_PULLS) {
            PENDING_DROP_PULLS.add(new PendingDropPull(
                    level.dimension(), miner.getUUID(), pos.immutable(), METEOR_SCOOP_PULL_RADIUS));
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                5, 0.25, 0.2, 0.25, 0.02);
    }

    /**
     * Starlight Shovel active: drops a glowing co-op Moon-Bounce Pad for 8 seconds (zero block changes)
     * that launches friendly players, Chester, and tamed pets upward with Slow Falling &amp; Jump Boost II.
     */
    public static boolean castMoonBouncePad(ServerLevel level, Player player, Item item, Vec3 padCenter) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, MOON_BOUNCE_PAD_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, MOON_BOUNCE_PAD_COOLDOWN);

        BouncePad pad = new BouncePad(level.dimension(), padCenter, level.getGameTime() + MOON_BOUNCE_PAD_DURATION_TICKS);
        ACTIVE_BOUNCE_PADS.add(pad);
        emitBouncePadParticles(level, padCenter);
        triggerBouncePad(level, pad, level.getGameTime());

        level.playSound(null, padCenter.x, padCenter.y, padCenter.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.5F);
        return true;
    }

    private static void emitBouncePadParticles(ServerLevel level, Vec3 center) {
        for (int i = 0; i < 10; i++) {
            double angle = (Math.PI * 2.0 * i) / 10.0;
            double px = center.x + Math.cos(angle) * 1.3;
            double pz = center.z + Math.sin(angle) * 1.3;
            level.sendParticles(ParticleTypes.END_ROD, px, center.y + 0.15, pz, 1, 0.05, 0.05, 0.05, 0.01);
            level.sendParticles(ParticleTypes.GLOW, px, center.y + 0.15, pz, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    private static void triggerBouncePad(ServerLevel level, BouncePad pad, long gameTime) {
        AABB box = new AABB(
                pad.center().x - 1.6, pad.center().y - 0.6, pad.center().z - 1.6,
                pad.center().x + 1.6, pad.center().y + 1.4, pad.center().z + 1.6);
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive() && isBouncePadAlly(entity));
        for (LivingEntity ally : candidates) {
            Long last = LAST_BOUNCE_TICK.get(ally.getUUID());
            if (last != null && gameTime - last < 15) {
                continue;
            }
            LAST_BOUNCE_TICK.put(ally.getUUID(), gameTime);
            Vec3 current = ally.getDeltaMovement();
            ally.setDeltaMovement(current.x, 0.95, current.z);
            ally.hurtMarked = true;
            ally.hasImpulse = true;
            ally.fallDistance = 0.0F;
            ally.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, MOON_BOUNCE_SLOW_FALLING_TICKS, 0));
            ally.addEffect(new MobEffectInstance(MobEffects.JUMP, MOON_BOUNCE_JUMP_BOOST_TICKS, 1));
            level.playSound(null, ally.getX(), ally.getY(), ally.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.6F);
        }
    }

    private static boolean isBouncePadAlly(LivingEntity entity) {
        if (entity instanceof Player || entity instanceof ChesterEntity) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            return true;
        }
        return entity instanceof TamableAnimal tamable && tamable.isTame();
    }

    /** True when the block is a crop, sapling, stem, berry bush, or farmland eligible for Star-Row Replant. */
    public static boolean isAstralBloomTarget(BlockState state) {
        return SunsteelAbilities.isSunburstTarget(state) || state.is(Blocks.FARMLAND);
    }

    /**
     * Starlight Hoe utility active: hydrates farmland and bone-meals / auto-harvests+replants
     * a straight 8-block row in the player's facing direction.
     */
    public static boolean castStarRowReplant(
            ServerLevel level, Player player, ItemStack stack, Item item, BlockPos startPos) {
        BlockState startState = level.getBlockState(startPos);
        if (!isAstralBloomTarget(startState)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, STAR_SEED_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, STAR_SEED_COOLDOWN);

        Direction facing = player.getDirection();
        int farmlandY = startState.is(Blocks.FARMLAND) ? startPos.getY() : startPos.getY() - 1;
        int cropY = startState.is(Blocks.FARMLAND) ? startPos.getY() + 1 : startPos.getY();

        for (int i = 0; i < STAR_ROW_LENGTH; i++) {
            BlockPos stepOffset = startPos.relative(facing, i);
            BlockPos farmPos = new BlockPos(stepOffset.getX(), farmlandY, stepOffset.getZ());
            BlockState farmState = level.getBlockState(farmPos);
            if (farmState.is(Blocks.FARMLAND)
                    && farmState.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                level.setBlock(farmPos, farmState.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
            }

            BlockPos cropPos = new BlockPos(stepOffset.getX(), cropY, stepOffset.getZ());
            BlockState cropState = level.getBlockState(cropPos);
            if (cropState.getBlock() instanceof CropBlock crop && crop.isMaxAge(cropState)) {
                List<ItemStack> drops = Block.getDrops(cropState, level, cropPos, null, player, stack);
                level.setBlock(cropPos, crop.getStateForAge(0), 3);
                for (ItemStack drop : drops) {
                    ItemEntity itemEntity = new ItemEntity(
                            level, cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5, drop);
                    level.addFreshEntity(itemEntity);
                }
                pullNearbyDrops(level, player, cropPos, 10.0);
                level.sendParticles(ParticleTypes.END_ROD,
                        cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                        4, 0.2, 0.2, 0.2, 0.02);
            } else if (SunsteelAbilities.isSunburstTarget(cropState)
                    && cropState.getBlock() instanceof BonemealableBlock bonemealable
                    && bonemealable.isValidBonemealTarget(level, cropPos, cropState)) {
                bonemealable.performBonemeal(level, level.random, cropPos, cropState);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                        4, 0.25, 0.2, 0.25, 0.02);
            }
        }

        level.playSound(null, startPos, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
        level.playSound(null, startPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }

    /**
     * Starlight Hoe combat active: fires a homing Star-Seed bolt that bounces between up to 5
     * {@link KidSafeTargets} hostiles, dealing 5.5 dmg + Glowing (80t) with cyan particle trails.
     */
    public static boolean castStarSeedBolt(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        Vec3 origin = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        LivingEntity first = findInitialBoltTarget(level, player, origin, look);
        if (first == null) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, STAR_SEED_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, STAR_SEED_COOLDOWN);

        Set<UUID> hitIds = new HashSet<>();
        Vec3 prevPos = origin;
        LivingEntity current = first;

        for (int bounce = 0; bounce < STAR_SEED_MAX_BOUNCES && current != null; bounce++) {
            hitIds.add(current.getUUID());
            Vec3 targetPos = current.getBoundingBox().getCenter();
            emitParticleLine(level, prevPos, targetPos);

            current.hurt(level.damageSources().playerAttack(player), STAR_SEED_DAMAGE);
            current.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));

            prevPos = targetPos;
            current = findNextBoltTarget(level, player, targetPos, hitIds);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.5F);
        return true;
    }

    private static LivingEntity findInitialBoltTarget(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        AABB box = player.getBoundingBox().inflate(STAR_SEED_INITIAL_RANGE);
        double maxDistSqr = STAR_SEED_INITIAL_RANGE * STAR_SEED_INITIAL_RANGE;
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.distanceToSqr(player) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));
        LivingEntity best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (LivingEntity candidate : candidates) {
            Vec3 to = candidate.getBoundingBox().getCenter().subtract(origin);
            double dist = Math.max(0.5, to.length());
            double dot = look.dot(to.normalize());
            double score = dot * 2.0 - dist * 0.08;
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private static LivingEntity findNextBoltTarget(
            ServerLevel level, Player player, Vec3 fromPos, Set<UUID> hitIds) {
        AABB box = new AABB(fromPos, fromPos).inflate(STAR_SEED_HOP_RANGE);
        double maxDistSqr = STAR_SEED_HOP_RANGE * STAR_SEED_HOP_RANGE;
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> !hitIds.contains(entity.getUUID())
                        && entity.position().distanceToSqr(fromPos) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));
        LivingEntity closest = null;
        double bestDistSqr = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double d = candidate.position().distanceToSqr(fromPos);
            if (d < bestDistSqr) {
                bestDistSqr = d;
                closest = candidate;
            }
        }
        return closest;
    }

    private static void emitParticleLine(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 delta = to.subtract(from);
        double len = delta.length();
        int steps = Math.max(4, (int) Math.ceil(len * 3.0));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 pt = from.add(delta.scale(t));
            level.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 1, 0.04, 0.04, 0.04, 0.01);
        }
    }

    /** Processes queued drop pulls and active Moon-Bounce Pads for {@code level}. */
    public static void tickServerLevel(ServerLevel level) {
        long gameTime = level.getGameTime();
        ResourceKey<Level> dimension = level.dimension();

        Iterator<BouncePad> padIt = ACTIVE_BOUNCE_PADS.iterator();
        while (padIt.hasNext()) {
            BouncePad pad = padIt.next();
            if (!pad.dimension().equals(dimension)) {
                continue;
            }
            if (gameTime >= pad.expiresAt()) {
                ACTIVE_BOUNCE_PADS.remove(pad);
                continue;
            }
            if (gameTime % 4 == 0) {
                emitBouncePadParticles(level, pad.center());
            }
            triggerBouncePad(level, pad, gameTime);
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
                pullNearbyDrops(level, miner, pull.pos(), pull.radius());
            }
        }
    }

    private static void pullNearbyDrops(ServerLevel level, LivingEntity miner, BlockPos pos, double radius) {
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(radius);
        double maxDistSqr = radius * radius;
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
                drop.setDeltaMovement(dir.scale(Math.min(0.5, Math.max(0.22, dist * 0.25))));
                drop.setPos(drop.position().add(dir.scale(Math.min(0.4, dist * 0.25))));
                drop.hasImpulse = true;
            }
        }
    }
}
