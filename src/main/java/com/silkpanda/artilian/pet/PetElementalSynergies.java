package com.silkpanda.artilian.pet;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Co-op and multi-pet elemental team synergies when 2+ tamed Artilian pets fight together
 * within 16 blocks of a player. Prismling ({@link ElementalMob#isAllTypes()}) acts as a wildcard.
 */
public final class PetElementalSynergies {
    public static final double SYNERGY_RADIUS = 16.0;
    public static final float MAX_SYNERGY_MULTIPLIER = 1.25F;

    private PetElementalSynergies() {}

    public enum Synergy {
        STEAM_SURGE("steam_surge", 1.15F, ParticleTypes.CLOUD),
        SUPERCONDUCTOR("superconductor", 1.20F, ParticleTypes.ELECTRIC_SPARK),
        BLOOM_TIDE("bloom_tide", 1.0F, ParticleTypes.HAPPY_VILLAGER),
        ECLIPSE_HARMONY("eclipse_harmony", 1.15F, ParticleTypes.GLOW),
        PRISMATIC_STORM("prismatic_storm", 1.15F, ParticleTypes.DRAGON_BREATH),
        SOLAR_BASTION("solar_bastion", 1.0F, ParticleTypes.WAX_ON);

        private final String serializedName;
        private final float damageMultiplier;
        private final ParticleOptions particle;

        Synergy(String serializedName, float damageMultiplier, ParticleOptions particle) {
            this.serializedName = serializedName;
            this.damageMultiplier = damageMultiplier;
            this.particle = particle;
        }

        public String translationKey() {
            return "synergy.artilian." + this.serializedName;
        }

        public float damageMultiplier() {
            return this.damageMultiplier;
        }

        public ParticleOptions particle() {
            return this.particle;
        }
    }

    /** Computes all active synergies among 2+ tamed pets within 16 blocks of {@code anchor}. */
    public static Set<Synergy> activeSynergiesFor(Player anchor, ServerLevel level) {
        if (anchor == null || !anchor.isAlive()) {
            return Set.of();
        }
        List<ArtilianPetEntity> pets = findNearbyTamedPets(anchor, level);
        return evaluateSynergies(pets);
    }

    /** Evaluates active synergies from an explicit list of nearby tamed pets. */
    public static Set<Synergy> evaluateSynergies(List<ArtilianPetEntity> pets) {
        if (pets.size() < 2) {
            return Set.of();
        }
        EnumSet<PetElement> elements = EnumSet.noneOf(PetElement.class);
        boolean hasWildcard = false;
        for (ArtilianPetEntity pet : pets) {
            if (pet.isAllTypes()) {
                hasWildcard = true;
            } else {
                elements.add(pet.getPrimaryElement());
                pet.getSecondaryElement().ifPresent(elements::add);
            }
        }

        EnumSet<Synergy> active = EnumSet.noneOf(Synergy.class);
        if (hasPair(elements, hasWildcard, PetElement.FIRE, PetElement.WATER)) {
            active.add(Synergy.STEAM_SURGE);
        }
        if (hasPair(elements, hasWildcard, PetElement.ELECTRIC, PetElement.ICE)) {
            active.add(Synergy.SUPERCONDUCTOR);
        }
        if (hasPair(elements, hasWildcard, PetElement.NATURE, PetElement.WATER)) {
            active.add(Synergy.BLOOM_TIDE);
        }
        if (hasPair(elements, hasWildcard, PetElement.STARLIGHT, PetElement.SHADOW)
                || hasPair(elements, hasWildcard, PetElement.SUNSTEEL, PetElement.SHADOW)) {
            active.add(Synergy.ECLIPSE_HARMONY);
        }
        if (hasDragonCombo(elements, hasWildcard)
                || hasPair(elements, hasWildcard, PetElement.CRYSTAL, PetElement.ELECTRIC)
                || hasPair(elements, hasWildcard, PetElement.CRYSTAL, PetElement.AIR)) {
            active.add(Synergy.PRISMATIC_STORM);
        }
        if (hasPair(elements, hasWildcard, PetElement.SUNSTEEL, PetElement.EARTH)
                || hasPair(elements, hasWildcard, PetElement.SUNSTEEL, PetElement.FIRE)) {
            active.add(Synergy.SOLAR_BASTION);
        }
        return active;
    }

    /** Combined damage multiplier for {@code pet}, capped at {@link #MAX_SYNERGY_MULTIPLIER}. */
    public static float damageMultiplierFor(ArtilianPetEntity pet, ServerLevel level) {
        Player owner = pet.getOwnerInLevel();
        if (owner == null) {
            return 1.0F;
        }
        Set<Synergy> synergies = activeSynergiesFor(owner, level);
        float mult = 1.0F;
        for (Synergy synergy : synergies) {
            if (synergy.damageMultiplier() > mult) {
                mult = synergy.damageMultiplier();
            }
        }
        return Math.min(MAX_SYNERGY_MULTIPLIER, mult);
    }

    /** Applies bonus on-hit synergy procs (Slowness from Superconductor, Glowing from Eclipse Harmony). */
    public static void applyOnHitSynergies(ArtilianPetEntity pet, LivingEntity target, ServerLevel level) {
        Player owner = pet.getOwnerInLevel();
        if (owner == null) {
            return;
        }
        Set<Synergy> synergies = activeSynergiesFor(owner, level);
        if (synergies.contains(Synergy.SUPERCONDUCTOR)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        }
        if (synergies.contains(Synergy.ECLIPSE_HARMONY)) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        }
    }

    /** Periodic aura tick (every 40 ticks) granting passive synergy buffs & subtle aura particles. */
    public static void tickPlayerSynergies(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !player.isAlive()) {
            return;
        }
        List<ArtilianPetEntity> pets = findNearbyTamedPets(player, level);
        Set<Synergy> synergies = evaluateSynergies(pets);
        if (synergies.isEmpty()) {
            return;
        }
        for (Synergy synergy : synergies) {
            switch (synergy) {
                case STEAM_SURGE -> {
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false));
                    for (ArtilianPetEntity pet : pets) {
                        pet.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false));
                    }
                }
                case BLOOM_TIDE -> {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
                    for (ArtilianPetEntity pet : pets) {
                        pet.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
                    }
                }
                // Refreshed every 40 ticks. Night Vision flickers at 200 ticks left, so it has to stay above that.
                case ECLIPSE_HARMONY ->
                        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                case PRISMATIC_STORM -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false));
                    for (ArtilianPetEntity pet : pets) {
                        pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false));
                    }
                }
                case SOLAR_BASTION -> {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false));
                    for (ArtilianPetEntity pet : pets) {
                        pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false));
                    }
                }
                case SUPERCONDUCTOR -> {
                    // Superconductor's bonus is offensive (+20% damage + Slowness I on hit).
                }
            }
            level.sendParticles(synergy.particle(), player.getX(), player.getY(0.5), player.getZ(),
                    2, 0.4, 0.3, 0.4, 0.01);
        }
    }

    private static List<ArtilianPetEntity> findNearbyTamedPets(Player anchor, ServerLevel level) {
        AABB box = anchor.getBoundingBox().inflate(SYNERGY_RADIUS);
        return level.getEntitiesOfClass(ArtilianPetEntity.class, box,
                pet -> pet.isAlive() && pet.isTamed());
    }

    private static boolean hasPair(Set<PetElement> elements, boolean hasWildcard, PetElement a, PetElement b) {
        if (elements.contains(a) && elements.contains(b)) {
            return true;
        }
        return hasWildcard && (elements.contains(a) || elements.contains(b));
    }

    private static boolean hasDragonCombo(Set<PetElement> elements, boolean hasWildcard) {
        if (!elements.contains(PetElement.DRAGON)) {
            return hasWildcard && !elements.isEmpty();
        }
        return hasWildcard || elements.size() >= 2;
    }
}
