package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.chester.ChesterData;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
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
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Server-side Mythic Dual-Realm (Eye Realm + Dragon Jungle) ability service for all Twin-Star items.
 * Every offensive skill filters strictly through {@link KidSafeTargets}, Mana costs go through
 * {@link SunsteelAbilities#consumeAbilityMana}, and movement/block skills preserve all kid-safe invariants.
 */
public final class TwinStarAbilities {
    public static final int ECLIPSE_BLINK_MANA = 35;
    public static final int ECLIPSE_BLINK_COOLDOWN = 90;
    public static final double ECLIPSE_BLINK_RANGE = 12.0;
    public static final float ECLIPSE_BLINK_DAMAGE = 15.0F;
    public static final float ECLIPSE_BLINK_CLEAVE_DAMAGE = 10.0F;
    public static final double ECLIPSE_BLINK_ALLY_HEAL_RADIUS = 6.0;
    public static final float ECLIPSE_BLINK_ALLY_HEAL = 3.0F;

    public static final int TWIN_STAR_SANCTUARY_MANA = 40;
    public static final int TWIN_STAR_SANCTUARY_COOLDOWN = 120;
    public static final double TWIN_STAR_SANCTUARY_RADIUS = 8.0;

    public static final int ASTRAL_SIGHT_HASTE_TICKS = 100;
    public static final double TWIN_STAR_PULL_RADIUS = 10.0;

    public static final int ASTRAL_PHASE_MANA = 30;
    public static final int ASTRAL_PHASE_COOLDOWN = 160;
    public static final int ASTRAL_PHASE_DURATION_TICKS = 200;
    public static final int ASTRAL_PHASE_ORE_SCAN_RADIUS = 16;

    public static final int TWIN_REALM_ORBIT_MANA = 35;
    public static final int TWIN_REALM_ORBIT_COOLDOWN = 140;
    public static final int TWIN_REALM_ORBIT_DURATION_TICKS = 160;
    public static final double TWIN_REALM_ORBIT_RADIUS = 5.5;
    public static final float TWIN_REALM_ORBIT_ZAP_DAMAGE = 4.5F;
    public static final int TWIN_REALM_ORBIT_ZAP_INTERVAL_TICKS = 20;

    public static final int STARLIGHT_GLIDE_SPEED_TICKS = 100;
    public static final int STARLIGHT_GLIDE_HASTE_TICKS = 80;
    public static final int STAR_GLIDE_MANA = 25;
    public static final int STAR_GLIDE_COOLDOWN = 120;
    public static final int STAR_GLIDE_DURATION_TICKS = 100;

    public static final int PET_RALLY_MANA = 25;
    public static final int PET_RALLY_COOLDOWN = 100;
    public static final double PET_RALLY_RANGE = 48.0;
    public static final float PET_RALLY_HEAL = 8.0F;

    public static final int TWIN_REALM_GENESIS_MANA = 30;
    public static final int TWIN_REALM_GENESIS_COOLDOWN = 90;

    private record PendingDropAction(ResourceKey<Level> dimension, UUID minerId, BlockPos pos, boolean smelt, boolean warpToChester) {}

    private static final class ActiveOrbit {
        final ResourceKey<Level> dimension;
        final UUID ownerId;
        final long expiresAt;
        long nextZapTick;

        ActiveOrbit(ResourceKey<Level> dimension, UUID ownerId, long expiresAt, long nextZapTick) {
            this.dimension = dimension;
            this.ownerId = ownerId;
            this.expiresAt = expiresAt;
            this.nextZapTick = nextZapTick;
        }
    }

    private record StarGlideState(ResourceKey<Level> dimension, long startTick, long expiresAt) {}

    private static final List<PendingDropAction> PENDING_DROP_ACTIONS = new ArrayList<>();
    private static final Map<UUID, Long> ASTRAL_PHASE_UNTIL = new ConcurrentHashMap<>();
    private static final List<ActiveOrbit> ACTIVE_ORBITS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, StarGlideState> ACTIVE_STAR_GLIDES = new ConcurrentHashMap<>();

    private TwinStarAbilities() {}

    /**
     * Twin-Star Blade active (Eclipse Blink-Strike): locks onto a {@link KidSafeTargets} hostile
     * within 12 blocks, teleports safely behind it, deals 15.0 dmg (+ 10.0 cleave), heals nearby allies
     * for 3.0 HP, and grants Speed II + Strength I.
     */
    public static boolean castEclipseBlinkStrike(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        LivingEntity primary = findBlinkStrikeTarget(level, player);
        if (primary == null) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, ECLIPSE_BLINK_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, ECLIPSE_BLINK_COOLDOWN);

        Vec3 behind = computeSafeBehindPos(level, player, primary);
        player.teleportTo(behind.x, behind.y, behind.z);
        player.fallDistance = 0.0F;

        primary.hurt(level.damageSources().playerAttack(player), ECLIPSE_BLINK_DAMAGE);
        primary.igniteForSeconds(4);
        primary.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
        primary.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));

        AABB cleaveBox = primary.getBoundingBox().inflate(3.0);
        List<LivingEntity> cleaveTargets = level.getEntitiesOfClass(
                LivingEntity.class,
                cleaveBox,
                entity -> entity != primary
                        && entity.distanceToSqr(primary) <= 9.0
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));
        for (LivingEntity extra : cleaveTargets) {
            extra.hurt(level.damageSources().playerAttack(player), ECLIPSE_BLINK_CLEAVE_DAMAGE);
            extra.igniteForSeconds(2);
            extra.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }

        double healDistSqr = ECLIPSE_BLINK_ALLY_HEAL_RADIUS * ECLIPSE_BLINK_ALLY_HEAL_RADIUS;
        AABB allyBox = player.getBoundingBox().inflate(ECLIPSE_BLINK_ALLY_HEAL_RADIUS);
        List<LivingEntity> allies = level.getEntitiesOfClass(
                LivingEntity.class,
                allyBox,
                entity -> entity.isAlive()
                        && entity.distanceToSqr(player) <= healDistSqr
                        && isFriendlyAlly(entity));
        for (LivingEntity ally : allies) {
            ally.heal(ECLIPSE_BLINK_ALLY_HEAL);
            level.sendParticles(ParticleTypes.HEART,
                    ally.getX(), ally.getY(0.85), ally.getZ(), 3, 0.2, 0.2, 0.2, 0.02);
        }

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 0));

        level.sendParticles(ParticleTypes.PORTAL, primary.getX(), primary.getY(0.6), primary.getZ(), 14, 0.4, 0.4, 0.4, 0.06);
        level.sendParticles(ParticleTypes.DRAGON_BREATH, primary.getX(), primary.getY(0.6), primary.getZ(), 12, 0.4, 0.3, 0.4, 0.03);
        level.sendParticles(ParticleTypes.END_ROD, behind.x, behind.y + 0.8, behind.z, 8, 0.25, 0.3, 0.25, 0.02);
        level.playSound(null, behind.x, behind.y, behind.z,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.3F);
        level.playSound(null, behind.x, behind.y, behind.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.25F);
        return true;
    }

    private static LivingEntity findBlinkStrikeTarget(ServerLevel level, Player player) {
        Vec3 origin = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        double maxDistSqr = ECLIPSE_BLINK_RANGE * ECLIPSE_BLINK_RANGE;
        AABB searchBox = player.getBoundingBox().inflate(ECLIPSE_BLINK_RANGE);
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.distanceToSqr(player) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));
        LivingEntity bestCone = null;
        double bestConeDistSqr = Double.MAX_VALUE;
        LivingEntity bestFallback = null;
        double bestFallbackDistSqr = 36.0;

        for (LivingEntity candidate : candidates) {
            double distSqr = candidate.distanceToSqr(player);
            Vec3 to = candidate.getBoundingBox().getCenter().subtract(origin);
            double dot = to.lengthSqr() > 1.0E-6 ? look.dot(to.normalize()) : 1.0;
            if (dot >= 0.4 && distSqr < bestConeDistSqr) {
                bestConeDistSqr = distSqr;
                bestCone = candidate;
            } else if (distSqr < bestFallbackDistSqr) {
                bestFallbackDistSqr = distSqr;
                bestFallback = candidate;
            }
        }
        return bestCone != null ? bestCone : bestFallback;
    }

    private static Vec3 computeSafeBehindPos(ServerLevel level, Player player, LivingEntity target) {
        Vec3 dirToTarget = target.position().subtract(player.position());
        double horiz = Math.hypot(dirToTarget.x, dirToTarget.z);
        Vec3 forward = horiz > 1.0E-4
                ? new Vec3(dirToTarget.x / horiz, 0.0, dirToTarget.z / horiz)
                : player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        Vec3[] candidates = new Vec3[] {
                target.position().add(forward.scale(1.5)),
                target.position().add(-forward.z * 1.5, 0.0, forward.x * 1.5),
                target.position().add(forward.z * 1.5, 0.0, -forward.x * 1.5),
                target.position()
        };
        for (Vec3 candidate : candidates) {
            BlockPos foot = BlockPos.containing(candidate.x, candidate.y, candidate.z);
            BlockPos head = BlockPos.containing(candidate.x, candidate.y + 1.0, candidate.z);
            if (isPassable(level, foot) && isPassable(level, head)) {
                return candidate;
            }
        }
        return player.position();
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos)) {
            return false;
        }
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /**
     * Twin-Star Harmony Staff secondary (Shift + Right-Click): 8-block co-op sanctuary ring that cleanses
     * harmful effects &amp; fire on allies/Chester/pets, grants Absorption II + Resistance I + Regeneration II,
     * and pushes back + slows nearby KidSafeTargets hostiles.
     */
    public static boolean castTwinStarSanctuary(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, TWIN_STAR_SANCTUARY_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, TWIN_STAR_SANCTUARY_COOLDOWN);

        double maxDistSqr = TWIN_STAR_SANCTUARY_RADIUS * TWIN_STAR_SANCTUARY_RADIUS;
        AABB area = player.getBoundingBox().inflate(TWIN_STAR_SANCTUARY_RADIUS);
        List<LivingEntity> nearby = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                entity -> entity.isAlive() && entity.distanceToSqr(player) <= maxDistSqr);

        for (LivingEntity entity : nearby) {
            if (isFriendlyAlly(entity)) {
                cleanseHarmfulEffects(entity);
                entity.clearFire();
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                level.sendParticles(ParticleTypes.HEART,
                        entity.getX(), entity.getY(0.85), entity.getZ(), 4, 0.25, 0.25, 0.25, 0.02);
            } else if (KidSafeTargets.isValidOffensiveTarget(player, entity)) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                double dx = entity.getX() - player.getX();
                double dz = entity.getZ() - player.getZ();
                double dist = Math.hypot(dx, dz);
                if (dist > 1.0E-4) {
                    entity.setDeltaMovement((dx / dist) * 0.8, Math.max(entity.getDeltaMovement().y, 0.32), (dz / dist) * 0.8);
                    entity.hurtMarked = true;
                    entity.hasImpulse = true;
                }
            }
        }

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0 * i) / 24.0;
            double px = player.getX() + Math.cos(angle) * 3.5;
            double pz = player.getZ() + Math.sin(angle) * 3.5;
            level.sendParticles(ParticleTypes.END_ROD, px, player.getY() + 0.8, pz, 2, 0.15, 0.2, 0.15, 0.04);
            level.sendParticles(ParticleTypes.PORTAL, px, player.getY() + 0.6, pz, 2, 0.15, 0.2, 0.15, 0.05);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.25F);
        return true;
    }

    private static void cleanseHarmfulEffects(LivingEntity entity) {
        List<Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (!instance.getEffect().value().isBeneficial()) {
                toRemove.add(instance.getEffect());
            }
        }
        for (Holder<MobEffect> effect : toRemove) {
            entity.removeEffect(effect);
        }
    }

    /** True while Astral Phase is active for {@code player}. */
    public static boolean isAstralPhaseActive(ServerLevel level, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        Long until = ASTRAL_PHASE_UNTIL.get(player.getUUID());
        return until != null && level.getGameTime() <= until;
    }

    /**
     * Warps {@code stack} directly into {@code player}'s Chester inventory, putting any overflow
     * into {@code player}'s own inventory (or returning the uninserted remainder).
     */
    public static ItemStack warpItemToChesterOrInventory(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remainder = ItemHandlerHelper.insertItemStacked(ChesterData.get(player).getInventory(), stack.copy(), false);
        if (!remainder.isEmpty()) {
            player.getInventory().add(remainder);
        }
        return remainder;
    }

    /**
     * Twin-Star Pickaxe passive: mining ores grants Haste III and auto-smelts (unless Silk Touch).
     * While Astral Phase is active, ANY pickaxe-mineable block warps its drops straight into Chester!
     */
    public static void onAstralSight(ServerLevel level, LivingEntity miner, ItemStack toolStack, BlockState state, BlockPos pos) {
        boolean phaseActive = isAstralPhaseActive(level, miner);
        boolean isOre = state.is(Tags.Blocks.ORES);
        if (!isOre && (!phaseActive || !state.is(BlockTags.MINEABLE_WITH_PICKAXE))) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ASTRAL_SIGHT_HASTE_TICKS, 2));
        boolean smelt = isOre && !PrismaticAbilities.hasSilkTouch(level, toolStack);
        processNearbyDrops(level, miner, pos, smelt, phaseActive);
        synchronized (PENDING_DROP_PULLS_LOCK) {
            PENDING_DROP_ACTIONS.add(new PendingDropAction(
                    level.dimension(), miner.getUUID(), pos.immutable(), smelt, phaseActive));
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.02);
        level.sendParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.02);
    }

    private static final Object PENDING_DROP_PULLS_LOCK = new Object();

    /**
     * Twin-Star Pickaxe active (Astral Phase): activates a 10-second buff (Haste III + Night Vision)
     * where mined blocks warp straight into Chester's inventory, plus a 16-block ore-glint beacon.
     */
    public static boolean castAstralPhase(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, ASTRAL_PHASE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, ASTRAL_PHASE_COOLDOWN);

        ASTRAL_PHASE_UNTIL.put(player.getUUID(), level.getGameTime() + ASTRAL_PHASE_DURATION_TICKS);
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ASTRAL_PHASE_DURATION_TICKS, 2));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, ASTRAL_PHASE_DURATION_TICKS, 0));
        scanNearbyOreBeacons(level, player.blockPosition());

        level.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY(0.8), player.getZ(), 16, 0.4, 0.4, 0.4, 0.05);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.35F);
        return true;
    }

    private static void scanNearbyOreBeacons(ServerLevel level, BlockPos origin) {
        int r = ASTRAL_PHASE_ORE_SCAN_RADIUS;
        int rSqr = r * r;
        int beacons = 0;
        for (int dx = -r; dx <= r && beacons < 48; dx++) {
            for (int dy = -r; dy <= r && beacons < 48; dy++) {
                for (int dz = -r; dz <= r && beacons < 48; dz++) {
                    if (dx * dx + dy * dy + dz * dz > rSqr) {
                        continue;
                    }
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (level.isInWorldBounds(pos) && level.getBlockState(pos).is(Tags.Blocks.ORES)) {
                        beacons++;
                        level.sendParticles(ParticleTypes.END_ROD,
                                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.15, 0.2, 0.15, 0.01);
                        level.sendParticles(ParticleTypes.PORTAL,
                                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.15, 0.2, 0.15, 0.01);
                    }
                }
            }
        }
    }

    /**
     * Twin-Star Axe active (Twin-Realm Orbit): summons 2 orbiting sparks (Eye + Mini-Dragon) for 8s
     * that auto-zap up to 2 nearby {@link KidSafeTargets} hostiles every 10 ticks, and grants
     * caster &amp; nearby allies Absorption I.
     */
    public static boolean castTwinRealmOrbit(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, TWIN_REALM_ORBIT_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, TWIN_REALM_ORBIT_COOLDOWN);

        long now = level.getGameTime();
        ActiveOrbit orbit = new ActiveOrbit(level.dimension(), player.getUUID(), now + TWIN_REALM_ORBIT_DURATION_TICKS, now);
        ACTIVE_ORBITS.add(orbit);
        tickOrbit(level, player, orbit, now);

        double allyDistSqr = TWIN_REALM_ORBIT_RADIUS * TWIN_REALM_ORBIT_RADIUS;
        AABB allyBox = player.getBoundingBox().inflate(TWIN_REALM_ORBIT_RADIUS);
        List<LivingEntity> allies = level.getEntitiesOfClass(
                LivingEntity.class,
                allyBox,
                entity -> entity.isAlive()
                        && entity.distanceToSqr(player) <= allyDistSqr
                        && isFriendlyAlly(entity));
        for (LivingEntity ally : allies) {
            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 0));
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.3F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.7F, 1.2F);
        return true;
    }

    private static void tickOrbit(ServerLevel level, Player owner, ActiveOrbit orbit, long gameTime) {
        double angle = (gameTime * 0.25);
        double ex = owner.getX() + Math.cos(angle) * 1.8;
        double ez = owner.getZ() + Math.sin(angle) * 1.8;
        double dx = owner.getX() + Math.cos(angle + Math.PI) * 1.8;
        double dz = owner.getZ() + Math.sin(angle + Math.PI) * 1.8;

        level.sendParticles(ParticleTypes.PORTAL, ex, owner.getY(0.75), ez, 2, 0.05, 0.05, 0.05, 0.01);
        level.sendParticles(ParticleTypes.END_ROD, ex, owner.getY(0.75), ez, 1, 0.04, 0.04, 0.04, 0.01);
        level.sendParticles(ParticleTypes.DRAGON_BREATH, dx, owner.getY(0.75), dz, 2, 0.05, 0.05, 0.05, 0.01);
        level.sendParticles(ParticleTypes.FLAME, dx, owner.getY(0.75), dz, 1, 0.04, 0.04, 0.04, 0.01);

        if (gameTime < orbit.nextZapTick) {
            return;
        }
        orbit.nextZapTick = gameTime + TWIN_REALM_ORBIT_ZAP_INTERVAL_TICKS;

        double maxDistSqr = TWIN_REALM_ORBIT_RADIUS * TWIN_REALM_ORBIT_RADIUS;
        AABB searchBox = owner.getBoundingBox().inflate(TWIN_REALM_ORBIT_RADIUS);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.distanceToSqr(owner) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(owner, entity));

        int zapped = 0;
        for (LivingEntity hostile : hostiles) {
            if (zapped >= 2) {
                break;
            }
            hostile.hurt(level.damageSources().playerAttack(owner), TWIN_REALM_ORBIT_ZAP_DAMAGE);
            hostile.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            level.sendParticles(ParticleTypes.END_ROD,
                    hostile.getX(), hostile.getY(0.6), hostile.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            zapped++;
        }
    }

    /** Twin-Star Shovel passive: breaking shovel-mineable blocks grants Speed II + Haste II and pulls drops. */
    public static void onStarlightGlide(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, STARLIGHT_GLIDE_SPEED_TICKS, 1));
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, STARLIGHT_GLIDE_HASTE_TICKS, 1));
        processNearbyDrops(level, miner, pos, false, false);
        synchronized (PENDING_DROP_PULLS_LOCK) {
            PENDING_DROP_ACTIONS.add(new PendingDropAction(
                    level.dimension(), miner.getUUID(), pos.immutable(), false, false));
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
    }

    /**
     * Twin-Star Shovel active (Star-Glide): launches into a smooth 5-second low-gravity hover-glide
     * with zero fall damage.
     */
    public static boolean castStarGlide(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, STAR_GLIDE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, STAR_GLIDE_COOLDOWN);

        long now = level.getGameTime();
        ACTIVE_STAR_GLIDES.put(player.getUUID(),
                new StarGlideState(level.dimension(), now, now + STAR_GLIDE_DURATION_TICKS));

        Vec3 look = player.getLookAngle();
        double horizLen = Math.hypot(look.x, look.z);
        double hx = horizLen > 1.0E-4 ? look.x / horizLen : 0.0;
        double hz = horizLen > 1.0E-4 ? look.z / horizLen : 0.0;

        player.setDeltaMovement(hx * 0.55, 0.55, hz * 0.55);
        player.hurtMarked = true;
        player.hasImpulse = true;
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0));

        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.25), player.getZ(), 12, 0.35, 0.15, 0.35, 0.03);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.75F, 1.4F);
        return true;
    }

    /** True when Star-Glide is currently active for {@code player}. */
    public static boolean isStarGlideActive(ServerLevel level, Player player) {
        StarGlideState state = ACTIVE_STAR_GLIDES.get(player.getUUID());
        return state != null && state.dimension().equals(level.dimension()) && level.getGameTime() <= state.expiresAt();
    }

    /**
     * Twin-Star Hoe combat/co-op active (Pet Rally): teleports owned pets within 48 blocks safely
     * beside the player, heals them 8.0 HP, and grants Regeneration II + Absorption II + Speed II.
     */
    public static boolean castPetRally(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, PET_RALLY_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, PET_RALLY_COOLDOWN);

        double maxDistSqr = PET_RALLY_RANGE * PET_RALLY_RANGE;
        AABB searchBox = player.getBoundingBox().inflate(PET_RALLY_RANGE);
        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.isAlive() && entity.distanceToSqr(player) <= maxDistSqr);

        int rallied = 0;
        for (LivingEntity entity : candidates) {
            if (isOwnedByPlayer(entity, player)) {
                double angle = rallied * 1.4;
                double tx = player.getX() + Math.cos(angle) * 1.8;
                double tz = player.getZ() + Math.sin(angle) * 1.8;
                BlockPos foot = BlockPos.containing(tx, player.getY(), tz);
                if (isPassable(level, foot) && isPassable(level, foot.above())) {
                    entity.teleportTo(tx, player.getY(), tz);
                } else {
                    entity.teleportTo(player.getX(), player.getY(), player.getZ());
                }
                entity.fallDistance = 0.0F;
                entity.heal(PET_RALLY_HEAL);
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 1));
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                level.sendParticles(ParticleTypes.HEART,
                        entity.getX(), entity.getY(0.85), entity.getZ(), 5, 0.25, 0.25, 0.25, 0.02);
                rallied++;
            } else if (isFriendlyAlly(entity) && entity.distanceToSqr(player) <= 64.0) {
                entity.heal(4.0F);
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1));
            }
        }

        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.7), player.getZ(), 14, 0.6, 0.4, 0.6, 0.03);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.4F);
        return true;
    }

    private static boolean isOwnedByPlayer(LivingEntity entity, Player player) {
        if (entity instanceof ArtilianPetEntity pet) {
            return player.getUUID().equals(pet.getOwnerUUID());
        }
        if (entity instanceof TamableAnimal tamable) {
            return tamable.isTame() && player.getUUID().equals(tamable.getOwnerUUID());
        }
        return false;
    }

    /**
     * Twin-Star Hoe utility active (Twin-Realm Genesis): 11x11 triple bonemeal + farmland hydration,
     * 9x9 auto-harvest + replant, and ally Regeneration II.
     */
    public static boolean castTwinRealmGenesis(
            ServerLevel level, Player player, ItemStack stack, Item item, BlockPos clickedPos) {
        BlockState clickedState = level.getBlockState(clickedPos);
        if (!StarlightAbilities.isAstralBloomTarget(clickedState)) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, TWIN_REALM_GENESIS_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, TWIN_REALM_GENESIS_COOLDOWN);

        BlockPos baseCropPos = clickedState.is(Blocks.FARMLAND) ? clickedPos.above() : clickedPos;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                BlockPos farmPos = baseCropPos.offset(dx, -1, dz);
                BlockState farmState = level.getBlockState(farmPos);
                if (farmState.is(Blocks.FARMLAND) && farmState.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                    level.setBlock(farmPos, farmState.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 3);
                    level.sendParticles(ParticleTypes.SPLASH,
                            farmPos.getX() + 0.5, farmPos.getY() + 1.02, farmPos.getZ() + 0.5,
                            3, 0.25, 0.05, 0.25, 0.02);
                }

                BlockPos cropPos = baseCropPos.offset(dx, 0, dz);
                BlockState cropState = level.getBlockState(cropPos);
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4
                        && cropState.getBlock() instanceof CropBlock crop
                        && crop.isMaxAge(cropState)
                        && level.getBlockEntity(cropPos) == null) {
                    List<ItemStack> drops = Block.getDrops(cropState, level, cropPos, null, player, stack);
                    level.setBlock(cropPos, crop.getStateForAge(0), 3);
                    for (ItemStack drop : drops) {
                        spawnAndPullDrop(level, player, cropPos, drop);
                    }
                    level.sendParticles(ParticleTypes.END_ROD,
                            cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                            3, 0.2, 0.2, 0.2, 0.02);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                            3, 0.2, 0.2, 0.2, 0.02);
                } else {
                    for (int pulse = 0; pulse < 3; pulse++) {
                        BlockState currentState = level.getBlockState(cropPos);
                        if (SunsteelAbilities.isSunburstTarget(currentState)
                                && currentState.getBlock() instanceof BonemealableBlock bonemealable
                                && bonemealable.isValidBonemealTarget(level, cropPos, currentState)) {
                            bonemealable.performBonemeal(level, level.random, cropPos, currentState);
                            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                    cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                                    3, 0.2, 0.2, 0.2, 0.02);
                            level.sendParticles(ParticleTypes.END_ROD,
                                    cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                                    2, 0.2, 0.2, 0.2, 0.02);
                        } else {
                            break;
                        }
                    }
                }
            }
        }

        double allyDistSqr = TWIN_STAR_SANCTUARY_RADIUS * TWIN_STAR_SANCTUARY_RADIUS;
        AABB allyBox = player.getBoundingBox().inflate(TWIN_STAR_SANCTUARY_RADIUS);
        List<LivingEntity> allies = level.getEntitiesOfClass(
                LivingEntity.class,
                allyBox,
                entity -> entity.isAlive()
                        && entity.distanceToSqr(player) <= allyDistSqr
                        && isFriendlyAlly(entity));
        for (LivingEntity ally : allies) {
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1));
        }

        level.playSound(null, baseCropPos, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1.0F, 1.15F);
        level.playSound(null, baseCropPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.3F);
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

    /** Processes Twin-Realm Orbits, Star-Glide hover, and queued drop pulls/Chester warps for {@code level}. */
    public static void tickServerLevel(ServerLevel level) {
        long gameTime = level.getGameTime();
        ResourceKey<Level> dimension = level.dimension();

        for (ActiveOrbit orbit : ACTIVE_ORBITS) {
            if (!orbit.dimension.equals(dimension)) {
                continue;
            }
            if (gameTime >= orbit.expiresAt) {
                ACTIVE_ORBITS.remove(orbit);
                continue;
            }
            Player owner = level.getPlayerByUUID(orbit.ownerId);
            if (owner == null || !owner.isAlive()) {
                ACTIVE_ORBITS.remove(orbit);
                continue;
            }
            tickOrbit(level, owner, orbit, gameTime);
        }

        Iterator<Map.Entry<UUID, StarGlideState>> glideIt = ACTIVE_STAR_GLIDES.entrySet().iterator();
        while (glideIt.hasNext()) {
            Map.Entry<UUID, StarGlideState> entry = glideIt.next();
            StarGlideState glide = entry.getValue();
            if (!glide.dimension().equals(dimension)) {
                continue;
            }
            if (gameTime >= glide.expiresAt()) {
                glideIt.remove();
                continue;
            }
            Player player = level.getPlayerByUUID(entry.getKey());
            if (player == null || !player.isAlive()) {
                glideIt.remove();
                continue;
            }
            if (gameTime - glide.startTick() > 2 && player.onGround()) {
                glideIt.remove();
                continue;
            }
            Vec3 look = player.getLookAngle();
            double horizLen = Math.hypot(look.x, look.z);
            double hx = horizLen > 1.0E-4 ? look.x / horizLen : 0.0;
            double hz = horizLen > 1.0E-4 ? look.z / horizLen : 0.0;
            Vec3 vel = player.getDeltaMovement();
            player.setDeltaMovement(hx * 0.55, Math.max(vel.y, -0.08), hz * 0.55);
            player.hurtMarked = true;
            player.hasImpulse = true;
            player.fallDistance = 0.0F;
            if (gameTime % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD,
                        player.getX(), player.getY(0.25), player.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
                level.sendParticles(ParticleTypes.PORTAL,
                        player.getX(), player.getY(0.25), player.getZ(), 2, 0.2, 0.1, 0.2, 0.02);
            }
        }

        List<PendingDropAction> due = List.of();
        synchronized (PENDING_DROP_PULLS_LOCK) {
            if (!PENDING_DROP_ACTIONS.isEmpty()) {
                List<PendingDropAction> remaining = new ArrayList<>();
                List<PendingDropAction> matched = new ArrayList<>();
                for (PendingDropAction action : PENDING_DROP_ACTIONS) {
                    if (action.dimension().equals(dimension)) {
                        matched.add(action);
                    } else {
                        remaining.add(action);
                    }
                }
                PENDING_DROP_ACTIONS.clear();
                PENDING_DROP_ACTIONS.addAll(remaining);
                due = matched;
            }
        }
        for (PendingDropAction action : due) {
            Entity entity = level.getEntity(action.minerId());
            if (entity instanceof LivingEntity miner && miner.isAlive()) {
                processNearbyDrops(level, miner, action.pos(), action.smelt(), action.warpToChester());
            }
        }
    }

    private static void spawnAndPullDrop(ServerLevel level, Player player, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
        pullDropToward(entity, player);
    }

    private static void processNearbyDrops(
            ServerLevel level, LivingEntity miner, BlockPos pos, boolean smelt, boolean warpToChester) {
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(TWIN_STAR_PULL_RADIUS);
        double maxDistSqr = TWIN_STAR_PULL_RADIUS * TWIN_STAR_PULL_RADIUS;
        List<ItemEntity> drops = level.getEntitiesOfClass(
                ItemEntity.class,
                box,
                item -> item.isAlive() && item.position().distanceToSqr(center) <= maxDistSqr);

        for (ItemEntity drop : drops) {
            if (smelt) {
                ItemStack current = drop.getItem();
                ItemStack smelted = PrismaticAbilities.trySmeltItemStack(level, current);
                if (smelted != current) {
                    drop.setItem(smelted);
                }
            }
            if (warpToChester && miner instanceof Player player) {
                ItemStack remainder = warpItemToChesterOrInventory(player, drop.getItem());
                if (remainder.isEmpty()) {
                    drop.discard();
                    continue;
                }
                drop.setItem(remainder);
            }
            pullDropToward(drop, miner);
        }
    }

    private static void pullDropToward(ItemEntity drop, LivingEntity miner) {
        Vec3 target = miner.position().add(0.0, 0.5, 0.0);
        Vec3 toMiner = target.subtract(drop.position());
        double dist = toMiner.length();
        if (dist > 0.05) {
            Vec3 dir = toMiner.scale(1.0 / dist);
            drop.setDeltaMovement(dir.scale(Math.min(0.65, Math.max(0.3, dist * 0.35))));
            drop.setPos(drop.position().add(dir.scale(Math.min(0.5, dist * 0.28))));
            drop.hasImpulse = true;
        }
    }
}
