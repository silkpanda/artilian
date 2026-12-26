# Security findings — Adventures in Artilian

Every ownership, permission, or world-protection finding and how it was fixed. Log it the moment it's found, even before there's a fix.

**IDs:** `P[phase]-[nn]` for a finding from a phase's security/ownership gate, `REVIEW-[nn]` for one from a code review.

**Status:** OPEN, FIXED (with the commit and the probe or GameTest that proves it), or ACCEPTED (with the reason and who accepted it).

**The gate:** each probe/test in `security/` prints EXPLOITED or HELD. A probe counts only once it has been shown EXPLOITED against a build with the control switched off, then HELD with the control back on. Only test against local dev worlds/servers.

Template for an entry:

### P1-01 — [short description] — OPEN
- **Severity:** [High / Medium / Low]
- **Where:** [file, entity interaction, or server handler]
- **Attack:** [what a non-owner player or action does]
- **Impact:** [what they get (e.g., opening another player's Chester, bypassing TNT protection)]
- **Fix:** [what changed and the commit]
- **Proof:** [probe/GameTest ID and file, red-proven then HELD]

---

### P1-01 — Non-owner opens another player's Chester — FIXED
- **Severity:** High
- **Where:** `chester/ChesterEntity.java` (`mobInteract`, `createMenu`)
- **Attack:** Another player (e.g., Steve) right-clicks Alex's Chester or attempts to open a menu on it.
- **Impact:** With the control off, a non-owner could open a container menu against Chester.
- **Fix:** Both `mobInteract` and `createMenu` check `this.isOwner(player)` server-side; non-owners get a locked chest sound and action-bar message (`message.artilian.chester.not_yours`) and `createMenu` returns `null`. Commit `65354e8`.
- **Proof:** GameTest `ChesterSecurityProbes.p1_01_nonOwnerGetsNoMenu`. EXPLOITED with the owner check switched off; HELD with it on (`25/25` tests passing in `runGameTestServer`).

---

### P1-02 — Forged, distant, or stale Chester screen stays open — FIXED
- **Severity:** High
- **Where:** `chester/ChesterContainer.java` (`stillValid`)
- **Attack:** A player holds a `ChesterContainer` built for a non-owner, moves more than 8 blocks away (`MAX_REACH_SQR`), or keeps a screen open after the Chester entity is discarded/replaced.
- **Impact:** With the control off, a forged or stale container would remain valid and usable indefinitely.
- **Fix:** `ChesterContainer#stillValid` enforces `this.chester.isAlive() && this.chester.isOwner(player) && player.distanceToSqr(this.chester) <= MAX_REACH_SQR`. Commit `65354e8`.
- **Proof:** GameTest `ChesterSecurityProbes.p1_02_staleMenuStopsWorking`. EXPLOITED with `stillValid` checks switched off; HELD with them on.

---

### P1-03 — Owner or Chester dies and Chester's items are lost or dropped — FIXED
- **Severity:** High
- **Where:** `registry/ArtilianAttachments.java` (`CHESTER` attachment), `chester/ChesterData.java`, `chester/ChesterEntity.java`
- **Attack:** No attacker needed. The owner dies (lava, a mob, a fall) and respawns, or Chester is removed via `/kill` or falls into the void.
- **Impact:** With `copyOnDeath()` off, the respawned player gets an empty Chester: all 27 slots gone.
- **Fix:** The 27-slot inventory lives in the per-player attachment `artilian:chester`, registered with `copyOnDeath()` (commit `8cadb48`), and `ChesterEntity` holds no items (`shouldDropLoot()` returns `false`, commit `2706ee4`).
- **Proof:** GameTests `ChesterStorageGameTests.survivesDeath` (EXPLOITED with `copyOnDeath()` removed: `"Lost the 5 diamonds in slot 0 after the owner died"`, `runGameTestServer` exit 1; HELD when restored) and `ChesterEntityGameTests.killingChesterLosesNothing` (verifies `/kill` leaves the owner's attachment intact and drops zero item entities).

---

### P1-04 — Whistle mid-screen or multiple Chesters duplicate items — FIXED
- **Severity:** High
- **Where:** `chester/ChesterData.java`, `chester/ChesterContainer.java`, `chester/ChesterService.java` (`summon`), `chester/ChesterEntity.java` (`discardIfOrphan`)
- **Attack:** A player opens Chester's menu, uses the Chester Whistle to summon a new Chester while the old screen is still open, and pulls items out through both screens or two Chesters.
- **Impact:** If the entity stored items or screens held separate copies, summoning or interacting across two screens could duplicate items.
- **Fix:** `ChesterContainer` reads and mutates the single `ItemStackHandler` in `ChesterData` on the player, `ChesterService#summon` discards the prior loaded Chester and updates `chesterEntityId` (invalidating the old screen via `ChesterContainer#stillValid`), and `ChesterEntity#discardIfOrphan` removes any orphaned Chester when loaded. Commits `82cdb5c` and `65354e8`.
- **Proof:** GameTests `ChesterSecurityProbes.p1_04_twoScreensCannotDuplicate` (EXPLOITED with controls off; HELD with them on) and `ChesterWhistleGameTests.orphanedChesterRemovesItself`.

---

### P1-05 — Non-owner toggles Sit & Sleep, wakes Chester, or opens a sleeping Chester — FIXED
- **Severity:** Medium
- **Where:** `chester/ChesterEntity.java` (`mobInteract`, `toggleSitAndSleep`, `createMenu`)
- **Attack:** A non-owner shift-right-clicks or calls `toggleSitAndSleep` on someone else's Chester to pin them in place, wake them, or open them while disguised as a normal chest.
- **Impact:** With the owner check off, another player could control or open a player's sleeping Chester.
- **Fix:** `toggleSitAndSleep`, `mobInteract`, and `createMenu` all enforce `this.isOwner(player)` whether awake or asleep. Commit `2d8cade`.
- **Proof:** GameTest `ChesterSecurityProbes.p1_05_nonOwnerCannotUseSleep`. EXPLOITED with the owner check removed; HELD with it on.

---

### P1-06 — Hopper or item capability extracts stored items from Chester — FIXED
- **Severity:** High
- **Where:** `chester/ChesterEntity.java`
- **Attack:** A player places a hopper underneath Chester (or queries `Capabilities.ItemHandler.ENTITY` / `ENTITY_AUTOMATION`) to drain items out of another player's Chester.
- **Impact:** With a container or storage item handler exposed on the entity, hoppers or machines could extract private items.
- **Fix:** `ChesterEntity` does not implement `Container`, exposes no `ENTITY_AUTOMATION` capability, and stores no items on the entity's equipment slots. Commit `65354e8`.
- **Proof:** GameTest `ChesterSecurityProbes.p1_06_hoppersGetNothing` (sits Chester on a live hopper for 60 ticks and checks capability queries). EXPLOITED when a storage capability/container was exposed; HELD with it off.

---

### P1-07 — Custom TNT breaks blocks under default kid-safe config (`allowDestructiveCustomTnt = false`) — FIXED
- **Severity:** High
- **Where:** `config/ArtilianConfig.java`, `tnt/ArtilianPrimedTnt.java` (`explodeClusterQuarry`, `SAFE_QUARRY_DAMAGE_CALCULATOR`)
- **Attack:** A player lights Party, Bounce, Frost Nova, or Cluster Quarry TNT beside glass, wood planks, and stone while `allowDestructiveCustomTnt` is at its default `false` value.
- **Impact:** Without the config gate, Cluster Quarry TNT and its bomblets would destroy kids' bases by default.
- **Fix:** `ArtilianConfig.ALLOW_DESTRUCTIVE_CUSTOM_TNT` defaults to `false`; `explodeClusterQuarry` passes `Level.ExplosionInteraction.NONE` and `SAFE_QUARRY_DAMAGE_CALCULATOR#shouldBlockExplode` returns `false` whenever `!ArtilianConfig.isDestructiveTntAllowed()`. Stage 3 on `phase-1-stage-4-custom-tnts`.
- **Proof:** GameTest `TntSecurityProbes.p1_07_defaultConfigBreaksZeroBlocksForAllFourTnts`. EXPLOITED when config check in `explodeClusterQuarry` and `SAFE_QUARRY_DAMAGE_CALCULATOR` was bypassed (`Expected Stone, got Air`); HELD with it on (`41/41` tests passing in `runGameTestServer`).

---

### P1-08 — Cluster Quarry sub-bomblets ignore safe config toggled off before detonation — FIXED
- **Severity:** High
- **Where:** `tnt/ArtilianPrimedTnt.java` (`SAFE_QUARRY_DAMAGE_CALCULATOR#shouldBlockExplode`, `explodeClusterQuarry`)
- **Attack:** Primary Cluster Quarry TNT detonates while `allowDestructiveCustomTnt = true` and spawns 4 generation-1 bomblets, then `allowDestructiveCustomTnt` is `false` before the bomblets' 20-tick fuse expires.
- **Impact:** If bomblets cached destructiveness at spawn time instead of checking `ArtilianConfig.isDestructiveTntAllowed()` at detonation time, they would still destroy blocks in safe mode.
- **Fix:** Both `explodeClusterQuarry` and `SAFE_QUARRY_DAMAGE_CALCULATOR#shouldBlockExplode` query `ArtilianConfig.isDestructiveTntAllowed()` live at detonation time. Stage 3 on `phase-1-stage-4-custom-tnts`.
- **Proof:** GameTest `TntSecurityProbes.p1_08_clusterBombletsRespectSafeConfigOnDetonation`. EXPLOITED (`EXPLOITED P1-08: block broken or altered at BlockPos{x=7, y=2, z=5}, found Block{minecraft:air}`) with config check bypassed; HELD with it on (`41/41` tests passing).

---

### P1-09 — Indirect ignition (redstone, chain blast, flaming arrow, dispenser) spawns vanilla TNT — FIXED
- **Severity:** High
- **Where:** `tnt/ArtilianTntBlock.java` (`onCaughtFire`, `wasExploded`, `registerDispenserBehaviors`)
- **Attack:** A player or contraption ignites a Custom TNT block via redstone, nearby explosion (`wasExploded`), flaming arrow (`onProjectileHit`), or a `DispenserBlock`.
- **Impact:** Inheriting vanilla `TntBlock#wasExploded` or missing `DispenserBlock` registration spawns vanilla `EntityType.TNT` (`PrimedTnt`), bypassing `allowDestructiveCustomTnt` completely.
- **Fix:** `ArtilianTntBlock` overrides `onCaughtFire`, `wasExploded`, and registers per-block `DispenserBlock` behaviors in `FMLCommonSetupEvent` so every path spawns `ArtilianPrimedTnt` (`artilian:primed_tnt`). Stage 3 on `phase-1-stage-4-custom-tnts`.
- **Proof:** GameTest `TntSecurityProbes.p1_09_indirectIgnitionNeverSpawnsVanillaTntOrBreaksBlocks`. EXPLOITED (`EXPLOITED P1-09: indirect ignition spawned non-Artilian TNT entity entity.minecraft.tnt`) when `wasExploded` delegated to `super.wasExploded`; HELD with override restored (`41/41` tests passing).

---

### P1-10 — Safe-blast TNTs or Quarry blasts break containers/safe terrain or harm Players/Chester when config is enabled — FIXED
- **Severity:** High
- **Where:** `tnt/ArtilianPrimedTnt.java` (`explodeParty`, `explodeBounce`, `explodeFrostNova`, `SAFE_QUARRY_DAMAGE_CALCULATOR`)
- **Attack:** With `allowDestructiveCustomTnt = true`, a player ignites Party, Bounce, Frost Nova, and Cluster Quarry TNTs near glass/planks, a `Chest` (`BlockEntity`), a survival `Player`, and `ChesterEntity`.
- **Impact:** If Party/Bounce/Frost Nova honored `allowDestructiveCustomTnt` or Quarry damaged chests/players/Chester, enabling Quarry mode would wreck chests or hurt players.
- **Fix:** Party, Bounce, and Frost Nova never call `Level#explode` with block destruction or player damage; `SAFE_QUARRY_DAMAGE_CALCULATOR` blocks `state.hasBlockEntity()` destruction and returns `false` in `shouldDamageEntity` for `Player` and `ChesterEntity`. Stage 3 on `phase-1-stage-4-custom-tnts`.
- **Proof:** GameTest `TntSecurityProbes.p1_10_safeBlastTntsNeverBreakBlocksEvenWhenConfigEnabled`. EXPLOITED (`EXPLOITED P1-10: floor block broken at BlockPos{x=7, y=1, z=7}, found Block{minecraft:air}`) when `explodeParty` called `Level#explode` under `isDestructiveTntAllowed()`; HELD with fix in place (`41/41` tests passing).

---

### P2-01 — Non-owner captures, commands, heals, or recalls another player's pet or Capture Crystal — FIXED
- **Severity:** High
- **Where:** `pet/PetService.java` (`tryCapturePet`, `useCaptureCrystal`, `feedBiomeTreat`), `pet/ArtilianPetEntity.java` (`toggleSitting`, `mobInteract`)
- **Attack:** Another player (e.g., Steve) uses an empty Capture Crystal on Alex's summoned Crystal Fox, shift-right-clicks to sit it, feeds it a Biome Treat, or uses Alex's filled Capture Crystal to recall or summon it.
- **Impact:** Without owner verification on both the pet entity and `CapturedPetData` on the crystal, a second player could steal, control, or recall someone else's companion.
- **Fix:** Both `ArtilianPetEntity` (`isOwner`) and `CapturedPetData` (`isOwnedBy`) enforce owner UUID matching server-side across capture, sit/follow, feeding, summon, and recall. Stage 2 on `phase-2-stage-3-pet-capture`.
- **Proof:** GameTest `PetSecurityProbes.p2_01_nonOwnerCannotCaptureStealOrRecallOthersPet`. EXPLOITED (`EXPLOITED P2-01: a non-owner recalled or stole from another player's Capture Crystal`) with `isOwnedBy` check bypassed in `PetService#useCaptureCrystal`; HELD with it on (`63/63` tests passing).

---

### P2-02 — Fatal damage kills a tamed pet permanently instead of fainting safely back into its Capture Crystal — FIXED
- **Severity:** High
- **Where:** `pet/ArtilianPetEntity.java` (`shouldFaintInsteadOfDie`, `actuallyHurt`, `die`), `pet/PetService.java` (`isNonLethalFaintingEnabled`, `faintPet`), `registry/ArtilianAttachments.java` (`PETS` with `copyOnDeath()`)
- **Attack:** A summoned Crystal Fox takes massive fatal combat/environmental damage (`500.0F` mobAttack) or its owner dies while the pet is resting.
- **Impact:** Without the non-lethal fainting guard and `copyOnDeath()` attachment persistence, kids permanently lose named/bonded pets in combat or on respawn.
- **Fix:** `ArtilianPetEntity#actuallyHurt` and `#die` intercept fatal damage before death when `PetService#isNonLethalFaintingEnabled()` is true, safely saving `fainted = true` + `100`-tick rest timer into both `PetRosterData` (`copyOnDeath()`) and the owner's `CaptureCrystalItem` with zero drops. Stage 2 on `phase-2-stage-3-pet-capture`.
- **Proof:** GameTest `PetSecurityProbes.p2_02_nonLethalFaintingSavesPetIntoCrystalInsteadOfDying`. EXPLOITED (`EXPLOITED P2-02: lethal damage killed the pet instead of fainting it safely into its Capture Crystal`) when `isNonLethalFaintingEnabled()` returned `false`; HELD with it on (`63/63` tests passing).

---

### P2-03 — Copied or out-of-inventory Capture Crystal duplicates an active pet or bypasses faint rest — FIXED
- **Severity:** Medium
- **Where:** `pet/PetService.java` (`useCaptureCrystal`, `reconcileWithRoster`), `pet/PetRosterData.java`, `pet/ArtilianPetEntity.java` (`discardIfOrphan`)
- **Attack:** A player clones a filled Capture Crystal (`crystalB = crystalA.copy()`) and uses `crystalB` while `crystalA`'s pet is active, or removes `crystalA` from inventory before the pet faints and re-uses the stale crystal snapshot.
- **Impact:** Without server-side `PetRosterData` reconciliation keyed by `petId`, stale or cloned crystals could spawn duplicate pet entities or bypass the faint rest window.
- **Fix:** `PetService#useCaptureCrystal` reconciles every crystal against `PetRosterData` (`petId -> activeEntityUuid, fainted, readyAtTick`) before acting, recalls active instances instead of spawning duplicates, and `ArtilianPetEntity#discardIfOrphan` removes any non-authoritative instance on tick. Stage 2 on `phase-2-stage-3-pet-capture`.
- **Proof:** GameTest `PetSecurityProbes.p2_03_clonedCrystalCannotDuplicateActivePet`. EXPLOITED (`EXPLOITED P2-03: out-of-inventory crystal bypassed faint rest and spawned a duplicate pet`) when `reconcileWithRoster` was bypassed; HELD with it on (`63/63` tests passing).

---

### P2-04 — Tamed pet battle AI targets or harms Players, Chester, villagers, friendly golems, or allied/tamed pets — FIXED
- **Severity:** High
- **Where:** `pet/PetService.java` (`isValidBattleTarget`, `isValidAutonomousBattleTarget`, `performElementalAttack`), `pet/ArtilianPetEntity.java` (`canAttack`, battle target goals)
- **Attack:** A summoned Crystal Fox stands next to another `Player` (`Steve`), `ChesterEntity`, `Villager`, `IronGolem`, tamed `Wolf`, befriended `CrystalFoxEntity`, and `ArmorStand` while provoked via owner-hurt (`setLastHurtByMob`) / owner-assist (`setLastHurtMob`), autonomous target scans, and direct `doHurtTarget`.
- **Impact:** Without unified friendly-entity exclusion across battle target acquisition and melee execution, co-op players or companions could injure siblings, Chester chests, village traders, or allied pets.
- **Fix:** `PetService#isValidBattleTarget` rejects all `Player`, `ChesterEntity`, `ArmorStand`, `AbstractVillager`, non-hostile `AbstractGolem`, tamed/befriended pets, and baby animals, enforced identically by `ArtilianPetEntity#canAttack`, target goals, and `PetService#performElementalAttack`. Stage 2 on `phase-2-stage-4-pet-battle-ai`.
- **Proof:** GameTest `PetSecurityProbes.p2_04_tamedPetNeverAttacksPlayersChesterVillagersOrAlliedPets`. EXPLOITED (`EXPLOITED P2-04: pet target filter allowed entity.artilian.chester`) when friendly entity checks were bypassed in `PetService#isValidBattleTarget`; HELD with checks restored (`68/68` tests passing).

---

### P2-05 — Sunbeam's sun-aura light replaces a real block or is left behind in the world — FIXED
- **Severity:** High
- **Where:** `pet/SunbeamEntity.java` (`updatePlacedLight`, `clearPlacedLight`, `remove`)
- **Attack:** Sunbeam moves its chest over a solid block, or is removed from the world (recalled, fainted, unloaded, discarded) while its light block is still placed.
- **Impact:** Without the air check, the aura would overwrite terrain, floors, or builds with `minecraft:light`; without the removal cleanup, it would leave stray permanent light blocks in the world.
- **Fix:** `updatePlacedLight()` places a level-15 `minecraft:light` only when the chest target `isAir()`, tracks just that one `BlockPos`, and clears it first whenever the target changes. `clearPlacedLight()` removes the block only if it is still `Blocks.LIGHT`, and `remove(RemovalReason)` clears it on every removal path. The position is saved with the entity (`SunbeamPlacedLight`), so a Sunbeam saved while lit (server stop, chunk unload) still clears its old light after reload.
- **Proof:** GameTest `PetRosterGameTests.sunbeamLightOnlyReplacesAirAndIsRemovedWithIt` (failure messages begin `EXPLOITED P2-05:`). EXPLOITED (`EXPLOITED P2-05: sun aura replaced a real block`, `forgot its light ... would orphan it on reload`, `light block left behind`); HELD with the air check, NBT persistence, and removal cleanup in place.

---

### P3-01 — Boss Altar spam summons many bosses or eats summon items — FIXED
- **Severity:** Medium
- **Where:** `boss/BossAltarBlockEntity.java` (`isBusy`, `trySummon`), `boss/BossAltarBlock.java` (`useItemOn`)
- **Attack:** A player on a LAN world holds right-click on a Boss Altar with a stack of summon items (20 Golem Cores in 20 ticks), or uses the altar again while its boss is still alive.
- **Impact:** Without a one-boss-per-altar rule, every click starts or restarts a summon: the stack is drained for nothing, and with the countdown check also gone, bosses pile up until the server stalls.
- **Fix:** `BossAltarBlockEntity#isBusy` is true while a countdown runs or while the altar's stored boss UUID resolves to a living, loaded entity. `#trySummon` checks it before touching the stack and sends `message.artilian.boss_altar.busy` instead. The altar frees itself when its boss dies or is removed, so rematches work. Commit `Boss Framework Stage 3` on `phase-3-stage-1-boss-framework`.
- **Proof:** GameTest `BossSecurityProbes.p3_01_altarSpamSummonsOneBoss`. EXPLOITED (`EXPLOITED P3-01: altar spam ate 20 Golem Cores for one boss`) with `isBusy` forced to `false`, and again with the stack consumed before the busy check; HELD with the control on (`116/116` tests passing). With `isBusy` off, each click restarts the countdown, so the spam drains the stack rather than stacking bosses; the probe asserts both the boss count and the core count.

---

### P3-02 — Crystal Colossus attacks break world/altar blocks or harm Chester — FIXED
- **Severity:** High
- **Where:** `boss/ArtilianBossEntity.java` (`impact`), `boss/CrystalColossusEntity.java` (`onTelegraphImpact`)
- **Attack:** Under `mobGriefing = true` and `allowDestructiveCustomTnt = true`, the Crystal Colossus fires `CRYSTAL_QUAKE`, `STARLIGHT_SPIRE` targeted directly onto a player's `ChesterEntity` beside a `Boss Altar` and `Chest`, and Overcharged `PRISM_NOVA` covering `Glass` and `Stone`.
- **Impact:** If any telegraphed boss attack used `Level#explode` with block interaction or omitted the `ChesterEntity` exclusion in `impact`, boss fights at an arena or base would break Boss Altars/chests/builds and injure Chester.
- **Fix:** `ArtilianBossEntity#impact` explicitly skips `ChesterEntity` and applies direct elemental damage only, and `CrystalColossusEntity#onTelegraphImpact` emits particles, sounds, mild knockback, and status effects without any `Level#explode` or block mutation. Phase 3 Stage 2 (`Crystal Colossus Stage 2`) on `phase-3-stage-2-crystal-colossus`.
- **Proof:** GameTest `BossSecurityProbes.p3_02_crystalColossusNeverBreaksBlocksOrAltarOrHarmsChester`. EXPLOITED (`EXPLOITED P3-02: Crystal Colossus destroyed or altered Chest`) when `Level.ExplosionInteraction.MOB` was injected into `CrystalColossusEntity#onTelegraphImpact`; HELD with the control on (`145/145` tests passing).

---

### P3-03 — Captain Brimstone attacks break world/altar blocks, ignite terrain, or harm Chester — FIXED
- **Severity:** High
- **Where:** `boss/ArtilianBossEntity.java` (`impact`), `boss/CaptainBrimstoneEntity.java` (`onTelegraphImpact`)
- **Attack:** Under `mobGriefing = true` and `allowDestructiveCustomTnt = true`, Captain Brimstone fires `POWDER_KEG_TOSS` targeted directly onto a player's `ChesterEntity` beside a `Boss Altar`, `Chest`, and `Emberwood Planks`, followed by `CUTLASS_CLEAVE` and Broadside `BROADSIDE_BARRAGE`.
- **Impact:** If any Fire/explosive boss attack used `Level#explode` with `fire=true` / block interaction or omitted the `ChesterEntity` exclusion in `impact`, boss fights at Brimstone Bastion or a player's base would break Boss Altars/chests, ignite wooden decks, and injure Chester.
- **Fix:** `ArtilianBossEntity#impact` explicitly skips `ChesterEntity` and applies direct elemental damage only, and `CaptainBrimstoneEntity#onTelegraphImpact` emits particles, sounds, mild knockback, and entity-only ignite/weakness effects without any `Level#explode` or block/fire placement. Phase 3 Stage 3 (`phase-3-stage-3-captain-brimstone`).
- **Proof:** GameTest `BossSecurityProbes.p3_03_captainBrimstoneNeverBreaksBlocksOrAltarOrIgnitesTerrainOrHarmsChester`. EXPLOITED when `Level.ExplosionInteraction.MOB` (`fire=true`) was injected into `CaptainBrimstoneEntity#onTelegraphImpact`; HELD with the control on (`153/153` tests passing).

---

### P3-04 — Tier 3 Staves and Brimstone Meteor TNT bypass kid-safe targeting or `allowDestructiveCustomTnt` — FIXED
- **Severity:** High
- **Where:** `mana/ManaService.java` (`castPrismNovaStaff`, `castBrimstoneMeteorStaff`), `tnt/ArtilianPrimedTnt.java` (`explodeStarlightGravity`, `explodeBrimstoneMeteor`, `SAFE_QUARRY_DAMAGE_CALCULATOR`)
- **Attack:** Under default config (`allowDestructiveCustomTnt = false`), a player casts `Prism Nova Staff` or detonates `Brimstone Meteor TNT` inside an arena containing Glass/Oak Planks, a `Chest`, a `Player`, `ChesterEntity`, a `Villager`, a tamed `CrystalFoxEntity`, and a hostile `Zombie`.
- **Impact:** Without `SAFE_QUARRY_DAMAGE_CALCULATOR`, `allowDestructiveCustomTnt` enforcement, and `KidSafeTargets.isValidOffensiveTarget`, Tier 3 Staves and Boss TNTs would destroy player bases/chests and injure players, Chester, villagers, and tamed pets.
- **Fix:** `ManaService` filters all offensive AoEs via `KidSafeTargets.isValidOffensiveTarget` with zero block interaction or fire placement; `ArtilianPrimedTnt#explodeBrimstoneMeteor` uses `SAFE_QUARRY_DAMAGE_CALCULATOR` and `Level.ExplosionInteraction.NONE` when `allowDestructiveCustomTnt` is `false` (and `fire = false`), while `explodeStarlightGravity` is non-destructive and filters via `KidSafeTargets`. Phase 3 Stage 4 (`phase-3-stage-4-tier-3-arsenal`).
- **Proof:** GameTest `TntSecurityProbes.p3_04_tier3StavesAndBrimstoneTntRespectKidSafeAndDestructiveConfig`. EXPLOITED when `SAFE_QUARRY_DAMAGE_CALCULATOR` was replaced with `null` and `Level.ExplosionInteraction.TNT` was forced on `Brimstone Meteor TNT`; HELD with the controls on (`162/162` tests passing).

---

### P4-01 — Gazing Portal destination spawns players in void, solid rock, or without a return portal — FIXED
- **Severity:** High
- **Where:** `dimension/GazingPortalBlock.java` (`createReturnPortalWithPlatform`, `findSafeSurfaceY`, `getPortalDestination`)
- **Attack:** A player steps into a Gazing Portal targeting coordinates in `artilian:eye_realm` (or `Level.OVERWORLD`) where no return portal exists yet, including void-low Y hints (`Y = -100`).
- **Impact:** Without clamped safe surface Y, a cleared headspace, a `5x5` landing pad, and placing the frame before the interior with flag `18`, the return portal collapsed mid-build (`updateShape`) or could strand/suffocate players.
- **Fix:** `findSafeSurfaceY` clamps above `minBuildHeight + 8`, `createReturnPortalWithPlatform` builds a `5x5` `Starlight Slate` landing pad, clears a `5x5x5` air pocket, places the `4x5` frame edges first, and fills the `2x3` `Gazing Portal` interior with flag `18`. Phase 4 Stage 1 (`phase-4-stage-1-eye-realm-portal`).
- **Proof:** GameTest `EyeRealmPortalGameTests.p4_01_gazingPortalArrivalIsAlwaysSafeAndCreatesLandingPad`. EXPLOITED (`P4-01: Arrival block must be GAZING_PORTAL`) when portal interior was placed with flag `3` before the top frame completed; HELD with frame-first + flag `18` (`169/169` tests passing).

---

### P5-01 — Primal Portal destination spawns players in void, solid rock, or without a return portal — FIXED
- **Severity:** High
- **Where:** `dimension/PrimalPortalBlock.java` (`createReturnPortalWithPlatform`, `getPortalDestination`), `dimension/PrimalPortalEvents.java` (`tryTransformIfDoubloonInNetherPortal`, called `tryTransformIfBossDropInNetherPortal` until One Road step 2)
- **Attack:** A player throws a non-boss-drop item into a Nether Portal, or steps into a Primal Portal targeting `artilian:dragon_jungle` (or `Level.OVERWORLD`) where no return portal exists yet, including void-low Y hints (`Y = -100`).
- **Impact:** Without the `artilian:boss_drops` tag guard, any junk item would convert Nether Portals; without clamped safe surface Y, cleared headspace, a `5x5` Moss Block landing pad, and frame-first + flag `18` placement, the return portal could collapse or strand players.
- **Fix:** `PrimalPortalEvents` enforces `ArtilianTags.Items.BOSS_DROPS`, and `PrimalPortalBlock#createReturnPortalWithPlatform` reuses `GazingPortalBlock#findSafeSurfaceY`, builds a `5x5` `Moss Block` landing pad, clears a `5x5x5` air pocket, places the `4x5` `Obsidian` frame edges first, and fills the `2x3` `Primal Portal` interior with flag `18`. Phase 5 Stage 1 (`phase-5-stage-1-dragon-jungle-portal`).
- **Proof:** GameTests `DragonJunglePortalGameTests.nonBossDropItemInNetherPortalDoesNotTransformPortal` & `p5_01_primalPortalArrivalIsAlwaysSafeAndCreatesLandingPad`. Red-proof: removed `BOSS_DROPS` tag check → `nonbossdropiteminnetherportaldoesnottransformportal` failed; HELD with controls on (`194/194` tests passing).
- **Update 2026-12-25 (One Road step 2):** The guard is now narrower: only a Brimstone Doubloon converts a portal. The other boss trophies stay in the portal instead of travelling to the Nether, and ordinary items travel as usual. Tests: `RealmGateGameTests.onlyABrimstoneDoubloonOpensTheDragonJungle` and `ordinaryItemsStillTravelThroughNetherPortals`, both seen red.

---

### P5-02 — Dragonfire Mega TNT bypasses `allowDestructiveCustomTnt` or kid-safe targeting — FIXED
- **Severity:** High
- **Where:** `tnt/ArtilianPrimedTnt.java` (`explodeDragonfireMega`, `SAFE_QUARRY_DAMAGE_CALCULATOR`)
- **Attack:** Under default config (`allowDestructiveCustomTnt = false`), a player detonates `Dragonfire Mega TNT` inside an arena containing Glass/Oak Planks, Stone, a `Chest`, a `Player`, `ChesterEntity`, a `Villager`, a tamed `CrystalFoxEntity`, and a hostile `Zombie`.
- **Impact:** Without `SAFE_QUARRY_DAMAGE_CALCULATOR` and `allowDestructiveCustomTnt` enforcement, Dragonfire Mega TNT would destroy player bases/chests and injure players, Chester, villagers, and tamed pets.
- **Fix:** `ArtilianPrimedTnt#explodeDragonfireMega` uses `SAFE_QUARRY_DAMAGE_CALCULATOR` and `Level.ExplosionInteraction.NONE` when `allowDestructiveCustomTnt` is `false` (and `fire = false`), while filtering bonus dragonfire blast damage via `KidSafeTargets.isValidOffensiveTarget`. Phase 5 Stage 7 (`phase-5-stage-7-dragonscale-gear-mega-tnt`).
- **Proof:** GameTest `TntSecurityProbes.p5_02_dragonfireMegaTntHonorsDestructiveConfigAndKidSafeTargets`. EXPLOITED (`p5_02_dragonfiremegatnthonorsdestructiveconfigandkidsafetargets` failed) when `SAFE_QUARRY_DAMAGE_CALCULATOR` was replaced with `null` and `Level.ExplosionInteraction.TNT` was forced; HELD with the controls on (`218/218` tests passing).

---

### P6-01 — Phase 6 abilities bypass `KidSafeTargets` (befriended pets), `PetSignatureAbilities` primary-target guard, or `BlockEntity`/owner safety — FIXED
- **Severity:** High
- **Where:** `safety/KidSafeTargets.java` (`isValidOffensiveTarget`), `pet/PetSignatureAbilities.java` (`triggerSignature`), `pet/PetWhistleItem.java`, `gear/*Abilities.java`, `gear/ArmorSetBonuses.java`
- **Attack:**
  1. A player casts Phase 6 weapon/tool or armor AoE abilities next to a **befriended, uncaptured `CanopyDragonlingEntity`** (hatched from an egg with `MAX_AFFINITY` and no `ownerUUID` yet) alongside another `Player`, `ChesterEntity`, `Villager`, `IronGolem`, tamed `Wolf`, tamed `CrystalFoxEntity`, and baby `Sheep`.
  2. A caller invokes `PetSignatureAbilities.triggerSignature` directly with a kid-safe entity (`Player`, `Villager`, befriended dragonling) as the primary `target`, or a non-owner uses `PetWhistleItem` on another player's pet.
  3. Block-interacting Phase 6 skills (`Solar Flare`, `Sun-Bridge`, `Vein Pulse`, `Magma-Sieve Smelt`, `Dragon Bore`, `Canopy Fell`, `Terra Rake`) target or border a `Chest` (`BlockEntity`) or `Obsidian`.
- **Impact:** Without the `ArtilianPetEntity` `isTamed() || isBefriended()` check in `KidSafeTargets#isValidOffensiveTarget`, uncaptured befriended dragonlings lacked an `ownerUUID` and could be harmed by AoEs; without the primary-target guard in `PetSignatureAbilities#triggerSignature`, direct signature calls (e.g. `ShadowWispEntity` *Umbral Siphon*) could harm or debuff a kid-safe target.
- **Fix:** Added `ArtilianPetEntity` (`pet.isTamed() || pet.isBefriended()`) exclusion to `KidSafeTargets#isValidOffensiveTarget`, added `PetService.isValidBattleTarget(owner, target)` guard at the entry of `PetSignatureAbilities#triggerSignature`, and verified all Phase 6 weapon/tool, armor, pet, and block-safety controls in `Phase6SecurityProbes`. Phase 6 Stage 4 (`phase-6-stage-4-balance-security-audit`).
- **Proof:** GameTests in `Phase6SecurityProbes` (`4` probes). Red-proof #1: commented out `ArtilianPetEntity` check in `KidSafeTargets#isValidOffensiveTarget` → `p6_01_weaponandtoolabilitiesspareallkidsafetargetsandbefriendedpets` & `p6_01_armorsetbonusesspareallkidsafetargetsandplaceaironlylight` failed (exit 2). Red-proof #2: commented out `PetService.isValidBattleTarget` guard in `PetSignatureAbilities#triggerSignature` → `p6_01_petsignaturesandwhistleenforcekidsafeandowneronlycontrols` failed (exit 1). HELD with all controls restored (`284/284` tests passing).

---

### P7-01 — Co-op Player Locator exposes spectators or ignores config kill-switch / sneak-hide toggle — FIXED
- **Severity:** Medium
- **Where:** `locator/PlayerLocatorService.java` (`buildSnapshotFor`), `config/ArtilianConfig.java` (`ENABLE_PLAYER_LOCATOR`, `HIDE_SNEAKING_PLAYERS_ON_LOCATOR`)
- **Attack:** A survival player receives locator snapshots while a spectator is online, while `enablePlayerLocator = false`, or while a player is sneaking with `hideSneakingPlayersOnLocator = true`.
- **Impact:** Without server-side filtering in `PlayerLocatorService#buildSnapshotFor`, spectators would be revealed to survival players and the config kill-switch or hide-and-seek sneak toggle would be ignored.
- **Fix:** `PlayerLocatorService#buildSnapshotFor` enforces `ArtilianConfig.isPlayerLocatorEnabled()`, excludes `other.isSpectator() && !viewer.isSpectator()`, and excludes `other.isShiftKeyDown()` when `ArtilianConfig.isHideSneakingPlayersOnLocator()` is `true`; the client HUD (`PlayerLocatorHudOverlay`) is strictly read-only. Phase 7 Stage 2 (`phase-7-stage-2-player-locator`).
- **Proof:** GameTests in `PlayerLocatorGameTests` (`spectatorsHiddenFromSurvivalPlayers`, `configKillSwitchDisablesLocatorSnapshots`, `optionalSneakHidingRespectsConfigToggle`). Red-proof: bypassed all 3 guards in `PlayerLocatorService#buildSnapshotFor` → all 3 tests failed (`runGameTestServer` exit 3); HELD with all controls restored (`298/298` tests passing).

---

### P7-02 — Co-op Quest Board allows duplicate, uncompleted, stale-instance, or spectator reward claims — FIXED
- **Severity:** Medium
- **Where:** `quest/QuestBoardService.java` (`tryClaimReward`), `quest/QuestActionPayload.java` (`handleOnServer`), `quest/QuestBoardSavedData.java` (`ActiveQuestSlot#claimedBy`)
- **Attack:** A player sends a `QuestActionPayload` (or triggers `tryClaimReward`) for an uncompleted quest, with a stale/forged `instanceId`, while in Spectator mode, or twice for the same completed `instanceId`.
- **Impact:** Without server-side `instanceId`, progress, spectator, and `claimedBy` UUID checks, players could duplicate Biome Treats, Capture Crystals, Adventure Badges, or custom TNTs.
- **Fix:** `QuestBoardService#tryClaimReward` enforces `!player.isSpectator()`, valid `slotIndex`, `slot.instanceId() == expectedInstanceId`, `slot.progress() >= def.targetCount()`, and `!slot.claimedBy().contains(player.getUUID())` before granting rewards. Phase 7 Stage 5 (`phase-7-stage-5-quest-board`).
- **Update 2026-12-23:** Rewards are now also paid without a claim when a finished quest leaves the board (`payUnclaimedRewards`, `deliverOwedRewards`; see `QA-14`). It only runs for completed quests, marks each player as claimed before paying, and removes an owed reward before handing it over, so nobody is paid twice. HELD: `questSwapPaysSiblingsWhoHaveNotClaimed`, `questSwapOfUnfinishedQuestPaysNobody` (red with the completed check off).
- **Proof:** GameTest `QuestBoardGameTests.p7_02_claimValidationPreventsUncompletedDuplicateStaleAndSpectatorClaims`. Red-proof: bypassed `slot.claimedBy().contains(player.getUUID())` in `QuestBoardService#tryClaimReward` → `p7_02_claimvalidationpreventsuncompletedduplicatestaleandspectatorclaims` failed (`runGameTestServer` exit 1); HELD with all controls restored (`312/312` tests passing).

---

### P8-01 — Pet Battle Arena sparring knockout triggers lethal death, fainted crystal cooldown, or bystander harm — FIXED
- **Severity:** High
- **Where:** `pet/PetSparringService.java` (`isSparringProtectionEnabled`, `onSparPetKnockedOut`, `restoreAfterSpar`), `pet/ArtilianPetEntity.java` (`actuallyHurt`, `die`), `pet/PetService.java` (`isValidCombatTargetForPet`), `pet/PetSignatureAbilities.java` (`findValidHostiles`), `safety/KidSafeTargets.java`
- **Attack:** Two tamed pets (`CrystalFoxEntity` and `EmberDrakeEntity`) enter an active Pet Battle Arena spar while a bystander `Player`, `ChesterEntity`, `Villager`, and non-sparring `GalecornEntity` stand beside the ring, and one sparring pet takes `200.0F` lethal damage or signature AoE attacks.
- **Impact:** Without sparring knockout interception before `PetService.faintPet`, a knocked-out sparring pet would be removed into a fainted Capture Crystal cooldown (`PetRosterData.fainted = true`, `readyAtTick > 0`); without strict `sparOpponent` filtering in `PetSignatureAbilities#findValidHostiles`, AoE signatures could hit bystanders.
- **Fix:** `ArtilianPetEntity#actuallyHurt` and `#die` intercept knockouts while `isSparring() && PetSparringService.isSparringProtectionEnabled()` before normal fainting, calling `PetSparringService#onSparPetKnockedOut` to heal both pets to `getMaxHealth()`, clear fire/negative effects, sync healthy snapshots to `PetRosterData` and `CaptureCrystalItem`, award friendly spar XP/friendship, and reset the arena to `IDLE`. `PetSignatureAbilities#findValidHostiles` restricts AoE/chain hits to the registered `sparOpponent` only, and `KidSafeTargets` / `PetService#isValidBattleTarget` remain strictly unchanged. Phase 8 Stage 4 (`phase-8-stage-4-pet-battle-arena`).
- **Proof:** GameTests `PetBattleArenaGameTests.p8_01_sparringKnockoutNeverCausesFaintCrystalCooldownOrItemLoss` and `sparringSignaturesAndCombatSpareBystandersPlayersAndChester`. Red-proof #1: returned `false` in `PetSparringService.isSparringProtectionEnabled()` → `p8_01_sparringknockoutnevercausesfaintcrystalcooldownoritemloss` failed (`EXPLOITED P8-01: Sparring knockout removed or killed Alex's pet`, `runGameTestServer` exit 3); HELD with control restored (`332/332` tests passing).

---

### P9-01 — Non-owners can apply Chester upgrades/cosmetics, toggle magnet, or hijack another player's dropped items — FIXED
- **Severity:** High
- **Where:** `chester/ChesterUpgrades.java` (`tryApplyUpgradeOrCosmetic`, `tryToggleMagnet`, `tickPickupMagnet`), `chester/ChesterEntity.java` (`mobInteract`, `createMenu`), `chester/ChesterData.java` (`resizePreservingItems`)
- **Attack:** A non-owner (`Steve`) attempts to apply a `Chester Pouch Upgrade`, `Chester Magnet Charm`, `Chester Wizard Hat`, or `Dragonscale Chester Paint` to `Alex`'s Chester, or `Shift + Right-Click`s to toggle `Alex`'s pickup magnet, or drops an item with `ItemEntity#setTarget(steve.getUUID())` beside `Alex`'s magnet-active Chester.
- **Impact:** Without owner-only checks in `ChesterUpgrades` and `ItemEntity#getTarget()` filtering in `tickPickupMagnet`, another player could alter `Alex`'s Chester upgrades/cosmetics/magnet state or have `Alex`'s Chester vacuum items targeted to `Steve`.
- **Fix:** `ChesterUpgrades#tryApplyUpgradeOrCosmetic` and `#tryToggleMagnet` enforce `chester.isOwner(player)` at entry, `ChesterEntity#mobInteract` keeps `!this.isOwner(player)` at the top, and `ChesterUpgrades#tickPickupMagnet` requires `(item.getTarget() == null || ownerId.equals(item.getTarget()))` while skipping sleeping Chesters and out-of-range owners. Phase 9 Stage 1 (`phase-9-stage-1-chester-upgrades`).
- **Proof:** GameTest `ChesterUpgradesGameTests.p9_01_nonOwnerCannotApplyUpgradesToggleMagnetChangeCosmeticsOrHijackMagnet`. Red-proof #2: bypassed `if (!chester.isOwner(player)) return false;` in `ChesterUpgrades#tryApplyUpgradeOrCosmetic` → `p9_01_nonownercannotapplyupgradestogglemagnetchangecosmeticsorhijackmagnet` failed (`runGameTestServer` exit 1); HELD with guard restored (`339/339` tests passing).

---

### P9-02 — New Phase 9 staves/wands bypass `KidSafeTargets` (including befriended uncaptured pets) or break world/chest blocks — FIXED
- **Severity:** High
- **Where:** `mana/ManaService.java` (`castFrostBlossomStaff`, `castBubbleBounceWand`, `castStarfallLanternStaff`, `castStarlightVortexStaff`), `safety/KidSafeTargets.java` (`isValidOffensiveTarget`)
- **Attack:** A player casts all 4 new staves (`Frost Blossom Staff`, `Bubble Bounce Wand`, `Starfall Lantern Staff`, `Starlight Vortex Staff`) inside an arena containing `Glass` & `Chest` blocks, an ally `Player`, `ChesterEntity`, `Villager`, `IronGolem`, tamed `Wolf`, tamed `CrystalFoxEntity`, befriended uncaptured `CanopyDragonlingEntity`, baby `Sheep`, and a hostile `Zombie`.
- **Impact:** Without `ManaService#isValidOffensiveTarget` (`KidSafeTargets.isValidOffensiveTarget`) filtering on every offensive spell and zero-block-griefing particle/sound execution, AoE/pull/levitation spells would injure or debuff players, Chester, villagers, golems, tamed/befriended pets, or baby animals, or damage player builds.
- **Fix:** Every new offensive spell in `ManaService` filters targets through `isValidOffensiveTarget(caster, e)` (`KidSafeTargets`), `Bubble Bounce Wand`'s ally jump/slow-falling buff filters through `isValidHealingTarget`, and all 4 spells use particles/sounds/direct entity effects with zero block placement or block breaking. Phase 9 Stage 2 (`phase-9-stage-2-magic-expansion`).
- **Proof:** GameTest `MagicExpansionGameTests.p9_02_allNewStavesStrictlyRespectKidSafeTargetsAndZeroBlockGriefing`. Red-proof #2: replaced `isValidOffensiveTarget(caster, e)` with `e != caster` in `ManaService#castFrostBlossomStaff` → `p9_02_allnewstavesstrictlyrespectkidsafetargetsandzeroblockgriefing` & `frostblossomandbubblebouncespellsworkandprotectallies` failed (`runGameTestServer` exit 2); HELD with guard restored (`344/344` tests passing).

---

### P9-03 — Base decor displays leak items to hoppers, allow spectator/non-owner tampering, or dupe/lose items on break — FIXED
- **Severity:** High
- **Where:** `decor/TrophyPedestalBlockEntity.java`, `decor/DisplayRackBlockEntity.java`, `decor/PetRestBlockEntity.java`, `decor/TrophyPedestalBlock.java`, `decor/DisplayRackBlock.java`
- **Attack:** A hopper is placed under an occupied `TrophyPedestalBlock` or `DisplayRackBlock` (or `Capabilities.ItemHandler.BLOCK` is queried); a spectator interacts with displays; a non-owner (`Steve`) attempts to evict or hijack `Alex`'s resting pet on `PetBedBlock` / `PetPerchBlock`; or an occupied display block is broken.
- **Impact:** Without capability omission, hoppers could drain trophies/weapons/armor; without spectator and owner-only pet rest gates, spectators or other players could tamper with displays or release another player's resting pet; without `onRemove` drop cleanup, stored items could be lost or duplicated.
- **Fix:** `TrophyPedestalBlockEntity` and `DisplayRackBlockEntity` do not implement `Container` and expose no `IItemHandler` capability; all `handleInteract` methods reject `player.isSpectator()`; `PetRestBlockEntity#handleInteract` enforces `assignedOwnerUuid.equals(player.getUUID())`; and `TrophyPedestalBlock#onRemove` / `DisplayRackBlock#onRemove` drop each stored item exactly once and clear internal slots. Phase 9 Stage 3 (`phase-9-stage-3-base-decor`).
- **Proof:** GameTest `BaseDecorGameTests.p9_03_baseDecorEnforcesHopperImmunitySpectatorGateBreakIntegrityAndPetOwnerProtection`. Red-proof #2: bypassed `assignedOwnerUuid` owner check in `PetRestBlockEntity#handleInteract` → `p9_03_basedecorenforceshopperimmunityspectatorgatebreakintegrityandpetownerprotection` failed (`runGameTestServer` exit 1); HELD with guard restored (`349/349` tests passing).

---

### P10-01 — Non-owners can pilot/dock/customize another player's Mech, duplicate Mechs on deploy/recall, or drain the Mech Assembly Bay via hoppers — FIXED
- **Severity:** High
- **Where:** `mech/MechService.java` (`canPilot`, `canCustomizeOrDock`, `deployMech`, `foldMech`, `tryEquipModule`, `trySetCoopShared`), `mech/ArtilianMechEntity.java` (`mobInteract`), `mech/MechBayBlock.java` (`useWithoutItem`), `mech/MechBayBlockEntity.java`
- **Attack:** A non-owner (`Steve`) attempts to pilot or fold `Alex`'s deployed `ArtilianMechEntity` while `coopShared = false` (and attempts to fold/customize even when `coopShared = true`), a spectator attempts to pilot or interact with `MechBayBlock`, `deployMech` is invoked repeatedly while an active mech already exists in the world, or a hopper is placed beneath `MechBayBlock` and `Capabilities.ItemHandler.BLOCK` is queried.
- **Impact:** Without owner-only checks and `findActiveMech` anti-duplication scanning across all server levels, non-owners could hijack or dock another player's mech, spectators could tamper with the bay/mech, repeated deploys could clone mechs, or pipes could probe the assembly bay.
- **Fix:** `MechService#canPilot` restricts piloting to the owner unless `coopShared` is explicitly enabled; `MechService#canCustomizeOrDock` strictly enforces `mech.isOwner(player)` for folding and customization; spectators are rejected at all entry points; `MechService#deployMech` scans all `ServerLevel`s via `findActiveMech` and refuses to spawn a second entity; and `MechBayBlockEntity` does not implement `Container` and exposes no `IItemHandler` capability. Phase 10 Stage 1 (`phase-10-stage-1-mech-assembly-bay`).
- **Proof:** GameTests `MechAssemblyBayGameTests.p10_01_ownerOnlyPilotingCustomizationAndCoopShareToggle` and `p10_01_antiDuplicationOnRecallDeployAndHopperImmunity`. Red-proof #1: bypassed `existing != null` check in `MechService#deployMech` → `p10_01_antiduplicationonrecalldeployandhopperimmunity` failed (`runGameTestServer` exit 1). Red-proof #2: bypassed owner/`coopShared` check in `MechService#canPilot` → `p10_01_owneronlypilotingcustomizationandcoopsharetoggle` failed (`runGameTestServer` exit 1); HELD with both guards restored (`356/356` tests passing).

---

### P10-02 — Lethal Mech damage destroys the Mech/modules or drops the pilot to fall death from the 9-block cockpit — FIXED
- **Severity:** High
- **Where:** `mech/MechMobility.java` (`applySafeEjectProtection`, `triggerStompShockwave`), `mech/MechService.java` (`emergencyFold`), `mech/ArtilianMechEntity.java` (`actuallyHurt`, `die`, `removePassenger`, `causeFallDamage`)
- **Attack:** A pilot rides a customized `ArtilianMechEntity` (`starlight_teal` paint + `hover_jets` legs) with `fallDistance = 24.0F` and the mech takes lethal `500.0F` magic damage (or the pilot dismounts normally from the 9-block-tall chest cockpit); meanwhile, Stomp Striders shockwave triggers near a `Villager` and `ChesterEntity`.
- **Impact:** Without non-lethal shutdown (`actuallyHurt` / `die` → `emergencyFold`), player-bound `MechHangarData` persistence, and `applySafeEjectProtection`, lethal damage would destroy a player's assembled mech/modules and drop pilots from the `y = 5.6` cockpit; without `KidSafeTargets.isValidOffensiveTarget`, Stomp Striders shockwaves would injure villagers or Chester.
- **Fix:** `ArtilianMechEntity` overrides `causeFallDamage` (zero fall damage) and intercepts lethal damage in `actuallyHurt` / `die` to call `MechService#emergencyFold`, which preserves all modules in `MechHangarData`, recovers `25%` integrity, folds the mech back to the Recall Beacon, and applies `MechMobility#applySafeEjectProtection` (`fallDistance = 0`, `Slow Falling`, and `Damage Resistance`). Normal dismounts in `removePassenger` also trigger `applySafeEjectProtection`, and `triggerStompShockwave` filters all targets via `KidSafeTargets.isValidOffensiveTarget`. Phase 10 Stage 2 (`phase-10-stage-2-mech-piloting-mobility`).
- **Proof:** GameTests `MechPilotingMobilityGameTests.p10_02_nonLethalShutdownSafeEjectAndZeroLostParts` and `stompStridersBoostStepHeightAndTriggerKidSafeShockwave`. Red-proof #1: disabled `MechMobility#isSafeEjectEnabled()` → `p10_02_nonlethalshutdownsafeejectandzerolostparts` and `normaldismountgrantssafeejectprotectionfromgiantcockpit` failed (`runGameTestServer` exit 2). Red-proof #2: disabled `MechMobility#isMobilityModulesEnabled()` → `stompstridersbooststepheightandtriggerkidsafeshockwave`, `hoverjetsclimbconsumeenergyandsafeglidewhendepleted`, and `aquatreadswaterstrideandpilotwaterbreathing` failed (`runGameTestServer` exit 3); HELD with both controls restored (`361/361` tests passing).

---

### P10-03 — Mech Arm Modules bypass `KidSafeTargets`, `BlockEntity` protection, `allowMechTerrainMining`, or item-target ownership — FIXED
- **Severity:** High
- **Where:** `mech/MechArmModules.java` (`fireArm`, `fireStandardFist`, `fireSunsteelShield`, `fireStarlightPlasma`, `firePrismaticDrill`, `fireGrappleMagnetClaw`, `fireDragonfireFrostBlaster`), `config/ArtilianConfig.java` (`ALLOW_MECH_TERRAIN_MINING`), `mech/MechArmFirePayload.java`
- **Attack:** A pilot fires Mech combat arms (`Standard Gauntlet`, `Starlight Plasma Cannon`, `Dragonfire / Frost Blaster`) inside an arena containing `Glass` & `Chest` blocks, an ally `Player`, `Villager`, `IronGolem`, baby `Sheep`, tamed `Wolf`, tamed `CrystalFoxEntity`, befriended uncaptured `CanopyDragonlingEntity`, `ChesterEntity`, and a hostile `Zombie`; fires `Prismatic Drill Arm` at `Stone` + `Chest` (`BlockEntity`) under default `allowMechTerrainMining = false` and opt-in `true`; and fires `Grapple / Magnet Claw` near another player's targeted `ItemEntity`.
- **Impact:** Without `KidSafeTargets.isValidOffensiveTarget` filtering across every offensive arm, Mech attacks could injure allies, Chester, villagers, golems, or tamed/befriended pets; without `ALLOW_MECH_TERRAIN_MINING` (default `false`) and `level.getBlockEntity(pos) == null` checks, the Prismatic Drill Arm could break family builds or chests; without `ItemEntity#getTarget()` checks, the Magnet Claw could hijack another player's loot.
- **Fix:** Every offensive arm in `MechArmModules` filters targets via `KidSafeTargets.isValidOffensiveTarget(pilot, target)` with zero block griefing; `firePrismaticDrill` enforces `ArtilianConfig.isMechTerrainMiningAllowed()` (default `false`) and skips all `BlockEntity`s, fluids, and unbreakable/obsidian-hard blocks (`destroySpeed < 0 || >= 50`); `fireGrappleMagnetClaw` skips items targeted to other players; and `MechArmFirePayload` validates `mech.getControllingPassenger() == player` server-side. Phase 10 Stage 3 (`phase-10-stage-3-mech-arms`).
- **Proof:** GameTests `MechArmModulesGameTests.p10_03_allCombatArmsStrictlyFilterKidSafeTargetsAndZeroBlockGriefing` and `p10_03_prismaticDrillRespectsMiningConfigAndProtectsBlockEntities`. Red-proof #1: returned `false` in `MechArmModules#isArmModulesEnabled()` → `4` arm module tests failed (`runGameTestServer` exit 4). Red-proof #2: bypassed `!ArtilianConfig.isMechTerrainMiningAllowed()` in `MechArmModules#firePrismaticDrill` → `p10_03_prismaticdrillrespectsminingconfigandprotectsblockentities` failed (`runGameTestServer` exit 1). Red-proof #3: bypassed `KidSafeTargets.isValidOffensiveTarget(pilot, target)` in `MechArmModules#fireStandardFist` → `p10_03_allcombatarmsstrictlyfilterkidsafetargetsandzeroblockgriefing` failed (`runGameTestServer` exit 1); HELD with all controls restored (`366/366` tests passing).

---

### P10-04 — Non-owners can board/dismount another player's Pet Co-Pilot, spectators tamper with perches/tiers, or sparring pets board Mechs — FIXED
- **Severity:** High
- **Where:** `mech/MechCoPilotService.java` (`canBoardPet`, `tryBoardPet`, `tryDismountCoPilot`, `tryTriggerCoPilotSignature`), `mech/ArtilianMechEntity.java` (`canAddPassenger`, `mobInteract`, `removePassenger`), `mech/MechService.java` (`tryUnlockTier`), `safety/KidSafeTargets.java`
- **Attack:** A non-owner (`Steve`) attempts to board `Alex`'s tamed `CrystalFoxEntity` onto `Steve`'s Mech or `Alex`'s `coopShared = true` Mech, attempts to dismount `Alex`'s perched Co-Pilot, attempts to apply a `MechUpgradeItem` onto `Alex`'s Mech; a spectator attempts to dismount a Co-Pilot or unlock a chassis tier; a sparring pet (`startSpar`) attempts to board a Mech perch; and Co-Pilot signature fires near `Steve`, `ChesterEntity`, `Villager`, `IronGolem`, baby `Sheep`, and a befriended uncaptured `CanopyDragonlingEntity`.
- **Impact:** Without `pet.isOwner(player)` checks in `MechCoPilotService#canBoardPet`, owner checks in `tryDismountCoPilot` / `mobInteract`, spectator rejection, and `!pet.isSparring()`, other players could hijack or dismount another player's pet or consume upgrades on someone else's mech, and sparring pets could escape arena isolation.
- **Fix:** `MechCoPilotService#canBoardPet` strictly enforces `!player.isSpectator()`, `mech.canPilot(player)`, `pet.isTamed()`, `pet.isOwner(player)`, `!pet.isSparring()`, and `!pet.isPassenger()`; `tryDismountCoPilot` requires `pet.isOwner(player) || mech.isOwner(player)` and rejects spectators; `ArtilianMechEntity#mobInteract` enforces `canCustomizeOrDock(player)` for `MechUpgradeItem` and removes passengers safely with `Slow Falling` + `Resistance` (including Co-Pilot pets); `MechService#tryUnlockTier` rejects spectators and locked tiers reject direct `tryEquipModule`; `KidSafeTargets#isValidOffensiveTarget` excludes `ArtilianMechEntity`. Phase 10 Stage 4 (`phase-10-stage-4-mech-tiers-copilot`).
- **Proof:** GameTests `MechTiersLiveriesCoPilotGameTests.p10_04_petCoPilotEnforcesOwnerOnlyBoardingDismountSpectatorGateAndSparProtection` and `petCoPilotPerchBoardsTriggersKidSafeSignatureAndSurvivesEmergencyEject`. Red-proof #1: returned `false` in `MechTiers#isTierScalingEnabled()` → `chassistiersandpowercoresscalestatsarmorenergyandarmdamage` & `lockedchassistiersrejectforgedequipandupgradekitunlockspersistacrossdeath` failed (`runGameTestServer` exit 2). Red-proof #2: returned `false` in `MechCoPilotService#isCoPilotEnabled()` → `p10_04_petcopilotenforcesowneronlyboardingdismountspectatorgateandsparprotection`, `petcopilotperchboardstriggerskidsafesignatureandsurvivesemergencyeject`, & `phase10fieldguideadvancementsandquestboardintegrationworks` failed (`runGameTestServer` exit 3). Red-proof #3 (`P10-04`): bypassed `pet.isOwner(player)` in `MechCoPilotService#canBoardPet` → `p10_04_petcopilotenforcesowneronlyboardingdismountspectatorgateandsparprotection` failed (`EXPLOITED P10-04: Non-owner boarded Alex's pet onto Steve's mech`, `runGameTestServer` exit 1); HELD with all controls restored (`372/372` tests passing).

---

### P11-01 — A portal arrival strands the player or deletes a chest under the landing pad — FIXED
- **Severity:** High
- **Where:** `dimension/ReturnPortals.java` (`build`), used by the Gazing, Primal and Third Realm Portals
- **Attack:** A player lights a second portal inside a realm, away from the first, and walks back to the Overworld. If no portal is within 64 blocks, a `5x5` pad and a `5x5x5` air pocket are built at the surface there, which can be on top of someone's base. Also: arriving with a void-low height hint (`Y = -100`).
- **Impact:** Chests and other containers inside that space were replaced, and everything in them was lost. This was already possible with the Gazing and Primal Portals. Without a safe height, players could arrive in the void.
- **Fix:** `aboveBlockEntities` raises the pad until it and its air pocket contain no block entity. Safe height, solid pad, headroom and a working return portal come from the same shared code as `P4-01` and `P5-01`. Phase 11 Stage 1 (`phase-11-stage-1-third-realm-portal`). Ordinary blocks at the surface, such as a roof, are still replaced.
- **Proof:** GameTests `ThirdRealmPortalGameTests.p11_01_landingPadNeverReplacesAChest` (all three portals) and `p11_01_arrivalIsNeverInVoidOrRockAndHasAWayBack`. Red-proof #1: skipped `aboveBlockEntities` → `EXPLOITED P11-01: landing pad of portal 0 deleted a chest and its items`. Red-proof #2: used the raw hint height → the arrival test failed along with `P4-01` and `P5-01`. HELD with controls on (`405/405` tests passing).

---

### P11-02 — Growing a Dark Sky tree or pool deletes a chest or part of a build — FIXED
- **Severity:** High
- **Where:** `darksky/BoltwoodTreeFeature.java` (`twig`), `darksky/BlackPoolFeature.java` (`holdsWater`), `darksky/RedRainCommand.java`
- **Attack:** A player grows a Dead Sapling next to a chest or a house, or a pool forms where somebody built. Also: a player without cheats runs `/artilian redrain`.
- **Impact:** Branches reach up to five blocks sideways, so a careless tree would delete chests with everything in them. The command would let anyone turn the sky red for the whole family.
- **Fix:** A tree starts only when its trunk space is empty, and every branch piece goes into an empty block or stops there. A pool replaces only Dead Turf with solid ground around it. The command needs permission level 2. Phase 11 Stage 2 (`phase-11-stage-2-dark-sky`).
- **Proof:** GameTests `DarkSkyGameTests.p11_02_deadTreesNeverReplaceAChestOrABuild`, `p11_02_poolsOnlyReplaceDeadTurf` and `onlyCheatersCanCallTheRedRain`. Red-proof #1: branches ignored what was in the way → `EXPLOITED P11-02: a dead tree (seed 0) deleted a chest and its items`. Red-proof #2: pools ignored the ground → `EXPLOITED P11-02: a black pool (seed 0) replaced a build`. Red-proof #3: permission check removed → the command test failed. HELD with controls on (`417/417` tests passing).

---

### P11-03 — A Watcherglass skill hurts a friend, digs up a chest or takes down a log house — FIXED
- **Severity:** High
- **Where:** `gear/WatcherglassAbilities.java`, `gear/ArmorSetBonuses.java` (`triggerHundredEyes`), `gear/Unseen.java`
- **Attack:** A player uses the sword, axe, hoe or armor skill next to family, pets, Chester or a villager, uses Hide-Out beside a chest, or uses Long Look on a log house. Also: a player hides to make a boss lose them and reset its fight.
- **Impact:** Hurt pets, lost chests and a wrecked build from up to 20 blocks away.
- **Fix:** Every skill picks targets through `KidSafeTargets`. Hide-Out digs only shovel blocks without a block entity. Long Look takes only logs joined to natural leaves, 24 at most. Bosses ignore Unseen. One Road step 4 (`one-road-step-4-eye-realm-gear`).
- **Left as is:** a log house that touches a natural tree of the same wood can still lose some logs.
- **Proof:** GameTests `WatcherglassSecurityProbes.p11_03_*` (3) and `WatcherglassGameTests.monstersCannotTargetTheUnseenButBossesCan`. Red-proof with the protections off → `EXPLOITED P11-03: a Watcherglass skill hurt or slowed` a villager, two players and Chester, `EXPLOITED P11-03: Hide-Out dug up a chest`, `EXPLOITED P11-03: Long Look took down a log house from 10 blocks away`, and "A boss must always see you, or its fight could be reset". HELD with controls on (`453/453` tests passing).

---

### P11-04 — Dark Sky bosses, stalking boss bar, telegraphs, and zero griefing — FIXED
- **Severity:** High
- **Where:** `boss/SpindleEntity.java` (`isInBossBarRange`, `tickStalking`, `telegraphedAttacks`), `boss/BlackoutEntity.java` (`checkUncovered`, `telegraphedAttacks`), `enemy/DarkSkyEnemyEntity.java` (`isValidMobTarget`), `pet/PetSignatureAbilities.java` (`triggerCrimsonGazePounce`, `triggerShadowWebSnare`)
- **Attack:**
  1. A player encounters a stalking `SpindleEntity` in the Dark Sky; if `isInBossBarRange` exposes the boss bar during stalking, it spoils the stalking encounter.
  2. A player fights `SpindleEntity` or `BlackoutEntity` near builds/chests/glass; any telegraph with `< 30` ticks windup or block breaking would violate kid-safe boss invariants.
  3. Dark Sky pets (`Night Lion`, `Night Weaver`) trigger AoE signatures near bystander players or sibling pets; Dark Sky enemies (`Thunderbolt`, `Screamer`, `Seraph`) scan targets while a Creative player or protected companion is nearby.
- **Impact:** Without `isValidMobTarget`, Dark Sky enemies/bosses could either fail to target survival players or harm protected pets/Chester/villagers/creative players. Without boss-bar suppression, The Spindle loses its stalking mechanic. Without `>= 30` tick windups and zero block breaking, Dark Sky bosses could destroy player bases.
- **Fix:** `DarkSkyEnemyEntity.isValidMobTarget` targets survival/adventure players while delegating all non-players to `KidSafeTargets.isValidOffensiveTarget` (sparing Chester, villagers, armor stands, tamed/befriended pets, baby animals, and friendly golems). `SpindleEntity#isInBossBarRange` returns `false` while stalking. All 7 telegraphs across `SpindleEntity` (`35–45`t) and `BlackoutEntity` (`40–55`t) use particles/sounds/effects only with zero block mutation. Both new pet signatures filter through `PetService.isValidBattleTarget`. Phase 11 Stages 3 & 4 (`phase-11-stage-3-4-dark-sky-creatures-bosses`).
- **Proof:** GameTests in `DarkSkyCreaturesAndBossesGameTests` (`5` tests). Red-proof #1: disabled `if (this.isStalking()) return false;` in `SpindleEntity#isInBossBarRange` → `spindlestalkinghidesbossbarandrevealsonthirdvanish` failed (`Boss bar MUST stay hidden while Spindle is stalking`). Red-proof #2: early-returned in `ScreamerEntity#triggerTransform` → `darkskyenemiesbehaviorsandscreamertransform` failed (`Screamer must enter CHANGING state`). HELD with all controls restored (`469/469` tests passing).
