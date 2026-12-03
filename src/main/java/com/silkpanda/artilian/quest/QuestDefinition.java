package com.silkpanda.artilian.quest;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

/** Immutable definition of a repeatable Co-op Quest Board bounty. */
public record QuestDefinition(
        ResourceLocation id,
        QuestCategory category,
        QuestObjectiveType objectiveType,
        int targetCount,
        Supplier<Item> iconItem,
        List<QuestReward> rewards
) {
    public String titleKey() {
        return "quest.artilian." + this.id.getPath() + ".title";
    }

    public String descriptionKey() {
        return "quest.artilian." + this.id.getPath() + ".desc";
    }
}
