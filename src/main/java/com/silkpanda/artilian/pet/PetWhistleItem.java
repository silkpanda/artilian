package com.silkpanda.artilian.pet;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Kid-friendly command whistle for Artilian pets:
 * - Right-click a pet to cycle its stance (Guard -> Aggressive -> Passive -> Hold).
 * - Shift + Right-Click in air to cycle all nearby owned pets in lockstep.
 * - Right-click in air to rally nearby owned pets (heal, extinguish, Speed I, bring stragglers).
 */
public class PetWhistleItem extends Item {
    public static final double WHISTLE_RANGE = 48.0;
    public static final double RALLY_TELEPORT_DISTANCE_SQR = 10.0 * 10.0;
    public static final int COOLDOWN_TICKS = 40;

    public PetWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof ArtilianPetEntity pet)) {
            return super.interactLivingEntity(stack, player, target, hand);
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!pet.isTamed()) {
            return InteractionResult.PASS;
        }
        if (!pet.isOwner(player)) {
            PetService.notifyNotOwner(player, pet);
            return InteractionResult.CONSUME;
        }
        PetStance next = pet.cycleStance();
        spawnStanceRing(serverLevel, pet);
        serverLevel.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
        player.displayClientMessage(Component.translatable(
                "message.artilian.pet_whistle.stance_single",
                pet.getDisplayName(),
                next.displayName()), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        List<ArtilianPetEntity> ownedPets = findOwnedPets(serverLevel, player, WHISTLE_RANGE);
        if (ownedPets.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.artilian.pet_whistle.none_nearby")
                    .withStyle(ChatFormatting.YELLOW), true);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6F, 0.8F);
            return InteractionResultHolder.consume(stack);
        }

        if (player.isShiftKeyDown()) {
            PetStance next = ownedPets.getFirst().getStance().next();
            for (ArtilianPetEntity pet : ownedPets) {
                pet.setStance(next);
                spawnStanceRing(serverLevel, pet);
            }
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);
            player.displayClientMessage(Component.translatable(
                    "message.artilian.pet_whistle.stance_all",
                    ownedPets.size(),
                    next.displayName()), true);
            return InteractionResultHolder.consume(stack);
        }

        // Normal Right-Click: Rally all owned pets nearby
        for (ArtilianPetEntity pet : ownedPets) {
            pet.clearFire();
            pet.heal(2.0F);
            pet.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0));
            if (!pet.isHoldingPosition() && pet.distanceToSqr(player) > RALLY_TELEPORT_DISTANCE_SQR) {
                teleportNearOwner(serverLevel, pet, player);
            }
            serverLevel.sendParticles(ParticleTypes.END_ROD, pet.getX(), pet.getY(0.75), pet.getZ(),
                    6, 0.25, 0.25, 0.25, 0.03);
            serverLevel.sendParticles(ParticleTypes.WAX_ON, pet.getX(), pet.getY(0.6), pet.getZ(),
                    6, 0.25, 0.25, 0.25, 0.03);
        }
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.95F, 1.25F);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.displayClientMessage(Component.translatable(
                "message.artilian.pet_whistle.rallied",
                ownedPets.size()).withStyle(ChatFormatting.AQUA), true);
        return InteractionResultHolder.consume(stack);
    }

    public static List<ArtilianPetEntity> findOwnedPets(ServerLevel level, Player owner, double range) {
        AABB box = owner.getBoundingBox().inflate(range);
        return level.getEntitiesOfClass(ArtilianPetEntity.class, box,
                pet -> pet.isAlive() && pet.isTamed() && pet.isOwner(owner));
    }

    private static void spawnStanceRing(ServerLevel level, ArtilianPetEntity pet) {
        level.sendParticles(pet.getPrimaryElement().particle(), pet.getX(), pet.getY(0.7), pet.getZ(),
                10, 0.35, 0.25, 0.35, 0.04);
    }

    private static void teleportNearOwner(ServerLevel level, ArtilianPetEntity pet, Player owner) {
        BlockPos ownerPos = owner.blockPosition();
        for (int attempt = 0; attempt < 8; attempt++) {
            int dx = pet.getRandom().nextIntBetweenInclusive(-2, 2);
            int dz = pet.getRandom().nextIntBetweenInclusive(-2, 2);
            if (dx == 0 && dz == 0) {
                continue;
            }
            BlockPos target = ownerPos.offset(dx, 0, dz);
            if (level.getBlockState(target.below()).isSolid()
                    && level.getBlockState(target).getCollisionShape(level, target).isEmpty()
                    && level.getBlockState(target.above()).getCollisionShape(level, target.above()).isEmpty()) {
                pet.moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, pet.getYRot(), pet.getXRot());
                pet.getNavigation().stop();
                return;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.artilian.pet_whistle.tooltip").withStyle(ChatFormatting.AQUA));
    }
}
