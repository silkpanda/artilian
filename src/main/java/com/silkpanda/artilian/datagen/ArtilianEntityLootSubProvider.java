package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.stream.Stream;

/** Loot drops for custom Phase 2 Stage 6 structure enemies. */
public class ArtilianEntityLootSubProvider extends EntityLootSubProvider {
    protected ArtilianEntityLootSubProvider(HolderLookup.Provider registries) {
        super(FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    public void generate() {
        this.add(ArtilianEntities.PRISM_SENTINEL.get(), guardianTable(Items.AMETHYST_SHARD, 1, 2));
        this.add(ArtilianEntities.CINDER_RAIDER.get(), guardianTable(ArtilianItems.RAW_SUNSTEEL.get(), 1, 2));
        this.add(ArtilianEntities.ASTRAL_STALKER.get(), guardianTable(ArtilianItems.STARLIGHT_CRYSTAL.get(), 1, 1));
        this.add(ArtilianEntities.PEEPER.get(), guardianTable(Items.AMETHYST_SHARD, 1, 2)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.35F))
                        .add(LootItem.lootTableItem(ArtilianItems.WATCHERGLASS.get()))));
        this.add(ArtilianEntities.OCULUS_SLIME.get(), guardianTable(Items.SLIME_BALL, 1, 2));
        this.add(ArtilianEntities.LENS_GUARDIAN.get(), guardianTable(ArtilianItems.WATCHERGLASS.get(), 1, 3));
        this.add(ArtilianEntities.CANOPY_WYVERN.get(), dragonTable(ArtilianItems.CANOPY_WYVERN_EGG_ITEM.get()));
        this.add(ArtilianEntities.AMBER_WYVERN.get(), dragonTable(ArtilianItems.AMBER_WYVERN_EGG_ITEM.get()));
        this.add(ArtilianEntities.STORM_GLIDEWING.get(), dragonTable(ArtilianItems.STORM_GLIDEWING_EGG_ITEM.get()));
        this.add(ArtilianEntities.TRAINING_GOLEM.get(), LootTable.lootTable());
        this.add(ArtilianEntities.CRYSTAL_COLOSSUS.get(), crystalColossusTable());
        this.add(ArtilianEntities.CAPTAIN_BRIMSTONE.get(), captainBrimstoneTable());
        this.add(ArtilianEntities.GREAT_ALL_SEER.get(), greatAllSeerTable());
        this.add(ArtilianEntities.EMBERCROWN_SOVEREIGN.get(), embercrownSovereignTable());
        this.add(ArtilianEntities.THUNDERBOLT.get(), guardianTable(ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get(), 1, 2));
        this.add(ArtilianEntities.SCREAMER.get(), guardianTable(ArtilianItems.BONE_BLOOM_ITEM.get(), 1, 2));
        this.add(ArtilianEntities.SERAPH.get(), guardianTable(ArtilianItems.WATCHERGLASS.get(), 1, 2)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.5F))
                        .add(LootItem.lootTableItem(ArtilianItems.STARLIGHT_CRYSTAL.get()))));
        this.add(ArtilianEntities.SPINDLE.get(), spindleTable());
        this.add(ArtilianEntities.BLACKOUT.get(), blackoutTable());
    }

    private static LootTable.Builder spindleTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.SPINDLE_TROPHY.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.STARLIGHT_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BIOME_TREAT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))));
    }

    private static LootTable.Builder blackoutTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BLACKOUT_TROPHY.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.TWIN_STAR_CORE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(6, 10)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.DRAGON_SCALE.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 5)))));
    }

    private static LootTable.Builder embercrownSovereignTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.SOVEREIGNS_EMBER_HEART.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.DRAGON_SCALE.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.AMBER_MOSS_ITEM.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.STARLIGHT_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))));
    }

    private static LootTable.Builder greatAllSeerTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.ALL_SEERS_LENS.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.WATCHERGLASS.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.STARLIGHT_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.ENDER_PEARL)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BIOME_TREAT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))));
    }

    private static LootTable.Builder captainBrimstoneTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BRIMSTONE_DOUBLOON.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.SUNSTEEL_INGOT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.BLAZE_POWDER)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BIOME_TREAT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))));
    }

    private static LootTable.Builder crystalColossusTable() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.PRISM_CORE.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.STARLIGHT_CRYSTAL.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ArtilianItems.BIOME_TREAT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))));
    }

    private static LootTable.Builder dragonTable(ItemLike eggDrop) {
        return guardianTable(ArtilianItems.DRAGON_SCALE.get(), 1, 3)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.5F))
                        .add(LootItem.lootTableItem(eggDrop)));
    }

    private static LootTable.Builder guardianTable(ItemLike primaryDrop, int min, int max) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(primaryDrop)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.5F))
                        .add(LootItem.lootTableItem(ArtilianItems.BIOME_TREAT.get())));
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return Stream.of(
                ArtilianEntities.PRISM_SENTINEL.get(),
                ArtilianEntities.CINDER_RAIDER.get(),
                ArtilianEntities.ASTRAL_STALKER.get(),
                ArtilianEntities.PEEPER.get(),
                ArtilianEntities.OCULUS_SLIME.get(),
                ArtilianEntities.LENS_GUARDIAN.get(),
                ArtilianEntities.CANOPY_WYVERN.get(),
                ArtilianEntities.AMBER_WYVERN.get(),
                ArtilianEntities.STORM_GLIDEWING.get(),
                ArtilianEntities.TRAINING_GOLEM.get(),
                ArtilianEntities.CRYSTAL_COLOSSUS.get(),
                ArtilianEntities.CAPTAIN_BRIMSTONE.get(),
                ArtilianEntities.GREAT_ALL_SEER.get(),
                ArtilianEntities.EMBERCROWN_SOVEREIGN.get(),
                ArtilianEntities.THUNDERBOLT.get(),
                ArtilianEntities.SCREAMER.get(),
                ArtilianEntities.SERAPH.get(),
                ArtilianEntities.SPINDLE.get(),
                ArtilianEntities.BLACKOUT.get()
        );
    }
}
