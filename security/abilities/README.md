# Phase 6 Abilities Overhaul Security & Kid-Safety Probes (`P6-01`)

`KidSafeTargets`, `PetSignatureAbilities`, `PetWhistleItem`, and block/terrain safety probes for Phase 6 (`PLAN.md` Phase 6 Stage 4).
Every probe is implemented as a NeoForge GameTest and was red-proven (`EXPLOITED` with its control switched off, then `HELD` with the control on) before merging. See [`security/FINDINGS.md`](../FINDINGS.md) for full details.

## Running the probes

```powershell
.\gradlew.bat runGameTestServer --no-daemon
```

All 4 `P6-01` probes run automatically as part of the `artilian` GameTest suite (`284/284` required tests).

## Probe index

| ID | Probe | Control under test | GameTest location | Status |
|---|---|---|---|---|
| `P6-01` (Weapons/Tools) | All 5 tiers of offensive weapon/tool abilities encounter a sibling `Player`, `ChesterEntity`, `Villager`, `IronGolem`, tamed `Wolf`, tamed `CrystalFoxEntity`, **befriended uncaptured `CanopyDragonlingEntity`**, baby `Sheep`, and a hostile `Husk` | `KidSafeTargets#isValidOffensiveTarget` (including `ArtilianPetEntity#isTamed() \|\| isBefriended()`) | `Phase6SecurityProbes.p6_01_weaponAndToolAbilitiesSpareAllKidSafeTargetsAndBefriendedPets` (`src/main/java/com/silkpanda/artilian/gametest/security/Phase6SecurityProbes.java`) | HELD (Phase 6 Stage 4) |
| `P6-01` (Armor) | All 5 armor set bonuses (`Walking Sun`, `Solar Nova`, `Meteor Slam`, `Orbiting Prism Zap`, `Prism Dome`, `Dragon Vortex`, `Twin-Star Supernova`) trigger near kid-safe entities and a `Chest` `BlockEntity` | `KidSafeTargets#isValidOffensiveTarget`, `ArmorSetBonuses#chooseAirLightPos`, air-only light placement | `Phase6SecurityProbes.p6_01_armorSetBonusesSpareAllKidSafeTargetsAndPlaceAirOnlyLight` (`src/main/java/com/silkpanda/artilian/gametest/security/Phase6SecurityProbes.java`) | HELD (Phase 6 Stage 4) |
| `P6-01` (Pets & Whistle) | Direct and AoE/chain `PetSignatureAbilities` target kid-safe entities or fight near bystanders; non-owner uses `PetWhistleItem` on another player's pet | `PetSignatureAbilities#triggerSignature` (`PetService#isValidBattleTarget` guard) & `PetWhistleItem#interactLivingEntity` / `#use` owner checks | `Phase6SecurityProbes.p6_01_petSignaturesAndWhistleEnforceKidSafeAndOwnerOnlyControls` (`src/main/java/com/silkpanda/artilian/gametest/security/Phase6SecurityProbes.java`) | HELD (Phase 6 Stage 4) |
| `P6-01` (Block Safety) | `Solar Flare`, `Sun-Bridge`, `Vein Pulse`, `Magma-Sieve Smelt`, `Dragon Bore`, `Canopy Fell`, and `Terra Rake` target or border a `Chest` `BlockEntity` and `Obsidian` | Air-only placement, `level.getBlockEntity(pos) == null`, tag-only filters, and `destroySpeed < 50.0F` obsidian guard | `Phase6SecurityProbes.p6_01_phase6BlockAbilitiesNeverBreakBlockEntitiesObsidianOrPlaceFire` (`src/main/java/com/silkpanda/artilian/gametest/security/Phase6SecurityProbes.java`) | HELD (Phase 6 Stage 4) |
