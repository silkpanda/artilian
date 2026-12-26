package com.silkpanda.artilian.boss;

import com.silkpanda.artilian.pet.PetElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.List;
import java.util.Optional;

/**
 * Phase 11 Stage 3 Dark Sky mini-boss: The Spindle (placeholder name).
 *
 * <p>Six blocks tall, four-armed, three-eyed stalking horror. When encountered naturally it stalks
 * players from behind cover using 7 animated hiding styles with the boss bar hidden. Watching it
 * within 12 degrees of the crosshair for 30 ticks (1.5s) makes it vanish and relocate. On the third
 * vanish (or when struck or summoned from a Boss Altar) it screams and begins the boss fight with
 * three telegraphed attacks (&gt;= 35 ticks) and zero block griefing.
 */
public class SpindleEntity extends ArtilianBossEntity {
    public static final int STATE_FIGHTING = 0;
    public static final int STATE_HIDING_PEEK = 1;
    public static final int STATE_HIDING_VANISHING = 2;
    public static final int STATE_REVEALING = 3;

    public static final int STARE_TRIGGER_TICKS = 30;
    public static final int VANISH_DURATION_TICKS = 10;
    public static final int REVEAL_DURATION_TICKS = 40;
    public static final int VANISHES_BEFORE_FIGHT = 3;
    public static final double STARE_HALF_ANGLE_DEGREES = 12.0;

    public static final String[] HIDE_STYLE_NAMES = {
            "peek_left", "peek_right", "hang_left", "hang_right", "wave_left", "wave_right", "rise"
    };
    private static final String[] HIDE_OUT_NAMES = {
            "hide_left", "hide_right", "hang_hide_left", "hang_hide_right",
            "wave_hide_left", "wave_hide_right", "rise_hide"
    };

    public static final TelegraphedAttack MANTIS_CLEAVE =
            new TelegraphedAttack("mantis_cleave", 35, 4.2, 8.5F, PetElement.SHADOW);
    public static final TelegraphedAttack HOLLOW_SHRIEK =
            new TelegraphedAttack("hollow_shriek", 40, 6.0, 7.5F, PetElement.STARLIGHT);
    public static final TelegraphedAttack RIBCAGE_SNARE =
            new TelegraphedAttack("ribcage_snare", 45, 5.0, 9.0F, PetElement.SHADOW);

    private static final EntityDataAccessor<Integer> STALK_STATE =
            SynchedEntityData.defineId(SpindleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HIDE_STYLE =
            SynchedEntityData.defineId(SpindleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VANISH_COUNT =
            SynchedEntityData.defineId(SpindleEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.spindle.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.spindle.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.spindle.attack");
    private static final RawAnimation TELEGRAPH = RawAnimation.begin().thenPlay("animation.spindle.telegraph");
    private static final RawAnimation[] HIDE_ANIMS = new RawAnimation[HIDE_STYLE_NAMES.length];
    private static final RawAnimation[] HIDE_OUT_ANIMS = new RawAnimation[HIDE_OUT_NAMES.length];

    static {
        for (int i = 0; i < HIDE_STYLE_NAMES.length; i++) {
            HIDE_ANIMS[i] = RawAnimation.begin().thenLoop("animation.spindle." + HIDE_STYLE_NAMES[i]);
            HIDE_OUT_ANIMS[i] = RawAnimation.begin().thenPlay("animation.spindle." + HIDE_OUT_NAMES[i]);
        }
    }

    private int stareTicks = 0;
    private int stateTimer = 0;
    private int attackCycle = 0;

    public SpindleEntity(EntityType<? extends SpindleEntity> type, Level level) {
        super(type, level, "spindle");
        this.xpReward = 140;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes(260.0, 0.28, 10.0, 10.0).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.75);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STALK_STATE, STATE_FIGHTING);
        builder.define(HIDE_STYLE, 0);
        builder.define(VANISH_COUNT, 0);
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData group) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, group);
        if (spawnType == MobSpawnType.TRIGGERED) {
            this.startRevealing();
        } else {
            this.startStalking();
        }
        return data;
    }

    public int getStalkState() {
        return this.entityData.get(STALK_STATE);
    }

    public int getHideStyle() {
        return this.entityData.get(HIDE_STYLE);
    }

    public int getVanishCount() {
        return this.entityData.get(VANISH_COUNT);
    }

    public boolean isStalking() {
        int s = this.getStalkState();
        return s == STATE_HIDING_PEEK || s == STATE_HIDING_VANISHING;
    }

    public void startStalking() {
        this.entityData.set(STALK_STATE, STATE_HIDING_PEEK);
        this.entityData.set(VANISH_COUNT, 0);
        this.stareTicks = 0;
        this.stateTimer = 0;
        this.setTarget(null);
        this.getNavigation().stop();
        this.updateBossBarPlayers();
    }

    public void startRevealing() {
        this.entityData.set(STALK_STATE, STATE_REVEALING);
        this.stateTimer = REVEAL_DURATION_TICKS;
        this.stareTicks = 0;
        this.triggerAnim("action", "telegraph");
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.5F, 0.7F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY(0.6), this.getZ(),
                    28, 0.8, 1.6, 0.8, 0.08);
            Component alert = Component.translatable("message.artilian.spindle.revealed");
            for (ServerPlayer player : serverLevel.players()) {
                if (this.distanceToSqr(player) <= BOSS_BAR_RANGE * BOSS_BAR_RANGE) {
                    player.displayClientMessage(alert, true);
                }
            }
        }
        this.updateBossBarPlayers();
    }

    public void forceFight() {
        this.entityData.set(STALK_STATE, STATE_FIGHTING);
        this.stateTimer = 0;
        this.stareTicks = 0;
        this.updateBossBarPlayers();
    }

    /** True if the player's crosshair is aimed within 12 degrees of the Spindle with line of sight. */
    public boolean isLookedAtBy(Player player) {
        if (!player.isAlive() || player.isSpectator() || player.level() != this.level()) {
            return false;
        }
        Vec3 look = player.getViewVector(1.0F).normalize();
        Vec3 toSpindle = this.position().add(0.0, this.getEyeHeight() * 0.85, 0.0).subtract(player.getEyePosition());
        if (toSpindle.lengthSqr() > 40.0 * 40.0 || toSpindle.lengthSqr() < 1.0E-4) {
            return false;
        }
        double dot = look.dot(toSpindle.normalize());
        if (dot < Math.cos(Math.toRadians(STARE_HALF_ANGLE_DEGREES))) {
            return false;
        }
        return player.hasLineOfSight(this);
    }

    /** Advances the stalking state machine by one server tick. Public for deterministic GameTests. */
    public void tickStalking(ServerLevel serverLevel) {
        int state = this.getStalkState();
        if (state == STATE_FIGHTING) {
            return;
        }
        this.getNavigation().stop();
        if (state == STATE_REVEALING) {
            this.stateTimer--;
            if (this.stateTimer <= 0) {
                this.forceFight();
            }
            return;
        }
        if (state == STATE_HIDING_VANISHING) {
            this.stateTimer--;
            if (this.stateTimer <= 0) {
                int nextVanish = this.getVanishCount() + 1;
                this.entityData.set(VANISH_COUNT, nextVanish);
                if (nextVanish >= VANISHES_BEFORE_FIGHT) {
                    this.startRevealing();
                } else {
                    relocateNearPlayer(serverLevel, nextVanish);
                    int nextStyle = (this.getHideStyle() + 1 + serverLevel.random.nextInt(HIDE_STYLE_NAMES.length - 1))
                            % HIDE_STYLE_NAMES.length;
                    this.entityData.set(HIDE_STYLE, nextStyle);
                    this.entityData.set(STALK_STATE, STATE_HIDING_PEEK);
                    this.stareTicks = 0;
                }
            }
            return;
        }

        // STATE_HIDING_PEEK
        boolean watched = false;
        for (ServerPlayer player : serverLevel.players()) {
            if (this.isLookedAtBy(player)) {
                watched = true;
                break;
            }
        }
        if (watched) {
            this.stareTicks++;
            if (this.stareTicks >= STARE_TRIGGER_TICKS) {
                this.entityData.set(STALK_STATE, STATE_HIDING_VANISHING);
                this.stateTimer = VANISH_DURATION_TICKS;
                this.stareTicks = 0;
                this.triggerAnim("action", HIDE_OUT_NAMES[Math.floorMod(this.getHideStyle(), HIDE_OUT_NAMES.length)]);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 0.65F);
            }
        } else if (this.stareTicks > 0) {
            this.stareTicks--;
        }
    }

    private void relocateNearPlayer(ServerLevel level, int vanishNumber) {
        ServerPlayer target = null;
        double bestDist = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator()) continue;
            double d = this.distanceToSqr(p);
            if (d < bestDist && d <= 48.0 * 48.0) {
                bestDist = d;
                target = p;
            }
        }
        if (target == null) {
            return;
        }
        double side = (vanishNumber % 2 == 0) ? -1.0 : 1.0;
        double angleDeg = 35.0 + level.random.nextDouble() * 15.0;
        double yawRad = Math.toRadians(target.getYRot() + 90.0 + side * angleDeg);
        double oldX = this.getX();
        double oldY = this.getY();
        double oldZ = this.getZ();
        float oldYaw = this.getYRot();
        float oldPitch = this.getXRot();
        double startDist = Math.max(7.0, 13.0 - vanishNumber * 3.0);
        for (double dist = startDist; dist >= 5.0; dist -= 2.0) {
            double nx = target.getX() + Math.cos(yawRad) * dist;
            double nz = target.getZ() + Math.sin(yawRad) * dist;
            BlockPos candidate = BlockPos.containing(nx, target.getY(), nz);
            if (level.getBlockState(candidate).isAir() && level.getBlockState(candidate.above()).isAir()) {
                this.moveTo(nx, target.getY(), nz, target.getYRot() + 180.0F, 0.0F);
                if (target.hasLineOfSight(this)) {
                    return;
                }
            }
        }
        this.moveTo(oldX, oldY, oldZ, oldYaw, oldPitch);
    }

    @Override
    public boolean isInBossBarRange(ServerPlayer player) {
        if (this.isStalking()) {
            return false;
        }
        return super.isInBossBarRange(player);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && this.isStalking() && this.isAlive()) {
            this.startRevealing();
        }
        return result;
    }

    @Override
    protected void customServerAiStep() {
        if (this.level() instanceof ServerLevel serverLevel && this.getStalkState() != STATE_FIGHTING) {
            this.tickStalking(serverLevel);
            this.updateBossBarPlayers();
            return;
        }
        super.customServerAiStep();
    }

    @Override
    protected List<TelegraphedAttack> telegraphedAttacks() {
        return this.getStalkState() == STATE_FIGHTING
                ? List.of(MANTIS_CLEAVE, HOLLOW_SHRIEK, RIBCAGE_SNARE)
                : List.of();
    }

    @Override
    @Nullable
    public TelegraphedAttack chooseTelegraphedAttack(LivingEntity target) {
        if (this.getStalkState() != STATE_FIGHTING || !com.silkpanda.artilian.enemy.DarkSkyEnemyEntity.isValidMobTarget(this, target)) {
            return null;
        }
        double distSqr = this.distanceToSqr(target);
        if (distSqr > 12.0 * 12.0) {
            return null;
        }
        TelegraphedAttack pick = switch (this.attackCycle % 3) {
            case 0 -> MANTIS_CLEAVE;
            case 1 -> HOLLOW_SHRIEK;
            default -> RIBCAGE_SNARE;
        };
        this.attackCycle++;
        return pick;
    }

    @Override
    public Vec3 telegraphCenterFor(TelegraphedAttack attack, LivingEntity target) {
        return attack == RIBCAGE_SNARE ? target.position() : this.position();
    }

    @Override
    protected void onTelegraphImpact(TelegraphedAttack attack, Vec3 center, List<LivingEntity> hitTargets) {
        if (attack == MANTIS_CLEAVE) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.65F);
            for (LivingEntity hit : hitTargets) {
                pushOutward(hit, center, 0.55, 0.25);
            }
        } else if (attack == HOLLOW_SHRIEK) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.1F, 0.85F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SOUL, center.x, center.y + 1.5, center.z,
                        24, 1.5, 1.2, 1.5, 0.08);
            }
            for (LivingEntity hit : hitTargets) {
                hit.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                pushOutward(hit, center, 0.45, 0.2);
            }
        } else if (attack == RIBCAGE_SNARE) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 1.4F, 0.7F);
            for (LivingEntity hit : hitTargets) {
                hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                hit.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0));
            }
        }
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.SHADOW;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.STARLIGHT);
    }

    @Override
    protected BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.WHITE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StalkState", this.getStalkState());
        tag.putInt("HideStyle", this.getHideStyle());
        tag.putInt("VanishCount", this.getVanishCount());
        tag.putInt("StateTimer", this.stateTimer);
        tag.putInt("AttackCycle", this.attackCycle);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("StalkState")) {
            this.entityData.set(STALK_STATE, tag.getInt("StalkState"));
        }
        if (tag.contains("HideStyle")) {
            this.entityData.set(HIDE_STYLE, tag.getInt("HideStyle"));
        }
        if (tag.contains("VanishCount")) {
            this.entityData.set(VANISH_COUNT, tag.getInt("VanishCount"));
        }
        this.stateTimer = tag.getInt("StateTimer");
        this.attackCycle = tag.getInt("AttackCycle");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (this.isStalking()) {
                int idx = Math.floorMod(this.getHideStyle(), HIDE_ANIMS.length);
                return state.setAndContinue(HIDE_ANIMS[idx]);
            }
            return state.setAndContinue(state.isMoving() ? WALK : IDLE);
        }));
        AnimationController<SpindleEntity> action = new AnimationController<>(this, "action", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK)
                .triggerableAnim("telegraph", TELEGRAPH);
        for (int i = 0; i < HIDE_OUT_NAMES.length; i++) {
            action.triggerableAnim(HIDE_OUT_NAMES[i], HIDE_OUT_ANIMS[i]);
        }
        controllers.add(action);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }
}
