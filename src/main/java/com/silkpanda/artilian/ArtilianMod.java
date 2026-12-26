package com.silkpanda.artilian;

import com.mojang.logging.LogUtils;
import com.silkpanda.artilian.bestiary.BestiarySyncPayload;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.darksky.RedRainPayload;
import com.silkpanda.artilian.locator.PlayerLocatorSyncPayload;
import com.silkpanda.artilian.mana.ManaSyncPayload;
import com.silkpanda.artilian.mech.MechActionPayload;
import com.silkpanda.artilian.mech.MechArmFirePayload;
import com.silkpanda.artilian.mech.MechCoPilotPayload;
import com.silkpanda.artilian.mech.MechHangarSyncPayload;
import com.silkpanda.artilian.mech.MechPilotInputPayload;
import com.silkpanda.artilian.pet.DragonMountInputPayload;
import com.silkpanda.artilian.progression.ProgressionSyncPayload;
import com.silkpanda.artilian.quest.QuestActionPayload;
import com.silkpanda.artilian.quest.QuestBoardSyncPayload;
import com.silkpanda.artilian.registry.ArtilianArmorMaterials;
import com.silkpanda.artilian.registry.ArtilianAttachments;
import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianCreativeTabs;
import com.silkpanda.artilian.registry.ArtilianDataComponents;
import com.silkpanda.artilian.registry.ArtilianEffects;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianFeatures;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.tnt.ArtilianTntBlock;
import com.silkpanda.artilian.worldgen.ArtilianOverworldRegion;
import com.silkpanda.artilian.worldgen.ArtilianSurfaceRules;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

@Mod(ArtilianMod.MODID)
public class ArtilianMod {
    public static final String MODID = "artilian";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ArtilianMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ArtilianConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ArtilianConfig.CLIENT_SPEC);
        ArtilianBlocks.register(modEventBus);
        ArtilianBlockEntities.register(modEventBus);
        ArtilianArmorMaterials.register(modEventBus);
        ArtilianDataComponents.register(modEventBus);
        ArtilianEffects.register(modEventBus);
        ArtilianItems.register(modEventBus);
        ArtilianCreativeTabs.register(modEventBus);
        ArtilianAttachments.register(modEventBus);
        ArtilianEntities.register(modEventBus);
        ArtilianSounds.register(modEventBus);
        ArtilianParticles.register(modEventBus);
        ArtilianFeatures.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::registerPayloads);
        LOGGER.info("Adventures in Artilian is loading");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ArtilianTntBlock.registerDispenserBehaviors();
            Regions.register(new ArtilianOverworldRegion(id("overworld_region"), 8));
            SurfaceRuleManager.addSurfaceRules(
                    SurfaceRuleManager.RuleCategory.OVERWORLD,
                    MODID,
                    ArtilianSurfaceRules.makeRules());
        });
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(ManaSyncPayload.TYPE, ManaSyncPayload.STREAM_CODEC, ManaSyncPayload::handleOnClient);
        registrar.playToClient(
                PlayerLocatorSyncPayload.TYPE,
                PlayerLocatorSyncPayload.STREAM_CODEC,
                PlayerLocatorSyncPayload::handleOnClient);
        registrar.playToClient(
                ProgressionSyncPayload.TYPE,
                ProgressionSyncPayload.STREAM_CODEC,
                ProgressionSyncPayload::handleOnClient);
        registrar.playToClient(
                BestiarySyncPayload.TYPE,
                BestiarySyncPayload.STREAM_CODEC,
                BestiarySyncPayload::handleOnClient);
        registrar.playToClient(
                QuestBoardSyncPayload.TYPE,
                QuestBoardSyncPayload.STREAM_CODEC,
                QuestBoardSyncPayload::handleOnClient);
        registrar.playToClient(RedRainPayload.TYPE, RedRainPayload.STREAM_CODEC, RedRainPayload::handleOnClient);
        registrar.playToServer(
                QuestActionPayload.TYPE,
                QuestActionPayload.STREAM_CODEC,
                QuestActionPayload::handleOnServer);
        registrar.playToServer(
                DragonMountInputPayload.TYPE,
                DragonMountInputPayload.STREAM_CODEC,
                DragonMountInputPayload::handleOnServer);
        registrar.playToClient(
                MechHangarSyncPayload.TYPE,
                MechHangarSyncPayload.STREAM_CODEC,
                MechHangarSyncPayload::handleOnClient);
        registrar.playToServer(
                MechActionPayload.TYPE,
                MechActionPayload.STREAM_CODEC,
                MechActionPayload::handleOnServer);
        registrar.playToServer(
                MechPilotInputPayload.TYPE,
                MechPilotInputPayload.STREAM_CODEC,
                MechPilotInputPayload::handleOnServer);
        registrar.playToServer(
                MechArmFirePayload.TYPE,
                MechArmFirePayload.STREAM_CODEC,
                MechArmFirePayload::handleOnServer);
        registrar.playToServer(
                MechCoPilotPayload.TYPE,
                MechCoPilotPayload.STREAM_CODEC,
                MechCoPilotPayload::handleOnServer);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
