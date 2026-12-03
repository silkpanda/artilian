package com.silkpanda.artilian.quest;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/** Single item reward entry granted per claiming player when a co-op quest completes. */
public record QuestReward(Supplier<Item> item, int count) {
    public ItemStack createStack() {
        return new ItemStack(this.item.get(), this.count);
    }
}
