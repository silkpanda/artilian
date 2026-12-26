package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Every word the kids read in game. Keep it short: written for early readers. */
public class ArtilianLanguageProvider extends LanguageProvider {
    public ArtilianLanguageProvider(PackOutput output) {
        super(output, ArtilianMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        this.add("itemGroup.artilian", "Adventures in Artilian");

        this.addEntityType(ArtilianEntities.CHESTER, "Chester");
        this.add("entity.artilian.chester.owned", "%s's Chester");
        this.add("message.artilian.chester.not_yours", "This is %s's Chester");
        this.add("message.artilian.chester.no_owner", "This Chester has no owner");
        this.add("message.artilian.chester.sleeping", "Chester is sleeping. Shh!");
        this.add("message.artilian.chester.awake", "Chester is awake!");
        this.add("message.artilian.chester.lost", "Chester got lost! Blow your Chester Whistle to call him back.");
        this.add("message.artilian.chester.upgrades_disabled", "Chester upgrades are currently disabled.");
        this.add("message.artilian.chester.pouch_upgraded", "Chester's Pouch expanded to 54 slots!");
        this.add("message.artilian.chester.pouch_already_upgraded", "Chester already has the 54-slot Pouch Upgrade!");
        this.add("message.artilian.chester.magnet_installed", "Chester Magnet Charm installed and ON!");
        this.add("message.artilian.chester.magnet_on", "Chester Pickup Magnet: ON");
        this.add("message.artilian.chester.magnet_off", "Chester Pickup Magnet: OFF");
        this.add("message.artilian.chester.hat_equipped", "Chester put on: %s");
        this.add("message.artilian.chester.hat_removed", "Chester took off his hat.");
        this.add("message.artilian.chester.theme_applied", "Chester painted: %s");
        this.add("chester_hat.artilian.none", "No Hat");
        this.add("chester_theme.artilian.oak", "Classic Oak");

        this.addItem(ArtilianItems.CHESTER_WHISTLE, "Chester Whistle");
        this.add("item.artilian.chester_whistle.tooltip", "Calls Chester (Shift+Right-Click Chester with Magnet installed to toggle)");
        this.addItem(ArtilianItems.CHESTER_POUCH_UPGRADE, "Chester Pouch Upgrade");
        this.add("tooltip.artilian.chester_pouch_upgrade", "Right-Click your Chester to expand storage from 27 to 54 slots");
        this.addItem(ArtilianItems.CHESTER_MAGNET_CHARM, "Chester Magnet Charm");
        this.add("tooltip.artilian.chester_magnet_charm", "Right-Click your Chester to install/toggle automatic item pickup");
        this.addItem(ArtilianItems.CHESTER_EXPLORER_HAT, "Chester Explorer Hat");
        this.add("tooltip.artilian.chester_explorer_hat", "Right-Click your Chester to equip or remove an Explorer Hat");
        this.addItem(ArtilianItems.CHESTER_CROWN, "Chester Royal Crown");
        this.add("tooltip.artilian.chester_crown", "Right-Click your Chester to equip or remove a Royal Crown");
        this.addItem(ArtilianItems.CHESTER_WIZARD_HAT, "Chester Wizard Hat");
        this.add("tooltip.artilian.chester_wizard_hat", "Right-Click your Chester to equip or remove a Wizard Hat");
        this.addItem(ArtilianItems.CHESTER_STARLIGHT_PAINT, "Starlight Chester Paint");
        this.add("tooltip.artilian.chester_starlight_paint", "Right-Click your Chester to toggle Starlight Slate paint");
        this.addItem(ArtilianItems.CHESTER_DRAGONSCALE_PAINT, "Dragonscale Chester Paint");
        this.add("tooltip.artilian.chester_dragonscale_paint", "Right-Click your Chester to toggle Dragonscale paint");
        this.addItem(ArtilianItems.CHESTER_SPAWN_EGG, "Chester Spawn Egg");

        this.addBlock(ArtilianBlocks.SUNSTEEL_ORE, "Sunsteel Ore");
        this.addBlock(ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE, "Deepslate Sunsteel Ore");
        this.addBlock(ArtilianBlocks.SUNSTEEL_BLOCK, "Block of Sunsteel");
        this.addBlock(ArtilianBlocks.STARLIGHT_CRYSTAL_ORE, "Starlight Crystal Ore");
        this.addBlock(ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE, "Deepslate Starlight Crystal Ore");
        this.addBlock(ArtilianBlocks.STARLIGHT_CRYSTAL_BLOCK, "Block of Starlight Crystal");

        this.addItem(ArtilianItems.RAW_SUNSTEEL, "Raw Sunsteel");
        this.addItem(ArtilianItems.SUNSTEEL_INGOT, "Sunsteel Ingot");
        this.addItem(ArtilianItems.STARLIGHT_CRYSTAL, "Starlight Crystal");

        this.addItem(ArtilianItems.SUNSTEEL_SWORD, "Sunsteel Sword");
        this.add("item.artilian.sunsteel_sword.tooltip", "Right-Click (15 Mana) — Solar Guard barrier bounces attackers!");
        this.addItem(ArtilianItems.SUNSTEEL_PICKAXE, "Sunsteel Pickaxe");
        this.add("item.artilian.sunsteel_pickaxe.tooltip", "Dark-Cave Haste + Shift+Click (10 Mana) Sun-Lantern 16-block light orb!");
        this.addItem(ArtilianItems.SUNSTEEL_AXE, "Sunsteel Axe");
        this.add("item.artilian.sunsteel_axe.tooltip", "Right-Click (15 Mana) — Springboard Slam hop & stun!");
        this.addItem(ArtilianItems.SUNSTEEL_SHOVEL, "Sunsteel Shovel");
        this.add("item.artilian.sunsteel_shovel.tooltip", "Warm Scoop + Shift+Click (15 Mana) 5-block Sun-Bridge!");
        this.addItem(ArtilianItems.SUNSTEEL_HOE, "Sunsteel Hoe");
        this.add("item.artilian.sunsteel_hoe.tooltip", "Shift+Click (15 Mana) — Sun-Sprout 3x3 crops or healing flowers on grass!");

        this.addItem(ArtilianItems.STARLIGHT_SWORD, "Starlight Sword");
        this.add("item.artilian.starlight_sword.tooltip", "Right-Click (20 Mana) — Starstep Dash lunge + Levitation & Slow Falling!");
        this.addItem(ArtilianItems.STARLIGHT_PICKAXE, "Starlight Pickaxe");
        this.add("item.artilian.starlight_pickaxe.tooltip", "Starlit Magnet + Shift+Click (15 Mana) Cosmic Sonar & 16-block Item Vacuum!");
        this.addItem(ArtilianItems.STARLIGHT_AXE, "Starlight Axe");
        this.add("item.artilian.starlight_axe.tooltip", "Right-Click (20 Mana) — Gravity Vortex pull & Levitation!");
        this.addItem(ArtilianItems.STARLIGHT_SHOVEL, "Starlight Shovel");
        this.add("item.artilian.starlight_shovel.tooltip", "Meteor Scoop + Shift+Click (15 Mana) Moon-Bounce Pad trampoline!");
        this.addItem(ArtilianItems.STARLIGHT_HOE, "Starlight Hoe");
        this.add("item.artilian.starlight_hoe.tooltip", "Right-Click (20 Mana) Star-Seed bouncing bolt | Shift+Click Crop: 8-block Star-Row!");

        this.addItem(ArtilianItems.SUNSTEEL_HELMET, "Sunsteel Helmet");
        this.addItem(ArtilianItems.SUNSTEEL_CHESTPLATE, "Sunsteel Chestplate");
        this.addItem(ArtilianItems.SUNSTEEL_LEGGINGS, "Sunsteel Leggings");
        this.addItem(ArtilianItems.SUNSTEEL_BOOTS, "Sunsteel Boots");

        this.addItem(ArtilianItems.STARLIGHT_HELMET, "Starlight Helmet");
        this.addItem(ArtilianItems.STARLIGHT_CHESTPLATE, "Starlight Chestplate");
        this.addItem(ArtilianItems.STARLIGHT_LEGGINGS, "Starlight Leggings");
        this.addItem(ArtilianItems.STARLIGHT_BOOTS, "Starlight Boots");

        this.addItem(ArtilianItems.PRISMATIC_SWORD, "Prismatic Sword");
        this.add("item.artilian.prismatic_sword.tooltip", "Right-Click (25 Mana) — Prism Boomerang slices out & back!");
        this.addItem(ArtilianItems.PRISMATIC_PICKAXE, "Prismatic Pickaxe");
        this.add("item.artilian.prismatic_pickaxe.tooltip", "Prism Smelt + Shift+Click Ore (20 Mana) 12-block Chain Vein-Mine!");
        this.addItem(ArtilianItems.PRISMATIC_AXE, "Prismatic Axe");
        this.add("item.artilian.prismatic_axe.tooltip", "Right-Click (25 Mana) — Brimstone Leap & fiery slam!");
        this.addItem(ArtilianItems.PRISMATIC_SHOVEL, "Prismatic Shovel");
        this.add("item.artilian.prismatic_shovel.tooltip", "Magma-Sieve treasure + Shift+Click Sand/Gravel (20 Mana) 3x3 Smelt!");
        this.addItem(ArtilianItems.PRISMATIC_HOE, "Prismatic Hoe");
        this.add("item.artilian.prismatic_hoe.tooltip", "Right-Click (25 Mana) — Fire-Scythe whirlwind with life-steal & crop harvest!");
        this.addItem(ArtilianItems.PRISMATIC_HELMET, "Prismatic Helmet");
        this.addItem(ArtilianItems.PRISMATIC_CHESTPLATE, "Prismatic Chestplate");
        this.addItem(ArtilianItems.PRISMATIC_LEGGINGS, "Prismatic Leggings");
        this.addItem(ArtilianItems.PRISMATIC_BOOTS, "Prismatic Boots");
        this.add("item.artilian.prismatic_armor.tooltip", "Full Set — Grants Fire Resistance!");

        this.addItem(ArtilianItems.DRAGONSCALE_SWORD, "Dragonscale Sword");
        this.add("item.artilian.dragonscale_sword.tooltip", "Right-Click (30 Mana) — Dragonfire Breath + Scorch & Weaken!");
        this.addItem(ArtilianItems.DRAGONSCALE_PICKAXE, "Dragonscale Pickaxe");
        this.add("item.artilian.dragonscale_pickaxe.tooltip", "Wyvern Forge + Shift+Click (25 Mana) 3x3 Dragon Bore!");
        this.addItem(ArtilianItems.DRAGONSCALE_AXE, "Dragonscale Axe");
        this.add("item.artilian.dragonscale_axe.tooltip", "Right-Click (30 Mana) Wingbeat Roar + Shift+Click Log (20 Mana) Canopy Fell!");
        this.addItem(ArtilianItems.DRAGONSCALE_SHOVEL, "Dragonscale Shovel");
        this.add("item.artilian.dragonscale_shovel.tooltip", "Sovereign Scoop + Shift+Click (25 Mana) 3x3x2 Terra Rake!");
        this.addItem(ArtilianItems.DRAGONSCALE_HOE, "Dragonscale Hoe");
        this.add("item.artilian.dragonscale_hoe.tooltip", "Right-Click (25 Mana) Primal Vines snare | Shift+Click Sapling: Instant Tree!");
        this.addItem(ArtilianItems.DRAGONSCALE_HELMET, "Dragonscale Helmet");
        this.addItem(ArtilianItems.DRAGONSCALE_CHESTPLATE, "Dragonscale Chestplate");
        this.addItem(ArtilianItems.DRAGONSCALE_LEGGINGS, "Dragonscale Leggings");
        this.addItem(ArtilianItems.DRAGONSCALE_BOOTS, "Dragonscale Boots");
        this.add("item.artilian.dragonscale_armor.tooltip", "Full Set — Grants Fire Resistance & Strength!");

        this.addEntityType(ArtilianEntities.PRIMED_TNT, "Primed Artilian TNT");
        this.addBlock(ArtilianBlocks.PARTY_TNT, "Party TNT");
        this.add("block.artilian.party_tnt.tooltip", "Safe Blast — Fireworks, speed, and heal!");
        this.addBlock(ArtilianBlocks.BOUNCE_TNT, "Bounce TNT");
        this.add("block.artilian.bounce_tnt.tooltip", "Safe Blast — Big bounce with Slow Falling!");
        this.addBlock(ArtilianBlocks.FROST_NOVA_TNT, "Frost Nova TNT");
        this.add("block.artilian.frost_nova_tnt.tooltip", "Safe Blast — Freezes foes and turns water to ice!");
        this.addBlock(ArtilianBlocks.CLUSTER_QUARRY_TNT, "Cluster Quarry TNT");
        this.add("block.artilian.cluster_quarry_tnt.tooltip", "Quarry Blast — Safe unless enabled in config!");
        this.addBlock(ArtilianBlocks.STARLIGHT_GRAVITY_TNT, "Starlight Gravity TNT");
        this.add("block.artilian.starlight_gravity_tnt.tooltip", "Safe Blast — Pulls foes inward and floats them!");
        this.addBlock(ArtilianBlocks.BRIMSTONE_METEOR_TNT, "Brimstone Meteor TNT");
        this.add("block.artilian.brimstone_meteor_tnt.tooltip", "Meteor Blast — Safe unless enabled in config!");
        this.addBlock(ArtilianBlocks.DRAGONFIRE_MEGA_TNT, "Dragonfire Mega TNT");
        this.add("block.artilian.dragonfire_mega_tnt.tooltip", "Dragonfire Blast — Safe unless enabled in config!");
        this.add("message.artilian.tnt.safe_mode", "Safe Blast Mode is ON — no blocks broken!");

        this.addItem(ArtilianItems.SPARK_WAND, "Spark Wand");
        this.add("item.artilian.spark_wand.tooltip", "20 Mana — Zaps foes with chain starlight!");
        this.addItem(ArtilianItems.HEART_BLOOM_STAFF, "Heart-Bloom Staff");
        this.add("item.artilian.heart_bloom_staff.tooltip", "30 Mana — Heals and shields friends nearby!");
        this.addItem(ArtilianItems.ZEPHYR_DASH_WAND, "Zephyr Dash Wand");
        this.add("item.artilian.zephyr_dash_wand.tooltip", "25 Mana — Sky dash with Slow Falling!");
        this.addItem(ArtilianItems.PRISM_NOVA_STAFF, "Prism Nova Staff");
        this.add("item.artilian.prism_nova_staff.tooltip", "40 Mana — Radiant starlight shockwave!");
        this.addItem(ArtilianItems.BRIMSTONE_METEOR_STAFF, "Brimstone Meteor Staff");
        this.add("item.artilian.brimstone_meteor_staff.tooltip", "45 Mana — Calls a safe fiery meteor!");
        this.addItem(ArtilianItems.MANA_CRYSTAL, "Mana Crystal");
        this.add("item.artilian.mana_crystal.tooltip", "+%s Max Mana permanently (up to %s crystals / %s max)");
        this.addItem(ArtilianItems.FROST_BLOSSOM_STAFF, "Frost Blossom Staff");
        this.add("item.artilian.frost_blossom_staff.tooltip", "25 Mana — Chills and slows foes in a frost ring!");
        this.addItem(ArtilianItems.BUBBLE_BOUNCE_WAND, "Bubble Bounce Wand");
        this.add("item.artilian.bubble_bounce_wand.tooltip", "20 Mana — Floats foes & boosts allies' jump!");
        this.addItem(ArtilianItems.STARFALL_LANTERN_STAFF, "Starfall Lantern Staff");
        this.add("item.artilian.starfall_lantern_staff.tooltip", "35 Mana — Drops starbeams & lights the night!");
        this.addItem(ArtilianItems.STARLIGHT_VORTEX_STAFF, "Starlight Vortex Staff");
        this.add("item.artilian.starlight_vortex_staff.tooltip", "40 Mana — Pulls foes into a swirling starlight vortex!");
        this.add("message.artilian.mana_crystal.upgraded", "Max Mana increased to %s! (%s/%s Mana Crystals)");
        this.add("message.artilian.mana_crystal.maxed", "Your Mana pool is already at maximum (%s)!");
        this.add("message.artilian.mana.not_enough", "Need %s Mana (have %s)");
        this.add("hud.artilian.mana", "%s / %s");
        this.add("hud.artilian.armor_set.sunsteel", "Sunsteel %s/4");
        this.add("hud.artilian.armor_set.starlight", "Starlight %s/4");
        this.add("hud.artilian.armor_set.prismatic", "Prismatic %s/4");
        this.add("hud.artilian.armor_set.dragonscale", "Dragonscale %s/4");
        this.add("hud.artilian.armor_set.twin_star", "Twin-Star %s/4");
        this.add("item.artilian.sunsteel_armor.tooltip_2pc", "2/4 Walking Sun — Lights dark caves & golden trail!");
        this.add("item.artilian.sunsteel_armor.tooltip_4pc", "4/4 Solar Nova — Hit triggers golden blast + Absorption II!");
        this.add("item.artilian.starlight_armor.tooltip_2pc", "2/4 Comet Jump — Jump Boost II, star rings & half fall dmg!");
        this.add("item.artilian.starlight_armor.tooltip_4pc", "4/4 Meteor Slam — Sneak mid-air to slam & float foes!");
        this.add("item.artilian.prismatic_armor.tooltip_2pc", "2/4 Rainbow Trail — Fire Resistance & rainbow sprint!");
        this.add("item.artilian.prismatic_armor.tooltip_4pc", "4/4 Orbiting Crystals — Auto-zap beams & rainbow firework dome!");
        this.add("item.artilian.dragonscale_armor.tooltip_2pc", "2/4 Dragon Wings — Fire Resistance & mid-air Sneak glide!");
        this.add("item.artilian.dragonscale_armor.tooltip_4pc", "4/4 Dragon Vortex — Strength I + roar shield for you & pets!");
        this.add("item.artilian.twin_star_armor.tooltip_2pc", "2/4 Twin-Star Halo — Night Vision, Fire Res & co-op tether!");
        this.add("item.artilian.twin_star_armor.tooltip_4pc", "4/4 Supernova — Strength, Regen, -25% Mana & ally heal blast!");

        this.addBlock(ArtilianBlocks.CRYSTAL_TURF, "Crystal Turf");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_LOG, "Crystal Canopy Log");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_PLANKS, "Crystal Canopy Planks");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_STAIRS, "Crystal Canopy Stairs");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_SLAB, "Crystal Canopy Slab");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_FENCE, "Crystal Canopy Fence");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_FENCE_GATE, "Crystal Canopy Fence Gate");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_DOOR, "Crystal Canopy Door");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_TRAPDOOR, "Crystal Canopy Trapdoor");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_LEAVES, "Crystal Canopy Leaves");
        this.addBlock(ArtilianBlocks.CRYSTAL_CANOPY_SAPLING, "Crystal Canopy Sapling");
        this.addBlock(ArtilianBlocks.CRYSTAL_BLOOM, "Crystal Bloom");
        this.add("biome.artilian.crystal_canopy_woods", "Crystal Canopy Woods");

        this.addBlock(ArtilianBlocks.EMBER_TURF, "Ember Turf");
        this.addBlock(ArtilianBlocks.EMBERWOOD_LOG, "Emberwood Log");
        this.addBlock(ArtilianBlocks.EMBERWOOD_PLANKS, "Emberwood Planks");
        this.addBlock(ArtilianBlocks.EMBERWOOD_STAIRS, "Emberwood Stairs");
        this.addBlock(ArtilianBlocks.EMBERWOOD_SLAB, "Emberwood Slab");
        this.addBlock(ArtilianBlocks.EMBERWOOD_FENCE, "Emberwood Fence");
        this.addBlock(ArtilianBlocks.EMBERWOOD_FENCE_GATE, "Emberwood Fence Gate");
        this.addBlock(ArtilianBlocks.EMBERWOOD_DOOR, "Emberwood Door");
        this.addBlock(ArtilianBlocks.EMBERWOOD_TRAPDOOR, "Emberwood Trapdoor");
        this.addBlock(ArtilianBlocks.EMBERWOOD_LEAVES, "Emberwood Leaves");
        this.addBlock(ArtilianBlocks.EMBERWOOD_SAPLING, "Emberwood Sapling");
        this.addBlock(ArtilianBlocks.EMBER_BLOOM, "Ember Bloom");
        this.add("biome.artilian.emberbloom_meadows", "Emberbloom Meadows");

        this.addBlock(ArtilianBlocks.STARLIGHT_TURF, "Starlight Turf");
        this.addBlock(ArtilianBlocks.STARLIGHT_SLATE, "Starlight Slate");
        this.addBlock(ArtilianBlocks.STARLIGHT_SLATE_STAIRS, "Starlight Slate Stairs");
        this.addBlock(ArtilianBlocks.STARLIGHT_SLATE_SLAB, "Starlight Slate Slab");
        this.addBlock(ArtilianBlocks.STARLIGHT_SLATE_WALL, "Starlight Slate Wall");
        this.addBlock(ArtilianBlocks.STARLIGHT_BLOSSOM, "Starlight Blossom");
        this.add("biome.artilian.starlight_highlands", "Starlight Highlands");

        // Phase 2 Stage 3: Pet Capture & Expanded Element System
        this.addEntityType(ArtilianEntities.CRYSTAL_FOX, "Crystal Fox");
        // Phase 2 St: Steve's Pets (working names until Steve picks official names)
        this.addEntityType(ArtilianEntities.SHADOW_WISP, "Shadow Wisp");
        this.addEntityType(ArtilianEntities.CINDER_CRAG, "Cinder Crag");
        // Phase 2 St: Alex's Pets
        this.addEntityType(ArtilianEntities.ZAPHOX, "Zaphox");
        this.addEntityType(ArtilianEntities.GALECORN, "Galecorn");
        // Phase 2 Stage 5: Early Dimension-Theme Pets (Dragon Hatchling & Eye-Themed Pet)
        this.addEntityType(ArtilianEntities.EMBER_DRAKE, "Ember Drake");
        this.addEntityType(ArtilianEntities.PEEPKIN, "Peepkin");
        this.addEntityType(ArtilianEntities.PRISMLING, "Prismling");
        this.addEntityType(ArtilianEntities.FLURRYWING, "Flurrywing");
        this.addEntityType(ArtilianEntities.SUNBEAM, "Sunbeam");
        this.addEntityType(ArtilianEntities.FROGDUCK, "Frogduck");
        this.addEntityType(ArtilianEntities.ZAPKIN, "Zapkin");
        this.addEntityType(ArtilianEntities.FANGWING, "Fangwing");
        this.addEntityType(ArtilianEntities.VINER, "Viner");
        this.addEntityType(ArtilianEntities.SOLARWING, "Solarwing");
        this.addItem(ArtilianItems.CRYSTAL_FOX_SPAWN_EGG, "Crystal Fox Spawn Egg");
        this.addItem(ArtilianItems.SHADOW_WISP_SPAWN_EGG, "Shadow Wisp Spawn Egg");
        this.addItem(ArtilianItems.CINDER_CRAG_SPAWN_EGG, "Cinder Crag Spawn Egg");
        this.addItem(ArtilianItems.ZAPHOX_SPAWN_EGG, "Zaphox Spawn Egg");
        this.addItem(ArtilianItems.GALECORN_SPAWN_EGG, "Galecorn Spawn Egg");
        this.addItem(ArtilianItems.EMBER_DRAKE_SPAWN_EGG, "Ember Drake Spawn Egg");
        this.addItem(ArtilianItems.PEEPKIN_SPAWN_EGG, "Peepkin Spawn Egg");
        this.addItem(ArtilianItems.PRISMLING_SPAWN_EGG, "Prismling Spawn Egg");
        this.addItem(ArtilianItems.FLURRYWING_SPAWN_EGG, "Flurrywing Spawn Egg");
        this.addItem(ArtilianItems.SUNBEAM_SPAWN_EGG, "Sunbeam Spawn Egg");
        this.addItem(ArtilianItems.FROGDUCK_SPAWN_EGG, "Frogduck Spawn Egg");
        this.addItem(ArtilianItems.ZAPKIN_SPAWN_EGG, "Zapkin Spawn Egg");
        this.addItem(ArtilianItems.FANGWING_SPAWN_EGG, "Fangwing Spawn Egg");
        this.addItem(ArtilianItems.VINER_SPAWN_EGG, "Viner Spawn Egg");
        this.addItem(ArtilianItems.SOLARWING_SPAWN_EGG, "Solarwing Spawn Egg");
        // Phase 2 Stage 6: Structure Enemies
        this.addEntityType(ArtilianEntities.PRISM_SENTINEL, "Prism Sentinel");
        this.addEntityType(ArtilianEntities.CINDER_RAIDER, "Cinder Raider");
        this.addEntityType(ArtilianEntities.ASTRAL_STALKER, "Astral Stalker");
        // Phase 3 Stage 1: Boss framework test boss
        this.addEntityType(ArtilianEntities.TRAINING_GOLEM, "Training Golem");
        // Phase 3 Stage 1: Boss Altar
        this.addBlock(ArtilianBlocks.BOSS_ALTAR, "Boss Altar");
        this.addItem(ArtilianItems.GOLEM_CORE, "Golem Core");
        this.add("message.artilian.boss_altar.busy", "This altar's boss is still out there!");
        // Phase 3 Stage 2: Crystal Colossus
        this.addEntityType(ArtilianEntities.CRYSTAL_COLOSSUS, "Crystal Colossus");
        this.addItem(ArtilianItems.CRYSTAL_COLOSSUS_SPAWN_EGG, "Crystal Colossus Spawn Egg");
        this.addItem(ArtilianItems.COLOSSUS_HEART, "Colossus Heart");
        this.add("item.artilian.colossus_heart.tooltip", "Use on a Boss Altar to summon the Crystal Colossus!");
        this.addItem(ArtilianItems.PRISM_CORE, "Prism Core");
        this.add("item.artilian.prism_core.tooltip", "Boss Trophy — Makes a Gazing Eye and Tier 3 Crystal gear!");
        this.add("message.artilian.crystal_colossus.overcharged", "The Crystal Colossus shines with Starlight power!");
        // Phase 3 Stage 3: Captain Brimstone
        this.addEntityType(ArtilianEntities.CAPTAIN_BRIMSTONE, "Captain Brimstone");
        this.addItem(ArtilianItems.CAPTAIN_BRIMSTONE_SPAWN_EGG, "Captain Brimstone Spawn Egg");
        this.addItem(ArtilianItems.BRIMSTONE_COMPASS, "Brimstone Compass");
        this.add("item.artilian.brimstone_compass.tooltip", "Use on a Boss Altar to summon Captain Brimstone!");
        this.addItem(ArtilianItems.BRIMSTONE_DOUBLOON, "Brimstone Doubloon");
        this.add("item.artilian.brimstone_doubloon.tooltip", "Boss Trophy — Opens the Dragon Jungle and forges Tier 3 gear!");
        this.add("message.artilian.captain_brimstone.broadside", "Captain Brimstone bellows: All hands, fire the broadside!");
        this.addItem(ArtilianItems.PRISM_SENTINEL_SPAWN_EGG, "Prism Sentinel Spawn Egg");
        this.addItem(ArtilianItems.CINDER_RAIDER_SPAWN_EGG, "Cinder Raider Spawn Egg");
        this.addItem(ArtilianItems.ASTRAL_STALKER_SPAWN_EGG, "Astral Stalker Spawn Egg");
        // Phase 4 Stage 3: Eye Realm Enemies
        this.addEntityType(ArtilianEntities.PEEPER, "Peeper");
        this.addEntityType(ArtilianEntities.OCULUS_SLIME, "Oculus Slime");
        this.addEntityType(ArtilianEntities.LENS_GUARDIAN, "Lens Guardian");
        this.addItem(ArtilianItems.PEEPER_SPAWN_EGG, "Peeper Spawn Egg");
        this.addItem(ArtilianItems.OCULUS_SLIME_SPAWN_EGG, "Oculus Slime Spawn Egg");
        this.addItem(ArtilianItems.LENS_GUARDIAN_SPAWN_EGG, "Lens Guardian Spawn Egg");
        // Phase 4 Stage 4: Blinky Pet
        this.addEntityType(ArtilianEntities.BLINKY, "Blinky");
        this.addItem(ArtilianItems.BLINKY_SPAWN_EGG, "Blinky Spawn Egg");
        // Starlight Star Bright Pet
        this.addEntityType(ArtilianEntities.STARLIGHT_STAR_BRIGHT, "Starlight Star Bright");
        this.addItem(ArtilianItems.STARLIGHT_STAR_BRIGHT_SPAWN_EGG, "Starlight Star Bright Spawn Egg");
        // Phase 4 Stage 6: The Great All-Seer
        this.addEntityType(ArtilianEntities.GREAT_ALL_SEER, "The Great All-Seer");
        this.addItem(ArtilianItems.GREAT_ALL_SEER_SPAWN_EGG, "Great All-Seer Spawn Egg");
        this.addItem(ArtilianItems.OCULAR_KEY, "Ocular Key");
        this.add("item.artilian.ocular_key.tooltip", "Use on a Boss Altar to summon The Great All-Seer!");
        this.addItem(ArtilianItems.ALL_SEERS_LENS, "All-Seer's Lens");
        this.add("item.artilian.all_seers_lens.tooltip", "Boss Trophy — Relic of The Great All-Seer!");
        this.add("message.artilian.great_all_seer.all_seeing", "The Great All-Seer opens its All-Seeing Gaze!");
        this.addItem(ArtilianItems.CAPTURE_CRYSTAL, "Capture Crystal");
        this.add("item.artilian.capture_crystal.filled", "Capture Crystal (%s)");
        this.add("item.artilian.capture_crystal.tooltip", "Captures Biome Pets — Right-click a wild pet!");
        this.addItem(ArtilianItems.BIOME_TREAT, "Biome Treat");
        this.add("item.artilian.biome_treat.tooltip", "Befriends wild pets & heals tamed pets!");

        this.add("tooltip.artilian.pet.elements", "Element: %s");
        this.add("tooltip.artilian.crystal.ready", "Ready (%s/%s HP) — Owner: %s");
        this.add("tooltip.artilian.crystal.summoned", "Summoned — Right-click to recall (%s)");
        this.add("tooltip.artilian.crystal.fainted", "Resting safely — Hold Biome Treat to wake (%s)");
        this.add("tooltip.artilian.crystal.progression", "Lv. %s (%s/%s XP) • Bond: %s/100 (%s)");
        this.add("tooltip.artilian.crystal.progression_max", "Lv. %s (MAX) • Bond: %s/100 (%s)");
        this.add("tooltip.artilian.crystal.evolved", "★ Evolved Form");
        this.add("tooltip.artilian.crystal.ready_to_evolve", "Ready to evolve with an Evolution Stone!");
        this.add("tooltip.artilian.crystal.ready_to_evolve_with_realm_material", "Ready to evolve with an Evolution Stone and %s %s!");
        this.add("tooltip.artilian.crystal.adult_mount", "★ Rideable Adult Dragon Mount");
        this.add("tooltip.artilian.crystal.ready_to_mount", "Ready to saddle with a Dragon Saddle!");
        this.add("item.artilian.evolution_shard", "Evolution Shard");
        this.add("item.artilian.evolution_stone", "Evolution Stone");
        this.add("item.artilian.evolution_stone.tooltip", "Evolves eligible Level 10+ Devoted pets into their Evolved Form. Some also need a realm material");
        this.add("item.artilian.dragon_saddle", "Dragon Saddle");
        this.add("item.artilian.dragon_saddle.tooltip", "Grows an eligible Level 8+ Bonded (40+) dragonling into a rideable adult mount");
        this.add("item.artilian.dragon_saddle.controls", "Fly: Space to climb, C to descend, Shift to dismount safely");
        this.add("key.categories.artilian", "Adventures in Artilian");
        this.add("key.artilian.dragon_descend", "Dragon Mount Descend");
        this.add("entity.artilian.canopy_dragonling.adult", "Canopy Sky-Wyvern");
        this.add("entity.artilian.amber_dragonling.adult", "Amber Flame-Wyvern");
        this.add("entity.artilian.storm_dragonling.adult", "Storm Sky-Dragon");
        this.add("message.artilian.dragon_saddle.dragons_only", "Dragon Saddles only fit hatched Canopy, Amber, or Storm dragonlings!");
        this.add("message.artilian.dragon_mount.disabled", "Dragon mounting is currently disabled.");
        this.add("message.artilian.dragon_mount.must_be_tamed", "Capture and tame %s with a Capture Crystal first!");
        this.add("message.artilian.dragon_mount.already_grown", "%s is already a saddled adult dragon mount!");
        this.add("message.artilian.dragon_mount.requirements", "%s needs Level %s+ and Friendship %s+ (Bonded) to grow!");
        this.add("message.artilian.dragon_mount.grown", "🐉 %s grew into a rideable %s! Right-click to fly!");
        this.add("message.artilian.dragon_mount.controls", "Space: Climb • C: Descend • Shift: Safe Dismount");
        this.add("entity.artilian.crystal_fox.evolved", "Prismtail Fox");
        this.add("entity.artilian.ember_drake.evolved", "Solarwing Drake");
        this.add("entity.artilian.galecorn.evolved", "Tempestcorn");
        this.add("entity.artilian.cinder_crag.evolved", "Magma Titan");
        this.add("entity.artilian.zaphox.evolved", "Voltphox");
        this.add("entity.artilian.peepkin.evolved", "Starweaver");
        this.add("entity.artilian.sunbeam.evolved", "Solarchon");
        this.add("entity.artilian.blinky.evolved", "Stargazer");
        this.add("entity.artilian.viner.evolved", "Tidebloom");
        this.add("entity.artilian.prismling.evolved", "Prismarch");
        this.add("entity.artilian.flurrywing.evolved", "Glaciara");
        this.add("entity.artilian.frogduck.evolved", "Tidequack");
        this.add("entity.artilian.zapkin.evolved", "Voltkin");
        this.add("entity.artilian.shadow_wisp.evolved", "Umbrax");
        this.add("entity.artilian.fangwing.evolved", "Dreadwing");
        this.add("message.artilian.evolution.must_be_tamed", "Tame %s with a Capture Crystal before evolving it!");
        this.add("message.artilian.evolution.not_supported", "%s doesn't have an Evolved Form yet!");
        this.add("message.artilian.evolution.already_evolved", "%s has already reached its Evolved Form!");
        this.add("message.artilian.evolution.requirements", "%s needs Level %s+ and Friendship %s+ (Devoted) to evolve!");
        this.add("message.artilian.evolution.needs_realm_material", "%s also needs %s %s to evolve!");
        this.add("message.artilian.evolution.disabled", "Pet evolution is currently disabled.");
        this.add("message.artilian.evolution.success", "✨ %s evolved into %s!");
        this.add("tooltip.artilian.pet.bond.buddy", "Buddy");
        this.add("tooltip.artilian.pet.bond.trusted", "Trusted");
        this.add("tooltip.artilian.pet.bond.devoted", "Devoted");
        this.add("tooltip.artilian.pet.bond.best_friend", "Best Friend");
        this.add("tooltip.artilian.pet.bond.soulbound", "Soulbound");

        this.add("element.artilian.fire", "Fire");
        this.add("element.artilian.water", "Water");
        this.add("element.artilian.nature", "Nature");
        this.add("element.artilian.electric", "Electric");
        this.add("element.artilian.ice", "Ice");
        this.add("element.artilian.air", "Air");
        this.add("element.artilian.earth", "Earth");
        this.add("element.artilian.crystal", "Crystal");
        this.add("element.artilian.starlight", "Starlight");
        this.add("element.artilian.shadow", "Shadow");
        this.add("element.artilian.dragon", "Dragon");
        this.add("element.artilian.sunsteel", "Sunsteel");
        this.add("element.artilian.all_types", "All Types");

        this.add("message.artilian.pet.affinity", "%s likes you! (%s%% befriended)");
        this.add("message.artilian.pet.befriended", "%s is befriended! Use a Capture Crystal to catch it!");
        this.add("message.artilian.pet.treat_healed", "%s loved the Biome Treat!");
        this.add("message.artilian.pet.sitting", "%s is sitting");
        this.add("message.artilian.pet.following", "%s is following you!");
        this.add("message.artilian.pet.not_yours", "This %s belongs to %s");
        this.add("message.artilian.pet.fainted", "Your %s fainted and returned safely to its Capture Crystal!");
        this.add("message.artilian.pet.level_up", "%s reached Level %s!");
        this.add("message.artilian.pet.status", "%s — Lv. %s | Bond: %s/100");

        this.add("message.artilian.crystal.empty_hint", "Right-click a wild Biome Pet to capture it!");
        this.add("message.artilian.crystal.already_full", "This Capture Crystal already holds a pet!");
        this.add("message.artilian.crystal.use_bound_crystal", "Use %s's own Capture Crystal to recall it!");
        this.add("message.artilian.crystal.almost", "Almost! Feed a Biome Treat to befriend %s!");
        this.add("message.artilian.crystal.captured", "Captured %s!");
        this.add("message.artilian.crystal.not_yours", "This Capture Crystal belongs to %s");
        this.add("message.artilian.crystal.summoned", "Go, %s!");
        this.add("message.artilian.crystal.recalled", "Recalled %s!");

        // Phase 4 Stage 1: Eye Realm
        this.addBlock(ArtilianBlocks.GAZING_PORTAL, "Gazing Portal");
        this.addItem(ArtilianItems.GAZING_EYE, "Gazing Eye");
        this.add("tooltip.artilian.gazing_eye", "Right-click a Starlight Slate portal frame to open the Eye Realm!");
        this.add("biome.artilian.eye_realm", "Eye Realm");
        this.add("message.artilian.crystal.resting", "%s is resting (%ss left) — Hold a Biome Treat to wake early!");

        // Phase 4 Stage 2: Eye Realm Terrain & Trees
        this.addBlock(ArtilianBlocks.EYE_TURF, "Eye Turf");
        this.addBlock(ArtilianBlocks.GAZE_STONE, "Gaze Stone");
        this.addBlock(ArtilianBlocks.GAZE_STONE_STAIRS, "Gaze Stone Stairs");
        this.addBlock(ArtilianBlocks.GAZE_STONE_SLAB, "Gaze Stone Slab");
        this.addBlock(ArtilianBlocks.GAZE_STONE_WALL, "Gaze Stone Wall");
        this.addBlock(ArtilianBlocks.BLINKING_EYE_BLOCK, "Blinking Eye Block");
        this.addBlock(ArtilianBlocks.OCULAR_LOG, "Ocular Log");
        this.addBlock(ArtilianBlocks.OCULAR_PLANKS, "Ocular Planks");
        this.addBlock(ArtilianBlocks.OCULAR_STAIRS, "Ocular Stairs");
        this.addBlock(ArtilianBlocks.OCULAR_SLAB, "Ocular Slab");
        this.addBlock(ArtilianBlocks.OCULAR_LEAVES, "Ocular Leaves");
        this.addBlock(ArtilianBlocks.OCULAR_SAPLING, "Ocular Sapling");

        // One Road Step 4: Watcherglass
        this.addBlock(ArtilianBlocks.WATCHERGLASS_ORE, "Watcherglass Ore");
        this.addItem(ArtilianItems.WATCHERGLASS, "Watcherglass");
        this.addItem(ArtilianItems.WATCHERGLASS_SWORD, "Watcherglass Sword");
        this.add("item.artilian.watcherglass_sword.tooltip", "Hits harder from behind + Right-Click (30 Mana) Unblinking Stare!");
        this.addItem(ArtilianItems.WATCHERGLASS_PICKAXE, "Watcherglass Pickaxe");
        this.add("item.artilian.watcherglass_pickaxe.tooltip", "Third Eye finds the next ore + Shift+Click (25 Mana) Look Through walls!");
        this.addItem(ArtilianItems.WATCHERGLASS_AXE, "Watcherglass Axe");
        this.add("item.artilian.watcherglass_axe.tooltip", "Right-Click (30 Mana) Look Away + Shift+Click a far tree (20 Mana) Long Look!");
        this.addItem(ArtilianItems.WATCHERGLASS_SHOVEL, "Watcherglass Shovel");
        this.add("item.artilian.watcherglass_shovel.tooltip", "Soft Steps + Shift+Click (25 Mana) dig a Hide-Out and go Unseen!");
        this.addItem(ArtilianItems.WATCHERGLASS_HOE, "Watcherglass Hoe");
        this.add("item.artilian.watcherglass_hoe.tooltip", "Right-Click (25 Mana) Planted Eye far away | Shift+Click Crop: 5x5 Watched Pot!");
        this.addItem(ArtilianItems.WATCHERGLASS_HELMET, "Watcherglass Hood");
        this.addItem(ArtilianItems.WATCHERGLASS_CHESTPLATE, "Watcherglass Chestplate");
        this.addItem(ArtilianItems.WATCHERGLASS_LEGGINGS, "Watcherglass Leggings");
        this.addItem(ArtilianItems.WATCHERGLASS_BOOTS, "Watcherglass Boots");
        this.add("item.artilian.watcherglass_armor.tooltip_2pc", "2/4 Eyes in the Back of Your Head — Night Vision, hunters glow!");
        this.add("item.artilian.watcherglass_armor.tooltip_4pc", "4/4 Unwatched — Sneak to go Unseen + Hundred Eyes when hit!");
        this.add("hud.artilian.armor_set.watcherglass", "Watcherglass %s/4");
        this.add("effect.artilian.unseen", "Unseen");
        this.add("message.artilian.watcherglass.nothing_hiding", "Nothing is hiding in there.");

        // Phase 5 Stage 1: Giant Dragon Jungle
        this.addBlock(ArtilianBlocks.PRIMAL_PORTAL, "Primal Portal");
        this.add("message.artilian.primal_portal.wrong_trophy", "This trophy can't open the Dragon Jungle. Throw in a %s!");
        this.add("biome.artilian.dragon_jungle", "Dragon Jungle");
        this.addBlock(ArtilianBlocks.THIRD_REALM_PORTAL, "Dark Sky Portal");
        this.add("biome.artilian.third_realm", "Dark Sky");
        this.addBlock(ArtilianBlocks.STORM_TURF, "Dead Turf");
        this.addBlock(ArtilianBlocks.STORM_TURF_SLAB, "Dead Turf Slab");
        this.addBlock(ArtilianBlocks.THUNDERSTONE, "Thunderstone");
        this.addBlock(ArtilianBlocks.THUNDERSTONE_STAIRS, "Thunderstone Stairs");
        this.addBlock(ArtilianBlocks.THUNDERSTONE_SLAB, "Thunderstone Slab");
        this.addBlock(ArtilianBlocks.THUNDERSTONE_WALL, "Thunderstone Wall");
        this.addBlock(ArtilianBlocks.CHARGED_THUNDERSTONE, "Charged Thunderstone");
        this.addBlock(ArtilianBlocks.CHARGED_THUNDERSTONE_WALL, "Charged Thunderstone Wall");
        this.addBlock(ArtilianBlocks.THUNDERCLOUD, "Thundercloud");
        this.addBlock(ArtilianBlocks.STORMGLASS, "Haunted Glass");
        this.addBlock(ArtilianBlocks.STORMGLASS_PANE, "Haunted Glass Pane");
        this.addBlock(ArtilianBlocks.BOLTWOOD_LOG, "Dead Log");
        this.addBlock(ArtilianBlocks.BOLTWOOD_LOG_FACE, "Screaming Log");
        this.addBlock(ArtilianBlocks.BOLTWOOD_PLANKS, "Rotten Planks");
        this.addBlock(ArtilianBlocks.BOLTWOOD_STAIRS, "Rotten Plank Stairs");
        this.addBlock(ArtilianBlocks.BOLTWOOD_SLAB, "Rotten Plank Slab");
        this.addBlock(ArtilianBlocks.BOLTWOOD_FENCE, "Dead Log Fence");
        this.addBlock(ArtilianBlocks.BOLTWOOD_LEAVES, "Tattered Leaves");
        this.addBlock(ArtilianBlocks.BOLTWOOD_RAGS, "Hanging Rags");
        this.addBlock(ArtilianBlocks.BOLTWOOD_SAPLING, "Dead Sapling");
        this.addBlock(ArtilianBlocks.STORM_LANTERN, "Watcher Lantern");
        this.addBlock(ArtilianBlocks.GRAVESTONE, "Gravestone");
        this.addBlock(ArtilianBlocks.BONE_BLOOM, "Bone Bloom");
        this.addBlock(ArtilianBlocks.RAIN_REED, "Rain Reed");
        this.addBlock(ArtilianBlocks.BLACK_POOL, "Black Pool");
        this.add("commands.artilian.redrain.started", "The sky turns red...");
        this.add("commands.artilian.redrain.nobody", "Nobody is in the Dark Sky to see it");
        this.add("artilian.configuration.title", "Adventures in Artilian");
        this.add("artilian.configuration.section.artilian.client.toml", "Just for me");
        this.add("artilian.configuration.section.artilian.client.toml.title", "Just for me");
        this.add("artilian.configuration.section.artilian.common.toml", "The whole world");
        this.add("artilian.configuration.section.artilian.common.toml.title", "The whole world");
        this.add("artilian.configuration.darkSky", "Dark Sky");
        this.add("artilian.configuration.showDarkSkyScares", "Show the scary parts");
        this.add("artilian.configuration.showDarkSkyScares.tooltip", "Off hides the face in the clouds, the red rain and the blood pools. It only changes your own screen.");
        this.add("artilian.configuration.tnt", "Custom TNT");
        this.add("artilian.configuration.allowDestructiveCustomTnt", "Custom TNT breaks blocks");
        this.add("artilian.configuration.locator", "Player Locator");
        this.add("artilian.configuration.enablePlayerLocator", "Show the Player Locator bar");
        this.add("artilian.configuration.hideSneakingPlayersOnLocator", "Hide sneaking players");
        this.add("artilian.configuration.mech", "Mechs");
        this.add("artilian.configuration.allowMechTerrainMining", "Mech drills break blocks");
        this.add("tooltip.artilian.twin_star_core.portal", "Right-click a Gaze Stone and Primal Basalt portal frame to open the Dark Sky!");

        // Phase 5 Stage 2: Mega-Jungle Worldgen
        this.add("biome.artilian.amber_volcanic_grove", "Amber Volcanic Grove");
        this.addBlock(ArtilianBlocks.JUNGLE_TURF, "Jungle Turf");
        this.addBlock(ArtilianBlocks.PRIMAL_BASALT, "Primal Basalt");
        this.addBlock(ArtilianBlocks.PRIMAL_BASALT_STAIRS, "Primal Basalt Stairs");
        this.addBlock(ArtilianBlocks.PRIMAL_BASALT_SLAB, "Primal Basalt Slab");
        this.addBlock(ArtilianBlocks.PRIMAL_BASALT_WALL, "Primal Basalt Wall");
        this.addBlock(ArtilianBlocks.AMBER_MOSS, "Amber Moss");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_LOG, "Dragonwood Log");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_PLANKS, "Dragonwood Planks");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_STAIRS, "Dragonwood Stairs");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_SLAB, "Dragonwood Slab");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_LEAVES, "Dragonwood Leaves");
        this.addBlock(ArtilianBlocks.DRAGONWOOD_SAPLING, "Dragonwood Sapling");

        // Phase 5 Stage 4–5: Dragon Species
        this.addEntityType(ArtilianEntities.CANOPY_WYVERN, "Canopy Wyvern");
        this.addItem(ArtilianItems.CANOPY_WYVERN_SPAWN_EGG, "Canopy Wyvern Spawn Egg");
        this.addEntityType(ArtilianEntities.AMBER_WYVERN, "Amber Wyvern");
        this.addItem(ArtilianItems.AMBER_WYVERN_SPAWN_EGG, "Amber Wyvern Spawn Egg");
        this.addEntityType(ArtilianEntities.STORM_GLIDEWING, "Storm Glidewing");
        this.addItem(ArtilianItems.STORM_GLIDEWING_SPAWN_EGG, "Storm Glidewing Spawn Egg");
        this.addItem(ArtilianItems.DRAGON_SCALE, "Dragon Scale");

        // Phase 5 Stage 6: Hatchable Pet Dragons
        this.addBlock(ArtilianBlocks.CANOPY_WYVERN_EGG, "Canopy Wyvern Egg");
        this.addBlock(ArtilianBlocks.AMBER_WYVERN_EGG, "Amber Wyvern Egg");
        this.addBlock(ArtilianBlocks.STORM_GLIDEWING_EGG, "Storm Glidewing Egg");
        this.addEntityType(ArtilianEntities.CANOPY_DRAGONLING, "Canopy Dragonling");
        this.addEntityType(ArtilianEntities.AMBER_DRAGONLING, "Amber Dragonling");
        this.addEntityType(ArtilianEntities.STORM_DRAGONLING, "Storm Dragonling");
        this.addItem(ArtilianItems.CANOPY_DRAGONLING_SPAWN_EGG, "Canopy Dragonling Spawn Egg");
        this.addItem(ArtilianItems.AMBER_DRAGONLING_SPAWN_EGG, "Amber Dragonling Spawn Egg");
        this.addItem(ArtilianItems.STORM_DRAGONLING_SPAWN_EGG, "Storm Dragonling Spawn Egg");
        this.add("message.artilian.dragon_egg.hatched", "Your %s hatched! Use a Capture Crystal to bond with it!");

        // Phase 5 Stage 8: Embercrown Sovereign
        this.addEntityType(ArtilianEntities.EMBERCROWN_SOVEREIGN, "Embercrown Sovereign");
        this.addItem(ArtilianItems.EMBERCROWN_SOVEREIGN_SPAWN_EGG, "Embercrown Sovereign Spawn Egg");
        this.addItem(ArtilianItems.PRIMAL_DRAGON_CREST, "Primal Dragon Crest");
        this.add("item.artilian.primal_dragon_crest.tooltip", "Use on a Boss Altar to summon Embercrown Sovereign!");
        this.addItem(ArtilianItems.SOVEREIGNS_EMBER_HEART, "Sovereign's Ember Heart");
        this.add("item.artilian.sovereigns_ember_heart.tooltip", "Boss Trophy — Heart of the Embercrown Sovereign!");
        this.add("message.artilian.embercrown_sovereign.primal_fury", "Embercrown Sovereign unleashes Primal Fury!");

        // Phase 5 Stage 9 & Phase 6 Stage 1E: Twin-Star Endgame Rewards & Abilities
        this.addItem(ArtilianItems.TWIN_STAR_CORE, "Twin-Star Core");
        this.add("item.artilian.twin_star_core.tooltip", "Unites the Eye Realm and Dragon Jungle in twin-star harmony!");
        this.addItem(ArtilianItems.TWIN_STAR_BLADE, "Twin-Star Blade");
        this.add("item.artilian.twin_star_blade.tooltip", "Right-Click (35 Mana): Eclipse Blink-Strike — teleports behind foe & heals allies!");
        this.addItem(ArtilianItems.TWIN_STAR_STAFF, "Twin-Star Harmony Staff");
        this.add("item.artilian.twin_star_staff.tooltip", "50 Mana — Heals allies & pets while blasting nearby foes!");
        this.add("item.artilian.twin_star_staff.sanctuary_tooltip", "Shift + Right-Click (40 Mana): Twin-Star Sanctuary — cleanses & shields allies!");
        this.addItem(ArtilianItems.TWIN_STAR_PICKAXE, "Twin-Star Pickaxe");
        this.add("item.artilian.twin_star_pickaxe.tooltip", "Astral Sight + Shift + Right-Click (30 Mana): Astral Phase warps drops into Chester!");
        this.addItem(ArtilianItems.TWIN_STAR_AXE, "Twin-Star Axe");
        this.add("item.artilian.twin_star_axe.tooltip", "Right-Click (35 Mana): Twin-Realm Orbit — 2 auto-zapping sparks for 8s!");
        this.addItem(ArtilianItems.TWIN_STAR_SHOVEL, "Twin-Star Shovel");
        this.add("item.artilian.twin_star_shovel.tooltip", "Starlight Glide + Shift + Right-Click (25 Mana): 5s Star-Glide hover!");
        this.addItem(ArtilianItems.TWIN_STAR_HOE, "Twin-Star Hoe");
        this.add("item.artilian.twin_star_hoe.tooltip", "Right-Click (25 Mana): Pet Rally | Shift+Click Crop (30 Mana): 11x11 Genesis!");
        this.addItem(ArtilianItems.TWIN_STAR_HELMET, "Twin-Star Helmet");
        this.addItem(ArtilianItems.TWIN_STAR_CHESTPLATE, "Twin-Star Chestplate");
        this.addItem(ArtilianItems.TWIN_STAR_LEGGINGS, "Twin-Star Leggings");
        this.addItem(ArtilianItems.TWIN_STAR_BOOTS, "Twin-Star Boots");
        this.add("item.artilian.twin_star_armor.tooltip", "Full Set — Grants Fire Resistance, Strength, Night Vision & Regeneration!");

        // Phase 6 Stage 3: Pet Signature Abilities, Stances & Elemental Synergies
        this.addItem(ArtilianItems.PET_WHISTLE, "Pet Command Whistle");
        this.add("item.artilian.pet_whistle.tooltip", "Click Pet: Cycle Stance | Air: Rally | Shift+Air: All Stances!");
        this.add("stance.artilian.guard", "Guard");
        this.add("stance.artilian.aggressive", "Aggressive");
        this.add("stance.artilian.passive", "Passive");
        this.add("stance.artilian.hold", "Hold");
        this.add("message.artilian.pet_whistle.stance_single", "%s stance: %s");
        this.add("message.artilian.pet_whistle.stance_all", "All %s nearby pets set to: %s");
        this.add("message.artilian.pet_whistle.rallied", "Rallied %s pets!");
        this.add("message.artilian.pet_whistle.none_nearby", "No tamed pets nearby to command!");
        this.add("synergy.artilian.steam_surge", "Steam Surge");
        this.add("synergy.artilian.superconductor", "Superconductor");
        this.add("synergy.artilian.bloom_tide", "Bloom Tide");
        this.add("synergy.artilian.eclipse_harmony", "Eclipse Harmony");
        this.add("synergy.artilian.prismatic_storm", "Prismatic Storm");
        this.add("synergy.artilian.solar_bastion", "Solar Bastion");

        // Phase 7 Stage 1: Artilian Field Guide
        this.addItem(ArtilianItems.FIELD_GUIDE, "Artilian Field Guide");
        this.add("item.artilian.field_guide.tooltip", "Right-Click to read about biomes, pets, bosses & gear!");
        this.add("gui.artilian.field_guide.title", "Artilian Field Guide");
        this.add("gui.artilian.field_guide.prev", "< Prev");
        this.add("gui.artilian.field_guide.next", "Next >");
        this.add("gui.artilian.field_guide.done", "Done");
        this.add("gui.artilian.field_guide.page_counter", "Page %s / %s");
        this.add("gui.artilian.field_guide.tip_prefix", "Tip: ");

        this.add("guide.artilian.chapter.welcome", "Welcome");
        this.add("guide.artilian.chapter.gear", "Gear & Ores");
        this.add("guide.artilian.chapter.magic", "Magic & TNT");
        this.add("guide.artilian.chapter.biomes", "Biomes");
        this.add("guide.artilian.chapter.pets", "Pets");
        this.add("guide.artilian.chapter.bosses", "Bosses");
        this.add("guide.artilian.chapter.eye_realm", "Eye Realm");
        this.add("guide.artilian.chapter.dragon_jungle", "Dragon Jungle");

        // Chapter 1: Welcome
        this.add("guide.artilian.page.meet_chester.title", "Meet Chester!");
        this.add("guide.artilian.page.meet_chester.summary", "Chester is your loyal living chest friend who keeps your loot safe.");
        this.add("guide.artilian.page.meet_chester.b1", "Right-Click Chester to open your private 27-slot bag.");
        this.add("guide.artilian.page.meet_chester.b2", "Shift + Right-Click Chester to make him sleep like a chest.");
        this.add("guide.artilian.page.meet_chester.b3", "Blow your Chester Whistle anytime to call him back.");
        this.add("guide.artilian.page.meet_chester.tip", "Chester's items stay safe with you even if you respawn!");

        this.add("guide.artilian.page.kid_safe_rules.title", "Kid-Safe Co-op Rules");
        this.add("guide.artilian.page.kid_safe_rules.summary", "Artilian is built for fun family co-op without losing gear or builds.");
        this.add("guide.artilian.page.kid_safe_rules.b1", "Custom TNTs never break your house by default.");
        this.add("guide.artilian.page.kid_safe_rules.b2", "Tamed pets faint instead of dying and heal inside their Crystal.");
        this.add("guide.artilian.page.kid_safe_rules.b3", "Hero skills and pet attacks never hurt players or villagers.");
        this.add("guide.artilian.page.kid_safe_rules.tip", "Craft a spare Field Guide anytime with 1 Book + 1 Gold Nugget.");

        // Chapter 2: Gear & Ores
        this.add("guide.artilian.page.ores_and_tiers.title", "Ores & Gear Tiers");
        this.add("guide.artilian.page.ores_and_tiers.summary", "Mine glowing ores underground to climb 5 Artilian gear tiers.");
        this.add("guide.artilian.page.ores_and_tiers.b1", "Sunsteel Ore (Stone pick) shines orange-gold in caves.");
        this.add("guide.artilian.page.ores_and_tiers.b2", "Starlight Crystal Ore (Iron pick) glows deep underground.");
        this.add("guide.artilian.page.ores_and_tiers.b3", "Bosses open Prismatic gear and two realms: Watcherglass in one, Dragonscale in the other!");
        this.add("guide.artilian.page.ores_and_tiers.tip", "Carry Starlight Blocks for bright, kid-friendly cave lighting.");

        this.add("guide.artilian.page.weapon_tool_skills.title", "Weapon & Tool Skills");
        this.add("guide.artilian.page.weapon_tool_skills.summary", "Every sword, pickaxe, axe, shovel, and hoe has a special ability.");
        this.add("guide.artilian.page.weapon_tool_skills.b1", "Right-Click weapons for Solar Guard, Starstep Dash, or Boomerang!");
        this.add("guide.artilian.page.weapon_tool_skills.b2", "Shift + Right-Click tools for Sun-Bridges, Sonar, or Vein-Mine.");
        this.add("guide.artilian.page.weapon_tool_skills.b3", "Twin-Star Pickaxe warps mined ores straight into Chester!");
        this.add("guide.artilian.page.weapon_tool_skills.tip", "Hover any Artilian tool in your bag to read its exact Mana skill.");

        this.add("guide.artilian.page.armor_set_bonuses.title", "Armor Set Bonuses");
        this.add("guide.artilian.page.armor_set_bonuses.summary", "Wear 2 or 4 matching armor pieces to unlock glowing set powers.");
        this.add("guide.artilian.page.armor_set_bonuses.b1", "2 Pieces: Walking Sun, Comet Jump, Rainbow Trail, or Dragon Glide.");
        this.add("guide.artilian.page.armor_set_bonuses.b2", "4 Pieces: Solar Nova, Meteor Slam, Orbiting Prisms, or Vortex!");
        this.add("guide.artilian.page.armor_set_bonuses.b3", "Full Twin-Star Armor cuts Mana costs by 25% and heals allies.");
        this.add("guide.artilian.page.armor_set_bonuses.tip", "Watch the badge above your Mana bar to check your 2/4 or 4/4 set.");

        // Chapter 3: Magic & TNT
        this.add("guide.artilian.page.mana_and_wands.title", "Mana, Wands & Staves");
        this.add("guide.artilian.page.mana_and_wands.summary", "Cast spells using your auto-refilling Mana bar above the hotbar.");
        this.add("guide.artilian.page.mana_and_wands.b1", "Mana refills from empty to full in about 11 seconds.");
        this.add("guide.artilian.page.mana_and_wands.b2", "Spark Wand zaps foes; Heart-Bloom Staff heals players and pets.");
        this.add("guide.artilian.page.mana_and_wands.b3", "Zephyr Dash launches you forward; boss staves unleash meteors!");
        this.add("guide.artilian.page.mana_and_wands.tip", "Zapkin pets can even recharge your Mana during battle!");

        this.add("guide.artilian.page.safe_tnts.title", "Playful Safe TNTs");
        this.add("guide.artilian.page.safe_tnts.summary", "Light colorful TNTs for parties, big jumps, and safe cave fun.");
        this.add("guide.artilian.page.safe_tnts.b1", "Every TNT plays a bright ring and rising chime before popping.");
        this.add("guide.artilian.page.safe_tnts.b2", "Party, Bounce, and Frost Nova TNTs never break solid blocks.");
        this.add("guide.artilian.page.safe_tnts.b3", "Starlight Gravity and Brimstone Meteor TNTs help in boss fights.");
        this.add("guide.artilian.page.safe_tnts.tip", "Use Bounce TNT with Feather Falling or Starlight Armor for sky hops!");

        // Chapter 4: Biomes
        this.add("guide.artilian.page.overworld_biomes.title", "Overworld Biomes");
        this.add("guide.artilian.page.overworld_biomes.summary", "Explore 3 custom Overworld biomes packed with new trees and pets.");
        this.add("guide.artilian.page.overworld_biomes.b1", "Crystal Canopy Woods & Emberbloom Meadows glow with colorful blooms.");
        this.add("guide.artilian.page.overworld_biomes.b2", "Starlight Highlands hosts snowy, starry, and electric pets.");
        this.add("guide.artilian.page.overworld_biomes.b3", "Collect logs, flowers, and glowing turf to decorate your base.");
        this.add("guide.artilian.page.overworld_biomes.tip", "Each Artilian biome is home to its own wild pet species!");

        this.add("guide.artilian.page.shrines_and_ruins.title", "Shrines & Ruins");
        this.add("guide.artilian.page.shrines_and_ruins.summary", "Discover ancient structures guarded by Sentinel, Raider, and Stalker foes.");
        this.add("guide.artilian.page.shrines_and_ruins.b1", "Crystal Grove Shrines, Emberbloom Outposts & Starlight Watchtowers hold loot.");
        this.add("guide.artilian.page.shrines_and_ruins.b2", "Use a boss item on a Boss Altar to start a fight, as often as you like.");
        this.add("guide.artilian.page.shrines_and_ruins.b3", "Find altars in Crystal Canopy Woods & Emberbloom Meadows, or craft one.");
        this.add("guide.artilian.page.shrines_and_ruins.tip", "Bring Heart-Bloom Staff and a pet friend before raiding a ruin.");

        // Chapter 5: Pets
        this.add("guide.artilian.page.capture_and_treats.title", "Befriending & Capture");
        this.add("guide.artilian.page.capture_and_treats.summary", "Feed wild Artilian creatures Biome Treats, then catch them in a Crystal!");
        this.add("guide.artilian.page.capture_and_treats.b1", "Feed a Biome Treat until hearts appear and the pet is befriended.");
        this.add("guide.artilian.page.capture_and_treats.b2", "Right-Click with a Capture Crystal to store and carry your pet.");
        this.add("guide.artilian.page.capture_and_treats.b3", "Recall fainted pets into their Crystal to heal them back to full.");
        this.add("guide.artilian.page.capture_and_treats.tip", "Shift + Right-Click a tamed pet to make it sit and stay safe.");

        this.add("guide.artilian.page.pet_whistle_stances.title", "Pet Whistle & Stances");
        this.add("guide.artilian.page.pet_whistle_stances.summary", "Command your whole pet team with the Pet Command Whistle.");
        this.add("guide.artilian.page.pet_whistle_stances.b1", "Click a pet with the whistle to cycle Guard, Aggressive, Passive, Hold.");
        this.add("guide.artilian.page.pet_whistle_stances.b2", "Right-Click in the air to rally and heal all nearby pets.");
        this.add("guide.artilian.page.pet_whistle_stances.b3", "Shift + Right-Click in air to switch every nearby pet's stance.");
        this.add("guide.artilian.page.pet_whistle_stances.tip", "Switch pets to Passive when building so they stay relaxed.");

        this.add("guide.artilian.page.pet_synergies.title", "Skills & Team Synergies");
        this.add("guide.artilian.page.pet_synergies.summary", "Every pet has a signature attack, and pets team up for elemental combos!");
        this.add("guide.artilian.page.pet_synergies.b1", "Pair 2+ pets of matching elements within 16 blocks for bonus buffs.");
        this.add("guide.artilian.page.pet_synergies.b2", "Fire + Water triggers Steam Surge; Electric + Ice triggers Superconductor.");
        this.add("guide.artilian.page.pet_synergies.b3", "Prismling counts as a wildcard element to complete any team combo!");
        this.add("guide.artilian.page.pet_synergies.tip", "Bring 2 different elemental pets in co-op for constant team buffs.");

        this.add("guide.artilian.page.pet_leveling_evolution.title", "Pet Leveling & Evolution");
        this.add("guide.artilian.page.pet_leveling_evolution.summary", "Train your pets from Level 1 to 20 and evolve them into mighty forms!");
        this.add("guide.artilian.page.pet_leveling_evolution.b1", "Pets gain XP from battles and Biome Treats, plus Friendship from treats and petting.");
        this.add("guide.artilian.page.pet_leveling_evolution.b2", "At Level 10+ and Devoted bond (50+), use an Evolution Stone to evolve!");
        this.add("guide.artilian.page.pet_leveling_evolution.b3", "Blinky, Shadow Wisp and Fangwing also need 2 Watcherglass. Ember Drake and Cinder Crag need 2 Dragon Scales.");
        this.add("guide.artilian.page.pet_leveling_evolution.tip", "Craft Evolution Shards into an Evolution Stone with a Starlight Crystal.");

        this.add("guide.artilian.page.pet_battle_arena.title", "Pet Battle Arena");
        this.add("guide.artilian.page.pet_battle_arena.summary", "Challenge your co-op friends to safe, friendly pet sparring matches!");
        this.add("guide.artilian.page.pet_battle_arena.b1", "Place a Pet Battle Arena and have two players Right-Click to enter their pets.");
        this.add("guide.artilian.page.pet_battle_arena.b2", "Sparring never faints pets or triggers crystal cooldowns—both heal to full HP!");
        this.add("guide.artilian.page.pet_battle_arena.b3", "Both pets earn bonus XP and Friendship after every friendly duel.");
        this.add("guide.artilian.page.pet_battle_arena.tip", "Shift + Right-Click the Arena anytime to cancel a match and heal both pets.");

        // Chapter 6: Bosses
        this.add("guide.artilian.page.crystal_colossus.title", "Crystal Colossus");
        this.add("guide.artilian.page.crystal_colossus.summary", "A towering stone-and-prism guardian summoned with a Colossus Heart.");
        this.add("guide.artilian.page.crystal_colossus.b1", "Craft a Colossus Heart and use it on a Boss Altar.");
        this.add("guide.artilian.page.crystal_colossus.b2", "Watch the red ground telegraph rings before its shockwave slams.");
        this.add("guide.artilian.page.crystal_colossus.b3", "Drops Prism Cores for the Gazing Eye and Tier 3 Prismatic gear.");
        this.add("guide.artilian.page.crystal_colossus.tip", "Dash sideways with Zephyr Dash or Starstep Dash when the ring glows.");

        this.add("guide.artilian.page.captain_brimstone.title", "Captain Brimstone");
        this.add("guide.artilian.page.captain_brimstone.summary", "A fiery pirate boss who rains ember volleys on his Brimstone Bastion.");
        this.add("guide.artilian.page.captain_brimstone.b1", "Craft a Brimstone Compass and use it on a Boss Altar.");
        this.add("guide.artilian.page.captain_brimstone.b2", "Fire Resistance from Prismatic Armor or potions helps a ton!");
        this.add("guide.artilian.page.captain_brimstone.b3", "Drops Brimstone Doubloons, which open the way to the Dragon Jungle.");
        this.add("guide.artilian.page.captain_brimstone.tip", "Combine Prism Cores + Brimstone Doubloons for full Tier 3 gear.");

        // Chapter 7: Eye Realm
        this.add("guide.artilian.page.eye_portal_blinky.title", "The Eye Realm & Blinky");
        this.add("guide.artilian.page.eye_portal_blinky.summary", "Alex's twilight dimension of floating ocular islands and glowing eyes.");
        this.add("guide.artilian.page.eye_portal_blinky.b1", "A Prism Core makes a Gazing Eye, which lights a 4x5 Starlight Slate frame.");
        this.add("guide.artilian.page.eye_portal_blinky.b2", "Watch out for Peepers, Oculus Slimes, and Lens Guardians.");
        this.add("guide.artilian.page.eye_portal_blinky.b3", "Befriend Blinky, a floating friendly eye pet with a gaze beam!");
        this.add("guide.artilian.page.eye_portal_blinky.tip", "Bring your Gazing Eye and some Biome Treats on your first trip.");

        this.add("guide.artilian.page.watcherglass.title", "Watcherglass");
        this.add("guide.artilian.page.watcherglass.summary", "Everything in the Eye Realm watches you. This is how you watch back.");
        this.add("guide.artilian.page.watcherglass.b1", "Watcherglass Ore is full of eyes. They shut when you look, and open when you look away!");
        this.add("guide.artilian.page.watcherglass.b2", "Mine it with a Diamond Pickaxe or better. Lens Guardians and the Great All-Seer drop Watcherglass too.");
        this.add("guide.artilian.page.watcherglass.b3", "While you are Unseen, monsters forget you. Your next hit is stronger, but gives you away.");
        this.add("guide.artilian.page.watcherglass.tip", "Wear 2 pieces and the eyes stop hiding from you. Bosses always see you.");

        this.add("guide.artilian.page.great_all_seer.title", "The Great All-Seer");
        this.add("guide.artilian.page.great_all_seer.summary", "Master of the Eye Realm, summoned with an Ocular Key.");
        this.add("guide.artilian.page.great_all_seer.b1", "Craft an Ocular Key with Gaze Stone. Use it on the Boss Altar in a Gazing Sanctum.");
        this.add("guide.artilian.page.great_all_seer.b2", "Dodge its sweeping twilight beams using cover and dashes.");
        this.add("guide.artilian.page.great_all_seer.b3", "Drops the All-Seer's Lens, half of the mythic Twin-Star Core!");
        this.add("guide.artilian.page.great_all_seer.tip", "Keep All-Seer's Lens safe in Chester until you beat Dragon Jungle.");

        // Chapter 8: Dragon Jungle
        this.add("guide.artilian.page.dragon_portal_hatchlings.title", "Dragon Jungle & Hatchlings");
        this.add("guide.artilian.page.dragon_portal_hatchlings.summary", "Steve's giant jungle dimension of towering wyverns and dragon eggs.");
        this.add("guide.artilian.page.dragon_portal_hatchlings.b1", "Throw a Brimstone Doubloon into a lit Nether Portal to open the way.");
        this.add("guide.artilian.page.dragon_portal_hatchlings.b2", "Wild dragons drop Dragon Scales for gear, and sometimes an egg.");
        this.add("guide.artilian.page.dragon_portal_hatchlings.b3", "Place eggs on moss to hatch dragonlings that fight beside you!");
        this.add("guide.artilian.page.dragon_portal_hatchlings.tip", "Dragonscale Armor gives dragon wings for safe gliding in the canopy.");

        this.add("guide.artilian.page.embercrown_twin_star.title", "Embercrown & Twin-Star");
        this.add("guide.artilian.page.embercrown_twin_star.summary", "Defeat the Embercrown Sovereign to forge the ultimate Twin-Star set!");
        this.add("guide.artilian.page.embercrown_twin_star.b1", "Find the stone dragon in the Dragon Jungle. Use a Primal Dragon Crest on its Boss Altar.");
        this.add("guide.artilian.page.embercrown_twin_star.b2", "Combine Sovereign's Ember Heart + All-Seer's Lens into Twin-Star Core.");
        this.add("guide.artilian.page.embercrown_twin_star.b3", "Craft Twin-Star Blade, Staff, Tools, and Armor for co-op mastery!");
        this.add("guide.artilian.page.embercrown_twin_star.tip", "Twin-Star Harmony links Alex & Steve's teams for the grand finale!");
        this.add("guide.artilian.page.dark_sky.title", "Dark Sky");
        this.add("guide.artilian.page.dark_sky.summary", "A storm that never ends, over black peaks and dead trees.");
        this.add("guide.artilian.page.dark_sky.b1", "Look for the Hollow House and the Graveyard. Both hide a chest.");
        this.add("guide.artilian.page.dark_sky.b2", "Sometimes the rain turns red and the black pools look like blood.");
        this.add("guide.artilian.page.dark_sky.b3", "Pools and lightning are only spooky. They never hurt you or your builds.");
        this.add("guide.artilian.page.dark_sky.tip", "Too scary? Open Mods, Artilian, Config and turn off the scary parts.");
        this.add("guide.artilian.page.third_realm_portal.title", "The Dark Sky Portal");
        this.add("guide.artilian.page.third_realm_portal.summary", "Join a stone from each realm to open the way to a brand-new world.");
        this.add("guide.artilian.page.third_realm_portal.b1", "Bring Gaze Stone from the Eye Realm and Primal Basalt from the Jungle.");
        this.add("guide.artilian.page.third_realm_portal.b2", "Build a 4x5 portal frame from the two stones, in any mix.");
        this.add("guide.artilian.page.third_realm_portal.b3", "Right-click inside the frame with a Twin-Star Core. You keep the Core!");
        this.add("guide.artilian.page.third_realm_portal.tip", "Bring a friend. It is always storming on the other side.");

        this.add("guide.artilian.page.rideable_dragon_mounts.title", "Rideable Dragon Mounts");
        this.add("guide.artilian.page.rideable_dragon_mounts.summary", "Grow hatched dragonlings into giant flying mounts you can ride together!");
        this.add("guide.artilian.page.rideable_dragon_mounts.b1", "Raise a Canopy, Amber, or Storm Dragonling to Level 8+ and Bonded (40+).");
        this.add("guide.artilian.page.rideable_dragon_mounts.b2", "Right-Click with a Dragon Saddle to grow it into a saddled adult dragon.");
        this.add("guide.artilian.page.rideable_dragon_mounts.b3", "Press Space to climb, C to descend, and Shift to dismount with safe Slow Falling.");
        this.add("guide.artilian.page.rideable_dragon_mounts.tip", "Storm flies fastest, Amber grants Fire Resistance, and Canopy glides smoothly!");

        // Phase 7 Stage 2: Co-op Player Locator Bar
        this.add("hud.artilian.locator.distance_m", "%sm");
        this.add("hud.artilian.locator.distance_km", "%skm");
        this.add("hud.artilian.locator.dim.overworld", "Overworld");
        this.add("hud.artilian.locator.dim.the_nether", "Nether");
        this.add("hud.artilian.locator.dim.the_end", "The End");
        this.add("hud.artilian.locator.dim.eye_realm", "Eye Realm");
        this.add("hud.artilian.locator.dim.dragon_jungle", "Dragon Jungle");
        this.add("hud.artilian.locator.dim.third_realm", "Dark Sky");

        // Phase 7 Stage 3: Advancement Tree & Field Guide Progression Tracker
        this.add("gui.artilian.field_guide.progress_tab", "Progress");
        this.add("gui.artilian.field_guide.guide_tab", "Guide");
        this.add("gui.artilian.progression.title", "Adventure Tracker");
        this.add("gui.artilian.progression.next_adventure", "Next Adventure");
        this.add("gui.artilian.progression.all_complete", "All Milestones Complete! You are Twin-Star Legends!");
        this.add("gui.artilian.progression.counter", "%s / %s");
        this.add("progression.artilian.category.starter", "Starter");
        this.add("progression.artilian.category.pets", "Pets");
        this.add("progression.artilian.category.bosses", "Bosses");
        this.add("progression.artilian.category.eye_realm", "Eye Realm");
        this.add("progression.artilian.category.dragon_jungle", "Dragon Jungle");
        this.add("progression.artilian.category.endgame", "Twin-Star");

        this.add("advancement.artilian.root.title", "Adventures in Artilian");
        this.add("advancement.artilian.root.description", "Open your Artilian Field Guide or summon Chester to begin!");
        this.add("progression.artilian.hint.root", "Join the world or craft a Field Guide with a Book + Gold Nugget.");

        this.add("advancement.artilian.sunsteel_forger.title", "Sunsteel Forger");
        this.add("advancement.artilian.sunsteel_forger.description", "Smelt your first golden Sunsteel Ingot.");
        this.add("progression.artilian.hint.sunsteel_forger", "Mine Sunsteel Ore underground and smelt it in a furnace.");

        this.add("advancement.artilian.starlight_seeker.title", "Starlight Seeker");
        this.add("advancement.artilian.starlight_seeker.description", "Mine a glowing Starlight Crystal from the deep caves.");
        this.add("progression.artilian.hint.starlight_seeker", "Mine deep below Y=24 with an Iron or Sunsteel Pickaxe.");

        this.add("advancement.artilian.first_wand.title", "First Wand");
        this.add("advancement.artilian.first_wand.description", "Craft a Spark Wand, Heart Bloom Staff, or Zephyr Dash Wand.");
        this.add("progression.artilian.hint.first_wand", "Craft a starter wand using Sunsteel or Starlight Crystals.");

        this.add("advancement.artilian.armor_set_hero.title", "Armor Set Hero");
        this.add("advancement.artilian.armor_set_hero.description", "Wear all 4 pieces of any Artilian armor set at once.");
        this.add("progression.artilian.hint.armor_set_hero", "Equip Helmet, Chestplate, Leggings, and Boots from the same tier.");

        this.add("advancement.artilian.artilian_explorer.title", "Artilian Explorer");
        this.add("advancement.artilian.artilian_explorer.description", "Discover Crystal Canopy Woods, Emberbloom Meadows, or Starlight Highlands.");
        this.add("progression.artilian.hint.artilian_explorer", "Explore the Overworld to find a glowing Artilian biome.");

        this.add("advancement.artilian.first_pet.title", "First Companion");
        this.add("advancement.artilian.first_pet.description", "Befriend and capture your first Artilian pet in a Capture Crystal.");
        this.add("progression.artilian.hint.first_pet", "Feed a Biome Treat to a wild pet, then use a Capture Crystal.");

        this.add("advancement.artilian.pet_commander.title", "Pet Commander");
        this.add("advancement.artilian.pet_commander.description", "Craft a Pet Command Whistle to rally and command your team.");
        this.add("progression.artilian.hint.pet_commander", "Craft a Pet Command Whistle and hold it in your inventory.");

        this.add("advancement.artilian.soulbound_buddy.title", "Soulbound Buddy");
        this.add("advancement.artilian.soulbound_buddy.description", "Raise a companion to Level 5 or 50 Friendship.");
        this.add("progression.artilian.hint.soulbound_buddy", "Feed Biome Treats, pet your buddy, or battle monsters together.");

        this.add("advancement.artilian.colossus_vanquisher.title", "Colossus Vanquisher");
        this.add("advancement.artilian.colossus_vanquisher.description", "Defeat the Crystal Colossus and claim its Prism Core.");
        this.add("progression.artilian.hint.colossus_vanquisher", "Use a Colossus Heart on a Boss Altar in Crystal Canopy Woods.");

        this.add("advancement.artilian.brimstone_breaker.title", "Brimstone Breaker");
        this.add("advancement.artilian.brimstone_breaker.description", "Defeat Captain Brimstone and claim a Brimstone Doubloon.");
        this.add("progression.artilian.hint.brimstone_breaker", "Use a Brimstone Compass at a Boss Altar in Emberbloom Meadows.");

        this.add("advancement.artilian.prismatic_champion.title", "Prismatic Champion");
        this.add("advancement.artilian.prismatic_champion.description", "Forge a piece of boss-tier Prismatic gear.");
        this.add("progression.artilian.hint.prismatic_champion", "Craft Prismatic weapons, tools, or armor with Prism Cores.");

        this.add("advancement.artilian.eye_realm_traveler.title", "Eye Realm Traveler");
        this.add("advancement.artilian.eye_realm_traveler.description", "Step through a Gazing Portal into Alex's Eye Realm.");
        this.add("progression.artilian.hint.eye_realm_traveler", "Make a Gazing Eye with a Prism Core and light a Starlight Slate frame.");

        this.add("advancement.artilian.blinky_friend.title", "Blinky's Buddy");
        this.add("advancement.artilian.blinky_friend.description", "Befriend and capture Blinky in the Eye Realm.");
        this.add("progression.artilian.hint.blinky_friend", "Offer Biome Treats to a friendly Blinky in the Eye Realm.");

        this.add("advancement.artilian.all_seer_defeated.title", "All-Seer Vanquished");
        this.add("advancement.artilian.all_seer_defeated.description", "Defeat the Great All-Seer and claim the All-Seer's Lens.");
        this.add("progression.artilian.hint.all_seer_defeated", "Craft an Ocular Key with Gaze Stone and use it on a Boss Altar in the Eye Realm.");

        this.add("advancement.artilian.dragon_jungle_traveler.title", "Dragon Jungle Explorer");
        this.add("advancement.artilian.dragon_jungle_traveler.description", "Step through a Primal Portal into Steve's Giant Dragon Jungle.");
        this.add("progression.artilian.hint.dragon_jungle_traveler", "Throw a Brimstone Doubloon into a lit Nether Portal.");

        this.add("advancement.artilian.dragon_hatcher.title", "Dragon Hatcher");
        this.add("advancement.artilian.dragon_hatcher.description", "Hatch a baby dragonling from a Dragon Egg.");
        this.add("progression.artilian.hint.dragon_hatcher", "Place a dragon egg on moss, or feed it Biome Treats to hatch faster.");

        this.add("advancement.artilian.watcherglass_smith.title", "Look Who's Watching");
        this.add("advancement.artilian.watcherglass_smith.description", "Craft a piece of Watcherglass gear.");
        this.add("progression.artilian.hint.watcherglass_smith", "Find Watcherglass Ore in the Eye Realm. Try looking away.");

        this.add("advancement.artilian.dragonscale_smith.title", "Dragonscale Smith");
        this.add("advancement.artilian.dragonscale_smith.description", "Craft a piece of Dragonscale gear.");
        this.add("progression.artilian.hint.dragonscale_smith", "Forge Dragonscale weapons or armor using Dragon Scales.");

        this.add("advancement.artilian.sovereign_slayer.title", "Sovereign Slayer");
        this.add("advancement.artilian.sovereign_slayer.description", "Defeat the Embercrown Sovereign and claim its Ember Heart.");
        this.add("progression.artilian.hint.sovereign_slayer", "Use a Primal Dragon Crest on the Boss Altar at the stone dragon in the Dragon Jungle.");

        this.add("advancement.artilian.twin_star_legend.title", "Twin-Star Legend");
        this.add("advancement.artilian.twin_star_legend.description", "Unite both realms by forging Twin-Star endgame gear!");
        this.add("progression.artilian.hint.twin_star_legend", "Combine All-Seer's Lens + Sovereign's Ember Heart into Twin-Star Core.");

        // Phase 7 Stage 4: Bestiary & Pet-Dex Discovery Log
        this.add("gui.artilian.field_guide.bestiary_tab", "Bestiary");
        this.add("gui.artilian.bestiary.title", "Bestiary & Pet-Dex");
        this.add("gui.artilian.bestiary.all", "All");
        this.add("gui.artilian.bestiary.counter", "%s/%s Seen • ★ %s");
        this.add("gui.artilian.bestiary.unknown", "???");
        this.add("gui.artilian.bestiary.undiscovered_hint", "Explore Artilian to spot this creature!");
        this.add("gui.artilian.bestiary.elements", "Elements:");
        this.add("gui.artilian.bestiary.all_types", "All Types (Adaptive)");
        this.add("gui.artilian.bestiary.strong_vs", "Strong vs:");
        this.add("gui.artilian.bestiary.weak_vs", "Weak vs:");
        this.add("gui.artilian.bestiary.none", "None");
        this.add("gui.artilian.bestiary.habitat", "Habitat:");
        this.add("gui.artilian.bestiary.taming", "Care:");
        this.add("gui.artilian.bestiary.taming_pet", "Feed Biome Treats to befriend, then catch with a Capture Crystal.");
        this.add("gui.artilian.bestiary.taming_dragonling", "Hatches from a Dragon Egg; catch with a Capture Crystal!");
        this.add("gui.artilian.bestiary.status.undiscovered", "Undiscovered");
        this.add("gui.artilian.bestiary.status.seen", "Discovered");
        this.add("gui.artilian.bestiary.status.mastered_pet", "★ Captured");
        this.add("gui.artilian.bestiary.status.mastered_enemy", "★ Defeated");
        this.add("gui.artilian.bestiary.back", "< Back");

        this.add("message.artilian.bestiary.discovered", "Bestiary Updated: Discovered %s!");
        this.add("message.artilian.bestiary.mastered", "Bestiary Mastered: %s ★");

        this.add("bestiary.artilian.category.pets", "Pets");
        this.add("bestiary.artilian.category.mobs", "Mobs");
        this.add("bestiary.artilian.category.dragons", "Dragons");
        this.add("bestiary.artilian.category.bosses", "Bosses");

        // Pets (20)
        this.add("bestiary.artilian.habitat.crystal_fox", "Crystal Canopy Woods");
        this.add("bestiary.artilian.tip.crystal_fox", "Playful prism fox that bursts with Prism Shard Nova.");
        this.add("bestiary.artilian.habitat.shadow_wisp", "Starlight Highlands (Night)");
        this.add("bestiary.artilian.tip.shadow_wisp", "Gentle giant wisp whose Umbral Siphon drains foe strength.");
        this.add("bestiary.artilian.habitat.cinder_crag", "Emberbloom Meadows near lava");
        this.add("bestiary.artilian.tip.cinder_crag", "Fireproof rock buddy that stomps foes with Magma Quake.");
        this.add("bestiary.artilian.habitat.zaphox", "Starlight Highlands");
        this.add("bestiary.artilian.tip.zaphox", "Speedy flying storm-fox that dashes with Chain Arc.");
        this.add("bestiary.artilian.habitat.galecorn", "Crystal Canopy Woods & Meadows");
        this.add("bestiary.artilian.tip.galecorn", "Breezy unicorn-fox that pushes threats back with Tailwind Gust.");
        this.add("bestiary.artilian.habitat.ember_drake", "Emberbloom Meadows");
        this.add("bestiary.artilian.tip.ember_drake", "Fireproof mini-drake breathing safe Cinder Breath cones.");
        this.add("bestiary.artilian.habitat.peepkin", "Starlight Highlands & Canopy");
        this.add("bestiary.artilian.tip.peepkin", "Curious star-eyed buddy that casts Starlit Blink-Hex.");
        this.add("bestiary.artilian.habitat.prismling", "Rare across all Artilian Overworld biomes");
        this.add("bestiary.artilian.tip.prismling", "Legendary rainbow pet that adapts to hit every weakness!");
        this.add("bestiary.artilian.habitat.flurrywing", "Starlight Highlands");
        this.add("bestiary.artilian.tip.flurrywing", "Four-winged snow-fairy snowman chilling foes with Frost Gale.");
        this.add("bestiary.artilian.habitat.sunbeam", "Rare in Emberbloom Meadows");
        this.add("bestiary.artilian.tip.sunbeam", "Legendary Sunsteel giant whose Solar Halo lights up dark caves.");
        this.add("bestiary.artilian.habitat.frogduck", "Crystal Canopy Woods near water");
        this.add("bestiary.artilian.tip.frogduck", "Teal frog with an orange duck pal that hops with Tidal Splash.");
        this.add("bestiary.artilian.habitat.zapkin", "Starlight Highlands");
        this.add("bestiary.artilian.tip.zapkin", "Sparky electric buddy whose Static Overcharge restores your Mana!");
        this.add("bestiary.artilian.habitat.fangwing", "Starlight Highlands & dark Overworld");
        this.add("bestiary.artilian.tip.fangwing", "Swooping purple bat friend with a swift Nightfang Lunge.");
        this.add("bestiary.artilian.habitat.viner", "Crystal Canopy Woods & rivers");
        this.add("bestiary.artilian.tip.viner", "Blossoming vine friend that snares threats with Tidal Vine.");
        this.add("bestiary.artilian.habitat.solarwing", "Emberbloom Meadows & sunlit skies");
        this.add("bestiary.artilian.tip.solarwing", "Copper-winged sunsteel bat bursting with a blinding Solar Screech.");
        this.add("bestiary.artilian.habitat.starlight_star_bright", "Starlight Highlands & Alex's Eye Realm");
        this.add("bestiary.artilian.tip.starlight_star_bright", "Three-eyed starry pal whose Sevenfold Gaze weakens foes.");
        this.add("bestiary.artilian.habitat.blinky", "Alex's Eye Realm");
        this.add("bestiary.artilian.tip.blinky", "Friendly floating eye pal firing harmless-to-allies Ocular Beams.");
        this.add("bestiary.artilian.habitat.canopy_dragonling", "Hatched from Canopy Dragon Eggs");
        this.add("bestiary.artilian.tip.canopy_dragonling", "Breathes emerald Verdant Breath; keep feeding to grow strong!");
        this.add("bestiary.artilian.habitat.amber_dragonling", "Hatched from Amber Dragon Eggs");
        this.add("bestiary.artilian.tip.amber_dragonling", "Fireproof hatchling bursting with Amber Flame!");
        this.add("bestiary.artilian.habitat.storm_dragonling", "Hatched from Storm Dragon Eggs");
        this.add("bestiary.artilian.tip.storm_dragonling", "Crackling sky hatchling that chains Tempest lightning.");

        // Mobs (6)
        this.add("bestiary.artilian.habitat.prism_sentinel", "Crystal Grove Shrines");
        this.add("bestiary.artilian.tip.prism_sentinel", "Armored shrine guardian; bring Earth or Fire pets!");
        this.add("bestiary.artilian.habitat.cinder_raider", "Emberbloom Outposts");
        this.add("bestiary.artilian.tip.cinder_raider", "Outpost brawler weak to Water and Nature attacks.");
        this.add("bestiary.artilian.habitat.astral_stalker", "Starlight Watchtowers");
        this.add("bestiary.artilian.tip.astral_stalker", "Swift tower guard weak to Crystal and Starlight pets.");
        this.add("bestiary.artilian.habitat.peeper", "Alex's Eye Realm");
        this.add("bestiary.artilian.tip.peeper", "Bouncy eyeball scout; Crystal pets deal super-effective hits.");
        this.add("bestiary.artilian.habitat.oculus_slime", "Alex's Eye Realm");
        this.add("bestiary.artilian.tip.oculus_slime", "Springy gel cube weak to Earth and Starlight.");
        this.add("bestiary.artilian.habitat.lens_guardian", "Eye Realm Sanctums");
        this.add("bestiary.artilian.tip.lens_guardian", "Tall sanctum sentinel weak to Crystal and Sunsteel.");

        // Wild Dragons (3)
        this.add("bestiary.artilian.habitat.canopy_wyvern", "Dragon Jungle Canopy");
        this.add("bestiary.artilian.tip.canopy_wyvern", "Drops Canopy Dragon Eggs when defeated in the jungle!");
        this.add("bestiary.artilian.habitat.amber_wyvern", "Amber Volcanic Grove");
        this.add("bestiary.artilian.tip.amber_wyvern", "Volcanic wyvern weak to Ice, Starlight, and Dragon.");
        this.add("bestiary.artilian.habitat.storm_glidewing", "Dragon Jungle Skies");
        this.add("bestiary.artilian.tip.storm_glidewing", "Swift sky-strider weak to Ice and Dragon attacks.");

        // Bosses (4)
        this.add("bestiary.artilian.habitat.crystal_colossus", "Boss Altar (Crystal Canopy)");
        this.add("bestiary.artilian.tip.crystal_colossus", "Watch its glowing ground rings and strike after its slam!");
        this.add("bestiary.artilian.habitat.captain_brimstone", "Boss Altar (Emberbloom Meadows)");
        this.add("bestiary.artilian.tip.captain_brimstone", "Water and Crystal pets shine against this magma pirate!");
        this.add("bestiary.artilian.habitat.great_all_seer", "Boss Altar (Eye Realm)");
        this.add("bestiary.artilian.tip.great_all_seer", "Dodge its sweeping laser telegraphs and use Crystal/Sunsteel!");
        this.add("bestiary.artilian.habitat.embercrown_sovereign", "Boss Altar (Dragon Jungle)");
        this.add("bestiary.artilian.tip.embercrown_sovereign", "Apex dragon ruler; bring Ice, Starlight, and co-op allies!");

        // Phase 7 Stage 5: Co-op Quest Board & Adventure Badge
        this.addBlock(ArtilianBlocks.QUEST_BOARD, "Co-op Quest Board");
        this.addItem(ArtilianItems.ADVENTURE_BADGE, "Adventure Badge");
        this.add("item.artilian.adventure_badge.tooltip", "Right-click for celebratory sparkles and a cheerful boost!");

        this.add("gui.artilian.field_guide.quests_tab", "Quests");
        this.add("gui.artilian.quest_board.title", "Co-op Quest Board");
        this.add("gui.artilian.quest_board.completed_count", "Completed: %s");
        this.add("gui.artilian.quest_board.claim", "Claim!");
        this.add("gui.artilian.quest_board.next", "Next");
        this.add("gui.artilian.quest_board.swap", "Swap");
        this.add("gui.artilian.quest_board.field_guide", "Field Guide");
        this.add("gui.artilian.quest_board.loading", "Loading co-op bounties...");
        this.add("gui.artilian.quest_board.category.gathering", "Gathering");
        this.add("gui.artilian.quest_board.category.pet_care", "Pet Care");
        this.add("gui.artilian.quest_board.category.combat", "Combat");
        this.add("gui.artilian.quest_board.category.exploration", "Explore");

        this.add("message.artilian.quest_board.completed", "Co-op Quest Complete: %s! Open the Quest Board to claim!");
        this.add("message.artilian.quest_board.claimed", "Claimed rewards for %s!");
        this.add("message.artilian.quest_board.refresh_cooldown", "Wait %ss before swapping another bounty!");

        this.add("quest.artilian.sunsteel_miner.title", "Sunsteel Diggers");
        this.add("quest.artilian.sunsteel_miner.desc", "Mine 6 Sunsteel Ore together");
        this.add("quest.artilian.starlight_seeker.title", "Starlight Seekers");
        this.add("quest.artilian.starlight_seeker.desc", "Mine 4 Starlight Crystal Ore together");
        this.add("quest.artilian.artilian_lumberjack.title", "Artilian Woodcutters");
        this.add("quest.artilian.artilian_lumberjack.desc", "Chop 12 Artilian biome logs together");
        this.add("quest.artilian.treat_time.title", "Treat Time!");
        this.add("quest.artilian.treat_time.desc", "Feed 4 Biome Treats to Artilian pets");
        this.add("quest.artilian.best_buddies.title", "Best Buddies");
        this.add("quest.artilian.best_buddies.desc", "Pet your tamed companions 3 times");
        this.add("quest.artilian.pet_rescue.title", "New Friend");
        this.add("quest.artilian.pet_rescue.desc", "Capture 1 Artilian pet in a Crystal");
        this.add("quest.artilian.night_watch.title", "Night Watch");
        this.add("quest.artilian.night_watch.desc", "Defeat 8 hostile monsters together");
        this.add("quest.artilian.realm_defender.title", "Realm Defenders");
        this.add("quest.artilian.realm_defender.desc", "Defeat 5 Artilian realm enemies");
        this.add("quest.artilian.boss_bounty.title", "Boss Busters");
        this.add("quest.artilian.boss_bounty.desc", "Defeat any Artilian Boss together");
        this.add("quest.artilian.eye_realm_scouts.title", "Eye Realm Scouts");
        this.add("quest.artilian.eye_realm_scouts.desc", "Visit Alex's Eye Realm dimension");
        this.add("quest.artilian.jungle_explorers.title", "Jungle Explorers");
        this.add("quest.artilian.jungle_explorers.desc", "Visit Steve's Dragon Jungle dimension");
        this.add("quest.artilian.lightning_collectors.title", "Lightning Collectors");
        this.add("quest.artilian.lightning_collectors.desc", "Mine 8 Charged Thunderstone in the Dark Sky");
        this.add("quest.artilian.dragon_caretaker.title", "Dragon Caretaker");
        this.add("quest.artilian.dragon_caretaker.desc", "Hatch a Dragon Egg or feed a Dragonling");

        // Phase 8 Stage 4: Pet Battle Arena & Friendly Sparring
        this.addBlock(ArtilianBlocks.PET_BATTLE_ARENA, "Pet Battle Arena");
        this.add("message.artilian.arena.disabled", "Pet Battle Arena sparring is currently disabled.");
        this.add("message.artilian.arena.spectator", "Spectators cannot enter the Pet Battle Arena.");
        this.add("message.artilian.arena.no_pet", "Bring a tamed pet near the Pet Battle Arena to enter!");
        this.add("message.artilian.arena.already_registered", "Your pet is already waiting in Corner A for a challenger!");
        this.add("message.artilian.arena.busy", "A friendly spar is already underway in this arena!");
        this.add("message.artilian.arena.corner_a_ready", "%s is ready in Corner A! Waiting for a challenger...");
        this.add("message.artilian.arena.countdown_start", "Friendly Spar starting: %s vs %s!");
        this.add("message.artilian.arena.start", "Spar Begin! %s vs %s — have fun!");
        this.add("message.artilian.arena.winner", "%s (%s) won the friendly spar! Both pets healed to full!");
        this.add("message.artilian.arena.cancelled", "Friendly spar ended safely — all pets healed to full!");
        this.add("message.artilian.arena.timeout", "Time's up! Friendly spar ended in a draw — all pets healed!");

        // Phase 9 Stage 3: Co-op Base Decor & Trophy Displays
        this.addBlock(ArtilianBlocks.TROPHY_PEDESTAL, "Trophy Pedestal");
        this.addBlock(ArtilianBlocks.PET_BED, "Pet Bed");
        this.addBlock(ArtilianBlocks.PET_PERCH, "Pet Perch");
        this.addBlock(ArtilianBlocks.DISPLAY_RACK, "Display Rack");
        this.addBlock(ArtilianBlocks.CRYSTAL_LANTERN, "Crystal Lantern");
        this.addBlock(ArtilianBlocks.EMBER_LANTERN, "Ember Lantern");
        this.addBlock(ArtilianBlocks.EYE_LANTERN, "Eye Lantern");
        this.addBlock(ArtilianBlocks.DRAGON_LANTERN, "Dragon Lantern");
        this.add("message.artilian.decor.disabled", "Base decor interactions are currently disabled.");
        this.add("message.artilian.decor.spectator", "Spectators cannot interact with base displays.");
        this.add("message.artilian.trophy_pedestal.only_trophies", "Place a Boss Trophy or Adventure Badge on the pedestal!");
        this.add("message.artilian.pet_rest.no_pet", "Bring one of your tamed pets nearby to rest here!");
        this.add("message.artilian.pet_rest.assigned", "%s is now resting peacefully!");
        this.add("message.artilian.pet_rest.released", "%s is ready to adventure again!");
        this.add("message.artilian.pet_rest.not_yours", "That resting pet belongs to another player!");
        this.add("message.artilian.display_rack.invalid_item", "Place a weapon, wand, tool, or armor piece on the rack!");

        // Phase 9 Stage 4: Custom Soundscape Subtitles & Field Guide Pages
        this.add("subtitle.artilian.spell.mana_crystal_chime", "Mana Crystal resonates");
        this.add("subtitle.artilian.spell.frost_blossom", "Frost Blossom blooms");
        this.add("subtitle.artilian.spell.bubble_bounce", "Bubble Bounce pops");
        this.add("subtitle.artilian.spell.starfall_lantern", "Starfall Lantern chimes");
        this.add("subtitle.artilian.spell.starlight_vortex", "Starlight Vortex swirls");
        this.add("subtitle.artilian.pet.capture", "Pet captured in crystal");
        this.add("subtitle.artilian.pet.evolve", "Pet evolves");
        this.add("subtitle.artilian.pet.spar_bell", "Arena spar bell rings");
        this.add("subtitle.artilian.boss.telegraph_bell", "Boss warning bell tolls");
        this.add("subtitle.artilian.boss.impact_boom", "Boss attack impacts");
        this.add("subtitle.artilian.chester.upgrade", "Chester upgraded");
        this.add("subtitle.artilian.decor.trophy_chime", "Trophy placed on pedestal");
        this.add("subtitle.artilian.storm.rain", "Rain falls");
        this.add("subtitle.artilian.storm.red_rain", "Something heavier falls");
        this.add("subtitle.artilian.storm.thunder", "Thunder rolls far away");
        this.add("subtitle.artilian.storm.creak", "Old boards creak");
        this.add("subtitle.artilian.storm.whisper", "Something whispers");
        this.add("subtitle.artilian.mech.step", "Mech stomps along");
        this.add("subtitle.artilian.mech.stomp", "Mech slams the ground");
        this.add("subtitle.artilian.mech.jet_ignite", "Hover Jets ignite");
        this.add("subtitle.artilian.mech.jet_hover", "Hover Jets hum");
        this.add("subtitle.artilian.mech.latch", "Mech part latches");
        this.add("subtitle.artilian.mech.power_down", "Mech folds away");

        this.add("guide.artilian.page.chester_upgrades.title", "Chester Upgrades & Hats");
        this.add("guide.artilian.page.chester_upgrades.summary",
                "Expand Chester from 27 to 54 slots, add an owner-only item magnet, and dress him up!");
        this.add("guide.artilian.page.chester_upgrades.b1",
                "Right-click Chester with a Chester Pouch Upgrade to unlock 54 storage slots.");
        this.add("guide.artilian.page.chester_upgrades.b2",
                "Install a Chester Magnet Charm so awake Chester vacuums nearby drops for you.");
        this.add("guide.artilian.page.chester_upgrades.b3",
                "Try Explorer Hat, Royal Crown, Wizard Hat, or Starlight/Dragonscale Paint!");
        this.add("guide.artilian.page.chester_upgrades.tip",
                "Chester always hides his hat and paint when asleep so his oak-chest disguise stays intact.");

        this.add("guide.artilian.page.magic_expansion.title", "Mana Crystals & New Staves");
        this.add("guide.artilian.page.magic_expansion.summary",
                "Raise your max Mana to 200 with Mana Crystals and cast four playful co-op spells.");
        this.add("guide.artilian.page.magic_expansion.b1",
                "Use up to 5 Mana Crystals (+20 max Mana each) to reach 200 Mana and faster regen.");
        this.add("guide.artilian.page.magic_expansion.b2",
                "Frost Blossom Staff chills foes; Bubble Bounce Wand lifts foes and boosts allies.");
        this.add("guide.artilian.page.magic_expansion.b3",
                "Starfall Lantern Staff needs Watcherglass; Starlight Vortex Staff needs a Dragon Scale.");
        this.add("guide.artilian.page.magic_expansion.tip",
                "Watch the Mana bar pips above your hotbar to track Mana Crystal upgrades and spell costs.");

        this.add("guide.artilian.page.coop_base_decor.title", "Co-op Base Decor & Trophies");
        this.add("guide.artilian.page.coop_base_decor.summary",
                "Show off boss trophies, rest your pets, light up rooms, and rack your favorite gear.");
        this.add("guide.artilian.page.coop_base_decor.b1",
                "Trophy Pedestals spin and glow with Boss Trophies or Adventure Badges.");
        this.add("guide.artilian.page.coop_base_decor.b2",
                "Pet Beds & Perches let your tamed pets rest, heal up, and gain bonus friendship.");
        this.add("guide.artilian.page.coop_base_decor.b3",
                "Display Racks hold 1 weapon/wand + 4 armor pieces; Biome Lanterns give cozy light.");
        this.add("guide.artilian.page.coop_base_decor.tip",
                "Shift + Right-Click a Display Rack to quick-swap your worn armor with the rack!");

        // Phase 10 Stage 1: Mech Assembly Bay & Giant Mech Suit
        this.addBlock(ArtilianBlocks.MECH_BAY, "Mech Assembly Bay");
        this.addItem(ArtilianItems.MECH_RECALL_BEACON, "Mech Recall Beacon");
        this.add("entity.artilian.artilian_mech", "Artilian Mech Suit");
        this.add("tooltip.artilian.mech_recall_beacon",
                "One-click deploy or fold your 9-block-tall Mech Suit anywhere!");
        this.add("gui.artilian.mech_bay.title", "Mech Assembly Bay");
        this.add("gui.artilian.mech_bay.subtitle", "9.0 Blocks  |  HP: %s/%s  |  EN: %s/%s");
        this.add("gui.artilian.mech_bay.slot.chassis", "Chassis");
        this.add("gui.artilian.mech_bay.slot.left_arm", "Left Arm");
        this.add("gui.artilian.mech_bay.slot.right_arm", "Right Arm");
        this.add("gui.artilian.mech_bay.slot.legs", "Legs");
        this.add("gui.artilian.mech_bay.slot.power_core", "Power Core");
        this.add("gui.artilian.mech_bay.slot.paint", "Paint");
        this.add("gui.artilian.mech_bay.still_to_earn", "Still to earn:");
        this.add("gui.artilian.mech_bay.earn.starter", "Yours from the start");
        this.add("gui.artilian.mech_bay.earn.starlight_kit", "Use a Starlight Mk.II Upgrade Kit");
        this.add("gui.artilian.mech_bay.earn.prismatic_kit", "Use a Prismatic Mk.III Upgrade Kit");
        this.add("gui.artilian.mech_bay.earn.dragonscale_kit", "Use a Dragonscale Mk.IV Upgrade Kit");
        this.add("gui.artilian.mech_bay.earn.twin_star_kit", "Use a Twin-Star Mk.V Upgrade Kit");
        this.add("gui.artilian.mech_bay.earn.eye_realm", "Visit the Eye Realm");
        this.add("gui.artilian.mech_bay.earn.dragon_jungle", "Visit the Dragon Jungle");
        this.add("message.artilian.mech.paint_name", "%s paint");
        this.add("message.artilian.mech.parts_earned", "New Mech parts for your Mech Bay: %s!");
        this.add("gui.artilian.mech_bay.coop_off", "Co-op Share: OFF");
        this.add("gui.artilian.mech_bay.coop_on", "Co-op Share: ON");
        this.add("gui.artilian.mech_bay.deploy", "Deploy Mech");
        this.add("gui.artilian.mech_bay.fold", "Fold Mech");
        this.add("mech_module.artilian.sunsteel_mk1", "Sunsteel Mk.I");
        this.add("mech_module.artilian.standard_fist", "Standard Gauntlet");
        this.add("mech_module.artilian.standard_legs", "Hydraulic Striders");
        this.add("mech_module.artilian.sunsteel_core", "Sunsteel Core");
        this.add("mech_module.artilian.sunsteel_gold", "Sunsteel Gold");
        this.add("mech_module.artilian.starlight_teal", "Starlight Teal");
        this.add("mech_module.artilian.arcane_slate", "Arcane Slate");
        this.add("message.artilian.mech.deployed", "Mech Suit deployed!");
        this.add("message.artilian.mech.folded", "Mech Suit folded into your Hangar.");
        this.add("message.artilian.mech.already_deployed", "Your Mech Suit is already deployed!");
        this.add("message.artilian.mech.owner_only", "Only this Mech's owner can fold or customize it.");
        this.add("message.artilian.mech.locked", "This Mech Suit is locked to its owner.");

        // Phase 10 Stage 2: Kid-Friendly Piloting, Safe Eject & Mobility Modules
        this.add("mech_module.artilian.stomp_striders", "Stomp Striders");
        this.add("mech_module.artilian.hover_jets", "Hover Jets");
        this.add("mech_module.artilian.aqua_treads", "Aqua Treads");
        this.add("key.artilian.mech_descend", "Mech Descend / Dive");
        this.add("hud.artilian.mech.integrity", "Integrity: %s / %s");
        this.add("hud.artilian.mech.energy", "Energy: %s / %s");
        this.add("hud.artilian.mech.status_hover", "HOVER");
        this.add("hud.artilian.mech.status_aqua", "AQUA");
        this.add("hud.artilian.mech.status_stomp", "STOMP");
        this.add("message.artilian.mech.emergency_eject",
                "Emergency Shutdown! Safely ejected \u2014 Mech returned to Recall Beacon with all parts intact.");

        // Phase 10 Stage 3: Swappable Arm Modules
        this.add("mech_module.artilian.sunsteel_shield_arm", "Sunsteel Shield Arm");
        this.add("mech_module.artilian.starlight_plasma_cannon", "Starlight Plasma Cannon");
        this.add("mech_module.artilian.prismatic_drill_arm", "Prismatic Drill Arm");
        this.add("mech_module.artilian.grapple_magnet_claw", "Grapple / Magnet Claw");
        this.add("mech_module.artilian.dragonfire_frost_blaster", "Dragonfire / Frost Blaster");
        this.add("key.artilian.mech_left_arm", "Fire Mech Left Arm");
        this.add("key.artilian.mech_right_arm", "Fire Mech Right Arm");
        this.add("hud.artilian.mech.left_arm", "[L] %s");
        this.add("hud.artilian.mech.right_arm", "[R] %s");
        this.add("message.artilian.mech.drill_mining_disabled",
                "Prismatic Drill terrain mining is off (kid-safe default).");

        // Phase 10 Stage 4: Material Chassis Tiers, Liveries & Pet Co-Pilot Perch
        this.addItem(ArtilianItems.STARLIGHT_MECH_UPGRADE, "Starlight Mk.II Upgrade Kit");
        this.addItem(ArtilianItems.PRISMATIC_MECH_UPGRADE, "Prismatic Mk.III Upgrade Kit");
        this.addItem(ArtilianItems.DRAGONSCALE_MECH_UPGRADE, "Dragonscale Mk.IV Upgrade Kit");
        this.addItem(ArtilianItems.TWIN_STAR_MECH_UPGRADE, "Twin-Star Mk.V Upgrade Kit");
        this.add("tooltip.artilian.starlight_mech_upgrade", "Unlocks 260 HP, 135 EN, Night Vision & +15% arm power.");
        this.add("tooltip.artilian.prismatic_mech_upgrade", "Unlocks 320 HP, 170 EN, auto-repair & +30% arm power.");
        this.add("tooltip.artilian.dragonscale_mech_upgrade", "Unlocks 400 HP, 210 EN, fire immunity & +45% arm power.");
        this.add("tooltip.artilian.twin_star_mech_upgrade", "Unlocks 500 HP, 260 EN, Speed, regen & +65% arm power.");
        this.add("tooltip.artilian.mech_upgrade.hint", "Right-click to unlock & install into your Mech Hangar.");

        this.add("mech_module.artilian.starlight_mk2", "Starlight Mk.II");
        this.add("mech_module.artilian.prismatic_mk3", "Prismatic Mk.III");
        this.add("mech_module.artilian.dragonscale_mk4", "Dragonscale Mk.IV");
        this.add("mech_module.artilian.twin_star_mk5", "Twin-Star Mk.V");
        this.add("mech_module.artilian.starlight_core", "Starlight Core");
        this.add("mech_module.artilian.prismatic_core", "Prismatic Core");
        this.add("mech_module.artilian.dragonscale_core", "Dragonscale Core");
        this.add("mech_module.artilian.twin_star_core", "Twin-Star Core");
        this.add("mech_module.artilian.eye_realm", "Eye Realm");
        this.add("mech_module.artilian.dragon_jungle", "Dragon Jungle");
        this.add("mech_module.artilian.twin_star_royal", "Twin-Star Royal");

        this.add("key.artilian.mech_copilot", "Mech Pet Co-Pilot / Signature");
        this.add("hud.artilian.mech.copilot_active", "[C] Co-Pilot: %s");
        this.add("hud.artilian.mech.copilot_empty", "[C] Call Pet Co-Pilot");

        this.add("message.artilian.mech.tier_unlocked", "Unlocked & installed %s!");
        this.add("message.artilian.mech.tier_already_unlocked", "That Mech Chassis tier is already unlocked!");
        this.add("message.artilian.mech.copilot_boarded", "%s hopped onto your Mech shoulder perch!");
        this.add("message.artilian.mech.copilot_dismounted", "%s hopped down safely!");
        this.add("message.artilian.mech.copilot_none_nearby", "Bring one of your tamed pets nearby to co-pilot!");
        this.add("message.artilian.mech.copilot_not_yours", "Only that pet's owner can board or dismount it!");
        this.add("message.artilian.mech.copilot_no_target", "No hostile targets nearby for your Co-Pilot!");
        this.add("message.artilian.mech.copilot_cooldown", "Your Co-Pilot's signature ability is recharging!");

        this.add("guide.artilian.page.mech_assembly_piloting.title", "Mech Bay & Piloting");
        this.add("guide.artilian.page.mech_assembly_piloting.summary",
                "Build a 9-block-tall Mech Suit at the Mech Assembly Bay and deploy it anywhere!");
        this.add("guide.artilian.page.mech_assembly_piloting.b1",
                "Use the Mech Recall Beacon for one-click deploy or fold with zero lost parts.");
        this.add("guide.artilian.page.mech_assembly_piloting.b2",
                "Start with Sunsteel parts, then earn new arms, legs and paints on your adventure!");
        this.add("guide.artilian.page.mech_assembly_piloting.b3",
                "Press [R] and [F] to fire your Left and Right Arms; [X] descends on Hover Jets.");
        this.add("guide.artilian.page.mech_assembly_piloting.tip",
                "Emergency shutdown always ejects you safely with Slow Falling and folds your Mech!");

        this.add("guide.artilian.page.mech_tiers_copilot.title", "Mech Tiers & Co-Pilot");
        this.add("guide.artilian.page.mech_tiers_copilot.summary",
                "Upgrade from Sunsteel Mk.I to Twin-Star Mk.V and bring a tamed pet on your shoulder!");
        this.add("guide.artilian.page.mech_tiers_copilot.b1",
                "Craft Upgrade Kits for a tougher Mech. Each kit also brings the parts of its tier.");
        this.add("guide.artilian.page.mech_tiers_copilot.b2",
                "Visit the Eye Realm for the Grapple Claw and the Dragon Jungle for Aqua Treads.");
        this.add("guide.artilian.page.mech_tiers_copilot.b3",
                "Press [C] in the cockpit to call your tamed pet onto the shoulder perch!");
        this.add("guide.artilian.page.mech_tiers_copilot.tip",
                "Press [X] + [C] to let your Co-Pilot hop down safely with Slow Falling!");

        this.add("advancement.artilian.mech_engineer.title", "Mech Engineer");
        this.add("advancement.artilian.mech_engineer.description", "Build a Mech Bay, Recall Beacon, or deploy your giant Mech Suit.");
        this.add("progression.artilian.hint.mech_engineer", "Craft a Mech Assembly Bay or Mech Recall Beacon!");
        this.add("advancement.artilian.copilot_buddies.title", "Co-Pilot Buddies");
        this.add("advancement.artilian.copilot_buddies.description", "Seat one of your tamed pets on your Mech's shoulder perch.");
        this.add("progression.artilian.hint.copilot_buddies", "Press [C] inside your Mech near a tamed pet!");
        this.add("advancement.artilian.twin_star_titan.title", "Twin-Star Titan");
        this.add("advancement.artilian.twin_star_titan.description", "Unlock the legendary Twin-Star Mk.V Mech Chassis.");
        this.add("progression.artilian.hint.twin_star_titan", "Craft and use a Twin-Star Mk.V Upgrade Kit!");
        this.add("advancement.artilian.third_realm_traveler.title", "Dark Sky Pathfinder");
        this.add("advancement.artilian.third_realm_traveler.description", "Unite both realms and step through a Dark Sky Portal.");
        this.add("progression.artilian.hint.third_realm_traveler", "Light a Gaze Stone and Primal Basalt frame with a Twin-Star Core.");

        this.add("quest.artilian.mech_test_drive.title", "Mech Test Drive");
        this.add("quest.artilian.mech_test_drive.desc", "Fire Mech arms or Co-Pilot strikes 6 times");
        this.add("quest.artilian.copilot_patrol.title", "Co-Pilot Patrol");
        this.add("quest.artilian.copilot_patrol.desc", "Team up with a perched Pet Co-Pilot 2 times");

        // Phase 11 Stages 3 & 4: Dark Sky Pets, Enemies, Mini-Boss & Final Boss
        this.addEntityType(ArtilianEntities.NIGHT_LION, "Night Lion");
        this.add("entity.artilian.night_lion.evolved", "Eclipse Lion");
        this.addEntityType(ArtilianEntities.NIGHT_WEAVER, "Night Weaver");
        this.add("entity.artilian.night_weaver.evolved", "Dread Weaver");
        this.addEntityType(ArtilianEntities.THUNDERBOLT, "Thunderbolt");
        this.addEntityType(ArtilianEntities.SCREAMER, "Screamer");
        this.addEntityType(ArtilianEntities.SERAPH, "Seraph");
        this.addEntityType(ArtilianEntities.SPINDLE, "The Spindle");
        this.addEntityType(ArtilianEntities.BLACKOUT, "The Blackout");

        this.addItem(ArtilianItems.NIGHT_LION_SPAWN_EGG, "Night Lion Spawn Egg");
        this.addItem(ArtilianItems.NIGHT_WEAVER_SPAWN_EGG, "Night Weaver Spawn Egg");
        this.addItem(ArtilianItems.THUNDERBOLT_SPAWN_EGG, "Thunderbolt Spawn Egg");
        this.addItem(ArtilianItems.SCREAMER_SPAWN_EGG, "Screamer Spawn Egg");
        this.addItem(ArtilianItems.SERAPH_SPAWN_EGG, "Seraph Spawn Egg");
        this.addItem(ArtilianItems.SPINDLE_SPAWN_EGG, "The Spindle Spawn Egg");
        this.addItem(ArtilianItems.BLACKOUT_SPAWN_EGG, "The Blackout Spawn Egg");

        this.addItem(ArtilianItems.SPINDLE_EFFIGY, "Spindle Effigy");
        this.add("item.artilian.spindle_effigy.tooltip", "Use on a Boss Altar to summon The Spindle.");
        this.addItem(ArtilianItems.SPINDLE_TROPHY, "Spindle Trophy");
        this.add("item.artilian.spindle_trophy.tooltip", "Trophy of The Spindle, stalker of the Dark Sky.");
        this.addItem(ArtilianItems.BLACKOUT_CORE, "Blackout Core");
        this.add("item.artilian.blackout_core.tooltip", "Use on a Boss Altar to summon The Blackout.");
        this.addItem(ArtilianItems.BLACKOUT_TROPHY, "Blackout Trophy");
        this.add("item.artilian.blackout_trophy.tooltip", "Trophy of The Blackout, ruler of the endless storm.");

        this.add("message.artilian.spindle.revealed", "The Spindle stops hiding!");
        this.add("message.artilian.blackout.uncovered", "The Blackout lowers its fifth arm!");

        this.add("signature.artilian.night_lion", "Crimson Gaze Pounce");
        this.add("signature.artilian.night_weaver", "Shadow Web Snare");

        this.add("bestiary.artilian.habitat.night_lion", "Dark Sky");
        this.add("bestiary.artilian.tip.night_lion", "Three-eyed shadow lion with a weakening Crimson Gaze Pounce.");
        this.add("bestiary.artilian.habitat.night_weaver", "Dark Sky");
        this.add("bestiary.artilian.tip.night_weaver", "Eight-legged buddy whose Shadow Web Snare slows only enemies.");
        this.add("bestiary.artilian.habitat.thunderbolt", "Dark Sky");
        this.add("bestiary.artilian.tip.thunderbolt", "Floating storm moth that strikes harder during Red Rain!");
        this.add("bestiary.artilian.habitat.screamer", "Dark Sky");
        this.add("bestiary.artilian.tip.screamer", "Looks friendly until you get too close — watch the top hat!");
        this.add("bestiary.artilian.habitat.seraph", "Dark Sky");
        this.add("bestiary.artilian.tip.seraph", "Eight-armed stone angel with a blinding radiant shockwave.");
        this.add("bestiary.artilian.habitat.spindle", "Dark Sky (Stalker / Boss Altar)");
        this.add("bestiary.artilian.tip.spindle", "Peeks from cover; stare at it three times to start the fight!");
        this.add("bestiary.artilian.habitat.blackout", "Dark Sky (Boss Altar)");
        this.add("bestiary.artilian.tip.blackout", "Five-armed storm titan; beware its fifth arm at half health!");
    }
}
