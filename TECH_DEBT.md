# Tech debt — Adventures in Artilian

This register lists the code-health problems that aren't bugs or security findings. Security/ownership findings go in `security/FINDINGS.md`, and feature work goes in `PLAN.md`.

**Severity**
- **High:** costs something on every tick/render, or will mislead the next person to change the code.
- **Medium:** slows work down or lets problems through without anyone noticing.
- **Low:** tidy-up.

**Status:** OPEN → FIXED (with the commit) or ACCEPTED (with the reason).

When you fix an item, update its row and add the commit to its section. An item that adds or changes a rule follows the usual practice: write the test, show it going red, then fix.

## Summary

| ID | Severity | Area | Item | Effort | Status |
|---|---|---|---|---|---|
| `TD-01` | Medium | `tools/art/` | Extract shared v2 texture painters (`art_lib.py`) and add entity art linter + headless previewer (`lint_art.py`, `preview_geo.py`) | M | FIXED (`phase-3-stage-5-art-pass`) |
| `TD-02` | Medium | `gear/`, `boss/`, `dimension/`, `decor/`, `enemy/` | Copy-pasted helpers and unused code | M | FIXED (`cleanup/2026-12-23-tech-debt`) |
| `TD-03` | Medium | `tools/art/` | Rerunning some art generators would overwrite newer shipped art | M | OPEN (3 dead scripts removed) |
| `TD-04` | Low | `mech/` | Unused members | S | OPEN (waiting for Phase 10 Stage 5) |
| `TD-05` | Low | `build.gradle` | GameTests and data generators shipped in the player jar | S | FIXED (`cleanup/2026-12-23-tech-debt`) |

Effort: **S** takes under half a day, **M** takes one to three days, **L** takes longer.

---

## TD-01: Shared v2 art painters and automated entity art linter/previewer

**Where:** `tools/art/make_pets_art.py`, `tools/art/make_bosses_art.py`, `tools/art/check_armor_sheets.py`

**What:** Six features across Phases 1–3 required full v2 art redos because v1 scripts defaulted to flat `paint_box()` / `outline_box()` helpers (single-color faces, uniform 1px borders, cramped `64×64` sheets) while the rich v2 techniques (6–8 stop ramps, stone strata/cracks, bevels, UV-overlap assertions) were written as private closures inside individual creature builders. Only `check_armor_sheets.py` validates UVs and flat faces, and it only checks the two armor sets.

**Fix:**
1. Extract reusable v2 painters (`paint_weathered_stone`, `paint_forged_metal`, `paint_faceted_crystal`, `paint_organic_shaded`, `assert_uv_layout_clean`) into `tools/art/art_lib.py`.
2. Generalize `check_armor_sheets.py` into `tools/art/lint_art.py` covering all `.geo.json` + `.png` pairs (checking UV bounds, UV overlaps, transparent holes, flat single-color faces, and sheet size minimums).
3. Add a fast headless Pillow 3D previewer (`tools/art/preview_geo.py`) that renders front/side/3-quarter/back contact sheets so agents can inspect silhouettes and shading before booting `./gradlew runClient`.

**Verify:** Running `python tools/art/lint_art.py` exits `0` across all shipped assets, and `python tools/art/preview_geo.py` outputs a readable 4-angle contact sheet for any entity `.geo.json`.

## TD-02: Copy-pasted helpers and unused code

**Where:** `gear/*Abilities.java`, the four bosses, both portal blocks, `PetBedBlock`/`PetPerchBlock`, `StructureEnemyEntity`/`EyeRealmEnemyEntity`

**What:** Five drop queues, four ally checks, five tick-event classes, four `pushOutward` methods, two portal shapes and two portal builders were copies of each other. Another 23 members were unused or only passed a call along.

**Fix:** One copy of each: `MinedDropQueue`, `DropPull` (each gear set keeps its own numbers), `AbilityTargets`, `GearEvents`, `FramedPortalShape`, `ReturnPortals`, `PetRestBlock`, `ElementalEnemyEntity`, and `pushOutward` on `ArtilianBossEntity`. `GearEvents` also clears static ability state when the server stops, so nothing carries over into the next world.

**Verify:** `./gradlew runGameTestServer`.

## TD-03: Art generators that no longer match the shipped art

**Where:** `tools/art/make_*_art.py`

**What:** Each generator was run in a scratch copy and compared with the shipped files on 2026-12-23. `make_phase5_armors_art.py`, `make_v3_armors_art.py` and `v3_armor_lib.py` only produced older versions of what `make_bespoke_armors.py` makes, so they were deleted. `make_ores_and_gear_art.py` crashes with an `IndexError` after changing 39 files. These also change at least one shipped file: blinky, bosses, building_blocks, dragon_mounts, dragons, embercrown_sovereign, evolved_pets, eye_realm, eye_realm_enemies, fangwing, great_all_seer, hero_weapons, pets, starlight_star_bright, viner.

**Fix:** For each one, either bring the script up to date with the shipped art or stop it writing files that another script owns.

**Verify:** Run every generator, then `git status` shows no changed textures or models.

## TD-04: Unused members in `mech/`

**Where:** `MechHangarData.getActiveDimensionId`, `MechHangarData.getLastDeployedPos`, `MechLoadout.copyFrom`, `MechMobility.ENERGY_REGEN_PER_TICK`, `MechMobility.LEGS_STANDARD`, `MechSlot.byId`

**What:** Nothing calls them. Left alone because Phase 10 Stage 5 is being worked on in the same files.

**Fix:** Delete whatever Stage 5 does not end up using.

**Verify:** `./gradlew build`.

## TD-05: Test and datagen classes in the player jar

**Where:** `build.gradle`

**What:** `gametest/` and `datagen/` are in the main source set, so 1.6 MB of classes (uncompressed) went into every player's jar.

**Fix:** The `jar` task leaves both packages out. Nothing else in the mod refers to them.

**Verify:** `unzip -l build/libs/*.jar` lists no `gametest` or `datagen` classes.

<!-- One section per item:

## TD-01: [short description]

**Where:** [files]

**What:** [the problem, with numbers if it was measured]

**Fix:** [what to change]

**Verify:** [the test or check that proves it's fixed]
-->
