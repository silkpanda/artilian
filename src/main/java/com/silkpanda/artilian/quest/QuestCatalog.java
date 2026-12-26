package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative catalog of all 14 repeatable kid-friendly Co-op Quest Board bounties.
 */
public final class QuestCatalog {
    private static final List<QuestDefinition> ALL = List.of(
            new QuestDefinition(
                    ArtilianMod.id("sunsteel_miner"),
                    QuestCategory.GATHERING,
                    QuestObjectiveType.MINE_SUNSTEEL,
                    6,
                    ArtilianItems.RAW_SUNSTEEL::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 3),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("starlight_seeker"),
                    QuestCategory.GATHERING,
                    QuestObjectiveType.MINE_STARLIGHT,
                    4,
                    ArtilianItems.STARLIGHT_CRYSTAL::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 4),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("artilian_lumberjack"),
                    QuestCategory.GATHERING,
                    QuestObjectiveType.CHOP_ARTILIAN_LOGS,
                    12,
                    ArtilianItems.CRYSTAL_CANOPY_LOG_ITEM::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 3),
                            new QuestReward(ArtilianItems.BOUNCE_TNT_ITEM::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("treat_time"),
                    QuestCategory.PET_CARE,
                    QuestObjectiveType.FEED_PET_TREATS,
                    4,
                    ArtilianItems.BIOME_TREAT::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 4),
                            new QuestReward(ArtilianItems.CAPTURE_CRYSTAL::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("best_buddies"),
                    QuestCategory.PET_CARE,
                    QuestObjectiveType.BOND_WITH_PET,
                    3,
                    ArtilianItems.PET_WHISTLE::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 4),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("pet_rescue"),
                    QuestCategory.PET_CARE,
                    QuestObjectiveType.CAPTURE_PET,
                    1,
                    ArtilianItems.CAPTURE_CRYSTAL::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 5),
                            new QuestReward(ArtilianItems.CAPTURE_CRYSTAL::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("night_watch"),
                    QuestCategory.COMBAT,
                    QuestObjectiveType.DEFEAT_HOSTILES,
                    8,
                    ArtilianItems.SUNSTEEL_SWORD::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 3),
                            new QuestReward(ArtilianItems.PARTY_TNT_ITEM::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("realm_defender"),
                    QuestCategory.COMBAT,
                    QuestObjectiveType.DEFEAT_ARTILIAN_ENEMIES,
                    5,
                    ArtilianItems.STARLIGHT_SWORD::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 5),
                            new QuestReward(ArtilianItems.FROST_NOVA_TNT_ITEM::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("boss_bounty"),
                    QuestCategory.COMBAT,
                    QuestObjectiveType.DEFEAT_ARTILIAN_BOSS,
                    1,
                    ArtilianItems.PRISM_CORE::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 6),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("eye_realm_scouts"),
                    QuestCategory.EXPLORATION,
                    QuestObjectiveType.VISIT_EYE_REALM,
                    1,
                    ArtilianItems.GAZING_EYE::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 4),
                            new QuestReward(ArtilianItems.PARTY_TNT_ITEM::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("jungle_explorers"),
                    QuestCategory.EXPLORATION,
                    QuestObjectiveType.VISIT_DRAGON_JUNGLE,
                    1,
                    ArtilianItems.CANOPY_WYVERN_EGG_ITEM::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 5),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("dragon_caretaker"),
                    QuestCategory.PET_CARE,
                    QuestObjectiveType.HATCH_OR_FEED_DRAGON,
                    1,
                    ArtilianItems.AMBER_WYVERN_EGG_ITEM::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 6),
                            new QuestReward(ArtilianItems.CAPTURE_CRYSTAL::get, 2))),
            new QuestDefinition(
                    ArtilianMod.id("mech_test_drive"),
                    QuestCategory.COMBAT,
                    QuestObjectiveType.MECH_ARM_STRIKES,
                    6,
                    ArtilianItems.MECH_RECALL_BEACON::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 4),
                            new QuestReward(ArtilianItems.ADVENTURE_BADGE::get, 1))),
            new QuestDefinition(
                    ArtilianMod.id("copilot_patrol"),
                    QuestCategory.PET_CARE,
                    QuestObjectiveType.MECH_COPILOT_TEAMUP,
                    2,
                    ArtilianItems.MECH_BAY_ITEM::get,
                    List.of(
                            new QuestReward(ArtilianItems.BIOME_TREAT::get, 5),
                            new QuestReward(ArtilianItems.CAPTURE_CRYSTAL::get, 1)))
    );

    private static final Map<ResourceLocation, QuestDefinition> BY_ID;

    static {
        Map<ResourceLocation, QuestDefinition> map = new LinkedHashMap<>();
        for (QuestDefinition def : ALL) {
            map.put(def.id(), def);
        }
        BY_ID = Map.copyOf(map);
    }

    private QuestCatalog() {}

    public static List<QuestDefinition> all() {
        return ALL;
    }

    @Nullable
    public static QuestDefinition byId(@Nullable ResourceLocation id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static QuestDefinition pickNextQuest(long seed, Set<ResourceLocation> excludedIds) {
        List<QuestDefinition> candidates = new ArrayList<>();
        for (QuestDefinition def : ALL) {
            if (!excludedIds.contains(def.id())) {
                candidates.add(def);
            }
        }
        if (candidates.isEmpty()) {
            candidates = ALL;
        }
        int idx = Math.floorMod(Long.hashCode(seed), candidates.size());
        return candidates.get(idx);
    }
}
