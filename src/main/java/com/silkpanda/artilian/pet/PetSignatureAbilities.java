package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.mana.ManaService;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Species-specific combat signature abilities for all 20 Artilian pets.
 * Every AoE, chain, and knockback sub-target is strictly filtered through
 * {@link PetService#isValidBattleTarget(Player, LivingEntity)} with zero terrain griefing.
 */
public final class PetSignatureAbilities {
    private PetSignatureAbilities() {}

    /**
     * Executes the pet's species-specific signature ability when its cooldown is ready.
     */
    public static void triggerSignature(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        Player owner = pet.getOwnerInLevel();
        if (target == null || !PetService.isValidCombatTargetForPet(pet, target)) {
            return;
        }
        if (pet instanceof CrystalFoxEntity) {
            triggerPrismShardNova(pet, target, level, owner);
        } else if (pet instanceof EmberDrakeEntity) {
            triggerCinderBreathCone(pet, target, level, owner);
        } else if (pet instanceof ZaphoxEntity) {
            triggerChainArcDash(pet, target, level);
        } else if (pet instanceof GalecornEntity) {
            triggerTailwindGust(pet, target, level, owner);
        } else if (pet instanceof PeepkinEntity) {
            triggerStarlitBlinkHex(pet, target, level);
        } else if (pet instanceof PrismlingEntity) {
            triggerPrismaticAdaptation(pet, target, level, owner);
        } else if (pet instanceof FlurrywingEntity) {
            triggerFrostGaleRing(pet, target, level);
        } else if (pet instanceof FrogduckEntity) {
            triggerTidalSplashHop(pet, target, level, owner);
        } else if (pet instanceof ZapkinEntity) {
            triggerStaticOvercharge(pet, target, level, owner);
        } else if (pet instanceof SunbeamEntity) {
            triggerSolarHaloPulse(pet, target, level, owner);
        } else if (pet instanceof ShadowWispEntity) {
            triggerUmbralSiphon(pet, target, level);
        } else if (pet instanceof CinderCragEntity) {
            triggerMagmaQuake(pet, target, level);
        } else if (pet instanceof BlinkyEntity) {
            triggerOcularGazeBeam(pet, target, level, owner);
        } else if (pet instanceof CanopyDragonlingEntity) {
            triggerVerdantBreath(pet, target, level, owner);
        } else if (pet instanceof AmberDragonlingEntity) {
            triggerAmberFlameBurst(pet, target, level, owner);
        } else if (pet instanceof StormDragonlingEntity) {
            triggerTempestChain(pet, target, level, owner);
        } else if (pet instanceof FangwingEntity) {
            triggerNightfangLunge(pet, target, level);
        } else if (pet instanceof VinerEntity) {
            triggerTidalVineSnare(pet, target, level, owner);
        } else if (pet instanceof SolarwingEntity) {
            triggerSolarScreech(pet, target, level, owner);
        } else if (pet instanceof StarlightStarBrightEntity) {
            triggerSevenfoldStarlightGaze(pet, target, level);
        } else if (pet instanceof NightLionEntity) {
            triggerCrimsonGazePounce(pet, target, level);
        } else if (pet instanceof NightWeaverEntity) {
            triggerShadowWebSnare(pet, target, level);
        } else {
            pet.attackElementAgainst(target).applySignatureEffect(pet, target, level);
        }
    }

    public static String getSignatureKey(ArtilianPetEntity pet) {
        if (pet instanceof CrystalFoxEntity) return "signature.artilian.crystal_fox";
        if (pet instanceof EmberDrakeEntity) return "signature.artilian.ember_drake";
        if (pet instanceof ZaphoxEntity) return "signature.artilian.zaphox";
        if (pet instanceof GalecornEntity) return "signature.artilian.galecorn";
        if (pet instanceof PeepkinEntity) return "signature.artilian.peepkin";
        if (pet instanceof PrismlingEntity) return "signature.artilian.prismling";
        if (pet instanceof FlurrywingEntity) return "signature.artilian.flurrywing";
        if (pet instanceof FrogduckEntity) return "signature.artilian.frogduck";
        if (pet instanceof ZapkinEntity) return "signature.artilian.zapkin";
        if (pet instanceof SunbeamEntity) return "signature.artilian.sunbeam";
        if (pet instanceof ShadowWispEntity) return "signature.artilian.shadow_wisp";
        if (pet instanceof CinderCragEntity) return "signature.artilian.cinder_crag";
        if (pet instanceof BlinkyEntity) return "signature.artilian.blinky";
        if (pet instanceof CanopyDragonlingEntity) return "signature.artilian.canopy_dragonling";
        if (pet instanceof AmberDragonlingEntity) return "signature.artilian.amber_dragonling";
        if (pet instanceof StormDragonlingEntity) return "signature.artilian.storm_dragonling";
        if (pet instanceof FangwingEntity) return "signature.artilian.fangwing";
        if (pet instanceof VinerEntity) return "signature.artilian.viner";
        if (pet instanceof SolarwingEntity) return "signature.artilian.solarwing";
        if (pet instanceof StarlightStarBrightEntity) return "signature.artilian.starlight_star_bright";
        if (pet instanceof NightLionEntity) return "signature.artilian.night_lion";
        if (pet instanceof NightWeaverEntity) return "signature.artilian.night_weaver";
        return "signature.artilian.default";
    }

    // ---- Species Signature Implementations ----

    private static void triggerPrismShardNova(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.END_ROD, target.position().add(0, 0.7, 0), 2.5, 16);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 0.85F, 1.4F);
        int maxTargets = evolved ? 4 : 3;
        float damage = evolved ? 3.5F : 2.0F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, maxTargets)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
        }
    }

    private static void triggerCinderBreathCone(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.FLAME, target.position().add(0, 0.6, 0), 2.2, 18);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.NEUTRAL, 0.7F, 1.3F);
        int maxTargets = evolved ? 7 : 6;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 3.5, maxTargets)) {
            if (evolved) {
                hurtWithBonusHit(enemy, level.damageSources().mobAttack(pet), 1.5F);
            }
            enemy.igniteForSeconds(3.0F);
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 10.0 * 10.0) {
            owner.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0));
        }
    }

    private static void triggerChainArcDash(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.7), target.getZ(),
                14, 0.4, 0.4, 0.4, 0.08);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.45F, 1.8F);
        int maxTargets = evolved ? 3 : 2;
        float damage = evolved ? 4.0F : 2.5F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 5.0, maxTargets)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, enemy.getX(), enemy.getY(0.7), enemy.getZ(),
                    8, 0.25, 0.25, 0.25, 0.05);
        }
        pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
    }

    private static void triggerTailwindGust(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.CLOUD, pet.position().add(0, 0.5, 0), 2.6, 16);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 0.6F, 1.35F);
        int maxTargets = evolved ? 7 : 6;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.0, maxTargets)) {
            if (evolved) {
                hurtWithBonusHit(enemy, level.damageSources().mobAttack(pet), 1.5F);
            }
            enemy.setDeltaMovement(enemy.getDeltaMovement().add(0.0, 0.38, 0.0));
            enemy.hasImpulse = true;
            enemy.hurtMarked = true;
        }
        for (LivingEntity ally : findFriendlyAllies(pet, level, 6.0)) {
            ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            ally.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0));
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 36.0) {
            owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            owner.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0));
        }
    }

    private static void triggerStarlitBlinkHex(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY(0.6), target.getZ(),
                14, 0.35, 0.35, 0.35, 0.08);
        level.sendParticles(ParticleTypes.GLOW, pet.getX(), pet.getY(0.7), pet.getZ(),
                8, 0.25, 0.25, 0.25, 0.03);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.55F, 1.5F);
        int blindTicks = evolved ? 70 : 50;
        int glowTicks = evolved ? 100 : 80;
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.0, 2)) {
                hurtWithMagic(pet, enemy, 2.5F);
                enemy.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blindTicks, 0));
                enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowTicks, 0));
            }
            pet.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0));
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
        } else {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blindTicks, 0));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowTicks, 0));
            pet.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0));
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
        }
    }

    private static void triggerPrismaticAdaptation(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.END_ROD, target.position().add(0, 0.7, 0), evolved ? 2.4 : 1.8, evolved ? 18 : 12);
        if (evolved) {
            spawnRing(level, ParticleTypes.GLOW, pet.position().add(0, 0.9, 0), 2.2, 16);
        }
        level.sendParticles(ParticleTypes.HEART, pet.getX(), pet.getY(0.9), pet.getZ(),
                evolved ? 6 : 4, 0.2, 0.2, 0.2, 0.02);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ALLAY_AMBIENT_WITH_ITEM, SoundSource.NEUTRAL, 0.8F, 1.4F);
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.0, 2)) {
                hurtWithMagic(pet, enemy, 4.0F);
            }
        } else {
            hurtWithMagic(pet, target, 2.5F);
        }
        float healAmount = evolved ? 3.0F : 2.0F;
        pet.heal(healAmount);
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 10.0 * 10.0) {
            owner.heal(healAmount);
            if (evolved) {
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
            }
        }
    }

    private static void triggerFrostGaleRing(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.SNOWFLAKE, target.position().add(0, 0.6, 0), evolved ? 3.4 : 2.8, evolved ? 28 : 20);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.POWDER_SNOW_BREAK, SoundSource.NEUTRAL, 0.85F, 1.25F);
        double radius = evolved ? 5.0 : 4.0;
        int maxTargets = evolved ? 8 : 6;
        int slowTicks = evolved ? 100 : 80;
        int slowAmp = evolved ? 2 : 1;
        int weakTicks = evolved ? 80 : 60;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), radius, maxTargets)) {
            if (evolved) {
                hurtWithMagic(pet, enemy, 2.5F);
            }
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, slowAmp));
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weakTicks, 0));
        }
        if (evolved) {
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
        }
    }

    private static void triggerTidalSplashHop(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.SPLASH, target.position().add(0, 0.5, 0), evolved ? 3.2 : 2.6, evolved ? 28 : 20);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_SPLASH, SoundSource.NEUTRAL, 0.8F, 1.2F);
        pet.clearFire();
        pet.heal(evolved ? 3.5F : 2.5F);
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 10.0 * 10.0) {
            owner.clearFire();
            if (evolved) {
                owner.heal(2.5F);
            }
        }
        Vec3 center = target.position();
        double radius = evolved ? 5.0 : 4.0;
        int maxTargets = evolved ? 8 : 6;
        int slowTicks = evolved ? 80 : 60;
        int slowAmp = evolved ? 2 : 1;
        double pushScale = evolved ? 0.55 : 0.45;
        double liftY = evolved ? 0.25 : 0.2;
        for (LivingEntity enemy : findValidHostiles(pet, level, center, radius, maxTargets)) {
            if (evolved) {
                hurtWithMagic(pet, enemy, 2.5F);
            }
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, slowAmp));
            Vec3 away = enemy.position().subtract(pet.position());
            Vec3 flat = new Vec3(away.x, 0.0, away.z);
            Vec3 push = flat.lengthSqr() > 1.0E-4 ? flat.normalize().scale(pushScale) : Vec3.ZERO;
            enemy.setDeltaMovement(enemy.getDeltaMovement().add(push.x, liftY, push.z));
            enemy.hasImpulse = true;
            enemy.hurtMarked = true;
        }
    }

    private static void triggerStaticOvercharge(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.7), target.getZ(),
                evolved ? 20 : 14, 0.35, 0.35, 0.35, 0.07);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.65F);
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, 2)) {
                hurtWithMagic(pet, enemy, 4.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            }
        } else {
            hurtWithMagic(pet, target, 2.5F);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }
        if (owner instanceof ServerPlayer serverPlayer && serverPlayer.isAlive() && pet.distanceToSqr(serverPlayer) <= 16.0 * 16.0) {
            if (ManaData.get(serverPlayer).restore(evolved ? 14 : 8)) {
                ManaService.sync(serverPlayer);
            }
            if (evolved) {
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, serverPlayer.getX(), serverPlayer.getY(1.0), serverPlayer.getZ(),
                    evolved ? 10 : 6, 0.25, 0.25, 0.25, 0.03);
        }
    }

    private static void triggerSolarHaloPulse(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.WAX_ON, pet.position().add(0, 0.8, 0), 2.8, 18);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.45F);
        float healAmount = evolved ? 3.5F : 2.0F;
        for (LivingEntity ally : findFriendlyAllies(pet, level, 5.0)) {
            ally.heal(healAmount);
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 25.0) {
            owner.heal(healAmount);
            owner.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, evolved ? 100 : 80, evolved ? 1 : 0));
        }
        int maxTargets = evolved ? 7 : 6;
        int debuffTicks = evolved ? 80 : 60;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, maxTargets)) {
            if (evolved) {
                hurtWithMagic(pet, enemy, 2.0F);
            }
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, debuffTicks, 0));
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, debuffTicks, 0));
        }
    }

    private static void triggerUmbralSiphon(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY(0.7), target.getZ(),
                evolved ? 18 : 12, 0.3, 0.3, 0.3, 0.06);
        level.sendParticles(ParticleTypes.HEART, pet.getX(), pet.getY(0.85), pet.getZ(),
                evolved ? 6 : 4, 0.2, 0.2, 0.2, 0.02);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PHANTOM_BITE, SoundSource.NEUTRAL, 0.6F, 1.35F);
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, 2)) {
                hurtWithMagic(pet, enemy, 4.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 70, 0));
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
            }
            pet.heal(4.0F);
            pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0));
        } else {
            hurtWithMagic(pet, target, 2.5F);
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            pet.heal(2.5F);
        }
    }

    private static void triggerMagmaQuake(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.FLAME, target.position().add(0, 0.3, 0), 3.0, 20);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.BASALT_BREAK, SoundSource.NEUTRAL, 0.9F, 0.75F);
        int maxTargets = evolved ? 7 : 6;
        float damage = evolved ? 4.0F : 2.5F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, maxTargets)) {
            hurtWithBonusHit(enemy, level.damageSources().mobAttack(pet), damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            enemy.igniteForSeconds(2.0F);
        }
        pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
    }

    private static void triggerOcularGazeBeam(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.GLOW, target.getX(), target.getY(0.8), target.getZ(),
                14, 0.3, 0.3, 0.3, 0.04);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.GUARDIAN_ATTACK, SoundSource.NEUTRAL, 0.6F, 1.5F);
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 5.0, 2)) {
                hurtWithMagic(pet, enemy, 4.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
            }
            if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 12.0 * 12.0) {
                owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0));
                owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            }
        } else {
            hurtWithMagic(pet, target, 2.5F);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
            if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 12.0 * 12.0) {
                owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 120, 0));
            }
        }
    }

    private static void triggerVerdantBreath(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean adult = pet.isEvolved();
        spawnRing(level, ParticleTypes.HAPPY_VILLAGER, pet.position().add(0, 0.7, 0), adult ? 3.6 : 3.0, adult ? 24 : 18);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                SoundEvents.AZALEA_LEAVES_STEP, SoundSource.NEUTRAL, 0.85F, 1.2F);
        float healAmount = adult ? 4.0F : 2.5F;
        for (LivingEntity ally : findFriendlyAllies(pet, level, adult ? 7.5 : 6.0)) {
            ally.heal(healAmount);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, adult ? 80 : 60, 0));
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 36.0) {
            owner.heal(healAmount);
            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, adult ? 80 : 60, 0));
        }
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, adult ? 8 : 6)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, adult ? 80 : 60, 0));
            if (adult) {
                hurtWithMagic(pet, enemy, 1.5F);
            }
        }
    }

    private static void triggerAmberFlameBurst(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean adult = pet.isEvolved();
        spawnRing(level, ParticleTypes.DRAGON_BREATH, target.position().add(0, 0.7, 0), adult ? 3.4 : 2.8, adult ? 26 : 20);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 0.45F, 1.6F);
        float damage = adult ? 4.5F : 3.0F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), adult ? 5.2 : 4.5, adult ? 8 : 6)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.igniteForSeconds(adult ? 4.0F : 3.0F);
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 10.0 * 10.0) {
            owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, adult ? 80 : 60, 0));
        }
    }

    private static void triggerTempestChain(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean adult = pet.isEvolved();
        spawnRing(level, ParticleTypes.ELECTRIC_SPARK, target.position().add(0, 0.7, 0), adult ? 3.0 : 2.5, adult ? 22 : 16);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.5F, 1.65F);
        float damage = adult ? 4.5F : 3.0F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), adult ? 7.0 : 6.0, adult ? 4 : 3)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 12.0 * 12.0) {
            owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, adult ? 100 : 80, 0));
        }
    }

    private static void triggerNightfangLunge(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.7), target.getZ(),
                evolved ? 16 : 10, 0.25, 0.25, 0.25, 0.04);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.FOX_BITE, SoundSource.NEUTRAL, 0.85F, 1.15F);
        if (evolved) {
            for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.0, 2)) {
                hurtWithMagic(pet, enemy, 3.5F);
                enemy.igniteForSeconds(4.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
            }
            pet.heal(3.5F);
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
            pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0));
        } else {
            target.igniteForSeconds(3.0F);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            pet.heal(2.0F);
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 1));
        }
    }

    private static void triggerTidalVineSnare(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.HAPPY_VILLAGER, target.position().add(0, 0.5, 0), 2.6, 16);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.VINE_BREAK, SoundSource.NEUTRAL, 0.85F, 1.1F);
        int slowTicks = evolved ? 80 : 60;
        int maxTargets = evolved ? 5 : 3;
        double radius = evolved ? 5.0 : 4.5;
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 2));
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), radius, maxTargets)) {
            if (evolved) {
                hurtWithMagic(pet, enemy, 2.5F);
            }
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 2));
        }
        float healAmount = evolved ? 3.5F : 2.0F;
        pet.clearFire();
        pet.heal(healAmount);
        if (owner != null && owner.isAlive() && pet.distanceToSqr(owner) <= 10.0 * 10.0) {
            owner.clearFire();
            owner.heal(healAmount);
            if (evolved) {
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
            }
        }
    }

    private static void triggerSolarScreech(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level, Player owner) {
        spawnRing(level, ParticleTypes.FLAME, target.position().add(0, 0.8, 0), 2.8, 16);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.NEUTRAL, 0.85F, 1.35F);
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        target.igniteForSeconds(3.0F);
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, 3)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        }
        pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 0));
    }

    private static void triggerSevenfoldStarlightGaze(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        spawnRing(level, ParticleTypes.END_ROD, target.position().add(0, 1.0, 0), 3.0, 18);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.5F);
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 5.0, 3)) {
            hurtWithMagic(pet, enemy, 2.0F);
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        }
    }

    private static void triggerCrimsonGazePounce(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.SMOKE, target.position().add(0, 0.7, 0), 3.0, 14);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                target.getX(), target.getY(0.6), target.getZ(), 10, 0.5, 0.4, 0.5, 0.06);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 0.65F, 1.35F);
        int maxTargets = evolved ? 4 : 3;
        float damage = evolved ? 4.5F : 2.5F;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.0, maxTargets)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, evolved ? 90 : 60, 0));
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }
    }

    private static void triggerShadowWebSnare(
            ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        boolean evolved = pet.isEvolved();
        spawnRing(level, ParticleTypes.WHITE_ASH, target.position().add(0, 0.6, 0), 3.2, 18);
        level.sendParticles(ParticleTypes.ITEM_SNOWBALL,
                target.getX(), target.getY(0.5), target.getZ(), 12, 0.6, 0.35, 0.6, 0.04);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.COBWEB_PLACE, SoundSource.NEUTRAL, 0.9F, 0.9F);
        int maxTargets = evolved ? 4 : 2;
        float damage = evolved ? 3.5F : 2.0F;
        int slowTicks = evolved ? 80 : 60;
        for (LivingEntity enemy : findValidHostiles(pet, level, target.position(), 4.5, maxTargets)) {
            hurtWithMagic(pet, enemy, damage);
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 3));
        }
    }

    // ---- Shared Damage Helpers ----

    /** Magic damage that credits the pet, so a finishing blow still counts for its owner's quests and bestiary. */
    static void hurtWithMagic(LivingEntity pet, LivingEntity target, float amount) {
        hurtWithBonusHit(target, pet.damageSources().indirectMagic(pet, pet), amount);
    }

    /**
     * Signatures fire right after the pet's normal attack. Without this reset, Minecraft ignores the weaker second hit.
     */
    private static void hurtWithBonusHit(LivingEntity target, DamageSource source, float amount) {
        target.invulnerableTime = 0;
        target.hurt(source, amount);
    }

    // ---- Shared Safe Target / Ally Helpers ----

    private static List<LivingEntity> findValidHostiles(
            ArtilianPetEntity pet, ServerLevel level, Vec3 center, double radius, int maxCount) {
        if (pet.isSparring()) {
            java.util.UUID opponentUuid = pet.getSparOpponentUuid();
            if (opponentUuid != null
                    && level.getEntity(opponentUuid) instanceof ArtilianPetEntity opponent
                    && opponent.isAlive()
                    && opponent.isSparOpponent(pet)
                    && opponent.position().distanceToSqr(center) <= radius * radius) {
                return List.of(opponent);
            }
            return List.of();
        }
        Player owner = pet.getOwnerInLevel();
        AABB box = new AABB(center, center).inflate(radius);
        return level.getEntitiesOfClass(LivingEntity.class, box,
                        candidate -> PetService.isValidBattleTarget(owner, candidate))
                .stream()
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(center)))
                .limit(maxCount)
                .toList();
    }

    private static List<LivingEntity> findFriendlyAllies(ArtilianPetEntity pet, ServerLevel level, double radius) {
        AABB box = pet.getBoundingBox().inflate(radius);
        return level.getEntitiesOfClass(LivingEntity.class, box,
                candidate -> candidate.isAlive() && !candidate.isSpectator()
                        && (candidate instanceof Player || (candidate instanceof ArtilianPetEntity other && other.isTamed())));
    }

    private static void spawnRing(
            ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int count) {
        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count;
            double x = center.x + Math.cos(angle) * radius * 0.6;
            double z = center.z + Math.sin(angle) * radius * 0.6;
            level.sendParticles(particle, x, center.y, z, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }
}
