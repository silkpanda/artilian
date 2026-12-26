package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.registry.ArtilianTags;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Watcherglass weapon and tool powers: seeing everything, and not being seen. Same strength as
 * {@link DragonscaleAbilities}, which is the other realm's set.
 *
 * <p>Every target goes through {@link KidSafeTargets}. Nothing here places a block, so nothing can be copied.
 */
public final class WatcherglassAbilities {
    public static final String SET = "watcherglass";

    public static final float UNWATCHED_HIT_BONUS = 4.0F;

    public static final int STARE_MANA = 30;
    public static final int STARE_COOLDOWN = 90;
    public static final double STARE_RANGE = 10.0;
    public static final double STARE_CONE = 0.75;
    public static final float STARE_DAMAGE = 12.0F;
    public static final int STARE_HOLD_TICKS = 40;

    public static final int THIRD_EYE_HASTE_TICKS = 100;
    public static final double PULL_RADIUS = 8.0;
    public static final int NEXT_ORE_RADIUS = 8;

    public static final int LOOK_THROUGH_MANA = 25;
    public static final int LOOK_THROUGH_COOLDOWN = 100;
    public static final int LOOK_THROUGH_DEPTH = 6;
    public static final int LOOK_THROUGH_MAX_ORES = 9;

    public static final int LOOK_AWAY_MANA = 30;
    public static final int LOOK_AWAY_COOLDOWN = 100;
    public static final double LOOK_AWAY_RANGE = 6.5;
    public static final float LOOK_AWAY_DAMAGE = 11.5F;
    public static final int LOOK_AWAY_HIDE_TICKS = 80;

    public static final int LONG_LOOK_MANA = 20;
    public static final int LONG_LOOK_COOLDOWN = 80;
    public static final double LONG_LOOK_RANGE = 20.0;
    public static final int LONG_LOOK_MAX_LOGS = 24;

    public static final int HIDE_OUT_MANA = 25;
    public static final int HIDE_OUT_COOLDOWN = 90;
    public static final int HIDE_OUT_HIDE_TICKS = 100;

    public static final int PLANTED_EYE_MANA = 25;
    public static final int PLANTED_EYE_COOLDOWN = 90;
    public static final double PLANTED_EYE_REACH = 16.0;
    public static final double PLANTED_EYE_RADIUS = 5.0;
    public static final float PLANTED_EYE_DAMAGE = 5.0F;

    static final DustParticleOptions PUPIL_DUST = new DustParticleOptions(new Vector3f(0.49F, 0.98F, 1.0F), 1.2F);
    static final DustParticleOptions LID_DUST = new DustParticleOptions(new Vector3f(0.85F, 0.27F, 0.94F), 1.3F);

    private static final DropPull DROP_PULL = new DropPull(0.28, 0.6, 0.32, 0.45, 0.25);
    private static final MinedDropQueue MINED_DROPS = new MinedDropQueue();

    private WatcherglassAbilities() {}

    /** True when {@code attacker} is in the half of the world in front of {@code target}'s face. */
    public static boolean isFacing(LivingEntity target, LivingEntity attacker) {
        Vec3 toAttacker = attacker.position().subtract(target.position()).multiply(1, 0, 1);
        Vec3 facing = Vec3.directionFromRotation(0, target.getYHeadRot());
        return toAttacker.lengthSqr() < 1.0E-4 || facing.dot(toAttacker.normalize()) > 0.0;
    }

    /** Stops {@code target} from moving. Bosses are only slowed, so nobody can freeze a boss over and over. */
    static void hold(LivingEntity target, int ticks) {
        boolean boss = target.getType().is(ArtilianTags.EntityTypes.BOSSES);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, boss ? 1 : 6));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks + 40, 0));
    }

    /** Sword: 12 damage to every foe you can see in a narrow 10-block cone, and they cannot move for 2 seconds. */
    public static boolean castStare(ServerLevel level, Player player, Item item) {
        if (!pay(player, item, STARE_MANA, STARE_COOLDOWN)) {
            return false;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        for (LivingEntity target : foesNear(level, player, player.position(), STARE_RANGE)) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eye);
            if (look.dot(toTarget.normalize()) >= STARE_CONE && player.hasLineOfSight(target)) {
                target.hurt(level.damageSources().playerAttack(player), STARE_DAMAGE);
                hold(target, STARE_HOLD_TICKS);
                openEye(level, target.position().add(0, target.getBbHeight() + 0.6, 0), look);
            }
        }
        for (double d = 1.0; d <= STARE_RANGE; d += 0.7) {
            Vec3 point = eye.add(look.scale(d));
            level.sendParticles(PUPIL_DUST, point.x, point.y, point.z, 1, d * 0.05, d * 0.05, d * 0.05, 0.0);
        }
        sound(level, player, SoundEvents.ELDER_GUARDIAN_CURSE, 0.35F, 1.7F);
        return true;
    }

    /** Pickaxe passive: Haste II, drops come to you, and a trail of light points at the next ore. */
    public static void onOreMined(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(Tags.Blocks.ORES)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, THIRD_EYE_HASTE_TICKS, 1));
        pullDrops(level, miner, pos);
        BlockPos next = nearestOre(level, pos);
        if (next != null) {
            Vec3 from = Vec3.atCenterOf(pos);
            Vec3 to = Vec3.atCenterOf(next);
            int steps = (int) Math.ceil(from.distanceTo(to) * 3);
            for (int i = 0; i <= steps; i++) {
                Vec3 p = from.lerp(to, (double) i / steps);
                level.sendParticles(PUPIL_DUST, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    /** The closest ore within {@link #NEXT_ORE_RADIUS} blocks of {@code origin}, not counting {@code origin} itself. */
    @Nullable
    public static BlockPos nearestOre(ServerLevel level, BlockPos origin) {
        return BlockPos.findClosestMatch(origin, NEXT_ORE_RADIUS, NEXT_ORE_RADIUS,
                pos -> !pos.equals(origin) && level.isLoaded(pos) && level.getBlockState(pos).is(Tags.Blocks.ORES)).orElse(null);
    }

    /** Pickaxe: pulls up to 9 ores out of the 5x5x6 of rock behind the clicked face, and leaves the wall standing. */
    public static boolean castLookThrough(
            ServerLevel level, Player player, ItemStack stack, Item item, BlockPos wall, Direction face) {
        if (!DragonscaleAbilities.isDragonBoreBreakable(level, wall, level.getBlockState(wall))) {
            return false;
        }
        Direction in = face.getOpposite();
        List<BlockPos> ores = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(wall.offset(-LOOK_THROUGH_DEPTH, -LOOK_THROUGH_DEPTH, -LOOK_THROUGH_DEPTH),
                wall.offset(LOOK_THROUGH_DEPTH, LOOK_THROUGH_DEPTH, LOOK_THROUGH_DEPTH))) {
            BlockPos offset = pos.subtract(wall);
            int depth = offset.getX() * in.getStepX() + offset.getY() * in.getStepY() + offset.getZ() * in.getStepZ();
            int side = 0;
            for (Direction.Axis axis : Direction.Axis.values()) {
                if (axis != in.getAxis()) {
                    side = Math.max(side, Math.abs(offset.get(axis)));
                }
            }
            BlockState state = level.getBlockState(pos);
            if (depth >= 0 && depth < LOOK_THROUGH_DEPTH && side <= 2 && state.is(Tags.Blocks.ORES)
                    && stack.isCorrectToolForDrops(state)
                    && DragonscaleAbilities.isDragonBoreBreakable(level, pos, state)) {
                ores.add(pos.immutable());
            }
        }
        if (ores.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.artilian.watcherglass.nothing_hiding"), true);
            return false;
        }
        if (!pay(player, item, LOOK_THROUGH_MANA, LOOK_THROUGH_COOLDOWN)) {
            return false;
        }
        ores.sort(Comparator.comparingDouble(wall::distSqr));
        List<BlockPos> taken = ores.subList(0, Math.min(ores.size(), LOOK_THROUGH_MAX_ORES));
        BlockPos front = wall.relative(face);
        for (BlockPos pos : taken) {
            breakInto(level, player, stack, pos, front);
        }
        wear(stack, player, taken.size());
        openEye(level, Vec3.atCenterOf(wall).relative(face, 0.6), Vec3.atLowerCornerOf(face.getNormal()));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, THIRD_EYE_HASTE_TICKS, 1));
        sound(level, player, SoundEvents.ENDER_EYE_DEATH, 0.8F, 0.8F);
        return true;
    }

    /** Axe: 11.5 damage around you, foes forget you, and you and friends nearby are Unseen for 4 seconds. */
    public static boolean castLookAway(ServerLevel level, Player player, Item item) {
        if (!pay(player, item, LOOK_AWAY_MANA, LOOK_AWAY_COOLDOWN)) {
            return false;
        }
        for (LivingEntity foe : foesNear(level, player, player.position(), LOOK_AWAY_RANGE)) {
            foe.hurt(level.damageSources().playerAttack(player), LOOK_AWAY_DAMAGE);
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            Vec3 away = foe.position().subtract(player.position()).multiply(1, 0, 1).normalize();
            foe.push(away.x * 0.9, 0.35, away.z * 0.9);
            foe.hurtMarked = true;
        }
        for (Player friend : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(LOOK_AWAY_RANGE))) {
            if (friend.isAlive() && !friend.isSpectator()) {
                Unseen.hide(level, friend, LOOK_AWAY_HIDE_TICKS);
            }
        }
        for (int i = 0; i < 20; i++) {
            double angle = Math.PI * 2.0 * i / 20.0;
            level.sendParticles(LID_DUST, player.getX() + Math.cos(angle) * 3.5, player.getY(0.5),
                    player.getZ() + Math.sin(angle) * 3.5, 3, 0.15, 0.3, 0.15, 0.0);
        }
        sound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
        return true;
    }

    /** Axe: fells up to 24 logs of the tree you are looking at, from up to 20 blocks away. */
    public static boolean castLongLook(ServerLevel level, Player player, ItemStack stack, Item item) {
        HitResult hit = player.pick(LONG_LOOK_RANGE, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        List<BlockPos> logs = treeLogs(level, ((BlockHitResult) hit).getBlockPos());
        if (logs.isEmpty() || !pay(player, item, LONG_LOOK_MANA, LONG_LOOK_COOLDOWN)) {
            return false;
        }
        for (BlockPos pos : logs) {
            breakInto(level, player, stack, pos, pos);
        }
        wear(stack, player, logs.size());
        level.playSound(null, logs.getFirst(), SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
        sound(level, player, SoundEvents.ENDER_EYE_DEATH, 0.6F, 1.2F);
        return true;
    }

    /**
     * The connected logs at {@code start}, or nothing unless leaves that grew there touch them. Without that check a
     * log cabin would come down from 20 blocks away.
     */
    static List<BlockPos> treeLogs(ServerLevel level, BlockPos start) {
        BlockState kind = level.getBlockState(start);
        if (!kind.is(BlockTags.LOGS)) {
            return List.of();
        }
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        Queue<BlockPos> queue = new ArrayDeque<>(seen);
        boolean grew = false;
        while (!queue.isEmpty() && logs.size() < LONG_LOOK_MAX_LOGS) {
            BlockPos log = queue.remove();
            logs.add(log);
            for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
                BlockState state = level.getBlockState(near);
                grew |= state.is(BlockTags.LEAVES)
                        && state.hasProperty(BlockStateProperties.PERSISTENT)
                        && !state.getValue(BlockStateProperties.PERSISTENT);
                if (state.is(kind.getBlock()) && level.getBlockEntity(near) == null && seen.add(near.immutable())) {
                    queue.add(near.immutable());
                }
            }
        }
        return grew ? logs : List.of();
    }

    /** Shovel passive: Speed II, Haste I, and drops come to you. */
    public static void onDirtDug(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 0));
        pullDrops(level, miner, pos);
    }

    /** Shovel: digs a 3x3x2 pocket of the clicked block, and leaves you Unseen for 5 seconds. */
    public static boolean castHideOut(
            ServerLevel level, Player player, ItemStack stack, Item item, BlockPos origin, Direction face) {
        BlockState kind = level.getBlockState(origin);
        if (!isDiggable(level, origin, kind) || !pay(player, item, HIDE_OUT_MANA, HIDE_OUT_COOLDOWN)) {
            return false;
        }
        Direction in = face.getOpposite();
        int dug = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
            if (pos.get(in.getAxis()) != origin.get(in.getAxis())) {
                continue;
            }
            for (BlockPos target : List.of(pos.immutable(), pos.relative(in))) {
                BlockState state = level.getBlockState(target);
                if (state.is(kind.getBlock()) && isDiggable(level, target, state)) {
                    breakInto(level, player, stack, target, target);
                    dug++;
                }
            }
        }
        wear(stack, player, dug);
        Unseen.hide(level, player, HIDE_OUT_HIDE_TICKS);
        sound(level, player, SoundEvents.SHOVEL_FLATTEN, 1.0F, 0.7F);
        return true;
    }

    /** Hoe: an eye opens where you look, up to 16 blocks away, and hurts, slows, weakens and marks foes around it. */
    public static boolean castPlantedEye(ServerLevel level, Player player, Item item) {
        if (!pay(player, item, PLANTED_EYE_MANA, PLANTED_EYE_COOLDOWN)) {
            return false;
        }
        Vec3 spot = player.pick(PLANTED_EYE_REACH, 1.0F, false).getLocation();
        for (LivingEntity foe : foesNear(level, player, spot, PLANTED_EYE_RADIUS)) {
            foe.hurt(level.damageSources().playerAttack(player), PLANTED_EYE_DAMAGE);
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
            foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        }
        openEye(level, spot.add(0, 1.6, 0), player.getLookAngle());
        level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    /** Hoe: crops in a 5x5 patch grow, because somebody is finally watching them. */
    public static boolean castWatchedPot(ServerLevel level, Player player, Item item, BlockPos origin) {
        if (!(level.getBlockState(origin).getBlock() instanceof CropBlock)
                || !pay(player, item, PLANTED_EYE_MANA, PLANTED_EYE_COOLDOWN)) {
            return false;
        }
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-2, 0, -2), origin.offset(2, 0, 2))) {
            for (int pulse = 0; pulse < 2; pulse++) {
                BlockState crop = level.getBlockState(pos);
                if (crop.getBlock() instanceof CropBlock && crop.getBlock() instanceof BonemealableBlock growable
                        && growable.isValidBonemealTarget(level, pos, crop)) {
                    growable.performBonemeal(level, level.random, pos, crop);
                    level.sendParticles(PUPIL_DUST, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 2, 0.25, 0.2, 0.25, 0.0);
                }
            }
        }
        level.playSound(null, origin, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    /** Draws an open eye, two lids and a pupil, facing along {@code toward}. */
    static void openEye(ServerLevel level, Vec3 center, Vec3 toward) {
        Vec3 side = Math.abs(toward.y) > 0.95 ? new Vec3(1, 0, 0) : toward.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = side.cross(toward).normalize();
        for (int i = 0; i <= 12; i++) {
            double x = i / 6.0 - 1.0;
            double lid = 0.45 * (1.0 - x * x);
            for (int sign = -1; sign <= 1; sign += 2) {
                Vec3 p = center.add(side.scale(x * 0.9)).add(up.scale(lid * sign));
                level.sendParticles(LID_DUST, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        level.sendParticles(PUPIL_DUST, center.x, center.y, center.z, 8, 0.1, 0.1, 0.1, 0.0);
    }

    static void tickServerLevel(ServerLevel level) {
        MINED_DROPS.run(level);
        if (level.getGameTime() % 4 == 0) {
            for (ServerPlayer player : level.players()) {
                WatcherglassOreBlock.shutWhatIsLookedAt(level, player);
            }
        }
    }

    static void clearState() {
        MINED_DROPS.clear();
    }

    private static boolean pay(Player player, Item item, int mana, int cooldown) {
        if (player.getCooldowns().isOnCooldown(item) || !SunsteelAbilities.consumeAbilityMana(player, mana)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, cooldown);
        return true;
    }

    static List<LivingEntity> foesNear(ServerLevel level, Player player, Vec3 center, double range) {
        return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, range * 2, range * 2, range * 2),
                entity -> entity.position().distanceToSqr(center) <= range * range
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));
    }

    private static boolean isDiggable(ServerLevel level, BlockPos pos, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                && state.getFluidState().isEmpty()
                && level.getBlockEntity(pos) == null;
    }

    private static void breakInto(ServerLevel level, Player player, ItemStack tool, BlockPos pos, BlockPos dropAt) {
        BlockState state = level.getBlockState(pos);
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, tool);
        level.removeBlock(pos, false);
        for (ItemStack drop : drops) {
            DROP_PULL.spawnAndPull(level, player, dropAt, drop);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.02);
    }

    private static void wear(ItemStack stack, Player player, int blocks) {
        if (blocks > 0 && !player.isCreative()) {
            stack.hurtAndBreak(blocks, player, EquipmentSlot.MAINHAND);
        }
    }

    /** The block's own drops do not exist yet when a tool's mining perk runs, so they are pulled at the end of the tick. */
    private static void pullDrops(ServerLevel level, LivingEntity miner, BlockPos pos) {
        BlockPos dropPos = pos.immutable();
        DROP_PULL.pullNear(level, miner, dropPos, PULL_RADIUS);
        MINED_DROPS.add(level, miner, m -> DROP_PULL.pullNear(level, m, dropPos, PULL_RADIUS));
    }

    private static void sound(ServerLevel level, Player player, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
