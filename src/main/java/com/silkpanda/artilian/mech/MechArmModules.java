package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.safety.KidSafeTargets;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/**
 * Phase 10 Stage 3: Swappable Mech Arm Modules (Combat, Mining & Co-op Utility)
 * with strict {@link KidSafeTargets} filtering, {@code BlockEntity} protection,
 * item-target anti-hijack, and configurable terrain-mining safety (P10-03).
 */
public final class MechArmModules {
    public static final String ARM_STANDARD_FIST = "standard_fist";
    public static final String ARM_SUNSTEEL_SHIELD = "sunsteel_shield_arm";
    public static final String ARM_STARLIGHT_PLASMA = "starlight_plasma_cannon";
    public static final String ARM_PRISMATIC_DRILL = "prismatic_drill_arm";
    public static final String ARM_GRAPPLE_CLAW = "grapple_magnet_claw";
    public static final String ARM_DRAGONFIRE_FROST = "dragonfire_frost_blaster";

    public static final List<String> ALL_ARM_MODULES = List.of(
            ARM_STANDARD_FIST,
            ARM_SUNSTEEL_SHIELD,
            ARM_STARLIGHT_PLASMA,
            ARM_PRISMATIC_DRILL,
            ARM_GRAPPLE_CLAW,
            ARM_DRAGONFIRE_FROST);

    private MechArmModules() {}

    /** Master kill-switch for Phase 10 Stage 3 Arm Modules (used for red-proof verification). */
    public static boolean isArmModulesEnabled() {
        return true;
    }

    public static float energyCostFor(String moduleId) {
        return switch (moduleId) {
            case ARM_SUNSTEEL_SHIELD -> 16.0F;
            case ARM_STARLIGHT_PLASMA -> 18.0F;
            case ARM_PRISMATIC_DRILL -> 12.0F;
            case ARM_GRAPPLE_CLAW -> 14.0F;
            case ARM_DRAGONFIRE_FROST -> 20.0F;
            default -> 8.0F;
        };
    }

    public static int cooldownTicksFor(String moduleId) {
        return switch (moduleId) {
            case ARM_SUNSTEEL_SHIELD -> 40;
            case ARM_STARLIGHT_PLASMA -> 24;
            case ARM_PRISMATIC_DRILL -> 18;
            case ARM_GRAPPLE_CLAW -> 22;
            case ARM_DRAGONFIRE_FROST -> 28;
            default -> 14;
        };
    }

    public static boolean fireArm(ArtilianMechEntity mech, ServerPlayer pilot, boolean rightArm) {
        if (!isArmModulesEnabled() || !mech.isAlive() || pilot.isSpectator() || !mech.canPilot(pilot)) {
            return false;
        }
        if (mech.getArmCooldownTicks(rightArm) > 0) {
            return false;
        }
        String moduleId = mech.getModule(rightArm ? MechSlot.RIGHT_ARM : MechSlot.LEFT_ARM);
        float cost = energyCostFor(moduleId);
        if (!mech.consumeEnergy(cost)) {
            return false;
        }

        boolean fired = switch (moduleId) {
            case ARM_SUNSTEEL_SHIELD -> fireSunsteelShield(mech, pilot);
            case ARM_STARLIGHT_PLASMA -> fireStarlightPlasma(mech, pilot);
            case ARM_PRISMATIC_DRILL -> firePrismaticDrill(mech, pilot);
            case ARM_GRAPPLE_CLAW -> fireGrappleMagnetClaw(mech, pilot);
            case ARM_DRAGONFIRE_FROST -> fireDragonfireFrostBlaster(mech, pilot, rightArm);
            default -> fireStandardFist(mech, pilot);
        };

        if (fired) {
            mech.setArmCooldownTicks(rightArm, cooldownTicksFor(moduleId));
            mech.triggerArmSwing(rightArm);
            QuestBoardService.onMechArmOrCoPilotStrike(pilot);
        }
        return fired;
    }

    private static Vec3 cockpitOrigin(ArtilianMechEntity mech) {
        return new Vec3(mech.getX(), mech.getY() + 5.6, mech.getZ());
    }

    private static Vec3 horizontalForward(ArtilianMechEntity mech, ServerPlayer pilot) {
        Vec3 look = pilot.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            return Vec3.directionFromRotation(0.0F, mech.getYRot());
        }
        return flat.normalize();
    }

    private static boolean fireStandardFist(ArtilianMechEntity mech, ServerPlayer pilot) {
        ServerLevel level = (ServerLevel) mech.level();
        Vec3 forward = horizontalForward(mech, pilot);
        Vec3 center = mech.position().add(0.0, 2.5, 0.0).add(forward.scale(3.2));
        AABB box = new AABB(center, center).inflate(3.4);

        float dmgMult = MechTiers.armDamageMultiplierFor(mech.getModule(MechSlot.CHASSIS));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, target)) {
                continue;
            }
            target.hurt(level.damageSources().playerAttack(pilot), 8.0F * dmgMult);
            target.knockback(0.95, -forward.x, -forward.z);
        }

        level.playSound(null, mech.getX(), mech.getY() + 4.0, mech.getZ(),
                SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.0F, 0.85F);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z, 14, 0.8, 0.5, 0.8, 0.12);
        return true;
    }

    private static boolean fireSunsteelShield(ArtilianMechEntity mech, ServerPlayer pilot) {
        ServerLevel level = (ServerLevel) mech.level();
        mech.heal(12.0F);

        AABB allyBox = mech.getBoundingBox().inflate(8.0);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, allyBox)) {
            if (entity instanceof Player p && !p.isSpectator()) {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 1, false, true, true));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, true, true));
            } else if (entity instanceof ArtilianPetEntity pet && (pet.isTamed() || pet.isBefriended())) {
                pet.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 1, false, true, true));
                pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, true, true));
            }
        }

        AABB repelBox = mech.getBoundingBox().inflate(6.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, repelBox)) {
            if (target == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, target)) {
                continue;
            }
            Vec3 away = target.position().subtract(mech.position());
            Vec3 dir = away.horizontalDistanceSqr() > 1.0E-4
                    ? new Vec3(away.x, 0.0, away.z).normalize()
                    : new Vec3(1.0, 0.0, 0.0);
            target.knockback(1.15, -dir.x, -dir.z);
        }

        ArtilianVfx.playSound(level, mech.getX(), mech.getY() + 4.5, mech.getZ(),
                ArtilianSounds.BOSS_TELEGRAPH_BELL.get(), SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS, 1.0F, 1.15F);
        ArtilianVfx.spawnRing(level, ArtilianParticles.STARLIGHT_SPARK.get(),
                mech.position().add(0.0, 2.5, 0.0), 3.6, 20, 0.04);
        return true;
    }

    private static boolean fireStarlightPlasma(ArtilianMechEntity mech, ServerPlayer pilot) {
        ServerLevel level = (ServerLevel) mech.level();
        Vec3 origin = cockpitOrigin(mech);
        Vec3 look = pilot.getLookAngle().normalize();
        double range = 24.0;
        Vec3 end = origin.add(look.scale(range));

        LivingEntity primaryHit = null;
        Vec3 impactPos = end;
        double bestDist = range + 1.0;

        AABB searchBox = new AABB(origin, end).inflate(2.0);
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (candidate == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, candidate)) {
                continue;
            }
            AABB inflated = candidate.getBoundingBox().inflate(0.75);
            var hit = inflated.clip(origin, end);
            if (hit.isPresent()) {
                double d = origin.distanceTo(hit.get());
                if (d < bestDist) {
                    bestDist = d;
                    primaryHit = candidate;
                    impactPos = hit.get();
                }
            }
        }

        float dmgMult = MechTiers.armDamageMultiplierFor(mech.getModule(MechSlot.CHASSIS));
        if (primaryHit != null) {
            primaryHit.hurt(level.damageSources().indirectMagic(mech, pilot), 14.0F * dmgMult);
            primaryHit.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            primaryHit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0));
        }

        AABB splashBox = new AABB(impactPos, impactPos).inflate(3.5);
        for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, splashBox)) {
            if (nearby == mech || nearby == primaryHit || !KidSafeTargets.isValidOffensiveTarget(pilot, nearby)) {
                continue;
            }
            nearby.hurt(level.damageSources().indirectMagic(mech, pilot), 7.0F * dmgMult);
            nearby.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }

        for (int step = 1; step <= 18; step++) {
            double t = step / 18.0;
            Vec3 p = origin.lerp(impactPos, t);
            level.sendParticles(ArtilianParticles.STARLIGHT_SPARK.get(), p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.01);
        }
        ArtilianVfx.playSound(level, origin.x, origin.y, origin.z,
                ArtilianSounds.SPELL_STARFALL_LANTERN.get(), SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS, 1.0F, 1.3F);
        return true;
    }

    private static boolean firePrismaticDrill(ArtilianMechEntity mech, ServerPlayer pilot) {
        ServerLevel level = (ServerLevel) mech.level();
        Vec3 forward = horizontalForward(mech, pilot);
        Vec3 meleeCenter = mech.position().add(0.0, 2.5, 0.0).add(forward.scale(3.2));
        AABB meleeBox = new AABB(meleeCenter, meleeCenter).inflate(3.3);

        float dmgMult = MechTiers.armDamageMultiplierFor(mech.getModule(MechSlot.CHASSIS));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, meleeBox)) {
            if (target == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, target)) {
                continue;
            }
            target.hurt(level.damageSources().playerAttack(pilot), 10.0F * dmgMult);
        }

        Vec3 origin = cockpitOrigin(mech);
        Vec3 look = pilot.getLookAngle().normalize();
        BlockHitResult hit = level.clip(new ClipContext(
                origin, origin.add(look.scale(10.0)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mech));

        if (hit.getType() == HitResult.Type.BLOCK) {
            if (!ArtilianConfig.isMechTerrainMiningAllowed()) {
                pilot.displayClientMessage(Component.translatable("message.artilian.mech.drill_mining_disabled"), true);
            } else {
                BlockPos centerPos = hit.getBlockPos();
                Direction face = hit.getDirection();
                for (int u = -1; u <= 1; u++) {
                    for (int v = -1; v <= 1; v++) {
                        BlockPos pos = offsetPerpendicular(centerPos, face, u, v);
                        BlockState state = level.getBlockState(pos);
                        if (state.isAir() || !state.getFluidState().isEmpty()) {
                            continue;
                        }
                        // P10-03: strict BlockEntity protection (never break chests, altars, bays, etc.)
                        if (level.getBlockEntity(pos) != null) {
                            continue;
                        }
                        float hardness = state.getDestroySpeed(level, pos);
                        if (hardness < 0.0F || hardness >= 50.0F) {
                            continue;
                        }
                        level.destroyBlock(pos, true, pilot);
                    }
                }
            }
        }

        level.playSound(null, mech.getX(), mech.getY() + 4.0, mech.getZ(),
                SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.0F, 1.25F);
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, meleeCenter.x, meleeCenter.y, meleeCenter.z,
                14, 0.8, 0.6, 0.8, 0.08);
        return true;
    }

    private static BlockPos offsetPerpendicular(BlockPos center, Direction face, int u, int v) {
        return switch (face.getAxis()) {
            case Y -> center.offset(u, 0, v);
            case X -> center.offset(0, v, u);
            case Z -> center.offset(u, v, 0);
        };
    }

    private static boolean fireGrappleMagnetClaw(ArtilianMechEntity mech, ServerPlayer pilot) {
        ServerLevel level = (ServerLevel) mech.level();
        UUID pilotUuid = pilot.getUUID();

        AABB lootBox = mech.getBoundingBox().inflate(14.0);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, lootBox)) {
            if (!item.isAlive() || item.hasPickUpDelay()) {
                continue;
            }
            UUID targetOwner = item.getTarget();
            if (targetOwner != null && !pilotUuid.equals(targetOwner)) {
                continue;
            }
            Vec3 pull = pilot.position().add(0.0, 1.0, 0.0).subtract(item.position());
            double len = pull.length();
            if (len > 0.25) {
                item.setDeltaMovement(pull.normalize().scale(Math.min(1.1, 0.35 + len * 0.06)));
                item.hurtMarked = true;
            }
        }

        Vec3 origin = cockpitOrigin(mech);
        Vec3 look = pilot.getLookAngle().normalize();
        Vec3 end = origin.add(look.scale(16.0));
        LivingEntity yanked = null;
        double bestDist = 17.0;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, end).inflate(2.2))) {
            if (candidate == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, candidate)) {
                continue;
            }
            var hit = candidate.getBoundingBox().inflate(0.9).clip(origin, end);
            if (hit.isPresent()) {
                double d = origin.distanceTo(hit.get());
                if (d < bestDist) {
                    bestDist = d;
                    yanked = candidate;
                }
            }
        }

        if (yanked != null) {
            float dmgMult = MechTiers.armDamageMultiplierFor(mech.getModule(MechSlot.CHASSIS));
            yanked.hurt(level.damageSources().playerAttack(pilot), 6.0F * dmgMult);
            yanked.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            Vec3 toMech = mech.position().add(0.0, 1.5, 0.0).subtract(yanked.position());
            if (toMech.lengthSqr() > 1.0E-4) {
                Vec3 dir = toMech.normalize();
                yanked.setDeltaMovement(dir.x * 1.1, 0.35, dir.z * 1.1);
                yanked.hurtMarked = true;
            }
        } else {
            BlockHitResult blockHit = level.clip(new ClipContext(
                    origin, origin.add(look.scale(18.0)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mech));
            if (blockHit.getType() == HitResult.Type.BLOCK) {
                Vec3 grappleDir = blockHit.getLocation().subtract(mech.position()).normalize();
                mech.setDeltaMovement(mech.getDeltaMovement().add(grappleDir.x * 0.85, 0.48, grappleDir.z * 0.85));
                mech.hurtMarked = true;
            }
        }

        ArtilianVfx.playSound(level, origin.x, origin.y, origin.z,
                ArtilianSounds.SPELL_STARLIGHT_VORTEX.get(), SoundEvents.FISHING_BOBBER_RETRIEVE,
                SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }

    private static boolean fireDragonfireFrostBlaster(ArtilianMechEntity mech, ServerPlayer pilot, boolean rightArm) {
        ServerLevel level = (ServerLevel) mech.level();
        Vec3 origin = mech.position().add(0.0, 3.0, 0.0);
        Vec3 forward = pilot.getLookAngle().normalize();
        AABB coneBox = mech.getBoundingBox().inflate(14.0);

        float dmgMult = MechTiers.armDamageMultiplierFor(mech.getModule(MechSlot.CHASSIS));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, coneBox)) {
            if (target == mech || !KidSafeTargets.isValidOffensiveTarget(pilot, target)) {
                continue;
            }
            Vec3 toTarget = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(origin);
            double dist = toTarget.length();
            if (dist > 14.0 || dist < 1.0E-4) {
                continue;
            }
            if (toTarget.normalize().dot(forward) < 0.35) {
                continue;
            }
            if (rightArm) {
                // Frost mode (right arm)
                target.hurt(level.damageSources().freeze(), 11.0F * dmgMult);
                target.setTicksFrozen(Math.max(target.getTicksFrozen(), 160));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            } else {
                // Dragonfire mode (left arm)
                target.hurt(level.damageSources().inFire(), 11.0F * dmgMult);
                target.igniteForSeconds(4.0F);
            }
        }

        Vec3 burstPos = origin.add(forward.scale(5.0));
        if (rightArm) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, burstPos.x, burstPos.y, burstPos.z, 24, 1.5, 0.8, 1.5, 0.06);
            ArtilianVfx.playSound(level, origin.x, origin.y, origin.z,
                    ArtilianSounds.SPELL_FROST_BLOSSOM.get(), SoundEvents.GLASS_BREAK,
                    SoundSource.PLAYERS, 1.0F, 1.05F);
        } else {
            level.sendParticles(ParticleTypes.FLAME, burstPos.x, burstPos.y, burstPos.z, 24, 1.5, 0.8, 1.5, 0.06);
            level.playSound(null, origin.x, origin.y, origin.z,
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F);
        }
        return true;
    }
}
