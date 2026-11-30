package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Server-side Tier 3 Prismatic Brimstone ability service for all five Prismatic items.
 * Every offensive skill filters targets through {@link KidSafeTargets}, Mana costs go through
 * {@link SunsteelAbilities#consumeAbilityMana}, and block-breaking skills never touch BlockEntities
 * or place terrain fire.
 */
public final class PrismaticAbilities {
    public static final int PRISM_BOOMERANG_MANA = 25;
    public static final int PRISM_BOOMERANG_COOLDOWN = 80;
    public static final double PRISM_BOOMERANG_MAX_RANGE = 12.0;
    public static final float PRISM_BOOMERANG_DAMAGE = 6.0F;

    public static final int PRISM_SMELT_HASTE_TICKS = 80;
    public static final double PRISM_PULL_RADIUS = 6.0;

    public static final int VEIN_PULSE_MANA = 20;
    public static final int VEIN_PULSE_COOLDOWN = 100;
    public static final int VEIN_PULSE_MAX_BLOCKS = 12;

    public static final int BRIMSTONE_LEAP_MANA = 25;
    public static final int BRIMSTONE_LEAP_COOLDOWN = 90;
    public static final double BRIMSTONE_LEAP_DISTANCE = 4.5;
    public static final double BRIMSTONE_LEAP_RANGE = 5.0;
    public static final float BRIMSTONE_LEAP_DAMAGE = 9.5F;
    public static final int BRIMSTONE_LEAP_WEAKNESS_TICKS = 80;

    public static final int MAGMA_SIEVE_SPEED_TICKS = 60;
    public static final int MAGMA_SIEVE_MANA = 20;
    public static final int MAGMA_SIEVE_COOLDOWN = 80;

    public static final int FIRE_SCYTHE_MANA = 25;
    public static final int FIRE_SCYTHE_COOLDOWN = 90;
    public static final double FIRE_SCYTHE_RANGE = 5.0;
    public static final float FIRE_SCYTHE_DAMAGE = 8.0F;

    private record PendingDropAction(ResourceKey<Level> dimension, UUID minerId, BlockPos pos, boolean smelt) {}

    private static final class ActiveBoomerang {
        final ResourceKey<Level> dimension;
        final UUID ownerId;
        Vec3 pos;
        final Vec3 dir;
        double traveled;
        boolean returning;
        int age;
        final Set<UUID> hitOutbound = new HashSet<>();
        final Set<UUID> hitReturn = new HashSet<>();

        ActiveBoomerang(ResourceKey<Level> dimension, UUID ownerId, Vec3 pos, Vec3 dir) {
            this.dimension = dimension;
            this.ownerId = ownerId;
            this.pos = pos;
            this.dir = dir;
        }
    }

    private static final List<PendingDropAction> PENDING_DROP_ACTIONS = new ArrayList<>();
    private static final List<ActiveBoomerang> ACTIVE_BOOMERANGS = new CopyOnWriteArrayList<>();

    private PrismaticAbilities() {}

    /**
     * Prismatic Sword active: hurls a spinning Prism Boomerang out up to 12 blocks (stopping at
     * solid walls) and curves back to the caster, slicing {@link KidSafeTargets} hostiles twice.
     */
    public static boolean castPrismBoomerang(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, PRISM_BOOMERANG_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, PRISM_BOOMERANG_COOLDOWN);

        Vec3 start = player.getEyePosition().subtract(0.0, 0.25, 0.0);
        Vec3 dir = player.getLookAngle().normalize();
        ActiveBoomerang boomerang = new ActiveBoomerang(level.dimension(), player.getUUID(), start, dir);
        if (!stepBoomerang(level, boomerang)) {
            ACTIVE_BOOMERANGS.add(boomerang);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.3F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.65F, 1.25F);
        return true;
    }

    private static boolean stepBoomerang(ServerLevel level, ActiveBoomerang b) {
        b.age++;
        if (b.age > 28) {
            return true;
        }
        Entity ownerEntity = level.getEntity(b.ownerId);
        if (!(ownerEntity instanceof Player owner) || !owner.isAlive()) {
            return true;
        }

        if (!b.returning) {
            for (int sub = 0; sub < 2; sub++) {
                Vec3 next = b.pos.add(b.dir.scale(0.6));
                BlockPos bp = BlockPos.containing(next);
                if (!level.isInWorldBounds(bp) || !level.getBlockState(bp).getCollisionShape(level, bp).isEmpty()) {
                    b.returning = true;
                    break;
                }
                b.pos = next;
                b.traveled += 0.6;
                if (b.traveled >= PRISM_BOOMERANG_MAX_RANGE) {
                    b.returning = true;
                    break;
                }
            }

            AABB hitBox = AABB.ofSize(b.pos, 3.0, 2.4, 3.0);
            List<LivingEntity> targets = level.getEntitiesOfClass(
                    LivingEntity.class,
                    hitBox,
                    entity -> KidSafeTargets.isValidOffensiveTarget(owner, entity));
            for (LivingEntity target : targets) {
                if (b.hitOutbound.add(target.getUUID())) {
                    target.hurt(level.damageSources().playerAttack(owner), PRISM_BOOMERANG_DAMAGE);
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                }
            }
        } else {
            Vec3 target = owner.getEyePosition().subtract(0.0, 0.35, 0.0);
            Vec3 toOwner = target.subtract(b.pos);
            double dist = toOwner.length();
            if (dist <= 1.4) {
                return true;
            }
            b.pos = b.pos.add(toOwner.scale(Math.min(1.3, dist) / dist));

            AABB hitBox = AABB.ofSize(b.pos, 3.0, 2.4, 3.0);
            List<LivingEntity> targets = level.getEntitiesOfClass(
                    LivingEntity.class,
                    hitBox,
                    entity -> KidSafeTargets.isValidOffensiveTarget(owner, entity));
            for (LivingEntity entity : targets) {
                if (b.hitReturn.add(entity.getUUID())) {
                    entity.invulnerableTime = 0;
                    entity.hurt(level.damageSources().playerAttack(owner), PRISM_BOOMERANG_DAMAGE);
                    entity.igniteForSeconds(2);
                }
            }
        }

        level.sendParticles(ParticleTypes.END_ROD, b.pos.x, b.pos.y, b.pos.z, 2, 0.12, 0.12, 0.12, 0.02);
        level.sendParticles(ParticleTypes.FLAME, b.pos.x, b.pos.y, b.pos.z, 2, 0.12, 0.12, 0.12, 0.02);
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, b.pos.x, b.pos.y, b.pos.z, 2, 0.15, 0.15, 0.15, 0.03);
        return false;
    }

    /** Returns true if {@code stack} has Silk Touch enchanted. */
    public static boolean hasSilkTouch(ServerLevel level, ItemStack stack) {
        Optional<Holder.Reference<Enchantment>> holder = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(Enchantments.SILK_TOUCH);
        return holder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, stack) > 0).orElse(false);
    }

    /** Returns the smelted result of {@code stack} if a smelting recipe exists, or {@code stack} unchanged. */
    public static ItemStack trySmeltItemStack(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level);
        if (recipe.isEmpty()) {
            return stack;
        }
        ItemStack result = recipe.get().value().getResultItem(level.registryAccess());
        if (result.isEmpty()) {
            return stack;
        }
        ItemStack smelted = result.copy();
        smelted.setCount(result.getCount() * stack.getCount());
        return smelted;
    }

    /** Prismatic Pickaxe passive: mining ores grants Haste II, pulls drops, and auto-smelts unless Silk Touch. */
    public static void onPrismSmelt(ServerLevel level, LivingEntity miner, ItemStack toolStack, BlockState state, BlockPos pos) {
        if (!state.is(Tags.Blocks.ORES)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, PRISM_SMELT_HASTE_TICKS, 1));
        boolean smelt = !hasSilkTouch(level, toolStack);
        processNearbyDrops(level, miner, pos, smelt);
        synchronized (PENDING_DROP_ACTIONS) {
            PENDING_DROP_ACTIONS.add(new PendingDropAction(level.dimension(), miner.getUUID(), pos.immutable(), smelt));
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.02);
        level.sendParticles(ParticleTypes.FLAME,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.02);
    }

    /** Prismatic Pickaxe active: breaks up to 12 connected matching ore blocks without touching BlockEntities. */
    public static boolean castVeinPulse(ServerLevel level, Player player, ItemStack stack, Item item, BlockPos originPos) {
        BlockState originState = level.getBlockState(originPos);
        if (!originState.is(Tags.Blocks.ORES) || level.getBlockEntity(originPos) != null) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, VEIN_PULSE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, VEIN_PULSE_COOLDOWN);

        List<BlockPos> vein = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        BlockPos start = originPos.immutable();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty() && vein.size() < VEIN_PULSE_MAX_BLOCKS) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!currentState.is(originState.getBlock()) || !currentState.is(Tags.Blocks.ORES)
                    || level.getBlockEntity(current) != null) {
                continue;
            }
            vein.add(current);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = current.offset(dx, dy, dz);
                        if (Math.abs(next.getX() - start.getX()) <= 2
                                && Math.abs(next.getY() - start.getY()) <= 2
                                && Math.abs(next.getZ() - start.getZ()) <= 2
                                && visited.add(next)) {
                            queue.add(next);
                        }
                    }
                }
            }
        }

        boolean smelt = !hasSilkTouch(level, stack);
        int broken = 0;
        for (BlockPos pos : vein) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(originState.getBlock()) || !state.is(Tags.Blocks.ORES) || level.getBlockEntity(pos) != null) {
                continue;
            }
            List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, stack);
            level.removeBlock(pos, false);
            broken++;
            for (ItemStack drop : drops) {
                ItemStack out = smelt ? trySmeltItemStack(level, drop) : drop;
                spawnAndPullDrop(level, player, pos, out);
            }
            level.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.2, 0.2, 0.2, 0.02);
            level.sendParticles(ParticleTypes.FLAME,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.02);
        }

        if (broken > 0 && !player.isCreative()) {
            stack.hurtAndBreak(broken, player, EquipmentSlot.MAINHAND);
        }
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, PRISM_SMELT_HASTE_TICKS, 1));
        level.playSound(null, originPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.15F);
        level.playSound(null, originPos, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.65F, 1.3F);
        return broken > 0;
    }

    /**
     * Prismatic Axe active: collision-safe forward Brimstone Leap (up to 4.5 blocks) into a 5.0-block
     * fiery-prism slam dealing 9.5 dmg, 3s fire, Weakness I, and knockback while granting Fire Resistance.
     */
    public static boolean castBrimstoneLeap(ServerLevel level, Player player, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, BRIMSTONE_LEAP_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, BRIMSTONE_LEAP_COOLDOWN);

        Vec3 start = player.position();
        Vec3 look = player.getLookAngle();
        double horizLen = Math.hypot(look.x, look.z);
        Vec3 forward = horizLen > 1.0E-4
                ? new Vec3(look.x / horizLen, 0.0, look.z / horizLen)
                : new Vec3(0.0, 0.0, 1.0);
        Vec3 safePos = start;

        for (double step = 0.5; step <= BRIMSTONE_LEAP_DISTANCE; step += 0.5) {
            Vec3 candidate = start.add(forward.scale(step));
            BlockPos footPos = BlockPos.containing(candidate.x, candidate.y, candidate.z);
            BlockPos headPos = BlockPos.containing(candidate.x, candidate.y + 1.0, candidate.z);
            if (!isPassable(level, footPos) || !isPassable(level, headPos)) {
                break;
            }
            safePos = candidate;
            level.sendParticles(ParticleTypes.FLAME,
                    candidate.x, candidate.y + 0.5, candidate.z, 2, 0.15, 0.15, 0.15, 0.02);
        }

        player.teleportTo(safePos.x, safePos.y, safePos.z);
        player.fallDistance = 0.0F;

        double maxDistSqr = BRIMSTONE_LEAP_RANGE * BRIMSTONE_LEAP_RANGE;
        AABB searchBox = player.getBoundingBox().inflate(BRIMSTONE_LEAP_RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.distanceToSqr(player) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));

        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), BRIMSTONE_LEAP_DAMAGE);
            target.igniteForSeconds(3);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, BRIMSTONE_LEAP_WEAKNESS_TICKS, 0));

            double rx = target.getX() - player.getX();
            double rz = target.getZ() - player.getZ();
            double horiz = Math.hypot(rx, rz);
            double dirX = horiz > 1.0E-4 ? rx / horiz : 1.0;
            double dirZ = horiz > 1.0E-4 ? rz / horiz : 0.0;
            target.setDeltaMovement(dirX * 0.65, Math.max(target.getDeltaMovement().y, 0.3), dirZ * 0.65);
            target.hurtMarked = true;
            target.hasImpulse = true;
        }

        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0));

        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            double px = player.getX() + Math.cos(angle) * 2.8;
            double py = player.getY(0.25);
            double pz = player.getZ() + Math.sin(angle) * 2.8;
            level.sendParticles(ParticleTypes.FLAME, px, py, pz, 2, 0.12, 0.1, 0.12, 0.03);
            level.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.1, 0.1, 0.1, 0.02);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9F, 0.9F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 0.85F);
        return true;
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos)) {
            return false;
        }
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Rolls a bonus treasure item for the Magma-Sieve shovel passive. */
    public static ItemStack rollMagmaSieveTreasure(RandomSource random) {
        return switch (random.nextInt(5)) {
            case 0 -> new ItemStack(Items.GOLD_NUGGET);
            case 1 -> new ItemStack(Items.IRON_NUGGET);
            case 2 -> new ItemStack(Items.GLOWSTONE_DUST);
            case 3 -> new ItemStack(Items.COAL);
            default -> new ItemStack(Items.FLINT);
        };
    }

    /** Prismatic Shovel passive: grants Speed II, pulls drops, and has a 25% chance for bonus treasure. */
    public static void onMagmaSieve(ServerLevel level, LivingEntity miner, BlockState state, BlockPos pos) {
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return;
        }
        miner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MAGMA_SIEVE_SPEED_TICKS, 1));
        if (level.random.nextFloat() < 0.25F) {
            ItemEntity bonus = new ItemEntity(
                    level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, rollMagmaSieveTreasure(level.random));
            bonus.setDefaultPickUpDelay();
            level.addFreshEntity(bonus);
        }
        processNearbyDrops(level, miner, pos, false);
        synchronized (PENDING_DROP_ACTIONS) {
            PENDING_DROP_ACTIONS.add(new PendingDropAction(level.dimension(), miner.getUUID(), pos.immutable(), false));
        }
        level.sendParticles(ParticleTypes.FLAME,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
    }

    /** True when the block is Sand, Red Sand, or Gravel eligible for Magma-Sieve Smelt. */
    public static boolean isMagmaSieveTarget(BlockState state) {
        return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.GRAVEL);
    }

    /**
     * Prismatic Shovel active: smelts a 3x3 face of matching Sand/Red Sand (to Glass) or
     * Gravel (to Flint) safely without touching BlockEntities or fluids.
     */
    public static boolean castMagmaSieveSmelt(
            ServerLevel level, Player player, ItemStack stack, Item item, BlockPos originPos, Direction face) {
        BlockState originState = level.getBlockState(originPos);
        if (!isMagmaSieveTarget(originState)
                || !originState.getFluidState().isEmpty()
                || level.getBlockEntity(originPos) != null) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, MAGMA_SIEVE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, MAGMA_SIEVE_COOLDOWN);

        int broken = 0;
        Direction.Axis axis = face.getAxis();
        for (int u = -1; u <= 1; u++) {
            for (int v = -1; v <= 1; v++) {
                BlockPos targetPos = switch (axis) {
                    case Y -> originPos.offset(u, 0, v);
                    case X -> originPos.offset(0, v, u);
                    case Z -> originPos.offset(u, v, 0);
                };
                BlockState targetState = level.getBlockState(targetPos);
                if (!targetState.is(originState.getBlock())
                        || !targetState.getFluidState().isEmpty()
                        || level.getBlockEntity(targetPos) != null) {
                    continue;
                }
                level.removeBlock(targetPos, false);
                broken++;
                ItemStack smeltedDrop = targetState.is(Blocks.GRAVEL)
                        ? new ItemStack(Items.FLINT)
                        : new ItemStack(Items.GLASS);
                spawnAndPullDrop(level, player, targetPos, smeltedDrop);
                level.sendParticles(ParticleTypes.FLAME,
                        targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                        3, 0.2, 0.2, 0.2, 0.02);
                level.sendParticles(ParticleTypes.END_ROD,
                        targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                        2, 0.15, 0.15, 0.15, 0.02);
            }
        }

        if (broken > 0 && !player.isCreative()) {
            stack.hurtAndBreak(broken, player, EquipmentSlot.MAINHAND);
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MAGMA_SIEVE_SPEED_TICKS, 1));
        level.playSound(null, originPos, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.85F, 1.15F);
        return broken > 0;
    }

    /**
     * Prismatic Hoe active (Fire-Scythe Whirlwind): spins a 5-block fiery ember ring that slashes
     * {@link KidSafeTargets} hostiles (8.0 dmg + 2s fire) with life-steal healing (1.0 HP per hit, max 6.0)
     * and auto-harvests + replants mature crops within 3 blocks.
     */
    public static boolean castFireScythe(ServerLevel level, Player player, ItemStack stack, Item item) {
        if (player.getCooldowns().isOnCooldown(item)) {
            return false;
        }
        if (!SunsteelAbilities.consumeAbilityMana(player, FIRE_SCYTHE_MANA)) {
            return false;
        }
        player.getCooldowns().addCooldown(item, FIRE_SCYTHE_COOLDOWN);

        double maxDistSqr = FIRE_SCYTHE_RANGE * FIRE_SCYTHE_RANGE;
        AABB box = player.getBoundingBox().inflate(FIRE_SCYTHE_RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.distanceToSqr(player) <= maxDistSqr
                        && KidSafeTargets.isValidOffensiveTarget(player, entity));

        float totalHeal = 0.0F;
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), FIRE_SCYTHE_DAMAGE);
            target.igniteForSeconds(2);
            totalHeal = Math.min(6.0F, totalHeal + 1.0F);
        }
        if (totalHeal > 0.0F) {
            player.heal(totalHeal);
            level.sendParticles(ParticleTypes.HEART,
                    player.getX(), player.getY(0.85), player.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
        }

        BlockPos center = player.blockPosition();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos cropPos = center.offset(dx, dy, dz);
                    BlockState cropState = level.getBlockState(cropPos);
                    if (cropState.getBlock() instanceof CropBlock crop
                            && crop.isMaxAge(cropState)
                            && level.getBlockEntity(cropPos) == null) {
                        List<ItemStack> drops = Block.getDrops(cropState, level, cropPos, null, player, stack);
                        level.setBlock(cropPos, crop.getStateForAge(0), 3);
                        for (ItemStack drop : drops) {
                            spawnAndPullDrop(level, player, cropPos, drop);
                        }
                        level.sendParticles(ParticleTypes.FLAME,
                                cropPos.getX() + 0.5, cropPos.getY() + 0.4, cropPos.getZ() + 0.5,
                                3, 0.2, 0.2, 0.2, 0.02);
                    }
                }
            }
        }

        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            double px = player.getX() + Math.cos(angle) * 3.0;
            double pz = player.getZ() + Math.sin(angle) * 3.0;
            level.sendParticles(ParticleTypes.FLAME, px, player.getY(0.5), pz, 2, 0.1, 0.1, 0.1, 0.02);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, px, player.getY(0.5), pz, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.1F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.75F, 1.15F);
        return true;
    }

    /** Processes active Prism Boomerangs and queued drop pulls/auto-smelts for {@code level}. */
    public static void tickServerLevel(ServerLevel level) {
        ResourceKey<Level> dimension = level.dimension();

        for (ActiveBoomerang boomerang : ACTIVE_BOOMERANGS) {
            if (!boomerang.dimension.equals(dimension)) {
                continue;
            }
            if (stepBoomerang(level, boomerang)) {
                ACTIVE_BOOMERANGS.remove(boomerang);
            }
        }

        List<PendingDropAction> due = List.of();
        synchronized (PENDING_DROP_ACTIONS) {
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
                processNearbyDrops(level, miner, action.pos(), action.smelt());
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

    private static void processNearbyDrops(ServerLevel level, LivingEntity miner, BlockPos pos, boolean smelt) {
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(PRISM_PULL_RADIUS);
        double maxDistSqr = PRISM_PULL_RADIUS * PRISM_PULL_RADIUS;
        List<ItemEntity> drops = level.getEntitiesOfClass(
                ItemEntity.class,
                box,
                item -> item.isAlive() && item.position().distanceToSqr(center) <= maxDistSqr);

        for (ItemEntity drop : drops) {
            if (smelt) {
                ItemStack current = drop.getItem();
                ItemStack smelted = trySmeltItemStack(level, current);
                if (smelted != current) {
                    drop.setItem(smelted);
                }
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
            drop.setDeltaMovement(dir.scale(Math.min(0.55, Math.max(0.25, dist * 0.3))));
            drop.setPos(drop.position().add(dir.scale(Math.min(0.4, dist * 0.25))));
            drop.hasImpulse = true;
        }
    }
}
