package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.boss.BossAltarBlockEntity;
import com.silkpanda.artilian.decor.DisplayRackBlockEntity;
import com.silkpanda.artilian.decor.PetRestBlockEntity;
import com.silkpanda.artilian.decor.TrophyPedestalBlockEntity;
import com.silkpanda.artilian.mech.MechBayBlockEntity;
import com.silkpanda.artilian.pet.PetBattleArenaBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ArtilianBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArtilianMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BossAltarBlockEntity>> BOSS_ALTAR =
            BLOCK_ENTITY_TYPES.register("boss_altar", () -> BlockEntityType.Builder
                    .of(BossAltarBlockEntity::new, ArtilianBlocks.BOSS_ALTAR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PetBattleArenaBlockEntity>> PET_BATTLE_ARENA =
            BLOCK_ENTITY_TYPES.register("pet_battle_arena", () -> BlockEntityType.Builder
                    .of(PetBattleArenaBlockEntity::new, ArtilianBlocks.PET_BATTLE_ARENA.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrophyPedestalBlockEntity>> TROPHY_PEDESTAL =
            BLOCK_ENTITY_TYPES.register("trophy_pedestal", () -> BlockEntityType.Builder
                    .of(TrophyPedestalBlockEntity::new, ArtilianBlocks.TROPHY_PEDESTAL.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PetRestBlockEntity>> PET_REST =
            BLOCK_ENTITY_TYPES.register("pet_rest", () -> BlockEntityType.Builder
                    .of(PetRestBlockEntity::new, ArtilianBlocks.PET_BED.get(), ArtilianBlocks.PET_PERCH.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayRackBlockEntity>> DISPLAY_RACK =
            BLOCK_ENTITY_TYPES.register("display_rack", () -> BlockEntityType.Builder
                    .of(DisplayRackBlockEntity::new, ArtilianBlocks.DISPLAY_RACK.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechBayBlockEntity>> MECH_BAY =
            BLOCK_ENTITY_TYPES.register("mech_bay", () -> BlockEntityType.Builder
                    .of(MechBayBlockEntity::new, ArtilianBlocks.MECH_BAY.get())
                    .build(null));

    public static void register(IEventBus bus) {
        BLOCK_ENTITY_TYPES.register(bus);
    }
}
