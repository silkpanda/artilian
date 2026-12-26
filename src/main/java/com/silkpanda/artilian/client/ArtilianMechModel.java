package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.mech.MechTiers;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

import java.util.List;
import java.util.Map;

/**
 * GeckoLib model for the 9.0-block-tall {@link ArtilianMechEntity} with swappable 3D arm and leg attachments
 * and 6 bespoke livery texture sheets (with matching {@code _glowmask.png} files).
 */
public class ArtilianMechModel extends GeoModel<ArtilianMechEntity> {
    private static final ResourceLocation MODEL =
            ArtilianMod.id("geo/entity/artilian_mech.geo.json");
    private static final ResourceLocation TEXTURE =
            ArtilianMod.id("textures/entity/artilian_mech.png");
    private static final ResourceLocation ANIMATIONS =
            ArtilianMod.id("animations/entity/artilian_mech.animation.json");

    private static final List<String> LEG_BONE_PREFIXES =
            List.of("left_leg_", "right_leg_", "left_foot_", "right_foot_");

    private static final Map<String, ResourceLocation> LIVERY_TEXTURES = Map.of(
            MechTiers.PAINT_SUNSTEEL_GOLD, TEXTURE,
            MechTiers.PAINT_STARLIGHT_TEAL, ArtilianMod.id("textures/entity/artilian_mech_starlight_teal.png"),
            MechTiers.PAINT_ARCANE_SLATE, ArtilianMod.id("textures/entity/artilian_mech_arcane_slate.png"),
            MechTiers.PAINT_EYE_REALM, ArtilianMod.id("textures/entity/artilian_mech_eye_realm.png"),
            MechTiers.PAINT_DRAGON_JUNGLE, ArtilianMod.id("textures/entity/artilian_mech_dragon_jungle.png"),
            MechTiers.PAINT_TWIN_STAR_ROYAL, ArtilianMod.id("textures/entity/artilian_mech_twin_star_royal.png"));

    @Override
    public ResourceLocation getModelResource(ArtilianMechEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ArtilianMechEntity animatable) {
        return LIVERY_TEXTURES.getOrDefault(animatable.getModule(MechSlot.PAINT), TEXTURE);
    }

    @Override
    public ResourceLocation getAnimationResource(ArtilianMechEntity animatable) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(ArtilianMechEntity mech, long instanceId, AnimationState<ArtilianMechEntity> state) {
        super.setCustomAnimations(mech, instanceId, state);

        String leftArm = mech.getModule(MechSlot.LEFT_ARM);
        String rightArm = mech.getModule(MechSlot.RIGHT_ARM);
        for (String moduleId : MechArmModules.ALL_ARM_MODULES) {
            boolean showLeft = moduleId.equals(leftArm);
            this.getBone("left_arm_" + moduleId).ifPresent(bone -> hide(bone, !showLeft));

            boolean showRight = moduleId.equals(rightArm);
            this.getBone("right_arm_" + moduleId).ifPresent(bone -> hide(bone, !showRight));
        }

        String legs = mech.getModule(MechSlot.LEGS);
        for (String moduleId : MechMobility.LEG_ATTACHMENT_MODULES) {
            boolean show = moduleId.equals(legs);
            for (String part : LEG_BONE_PREFIXES) {
                this.getBone(part + moduleId).ifPresent(bone -> hide(bone, !show));
            }
        }

        int leftSwing = mech.getLeftArmSwingTicks();
        if (leftSwing > 0) {
            float kick = (float) Math.sin((leftSwing / 10.0) * Math.PI) * 0.55F;
            this.getBone("left_forearm").ifPresent(bone -> bone.setRotX(bone.getRotX() - kick));
        }

        int rightSwing = mech.getRightArmSwingTicks();
        if (rightSwing > 0) {
            float kick = (float) Math.sin((rightSwing / 10.0) * Math.PI) * 0.55F;
            this.getBone("right_forearm").ifPresent(bone -> bone.setRotX(bone.getRotX() - kick));
        }
    }

    private static void hide(GeoBone bone, boolean hidden) {
        bone.setHidden(hidden);
        bone.setChildrenHidden(hidden);
    }
}
