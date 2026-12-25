package com.silkpanda.artilian.quest;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Immutable definition of a repeatable Co-op Quest Board bounty. A quest with a {@code place} is only offered
 * once somebody in the world has been there.
 */
public record QuestDefinition(
        ResourceLocation id,
        QuestCategory category,
        QuestObjectiveType objectiveType,
        int targetCount,
        Supplier<Item> iconItem,
        List<QuestReward> rewards,
        @Nullable ResourceKey<Level> place
) {
    /** A quest that can be done without leaving the Overworld. */
    public QuestDefinition(
            ResourceLocation id,
            QuestCategory category,
            QuestObjectiveType objectiveType,
            int targetCount,
            Supplier<Item> iconItem,
            List<QuestReward> rewards
    ) {
        this(id, category, objectiveType, targetCount, iconItem, rewards, null);
    }

    public boolean isOfferedWith(Set<ResourceLocation> reachedPlaces) {
        return this.place == null || reachedPlaces.contains(this.place.location());
    }

    public String titleKey() {
        return "quest.artilian." + this.id.getPath() + ".title";
    }

    public String descriptionKey() {
        return "quest.artilian." + this.id.getPath() + ".desc";
    }
}
