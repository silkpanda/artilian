package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.DragonJungleDimension;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.worldgen.ArtilianBiomes;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Datagen provider for the 23-milestone Artilian advancement tree. */
public final class ArtilianAdvancementProvider extends AdvancementProvider {

    public ArtilianAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new ArtilianAdvancementGenerator()));
    }

    private static final class ArtilianAdvancementGenerator implements AdvancementGenerator {
        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper) {
            HolderGetter<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);

            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ArtilianItems.FIELD_GUIDE.get(),
                            title(ArtilianAdvancements.ROOT),
                            desc(ArtilianAdvancements.ROOT),
                            ArtilianMod.id("textures/block/starlight_slate.png"),
                            AdvancementType.TASK,
                            false,
                            false,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_guide", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.FIELD_GUIDE.get()))
                    .addCriterion("has_whistle", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.CHESTER_WHISTLE.get()))
                    .save(saver, ArtilianAdvancements.ROOT, existingFileHelper);

            AdvancementHolder sunsteelForger = itemTask(
                    ArtilianAdvancements.SUNSTEEL_FORGER,
                    root,
                    ArtilianItems.SUNSTEEL_INGOT.get(),
                    AdvancementType.TASK,
                    saver,
                    existingFileHelper);

            AdvancementHolder starlightSeeker = itemTask(
                    ArtilianAdvancements.STARLIGHT_SEEKER,
                    sunsteelForger,
                    ArtilianItems.STARLIGHT_CRYSTAL.get(),
                    AdvancementType.TASK,
                    saver,
                    existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ArtilianItems.SPARK_WAND.get(),
                            title(ArtilianAdvancements.FIRST_WAND),
                            desc(ArtilianAdvancements.FIRST_WAND),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_spark_wand", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.SPARK_WAND.get()))
                    .addCriterion("has_heart_bloom", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.HEART_BLOOM_STAFF.get()))
                    .addCriterion("has_zephyr_dash", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.ZEPHYR_DASH_WAND.get()))
                    .save(saver, ArtilianAdvancements.FIRST_WAND, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(starlightSeeker)
                    .display(
                            ArtilianItems.STARLIGHT_CHESTPLATE.get(),
                            title(ArtilianAdvancements.ARMOR_SET_HERO),
                            desc(ArtilianAdvancements.ARMOR_SET_HERO),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("wear_full_set", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.ARMOR_SET_HERO, existingFileHelper);

            AdvancementHolder explorer = Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ArtilianItems.CRYSTAL_BLOOM_ITEM.get(),
                            title(ArtilianAdvancements.ARTILIAN_EXPLORER),
                            desc(ArtilianAdvancements.ARTILIAN_EXPLORER),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("crystal_canopy", PlayerTrigger.TriggerInstance.located(
                            LocationPredicate.Builder.inBiome(biomes.getOrThrow(ArtilianBiomes.CRYSTAL_CANOPY_WOODS))))
                    .addCriterion("emberbloom", PlayerTrigger.TriggerInstance.located(
                            LocationPredicate.Builder.inBiome(biomes.getOrThrow(ArtilianBiomes.EMBERBLOOM_MEADOWS))))
                    .addCriterion("starlight_highlands", PlayerTrigger.TriggerInstance.located(
                            LocationPredicate.Builder.inBiome(biomes.getOrThrow(ArtilianBiomes.STARLIGHT_HIGHLANDS))))
                    .save(saver, ArtilianAdvancements.ARTILIAN_EXPLORER, existingFileHelper);

            AdvancementHolder firstPet = Advancement.Builder.advancement()
                    .parent(explorer)
                    .display(
                            ArtilianItems.CAPTURE_CRYSTAL.get(),
                            title(ArtilianAdvancements.FIRST_PET),
                            desc(ArtilianAdvancements.FIRST_PET),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("capture_pet", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.FIRST_PET, existingFileHelper);

            AdvancementHolder petCommander = itemTask(
                    ArtilianAdvancements.PET_COMMANDER,
                    firstPet,
                    ArtilianItems.PET_WHISTLE.get(),
                    AdvancementType.TASK,
                    saver,
                    existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(petCommander)
                    .display(
                            ArtilianItems.BIOME_TREAT.get(),
                            title(ArtilianAdvancements.SOULBOUND_BUDDY),
                            desc(ArtilianAdvancements.SOULBOUND_BUDDY),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("bond_milestone", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.SOULBOUND_BUDDY, existingFileHelper);

            AdvancementHolder colossusVanquisher = Advancement.Builder.advancement()
                    .parent(starlightSeeker)
                    .display(
                            ArtilianItems.PRISM_CORE.get(),
                            title(ArtilianAdvancements.COLOSSUS_VANQUISHER),
                            desc(ArtilianAdvancements.COLOSSUS_VANQUISHER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("kill_colossus", KilledTrigger.TriggerInstance.playerKilledEntity(
                            EntityPredicate.Builder.entity().of(ArtilianEntities.CRYSTAL_COLOSSUS.get())))
                    .addCriterion("has_prism_core", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISM_CORE.get()))
                    .save(saver, ArtilianAdvancements.COLOSSUS_VANQUISHER, existingFileHelper);

            AdvancementHolder brimstoneBreaker = Advancement.Builder.advancement()
                    .parent(starlightSeeker)
                    .display(
                            ArtilianItems.BRIMSTONE_DOUBLOON.get(),
                            title(ArtilianAdvancements.BRIMSTONE_BREAKER),
                            desc(ArtilianAdvancements.BRIMSTONE_BREAKER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("kill_brimstone", KilledTrigger.TriggerInstance.playerKilledEntity(
                            EntityPredicate.Builder.entity().of(ArtilianEntities.CAPTAIN_BRIMSTONE.get())))
                    .addCriterion("has_doubloon", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.BRIMSTONE_DOUBLOON.get()))
                    .save(saver, ArtilianAdvancements.BRIMSTONE_BREAKER, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(brimstoneBreaker)
                    .display(
                            ArtilianItems.PRISMATIC_SWORD.get(),
                            title(ArtilianAdvancements.PRISMATIC_CHAMPION),
                            desc(ArtilianAdvancements.PRISMATIC_CHAMPION),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_sword", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_SWORD.get()))
                    .addCriterion("has_pickaxe", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_PICKAXE.get()))
                    .addCriterion("has_axe", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_AXE.get()))
                    .addCriterion("has_shovel", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_SHOVEL.get()))
                    .addCriterion("has_hoe", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_HOE.get()))
                    .addCriterion("has_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.PRISMATIC_CHESTPLATE.get()))
                    .save(saver, ArtilianAdvancements.PRISMATIC_CHAMPION, existingFileHelper);

            AdvancementHolder eyeRealmTraveler = Advancement.Builder.advancement()
                    .parent(colossusVanquisher)
                    .display(
                            ArtilianItems.GAZING_EYE.get(),
                            title(ArtilianAdvancements.EYE_REALM_TRAVELER),
                            desc(ArtilianAdvancements.EYE_REALM_TRAVELER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("enter_eye_realm", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(
                            EyeRealmDimension.EYE_REALM_LEVEL))
                    .save(saver, ArtilianAdvancements.EYE_REALM_TRAVELER, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(eyeRealmTraveler)
                    .display(
                            ArtilianItems.BLINKY_SPAWN_EGG.get(),
                            title(ArtilianAdvancements.BLINKY_FRIEND),
                            desc(ArtilianAdvancements.BLINKY_FRIEND),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("capture_blinky", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.BLINKY_FRIEND, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(eyeRealmTraveler)
                    .display(
                            ArtilianItems.ALL_SEERS_LENS.get(),
                            title(ArtilianAdvancements.ALL_SEER_DEFEATED),
                            desc(ArtilianAdvancements.ALL_SEER_DEFEATED),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("kill_all_seer", KilledTrigger.TriggerInstance.playerKilledEntity(
                            EntityPredicate.Builder.entity().of(ArtilianEntities.GREAT_ALL_SEER.get())))
                    .addCriterion("has_lens", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.ALL_SEERS_LENS.get()))
                    .save(saver, ArtilianAdvancements.ALL_SEER_DEFEATED, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(eyeRealmTraveler)
                    .display(
                            ArtilianItems.WATCHERGLASS_SWORD.get(),
                            title(ArtilianAdvancements.WATCHERGLASS_SMITH),
                            desc(ArtilianAdvancements.WATCHERGLASS_SMITH),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_sword", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.WATCHERGLASS_SWORD.get()))
                    .addCriterion("has_pickaxe", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.WATCHERGLASS_PICKAXE.get()))
                    .addCriterion("has_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.WATCHERGLASS_CHESTPLATE.get()))
                    .save(saver, ArtilianAdvancements.WATCHERGLASS_SMITH, existingFileHelper);

            AdvancementHolder dragonJungleTraveler = Advancement.Builder.advancement()
                    .parent(brimstoneBreaker)
                    .display(
                            ArtilianItems.DRAGON_SCALE.get(),
                            title(ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER),
                            desc(ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("enter_dragon_jungle", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(
                            DragonJungleDimension.DRAGON_JUNGLE_LEVEL))
                    .save(saver, ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(dragonJungleTraveler)
                    .display(
                            ArtilianItems.CANOPY_WYVERN_EGG_ITEM.get(),
                            title(ArtilianAdvancements.DRAGON_HATCHER),
                            desc(ArtilianAdvancements.DRAGON_HATCHER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("hatch_dragon", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.DRAGON_HATCHER, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(dragonJungleTraveler)
                    .display(
                            ArtilianItems.DRAGONSCALE_SWORD.get(),
                            title(ArtilianAdvancements.DRAGONSCALE_SMITH),
                            desc(ArtilianAdvancements.DRAGONSCALE_SMITH),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_sword", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.DRAGONSCALE_SWORD.get()))
                    .addCriterion("has_pickaxe", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.DRAGONSCALE_PICKAXE.get()))
                    .addCriterion("has_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.DRAGONSCALE_CHESTPLATE.get()))
                    .save(saver, ArtilianAdvancements.DRAGONSCALE_SMITH, existingFileHelper);

            AdvancementHolder sovereignSlayer = Advancement.Builder.advancement()
                    .parent(dragonJungleTraveler)
                    .display(
                            ArtilianItems.SOVEREIGNS_EMBER_HEART.get(),
                            title(ArtilianAdvancements.SOVEREIGN_SLAYER),
                            desc(ArtilianAdvancements.SOVEREIGN_SLAYER),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(150))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("kill_sovereign", KilledTrigger.TriggerInstance.playerKilledEntity(
                            EntityPredicate.Builder.entity().of(ArtilianEntities.EMBERCROWN_SOVEREIGN.get())))
                    .addCriterion("has_ember_heart", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.SOVEREIGNS_EMBER_HEART.get()))
                    .save(saver, ArtilianAdvancements.SOVEREIGN_SLAYER, existingFileHelper);

            AdvancementHolder twinStarLegend = Advancement.Builder.advancement()
                    .parent(sovereignSlayer)
                    .display(
                            ArtilianItems.TWIN_STAR_CORE.get(),
                            title(ArtilianAdvancements.TWIN_STAR_LEGEND),
                            desc(ArtilianAdvancements.TWIN_STAR_LEGEND),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(250))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_core", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.TWIN_STAR_CORE.get()))
                    .addCriterion("has_blade", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.TWIN_STAR_BLADE.get()))
                    .addCriterion("has_staff", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.TWIN_STAR_STAFF.get()))
                    .addCriterion("has_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.TWIN_STAR_CHESTPLATE.get()))
                    .save(saver, ArtilianAdvancements.TWIN_STAR_LEGEND, existingFileHelper);

            AdvancementHolder mechEngineer = Advancement.Builder.advancement()
                    .parent(sunsteelForger)
                    .display(
                            ArtilianItems.MECH_BAY_ITEM.get(),
                            title(ArtilianAdvancements.MECH_ENGINEER),
                            desc(ArtilianAdvancements.MECH_ENGINEER),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_mech_bay", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.MECH_BAY_ITEM.get()))
                    .addCriterion("has_recall_beacon", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.MECH_RECALL_BEACON.get()))
                    .addCriterion("deployed_mech", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.MECH_ENGINEER, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(mechEngineer)
                    .display(
                            ArtilianItems.PET_WHISTLE.get(),
                            title(ArtilianAdvancements.COPILOT_BUDDIES),
                            desc(ArtilianAdvancements.COPILOT_BUDDIES),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("board_copilot", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.COPILOT_BUDDIES, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(twinStarLegend)
                    .display(
                            ArtilianItems.TWIN_STAR_MECH_UPGRADE.get(),
                            title(ArtilianAdvancements.TWIN_STAR_TITAN),
                            desc(ArtilianAdvancements.TWIN_STAR_TITAN),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false)
                    .rewards(AdvancementRewards.Builder.experience(200))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("has_twin_star_upgrade", InventoryChangeTrigger.TriggerInstance.hasItems(ArtilianItems.TWIN_STAR_MECH_UPGRADE.get()))
                    .addCriterion("unlock_mk5", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, ArtilianAdvancements.TWIN_STAR_TITAN, existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(twinStarLegend)
                    .display(
                            ArtilianItems.GAZE_STONE_ITEM.get(),
                            title(ArtilianAdvancements.THIRD_REALM_TRAVELER),
                            desc(ArtilianAdvancements.THIRD_REALM_TRAVELER),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false)
                    .addCriterion("enter_third_realm", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(
                            ThirdRealmDimension.THIRD_REALM_LEVEL))
                    .save(saver, ArtilianAdvancements.THIRD_REALM_TRAVELER, existingFileHelper);
        }

        private static AdvancementHolder itemTask(
                ResourceLocation id,
                AdvancementHolder parent,
                ItemLike item,
                AdvancementType type,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper) {
            return Advancement.Builder.advancement()
                    .parent(parent)
                    .display(item, title(id), desc(id), null, type, true, true, false)
                    .addCriterion("has_item", InventoryChangeTrigger.TriggerInstance.hasItems(item))
                    .save(saver, id, existingFileHelper);
        }

        private static Component title(ResourceLocation id) {
            return Component.translatable("advancement.artilian." + id.getPath() + ".title");
        }

        private static Component desc(ResourceLocation id) {
            return Component.translatable("advancement.artilian." + id.getPath() + ".description");
        }
    }
}
