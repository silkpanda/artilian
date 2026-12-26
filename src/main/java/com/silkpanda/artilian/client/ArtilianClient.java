package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.bestiary.BestiarySyncPayload;
import com.silkpanda.artilian.darksky.RedRainPayload;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.guide.FieldGuideItem;
import com.silkpanda.artilian.locator.PlayerLocatorSyncPayload;
import com.silkpanda.artilian.mech.MechBayBlock;
import com.silkpanda.artilian.mech.MechHangarSyncPayload;
import com.silkpanda.artilian.pet.CaptureCrystalItem;
import com.silkpanda.artilian.progression.ProgressionSyncPayload;
import com.silkpanda.artilian.quest.QuestBoardBlock;
import com.silkpanda.artilian.quest.QuestBoardSyncPayload;
import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianParticles;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Client-only setup. Nothing outside this package may reference it. */
@EventBusSubscriber(modid = ArtilianMod.MODID, value = Dist.CLIENT)
public final class ArtilianClient {
    private ArtilianClient() {}

    private static final ModelResourceLocation BLOOD_POOL_MODEL =
            ModelResourceLocation.standalone(ArtilianMod.id("block/blood_pool"));

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            FieldGuideItem.setClientOpener(FieldGuideScreen::open);
            PlayerLocatorSyncPayload.setClientHandler(PlayerLocatorClientCache::update);
            ProgressionSyncPayload.setClientHandler(ProgressionClientCache::update);
            BestiarySyncPayload.setClientHandler(BestiaryClientCache::update);
            QuestBoardBlock.setClientOpener(QuestBoardScreen::open);
            QuestBoardSyncPayload.setClientHandler(QuestBoardClientCache::update);
            MechBayBlock.setClientOpener(MechBayScreen::open);
            MechHangarSyncPayload.setClientHandler(MechHangarClientCache::update);
            RedRainPayload.setClientHandler(DarkSkyClient::startRedRain);
            ItemProperties.register(
                    ArtilianItems.CAPTURE_CRYSTAL.get(),
                    ArtilianMod.id("crystal_state"),
                    (stack, level, entity, seed) -> CaptureCrystalItem.getVisualState(stack));
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ArtilianEntities.CHESTER.get(), ChesterRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.PRIMED_TNT.get(), TntRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.CRYSTAL_FOX.get(), CrystalFoxRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.SHADOW_WISP.get(), ShadowWispRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.CINDER_CRAG.get(), CinderCragRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.ZAPHOX.get(), ZaphoxRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.GALECORN.get(), GalecornRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.EMBER_DRAKE.get(), EmberDrakeRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.PEEPKIN.get(), PeepkinRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.PRISMLING.get(), PrismlingRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.FLURRYWING.get(), FlurrywingRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.SUNBEAM.get(), SunbeamRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.FROGDUCK.get(), FrogduckRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.ZAPKIN.get(), ZapkinRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.FANGWING.get(), FangwingRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.VINER.get(), VinerRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.SOLARWING.get(), SolarwingRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.PRISM_SENTINEL.get(),
                ctx -> new StructureEnemyRenderer<>(ctx, "prism_sentinel", 0.55F, true));
        event.registerEntityRenderer(ArtilianEntities.CINDER_RAIDER.get(),
                ctx -> new StructureEnemyRenderer<>(ctx, "cinder_raider", 0.45F, true));
        event.registerEntityRenderer(ArtilianEntities.ASTRAL_STALKER.get(),
                ctx -> new StructureEnemyRenderer<>(ctx, "astral_stalker", 0.48F, true));
        event.registerEntityRenderer(ArtilianEntities.PEEPER.get(),
                ctx -> new EyeRealmEnemyRenderer<>(ctx, "peeper", 0.45F));
        event.registerEntityRenderer(ArtilianEntities.OCULUS_SLIME.get(),
                ctx -> new EyeRealmEnemyRenderer<>(ctx, "oculus_slime", 0.65F));
        event.registerEntityRenderer(ArtilianEntities.LENS_GUARDIAN.get(),
                ctx -> new EyeRealmEnemyRenderer<>(ctx, "lens_guardian", 0.65F));
        event.registerEntityRenderer(ArtilianEntities.BLINKY.get(), BlinkyRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.STARLIGHT_STAR_BRIGHT.get(), StarlightStarBrightRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.TRAINING_GOLEM.get(),
                ctx -> new TrainingGolemRenderer<>(ctx, "training_golem", 1.0F));
        event.registerEntityRenderer(ArtilianEntities.CRYSTAL_COLOSSUS.get(), CrystalColossusRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.CAPTAIN_BRIMSTONE.get(), CaptainBrimstoneRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.GREAT_ALL_SEER.get(), GreatAllSeerRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.CANOPY_WYVERN.get(),
                ctx -> new WildDragonRenderer<>(ctx, "canopy_wyvern", "dragon_rig", 1.05F));
        event.registerEntityRenderer(ArtilianEntities.AMBER_WYVERN.get(),
                ctx -> new WildDragonRenderer<>(ctx, "amber_wyvern", 1.1F));
        event.registerEntityRenderer(ArtilianEntities.STORM_GLIDEWING.get(),
                ctx -> new WildDragonRenderer<>(ctx, "storm_glidewing", 1.0F));
        event.registerEntityRenderer(ArtilianEntities.CANOPY_DRAGONLING.get(),
                ctx -> new PetDragonRenderer<>(ctx, "canopy_dragonling"));
        event.registerEntityRenderer(ArtilianEntities.AMBER_DRAGONLING.get(),
                ctx -> new PetDragonRenderer<>(ctx, "amber_dragonling"));
        event.registerEntityRenderer(ArtilianEntities.STORM_DRAGONLING.get(),
                ctx -> new PetDragonRenderer<>(ctx, "storm_dragonling"));
        event.registerEntityRenderer(ArtilianEntities.EMBERCROWN_SOVEREIGN.get(), EmbercrownSovereignRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.ARTILIAN_MECH.get(), ArtilianMechRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.NIGHT_LION.get(), NightLionRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.NIGHT_WEAVER.get(), NightWeaverRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.THUNDERBOLT.get(),
                ctx -> new DarkSkyEnemyRenderer<>(ctx, "thunderbolt", 0.7F, 0.72F));
        event.registerEntityRenderer(ArtilianEntities.SCREAMER.get(), ScreamerRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.SERAPH.get(),
                ctx -> new DarkSkyEnemyRenderer<>(ctx, "seraph", 0.85F, 0.72F));
        event.registerEntityRenderer(ArtilianEntities.SPINDLE.get(), SpindleRenderer::new);
        event.registerEntityRenderer(ArtilianEntities.BLACKOUT.get(), BlackoutRenderer::new);
        event.registerBlockEntityRenderer(ArtilianBlockEntities.TROPHY_PEDESTAL.get(), TrophyPedestalRenderer::new);
        event.registerBlockEntityRenderer(ArtilianBlockEntities.DISPLAY_RACK.get(), DisplayRackRenderer::new);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ArtilianMod.id("mana_bar"), ManaHudOverlay::render);
        event.registerAbove(VanillaGuiLayers.HOTBAR, ArtilianMod.id("armor_set_badge"), ArmorSetHudOverlay::render);
        event.registerAbove(VanillaGuiLayers.HOTBAR, ArtilianMod.id("mech_cockpit_hud"), MechCockpitHudOverlay::render);
        event.registerAbove(
                VanillaGuiLayers.BOSS_OVERLAY,
                ArtilianMod.id("player_locator_bar"),
                PlayerLocatorHudOverlay::render);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(EyeRealmDimension.EYE_REALM_EFFECTS, new EyeRealmSkyEffects());
        event.register(ThirdRealmDimension.THIRD_REALM_EFFECTS, new DarkSkyEffects());
    }

    @SubscribeEvent
    public static void registerExtraModels(ModelEvent.RegisterAdditional event) {
        event.register(BLOOD_POOL_MODEL);
    }

    @SubscribeEvent
    public static void wrapPoolModel(ModelEvent.ModifyBakingResult event) {
        BakedModel blood = event.getModels().get(BLOOD_POOL_MODEL);
        event.getModels().computeIfPresent(
                BlockModelShaper.stateToModelLocation(ArtilianBlocks.BLACK_POOL.get().defaultBlockState()),
                (location, black) -> blood == null ? black : new DarkSkyPoolModel(black, blood));
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(DragonMountClientEvents.KEY_DRAGON_DESCEND);
        event.register(MechPilotClientEvents.KEY_MECH_DESCEND);
        event.register(MechPilotClientEvents.KEY_MECH_LEFT_ARM);
        event.register(MechPilotClientEvents.KEY_MECH_RIGHT_ARM);
        event.register(MechPilotClientEvents.KEY_MECH_COPILOT);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ArtilianParticles.STARLIGHT_SPARK.get(), ArtilianSparkleParticle.Provider::new);
        event.registerSpriteSet(ArtilianParticles.FROST_PETAL.get(), ArtilianSparkleParticle.Provider::new);
        event.registerSpriteSet(ArtilianParticles.TROPHY_GLINT.get(), ArtilianSparkleParticle.Provider::new);
        event.registerSpriteSet(ArtilianParticles.CHARGE_SPARK.get(), ArtilianSparkleParticle.Provider::new);
        event.registerSpriteSet(ArtilianParticles.RAIN_SPLASH.get(), DarkSkySplashParticle.Provider::new);
        event.registerSpriteSet(ArtilianParticles.RED_SPLASH.get(), DarkSkySplashParticle.Provider::new);
    }
}
