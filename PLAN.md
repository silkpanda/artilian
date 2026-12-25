# Plan: Adventures in Artilian

Written 2026-11-15; consolidated 2026-11-18 into a single phased and staged plan. **This is the single authoritative plan for the repository**: every phase, stage, sub-stage status table, design decision, GameTest, red-proof, security gate, and verification evidence path lives here.

---

## Now

*Updated 2026-12-25 (One Road step 5 session) by Claude Code. A session handoff, not history: every session rewrites this section before it ends (see AGENTS.md). Read it first.*

| | |
|---|---|
| **In progress** | **One Road** (see Phase 11, "One Road"), five steps that make the game follow one path. Step 1 (guide text) is on `plan/2026-12-25-one-road`, cut from Dark Sky's `f43aa83`. Step 2 (the gates) is on `one-road-step-2-gates`, cut from step 1. Step 3 (boss homes) is on `one-road-step-3-boss-homes`, cut from step 2, `431/431`, and its two buildings were looked at in a client. Step 4 (Watcherglass gear, new tool icons for every set) is on `one-road-step-4-eye-realm-gear`, cut from step 3, `453/453`, looked at in a client. Step 5 (mech parts, late staves, some evolutions and quests follow the road) is on `one-road-step-5-side-systems`, cut from step 4, `464/464`, looked at in a client. All five are pushed as stacked PRs #33 to #37, each aimed at the one before it, with #33 aimed at #32's branch. **Phase 11 Stage 2 (`1.5.2`), Dark Sky**, on `phase-11-stage-2-dark-sky` (worktree `artilian-dark-sky`, cut from Stage 1's `d74d5b7`). **Built:** blocks, terrain, sky, red rain, pools, two landmarks, loot and sounds, `417/417` GameTests, jar built. Pushed, PR #32 into `main` open with green checks. Not deployed, not played by the family. Creatures are Stage 3, the final boss Stage 4. **Stage 1 (`1.5.1`)** on `phase-11-stage-1-third-realm-portal` is built and not deployed (its work is also in PR #32), and no playtest is on record. |
| **Next** | 1. The owner looks at the textures changed after the art critic (`qa/evidence/phase-11-stage-2/`, `draft/1-blocks.png`). 2. Family playtest of `1.5.2`: walk through the portal, both landmarks, `/artilian redrain`, the sounds, and the scare setting. The same session can cover what `1.5.0` and `1.5.1` still owe: two-player mechs (jump, hover up and down, stomp landing, grapple a wall, both mechs at once, sounds and leg art), riding a dragon (Space climbs, C descends, hovering for 10+ seconds does not disconnect), then the portal. 3. Merge PR #32 (carries Phases 8 to 11.2). 4. Look at One Road steps 1 and 2 in a client: throw a Prism Core, then a Doubloon, into a Nether Portal; craft a Gazing Eye and an Ocular Key; read the changed pages. For step 3, fight the All-Seer in a Gazing Sanctum and the Sovereign at the stone dragon. For step 4, put on the Watcherglass set and try each power, and let the kids look at the tools. For step 5, open the Mech Bay in a new world and in the family world. 5. Stage 3: the creatures in Java, then a frame rate check, because the evolved pets are over twice as heavy as the mech. |
| **Waiting on the owner** | 0. **One Road:** the kids' verdict on the new tools and the Watcherglass set, and merging #32, then #33 to #37 in that order. 1. **The Dark Sky art:** the owner said "Everything in 1.5 is good to go" on 2026-12-25, which was taken as a yes to the drafts. The textures changed after that are listed in Stage 2 and need a look. Whether it also covers the `1.5.0` and `1.5.1` playtests was not said. **The two Stage 3 pets** were drafted from the kids' descriptions, each with a small and an evolved form: `night-lion.md` and `night-weaver.md` in `qa/reference/dark-sky/`. The owner found both too blocky, so all four forms were sculpted again in Blockbench. The kids love the rounded lion and night weaver. All four forms now have idle, walk, sit and attack animations (`draft/14` to `17`, the moving pictures): yes or no on those, and their names. Next for them: the Java side, then a look and a frame rate check in Minecraft, because the evolved forms are over twice as heavy as the mech. **Two enemies** are drafted from the kids' descriptions, the Thunderbolt and the screamer (`enemies.md`, `draft/18` to `24`). The kids like both looks, and both are now animated: yes or no on the moves, a name for the screamer, and what sets him off. **The mini-boss** is drafted from the kids' list, the Spindle (`mini-boss.md`, `draft/28` to `30`): with a new face after the kids found the first too alien. **The third enemy** is the Seraph (`enemies.md`, `draft/31` to `33`), and **the final boss** is the Blackout (`final-boss.md`, `draft/34` to `38`). The kids like all three looks, and all three are now animated (`draft/39` to `41`): yes or no on the moves, and names. The Seraph's halo has since been through the pipeline's critic and rebuilt (the brief is `games/artilian/seraph.json` on the pipeline's `dark-sky-blocks` branch): yes or no on the new one. A kid decided how the Spindle hunts: it peeks out from behind trees at the edge of your view and vanishes if you look too long. It has four ways to hide (`draft/43`; `draft/42` shows the idea; numbers in `mini-boss.md`), and the third time it vanishes the fight starts, which the family agreed. It needs Java. Yes or no on the four. Every Dark Sky creature is now sculpted and animated; next is the Java side and a frame rate check. 2. The `1.5.1` playtest. Skip mech testing on `1.4.5`: Space and X do nothing there. 3. The kids' official names for **Prismling**, **Flurrywing**, **Frogduck**, **Zapkin**, **Fangwing**, and **Solarwing** (placeholders; **Sunbeam**, **Viner**, and **Starlight Star Bright** are final; only `en_us` display names change). 4. Steve's official names for **Shadow Wisp** and **Cinder Crag**. 5. Confirm the `PERSONAL_INFO_BLOCKLIST` GitHub Actions secret is set. 6. Alex & Steve's favorite mech arm/theme ideas. 7. One Road: a yes or no from Steve on the Dragon Sanctum (`qa/evidence/one-road-step-3/`), and whether the Gazing Sanctum chest should hold an Ocular Key. |
| **Other work in flight** | `cleanup/2026-12-23-tech-debt` (another session, may still be moving): merged here up to `6a48f11`. Its `QA-16` and `QA-17` are `QA-19` and `QA-20` on this branch, because Phase 10 Stage 5 used those numbers first. `plan/2026-12-03-buildable-mech-suits` (docs). Open PR #31 (`phase-9-stage-2-magic-expansion`) is superseded. |
| **Loose ends** | `QA-11`, `QA-19` and `QA-20` need a look in a real client. `QA-23`: `preview_geo.py` drew Y rotations backwards; fixed, but older models have not been looked at again with it. `QA-18` (tests that fail now and then) showed up once in 14 full runs of Dark Sky and in 3 of 22 runs on 2026-12-25, so CI can go red for no real reason. `TD-03`: do not rerun old art generators without checking `git status`. `TD-04`: unused `mech/` members. `runData` rewrites `src/generated/**` with LF endings and no content change; commit only files with a real diff (`git diff --ignore-cr-at-eol`). Untracked `GUIDE.md` in the main checkout left untouched. |

---

## Where It Stands

Sizes are ballparks in evenings of work, corrected as stages finish.

| Phase | Description | Stages | Checkpoint / Size | Status |
|---|---|---|---|---|
| 0 | Project prep: folder, Git repo, 5-doc stack, registers, GitHub repo & CI | n/a | n/a | ✅ Done |
| 1 | NeoForge `1.21.1` baseline, Chester, starter gear, custom TNTs, Wands & Staves | 6 | `1.0.0` | ✅ Shipped in `1.0.0` (co-op polish via `1.0.x`) |
| 2 | Overworld biomes (`TerraBlender`), pet capture & battle, kids' roster, structures & enemies | 9 | `1.0.0` | ✅ Shipped in `1.0.0` (official kid names via `1.0.x`) |
| 3 | Custom bosses, rematch altars, Tier 3 gear, advanced Staves/TNTs | 5 | `1.0.0` | ✅ Shipped in `1.0.0` |
| 4 | Alex's Dimension: The Eye Realm | 7 | `1.0.0` | ✅ Shipped in `1.0.0` |
| 5 | Steve's Dimension: Giant Dragon Jungle & Grand Finale | 10 | `1.0.0` | ✅ Shipped in `1.0.0` |
| 6 | Abilities Overhaul — Weapons, Tools, Armor & Pets | 4 | `1.0.1` → `1.1.0` | ✅ Complete (`1.1.0`) |
| Phase 7 | In-Game Guidebook, Quests & Advancements | 5 | `1.1.1` → `1.2.0` | ✅ Complete (`1.2.0`) |
| 8 | Pet Evolution, Rideable Dragons & Battle Arenas | 5 | `1.2.1` → `1.3.0` | ✅ Complete (`1.3.0`) |
| 9 | Co-op Home, Chester Upgrades & Magic Expansion | 4 | `1.3.1` → `1.4.0` | ✅ Complete (`1.4.0`) |
| 10 | Pilotable Buildable Mech Suits (Assembly Bay, Modular Parts & Co-Pilot Perch) | 5 | `1.4.1` → `1.5.0` | 🔨 Stage 5 built; co-op playtest outstanding |
| 11 | Next-Tier Dimension(s), Bosses & `2.0.0` Grand Finale | 5 | `1.5.1` → `2.0.0` | 🔨 Stages 1 and 2 built; playtest outstanding |

---

## Versioning & Checkpoint Policy (`1.0.0` → `2.0.0`)

- **`1.0.0` (Baseline Release):** Phases 0–5 + Full v3 Art Pass (`229/229` GameTests green, strict art lint clean).
- **`1.<minor>.<patch>` (Stage Checkpoint):** Every merged stage bumps `<patch>` (`1.0.1`, `1.0.2`, `1.0.3`, …) and produces a playable CurseForge `.jar`.
- **`1.<minor>.0` (Phase Checkpoint):** Completing the final stage of a Phase bumps `<minor>` and resets `<patch>` to `0` (`1.1.0` for Phase 6, `1.2.0` for Phase 7, `1.3.0` for Phase 8, `1.4.0` for Phase 9, `1.5.0` for Phase 10).
- **`2.0.0` (Major Milestone):** Completing the final stage of Phase 11 ships `adventures-in-artilian-2.0.0.jar`.
- **Hotfixes:** Bugfixes or kid-name/balance patches between stages increment `<patch>` and are logged in `qa/FINDINGS.md`.

---

## How Work Flows

1. **One stage, one PR, one jar.** Every stage (or logical sub-stage) reaches `main` via its own pull request with a playable `.jar` the kids can use (see `deploy/README.md`). Nothing waits on the rest of its phase.
2. **Test-gated stages:** every PR passes `./gradlew build`, `./gradlew runData`, and `./gradlew runGameTestServer` locally and in CI (`.github/workflows/tests.yml`) before merge.
3. **Branch and pull request:** nothing is committed directly on `main`. Every change — code, assets, and `PLAN.md` updates — goes on a branch and reaches `main` by PR.
4. **Plan in-place inside `PLAN.md`:** each phase is broken into numbered stages here. When planning a new stage, expand its section directly in `PLAN.md` with:
   - **Status & Sub-stages table** (commits, test counts, and red-proofs)
   - **Why & Decisions**
   - **Tests & Red-proofs** (control switched off → test goes red → restored green)
   - **Security Gate** (`P*-*` probes logged in `security/FINDINGS.md`, or `n/a` with reason)
   - **Evidence & Done When**
5. **Audit boundaries & kid-safe defaults:** non-lethal pet fainting, player-bound Chester storage, `allowDestructiveCustomTnt` (default `false`), and boss telegraph minimums (`>= 30` ticks) apply across every later phase and stage.

---

## How Art Gets Made

Nobody on this project is an artist and there is no budget for commissions. The approach:

1. **The owner and the kids describe; the agent builds.** Each creature starts as a description from the owner or a drawing from Alex or Steve (`qa/reference/`). If no kid drawing exists (e.g., bosses), collect or write a short silhouette/reference spec in `qa/reference/` before modeling.
2. **Write an Art Brief before modeling.** Before writing `.geo.json` or texture code for a new creature, boss, or structure, record a 5-line brief in that stage's section: target height/scale, silhouette inspiration, dark structural anchor + accent palette, key 3D recessed/angled features, and `_glowmask.png` zones.
3. **Pass-1 quality, not throwaway placeholders.** Do not cram flagship entity/boss art into a giant Stage 1 gameplay + GameTest commit where it degrades into flat boxes (`paint_box` / single-color faces). Give art its own dedicated sub-stage (or build and inspect the model first) and meet the **3D Entity, Boss & Structure Art Standard** in `DESIGN.md` on pass 1.
4. **Original models and textures.** Agents author GeckoLib `.geo.json`, `.animation.json`, and deterministic Python Pillow generators (`tools/art/make_*.py`) or Blockbench sources (`tools/art/models/*.bbmodel`). Vanilla shapes/textures may be referenced (e.g., sleeping Chester matches the vanilla oak chest). Other mods' models/textures are never copied.
5. **Open-licensed assets are fine** when the license allows reuse; record source and license under the stage.
6. **Art pass per phase.** The final stage of each phase still polishes consistency and animation feel across the phase, but should no longer need full silhouette/texture redos.

---

## Phase 0: Project Prep

- **Status:** ✅ Complete
- **Deliverables:** Repository structure, Git initialization, core docs (`README.md`, `PRODUCT.md`, `PLAN.md`, `DESIGN.md`, `AGENTS.md`, `CLAUDE.md`), registers (`qa/FINDINGS.md`, `security/FINDINGS.md`, `TECH_DEBT.md`), family distribution guide (`deploy/README.md`), and GitHub repository + CI (`.github/workflows/tests.yml` with `Personal-info guard`).

---

## Phase 1: NeoForge Baseline, Chester & Starter Adventures

*Review model notes from initial roadmap: Stage 1/3/4/5 Opus, Stage 2/6 Fable; OpenCode/Claude/Antigravity implement against stage specs.*

| Stage | What ships | Rough size | Status |
|---|---|---|---|
| 1 | Scaffold & CI baseline | 1–2 evenings | ✅ Complete (`7d4fa9c`) |
| 2 | Chester companion & `P1-01`–`P1-06` | ~2 weeks | ✅ Code & client verified; LAN co-op sign-off pending |
| 3 | Sunsteel & Starlight ores, worldgen & starter gear | ~1 week | ✅ Complete |
| 4 | Custom TNTs & `P1-07`–`P1-10` | ~1 week | ✅ Complete |
| 5 | Auto-regenerating Mana, HUD bar & 3 Wands/Staves | ~1 week | ✅ Complete |
| 6 | Phase 1 Art Pass & family co-op sign-off | 3–5 evenings | ⏳ Art built & verified (`48/48`); awaiting owner/kids sign-off |

### Phase 1 — Stage 1: Scaffold
- [x] **Complete** — Commit `7d4fa9c`.
- **Why & Decisions:** Establish a buildable, datagen-wired, test-gated NeoForge `1.21.1` project (`artilian`, `com.silkpanda.artilian`) with zero extra library dependencies yet.
  - Gradle wrapper `9.2.1`, ModDevGradle `2.0.148`, NeoForge `21.1.266`, Parchment `2024.11.17`, Foojay JDK `21` toolchain.
  - `ArtilianMod`, deferred register wiring, datagen provider writing `data/artilian/structure/empty.nbt`, `.cache` excluded from jar in `build.gradle`.
  - `.github/workflows/tests.yml` runs `runData` (fails if `src/generated/` is dirty), `build`, `runGameTestServer`, and uploads `adventures-in-artilian-<version>.jar`.
- **Tests & Red-proofs:** `ScaffoldGameTests.modIsLoaded` (`1/1` green). Red-proof: switched assert to `helper.fail(...)` → exit 1 (`1 required tests failed`) → restored green.
- **Security Gate:** `n/a` (no ownership, permissions, commands, or world-protection logic).
- **Done When:** `./gradlew build`, `runData`, `runGameTestServer` green locally & in CI; `./gradlew runClient` reaches title screen with *Adventures in Artilian 0.1.0 (artilian)*.

### Phase 1 — Stage 2: Chester Companion
- [x] **Code & Client Complete (LAN co-op playtest pending)**
- **Why & Decisions:** Alex asked for a personal cartoony living chest friend named **Chester** who sleeps looking like a normal chest, never loses items, and is private per player.
  1. **Items live on the player (`artilian:chester` attachment, `copyOnDeath()`):** 27-slot `ItemStackHandler`, `firstSpawnDone` flag, and current Chester entity UUID live on the player; `ChesterEntity` is only a door to it (immune to item loss or entity-duplication exploits).
  2. **Sleeping form is an entity:** Same `ChesterEntity` with synced `ASLEEP` / `ToldToSleep` state; immobile, unpushable, snaps to `90°` yaw, hides awake-only bones (`eyes`, `feet`, `awake_extras`) to resemble a vanilla oak chest.
  3. **One Chester per player & invulnerability:** Whistle discards any loaded prior Chester and records new UUID; orphans self-discard on tick; invulnerable to everything except void and `/kill`.
  4. **GeckoLib `4.9.3` bundled via `jarJar`:** Kids still drop one `.jar` into `mods/`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Storage | `8cadb48` | GeckoLib `4.9.3` `jarJar`, `ArtilianAttachments`, `ChesterData` (27 slots, NBT, `copyOnDeath()`), `ChesterStorageGameTests` (`4/4`). Red-proofs: removed `copyOnDeath()` → `survivesDeath` failed; skipped `Inventory` in `serializeNBT` → `survivesSaveAndLoad` failed. |
  | 2 Entity & first login | `2706ee4` | `ChesterEntity` (`FollowOwnerGoal`, invulnerability), `ChesterService.handleLogin`. Red-proofs: removed `firstSpawnDone` check → `secondLoginSpawnsNothing` failed; removed invulnerability → `nothingHurtsChester` failed. |
  | 3 Whistle | `82cdb5c` | `ChesterWhistleItem` (first login, kept out of death drops, returned on respawn, stick + gold nugget recipe, 40t cooldown). Red-proofs: removed orphan discard → `orphanedChesterRemovesItself` failed; skipped prior-Chester discard → `whistleLeavesExactlyOne` failed. |
  | 4 Menu & ownership gate | `65354e8` | `ChesterContainer` (`27`-slot `ChestMenu`, `MAX_REACH_SQR = 64`), server owner checks in `mobInteract`, `createMenu`, and `stillValid`; `ChesterSecurityProbes` (`P1-01`, `P1-02`, `P1-04`, `P1-06`). |
  | 5 Sleeping form | `2d8cade` | `Shift + Right-Click` Sit & Sleep toggle, owner bed sleep/wake (`applyOwnerBedState`), `holdStill` / `isImmobile` / `isPushable`, chest sounds & particles, `P1-05`. Red-proofs: removed owner check on toggle, `holdStill`, `toldToSleep` precedence, and NBT save. |
  | 6 Art, docs & jar | `e1248d9` | Matched wood panels in `tools/art/make_chester_art.py`, updated `deploy/README.md` & `README.md`, `25/25` green. |

- **Security Gate (`ChesterSecurityProbes`, `security/chester/README.md`, `security/FINDINGS.md`):**
  - `P1-01`: Non-owner interact refused (`owner check on interact`).
  - `P1-02`: Non-owner forged/stale container closed (`owner check in stillValid`).
  - `P1-03`: Owner death keeps items (`copyOnDeath`).
  - `P1-04`: Whistle/two-Chester anti-duplication (`single backing inventory on player`).
  - `P1-05`: Non-owner sleep toggle / sleeping interact refused (`owner check`).
  - `P1-06`: Hopper / minecart / item capability cannot pull items (`no IItemHandler capability exposed`).
- **Evidence & Done When:** `qa/evidence/chester-forms-2026-11-15.png`. Done when LAN co-op playtest confirms Alex & Steve each get private Chesters and lose nothing on death.

### Phase 1 — Stage 3: Ores & Starter Gear
- [x] **Complete** — Locked in PR #5 (`Phase 1 Stage 3`, archived from `qa/archive/`).
- **Why & Decisions:** Two-step survival progression in `DESIGN.md` colors before custom biomes/bosses:
  - **Sunsteel (`#FF9F38`):** Stone-pickaxe tier (`between Iron & Diamond`), faster/tougher than Iron; armor defense `17`, toughness `1.0`.
  - **Starlight Crystal (`#38D9C0`):** Iron-pickaxe tier (`Diamond`-grade, mines Obsidian); glowing ores (`lightLevel 10`) and storage block (`lightLevel 14`) for kid-friendly caving visibility; armor defense `20`, toughness `2.0`, knockback resistance `0.05`.
  - Creative tab `artilian:main` (*Adventures in Artilian*) groups Chester Whistle, ores, storage blocks, materials, tools, and GeckoLib 3D armor (`SunsteelArmorRenderer` / `StarlightArmorRenderer`).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Ores, materials, loot & tiers | `9936aae` | 6 blocks (`sunsteel_*`, `starlight_*`), 3 materials, `artilian:main`, datagen (`28/28`). Red-proof: removed `STARLIGHT_CRYSTAL_ORE` from `NEEDS_IRON_TOOL` and checked light levels `10`/`14`. |
  | 2 Overworld worldgen | `51b5cd6` | `ArtilianWorldGen` (`ore_sunsteel` size 9 Y `-24..72` count 12; `ore_starlight_crystal` size 6 Y `-64..24` count 7), `29/29`. Red-proof: omitted `ADD_STARLIGHT_CRYSTAL_ORE` → `worldgenfeaturesplacestoneanddeepslateores` failed. |
  | 3 Weapons, tools & 3D armor | `2629550` | `ArtilianTiers`, `ArtilianArmorMaterials`, `ArtilianSwordItem`, `ArtilianArmorItem` (`GeoItem`), 18 gear items, `32/32`. Red-proof: switched `SUNSTEEL` to `INCORRECT_FOR_STONE_TOOL` → pickaxe test failed. |
  | 4 Art, client check & PR | `f1fe32f`..`915032d` | `tools/art/make_ores_and_gear_art.py`, 3D GeckoLib `sunsteel_armor.geo.json` / `starlight_armor.geo.json`, sun-cluster Sunsteel ores, 4-pointed constellation Starlight ores, `32/32` green. |

- **Security Gate:** `n/a` (standard vanilla block breaking & crafting rules only).
- **Evidence:** `qa/evidence/ores-and-gear-showcase-2026-11-15.png`, `qa/evidence/starlight-glow-night-2026-11-15.png`, `qa/evidence/player-armor-inventory-2026-11-15.png`, `qa/evidence/creative-tab-artilian-2026-11-15.png`.

### Phase 1 — Stage 4: Custom TNTs
- [x] **Complete** — Archived from `qa/archive/`.
- **Why & Decisions:** Four playful, expressive TNTs that never wreck kids' builds by default:
  1. `ArtilianConfig` (`allowDestructiveCustomTnt = false` default in `config/artilian-common.toml`).
  2. Every ignition path (`onCaughtFire`, `wasExploded`, empty-hand `Shift + Right-Click`, dispensers, flaming arrows) spawns `ArtilianPrimedTnt` (never vanilla `PrimedTnt`).
  3. 30-tick (`1.5`s) telegraph ground ring + rising `NOTE_BLOCK_PLING` chime (`0.8F` → `2.0F`).
  4. **Party**, **Bounce**, and **Frost Nova** never break solid terrain even with config `true`; **Cluster Quarry** only breaks non-`BlockEntity` blocks when `allowDestructiveCustomTnt = true` and spares Players & Chester.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Config, blocks, entity & telegraph | `9f2083e` | `ArtilianConfig`, `TntVariant`, `ArtilianTntBlock`, `ArtilianPrimedTnt`, `make_tnt_art.py`, `tnt_arena.nbt` (`34/34`). Red-proof: skipped `emitTelegraphRing` → telegraph test failed. |
  | 2 Party, Bounce & Frost Nova | `b436ac1` | `explodeParty` (Speed II, Regen I, hop), `explodeBounce` (launch + Slow Falling + Jump Boost, spares sleeping Chester), `explodeFrostNova` (water→Frosted Ice, hostiles frost damage, spares Players/Chester/pets), `37/37`. Red-proof: omitted `SLOW_FALLING` in Bounce. |
  | 3 Cluster Quarry & Security Gate | `1dab695` | `explodeClusterQuarry` (`SAFE_QUARRY_DAMAGE_CALCULATOR`, 4 gen-1 bomblets), `TntSecurityProbes` (`P1-07`–`P1-10`), `41/41`. |
  | 4 Client verification & PR | Stage 4 | `runClient` check, clean logs, `41/41` green. |

- **Security Gate (`TntSecurityProbes`, `security/tnt/README.md`, `security/FINDINGS.md`):**
  - `P1-07`: Default config breaks zero blocks across all 4 TNTs.
  - `P1-08`: Cluster Quarry bomblets check live `isDestructiveTntAllowed()` on detonation.
  - `P1-09`: Indirect ignition (redstone, chain, fire arrow, dispenser) spawns `ArtilianPrimedTnt`.
  - `P1-10`: Safe variants (`Party`, `Bounce`, `Frost Nova`) never break solid blocks even when config enabled.
- **Evidence:** `qa/evidence/custom-tnts-showcase-2026-11-15.png`.

### Phase 1 — Stage 5: Mana & Wands
- [x] **Complete**
- **Why & Decisions:** Accessible magic without consumable scroll ammo (`PRODUCT.md`):
  - `ManaData` (`artilian:mana`, `copyOnDeath()`): `100` max, `20`-tick post-cast pause, regenerates `5` Mana every `10` ticks (empty to full in `11`s), synced via `ManaSyncPayload` (`artilian:mana_sync`).
  - **Spark Wand** (`20` Mana, `10`t cooldown): `16`-block starlight beam (`6.0F` + `Glowing` + `Slowness I`) chaining to up to 2 hostiles (`4.0F`); spares Players, Chester, owned pets, villagers, babies.
  - **Heart-Bloom Staff** (`30` Mana, `20`t cooldown): `8.0`-block burst healing `6.0F`, `Regeneration II`, `Absorption I`, clearing negative effects & extinguishing fire on allies.
  - **Zephyr Dash Wand** (`25` Mana, `15`t cooldown): forward/upward dash (`Slow Falling` + `Speed II`) repelling hostiles within `4.0` blocks while leaving Players, Chester, and pets untouched.
  - `ManaHudOverlay`: `81x11` `#2B2338`/`#3A2F4D` panel with `#47B8FF` → `#9C5CFF` gradient fill above right hotbar.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Mana attachment, sync & items | `28f8426` | `ManaData`, `ManaSyncPayload`, `ManaService`, `ArtilianWandItem`, `make_wand_art.py`, `43/43`. Red-proof: skipped `REGEN_AMOUNT` → regen test failed (`got 60`). |
  | 2 Three wand spells & target safety | `261d7c8` | `castSparkWand`, `castHeartBloomStaff`, `castZephyrDashWand`, `isValidOffensiveTarget`/`isValidHealingTarget`, `46/46`. Red-proofs: bypassed Player/Chester exclusion; omitted `ally.heal(6.0F)`; omitted `SLOW_FALLING`. |
  | 3 HUD Mana Bar | `58d3b70` | `ManaHudOverlay` + `RegisterGuiLayersEvent`, `46/46`. |
  | 4 Client verification & PR | Stage 4 | `runClient` showcase (`80 / 100` HUD bar, particles, hotbar & glow frames), `46/46` green. |

- **Security Gate:** `n/a` (server-authoritative Mana & ally-safe target filters verified in `ManaAndWandsGameTests`).
- **Evidence:** `qa/evidence/mana-and-wands-showcase-2026-11-15.png`.

### Phase 1 — Stage 6: Phase 1 Art Pass
- [ ] **Built & Verified Locally; Waiting on Family In-Game Sign-Off**
- **Why & Decisions:** Upgrade Phase 1 placeholder art against `DESIGN.md` with deterministic Python generators (`tools/art/make_*.py`) and GeckoLib updates while keeping sleeping Chester visually indistinguishable from a vanilla oak chest.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Chester & Whistle art overhaul | `4118d2a` | `make_chester_art.py`, `awake_extras` & `teeth_upper` bones, idle double-blink/bouncy walk/double-chomp animations, `Phase1ArtGameTests` (`48/48`). Red-proof: renamed `awake_extras` → asset test failed. |
  | 2 TNTs, Wands & Mana HUD polish | `3f753e3` | Slime-spring `bounce_tnt`, twilight-indigo snowflake `frost_nova_tnt`, dark-outlined wands, `ManaHudOverlay` Sunsteel corner rivets, `48/48`. |
  | 3 Sunsteel & Starlight polish | `73d38d4` | Forged 8-rayed Sunsteel Paladin crest on `sunsteel_block`, horned `starlight_helmet` icon, `48/48`. |
  | 4 Client showcase & evidence | Stage 4 | `runClient` verified awake/sleeping Chester beside oak chest + chomp + gear + TNTs + wands + Creative Tab (`48/48`). |

- **Security Gate:** `n/a` (assets & asset-integrity checks only; `P1-01`–`P1-10` untouched & green).
- **Evidence & Done When:** `qa/evidence/chester-forms-artpass-2026-11-15.png`, `chester-chomp-artpass-2026-11-15.png`, `custom-tnts-artpass-2026-11-15.png`, `mana-and-wands-artpass-2026-11-15.png`, `ores-and-gear-artpass-2026-11-15.png`, `creative-tab-artpass-2026-11-15.png`. Done when the owner, Alex, and Steve sign off on Phase 1 in LAN co-op.

---

## Phase 2: Wild Biomes, Dungeons & Pet Battles

| Stage | What ships | Status |
|---|---|---|
| 1 | First Biome (*Crystal Canopy Woods*) + TerraBlender `4.1.0.8` | ✅ Complete |
| 2 | Remaining Biomes (*Emberbloom Meadows* & *Starlight Highlands*) | ✅ Complete |
| 3 | Pet Capture, `PetElement`, *Crystal Fox* & `P2-01`–`P2-03` | ✅ Complete |
| 4 | Pet Battle AI, `ElementalMob` & `P2-04` | ✅ Complete |
| 5 | Core Pet Roster (*Shadow Wisp*, *Cinder Crag*, *Zaphox*, *Galecorn*, *Ember Drake*, *Peepkin*) | ✅ Complete (official names & in-game review pending) |
| 6 | Kids' Drawn Expansion (*Prismling*, *Flurrywing*, *Sunbeam* + `SUNSTEEL` + `P2-05`, *Frogduck*, *Zapkin*) | ✅ Complete (PRs #5–#7; Phase 2 art signed off 2026-11-19) |
| 7 | Biome Structures & Custom `artilian:structure_enemies` | ✅ Complete (PR #3) |
| 8 | 15 Building-Block Variants & Hand-Built Structure Rebuilds | ✅ Complete (PR #4) |
| 9 | Phase 2 Art Pass & Family Co-op Playtest Sign-Off | ⏳ Art signed off (2026-11-19); LAN co-op playtest & official kid names pending |

### Phase 2 — Stage 1: First Biome (Crystal Canopy Woods)
- [x] **Complete**
- **Why & Decisions:** Bundle TerraBlender `4.1.0.8` via `jarJar` and ship `artilian:crystal_canopy_woods` (`#38D9C0` / `#68D8FF` palette, `ArtilianOverworldRegion` weight `8` modifying `BIRCH_FOREST` / `OLD_GROWTH_BIRCH_FOREST`, `CRYSTAL_TURF`, glowing `crystal_canopy_leaves` `lightLevel 6`, `crystal_bloom` `lightLevel 9`, Overworld ore tags).
- **Sub-stages:** `add7760` (TerraBlender setup, `48/48`), `58dd073` (blocks/datagen/art, `49/49`, red-proof emptied `CRYSTAL_CANOPY` tree grower), `68c526a` (biome/region/surface rules, `51/51`, red-proof skipped `Regions.register`), Stage 4 (`runClient` verification + `crystal_canopy_log` model fix).
- **Security Gate:** `n/a` (worldgen & blocks only).
- **Evidence:** `qa/evidence/crystal-canopy-woods-2026-11-15.png`.

### Phase 2 — Stage 2: Remaining Biomes (Emberbloom Meadows & Starlight Highlands)
- [x] **Complete**
- **Why & Decisions:** Complete the three-biome Overworld trio:
  - **Emberbloom Meadows (`artilian:emberbloom_meadows`):** Apricot sky `#FFC07A`, `ParticleTypes.SMALL_FLAME`, `ember_turf`, `ember_bloom` (light `9`), `Emberwood` trees (`emberwood_leaves` light `4`), mapping from `MEADOW` / `SUNFLOWER_PLAINS`.
  - **Starlight Highlands (`artilian:starlight_highlands`):** Violet-blue sky `#8B7CFF`, `ParticleTypes.END_ROD`, `starlight_turf` over `starlight_slate` steep cliff rule + boulders, `starlight_blossom` (light `10`), mapping from `WINDSWEPT_HILLS` / `WINDSWEPT_GRAVELLY_HILLS` / `STONY_PEAKS`.
- **Sub-stages:** `bff6297` (blocks/grower/art/datagen, `52/52`, red-proof emptied `EMBERWOOD` tree grower), `f8de276` (biomes/region/surface rules, `54/54`, red-proof omitted biomes from `ArtilianOverworldRegion`), Stage 3 (removed `EntityType.BEE` spawn entry error, `runClient` verified, `54/54`).
- **Security Gate:** `n/a` (biomes & blocks only).
- **Evidence:** `qa/evidence/emberbloom-meadows-2026-11-15.png`, `qa/evidence/starlight-highlands-2026-11-15.png`.

### Phase 2 — Stage 3: Pet Capture & Elemental Foundation
- [x] **Complete**
- **Why & Decisions:** Core pet system (`ArtilianPetEntity`, `PetElement` dual-element `1.5x`/`0.75x` system — initially 11 elements, expanded to 12 in Stage 6C, `CapturedPetData` component, `PetRosterData` attachment `copyOnDeath()`), `CaptureCrystalItem` (4 states, never breaks on miss), `BiomeTreatItem` (`+50` affinity, `100` befriended, wakes fainted pets), **Crystal Fox** (`artilian:crystal_fox`, `CRYSTAL / NATURE`), and non-lethal fainting (`100`-tick rest timer back into crystal/roster on fatal damage).
- **Sub-stages:** `61c7d66` (pet core, Crystal Fox, Capture Crystal, Treat, `60/60`, red-proof `TREAT_AFFINITY_GAIN = 0`), `610ddd7` (`PetSecurityProbes` `P2-01`–`P2-03`, `63/63`), Stage 3 (`discardIfOrphan` null-`petId` fix, `runClient` verified, `63/63`).
- **Security Gate (`PetSecurityProbes`, `security/pets/README.md`, `security/FINDINGS.md`):**
  - `P2-01`: Non-owner cannot capture, steal, or recall another player's pet.
  - `P2-02`: Non-lethal fainting returns pet safely to crystal instead of dying (`AGENTS.md` kid-safe invariant).
  - `P2-03`: Cloned/copied crystal cannot duplicate an active pet (`reconcileWithRoster`).
- **Evidence:** `qa/evidence/pet-capture-crystal-fox-2026-11-15.png`, `qa/evidence/pet-capture-hud-2026-11-15.png`.

### Phase 2 — Stage 4: Pet Battle AI
- [x] **Complete**
- **Why & Decisions:** Summoned pets fight alongside owners (`PetMeleeAttackGoal`, `PetOwnerHurtByTargetGoal`, `PetOwnerHurtTargetGoal`, `PetNearestEnemyGoal` targeting `Enemy`, `artilian:structure_enemies`, and `artilian:bosses` while skipping Creepers passively), disengage to follow beyond `16` blocks, clear targets when sitting, apply `PetElement#multiplierAgainst` + signature combat perks (`60`t cooldown), and enforce unified kid-safe exclusions via `PetService#isValidBattleTarget` (never harms `Player`, `ChesterEntity`, villagers, golems, armor stands, babies, or tamed/befriended pets).
- **Sub-stages:** `4adc633` (battle goals, elemental combat, `ElementalMob`, `67/67`, red-proof returned `1.0F` multiplier), `b515073` (`P2-04` probe `68/68`), Stage 3 (`runClient` Crystal Fox vs Pillager, `68/68`).
- **Security Gate (`PetSecurityProbes`):** `P2-04` (`p2_04_tamedPetNeverAttacksPlayersChesterVillagersOrAlliedPets` — EXPLOITED then HELD).
- **Evidence:** `qa/evidence/pet-battle-crystal-fox-2026-11-15.png`.

### Phase 2 — Stage 5: Core Overworld Pet Roster
- [x] **Complete** — Merged in PR #1 (`bfa4edb`)
- **Sub-stage 5A — Steve's Drawn Pets (`Shadow Wisp` & `Cinder Crag`, `qa/evidence/steve-pets-drawing-2026-11-15.jpg`):**
  - **Shadow Wisp (`artilian:shadow_wisp`):** `SHADOW`, scaled `2.2x` (`65006ad`), Starlight Highlands at any light level.
  - **Cinder Crag (`artilian:cinder_crag`):** `FIRE / EARTH`, `fireImmune()`, Overworld & Nether near `FluidTags.LAVA` (`6x3` blocks).
  - Commits `a3a38e7`, `8704c27` (`72/72`, red-proofs: `hasNearbyLava` always true; `STARLIGHT_SLATE` omitted from shadow spawn check), `65006ad`. Evidence: `qa/evidence/pet-roster-steve-pets-2026-11-15.png`.
- **Sub-stage 5B — Alex's Drawn Pets (`Zaphox` & `Galecorn`, `qa/evidence/alex-pets-drawing-2026-11-15.jpg`):**
  - **Zaphox (`artilian:zaphox`):** `ELECTRIC / AIR`, cheetah-fox-elephant fusion with mini-trunk & sawtooth wings, glide descent + zero fall damage, Starlight Highlands.
  - **Galecorn (`artilian:galecorn`):** `AIR / NATURE`, fox-unicorn fusion with 360° Whirlwind Tail-Spin knockback (4–6 blocks), Emberbloom Meadows & Crystal Canopy Woods.
  - `76/76` green; red-proofs: `ZaphoxEntity#causeFallDamage` → true; disabled Galecorn whirlwind knockback. Evidence: `qa/evidence/pet-roster-alex-pets-2026-11-15.png`.
- **Sub-stage 5C — Dimension-Preview Pets (`Ember Drake` & `Peepkin`):**
  - **Ember Drake (`artilian:ember_drake`):** `DRAGON / FIRE`, `fireImmune()`, zero fall damage, Emberbloom Meadows (introduces Steve's Dragon theme early).
  - **Peepkin (`artilian:peepkin`):** `SHADOW / STARLIGHT` floating eye creature, zero fall damage, Starlight Highlands & Crystal Canopy Woods (introduces Alex's Eye theme early, distinct from Phase 4's Blinky).
  - Commits `51778bb`, `07bd334`, `4fa5323`, `bfa4edb` (`80/80` green, red-proofs: `fireImmune` → false; `causeFallDamage` → `super`). Evidence: `qa/evidence/pet-roster-dragon-eye-2026-11-16.png`.
- **Security Gate:** Inherited `P2-01`–`P2-04` (`HELD`).

### Phase 2 — Stage 6: Kids' Drawn Expansion & Legendary Pets
- [x] **Complete** — PRs #5, #6, #7 merged; owner signed off on Phase 2 art 2026-11-19
- Reference drawings and notes live in `qa/reference/pets/` (`NOTES.md`, `prismling-drawing-*.jpg`, `flurrywing-drawing-2026-11-17.jpg`, `sunsteel-drawing-2026-11-17.jpg`, `frog-duck-drawing-2026-11-17.jpg`, `lightning-guy-drawing-2026-11-17.jpg`).
- **6A — Prismling (`artilian:prismling`, `[x] Complete`, PR #5 `85b09b3`, `ab165d0`):**
  - First legendary pet (for everyone). `ElementalMob#isAllTypes() = true`: picks the highest-multiplier element among all `PetElement.values()` on attack, takes `1.0x` neutral damage from every element, "All Types" crystal badge.
  - 30 HP, 5.0 ATK, 0.30 speed; rare weight `1` group `1` across all three Artilian biomes.
  - Stage 3 art rework: 4.1-block towering glowing guardian (hitbox `2.8 x 4.1`, eye height `3.3`, `256x128` sheet + `prismling_glowmask.png` with visor eyes, crest, cuffs, veins, floating elemental symbols). Owner approved 4.1-block size.
  - `105/105` green; red-proofs: `attackElementAgainst` returning primary; `isAllTypes` returning `false`. Evidence: `qa/evidence/prismling-2026-11-17.png`.
- **6B — Flurrywing (`artilian:flurrywing`, `[x] Complete`, PR #6 `7702d48`, `1f60810`, `89e44cd`):**
  - `ICE / AIR`, regular roster stats (22 HP, 4.5 ATK, 0.28 speed), hitbox `1.3 x 2.75` (`2.75` blocks tall), Starlight Highlands weight `4`.
  - Three stacked snowballs with coal buttons, turquoise beanie, symmetric middle-snowball stick & mitten arms, 4 symmetric butterfly frost wings (`tools/art/models/flurrywing.bbmodel`), hover damping + zero fall damage, `SNOWFLAKE` particles.
  - `109/109` green; red-proofs: `causeFallDamage` → `super`; hitbox shrunk to `0.9 x 1.8`. Evidence: `qa/evidence/flurrywing-2026-11-17.png`.
- **6C — Sunbeam (`artilian:sunbeam`, `[x] Complete` — Stages 1–2 + v2 Art in PR #7; art signed off 2026-11-19):**
  - Second legendary pet (**Sunbeam** is the owner's final name). Adds 12th `PetElement.SUNSTEEL` (`0xFBBF24`, strong vs `SHADOW`/`ICE`/`DRAGON`, resisted by `FIRE`/`EARTH`, weak to `WATER`/`ELECTRIC`, applies `GLOWING` 60t + `WEAKNESS` 60t).
  - Ghast-tall (`3.0 x 4.0`, eye height `3.3`, 30 HP, 5.0 ATK, hover, rare weight `1` in Emberbloom Meadows).
  - **Sun Aura:** places one level-15 `minecraft:light` block at chest only in **air** (NBT-persisted `SunbeamPlacedLight`, cleared on move/unload/recall/faint/remove) + heals owner and owner's pets within 8 blocks (`REGENERATION I` + `1` HP every 40t; never others).
  - **Security Gate `P2-05` (`PetRosterGameTests.sunbeamLightOnlyReplacesAirAndIsRemovedWithIt`):** EXPLOITED when air check / NBT light save / `remove()` cleanup disabled; HELD (`security/FINDINGS.md`). Also red-proofed owner-only aura heal & `WATER` vs `SUNSTEEL` matchup.
  - **v2/v3 Art Pass (`4db7114` / `art/pass-3-pets`):** `make_pets_art.py --sunbeam` generates `sunbeam.geo.json`, `sunbeam.png`, `sunbeam_glowmask.png` (armored guardian visor, angled solar eyes, forehead sun-diamond, 5-ray solar crown, 4 spiky wing-arms, flush chest solar-emitter emblem; the sunbeam attack fires as live chest particles in `SunbeamEntity#doHurtTarget` instead of a model bone). Commits `32d67fd`, `4db7114`.
- **6D — Frogduck (`artilian:frogduck`, `[x] Complete` — Stages 1–2 in PR #7; art signed off 2026-11-19):**
  - `WATER / NATURE` (roster's first `WATER` primary), hitbox `1.25 x 1.35`, 24 HP, 4.5 ATK, Crystal Canopy Woods weight `4`.
  - Stout teal frog with middle front face plate (brown eyes, teal dots, brown cloud), four 3-clawed feet, and orange duck with outstretched wings perched on its head (`make_pets_art.py --frogduck`).
  - Amphibious: `canDrownInFluidType` false + short-hop (`< 5.0F`) fall-damage immunity.
  - Red-proofs: removed `< 5.0F` hop guard; shrank hitbox to `0.8 x 0.9`. Commits `7c3f655`, `d2ba533`.
- **6E — Zapkin (`artilian:zapkin`, `[x] Complete` in PR #7 `75e29e6`, `e88a953`, `3b6d13d`):**
  - Pure `ELECTRIC`, hitbox `0.95 x 1.55`, 22 HP, 4.5 ATK, 0.32 speed, Starlight Highlands weight `4`, `ELECTRIC_SPARK` particles.
  - v2 storm-navy armor, glowing cyan/white-hot visor, Z-kink lightning head bolts, back Tesla coils, spinning crimson/cyan/yellow plasma orb hands, `zapkin_glowmask.png` (`make_pets_art.py --zapkin`).
  - Red-proof: `getPrimaryElement` → `NATURE`. Evidence: `qa/evidence/zapkin-2026-11-17.png`.
- **6F — Fangwing (`artilian:fangwing`, `[x] Code & GameTests Complete` on `pets/fangwing`):**
  - Kid-drawn scary purple bat (`qa/reference/pets/fangwing-drawing-2026-11-25.jpg`, upright `fangwing-drawing-upright-2026-11-25.jpg`). `SHADOW / AIR`, hitbox `1.25 x 1.25`, eye height `0.72`, 22 HP, 4.5 ATK, 0.32 speed, hover descent damping + zero fall damage, `PORTAL` particles.
  - **Void Screech:** melee hits apply `WEAKNESS` (60t) + `SLOWNESS` (60t) with 60t cooldown, bat/phantom audio, and `PORTAL`/`WITCH` particles.
  - **Spawns:** Starlight Highlands (weight `5`, group `1..2`, any light on Starlight Turf/Slate) + Overworld caves/night (`add_fangwing_overworld`, weight `4`, group `1..2`, `rawBrightness <= 7` on animal ground or `BASE_STONE_OVERWORLD`).
  - **Art Brief & Generator:** `tools/art/make_fangwing_art.py` generates `256x128` `fangwing.png`, `fangwing_glowmask.png`, `fangwing.geo.json`, and `fangwing.animation.json` (sculpted deep void-plum/dark-slate body, pointed ears, glowing twilight-magenta slit-pupil eyes, recessed abyssal mouth with 4 sharp 3D ivory fangs, 2-segment geometric bat wings).
  - **Red-proofs:** `causeFallDamage` → `super` and skipped `applyVoidScreech` → `fangwingisshadowairglidesandspawnsinstarlightordarkoverworld` and `fangwingbattleswithshadowairmatchupsandvoidscreech` failed (`249/251`); restored green (`251/251`). Evidence: `qa/evidence/previews/fangwing-preview.png`.
- **6G — Viner (`artilian:viner`, `[x] Code & GameTests Complete` on `pets/viner`):**
  - Kid-drawn Plant / Water creature (**Viner** is the official name; `qa/reference/pets/viner-drawing-2026-11-25.jpg`, upright `viner-drawing-upright-2026-11-25.jpg`). `NATURE / WATER`, hitbox `1.10 x 1.45`, eye height `1.05`, 24 HP, 4.5 ATK, 0.29 speed, amphibious (`canDrownInFluidType` false), `SPLASH` / `HAPPY_VILLAGER` particles.
  - **Tidal Vine Lash:** melee hits apply `MOVEMENT_SLOWDOWN` (60t) and heal Viner for `2.0F` with a 60t cooldown, splash/vine audio, and `SPLASH` / `HAPPY_VILLAGER` particles.
  - **Spawns:** Crystal Canopy Woods (weight `5`, group `1..2`, on Crystal Turf) + Overworld biomes near water (`add_viner_overworld`, weight `4`, group `1..2`, within 4 horizontal / -2..1 vertical blocks of `FluidTags.WATER` on animal ground, mud, moss, or clay).
  - **Art Brief & Generator (Pass 2):** `tools/art/make_viner_art.py` generates `256x256` `viner.png`, `viner_glowmask.png`, `viner.geo.json`, and `viner.animation.json` (4 splayed deep forest-green root tendrils, 2-segment botanical-green stem with 4 alternating 3D leaves + 2 plump collar leaves, sculpted calyx cup with 4 sepal plates, arching M-shaped lush-green vine arms with leafy fronds and glowing aqua dewdrop buds, and a tapered deep-ocean-navy flower head with a forest-green sunflower back, recessed cobalt/azure water-core face, glowing aqua eyes with dark 3D pupils, and 12 unclipped golden-yellow petals).
  - **Red-proof:** `getPrimaryElement()` → `PetElement.FIRE` → all 3 Viner GameTests failed (`251/254`); restored `PetElement.NATURE` (`254/254` green). Evidence: `qa/evidence/previews/viner-preview.png`.

### Phase 2 — Stage 7: Biome Structures & Structure Enemies
- [x] **Complete** — Merged in PR #3 (`f969c60`, `8284ff4`, `d549792`).
- **Why & Decisions:** Add one landmark structure and one non-griefing `artilian:structure_enemies` guardian per Artilian biome:
  - **Crystal Grove Shrine** (`artilian:crystal_grove_shrine`) in Crystal Canopy Woods, guarded by **Prism Sentinel** (`CRYSTAL / EARTH`).
  - **Emberbloom Outpost** (`artilian:emberbloom_outpost`) in Emberbloom Meadows, guarded by **Cinder Raider** (`FIRE / EARTH`).
  - **Starlight Watchtower** (`artilian:starlight_watchtower`) in Starlight Highlands, guarded by **Astral Stalker** (`STARLIGHT / SHADOW`).
- **Tests & Red-proofs:** `StructureEnemiesGameTests` (`93/93`, red-proof omitted `PRISM_SENTINEL` from `STRUCTURE_ENEMIES` tag) and `BiomeStructuresGameTests` (`97/97`, red-proof omitted `HAS_CRYSTAL_GROVE_SHRINE` biome tag).
- **Security Gate:** `n/a` (non-griefing enemies only; no block-breaking or ownership changes).
- **Evidence:** `qa/evidence/crystal-grove-shrine-2026-11-17.png`, `emberbloom-outpost-2026-11-17.png`, `starlight-watchtower-2026-11-17.png`.

### Phase 2 — Stage 8: Building-Block Variants & Structure Rebuilds
- [x] **Complete** — Merged in PR #4 (`0aa9a8e`, `ad061c3`, `a49c2f7`), archived from `qa/archive/`.
- **Why & Decisions:** Replace plain 9×9 boxy structure templates with proper depth/architecture against `qa/reference/structures/`:
  1. Added **15 building-block variants** (`crystal_canopy_*` and `emberwood_*` stairs, slab, fence, fence gate, door, trapdoor; `starlight_slate_*` stairs, slab, wall) + `make_building_blocks_art.py` + stonecutter recipes.
  2. Rebuilt `crystal_grove_shrine` (`15×13×15`), `emberbloom_outpost` (`15×13×15`), and `starlight_watchtower` (`13×20×13`) with `<= 16×20×16` footprint cap, single reward chest + loot table, `>= 2` persistent guardians, and kid-safe banned-block enforcement (no lava/fire/TNT/command blocks/spawners).
- **Tests & Red-proofs:** `BuildingBlockVariantsGameTests` + `BiomeStructuresGameTests` (`101/101` green; red-proof emptied `minecraft:walls` → wall connection test failed).
- **Security Gate:** `n/a` (template safety rules tested in `BiomeStructuresGameTests`).
- **Evidence:** `qa/evidence/crystal-grove-shrine-rebuild-*-2026-11-17.png`, `emberbloom-outpost-rebuild-*-2026-11-17.png`, `starlight-watchtower-rebuild-*-2026-11-17.png`.

### Phase 2 — Stage 9: Phase 2 Art Pass & Co-op Sign-Off
- [ ] **Art Signed Off; LAN Co-op Playtest & Official Kid Names Remaining**
- **Completed & signed off (2026-11-19):** Phase 2 art pass signed off by owner (Crystal Fox, Prismling, Flurrywing, Sunbeam v2, Frogduck, Zapkin, Stage 5 roster, Stage 8 structure rebuilds, and structure enemies).
- **Remaining:**
  - Apply official kid-chosen display names (`en_us.json` only; keep entity IDs) for placeholder pets (*Shadow Wisp*, *Cinder Crag*, *Prismling*, *Flurrywing*, *Frogduck*, *Zapkin*).
  - **Done When:** All CI checks green and a family LAN co-op playtest verifies biomes, pet capture, battling, fainting, and structure exploration.

---

## Phase 3: Custom Bosses & High-Tier Arsenal

| Stage | What ships | Status |
|---|---|---|
| 1 | Boss Framework (`ArtilianBossEntity`, `TelegraphedAttack`, `BossAltarBlock`, `P3-01`) | ⏳ Sub-stages 1–3 merged in PR #7 (`137/137`); Sub-stage 4 client check pending |
| 2 | The Crystal Colossus (`CrystalColossusEntity`, `Crystal Colossus Arena`, `P3-02`) | ✅ Complete (`145/145`, merged in PR #10) |
| 3 | Captain Brimstone (`CaptainBrimstoneEntity`, `Brimstone Bastion`, `P3-03`) | ✅ Complete (`153/153`, client verified on `phase-3-stage-3-captain-brimstone`) |
| 4 | Tier 3 Arsenal (weapons, armor, tools, advanced Staves & Boss TNTs) | ⏳ Sub-stages 1–2 complete (`162/162`); Sub-stage 3 client check pending |
| 5 | Phase 3 Art Pass & Family Co-op Sign-Off | ⏹ Pending |

### Phase 3 — Stage 1: Boss Framework & Rematch Altars
- [ ] **Sub-stages 1–3 Complete (PR #7); Sub-stage 4 (Client Verification & Screenshot) Pending**
- **Why & Decisions:** Provide shared boss infrastructure before building *The Crystal Colossus* and *Captain Brimstone*:
  1. **`boss/ArtilianBossEntity`:** Extends `Monster`, implements `GeoEntity` & `ElementalMob`; 48-block range-managed `ServerBossEvent` (`NOTCHED_10`, color from primary element, LOS not required); `setPersistenceRequired()`, `removeWhenFarAway` false, knockback resistance `0.8`, ignores `mobGriefing`.
  2. **Test boss (`artilian:training_golem`):** `TrainingGolemEntity` (`EARTH`, 120 HP, 6 ATK, *Ground Slam* 40t windup / radius 4 / 8 Earth damage); exempted from spawn-egg/tab/natural-spawn tests; placeholder art via `tools/art/make_bosses_art.py`.
  3. **`boss/TelegraphedAttack`:** Record enforcing `windupTicks >= 30` (`1.5`s floor per `PRODUCT.md`/`DESIGN.md`) at construction; `HoldStillWhileTelegraphingGoal`; `BossTelegraphs` renders `#FF4D5A` `DustParticleOptions` ground ring every 2 ticks and rising `NOTE_BLOCK_BELL` pitches (`0.8 / 1.2 / 1.6`); direct elemental damage only (never `Level.explode` with block interaction; skips bosses, spectators, creative players).
  4. **`artilian:bosses` tag:** Pet battle AI targets bosses like `artilian:structure_enemies`; non-lethal pet fainting preserved.
  5. **Rematch Altars (`BossAltarBlock`, `BossAltarBlockEntity`, `BossSummonItem`):** Tracks summoned boss UUID + 60-tick countdown; `isBusy` blocks re-summoning while countdown runs or boss is alive & loaded (before consuming item, sends `message.artilian.boss_altar.busy`); spawns boss 2 blocks above altar; frees automatically when boss dies or is removed; `Golem Core` summon item for Training Golem.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Boss base, bar & Training Golem | `d9fbb3a` | `ArtilianBossEntity`, `TrainingGolemEntity`, `artilian:bosses`, `make_bosses_art.py`, `105/105`. Red-proofs: range check true → `bossBarAddsNearbyPlayersAndDropsFarOnes` red; `removeWhenFarAway` true → `bossNeverDespawns` red; omitted from tag → `bossIsInBossTagAndPetsTargetIt` red. |
  | 2 Telegraphed attacks | `ecf9117` | `TelegraphedAttack`, `HoldStillWhileTelegraphingGoal`, *Ground Slam*, 6 GameTests (`111/111`). Red-proofs: windup floor off; damage at windup start; `ExplosionInteraction.MOB` on impact → `slamNeverBreaksBlocks` red. |
  | 3 Boss Altar, Golem Core & `P3-01` | `b7c69e4` | `BossAltarBlock`/`BlockEntity`, `BossSummonItem`, `BossTelegraphs`, `ArtilianBlockEntities`, 4 altar tests + `BossSecurityProbes` (`116/116` on branch; `137/137` in PR #7). Red-proofs: alive-boss check off; consume before busy check; `isBusy` forced false. |
  | 4 Client verification & evidence | Pending | Run `./gradlew runClient`, place Boss Altar, summon Training Golem via `/give` of `artilian:golem_core`, verify boss bar, danger-red `#FF4D5A` ground ring, climbing bell pitch, clean `run/logs/latest.log`, and save `qa/evidence/boss-framework-2026-11-17.png`. |

- **Security Gate (`BossSecurityProbes.p3_01_altarSpamSummonsOneBoss`, `security/bosses/README.md`, `security/FINDINGS.md`):**
  - `P3-01`: 20 uses in 20 ticks holding 20 Golem Cores summons exactly 1 boss and leaves 19 cores (`EXPLOITED` with `isBusy` off or stack consumed early; `HELD` in `137/137` suite).

### Phase 3 — Stage 2: The Crystal Colossus
- [x] **Complete (`145/145` GameTests & Live Client Verified)** — First full custom boss built on `ArtilianBossEntity` with three telegraphed attacks, Phase 2 *Crystal Overcharge*, an Overworld boss arena, rematch summoning, and boss drops for Phase 3 Stage 4 Tier 3 gear.
- **Why & Decisions:**
  1. **`CrystalColossusEntity` (`artilian:crystal_colossus`, `CRYSTAL / STARLIGHT`):** `200` HP (`100` hearts), `8.0` armor, `0.21` speed, `2.2 × 3.8` hitbox (3.8-block towering armored crystal titan with orbiting `floating_shards` and `AutoGlowingGeoLayer` glowmask), `BLUE` boss bar shifting to `PURPLE` on Phase 2 Overcharge. Weak to `EARTH` and `FIRE` so kids' *Training Golem*-tier pets (*Cinder Crag*, *Ember Drake*, *Crystal Fox*) feel great against it.
  2. **Three telegraphed attacks (all `>= 40` ticks, zero block breaking):**
     - **Crystal Quake (`40`t, radius `4.5`, `7.0` Crystal):** boss-centered shockwave pushing hit targets gently outward + `Slowness I` (`40`t).
     - **Starlight Spire (`45`t, radius `3.0`, `6.5` Starlight):** locks onto the target's starting position (never chases mid-windup so kids can step out of the red ring) and drops a glowing Starlight pillar + `Glowing` (`60`t).
     - **Prism Nova (`50`t, radius `7.0`, `8.5` Crystal, Phase 2 Overcharge only):** unlocks at `<= 50%` HP (`100` HP), shortens attack cooldown from `60`t to `45`t, turns the boss bar `PURPLE`, plays a resonant chime + action-bar alert, and pulses a 7-block shockwave.
  3. **Summoning & Trophy Progression:**
     - **Colossus Heart (`artilian:colossus_heart`):** `BossSummonItem` crafted from `Starlight Crystal` + `Amethyst Shard` + `Crystal Bloom` (and 1 guaranteed in the arena prep chest) for summoning/rematching at any **Boss Altar** (also added a survival recipe for `Boss Altar` from `Starlight Slate` + `Starlight Crystal` + `Sunsteel Ingot`).
     - **Prism Core (`artilian:prism_core`):** foil `BossTrophyItem` dropped (`2–3` guaranteed + `Starlight Crystal`, `Amethyst Shard`, `Biome Treat`) for forging Phase 3 Stage 4 Tier 3 Crystal gear.
  4. **Crystal Colossus Arena (`artilian:crystal_colossus_arena`):** Open-air stepped amphitheater in `CRYSTAL_CANOPY_WOODS` (`15×12×15`, wide 5-block cardinal stairs, 4 corner crystal obelisks, central `Boss Altar` under open sky, prep chest with `Colossus Heart` + `Biome Treats`, zero extra monster spawns, zero pre-spawned bosses, zero banned blocks).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Entity, 3 attacks, Overcharge, items & art | `8ebd512` | `ArtilianBossEntity` multi-attack/target-ring hooks, `BossTrophyItem`, `CrystalColossusEntity`, `CrystalColossusRenderer`, `make_bosses_art.py`, datagen, and 5 `CrystalColossusGameTests` (`142/142`). Red-proofs: `telegraphCenterFor` forced to boss pos → `starlightSpireLocksTargetPositionAndCanBeDodged` red; `checkOvercharge` bypassed → `crystalColossusEntersOverchargeAtHalfHealthAndUnlocksPrismNova` red; `PRISM_CORE` pool omitted → `crystalColossusAttributesElementsTagEggAndLootTable` red. |
  | 2 Crystal Colossus Arena & `P3-02` | `fcf3cd1` | `artilian:crystal_colossus_arena` worldgen + chest loot + 2 arena GameTests + `BossSecurityProbes.p3_02_crystalColossusNeverBreaksBlocksOrAltarOrHarmsChester` (`145/145`). Red-proofs: `ExplosionInteraction.MOB` on impact → `P3-02` `EXPLOITED P3-02: Crystal Colossus destroyed or altered Chest`; `CRYSTAL_CANOPY_WOODS` omitted from `HAS_CRYSTAL_COLOSSUS_ARENA` → `crystalColossusArenaRegisteredInCrystalCanopyWoodsOnly` red. |
  | 3 Client verification & v2 model/art overhaul | This commit | Overhauled `build_crystal_colossus` in `tools/art/make_bosses_art.py` (256×128 UV non-overlapping sheet, Warden-style hollowed ribcage chest cavity with recessed rotated diamond Heart Core, outward-flaring horns & shoulder crystal clusters, low-hanging smasher arms with forearm crystal blades & articulated claws, dorsal spine crystals, vertical crystal-bone growth ridges, and weathered dark-slate strata/cracks/bioluminescent veins). Verified live in `./gradlew runClient`, capturing daylight arena (`qa/evidence/crystal-colossus-2026-11-19.png`) and midnight Overcharge (`qa/evidence/crystal-colossus-overcharge-2026-11-19.png`). |

- **Tests & Red-proofs (`CrystalColossusGameTests`):**
  1. `crystalColossusAttributesElementsTagEggAndLootTable`: verifies `CRYSTAL / STARLIGHT`, `200` HP, `artilian:bosses` tag, spawn egg, battle target validity, capture immunity, and `PRISM_CORE` loot drops.
  2. `starlightSpireLocksTargetPositionAndCanBeDodged`: verifies targeted ground ring stays at target's starting position and can be dodged while stationary targets inside take damage only at tick `45`.
  3. `crystalColossusEntersOverchargeAtHalfHealthAndUnlocksPrismNova`: verifies `BLUE` → `PURPLE` bar, `60`t → `45`t cooldown, NBT persistence, and `PRISM_NOVA` unlock & 6-block reach at `<= 50%` HP.
  4. `bossAltarSummonsCrystalColossusWithColossusHeartAndAllowsRematch`: verifies `Colossus Heart` summon, `P3-01` cross-summon lock against `Colossus Heart` & `Golem Core`, and rematch after death.
  5. `crystalColossusGeckoLibAssetsAndGlowmaskExist`: verifies required `.geo.json` bones, 4 animations, texture, glowmask, `colossus_heart.png`, and `prism_core.png`.
  6. `crystalColossusArenaRegisteredInCrystalCanopyWoodsOnly`: verifies biome tag exclusivity and empty monster spawn overrides.
  7. `crystalColossusArenaTemplateHasAltarPrepChestOpenSkyAndNoBannedBlocks`: verifies template bounds, 1 `Boss Altar` with clear sky, 1 prep chest with `Colossus Heart` + `Biome Treat`, zero banned blocks, zero pre-spawned bosses.
- **Security Gate (`BossSecurityProbes.p3_02_crystalColossusNeverBreaksBlocksOrAltarOrHarmsChester`, `security/bosses/README.md`, `security/FINDINGS.md`):**
  - `P3-02`: Under `mobGriefing = true` and `ArtilianConfig` destructive mode `true`, all 3 Colossus attacks (`CRYSTAL_QUAKE`, `STARLIGHT_SPIRE` aimed directly over `BOSS_ALTAR`/`CHEST`/`Chester`, and Overcharged `PRISM_NOVA`) break zero blocks/altars/chests and deal `0` damage to `ChesterEntity` (`EXPLOITED` with `ExplosionInteraction.MOB` on impact; `HELD` in `145/145` suite).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and owner verifies the Crystal Colossus fight and arena in `./gradlew runClient`.

### Phase 3 — Stage 3: Captain Brimstone
- [x] **Complete (`153/153` GameTests & Live Client Verified)** — Second full custom boss built on `ArtilianBossEntity` with three telegraphed attacks, Phase 2 *Brimstone Broadside*, an Emberbloom Meadows arena, rematch summoning, and boss drops for Phase 3 Stage 4 Tier 3 gear.
- **Art Brief (`qa/reference/bosses/captain-brimstone.md`):**
  1. **Target height/scale:** `2.4 × 3.4` hitbox (`~4.0` blocks tall to top of mast/Jolly-Roger flag).
  2. **Silhouette inspiration (non-humanoid):** Living **Cursed Pirate Galleon-Walker** — curved dark-timber ship hull on 4 articulated iron crab/anchor legs, pointed bowsprit with skull figurehead, port & starboard broadside cannons, spoked ship's wheel, tall mast with tattered Crimson Jolly-Roger sail (skull & crossbones), and a Tricorne-hatted Pirate Skull-Captain with an eyepatch fused into the helm.
  3. **Anchor & accent palette:** Charred Emberwood & Iron Hull (`#221518`–`#5A3228`), Crimson-Oxide Jolly-Roger sailcloth (`#5E1A22`–`#9A2C34`) with bone-white (`#E8DFD0`) skull emblem, anchored with Sunsteel Gold (`#B87424`–`#FFE08A`) trim.
  4. **Key 3D recessed/angled features:** 4 angled crab-anchor legs, `25°` upward bowsprit + figurehead, flared gunwales with swiveling broadside cannons, spoked ship's wheel, and angled 3-flap Tricorne hat over a pirate skull with diagonal eyepatch.
  5. **`_glowmask.png` zones:** Hull portholes, cannon bores, uncovered magma eye socket, bowsprit figurehead eyes, and crow's-nest mast lantern (`#FF6B1A` / `#FFB84D` / `#FFF2B2`).
- **Why & Decisions:**
  1. **`CaptainBrimstoneEntity` (`artilian:captain_brimstone`, `FIRE / SHADOW`):** `220` HP (`110` hearts), `6.0` armor, `0.23` speed, `2.0 × 3.4` hitbox, `RED` boss bar shifting to `YELLOW` on Phase 2 *Brimstone Broadside*. Weak to `WATER` and `STARLIGHT` so kids' *Splashy*, *Frogduck*, and *Crystal Fox* pets shine against it.
  2. **Three telegraphed attacks (all `>= 35` ticks, zero block breaking):**
     - **Powder Keg Toss (`40`t, radius `3.5`, `7.0` Fire):** locks onto the target's starting position (never chases mid-windup so kids can step out of the red ring) and detonates a non-destructive brimstone blast + brief `30`t burn.
     - **Cutlass Cleave (`35`t, radius `4.0`, `7.5` Shadow):** boss-centered sweeping shockwave pushing targets outward + `Weakness I` (`40`t).
     - **Broadside Barrage (`50`t, radius `6.5`, `8.5` Fire, Phase 2 Broadside only):** unlocks at `<= 50%` HP (`110` HP), shortens attack cooldown from `60`t to `45`t, turns the boss bar `YELLOW`, plays cannon/blaze roar + action-bar alert, and pulses a 6.5-block ember shockwave.
  3. **Summoning & Trophy Progression:**
     - **Brimstone Compass (`artilian:brimstone_compass`):** `BossSummonItem` crafted from `Sunsteel Ingot` + `Blaze Powder` + `Charcoal` (and 1 guaranteed in the arena prep chest) for summoning/rematching at any **Boss Altar**.
     - **Brimstone Doubloon (`artilian:brimstone_doubloon`):** foil `BossTrophyItem` dropped (`2–3` guaranteed + `Sunsteel Ingot`, `Blaze Powder`, `Biome Treat`) for forging Phase 3 Stage 4 Tier 3 Fire/Brimstone gear.
  4. **Brimstone Bastion (`artilian:brimstone_bastion`):** Open-air stepped charred-slate & emberwood pirate bastion arena in `EMBERBLOOM_MEADOWS` (`15×12×15`, wide cardinal stairs, 4 corner brazier/cannon pillars, central `Boss Altar` under open sky, prep chest with `Brimstone Compass` + `Biome Treats`, zero extra monster spawns, zero pre-spawned bosses, zero banned blocks).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Reference spec, Art Brief & Boss Art | `09633cd` | `qa/reference/bosses/captain-brimstone.md`, `build_captain_brimstone` / `build_brimstone_compass` / `build_brimstone_doubloon` in `tools/art/make_bosses_art.py` (`256×128` UV-checked sheet, `.geo.json`, `.animation.json`, `_glowmask.png`, item icons). |
  | 2 Entity, 3 attacks, Broadside, Items & Tests | `a3dab7e` | `CaptainBrimstoneEntity`, `CaptainBrimstoneRenderer`, `ArtilianEntities`, `ArtilianItems`, datagen (loot, recipes, models, lang, tags), and 5 `CaptainBrimstoneGameTests` (`150/150`). Red-proof: `telegraphCenterFor` forced to `this.position()` → `powderKegTossLocksTargetPositionAndCanBeDodged` red. |
  | 3 Brimstone Bastion Arena, `P3-03` & Client Check | `70f7183` + evidence | `artilian:brimstone_bastion` worldgen + chest loot + 2 arena GameTests + `BossSecurityProbes.p3_03_captainBrimstoneNeverBreaksBlocksOrAltarOrIgnitesTerrainOrHarmsChester` (`153/153`). Red-proof: `ExplosionInteraction.MOB` (`fire=true`) on impact → `P3-03` failed. Live `./gradlew runClient` verified (`qa/evidence/captain-brimstone-2026-11-19.png`, `qa/evidence/captain-brimstone-broadside-2026-11-19.png`). |

- **Tests & Red-proofs (`CaptainBrimstoneGameTests`):** `153/153` green (7 `CaptainBrimstoneGameTests` + `P3-03`). Red-proofs recorded above.
- **Security Gate (`BossSecurityProbes.p3_03_captainBrimstoneNeverBreaksBlocksOrAltarOrIgnitesTerrainOrHarmsChester`, `security/bosses/README.md`, `security/FINDINGS.md`):**
  - `P3-03`: Under `mobGriefing = true` and `ArtilianConfig` destructive mode `true`, all 3 Captain Brimstone attacks (`POWDER_KEG_TOSS` aimed over `BOSS_ALTAR`/`CHEST`/`EMBERWOOD_PLANKS`/`Chester`, `CUTLASS_CLEAVE`, and Broadside `BROADSIDE_BARRAGE`) break zero blocks/altars/chests, set zero fire blocks, and deal `0` damage to `ChesterEntity` (`HELD` in `153/153` suite).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies the Captain Brimstone fight and Brimstone Bastion arena.

### Phase 3 — Stage 4: Tier 3 Arsenal
- [ ] **In Progress** — Boss-forged Tier 3 weapons, armor, tools, advanced Staves, and advanced TNTs (destructive variants strictly honor `allowDestructiveCustomTnt`).
- **Why & Decisions:** Reward defeating *The Crystal Colossus* (`Prism Core`) and *Captain Brimstone* (`Brimstone Doubloon`) with a cohesive Netherite-grade Tier 3 progression set that stays kid-friendly:
  1. **Tier 3 Prismatic Gear (`ArtilianTiers.PRISMATIC`, `ArtilianArmorMaterials.PRISMATIC`):**
     - **Tools & Weapons (`prismatic_sword`, `prismatic_pickaxe`, `prismatic_axe`, `prismatic_shovel`, `prismatic_hoe`):** `2050` durability, `9.5F` mining speed, `4.5F` attack damage bonus, `24` enchantability, `BlockTags.INCORRECT_FOR_NETHERITE_TOOL`, `fireResistant()`, repaired with `Prism Core`. `PrismaticSwordItem` applies `Glowing` (`60`t) and deals `+2.0F` bonus starlight damage on hit so kids see targets light up.
     - **Armor (`prismatic_helmet`, `prismatic_chestplate`, `prismatic_leggings`, `prismatic_boots`):** Defense `[4, 7, 9, 4]` (total `24`), `3.0F` toughness, `0.15F` knockback resistance, `24` enchantability, `fireResistant()`, GeckoLib 3D `PrismaticArmorRenderer` (`prismatic_armor.geo.json`, validated by `check_armor_sheets.py`). Wearing all 4 pieces grants `Fire Resistance` (`60`t refreshed on player tick) for Captain Brimstone & Nether safety.
     - **Recipes:** Direct crafting table recipes combining `Prism Core`, `Brimstone Doubloon`, and `Starlight Crystal` / `Stick` (no Smithing Table template friction for ages 5 & 7).
  2. **Two Advanced Boss-Forged Staves (`WandSpell` + `ManaService`):**
     - **Prism Nova Staff (`prism_nova_staff`, `40` Mana, `25`t CD):** Centered `6.5`-block starlight shockwave dealing `10.0F` magic damage + `Glowing` (`80`t) + gentle knockback to `KidSafeTargets.isValidOffensiveTarget` entities only.
     - **Brimstone Meteor Staff (`brimstone_meteor_staff`, `45` Mana, `30`t CD):** Raycasts up to `20` blocks to call down a `4.0`-block brimstone meteor dealing `12.0F` fire damage + `60`t fire to `KidSafeTargets.isValidOffensiveTarget` entities only, with **zero** block breaking and **zero** fire blocks placed.
  3. **Two Advanced Boss-Forged TNTs (`TntVariant` + `ArtilianPrimedTnt`):**
     - **Starlight Gravity TNT (`starlight_gravity_tnt`, `destructiveCapable = false`):** Always safe; pulls nearby `KidSafeTargets.isValidOffensiveTarget` entities inward, applies `Levitation` (`30`t) + `Glowing` (`100`t), and deals `6.0F` damage with zero block breaking.
     - **Brimstone Meteor TNT (`brimstone_meteor_tnt`, `destructiveCapable = true`):** Strictly honors `ArtilianConfig.allowDestructiveCustomTnt` (default `false`: zero block damage, zero fire blocks, `12.0F` blast damage to `KidSafeTargets.isValidOffensiveTarget` entities only; when `true`: `5.5F` explosion using `SAFE_QUARRY_DAMAGE_CALCULATOR` so block entities & kid-safe targets remain protected).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Tier 3 Prismatic gear, 3D armor & tests | `954414e` | `ArtilianTiers.PRISMATIC`, `ArtilianArmorMaterials.PRISMATIC`, `PrismaticSwordItem`, `PrismaticArmorRenderer`, 9 fire-resistant items, `make_ores_and_gear_art.py`, `check_armor_sheets.py` clean, datagen, 4 `Tier3ArsenalGameTests` (`157/157`). |
  | 2 Advanced Staves, Boss TNTs & `P3-04` | This commit | `PRISM_NOVA` & `BRIMSTONE_METEOR` staves, `STARLIGHT_GRAVITY` & `BRIMSTONE_METEOR` TNTs, `make_wand_art.py`, `make_tnt_art.py`, datagen, 4 `Tier3ArsenalGameTests` + `TntSecurityProbes` `P3-04` (`162/162`, `build` green). Red-proof: `SAFE_QUARRY_DAMAGE_CALCULATOR` replaced with `null` & `ExplosionInteraction.TNT` forced → `P3-04` & `brimstoneMeteorTntHonorsDestructiveConfig` red. |
  | 3 Live client check & evidence | Pending | `./gradlew runClient` screenshot of Prismatic gear, Staves, and Boss TNTs (`qa/evidence/tier3-arsenal-2026-11-19.png`). |

- **Tests & Red-proofs (`Tier3ArsenalGameTests`, `TntSecurityProbes`):** `162/162` green (8 `Tier3ArsenalGameTests` + `P3-04`). Red-proof recorded above.
- **Security Gate (`TntSecurityProbes.p3_04_tier3StavesAndBrimstoneTntRespectKidSafeAndDestructiveConfig`, `security/FINDINGS.md`):** `P3-04` `HELD` in `162/162` suite.
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, `check_armor_sheets.py` passes, and live `./gradlew runClient` verifies Tier 3 gear, Staves, and Boss TNTs.

### Phase 3 — Stage 5: Phase 3 Art Pass & Sign-Off
- [x] **Complete (`164/164` GameTests & Live Client Verified)** — Art tooling (`TD-01`), Phase 3 art & balance audit, end-to-end progression GameTests, and live client sign-off across Bosses, Altars, and Tier 3 Arsenal.
- **Why & Decisions:** Ensure every Phase 3 boss, altar, and Tier 3 item meets `DESIGN.md`'s 3D Art Standard and plays smoothly for ages 5 & 7 before moving to Phase 4 (*The Eye Realm*):
  1. **`TD-01` Art Tooling (`tools/art/art_lib.py`, `lint_art.py`, `preview_geo.py`):** Extract reusable v2 texture painters (`paint_weathered_stone`, `paint_forged_metal`, `paint_faceted_crystal`, `paint_organic_shaded`, `assert_uv_layout_clean`), generalize `check_armor_sheets.py` into `lint_art.py` across all `.geo.json` + `.png` pairs, and add headless 4-angle 3D contact-sheet rendering (`preview_geo.py`).
  2. **Phase 3 Art Polish:** Audit `training_golem`, `crystal_colossus`, `captain_brimstone`, `prismatic_armor`, `boss_altar`, and Tier 3 items with `lint_art.py` + `preview_geo.py`; upgrade `training_golem` from its Stage 1 `64×64` placeholder to a `128×128` v2 weathered-stone & arcane-core model.
  3. **Progression & Balance Sign-Off:** Verify end-to-end Phase 3 loop via `Phase3SignOffGameTests` (Boss Altar summons both bosses, drops `Prism Core` / `Brimstone Doubloon`, Tier 3 gear/staves/TNTs work with kid-safe defaults, all boss telegraphs `>= 30` ticks).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 `TD-01` art tooling & Phase 3 audit | `11b2fac` | `art_lib.py`, `lint_art.py`, `preview_geo.py`; audited `training_golem`, `crystal_colossus`, `captain_brimstone`, `prismatic_armor` (caught `training_golem` `128×64` flat placeholder and `crystal_colossus` spire/claw UV issues). |
  | 2 Phase 3 art polish & sign-off tests | This commit | Upgraded `training_golem` to v2 `128×128` weathered stone & amber core (`art_lib.py`); fixed `crystal_colossus` `SPIRE_TALL_VIOLET` (`5×12×5`) & `CLAW_THUMB` UVs; `lint_art.py --phase3` clean; added `Phase3SignOffGameTests` (`164/164`, `runData`, `build`, `check_armor_sheets.py` green); `TD-01` marked `FIXED`. |
  | 3 Live client sign-off | This commit | `./gradlew runClient` visual verification & screenshots (`qa/evidence/tier3-arsenal-2026-11-20.png`, `qa/evidence/phase3-signoff-2026-11-20.png`); `build` & `164/164` GameTests green. |

- **Tests & Red-proofs:** `Phase3SignOffGameTests` (`164/164` green) + `python tools/art/lint_art.py --phase3` (exit `0`).
- **Security Gate:** `n/a` (art pass, tooling, and progression sign-off; `P3-01`–`P3-04` already `HELD`).
- **Done When:** `lint_art.py`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green; live `./gradlew runClient` verifies Tier 3 Arsenal and Phase 3 bosses/altar; `TD-01` is marked `FIXED`.

---

## Phase 4: The Eye Realm (Alex's Dimension)

- **Status:** 🔄 In Progress (Stage 4)
- **Done When:** All checks green, dimension and portal GameTests pass, and the Eye Realm loop is playable end to end.

| Stage | Name | Scope | Status |
|---|---|---|---|
| 1 | Dimension & Portal | `artilian:eye_realm` dimension and Gazing Portal with flat placeholder terrain | ✅ Complete (`169/169` + client verified) |
| 2 | Terrain & Sky | Eye-covered blocks, trees, terrain generation, blinking skybox | ✅ Complete (`173/173` + client verified) |
| 3 | Eye Realm Enemies | **Peepers**, **Oculus Slimes**, **Lens Guardians** | ✅ Complete (`177/177` + client verified) |
| 4 | Blinky Pet | **Blinky** capturable pet (`ArtilianPetEntity`) | ✅ Complete (`180/180` + client verified) |
| 5 | Eye Realm Structures | Dimension structures & chests | ✅ Merged into `main` (`c346c90`, `183/183`; client screenshot pending) |
| 6 | The Great All-Seer | Phase 4 boss (`ArtilianBossEntity`) with telegraphed attacks & rematch altar | 🔄 Code & GameTests complete (`187/187`); live client check pending |
| 7 | Phase 4 Art Pass | Final art polish against Alex's specs + co-op verification | 🔄 Art audit & GameTests complete (`189/189`); live client & co-op check pending |

### Phase 4 — Stage 1: Dimension & Gazing Portal
- [ ] **In Progress** — `artilian:eye_realm` dimension, `GazingPortalBlock`, `GazingEyeItem`, flat placeholder terrain, safe return portal generation, and GameTests.
- **Why & Decisions:** Give Alex a dedicated, safe, immediately visitable **Eye Realm** (`artilian:eye_realm`) before Stage 2 builds out its eye-covered terrain, trees, and blinking skybox:
  1. **Dimension & Flat Placeholder Terrain (`EyeRealmDimension` + `ArtilianWorldGenProvider`):**
     - `artilian:eye_realm` `DimensionType` (`minY = -64`, `height = 384`, `ambientLight = 0.25F` for kid-friendly visibility, `hasSkyLight = true`, `natural = true`, `coordinateScale = 1.0`).
     - `artilian:eye_realm` `Biome` with `DESIGN.md` Twilight Magenta (`#D946EF`) / Pupil Glow (`#7DF9FF`) / Deep Artilian Slate (`#2B2338`) fog, sky, water, and foliage colors.
     - `FlatLevelSource` placeholder terrain (`bedrock` at `-64`, `deepslate` up to `Y = 59`, `artilian:starlight_slate` surface `Y = 60..63`) so players arrive on solid ground at `Y = 64`.
  2. **Gazing Portal (`GazingPortalBlock`, `GazingPortalShape`, `ArtilianTags.Blocks.GAZING_PORTAL_FRAME`):**
     - Rectangular frame (`2..21` wide × `3..21` tall interior, minimum `2×3` interior) built from `artilian:gazing_portal_frame` (`artilian:starlight_slate`), supporting `X` and `Z` axes.
     - Implements NeoForge/Minecraft `Portal` (`getPortalTransitionTime`, `getPortalDestination`, `getLocalTransition`) to warp bidirectionally between `Level.OVERWORLD` and `artilian:eye_realm`.
     - **Safe Arrival (`P4-01`):** Searches within `64` blocks for an existing `GazingPortalBlock`; if none exists, builds a complete return `GazingPortal` frame + `5×5` `starlight_slate` landing pad at a safe open surface Y (never inside solid rock or below `minY + 8`).
  3. **Gazing Eye (`artilian:gazing_eye`, `GazingEyeItem`):**
     - Reusable igniter (`durability = 64`, crafted from `Ender Eye` + `Starlight Crystal` + `Amethyst Shard`) that lights a valid `GazingPortal` frame on right-click with twilight particles and sound.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Dimension, Biome, Portal Block, Gazing Eye & Art | Pending commit | `EyeRealmDimension`, `GazingPortalBlock`, `GazingPortalShape`, `GazingEyeItem`, `ArtilianTags.Blocks.GAZING_PORTAL_FRAME`, datagen (`eye_realm.json` dimension & dimension_type, biome, recipe, blockstate, models, lang), and `tools/art/make_eye_realm_art.py` (`gazing_portal.png` 4-frame animated + `.mcmeta`, `gazing_eye.png`). |
  | 2 `EyeRealmPortalGameTests` & `P4-01` | Pending commit | 5 `EyeRealmPortalGameTests` (`169/169` green, `runData`, `build`). Red-proof: `createReturnPortalWithPlatform` placing interior with flag `3` before top frame collapsed portal → `P4-01` failed (`Arrival block must be GAZING_PORTAL`); fixed by building frame edges first and filling interior with flag `18`. |
  | 3 Live client verification & evidence | Verified | `./gradlew runClient` screenshot of Gazing Portal & Eye Realm (`qa/evidence/eye-realm-portal-2026-11-20.png`). |

- **Tests & Red-proofs (`EyeRealmPortalGameTests`):** `169/169` green (5 new tests including `P4-01`). Red-proof recorded above.
- **Security / Safety Gate (`P4-01`):** `HELD` in `169/169` suite (`security/FINDINGS.md`).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies lighting the Gazing Portal and stepping into `artilian:eye_realm`.

### Phase 4 — Stage 2: Terrain & Sky
- [x] **Complete (`173/173` GameTests & Live Client Verified)** — Eye-covered terrain blocks, Ocular Trees, `NoiseBasedChunkGenerator` worldgen, and blinking Great Sky Eye skybox.
- **Why & Decisions:** Replace Stage 1's flat placeholder with Alex's signature eye-covered twilight landscape and blinking skybox:
  1. **Eye-Covered Blocks & Ocular Wood Set (`ArtilianBlocks`, `ArtilianItems`, `ArtilianTreeGrowers.OCULAR`):**
     - `eye_turf` (`Eye Turf`), `gaze_stone` (`Gaze Stone` + stairs/slab/wall), and `blinking_eye_block` (`Blinking Eye Block`, light level `7`, 4-frame animated blinking texture).
     - `ocular_log`, `ocular_planks`, `ocular_stairs`, `ocular_slab`, `ocular_leaves` (light level `4`), `ocular_sapling` (light level `5`).
  2. **Noise Terrain & Features (`EyeRealmDimension`, `ArtilianWorldGen`):**
     - `EYE_REALM_NOISE` (`NoiseGeneratorSettings`) with Overworld-scale rolling hills (`seaLevel = 63`), `Gaze Stone` base, `Eye Turf` floor, `Starlight Slate` under-floor, `OCULAR_TREE_PLACED`, and `BLINKING_EYE_PATCH_PLACED`.
  3. **Blinking Skybox (`EyeRealmSkyEffects`):**
     - Registered on `EyeRealmDimension.EYE_REALM_EFFECTS` via `RegisterDimensionSpecialEffectsEvent`; renders twinkling cyan/magenta star-eyes and a giant Great Sky Eye overhead that smoothly blinks on a 160-tick cycle.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Eye Realm blocks, Ocular tree set & art | Pending commit | `eye_turf`, `gaze_stone` (+ stairs/slab/wall), `blinking_eye_block` (animated `.mcmeta`), `ocular_*` wood set, `ArtilianTreeGrowers.OCULAR`, datagen, and `tools/art/make_eye_realm_art.py`. |
  | 2 Noise terrain, blinking skybox & tests | Pending commit | `EYE_REALM_NOISE`, `NoiseBasedChunkGenerator` in `EYE_REALM_STEM`, `OCULAR_TREE_PLACED` + `BLINKING_EYE_PATCH_PLACED`, `EyeRealmSkyEffects`, and 4 `EyeRealmTerrainGameTests` (`173/173` green). Red-proof: removed `EYE_TURF` from `BlockTags.DIRT` → `eyeRealmBlocksHaveExpectedTagsAndLightLevels` failed → restored green. |
  | 3 Live client verification & evidence | This commit | `./gradlew runClient` screenshot of Eye Realm terrain, Ocular Trees, and blinking skybox (`qa/evidence/eye-realm-terrain-sky-2026-11-20.png`). |

- **Tests & Red-proofs (`EyeRealmTerrainGameTests`):** `173/173` green (4 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (worldgen, blocks, and client skybox only).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Eye Realm terrain, Ocular Trees, and the blinking skybox.

### Phase 4 — Stage 3: Eye Realm Enemies
- [x] **Complete (`177/177` GameTests & Live Client Verified)** — Three Eye Realm hostile mobs (**Peeper**, **Oculus Slime**, **Lens Guardian**), v2 `256×128` GeckoLib models & `_glowmask.png` sheets, Eye Realm biome spawn table, spawn eggs, loot tables, and GameTests.
- **Art Briefs (`qa/reference/`):**
  1. **Peeper (`artilian:peeper`):** `0.75 × 0.90` hovering eyeball scout (`~1.0` block tall). Deep Artilian-slate armored eyelid-hood (`#2B2338`–`#46385C`), 3D recessed eye socket with Pupil Glow (`#7DF9FF`) iris & dark pupil, 4 angled Twilight Magenta (`#D946EF`) bat-like eye-wings, and an articulated tail-stalk. Glowmask: iris, wing veins, tail tip.
  2. **Oculus Slime (`artilian:oculus_slime`):** `1.15 × 1.15` bouncy gelatinous slime cube with layered 3D outer membrane (`#5A2875`–`#9C4DCC`), 3D recessed inner eyeball core (`#7DF9FF` iris), 4 angled corner crystal-gel spikes (`#D946EF`), and dripping pseudopod nubs. Glowmask: inner eye iris, gel spike tips.
  3. **Lens Guardian (`artilian:lens_guardian`):** `1.10 × 2.35` towering armored sentinel (`~2.5` blocks tall) in Gaze Stone & Starlight Slate plates (`#241C30`–`#4A3C61`), broad pauldrons with angled prism-spikes, hollowed chest cavity housing a floating diamond Focus Lens (`#7DF9FF`), 3D recessed cyclopean helm (`#D946EF` / `#7DF9FF`), and articulated gauntleted arms & greaves. Glowmask: cyclopean eye, chest Focus Lens, gauntlet runes.
- **Why & Decisions:**
  1. **Shared `EyeRealmEnemyEntity` + `StructureEnemyEntity`-style GeckoLib loop:** Extends `Monster`, implements `GeoEntity` & `ElementalMob`, uses `AutoGlowingGeoLayer` in `EyeRealmEnemyRenderer`, never breaks blocks, and respects `KidSafeTargets` (never targets `ChesterEntity` or friendly pets unless provoked).
  2. **Distinct Elemental Typings & Combat Roles:**
     - **Peeper (`SHADOW / AIR`):** `22` HP, `0.26` speed, `4.0` damage, `2.0` armor; applies `Glowing` (`40`t) on hit; drops `Amethyst Shard` + rare `Biome Treat`.
     - **Oculus Slime (`SHADOW / CRYSTAL`):** `34` HP, `0.22` speed, `5.5` damage, `3.0` armor, `0.2` knockback resistance; applies `Slowness I` (`40`t) on hit; drops `Slimeball` + `Amethyst Shard`.
     - **Lens Guardian (`STARLIGHT / SHADOW`):** `54` HP, `0.21` speed, `7.5` damage, `6.0` armor, `0.45` knockback resistance; applies `Weakness I` (`40`t) on hit; drops `Starlight Crystal` + rare `Ender Pearl`.
  3. **Natural Spawns in `EYE_REALM_BIOME`:** Registered in `EyeRealmDimension.bootstrapBiome` (`PEEPER` weight `45`, `OCULUS_SLIME` weight `35`, `LENS_GUARDIAN` weight `15`) and `EnemyEvents` (`ON_GROUND`, `Monster::checkMonsterSpawnRules`), so Eternal Twilight (`18000L`) spawns them naturally while torches/light keep kid bases safe.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, `128×128` GeckoLib models, textures & glowmasks | This commit | `tools/art/make_eye_realm_enemies_art.py` using `art_lib.py`; `lint_art.py` clean (`peeper`, `oculus_slime`, `lens_guardian`) + 4-angle `preview_geo.py` contact sheets (`qa/evidence/previews/*-preview.png`). |
  | 2 Entities, renderer, spawns, eggs, loot & GameTests | This commit | `EyeRealmEnemyEntity`, `PeeperEntity`, `OculusSlimeEntity`, `LensGuardianEntity`, `EyeRealmEnemyModel`/`Renderer` (`AutoGlowingGeoLayer`), `ArtilianEntities`, `ArtilianItems`, `EyeRealmDimension` monster spawns, datagen (`runData`), `build`, and 4 `EyeRealmEnemiesGameTests` (`177/177` green). Red-proof: removed `MobEffects.GLOWING` from `PeeperEntity.onElementalHit` → `eyeRealmEnemiesApplyElementalEffectsAndRespectKidSafeTargets` failed → restored green. |
  | 3 Live client verification & evidence | This commit | `./gradlew runClient` screenshot of Peepers, Oculus Slimes, and Lens Guardians in the Eye Realm (`qa/evidence/eye-realm-enemies-2026-11-20.png`). |

- **Tests & Red-proofs (`EyeRealmEnemiesGameTests`):** `177/177` green (4 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (standard hostile mobs with zero block-breaking and `KidSafeTargets` protection; spawn rules respect light level).
- **Done When:** `lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green, and live `./gradlew runClient` verifies all three Eye Realm enemies in-game.

### Phase 4 — Stage 4: Blinky Pet
- [x] **Complete (`180/180` GameTests & Live Client Verified)** — **Blinky** (`artilian:blinky`), Alex's signature Eye Realm capturable pet (`ArtilianPetEntity`), `256×128` GeckoLib model & `_glowmask.png`, natural `EYE_REALM_BIOME` creature spawn, spawn egg, and GameTests.
- **Art Brief (`qa/reference/`):**
  - **Target Scale:** `0.85 × 0.95` hovering ocular familiar (`~1.0` block tall, friendly rounded proportions distinct from hostile Peepers).
  - **Silhouette Inspiration:** Friendly cyclopean starlight-eye sprite with a domed eyelid-hood, articulated upper & lower eyelids that periodically blink shut, twin angled Twilight Magenta (`#D946EF`) / Starlight Teal (`#38D9C0`) wing-fins, floating brow-crown halo, and a 3-segment comet tail.
  - **Palette & Structural Anchor:** Deep Artilian Slate & Starlight Indigo armored cowl (`#2B2338`–`#5A467A`) with forged Sunsteel Gold (`#FF9F38`) ocular bezel, creamy sclera (`#E2E0F2`), and Pupil Glow (`#7DF9FF`) iris.
  - **Key 3D Recessed/Angled Features:** Deeply recessed 3D eye socket framed by stepped bezel plates, articulated upper/lower eyelids (`lid_top`, `lid_bottom`), 15°/22° swept wing-fins, and an orbiting Starlight crystal crown.
  - **Glowmask Zones (`blinky_glowmask.png`):** Cyan iris (`#7DF9FF`), wing-fin tips, floating crown crystal, and comet tail tip.
- **Why & Decisions:**
  1. **`BlinkyEntity` (`ArtilianPetEntity`):** `STARLIGHT` primary / `SHADOW` secondary (`26` HP, `0.34` speed, `5.0` attack damage), zero fall damage with gentle hover fall-damping (`deltaMovement.y * 0.62`), super-effective (`1.5x`) against Eye Realm `SHADOW` enemies (`Peeper`, `Oculus Slime`).
  2. **Natural Spawns in `EYE_REALM_BIOME`:** Registered as `MobCategory.CREATURE` (`weight = 12`, `minCount = 1`, `maxCount = 2`) in `EyeRealmDimension.bootstrapBiome`, spawning on `EYE_TURF`, `GAZE_STONE`, `STARLIGHT_SLATE`, or `ANIMALS_SPAWNABLE_ON` (`BlinkyEntity::checkBlinkySpawnRules`).
  3. **Kid-Safe & Capture Crystal Compatible:** Inherits full `ArtilianPetEntity` taming (`Biome Treat` affinity, `Capture Crystal` capture/release, non-lethal fainting, `OwnableEntity` spell/TNT immunity).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, `256×128` GeckoLib model, texture & glowmask | `1b1985b` | `tools/art/make_blinky_art.py`, `lint_art.py --strict` clean (`entity/blinky`), `preview_geo.py` (`qa/evidence/previews/blinky-preview.png`). |
  | 2 `BlinkyEntity`, renderer, spawns, egg & GameTests | `1b1985b` | `BlinkyEntity`, `BlinkyModel`, `BlinkyRenderer` (`AutoGlowingGeoLayer`), `ArtilianEntities.BLINKY`, `ArtilianItems.BLINKY_SPAWN_EGG`, `PetEvents`, `EyeRealmDimension`, datagen (`runData`), `build`, and 3 `BlinkyPetGameTests` (`180/180` green). Red-proof: `BlinkyEntity.causeFallDamage` delegating to `super` → `blinkyRegisteredWithEggElementalTypesAndHoverImmunity` failed → restored green. |
  | 3 Live client verification & evidence | `1b1985b` | `./gradlew runClient` screenshot of Blinky in the Eye Realm (`qa/evidence/blinky-pet-2026-11-20.png`). |

- **Tests & Red-proofs (`BlinkyPetGameTests`):** `180/180` green (3 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (inherits `P2-01`–`P2-04` `ArtilianPetEntity` ownership, non-lethal fainting, and `CaptureCrystalItem` anti-duplication).
- **Done When:** `lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green, and live `./gradlew runClient` verifies Blinky in the Eye Realm.

### Phase 4 — Stage 5: Eye Realm Structures
- [ ] **In Progress** — Two Eye Realm surface structures (**Ocular Observatory** and **Gazing Sanctum**) with recessed 3D depth, overhanging roofs, Blinking Eye focal accents, chest loot tables, and persistent Eye Realm enemy guardians.
- **Why & Decisions:** Give Alex's Eye Realm rewarding, atmospheric landmarks to explore and battle through:
  1. **Ocular Observatory (`artilian:ocular_observatory`, `15×15×15`):** Stepped `Gaze Stone` & `Starlight Slate` plinth, `Ocular Log` corner pillars, recessed `Gaze Stone` walls with purple lancet windows, overhanging stepped `Ocular Stairs` / `Gaze Stone Stairs` dome roof crowned by a 3D `Blinking Eye Block` Great Oculus, reward chest (`artilian:chests/ocular_observatory` with guaranteed `Biome Treat` + `Capture Crystal`, plus `Amethyst Shard`, `Starlight Crystal`, `Ender Pearl`, `Ocular Sapling`, and rare `Gazing Eye`), and persistent `Peeper` (×2) + `Oculus Slime` (×1) guardians (`spacing = 16, separation = 7, salt = 41526374`).
  2. **Gazing Sanctum (`artilian:gazing_sanctum`, `15×16×15`):** Monumental stepped `Starlight Slate` temple plinth, double-height `Ocular Log` colonnade with recessed `Magenta Stained Glass Pane` altar walls and embedded `Blinking Eye Block`s, double-tiered overhanging sanctum roof & `Starlight Crystal Block` spire, reward chest (`artilian:chests/gazing_sanctum` with guaranteed `Biome Treat`, `Capture Crystal`, and `Starlight Crystal`, plus `Ender Pearl`, `Blinking Eye Block`, `Golden Apple`, `Starlight Gravity TNT`, and rare `Gazing Eye`), and persistent `Lens Guardian` (×2) + `Peeper` (×1) guardians (`spacing = 20, separation = 9, salt = 52637485`).
  3. **Eye Realm Biome Binding (`ArtilianTags.Biomes`):** `HAS_OCULAR_OBSERVATORY` and `HAS_GAZING_SANCTUM` bound exclusively to `EyeRealmDimension.EYE_REALM_BIOME`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Templates, loot, worldgen & GameTests | `5c5be67` | `ArtilianTags.Biomes`, `ArtilianBiomeTagsProvider`, `ArtilianStructures`, `ArtilianChestLootSubProvider`, `ArtilianStructureTemplateProvider`, `EyeRealmStructuresGameTests` (`180/180` green, `runData`, `build`). Red-proof: removed `STARLIGHT_CRYSTAL` pool from `buildGazingSanctumChest` → `gazingSanctumPlacesChestLootAndGuardians` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Ocular Observatory & Gazing Sanctum in the Eye Realm (`qa/evidence/eye-realm-structures-2026-11-22.png`). |

- **Tests & Red-proofs (`EyeRealmStructuresGameTests`):** `183/183` green (3 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (worldgen structures & chest loot only; zero banned blocks, `Starlight Gravity TNT` is non-destructive, guardians are `EyeRealmEnemyEntity` with `KidSafeTargets`).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies both Eye Realm structures in-game.

### Phase 4 — Stage 6: The Great All-Seer
- [ ] **In Progress** — Phase 4 Eye Realm boss **The Great All-Seer** (`artilian:great_all_seer`, `GreatAllSeerEntity extends ArtilianBossEntity`), `256×128` GeckoLib model & `_glowmask.png`, `Ocular Key` summon item + `BossAltarBlock` rematch support, `All-Seer's Lens` trophy, datagen, and `GreatAllSeerGameTests`.
- **Art Brief (`qa/reference/`):**
  - **Target Scale:** `1.8 × 2.8` hovering eldritch-cartoony ocular sovereign (`~3.0` blocks tall).
  - **Silhouette Inspiration:** Towering floating cyclopean sovereign with a domed armored eyelid-crown, central recessed Great Eye, 4 angled Twilight Magenta eye-wings (`wing_upper_*`, `wing_lower_*`), 4 orbiting Sentinel Mini-Eyes (`orbiter_1..4`), and a segmented cosmic robe/tail (`tail_1..3` + `tail_gem`).
  - **Palette & Structural Anchor:** Deep Artilian Slate & Void Indigo plates (`#140F1D`–`#584672`), forged Sunsteel Gold (`#EE962E`–`#FFEEB4`) ocular bezel & crown horns, creamy sclera (`#E2E0F2`), Pupil Glow (`#7DF9FF`) iris, and Twilight Magenta (`#D946EF`) eye-wings.
  - **Key 3D Recessed/Angled Features:** Deeply recessed 3D central eye socket with stepped bezel, articulated upper/lower eyelids (`lid_top`, `lid_bottom`), swept 4-wing geometry, and rotating 4-orbiter ring.
  - **Glowmask Zones (`great_all_seer_glowmask.png`):** Central cyan iris, 4 mini-eye irises, wing eye-sigils & tips, crown Starlight crystal, and tail rune gem.
- **Why & Decisions:**
  1. **`GreatAllSeerEntity` (`SHADOW / STARLIGHT`):** `240` HP, `0.23` speed, `7.5` attack damage, `9.0` armor, `150` XP; immune to fall damage (`causeFallDamage = false`) with gentle hover fall-damping; never breaks blocks and spares `ChesterEntity`.
  2. **Three Telegraphed Attacks (`>= 30` ticks windup) + Phase 2 (`<= 50%` HP *All-Seeing Overdrive*):**
     - `GAZING_BEAM` (`45`t, `3.2`r, `7.5F`, `STARLIGHT`) — locks onto target position, vertical End Rod/Glow beam, applies `Glowing` (`80`t).
     - `TWILIGHT_PULSE` (`40`t, `5.0`r, `7.0F`, `SHADOW`) — boss-centered AoE with outward knockback + `Slowness` & `Weakness` (`40`t).
     - `ALL_SEEING_NOVA` (`50`t, `7.5`r, `9.5F`, `SHADOW`) — unlocked at `<= 50%` HP (`isAllSeeing()`, `PURPLE` boss bar, `42`t cooldown), wide twilight-cyan ring burst + `Glowing` (`100`t).
  3. **Summon & Trophy (`Ocular Key` & `All-Seer's Lens`):** `OCULAR_KEY` (`BossSummonItem`) crafted from `Gazing Eye` + `Starlight Crystal` + `Amethyst Shard` + `Ender Pearl` summons The Great All-Seer on `BossAltarBlock`; drops `ALL_SEERS_LENS` (`BossTrophyItem`), `Starlight Crystal`, `Amethyst Shard`, `Ender Pearl`, and `Biome Treat`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, `256×128` GeckoLib model, texture, glowmask & sprites | Pending commit | `tools/art/make_great_all_seer_art.py`, `lint_art.py --strict` clean (`entity/great_all_seer`), `preview_geo.py` (`qa/evidence/previews/great_all_seer-preview.png`). |
  | 2 `GreatAllSeerEntity`, renderer, items, datagen & GameTests | Pending commit | `GreatAllSeerEntity`, `GreatAllSeerRenderer` (`AutoGlowingGeoLayer`), `OCULAR_KEY`, `ALL_SEERS_LENS`, `GREAT_ALL_SEER_SPAWN_EGG`, datagen (`runData`), `build`, and 4 `GreatAllSeerGameTests` (`187/187` green). Red-proof: `GreatAllSeerEntity.causeFallDamage` delegating to `super` → `greatAllSeerAttributesElementsTagEggHoverAndLootTable` failed → restored green. |
  | 3 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of The Great All-Seer & Boss Altar in the Eye Realm (`qa/evidence/great-all-seer-2026-11-22.png`). |

- **Tests & Red-proofs (`GreatAllSeerGameTests`):** `187/187` green (4 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (inherits `P3-01`–`P3-03` `BossAltarBlockEntity` single-boss lock, zero block-breaking, and `ChesterEntity` immunity).
- **Done When:** `lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green, and live `./gradlew runClient` verifies The Great All-Seer in-game.

### Phase 4 — Stage 7: Phase 4 Art Pass
- [ ] **In Progress (`189/189` GameTests & Strict Art Lint Clean; Live Client Check Pending)** — Phase 4 art & preview audit (`--phase4` in `lint_art.py`), end-to-end Eye Realm sign-off tests (`Phase4SignOffGameTests`), and progression readiness verification.
- **Why & Decisions:** Ensure every Phase 4 entity, block, item, structure, and boss meets `DESIGN.md`'s 3D Art Standard and plays smoothly end-to-end before moving to Phase 5 (*Giant Dragon Jungle*):
  1. **Phase 4 Art Linter (`tools/art/lint_art.py --phase4 --strict`):** Added `PHASE4_ENTITIES` (`peeper`, `oculus_slime`, `lens_guardian`, `blinky`, `great_all_seer`), included `great_all_seer` in `BOSS_ENTITIES` (`256×128` minimum sheet), and verified all 5 models + `_glowmask.png` sheets + 4-angle `qa/evidence/previews/*-preview.png` contact sheets pass with zero UV overlaps, zero transparent holes, and zero flat single-color faces.
  2. **Phase 4 Sign-Off GameTests (`Phase4SignOffGameTests`):** Verifies all 5 Phase 4 GeckoLib models, required bones, animation clips, sheet dimensions, glowmasks, animated block `.mcmeta` files (`gazing_portal`, `blinking_eye_block`), block/item textures, `GreatAllSeerEntity` telegraph windup floor (`>= 30` ticks), Phase 4 crafting recipes, `EyeRealmDimension` registration, and structure/boss loot tables.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Phase 4 art audit, `lint_art.py --phase4` & `Phase4SignOffGameTests` | Pending commit | Updated `tools/art/lint_art.py` (`--phase4`, `great_all_seer` `256×128` boss budget), visually audited all 5 `qa/evidence/previews/*-preview.png` contact sheets, added `Phase4SignOffGameTests` (`189/189` green, `runData`, `build`, `lint_art.py --phase4 --strict` exit `0`). |
  | 2 Live client & co-op sign-off | Pending | `./gradlew runClient` walkthrough of Gazing Portal → Eye Realm terrain/sky → enemies & Blinky → Observatory/Sanctum → Great All-Seer (`qa/evidence/phase4-signoff-2026-11-22.png`). |

- **Tests & Red-proofs (`Phase4SignOffGameTests`):** `189/189` green (2 new tests) + `python tools/art/lint_art.py --phase4 --strict` (exit `0`).
- **Security Gate:** `n/a` (art pass, linter, and progression sign-off; `P4-01` already `HELD`).
- **Done When:** `lint_art.py --phase4 --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies the full Eye Realm loop.

---

## Phase 5: Giant Dragon Jungle (Steve's Dimension) & Grand Finale

- **Status:** ✅ Code & GameTests Complete (Locked in PR #17, `v0.2.0`; awaiting live client & LAN co-op sign-off)
- **Done When:** All checks green, dimension and dragon GameTests pass, and both kids can clear the full Eye Realm and Dragon Jungle finale.

| Stage | Name | Scope | Status |
|---|---|---|---|
| 1 | Dimension & Portal | `artilian:dragon_jungle` dimension and Primal Portal (Steve's note: throw a boss drop into a Nether Portal to open the Dragon Jungle dimension) | 🔄 Code & GameTests complete (`194/194`); live client check pending |
| 2 | Mega-Jungle Worldgen | Prehistoric mega-jungle biomes, trees, and terrain | 🔄 Code & GameTests complete (`198/198`); live client check pending |
| 3 | Dragon Jungle Structures | **Dragon Roost** and **Amber Temple** | 🔄 Code & GameTests complete (`201/201`); live client check pending |
| 4 | First Dragon Species | One wild dragon end to end (establishes shared GeckoLib dragon rig) | 🔄 Code & GameTests complete (`205/205`); live client check pending |
| 5 | More Dragon Species | Additional wild dragon species reusing the shared dragon rig | 🔄 Code & GameTests complete (`208/208`); live client check pending |
| 6 | Hatchable Pet Dragons | Hatchable dragon companions (`ArtilianPetEntity`) | 🔄 Code & GameTests complete (`212/212`); live client check pending |
| 7 | Dragonscale Gear & Mega TNT | Dragonscale armor/weapons/tools & **Dragonfire Mega TNT** (honors `allowDestructiveCustomTnt`) | 🔄 Code & GameTests complete (`218/218`); live client check pending |
| 8 | Apex Dragon Boss | Phase 5 apex dragon boss (`ArtilianBossEntity`) with telegraphs & altar | 🔄 Code & GameTests complete (`222/222`); live client check pending |
| 9 | Twin-Star Endgame Rewards | Combined endgame rewards uniting Alex's and Steve's realms | 🔄 Code & GameTests complete (`226/226`); live client check pending |
| 10 | Phase 5 Art Pass & Finale | Final art polish & full family co-op finale verification | ✅ Complete & locked in PR #17 (`229/229`, `v0.2.0`) |

### Phase 5 — Stage 1: Dimension & Primal Portal
- [ ] **In Progress (`194/194` GameTests Green; Live Client Check Pending)** — `artilian:dragon_jungle` dimension, `PrimalPortalBlock` / `PrimalPortalShape`, `PrimalPortalEvents` (throw any `artilian:boss_drops` item into a lit Nether Portal to transform it), flat mossy placeholder terrain, safe return portal generation (`P5-01`), and `DragonJunglePortalGameTests`.
- **Why & Decisions:** Give Steve a dedicated, immediately visitable **Giant Dragon Jungle** (`artilian:dragon_jungle`) triggered by his signature boss-trophy Nether Portal ritual before Stage 2 replaces the flat floor with prehistoric mega-jungle terrain and giant trees:
  1. **Dimension & Flat Placeholder Terrain (`DragonJungleDimension` + `ArtilianWorldGenProvider`):**
     - `artilian:dragon_jungle` `DimensionType` (`OptionalLong.empty()` normal day/night cycle, `minY = -64`, `height = 384`, `ambientLight = 0.25F` for kid-friendly cave/night visibility, `hasSkyLight = true`, `natural = true`, `coordinateScale = 1.0`).
     - `artilian:dragon_jungle` `Biome` with `DESIGN.md` Canopy Emerald (`#22C55E`) & Ember Amber (`#F97316`) foliage/sky/water/fog accents and `SPORE_BLOSSOM_AIR` ambient particles.
     - `FlatLevelSource` placeholder (`bedrock` at `-64`, `stone` `-63..59`, `dirt` `60..62`, `moss_block` `63`) so players arrive on solid mossy ground at `Y = 64`.
  2. **Boss-Drop Nether Portal Ritual (`PrimalPortalEvents`, `ArtilianTags.Items.BOSS_DROPS`):**
     - `artilian:boss_drops` includes `PRISM_CORE` (Crystal Colossus), `BRIMSTONE_DOUBLOON` (Captain Brimstone), and `ALL_SEERS_LENS` (The Great All-Seer).
     - Throwing any `artilian:boss_drops` item into a lit `Blocks.NETHER_PORTAL` (intercepted on both `EntityTickEvent.Post` and `EntityTravelToDimensionEvent`) flood-fills all connected Nether Portal blocks into `PrimalPortalBlock` (preserving `AXIS`), consumes 1 item from the stack, and plays `ENDER_DRAGON_GROWL` + `PORTAL_TRIGGER` with emerald/flame particles.
  3. **Primal Portal & Safe Arrival (`PrimalPortalBlock`, `PrimalPortalShape`, `P5-01`):**
     - `ArtilianTags.Blocks.PRIMAL_PORTAL_FRAME` (`obsidian`, `crying_obsidian`), rectangular `2..21 × 3..21` frames on `X`/`Z` axes, bidirectional warp between `Level.OVERWORLD` and `artilian:dragon_jungle`.
     - **Safe Arrival (`P5-01`):** Reuses `GazingPortalBlock.findSafeSurfaceY`; builds a `5×5` `Moss Block` landing pad, clears `5×5×5` air headroom, places `4×5` `Obsidian` frame edges first, and fills `2×3` `PRIMAL_PORTAL` interior with flag `18`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Dimension, Biome, Primal Portal, Boss-Drop Ritual & Art | Pending commit | `DragonJungleDimension`, `PrimalPortalBlock`, `PrimalPortalShape`, `PrimalPortalEvents`, `ArtilianTags.Blocks.PRIMAL_PORTAL_FRAME`, `ArtilianTags.Items.BOSS_DROPS`, `tools/art/make_dragon_jungle_art.py` (`primal_portal.png` 4-frame animated + `.mcmeta`), datagen (`runData`), `build`, and 5 `DragonJunglePortalGameTests` (`194/194` green). Red-proof: removed `BOSS_DROPS` tag check in `PrimalPortalEvents` → `nonBossDropItemInNetherPortalDoesNotTransformPortal` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of throwing a boss trophy into a Nether Portal and arriving in `artilian:dragon_jungle` (`qa/evidence/dragon-jungle-portal-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonJunglePortalGameTests`):** `194/194` green (5 new tests including `P5-01`). Red-proof recorded above.
- **Security / Safety Gate (`P5-01`):** `HELD` in `194/194` suite (`security/FINDINGS.md`).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies throwing a boss drop into a Nether Portal and stepping into `artilian:dragon_jungle`.

### Phase 5 — Stage 2: Mega-Jungle Worldgen
- [ ] **In Progress (`198/198` GameTests Green; Live Client Check Pending)** — Prehistoric mega-jungle noise terrain (`DRAGON_JUNGLE_NOISE`), `MultiNoiseBiomeSource` (`artilian:dragon_jungle` + `artilian:amber_volcanic_grove`), 12 new blocks (`jungle_turf`, `primal_basalt` + variants, `amber_moss`, `dragonwood_*` wood set), 1×1 & 2×2 `MEGA_DRAGONWOOD_TREE`, and `DragonJungleTerrainGameTests`.
- **Why & Decisions:** Replace Stage 1's flat placeholder with Steve's towering prehistoric Dragon Jungle:
  1. **Mega-Jungle Blocks & Dragonwood Set (`ArtilianBlocks`, `ArtilianItems`, `ArtilianTreeGrowers.DRAGONWOOD`):**
     - `jungle_turf` (`Jungle Turf`), `primal_basalt` (`Primal Basalt` + stairs/slab/wall), and glowing `amber_moss` (`Amber Moss`, light level `8`) for kid-friendly under-canopy visibility.
     - `dragonwood_log`, `dragonwood_planks`, `dragonwood_stairs`, `dragonwood_slab`, `dragonwood_leaves` (light level `3`), `dragonwood_sapling` (light level `5`).
     - `ArtilianTreeGrowers.DRAGONWOOD` supports both 1×1 `DRAGONWOOD_TREE` and 2×2 `MEGA_DRAGONWOOD_TREE` (`MegaJungleTrunkPlacer(14, 4, 14)` + `MegaJungleFoliagePlacer`).
  2. **Multi-Biome Noise Terrain (`DragonJungleDimension`, `ArtilianWorldGen`):**
     - `DRAGON_JUNGLE_NOISE` (`NoiseGeneratorSettings`, `Primal Basalt` base, `Jungle Turf` / `Moss Block` floor, `Dirt` under-floor, `seaLevel = 63`).
     - `MultiNoiseBiomeSource` splitting `artilian:dragon_jungle` (Canopy Emerald `#22C55E`, mega Dragonwood trees, Amber Moss) and `artilian:amber_volcanic_grove` (Ember Amber `#F97316`, volcanic fern grove, Amber Moss).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Mega-Jungle blocks, Dragonwood set, multi-biome noise terrain & GameTests | Pending commit | 12 blocks/items, `tools/art/make_dragon_jungle_art.py` textures, `DRAGON_JUNGLE_NOISE`, `AMBER_GROVE_BIOME`, `MEGA_DRAGONWOOD_TREE`, datagen (`runData`), `build`, and 4 `DragonJungleTerrainGameTests` (`198/198` green). Red-proof: removed `JUNGLE_TURF` from `BlockTags.DIRT` → `dragonJungleBlocksHaveExpectedTagsAndLightLevels` and `dragonwoodSaplingGrowsSingleAndMegaTreesOnJungleTurf` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Dragon Jungle terrain, giant 2×2 Dragonwood trees, and Amber Volcanic Grove (`qa/evidence/dragon-jungle-worldgen-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonJungleTerrainGameTests`):** `198/198` green (4 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (worldgen, blocks, and biomes only).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies mega-jungle terrain, giant Dragonwood trees, and both biomes.

### Phase 5 — Stage 3: Dragon Jungle Structures
- [ ] **In Progress (`201/201` GameTests Green; Live Client Check Pending)** — Two Dragon Jungle surface structures (**Dragon Roost** and **Amber Temple**) with recessed 3D depth, overhanging roofs, glowing `Amber Moss` focal accents, chest loot tables, and `DragonJungleStructuresGameTests`.
- **Why & Decisions:** Give Steve's Dragon Jungle rewarding landmarks across both biomes before Stage 4 introduces the first wild dragon species:
  1. **Dragon Roost (`artilian:dragon_roost`, `15×15×15`):** Bound to `DragonJungleDimension.DRAGON_JUNGLE_BIOME` (`ArtilianTags.Biomes.HAS_DRAGON_ROOST`). `Primal Basalt` & `Jungle Turf` foundation with `Amber Moss` accents, `Dragonwood Log` corner pillars, recessed `Dragonwood Planks` walls & `Orange Stained Glass Pane` windows, overhanging `Dragonwood Stairs` / `Primal Basalt Stairs` eaves, and an open-air sky-roost nest crown (`Hay Block` + `Gold Block` + `Amber Moss` perch). Reward chest (`artilian:chests/dragon_roost`) guarantees `Biome Treat` + `Capture Crystal` plus `Dragonwood Sapling`, `Amber Moss`, `Gold Ingot`, `Sunsteel Ingot`, `Blaze Powder`, `Golden Apple`, and rare `Starlight Crystal` (`spacing = 16, separation = 7, salt = 63748596`).
  2. **Amber Temple (`artilian:amber_temple`, `15×16×15`):** Bound to `DragonJungleDimension.AMBER_GROVE_BIOME` (`ArtilianTags.Biomes.HAS_AMBER_TEMPLE`). Stepped `Primal Basalt` & `Gilded Blackstone` pyramid-plinth, double-height `Dragonwood Log` colonnade, recessed `Yellow Stained Glass Pane` windows & glowing `Amber Moss` altar, double-tiered overhanging volcanic roof & spire. Reward chest (`artilian:chests/amber_temple`) guarantees `Biome Treat`, `Capture Crystal`, and `Amber Moss` plus `Gold Ingot`, `Sunsteel Ingot`, `Dragonwood Log`, `Diamond`, `Golden Apple`, and `Starlight Crystal` (`spacing = 18, separation = 8, salt = 74859607`).
  3. **Zero Guardians Until Stage 4:** `spawnOverrides(Map.of())` via shared `surfaceStructure(..., Map.of())` helper so no out-of-dimension mobs spawn prior to Dragon Jungle dragon species in Stage 4.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Templates, loot, worldgen & GameTests | Pending commit | `ArtilianTags.Biomes` (`HAS_DRAGON_ROOST`, `HAS_AMBER_TEMPLE`), `ArtilianBiomeTagsProvider`, `ArtilianStructures`, `ArtilianChestLootSubProvider`, `ArtilianStructureTemplateProvider`, `DragonJungleStructuresGameTests` (`201/201` green, `runData`, `build`). Red-proof: removed `AMBER_MOSS` pool from `buildAmberTempleChest` → `amberTemplePlacesTemplateWithoutBannedBlocksAndUnpacksChestLoot` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Dragon Roost & Amber Temple in `artilian:dragon_jungle` (`qa/evidence/dragon-jungle-structures-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonJungleStructuresGameTests`):** `201/201` green (3 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (worldgen structures & chest loot only; zero banned blocks).
- **Done When:** `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies both Dragon Jungle structures in-game.

### Phase 5 — Stage 4: First Dragon Species
- [ ] **In Progress (`205/205` GameTests Green & Strict Art Lint Clean; Live Client Check Pending)** — Establish the shared GeckoLib dragon rig (`dragon_rig.geo.json`, `dragon_rig.animation.json`, `WildDragonModel`, `WildDragonRenderer`, `WildDragonEntity`) and ship the first wild dragon species end-to-end: **Canopy Wyvern** (`artilian:canopy_wyvern`, `Dragon / Nature`) spawning in `artilian:dragon_jungle` and dropping `artilian:dragon_scale`.
- **Art Brief (`Canopy Wyvern` / `dragon_rig`):**
  - **Target height/scale:** ~`2.4` blocks tall at horn crest, ~`3.2` blocks nose-to-tail, ~`4.2` blocks wingspan (`EntityType` `1.55F × 1.95F`, `eyeHeight = 1.55F`, `shadowRadius = 1.05F`).
  - **Silhouette inspiration:** Classic storybook jungle wyvern/dragon with broad muscular chest & shoulders, tapered waist & hip, arched S-curved neck, horned dragon head with separate articulated lower jaw (`jaw`) and swept-back horns, 4 clawed legs, two-segment articulated dihedral wings (`left_wing_inner`/`outer`, `right_wing_inner`/`outer`) with leading wing-claws, and a 3-segment whip tail (`tail_1`, `tail_2`, `tail_3`) with dorsal ridge spines.
  - **Dark structural anchor + accent palette:** Deep jungle obsidian-slate (`#132A20` → `#1E4634`) armored scales anchored against `DESIGN.md` Canopy Emerald (`#22C55E` → `#4ADE80`) wing membranes/belly/crests and Ember Amber (`#F97316` → `#FDE047`) eyes, horn tips, and wing-vein runes.
  - **Key 3D recessed/angled features:** Inset eye sockets with glowing amber pupils, articulated lower `jaw`, angled brow horns (`[-25°, ±15°, 0°]`), angled dorsal spine fins along torso & tail, dihedral wing segments, and 3D taloned feet.
  - **`_glowmask.png` zones:** Emissive amber eyes, chest scale core, dorsal spine tips, and wing-vein runes (`AutoGlowingGeoLayer`).
- **Why & Decisions:**
  1. **Shared Dragon Rig (`dragon_rig.geo.json` + `dragon_rig.animation.json`):** Both Stage 4 (`canopy_wyvern`) and Stage 5's additional dragon species reuse one `256×128` UV-mapped GeckoLib skeleton (`idle`, `walk`, `fly`, `attack`), parameterized in `WildDragonModel` / `WildDragonRenderer` by species texture ID.
  2. **Wild Dragon Base (`WildDragonEntity extends Monster implements GeoEntity, ElementalMob`):** Enforces `KidSafeTargets.isValidOffensiveTarget` (Chester & player pets are never harmed), airborne wing-flutter fall immunity (`causeFallDamage` returns `false`), and `checkWildDragonSpawnRules` allowing natural daytime/nighttime spawns in `DragonJungleDimension.DRAGON_JUNGLE_BIOME` on `JUNGLE_TURF`, `MOSS_BLOCK`, `PRIMAL_BASALT`, or `DRAGONWOOD_LEAVES`.
  3. **Canopy Wyvern (`CanopyWyvernEntity`):** `PetElement.DRAGON` / `PetElement.NATURE`, `44.0` HP, `6.0` ATK, `4.0` Armor, applies brief `MobEffects.POISON` (`40` ticks) + `DRAGON_BREATH` / `SPORE_BLOSSOM_AIR` particles on hit, and drops `1–3` `Dragon Scale` (`artilian:dragon_scale`) for future Stage 7 Dragonscale gear.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, `256×128` shared `dragon_rig`, `canopy_wyvern` textures, glowmask & `dragon_scale` sprite | Pending commit | `tools/art/make_dragons_art.py`, `lint_art.py --phase5 --strict` clean (`entity/canopy_wyvern`), `preview_geo.py` (`qa/evidence/previews/canopy_wyvern-preview.png`). |
  | 2 `WildDragonEntity`, `CanopyWyvernEntity`, renderer, `dragon_scale`, biome spawn, datagen & GameTests | Pending commit | `WildDragonEntity`, `CanopyWyvernEntity`, `WildDragonModel`, `WildDragonRenderer`, `DragonEvents`, `ArtilianEntities.CANOPY_WYVERN`, `ArtilianItems.DRAGON_SCALE` & `CANOPY_WYVERN_SPAWN_EGG`, `ArtilianTags.EntityTypes.WILD_DRAGONS`, `DragonSpeciesGameTests` (`205/205` green, `runData`, `build`). Red-proof: `WildDragonEntity.causeFallDamage` delegating to `super` → `canopywyvernregisteredtaggedhasegglootandelements` failed → restored green. |
  | 3 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Canopy Wyvern in `artilian:dragon_jungle` (`qa/evidence/canopy-wyvern-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonSpeciesGameTests`):** `205/205` green (4 new tests) + `python tools/art/lint_art.py --phase5 --strict` (exit `0`). Red-proof recorded above.
- **Security Gate:** `n/a` (wild dragon mob, loot, and biome spawns; enforces `KidSafeTargets` protection for Chester and pets).
- **Done When:** `lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Canopy Wyvern in `artilian:dragon_jungle`.

### Phase 5 — Stage 5: More Dragon Species
- [ ] **In Progress (`208/208` GameTests Green & Strict Art Lint Clean; Live Client Check Pending)** — Add **Amber Wyvern** (`artilian:amber_wyvern`, `Dragon / Fire`) and **Storm Glidewing** (`artilian:storm_glidewing`, `Dragon / Electric`) with **dedicated 3D GeckoLib silhouettes & animations** (no palette swaps!), grounded in the 12-type reference catalog (`qa/reference/dragon-species-references.md`).
- **Art Briefs (`Amber Wyvern` & `Storm Glidewing`):**
  - **12-Type Reference Catalog (`qa/reference/dragon-species-references.md`):** Classic Western Dragon, True Wyvern, Drake, Amphithere, Lindworm, Wyrm/Guivre, Eastern Dragon (Lung), Hydra, Feathered Serpent (Quetzalcoatl), Sea Serpent/Leviathan, Kirin/Qilin, and Knucker.
  - **Amber Wyvern (`amber_wyvern.geo.json` — Archetype #2 True Wyvern):** Bipedal 2-legged digitigrade stance (`0` separate forelegs), forward-pitched raptor torso, `2` massive clawed bat wing-arms, swept ram horns, and a barbed magma-stinger tail (`1.6F × 2.0F`, `shadowRadius = 1.1F`); obsidian-charcoal scales (`#161014` → `#4A2E30`) + molten Ember Amber (`#7C220C` → `#F97316` → `#FDE047`).
  - **Storm Glidewing (`storm_glidewing.geo.json` — Archetype #4 Amphithere):** Legless (`0` legs) hovering `4`-segment undulating sky-serpent body, `2` swept `3`-segment albatross glider wings, lightning-antler horns, cheek frills, and a wide fanned tail rudder (`1.45F × 1.85F`, `shadowRadius = 1.0F`); storm-indigo scales (`#12182C` → `#384C7C`) + sky-cyan/Starlight-teal (`#0E5676` → `#38D9C0` → `#BAF6FC`) + electric-gold (`#FACC15`).
  - **`_glowmask.png` zones:** Emissive eyes, chest elemental core, dorsal/stinger tips, and wing-tips/tail rudder (`AutoGlowingGeoLayer`).
- **Why & Decisions:**
  1. **Dedicated Rigs (`WildDragonModel(speciesId, rigId)`):** Replaced shared-rig reuse for Stage 5 so all three Phase 5 dragons have unmistakable silhouettes (`dragon_rig` Classic Western Dragon vs. `amber_wyvern` Bipedal Wyvern vs. `storm_glidewing` Legless Amphithere).
  2. **Amber Wyvern (`AmberWyvernEntity`):** `PetElement.DRAGON` / `PetElement.FIRE`, `48.0` HP, `7.0` ATK, `5.0` Armor, `fireImmune() = true`, ignites targets (`2.5s`) + `FLAME` particles, spawns in `AMBER_GROVE_BIOME` (weight `16`).
  3. **Storm Glidewing (`StormGlidewingEntity`):** `PetElement.DRAGON` / `PetElement.ELECTRIC`, `40.0` HP, `0.32` speed, `6.5` ATK, `3.0` Armor, applies `MobEffects.MOVEMENT_SLOWDOWN` (`35` ticks) + `ELECTRIC_SPARK` particles, spawns in both `DRAGON_JUNGLE_BIOME` (weight `10`) and `AMBER_GROVE_BIOME` (weight `6`).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Briefs, `amber_wyvern` & `storm_glidewing` textures/glowmasks & previews | Pending commit | `tools/art/make_dragons_art.py`, `lint_art.py --phase5 --strict` clean (`canopy_wyvern`, `amber_wyvern`, `storm_glidewing`), `preview_geo.py` (`qa/evidence/previews/amber_wyvern-preview.png`, `qa/evidence/previews/storm_glidewing-preview.png`). |
  | 2 `AmberWyvernEntity`, `StormGlidewingEntity`, biome spawns, datagen & GameTests | Pending commit | `AmberWyvernEntity`, `StormGlidewingEntity`, `ArtilianEntities`, `ArtilianItems` spawn eggs, `ArtilianCreativeTabs`, `ArtilianClient`, `DragonEvents`, `DragonJungleDimension`, `ArtilianEntityTags`, `ArtilianEntityLoot`, `DragonSpeciesGameTests` (`208/208` green, `runData`, `build`). Red-proof: `AmberWyvernEntity.fireImmune()` returning `false` → `amberwyvernandstormglidewingregisteredtaggedeggslootandelements` failed → restored green. |
  | 3 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Amber Wyvern & Storm Glidewing in `artilian:dragon_jungle` (`qa/evidence/more-dragon-species-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonSpeciesGameTests`):** `208/208` green (3 new tests) + `python tools/art/lint_art.py --phase5 --strict` (exit `0`). Red-proof recorded above.
- **Security Gate:** `n/a` (wild dragon mobs, loot, and biome spawns; inherits `KidSafeTargets` protection for Chester and pets).
- **Done When:** `lint_art.py --phase5 --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Amber Wyvern & Storm Glidewing in `artilian:dragon_jungle`.

### Phase 5 — Stage 6: Hatchable Pet Dragons
- [ ] **In Progress (`212/212` GameTests Green & Strict Art Lint Clean; Live Client Check Pending)** — Add **Canopy Dragonling** (`Dragon / Nature`), **Amber Dragonling** (`Dragon / Fire`), and **Storm Dragonling** (`Dragon / Electric`) extending `PetDragonEntity` → `ArtilianPetEntity`, plus 3 hatchable `DragonEggBlock`s (`canopy_wyvern_egg`, `amber_wyvern_egg`, `storm_glidewing_egg`) dropped by wild dragons (`50%` chance).
- **Art Briefs (`Canopy Dragonling`, `Amber Dragonling`, `Storm Dragonling` & `Dragon Eggs`):**
  - **Target height/scale:** ~`0.85–0.90` blocks tall (`0.75F × 0.85–0.90F`, `shadowRadius = 0.45F`) baby counterparts of the 3 wild dragon species.
  - **Silhouettes:** `canopy_dragonling` (4-legged jungle hatchling with leafy-emerald wings & spiked tail), `amber_dragonling` (bipedal wyvern hatchling with swept ram-horn buds & glowing magma-stinger tail), `storm_dragonling` (legless hovering sky-serpent hatchling with wide cyan-gold glider wings & fanned tail rudder).
  - **Palettes & `_glowmask.png`:** `128×128` shaded sheets matching their adult species; emissive eyes, chest elemental cores, horn/wing tips, and progressive glowing egg cracks (`_0`, `_1`, `_2` on tapered 3D egg blocks).
- **Why & Decisions:**
  1. **Hatchable Egg Incubation (`DragonEggBlock`):** Scheduled ticks advance `HATCH` `0 -> 1 -> 2 -> hatch` (`240` ticks/stage on warm blocks like `Amber Moss`, `Jungle Turf`, `Moss Block`, `Hay Block`, `Magma Block`; `400` ticks/stage otherwise). Right-clicking with `Biome Treat` or `Blaze Powder` advances `HATCH` immediately so kids can speed up hatching.
  2. **Kid-Safe Pet Integration (`PetDragonEntity extends ArtilianPetEntity`):** Hatched dragonlings spawn befriended at `MAX_AFFINITY` with `persistenceRequired`, guaranteeing 100% capture into any empty `CaptureCrystalItem` (inheriting non-lethal fainting, `PetRosterData`, and `KidSafeTargets`).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Briefs, `128×128` dragonling models/textures/glowmasks & 3-stage egg textures | Pending commit | `tools/art/make_dragon_pets_art.py`, `lint_art.py --phase5 --strict` clean (all 6 Phase 5 entities), `preview_geo.py` (`qa/evidence/previews/*_dragonling-preview.png`). |
  | 2 `PetDragonEntity`, 3 dragonlings, `DragonEggBlock`, loot, renderer, datagen & GameTests | Pending commit | `PetDragonEntity`, `CanopyDragonlingEntity`, `AmberDragonlingEntity`, `StormDragonlingEntity`, `DragonEggBlock`, `PetDragonModel`, `PetDragonRenderer`, `ArtilianEntities`, `ArtilianBlocks`, `ArtilianItems`, `ArtilianCreativeTabs`, `PetEvents`, `ArtilianClient`, datagen (`runData`), `build`, and 4 `DragonPetsGameTests` (`212/212` green). Red-proof: commented out `dragonling.addAffinity(MAX_AFFINITY)` in `DragonEggBlock.hatchEgg` → `dragoneggincubateshatchesbefriendeddragonlingandcapturesincrystal` failed → restored green. |
  | 3 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Dragon Eggs hatching & dragonlings in-game (`qa/evidence/hatchable-pet-dragons-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonPetsGameTests`):** `212/212` green (4 new tests) + `python tools/art/lint_art.py --phase5 --strict` (exit `0`). Red-proof recorded above.
- **Security Gate:** `n/a` (inherits `P2-01`–`P2-04` `CaptureCrystalItem` ownership, non-lethal fainting, and `KidSafeTargets`).
- **Done When:** `lint_art.py --phase5 --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Dragon Egg hatching and dragonling companions.

### Phase 5 — Stage 7: Dragonscale Gear & Mega TNT
- [ ] **In Progress (`218/218` GameTests Green; Live Client Check Pending)** — Full 9-piece **Dragonscale** gear set (`ArtilianTiers.DRAGONSCALE`, `ArtilianArmorMaterials.DRAGONSCALE`, `DragonscaleSwordItem`, `DragonscaleArmorRenderer`) crafted from `Dragon Scale`, plus **Dragonfire Mega TNT** (`TntVariant.DRAGONFIRE_MEGA`) honoring `allowDestructiveCustomTnt` (`P5-02`).
- **Why & Decisions:**
  1. **Dragonscale Gear (`ArtilianTiers.DRAGONSCALE`, `ArtilianArmorMaterials.DRAGONSCALE`):** Fire-resistant Netherite-plus tier (`2350` durability, `10.0F` mining speed, `5.0F` attack bonus, `26` enchantability) and armor (`26` total defense, `3.5F` toughness, `0.20F` knockback resistance). `DragonscaleSwordItem` ignites targets (`3s`) and applies `MobEffects.WEAKNESS` (`60` ticks) with `DRAGON_BREATH` + `FLAME` particles. Full 4-piece Dragonscale armor grants passive `Fire Resistance` + `Strength`.
  2. **Dragonfire Mega TNT (`TntVariant.DRAGONFIRE_MEGA`):** Crafted from `Dragon Scale` + `Blaze Powder` + `TNT`. Detonates with a `7.5F` blast radius, `DRAGON_BREATH` + `FLAME` + `LAVA` particles, `ENDER_DRAGON_GROWL` sound, and `16.0F` hostile-only blast damage (`KidSafeTargets.isValidOffensiveTarget`), while strictly enforcing `ArtilianConfig.isDestructiveTntAllowed()` and `SAFE_QUARRY_DAMAGE_CALCULATOR`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Gear, Mega TNT, art (`make_ores_and_gear_art.py`, `make_tnt_art.py`), datagen & GameTests | Pending commit | `DragonscaleSwordItem`, `DragonscaleArmorRenderer`, `dragonscale_armor.geo.json`, `ArtilianTiers.DRAGONSCALE`, `ArtilianArmorMaterials.DRAGONSCALE`, `TntVariant.DRAGONFIRE_MEGA`, `ArtilianPrimedTnt#explodeDragonfireMega`, `check_armor_sheets.py` clean, datagen (`runData`), `build`, `DragonscaleGearAndMegaTntGameTests` + `TntSecurityProbes.p5_02` (`218/218` green). Red-proof: replaced `SAFE_QUARRY_DAMAGE_CALCULATOR` with `null` and forced `Level.ExplosionInteraction.TNT` in `explodeDragonfireMega` → `p5_02_dragonfiremegatnthonorsdestructiveconfigandkidsafetargets` & `p1_07` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Dragonscale armor/weapons & Dragonfire Mega TNT (`qa/evidence/dragonscale-gear-mega-tnt-2026-11-22.png`). |

- **Tests & Red-proofs (`DragonscaleGearAndMegaTntGameTests` + `TntSecurityProbes`):** `218/218` green (6 new tests including `P5-02`). Red-proof recorded above.
- **Security Gate (`P5-02`):** `HELD` in `218/218` suite (`security/FINDINGS.md`).
- **Done When:** `check_armor_sheets.py`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Dragonscale gear & Dragonfire Mega TNT in-game.

### Phase 5 — Stage 8: Apex Dragon Boss
- [ ] **In Progress (`222/222` GameTests Green & Strict Art Lint Clean; Live Client Check Pending)** — Phase 5 apex dragon boss **Embercrown Sovereign** (`artilian:embercrown_sovereign`, `Dragon / Fire`), **Primal Dragon Crest** (`BossSummonItem`), **Sovereign's Ember Heart** (`BossTrophyItem`), dedicated `256×128` GeckoLib boss model/glowmask, and `EmbercrownSovereignGameTests`.
- **Art Brief (`Embercrown Sovereign`):**
  - **Target height/scale:** ~`4.2` blocks tall at crown tips, ~`5.0` blocks nose-to-tail, ~`7.2` blocks wingspan (`EntityType` `2.6F × 3.4F`, `eyeHeight = 2.6F`, `shadowRadius = 1.8F`).
  - **Silhouette inspiration:** Towering armored 4-legged apex dragon sovereign with broad shoulder pauldrons, an inset **Primal Heart** chest core, arched S-curved neck, articulated lower `jaw`, a **5-horn Embercrown** crest, 2 colossal 3-segment dihedral wings, and a 3-segment war-tail ending in a glowing mace-blade.
  - **Dark structural anchor + accent palette:** Deep volcanic obsidian-charcoal scales (`#120C14` → `#5A3E4E`) anchored against forged Ember-Gold armor (`#601E0A` → `#F97316` → `#FDE047`) and Canopy Emerald Primal Heart core (`#166034` → `#22C55E` → `#4ADE80`).
  - **Key 3D recessed/angled features:** Inset eye sockets, articulated `jaw`, 5-horn angled Embercrown, broad shoulder pauldrons, inset Primal Heart chest core, 3-segment dihedral wings, and angled war-tail mace.
  - **`_glowmask.png` zones:** Emissive amber eyes, 5 Embercrown horn tips, Primal Heart chest core, wing-vein runes, and tail mace-blade (`AutoGlowingGeoLayer`).
- **Why & Decisions:**
  1. **Embercrown Sovereign (`EmbercrownSovereignEntity extends ArtilianBossEntity`):** `300.0` HP, `0.26` speed, `9.0` ATK, `11.0` Armor, `fireImmune() = true`, fall-immune with airborne glide damping, `PetElement.DRAGON` / `PetElement.FIRE`.
  2. **Three Kid-Readable Telegraphed Attacks & Primal Fury:** `EMBER_BREATH` (`40` ticks windup, `4.2` radius, `8.0F` dmg, ignites `3s`), `SOVEREIGN_ROAR` (`35` ticks windup, `5.5` radius, `7.5F` dmg, knockback + `Weakness`), and `METEOR_SLAM` (`50` ticks windup, `7.5` radius, `10.5F` dmg, ignites `4s`, zero block breaking). At `<= 50%` HP, enters **Primal Fury** (`PRIMAL_FURY` synched + NBT, boss bar turns `YELLOW` → `RED`, cooldown `60` → `40` ticks).
  3. **Altar Summon & Trophy (`Primal Dragon Crest` & `Sovereign's Ember Heart`):** `PRIMAL_DRAGON_CREST` (`BossSummonItem`, crafted from `Dragon Scale` + `Amber Moss` + `Blaze Powder` + `Gold Ingot`) summons `Embercrown Sovereign` on any `Boss Altar`. Defeating him drops `1` `Sovereign's Ember Heart` (in `artilian:boss_drops`), `3–6` `Dragon Scale`, `2–4` `Amber Moss`, and `1–2` `Starlight Crystal`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, `256×128` GeckoLib model, texture, glowmask, sprites & preview | Pending commit | `tools/art/make_embercrown_sovereign_art.py`, `lint_art.py --phase5 --strict` clean (`entity/embercrown_sovereign`), `preview_geo.py` (`qa/evidence/previews/embercrown_sovereign-preview.png`). |
  | 2 `EmbercrownSovereignEntity`, renderer, items, datagen & GameTests | Pending commit | `EmbercrownSovereignEntity`, `EmbercrownSovereignRenderer` (`AutoGlowingGeoLayer`), `PRIMAL_DRAGON_CREST`, `SOVEREIGNS_EMBER_HEART`, `EMBERCROWN_SOVEREIGN_SPAWN_EGG`, datagen (`runData`), `build`, and 4 `EmbercrownSovereignGameTests` (`222/222` green). Red-proof: flipped `EmbercrownSovereignEntity.fireImmune()` to `false` → `embercrownsovereignattributeselementstageggfireimmunityandloottable` failed → restored green. |
  | 3 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Embercrown Sovereign & Boss Altar in `artilian:dragon_jungle` (`qa/evidence/embercrown-sovereign-2026-11-22.png`). |

- **Tests & Red-proofs (`EmbercrownSovereignGameTests`):** `222/222` green (4 new tests) + `python tools/art/lint_art.py --phase5 --strict` (exit `0`). Red-proof recorded above.
- **Security Gate:** `n/a` (inherits `P3-01`–`P3-03` `BossAltarBlockEntity` single-boss lock, zero block-breaking, and `ChesterEntity` immunity).
- **Done When:** `lint_art.py --phase5 --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Embercrown Sovereign in-game.

### Phase 5 — Stage 9: Twin-Star Endgame Rewards
- [ ] **In Progress (`226/226` GameTests Green; Live Client Check Pending)** — Combined endgame rewards uniting Alex's Eye Realm (`All-Seer's Lens`) and Steve's Dragon Jungle (`Sovereign's Ember Heart`): **Twin-Star Core**, **Twin-Star Blade**, **Twin-Star Harmony Staff**, and 4-piece **Twin-Star Armor**.
- **Why & Decisions:**
  1. **Twin-Star Core (`artilian:twin_star_core`):** Crafted from `All-Seer's Lens` + `Sovereign's Ember Heart` + `Starlight Crystal` + `Sunsteel Ingot` + `Dragon Scale`, yielding `2` cores per boss pair so Alex and Steve can both craft endgame rewards from one co-op victory.
  2. **Twin-Star Blade (`TwinStarBladeItem`, `ArtilianTiers.TWIN_STAR`):** Fire-resistant `Rarity.EPIC` sword (`2800` durability, `11.0F` speed, `6.0F` bonus damage, `30` enchantability). Ignites foes (`3s`), applies `Weakness` (`60` ticks) + `Glowing` (`80` ticks), and bursts `END_ROD`, `PORTAL`, and `DRAGON_BREATH` particles.
  3. **Twin-Star Harmony Staff (`WandSpell.TWIN_STAR_HARMONY`):** `50` Mana, `35` ticks cooldown. Heals & buffs nearby allies/Chester/pets (`4.0F` HP + `Regeneration II` + `Speed I`) while damaging (`10.0F` magic), illuminating (`Glowing`), and knocking back nearby hostiles (`KidSafeTargets`).
  4. **Twin-Star Armor (`ArtilianArmorMaterials.TWIN_STAR`, `TwinStarArmorRenderer`):** `30` total defense (`5/9/11/5`), `4.0F` toughness, `0.25F` knockback resistance, `30` enchantability, `twin_star_armor.geo.json` + `128×64` shaded sheet. Full 4-piece set grants passive `Fire Resistance`, `Strength`, `Night Vision`, and `Regeneration`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core, Blade, Harmony Staff, 4-piece Armor, art (`make_ores_and_gear_art.py`, `make_wand_art.py`), datagen & GameTests | Pending commit | `TwinStarBladeItem`, `TwinStarArmorRenderer`, `twin_star_armor.geo.json`, `ArtilianTiers.TWIN_STAR`, `ArtilianArmorMaterials.TWIN_STAR`, `WandSpell.TWIN_STAR_HARMONY`, `ManaService#castTwinStarHarmonyStaff`, `check_armor_sheets.py` clean, datagen (`runData`), `build`, and 4 `TwinStarEndgameGameTests` (`226/226` green). Red-proof: commented out `MobEffects.NIGHT_VISION` in `ArtilianArmorItem.applySetBonus` → `twinstarfullarmorsetgrantsallfourendgamebuffs` failed → restored green. |
  | 2 Live client verification & evidence | Pending | `./gradlew runClient` screenshot of Twin-Star Blade, Harmony Staff, and Armor (`qa/evidence/twin-star-endgame-2026-11-22.png`). |

- **Tests & Red-proofs (`TwinStarEndgameGameTests`):** `226/226` green (4 new tests). Red-proof recorded above.
- **Security Gate:** `n/a` (endgame crafting, armor buffs, and `KidSafeTargets`-filtered staff).
- **Done When:** `check_armor_sheets.py`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` verifies Twin-Star endgame rewards in-game.

### Phase 5 — Stage 10: Phase 5 Art Pass & Finale
- [x] **Complete — Locked in PR #17 (`v0.2.0`, `229/229` GameTests & Strict Art Lint Clean; Live Client Check Pending)** — Phase 5 art & preview audit (`--phase5` in `lint_art.py` including `PHASE5_ARMORS`), bespoke `128×128` 3D `dragonscale_armor` & `twin_star_armor` + `_glowmask.png` layers (`make_phase5_armors_art.py`), end-to-end Dragon Jungle & 5-phase finale sign-off tests (`Phase5SignOffGameTests`), and `mod_version=0.2.0` release JAR (`build/libs/adventures-in-artilian-0.2.0.jar`).
- **Why & Decisions:** Ensure every Phase 5 dragon, pet dragonling, boss, armor set, block, item, and dimension meets `DESIGN.md`'s 3D Art Standard and plays cleanly end-to-end with kid-safe defaults intact:
  1. **Phase 5 Art Linter (`tools/art/lint_art.py --phase5 --strict`):** Added `PHASE5_ARMORS` (`dragonscale_armor`, `twin_star_armor`) alongside all 7 Phase 5 entities (`canopy_wyvern`, `amber_wyvern`, `storm_glidewing`, `canopy_dragonling`, `amber_dragonling`, `storm_dragonling`, `embercrown_sovereign`) and verified zero UV overlaps, zero transparent holes, and zero flat single-color faces, plus 4-angle `qa/evidence/previews/*-preview.png` contact sheets for both Phase 5 armors.
  2. **Phase 5 Sign-Off & Finale GameTests (`Phase5SignOffGameTests`):** Verifies all 7 Phase 5 GeckoLib entity models, required bones, animation clips, minimum sheet sizes (`256×128` wild dragons/boss, `128×128` dragonlings), `_glowmask.png` sheets, both Phase 5 armor models/sheets, animated `primal_portal.png` + `.mcmeta`, all 9 dragon egg stage textures, Phase 5 block/item textures, `EmbercrownSovereignEntity` telegraph windup floor (`>= 30` ticks), Phase 5 crafting recipes, `DragonJungleDimension` registration, Phase 5 loot tables, and cross-phase finale integration (`allowDestructiveCustomTnt = false`, `Chester` attachment, both `EyeRealmDimension` and `DragonJungleDimension` registered, `twin_star_core` recipe).
  3. **Release Version Bump (`0.2.0`):** Updated `mod_version=0.2.0` in `gradle.properties` and built `build/libs/adventures-in-artilian-0.2.0.jar`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Phase 5 art audit, armor previews, `Phase5SignOffGameTests` & `0.2.0` JAR | Pending commit | Updated `tools/art/lint_art.py` (`PHASE5_ARMORS`), generated `dragonscale_armor-preview.png` & `twin_star_armor-preview.png`, added `Phase5SignOffGameTests` (`229/229` green), bumped `mod_version=0.2.0`, `lint_art.py --phase5 --strict` (exit `0`), `check_armor_sheets.py` clean, `runData`, and `build` (`adventures-in-artilian-0.2.0.jar`). |
  | 2 Live client & family co-op finale sign-off | Pending | `./gradlew runClient` & LAN co-op walkthrough of Eye Realm + Dragon Jungle + Twin-Star Endgame (`qa/evidence/phase5-finale-2026-11-22.png`). |

- **Tests & Red-proofs (`Phase5SignOffGameTests`):** `229/229` green (3 new tests) + `python tools/art/lint_art.py --phase5 --strict` (exit `0`).
- **Security Gate:** `n/a` (art pass, linter, version bump, and finale sign-off; `P1-01`–`P5-01` already `HELD`).
- **Done When:** `lint_art.py --phase5 --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` are green locally & in CI, and live `./gradlew runClient` / LAN co-op verifies the full 5-phase finale.

---

## `2.0.0` Roadmap (Phases 6–10)

Every stage below follows **How Work Flows** (`one stage, one PR, one jar`), bumps the checkpoint version per **Versioning & Checkpoint Policy**, and preserves all kid-safe defaults (`KidSafeTargets`, non-lethal pet fainting, player-bound Chester storage, `allowDestructiveCustomTnt = false`, and boss telegraphs `>= 30` ticks).

### Phase 6: Abilities Overhaul — Weapons, Tools, Armor & Pets (`1.0.1` → `1.1.0`)

- **Goal:** Give every weapon, tool, armor set, and pet a distinct, readable, kid-friendly active/passive ability identity.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.0.1` | Weapons & Tools Active Abilities Pass | Distinct right-click/hit skills & harvest perks across Sunsteel, Starlight, Tier 3, Dragonscale, and Twin-Star gear (`KidSafeTargets`-filtered, Mana/cooldown-balanced). **Stage 1A–1E (`1.0.5`)** + **Stage 1F Ability Diversity Overhaul (`1.0.6`, `266/266` green)**. | ✅ 1A–1F Complete (`1.0.6`) |
| 2 | `1.0.7` | Armor Set Bonuses & Visual/Passive Identity Pass | Distinct 2-piece & 4-piece big-visual passive/reactive perks across all 5 armor sets with HUD badge & particle cues (`272/272` green) | ✅ Complete (`1.0.7`) |
| 3 | `1.0.8` | Pet Signature Abilities, Stances & Elemental Synergies Pass | Upgraded active signature skills for all 18 pets, 6 elemental team synergies, 4 pet stances & Pet Command Whistle controls (`278/278` green) | ✅ Complete (`1.0.8`) |
| 4 | `1.1.0` | Phase 6 Balance, `KidSafeTargets` Security Audit (`P6-01`) & `1.1.0` Checkpoint | Co-op balance pass, red-proven `P6-01` probe across all new abilities, and `1.1.0` CurseForge JAR (`284/284` green) | ✅ Complete (`1.1.0`) |

#### Phase 6 — Stage 1A: Sunsteel Weapons & Tools Abilities (`1.0.1`)
- [ ] **In Progress (`235/235` GameTests Green & `1.0.1` JAR Built; Live Client Check Pending)**
- **Why & Decisions:**
  - **Theme:** **Solar / Warmth / Starter Paladin** across all 5 Sunsteel items (`sunsteel_sword`, `sunsteel_pickaxe`, `sunsteel_axe`, `sunsteel_shovel`, `sunsteel_hoe`).
  - **Shared invariants:**
    - All offensive skills filter through `KidSafeTargets` (never harm players, Chester, villagers, golems, babies, or owned/tamed pets).
    - Mana costs use `ManaService` (server-authoritative, Creative-friendly).
    - Temporary light motes place `minecraft:light` in **air only** and auto-expire after `300` ticks (`15`s) without ever overwriting non-air or `BlockEntity` blocks.
    - Right-click tool actives never conflict with vanilla stripping/tilling/pathing.

  | Item | Ability | Trigger & Cost / Cooldown | Effect |
  |---|---|---|---|
  | **Sunsteel Sword** | **Solar Slash** | Right-Click (`15` Mana, `60`t / `3s`) | 5-block golden arc dealing `6.0` damage, `Glowing` (`60`t), and gentle knockback to `KidSafeTargets` hostiles; grants user `Speed I` (`60`t). |
  | **Sunsteel Pickaxe** | **Sunlit Mining** + **Solar Flare** | Passive (ore break) / `Shift + Right-Click` (`10` Mana, `80`t / `4s`) | Passive: mining ore blocks grants `Haste I` (`60`t). Active: places a temporary level-15 `minecraft:light` mote in air only (auto-removed after `300`t / `15s`). |
  | **Sunsteel Axe** | **Sun-Cleave** | Right-Click in air (`15` Mana, `80`t / `4s`) | 3.5-block front sweep dealing `6.0` damage + `Slowness I` (`40`t) to `KidSafeTargets` hostiles. |
  | **Sunsteel Shovel** | **Warm Scoop** | Passive (block break) | Breaking shovel-mineable blocks grants `Speed I` (`50`t) and pulls dropped items within 3 blocks toward the player. |
  | **Sunsteel Hoe** | **Sunburst Growth** | `Shift + Right-Click` on crop/sapling (`15` Mana, `80`t / `4s`) | Applies a `3×3` bone-meal growth pulse around the targeted crop/sapling. |

- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core Sunsteel abilities & tooltips | Pending commit | `SunsteelAbilities`, `SunsteelEvents`, `SunsteelSwordItem`, `SunsteelPickaxeItem`, `SunsteelAxeItem`, `SunsteelShovelItem`, `SunsteelHoeItem`, `ArtilianItems`, `ArtilianLanguageProvider`, `runData` (`en_us.json`). |
  | 2 GameTests & Red-proofs | Pending commit | `SunsteelAbilitiesGameTests` (`6` new tests, `235/235` green). Red-proofs: bypassed `KidSafeTargets` in `castSolarSlash` → `solarslashhitshostilesandspareskidsafetargets` failed (exit 1); bypassed air-only & `BlockEntity` guard in `castSolarFlare` → `solarflareplacesaironlylightandexpires` failed (exit 1); restored green (`235/235`). |
  | 3 Version bump, build & client verification | Pending | `mod_version=1.0.1` (`adventures-in-artilian-1.0.1.jar`), `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`235/235` green); live `./gradlew runClient` showcase (`qa/evidence/sunsteel-abilities-2026-11-25.png`) & PR pending. |

- **Tests & Red-proofs (`SunsteelAbilitiesGameTests`):**
  - `solarSlashHitsHostilesAndSparesKidSafeTargets` (red-proof: bypass `KidSafeTargets` filter → hits Chester/villager → red)
  - `solarFlarePlacesAirOnlyLightAndExpires` (red-proof: skip air-only guard or expiry cleanup → red)
  - `sunlitMiningGrantsHasteOnOreBreak` (red-proof: disable ore check → red)
  - `sunCleaveDamagesAndSlowsHostiles` (red-proof: omit `Slowness I` → red)
  - `warmScoopGrantsSpeedAndPullsDrops` (red-proof: disable drop pull → red)
  - `sunburstGrowthBonemealsThreeByThreeCrops` (red-proof: limit to single block → red)
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` offensive filtering + air-only light placement safety; zero `BlockEntity` modification).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green locally & in CI; live `./gradlew runClient` verifies all 5 Sunsteel abilities in-game; `adventures-in-artilian-1.0.1.jar` built.

#### Phase 6 — Stage 1B: Starlight Weapons & Tools Abilities (`1.0.4`)
- [ ] **In Progress (`260/260` GameTests Green & `1.0.4` JAR Built; Live Client Check Pending)**
- **Why & Decisions:**
  - **Theme:** **Cosmic / Astral / Gravity & Swiftness** across all 5 Starlight items (`starlight_sword`, `starlight_pickaxe`, `starlight_axe`, `starlight_shovel`, `starlight_hoe`) — a clear step up from Sunsteel (`15–20` Mana, `7.0–7.5` damage, mobility, gravity crowd-control, and deep-caving utility).
  - **Shared invariants:**
    - All offensive and pull skills filter through `KidSafeTargets` (never harm or displace players, Chester, villagers, golems, babies, or owned/tamed pets).
    - Mana costs use `ManaService` (server-authoritative, Creative-friendly).
    - `Starstep Dash` checks solid-block collision along the lunge path so players never clip into walls or suffocate.
    - `Constellation Pulse` ore scan is strictly read-only (particle beacons only; zero block/chunk modification).
    - Zero `BlockEntity` or terrain griefing; right-click tool actives never conflict with vanilla stripping/tilling/pathing.

  | Item | Ability | Trigger & Cost / Cooldown | Effect |
  |---|---|---|---|
  | **Starlight Sword** | **Starstep Dash** | Right-Click (`20` Mana, `70`t / `3.5s`) | Safe 6-block forward astral lunge (stops before solid blocks) leaving a cyan starlight trail; deals `7.5` damage + `Levitation I` (`30`t) to `KidSafeTargets` hostiles along the path, and grants the caster `Slow Falling` (`40`t). |
  | **Starlight Pickaxe** | **Starlit Magnet** + **Constellation Pulse** | Passive (ore break) / `Shift + Right-Click` (`15` Mana, `100`t / `5s`) | Passive: mining ore blocks grants `Haste I` (`80`t) and pulls ore drops within `6` blocks toward the player. Active: grants `Night Vision` (`160`t / `8s`) and emits a `12`-block read-only ore scan marking nearby ores with cyan starlight particle beacons. |
  | **Starlight Axe** | **Gravity Vortex** | Right-Click in air (`20` Mana, `90`t / `4.5s`) | Pulls `KidSafeTargets` hostiles within `5` blocks inward to a point `3.5` blocks ahead, dealing `7.0` damage + `Levitation I` (`35`t). |
  | **Starlight Shovel** | **Meteor Scoop** + **Star-Hop** | Passive (block break) / `Shift + Right-Click` (`15` Mana, `80`t / `4s`) | Passive: breaking shovel-mineable blocks grants `Speed I` (`60`t) and pulls drops within `5` blocks. Active: launches the player upward/forward in a low-gravity hop with `Slow Falling` (`60`t). |
  | **Starlight Hoe** | **Astral Bloom** | `Shift + Right-Click` on crop/sapling/farmland (`20` Mana, `90`t / `4.5s`) | Applies a `5×5` bone-meal growth pulse and hydrates dry farmland within that `5×5` area with teal starlight particles. |

- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core Starlight abilities & tooltips | Pending commit | `StarlightAbilities`, `StarlightEvents`, `StarlightSwordItem`, `StarlightPickaxeItem`, `StarlightAxeItem`, `StarlightShovelItem`, `StarlightHoeItem`, `ArtilianItems`, `ArtilianLanguageProvider`, `runData` (`en_us.json`). |
  | 2 GameTests & Red-proofs | Pending commit | `StarlightAbilitiesGameTests` (`6` new tests, `260/260` green). Red-proofs: bypassed `KidSafeTargets` in `castStarstepDash` → `starstepdashhitshostilesspareskidsafeandstopsatwalls` failed (exit 1); skipped farmland hydration in `castAstralBloom` → `astralbloomgrowsandhydratesfivebyfive` failed (exit 1); restored green (`260/260`). |
  | 3 Version bump, build & client verification | Pending | `mod_version=1.0.4` (`adventures-in-artilian-1.0.4.jar`), `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`260/260` green); live `./gradlew runClient` showcase (`qa/evidence/starlight-abilities-2026-11-26.png`) & PR pending. |

- **Tests & Red-proofs (`StarlightAbilitiesGameTests`):**
  - `starstepDashHitsHostilesSparesKidSafeAndStopsAtWalls` (red-proof: bypass `KidSafeTargets` or wall-stop check → red)
  - `constellationPulseScansOresAndGrantsNightVision` (red-proof: omit `Night Vision` or ore scan → red)
  - `starlitMagnetGrantsHasteAndPullsOreDrops` (red-proof: disable ore check or drop pull → red)
  - `gravityVortexPullsFloatsAndSparesKidSafeTargets` (red-proof: bypass `KidSafeTargets` or omit `Levitation` → red)
  - `starHopLaunchesWithSlowFallingAndMeteorScoopPullsDrops` (red-proof: omit `Slow Falling` or drop pull → red)
  - `astralBloomGrowsAndHydratesFiveByFive` (red-proof: limit to `3×3` or skip farmland hydration → red)
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` offensive/pull filtering, collision-safe dash, read-only ore scan, zero `BlockEntity` modification).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green locally & in CI; live `./gradlew runClient` verifies all 5 Starlight abilities in-game; playable JAR built.

#### Phase 6 — Stage 1C: Tier 3 Prismatic Brimstone Weapons & Tools Abilities (`1.0.2`)
- [ ] **In Progress (`241/241` GameTests Green & `1.0.2` JAR Built; Live Client Check Pending)**
- **Why & Decisions:**
  - **Theme:** **Boss-Forged Prism Crystal + Brimstone Fire** (forged from *Crystal Colossus* + *Captain Brimstone*) across all 5 Tier 3 items (`prismatic_sword`, `prismatic_pickaxe`, `prismatic_axe`, `prismatic_shovel`, `prismatic_hoe`) — a clear step up from Starlight (`20–25` Mana, `9.0–9.5` skill damage, piercing/AoE boss-forged combat skills, and high-tier mining/farming convenience).
  - **Preserved existing behavior:** Keeps `PrismaticSwordItem`'s on-hit `Glowing` (`60`t) + `2s` brimstone embers passive intact.
  - **Shared invariants:**
    - All offensive and pull skills filter strictly through `KidSafeTargets` (never harm or displace players, Chester, villagers, golems, babies, or owned/tamed pets).
    - Mana costs use `ManaService` (server-authoritative, Creative-friendly).
    - Zero terrain fire blocks placed and zero `BlockEntity` modification; `Prism Beam` stops at solid walls.
    - `Vein Pulse` (`Tags.Blocks.ORES` only) and `Prism Excavation` (`BlockTags.MINEABLE_WITH_SHOVEL` matching blocks only, zero fluids) never touch `BlockEntity` blocks; `Prism Smelt` respects Silk Touch.
    - Right-click tool actives never conflict with vanilla stripping/tilling/pathing.

  | Item | Ability | Trigger & Cost / Cooldown | Effect |
  |---|---|---|---|
  | **Prismatic Sword** | **Prism Beam** *(+ existing on-hit Glowing/Embers)* | Right-Click (`25` Mana, `80`t / `4s`) | Fires a piercing `10`-block rainbow-and-ember beam in the look direction (stops at solid walls, zero block/fire griefing); deals `9.5` damage + `Glowing` (`100`t) + `3s` fire to `KidSafeTargets` hostiles along the line, and grants caster `Fire Resistance` (`80`t) + `Speed I` (`60`t). |
  | **Prismatic Pickaxe** | **Prism Smelt** + **Vein Pulse** | Passive (ore break) / `Shift + Right-Click` on ore (`20` Mana, `100`t / `5s`) | Passive: mining ores grants `Haste II` (`80`t), pulls drops within `6` blocks, and auto-smelts smeltable ore drops (disabled if Silk Touch is present). Active: breaks up to `8` connected matching ore blocks (`Tags.Blocks.ORES` only, zero `BlockEntity`) in a `3×3×3` vein with crystal + flame bursts. |
  | **Prismatic Axe** | **Brimstone Slam** | Right-Click in air (`25` Mana, `100`t / `5s`) | Unleashes a `5.5`-block fiery-prism shockwave ring dealing `9.0` damage + `3s` fire + `Weakness I` (`80`t) + outward knockback to `KidSafeTargets` hostiles (zero block breaking, zero fire blocks placed); grants caster `Resistance I` (`60`t). |
  | **Prismatic Shovel** | **Molten Scoop** + **Prism Excavation** | Passive (block break) / `Shift + Right-Click` on shovel-mineable block (`20` Mana, `80`t / `4s`) | Passive: breaking shovel-mineable blocks grants `Speed II` (`60`t) and pulls drops within `6` blocks. Active: clears a `3×3` face of matching `MINEABLE_WITH_SHOVEL` blocks (zero `BlockEntity`, zero fluids) and pulls the drops to the player. |
  | **Prismatic Hoe** | **Prismatic Harvest** | `Shift + Right-Click` on crop/sapling/farmland (`25` Mana, `100`t / `5s`) | Applies a `7×7` bone-meal growth pulse, hydrates dry farmland in `7×7`, and auto-harvests + replants mature crops in `5×5` (pulling drops to the player). |

- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core Prismatic abilities & tooltips | Pending commit | `PrismaticAbilities`, `PrismaticEvents`, `PrismaticSwordItem`, `PrismaticPickaxeItem`, `PrismaticAxeItem`, `PrismaticShovelItem`, `PrismaticHoeItem`, `ArtilianItems`, `ArtilianLanguageProvider`, `runData` (`en_us.json`). |
  | 2 GameTests & Red-proofs | Pending commit | `PrismaticAbilitiesGameTests` (`6` new tests, `241/241` green). Red-proofs: bypassed `KidSafeTargets` in `castPrismBeam` → `prismbeamdamageshostilesspareskidsafeandstopsatwalls` failed (exit 1); bypassed `Tags.Blocks.ORES` & `BlockEntity` guard in `castVeinPulse` → `veinpulseminesconnectedmatchingoresonly` failed (exit 1); restored green (`241/241`). |
  | 3 Version bump, build & client verification | Pending | `mod_version=1.0.2` (`adventures-in-artilian-1.0.2.jar`), `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`241/241` green); live `./gradlew runClient` showcase (`qa/evidence/prismatic-abilities-2026-11-25.png`) & PR pending. |

- **Tests & Red-proofs (`PrismaticAbilitiesGameTests`):**
  - `prismBeamDamagesHostilesSparesKidSafeAndStopsAtWalls` (red-proof: bypass `KidSafeTargets` or wall-stop check → red)
  - `prismSmeltAutoSmeltsOresAndGrantsHasteII` (plus Silk Touch bypass check; red-proof: disable auto-smelt or Silk Touch guard → red)
  - `veinPulseMinesConnectedMatchingOresOnly` (red-proof: allow non-ore / `BlockEntity` → red)
  - `brimstoneSlamDamagesWeakensHostilesAndSparesKidSafe` (red-proof: bypass `KidSafeTargets` or omit `Weakness I` → red)
  - `prismExcavationClearsThreeByThreeShovelBlocksSafely` (red-proof: allow non-shovel / `BlockEntity` → red)
  - `prismaticHarvestGrowsHydratesAndReplantsMatureCrops` (red-proof: limit radius or skip mature crop replant → red)
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` offensive filtering, zero fire blocks placed, tag-only & zero-`BlockEntity` block breaking, wall-stop beam raycast).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green locally & in CI; live `./gradlew runClient` verifies all 5 Prismatic abilities in-game; playable JAR built.

#### Phase 6 — Stage 1D: Tier 4 Dragonscale Weapons & Tools Abilities (`1.0.3`)
- [ ] **In Progress (`248/248` GameTests Green & `1.0.3` JAR Built; Live Client Check Pending)**
- **Why & Decisions:**
  - **Theme:** **Primal Dragon Jungle / Wyvern Breath & Apex Predator** across all 5 Dragonscale items (`dragonscale_sword`, `dragonscale_pickaxe`, `dragonscale_axe`, `dragonscale_shovel`, `dragonscale_hoe`) — a clear step up from Tier 3 Prismatic Brimstone (`25–30` Mana, `11.5–12.0` skill damage, cone/gust combat skills, tunnel/canopy/rake excavation, and `9×9` overgrowth).
  - **Preserved existing behavior:** Keeps `DragonscaleSwordItem`'s on-hit `3s` fire + `Weakness` (`60`t) passive intact.
  - **Shared invariants:**
    - All offensive and knockback skills filter strictly through `KidSafeTargets` (never harm or displace players, Chester, villagers, golems, babies, or owned/tamed pets).
    - Mana costs use `ManaService` via `SunsteelAbilities.consumeAbilityMana` (server-authoritative, Creative-friendly).
    - Zero terrain fire blocks placed and zero `BlockEntity` or fluid modification.
    - Tag-gated block breaking only (`BlockTags.MINEABLE_WITH_PICKAXE`, `BlockTags.LOGS`, `BlockTags.MINEABLE_WITH_SHOVEL`), skipping unbreakables/obsidian (`destroySpeed < 0 || destroySpeed >= 50.0F`) on `Dragon Bore`; Silk Touch respected on `Wyvern Forge` / `Dragon Bore` auto-smelt.
    - Right-click tool actives never conflict with vanilla stripping/tilling/pathing.

  | Item | Ability | Trigger & Cost / Cooldown | Effect |
  |---|---|---|---|
  | **Dragonscale Sword** | **Dragonfire Breath** *(+ existing on-hit Fire/Weakness)* | Right-Click (`30` Mana, `90`t / `4.5s`) | Unleashes a `7`-block dragonfire cone (`DRAGON_BREATH` + `FLAME` particles, zero fire blocks placed) dealing `12.0` damage + `4s` fire + `Weakness II` (`80`t) + knockback to `KidSafeTargets` hostiles; grants caster `Fire Resistance` (`120`t) + `Strength I` (`80`t). |
  | **Dragonscale Pickaxe** | **Wyvern Forge** + **Dragon Bore** | Passive (ore break) / `Shift + Right-Click` on pickaxe-mineable block (`25` Mana, `100`t / `5s`) | Passive: mining ores grants `Haste II` (`100`t), pulls drops within `8` blocks, and auto-smelts smeltable ore drops (disabled if Silk Touch is present). Active: carves a `3×3` tunnel face (up to `9` blocks) of `MINEABLE_WITH_PICKAXE` blocks (zero `BlockEntity`, skips unbreakables/obsidian & fluids), auto-smelts ore drops unless Silk Touch, and pulls drops to the player. |
  | **Dragonscale Axe** | **Wingbeat Roar** + **Canopy Fell** | Right-Click in air (`30` Mana, `100`t / `5s`) / `Shift + Right-Click` on log (`20` Mana, `80`t / `4s`) | Combat active: unleashes a `6.5`-block wingbeat gust dealing `11.5` damage + `Slowness II` (`60`t) + strong outward knockback to `KidSafeTargets` hostiles, and grants caster + nearby friendly players/Chester/tamed pets `Resistance I` (`80`t). Utility active: fells up to `24` connected matching `BlockTags.LOGS` blocks (zero `BlockEntity`) and pulls log drops to the player. |
  | **Dragonscale Shovel** | **Sovereign Scoop** + **Terra Rake** | Passive (block break) / `Shift + Right-Click` on shovel-mineable block (`25` Mana, `90`t / `4.5s`) | Passive: breaking shovel-mineable blocks grants `Speed II` (`80`t) + `Haste I` (`60`t) and pulls drops within `8` blocks. Active: clears a `3×3×2` (up to `18` blocks) pocket of matching `MINEABLE_WITH_SHOVEL` blocks (zero `BlockEntity`, zero fluids) and pulls all drops to the player. |
  | **Dragonscale Hoe** | **Primal Overgrowth** | `Shift + Right-Click` on crop/sapling/farmland (`25` Mana, `90`t / `4.5s`) | Applies a `9×9` double bone-meal growth pulse, hydrates dry farmland in `9×9`, auto-harvests + replants mature crops in `7×7` (pulling drops to the player), and grants caster `Regeneration I` (`80`t). |

- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core Dragonscale abilities & tooltips | Pending commit | `DragonscaleAbilities`, `DragonscaleEvents`, `DragonscaleSwordItem`, `DragonscalePickaxeItem`, `DragonscaleAxeItem`, `DragonscaleShovelItem`, `DragonscaleHoeItem`, `ArtilianItems`, `ArtilianLanguageProvider`, `runData` (`en_us.json`). |
  | 2 GameTests & Red-proofs | Pending commit | `DragonscaleAbilitiesGameTests` (`7` new tests, `248/248` green). Red-proofs: bypassed `KidSafeTargets` in `castDragonfireBreath` → `dragonfirebreathhitsconehostilesspareskidsafeandnofireblocks` failed (exit 1); bypassed `BlockEntity`/obsidian guard in `isDragonBoreBreakable` → `dragonborecarvesthreebythreesafelyskippingblockentitiesandobsidian` failed (exit 1); restored green (`248/248`). |
  | 3 Version bump, build & client verification | Pending | `mod_version=1.0.3` (`adventures-in-artilian-1.0.3.jar`), `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`248/248` green); live `./gradlew runClient` showcase & PR pending. |

- **Tests & Red-proofs (`DragonscaleAbilitiesGameTests`):**
  - `dragonfireBreathHitsConeHostilesSparesKidSafeAndNoFireBlocks` (red-proof: bypass `KidSafeTargets` filter → hits Villager/Chester → red)
  - `wyvernForgeAutoSmeltsOresAndRespectsSilkTouch` (red-proof: disable auto-smelt or Silk Touch guard → red)
  - `dragonBoreCarvesThreeByThreeSafelySkippingBlockEntitiesAndObsidian` (red-proof: bypass `BlockEntity`/obsidian guard → breaks Chest/Obsidian → red)
  - `wingbeatRoarDamagesHostilesSparesKidSafeAndBuffsAllies` (red-proof: bypass `KidSafeTargets` or omit ally `Resistance I` → red)
  - `canopyFellBreaksConnectedMatchingLogsOnly` (red-proof: allow non-log or `BlockEntity` → red)
  - `terraRakeClearsThreeByThreeByTwoShovelBlocksSafely` (red-proof: allow non-shovel / `BlockEntity` → red)
  - `primalOvergrowthGrowsHydratesNineByNineAndReplantsSevenBySeven` (red-proof: limit radius or skip mature crop replant → red)
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` offensive filtering, zero fire blocks placed, tag-only & zero-`BlockEntity` block breaking, obsidian/unbreakable protection).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green locally & in CI; live `./gradlew runClient` verifies all 5 Dragonscale abilities in-game; `adventures-in-artilian-1.0.3.jar` built.

#### Phase 6 — Stage 1E: Twin-Star Weapons & Tools Abilities (`1.0.5`)
- [x] **Locked In (`268/268` GameTests Green & `1.0.5` JAR Built; PR Open)**
- **Why & Decisions:**
  - **Theme:** **Mythic Dual-Realm Finale (Eye Realm + Dragon Jungle)** across all 6 Twin-Star items (`twin_star_blade`, `twin_star_staff`, plus 4 new `Rarity.EPIC` fire-resistant tools: `twin_star_pickaxe`, `twin_star_axe`, `twin_star_shovel`, `twin_star_hoe`) — the capstone step above Dragonscale (`25–40` Mana, `14.0–15.0` skill damage, co-op ally healing/cleansing/buffs, `3×3×2` quarry + `16`-block ore scan, `36`-log harvest, `5×5` excavate, and `11×11` genesis).
  - **Preserved existing behavior:** Keeps `TwinStarBladeItem`'s on-hit `3s` fire + `Weakness` (`60`t) + `Glowing` (`80`t) passive and `TwinStarStaffItem`'s Right-Click *Twin-Star Harmony* spell intact.
  - **Shared invariants:**
    - All offensive skills filter strictly through `KidSafeTargets` (never harm or displace players, Chester, villagers, golems, babies, or owned/tamed pets).
    - Mana costs use `ManaService` via `SunsteelAbilities.consumeAbilityMana` (server-authoritative, Creative-friendly).
    - Zero terrain fire blocks placed and zero `BlockEntity` or fluid modification; `Eclipse Twin-Slash` stops at solid walls.
    - Tag-gated block breaking only (`BlockTags.MINEABLE_WITH_PICKAXE`, `BlockTags.LOGS`, `BlockTags.MINEABLE_WITH_SHOVEL`), skipping unbreakables/obsidian (`destroySpeed < 0 || destroySpeed >= 50.0F`) on `Twin-Star Quarry`; Silk Touch respected on `Astral Sight` / `Twin-Star Quarry` auto-smelt.
    - `make_ores_and_gear_art.py --twin-star-tools` generates only the 4 new tool PNGs without overwriting Phase 5 Stage 10 `128×128` armor sheets.

  | Item | Ability | Trigger & Cost / Cooldown | Effect |
  |---|---|---|---|
  | **Twin-Star Blade** | **Eclipse Twin-Slash** *(+ existing on-hit Fire/Weakness/Glowing)* | Right-Click (`35` Mana, `90`t / `4.5s`) | Fires converging Eye-Realm & Dragonfire arcs `9` blocks forward (stops at walls, zero fire blocks), dealing `15.0` dmg + `4s` fire + `Weakness II` (`100`t) + `Glowing` (`120`t) to `KidSafeTargets` hostiles; heals caster & allies/Chester/pets (`6` blocks) for `2.0` HP and grants caster `Speed II` (`80`t) + `Strength I` (`80`t). |
  | **Twin-Star Harmony Staff** | **Twin-Star Sanctuary** *(+ existing Right-Click Twin-Star Harmony)* | `Shift + Right-Click` (`40` Mana, `120`t / `6s`) | `8`-block co-op sanctuary ring: cleanses harmful effects & extinguishes fire on caster, players, Chester, and tamed pets; grants `Absorption II` (`160`t) + `Resistance I` (`120`t) + `Regeneration II` (`100`t); pushes back & applies `Slowness II` (`80`t) to `KidSafeTargets` hostiles. |
  | **Twin-Star Pickaxe** | **Astral Sight** + **Twin-Star Quarry** | Passive (ore break) / `Shift + Right-Click` on pickaxe block (`30` Mana, `100`t / `5s`) | Passive: mining ores grants `Haste III` (`100`t), pulls drops within `10` blocks, and auto-smelts ores (respects Silk Touch). Active: carves a `3×3×2` tunnel of `MINEABLE_WITH_PICKAXE` blocks (zero `BlockEntity`, skips obsidian/unbreakables & fluids), auto-smelts ores unless Silk Touch, pulls drops, and emits a `16`-block read-only ore-beacon pulse. |
  | **Twin-Star Axe** | **Sovereign Gaze** + **Worldtree Harvest** | Right-Click in air (`35` Mana, `100`t / `5s`) / `Shift + Right-Click` on log (`25` Mana, `80`t / `4s`) | Combat: `7.5`-block twin-realm shockwave dealing `14.0` dmg + `Glowing` (`100`t) + `Slowness II` (`80`t) + knockback to `KidSafeTargets` hostiles; grants caster & allies `Absorption I` (`100`t) + `Speed I` (`80`t). Utility: fells up to `36` connected matching `BlockTags.LOGS` blocks (zero `BlockEntity`) and pulls drops. |
  | **Twin-Star Shovel** | **Starlight Glide** + **Eclipse Excavate** | Passive (block break) / `Shift + Right-Click` on shovel block (`25` Mana, `90`t / `4.5s`) | Passive: breaking shovel-mineable blocks grants `Speed II` (`100`t) + `Haste II` (`80`t) and pulls drops within `10` blocks. Active: clears a `5×5` face of matching `MINEABLE_WITH_SHOVEL` blocks (zero `BlockEntity`, zero fluids) and pulls drops. |
  | **Twin-Star Hoe** | **Twin-Realm Genesis** | `Shift + Right-Click` on crop/sapling/farmland (`30` Mana, `90`t / `4.5s`) | Hydrates dry farmland in `11×11`, applies triple bone-meal pulse in `11×11`, auto-harvests + replants mature crops in `9×9` (pulling drops), and grants caster & allies `Regeneration II` (`80`t). |

- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Tool textures, abilities, items, datagen & tooltips | `0859d75` | `make_ores_and_gear_art.py --twin-star-tools`, `TwinStarAbilities`, `TwinStarEvents`, `TwinStarBladeItem`, `TwinStarStaffItem`, `TwinStarPickaxeItem`, `TwinStarAxeItem`, `TwinStarShovelItem`, `TwinStarHoeItem`, `ArtilianItems`, `ArtilianCreativeTabs`, datagen (`runData`), `en_us.json`. |
  | 2 GameTests & Red-proofs | `0859d75` | `TwinStarAbilitiesGameTests` (`8` new tests, `268/268` green). Red-proofs: bypassed `KidSafeTargets` in `castEclipseTwinSlash` → `eclipsetwinslashhitshostilesspareskidsafestopsatwallsandhealsallies` failed (exit 1); bypassed `BlockEntity`/obsidian guard in `isTwinStarQuarryBreakable` → `twinstarquarrycarvesthreebythreebytwosafelyskippingblockentitiesandobsidian` failed (exit 1); restored green (`268/268`). |
  | 3 Version bump, build & PR | `0859d75` | `mod_version=1.0.5` (`adventures-in-artilian-1.0.5.jar`), `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`268/268` green); PR open to `main` (live co-op / `runClient` showcase after deployment). |

- **Tests & Red-proofs (`TwinStarAbilitiesGameTests`):**
  - `eclipseTwinSlashHitsHostilesSparesKidSafeStopsAtWallsAndHealsAllies` (red-proof: bypass `KidSafeTargets` → hits Villager → red)
  - `twinStarSanctuaryCleansesBuffsAlliesAndSlowsHostilesSafely`
  - `astralSightAutoSmeltsOresGrantsHasteIIIAndRespectsSilkTouch`
  - `twinStarQuarryCarvesThreeByThreeByTwoSafelySkippingBlockEntitiesAndObsidian` (red-proof: bypass `BlockEntity`/obsidian guard → breaks Chest/Obsidian → red)
  - `sovereignGazeDamagesHostilesSparesKidSafeAndBuffsAllies`
  - `worldtreeHarvestFellsConnectedMatchingLogsOnly`
  - `eclipseExcavateClearsFiveByFiveShovelBlocksSafely`
  - `twinRealmGenesisGrowsHydratesElevenByElevenAndReplantsNineByNine`
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` offensive filtering, zero fire blocks placed, tag-only & zero-`BlockEntity` block breaking, obsidian/unbreakable protection, wall-stop raycast).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green locally & in CI; live `./gradlew runClient` verifies all 6 Twin-Star items in-game; `adventures-in-artilian-1.0.5.jar` built.

#### Phase 6 — Stage 1F: Ability Diversity Overhaul (`1.0.6`)
- [x] **Complete (`266/266` GameTests Green, Red-Proofs Confirmed, `1.0.6` JAR Built)**
- **Why & Decisions:** Alex & Steve felt Stages 1A–1E repeated the same mechanics across tiers (e.g., 5 bonemeal+replant hoes, 3 AoE-dig shovels, 4 forward-wave swords). Stage 1F gives each tier and slot its own distinct toy:
  - **Sunsteel (Paladin & Light):** Sword **Solar Guard** (3s Absorption II + Resistance I barrier that counter-bounces attackers), Pickaxe **Sun-Lantern** (16-block raycast air-only light orb lasting 30s + dark-cave Haste), Axe **Springboard Slam** (upward hop + Slowness II stun), Shovel **Sun-Bridge** (5-block temporary yellow glass bridge in air for 6s), Hoe **Sun-Sprout** (`3×3` crop bloom or healing dandelions on grass/dirt).
  - **Starlight (Cosmic & Physics):** Sword **Starstep Dash** *(kept)*, Pickaxe **Cosmic Sonar & Item Vacuum** (14-block read-only ore scan + 16-block item vacuum), Axe **Gravity Vortex** *(kept)*, Shovel **Moon-Bounce Pad** (8s co-op trampoline launching allies with Slow Falling + Jump Boost II), Hoe **Star-Seed** (5-bounce homing bolt in air / 8-block row replant on crops).
  - **Prismatic (Crystal & Forge):** Sword **Prism Boomerang** (12-block out-and-back rainbow slice hitting twice, wall-safe), Pickaxe **Chain Vein-Mine** (12-block connected ore pop + auto-smelt, respects Silk Touch), Axe **Brimstone Leap** (collision-safe leap into fiery slam + Fire Resistance), Shovel **Magma-Sieve** (25% bonus treasure drops + `3×3` Sand→Glass / Gravel→Flint smelt), Hoe **Fire-Scythe Whirlwind** (5-block ember spin with life-steal + mature crop replant).
  - **Dragonscale (Primal & Heavy):** Keeps **Dragonfire Breath**, **Dragon Bore** (`3×3` tunnel), **Wingbeat Roar + Canopy Fell**, and **Terra Rake** (`3×3×2` dig) as the sole tier for each; Hoe becomes **Primal Vines** (`Slowness IV` + `Weakness I` vine snare in air / instant 8-pulse sapling-to-tree on saplings).
  - **Twin-Star (Mythic & Co-op):** Blade **Eclipse Blink-Strike** (12-block lock-on teleport behind target + cleave + ally heal), Harmony Staff *(kept)*, Pickaxe **Astral Phase** (10s buff warping mined drops straight into Chester), Axe **Twin-Realm Orbit** (2 orbiting sparks auto-zapping nearby hostiles for 8s + ally Absorption I), Shovel **Star-Glide** (5s low-gravity hover-glide with zero fall damage), Hoe **Pet Rally** (48-block pet teleport + heal/buff in air / `11×11` Twin-Realm Genesis on crops).
- **Tests & Red-proofs (`266/266` green):**
  - Red-proof #1: bypassed `KidSafeTargets` in `SunsteelAbilities.handleSolarGuardHit` → `solarguardshieldsplayerbounceshostilesandspareskidsafe` failed (exit 1) → restored green.
  - Red-proof #2: bypassed air-only / `BlockEntity` guard in `SunsteelAbilities.castSunBridge` → `sunbridgeplacesaironlyglassandexpires` failed (exit 1) → restored green.
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` across all new combat/counter/boomerang/orbit skills, air-only & zero-`BlockEntity` `Sun-Lantern`/`Sun-Bridge`, collision-safe `Brimstone Leap`/`Eclipse Blink-Strike`, Chester-bound `Astral Phase`).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`266/266` green), `adventures-in-artilian-1.0.6.jar` built.

#### Phase 6 — Stage 2: Armor Set Bonuses & Visual/Passive Identity Pass (`1.0.7`)
- [x] **Complete (`272/272` GameTests Green, Red-Proofs Confirmed, `1.0.7` JAR Built)**
- **Why & Decisions:** Give every armor set an unmistakable **always-visible co-op signature** at 2 pieces and a **big spectacle trigger** at 4 pieces, plus a color-coded `ArmorSetHudOverlay` badge above the Mana bar and `(2/4)` / `(4/4)` hover tooltips:
  - **Sunsteel (Solar Paladin):** 2pc **Walking Sun** (moving air-only `minecraft:light` halo + golden trail); 4pc **Solar Nova** (reactive golden flame + firework shockwave launching `KidSafeTargets` hostiles back with `Glowing` + `Absorption II`).
  - **Starlight (Cosmic Comet):** 2pc **Comet Jump** (`Jump Boost II` + cyan starlight jump rings + 50% fall damage reduction); 4pc **Meteor Slam** (mid-air Sneak comet dive landing in a `SONIC_BOOM` + cyan-violet galaxy shockwave floating `KidSafeTargets` hostiles with `Levitation II` + `Slow Falling`).
  - **Prismatic (Rainbow Forge):** 2pc **Rainbow Trail** (`Fire Resistance` + cycling rainbow sprint ribbon); 4pc **Orbiting Prism Crystals** (3 visibly orbiting rainbow orbs auto-zapping nearby hostiles every `30`t + reactive rainbow firework dome on hit).
  - **Dragonscale (Primal Dragon):** 2pc **Dragon Wings Glide** (`Fire Resistance` + giant emerald-amber particle dragon wings in mid-air + Sneak `Slow Falling` glide); 4pc **Dragon's Breath Vortex** (`Strength I` + Ender Dragon roar + swirling `DRAGON_BREATH` vortex when wearer or nearby owned pet is hit, granting `Resistance I` to wearer, Chester, and pets).
  - **Twin-Star (Mythic Co-op):** 2pc **Twin-Star Halo & Sibling Tether** (`Night Vision` + `Fire Resistance` + orbiting gold/violet halo + starlight tether beams to nearby allies/Chester/pets); 4pc **Supernova Sanctuary** (`Strength I` + `Regeneration I` + `-25%` Mana discount on abilities + towering double-helix healing/buffing allies & blasting hostiles).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core armor bonuses, Mana discount & events | `phase-6-stage-2-armor-set-bonuses` | `ArtilianArmorItem` (`countSetPieces`, `hasTwoPieceSet`, `hasFullSet`, tooltips), `SunsteelAbilities#consumeAbilityMana` (`-25%` Twin-Star discount), `ArmorSetBonuses`, `ArmorSetEvents`. |
  | 2 HUD badge, lang keys & datagen | `phase-6-stage-2-armor-set-bonuses` | `ArmorSetHudOverlay`, `ArtilianClient` HUD layer registration, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.0.7` build | `phase-6-stage-2-armor-set-bonuses` | `ArmorSetBonusesGameTests` (`6` new tests, `272/272` green), `mod_version=1.0.7` (`adventures-in-artilian-1.0.7.jar`). |

- **Tests & Red-proofs (`ArmorSetBonusesGameTests`, `272/272` green):**
  - Red-proof #1: bypassed `KidSafeTargets.isValidOffensiveTarget` in `ArmorSetBonuses.triggerSolarNova` → `sunsteelsolarnovablastshostilesspareskidsafeandshields` failed (exit 1) → restored green.
  - Red-proof #2: bypassed air-only / `BlockEntity` guard in `ArmorSetBonuses.updateWalkingSunLight` / `chooseAirLightPos` → `sunsteelwalkingsunplacesaironlylightandcleansup` failed (exit 1) → restored green.
- **Security Gate:** Feeds into Phase 6 `P6-01` (`KidSafeTargets` across all reactive/auto-zap/shockwave armor triggers, zero fire blocks placed, zero block breaking, air-only & zero-`BlockEntity` `Walking Sun` light placement).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`272/272` green), `adventures-in-artilian-1.0.7.jar` built.

#### Phase 6 — Stage 3: Pet Signature Abilities, Stances & Elemental Synergies Pass (`1.0.8`)
- [x] **Complete (`278/278` GameTests Green, Red-Proofs Confirmed, `1.0.8` JAR Built)**
- **Why & Decisions:** Give every pet species a distinct combat signature skill, give players direct tactical control with a `Pet Command Whistle` and 4 stances, and reward multi-pet / co-op teams with elemental synergies:
  - **4 Pet Stances (`PetStance`, persisted in NBT `"Stance"`):** `GUARD` (default), `AGGRESSIVE` (wider `16`-block autonomous scan, still `isValidAutonomousBattleTarget`-filtered), `PASSIVE` (follows without attacking), and `HOLD` (holds position without attacking). Existing `toggleSitting` / `isSitting` behavior preserved.
  - **Pet Command Whistle (`PetWhistleItem`):** Right-click an owned pet to cycle its stance; `Shift + Right-Click` in air to cycle all owned pets within `48` blocks in lockstep; normal `Right-Click` in air to rally owned pets (extinguish, heal `2.0F`, `Speed I`, teleport non-holding stragglers `> 10` blocks). Rejects non-owners cleanly.
  - **18 Species Signature Abilities (`PetSignatureAbilities`):** Distinct combat signatures and particle/sound telegraphs for all 18 pet species (`Crystal Fox` *Prism Shard Nova*, `Ember Drake` *Cinder Breath Cone*, `Zaphox` *Chain Arc Dash*, `Galecorn` *Tailwind Gust*, `Peepkin` *Starlit Blink-Hex*, `Prismling` *Prismatic Adaptation*, `Flurrywing` *Frost Gale Ring*, `Frogduck` *Tidal Splash Hop*, `Zapkin` *Static Overcharge* restoring `8` Mana, `Sunbeam` *Solar Halo Pulse*, `Shadow Wisp` *Umbral Siphon*, `Cinder Crag` *Magma Quake*, `Blinky` *Ocular Gaze Beam*, `Canopy Dragonling` *Verdant Breath*, `Amber Dragonling` *Amber Flame Burst*, `Storm Dragonling` *Tempest Chain*, `Fangwing` *Nightfang Lunge*, `Viner` *Tidal Vine Snare*), all strictly filtered through `PetService.isValidBattleTarget` with zero fire blocks or terrain griefing.
  - **6 Elemental Team Synergies (`PetElementalSynergies`):** `STEAM_SURGE` (`FIRE`+`WATER`, `1.15x` + `Fire Resistance`), `SUPERCONDUCTOR` (`ELECTRIC`+`ICE`, `1.20x` + bonus `Slowness I`), `BLOOM_TIDE` (`NATURE`+`WATER`, `Regeneration I`), `ECLIPSE_HARMONY` (`STARLIGHT`/`SUNSTEEL`+`SHADOW`, `1.15x` + `Night Vision` + `Glowing`), `PRISMATIC_STORM` (`DRAGON`+any / `CRYSTAL`+`ELECTRIC`/`AIR`, `1.15x` + `Speed I`), and `SOLAR_BASTION` (`SUNSTEEL`+`EARTH`/`FIRE`, `Resistance I`). Activates with `2+` tamed pets within `16` blocks (`Prismling` acts as a wildcard); damage multiplier capped at `1.25x`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Stances, Pet Command Whistle & art/recipe | `phase-6-stage-3-pet-abilities-stances-synergies` | `PetStance`, `ArtilianPetEntity` (`STANCE`, `PetAutonomousTargetGoal`), `PetWhistleItem`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `pet_whistle.png`. |
  | 2 18 Species Signatures & Elemental Synergies | `phase-6-stage-3-pet-abilities-stances-synergies` | `PetSignatureAbilities`, `PetElementalSynergies`, `PetService#performElementalAttack`, `PetEvents#onPlayerTick`, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.0.8` build | `phase-6-stage-3-pet-abilities-stances-synergies` | `PetAbilitiesAndStancesGameTests` (`6` new tests, `278/278` green), `PetRosterGameTests` cleanup, `mod_version=1.0.8` (`adventures-in-artilian-1.0.8.jar`). |

- **Tests & Red-proofs (`PetAbilitiesAndStancesGameTests`, `278/278` green):**
  - Red-proof #1: bypassed `PetService.isValidBattleTarget` in `PetSignatureAbilities.findValidHostiles` → `speciessignatureabilitieshithostilesandsparekidsafe` failed (exit 1) → restored green.
  - Red-proof #2: bypassed `pet.isOwner(player)` check in `PetWhistleItem.interactLivingEntity` → `whistlesparesotherplayerspets` failed (exit 1) → restored green.
- **Security Gate:** Feeds into Phase 6 `P6-01` (`PetService.isValidBattleTarget` across all 18 species AoE/chain signatures, `pet.isOwner(player)` enforcement on `PetWhistleItem`, zero fire blocks placed, zero block breaking).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`278/278` green), `adventures-in-artilian-1.0.8.jar` built.

#### Phase 6 — Stage 4: Phase 6 Balance, `KidSafeTargets` Security Audit (`P6-01`) & `1.1.0` Checkpoint
- [x] **Complete (`284/284` GameTests Green, `P6-01` Red-Proofs Confirmed, `1.1.0` JAR Built)**
- **Why & Decisions:** Audit every Phase 6 ability (weapons, tools, armor set bonuses, pet signatures, and Pet Command Whistle) for kid-safety, co-op balance, and `BlockEntity` / terrain protection before shipping the `1.1.0` Phase 6 checkpoint:
  1. **Befriended Uncaptured Pet Protection (`KidSafeTargets.isValidOffensiveTarget`):** Added `entity instanceof ArtilianPetEntity pet && (pet.isTamed() || pet.isBefriended())` exclusion so newly hatched or befriended uncaptured pets (without an `ownerUUID` yet) are never harmed by Phase 6 AoE skills.
  2. **Primary-Target Guard (`PetSignatureAbilities.triggerSignature`):** Added `if (target == null || !PetService.isValidBattleTarget(owner, target)) return;` at the entry of `triggerSignature` so direct calls cannot apply damage or debuffs to kid-safe targets.
  3. **Co-op Balance Tuning (`TwinStarAbilities.TWIN_REALM_ORBIT_ZAP_INTERVAL_TICKS`):** Tuned Twin-Star Axe's passive orbit zap interval from `10` ticks (`2` zaps/sec) to `20` ticks (`1` zap/sec) so it feels mythic without passively melting bosses.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Audit fixes & balance tuning | `phase-6-stage-4-balance-security-audit` | `KidSafeTargets#isValidOffensiveTarget`, `PetSignatureAbilities#triggerSignature`, `TwinStarAbilities.TWIN_REALM_ORBIT_ZAP_INTERVAL_TICKS = 20`. |
  | 2 `Phase6SecurityProbes` (`P6-01`) & `Phase6SignOffGameTests` | `phase-6-stage-4-balance-security-audit` | `Phase6SecurityProbes` (`4` probes) + `Phase6SignOffGameTests` (`2` sign-off tests), `284/284` green. |
  | 3 Red-proofs, `security/abilities/README.md`, `1.1.0` build & docs | `phase-6-stage-4-balance-security-audit` | `P6-01` red-proofs confirmed, `security/abilities/README.md`, `security/FINDINGS.md`, `mod_version=1.1.0` (`adventures-in-artilian-1.1.0.jar`). |

- **Tests & Red-proofs (`Phase6SecurityProbes` + `Phase6SignOffGameTests`, `284/284` green):**
  - Red-proof #1: commented out `ArtilianPetEntity` `isTamed() || isBefriended()` check in `KidSafeTargets.isValidOffensiveTarget` → `p6_01_weaponandtoolabilitiesspareallkidsafetargetsandbefriendedpets` & `p6_01_armorsetbonusesspareallkidsafetargetsandplaceaironlylight` failed (exit 2) → restored green.
  - Red-proof #2: commented out `PetService.isValidBattleTarget` guard in `PetSignatureAbilities.triggerSignature` → `p6_01_petsignaturesandwhistleenforcekidsafeandowneronlycontrols` failed (exit 1) → restored green.
- **Security Gate (`P6-01`, `security/abilities/README.md`, `security/FINDINGS.md`):** `HELD` across all 4 `Phase6SecurityProbes` (`284/284` green).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`284/284` green), `adventures-in-artilian-1.1.0.jar` built.

### Phase 7: In-Game Guidebook, Quests & Advancements (`1.1.1` → `1.2.0`)

- **Goal:** Help Alex and Steve discover every biome, pet, recipe, boss, and dimension in-game without external docs.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.1.1` | Artilian Field Guide | Illustrated kid-friendly in-game guidebook granted on first login + craftable | ✅ Complete (`1.1.1`) |
| 2 | `1.1.2` | Co-op Player Locator Bar | Bedrock-style top-center player compass HUD with mini skin heads, distance, elevation arrows & cross-dimension badges | ✅ Complete (`1.1.2`) |
| 3 | `1.1.3` | Advancement Tree & Progression Tracker | Full `artilian` Advancement tab covering Phases 1–5 + `2.0` milestones | ✅ Complete (`1.1.3`) |
| 4 | `1.1.4` | Bestiary & Pet-Dex Discovery Log | Auto-unlocking entries for pets, mobs, dragons, and bosses with elemental matchups & treats | ✅ Complete (`1.1.4`) |
| 5 | `1.2.0` | Co-op Quest Board & `1.2.0` Checkpoint | Repeatable co-op bounty quests with treat/cosmetic rewards and `1.2.0` CurseForge JAR | ✅ Complete (`1.2.0`) |

#### Phase 7 — Stage 1: Artilian Field Guide (`1.1.1`)
- [x] **Complete (`288/288` GameTests Green, Red-Proofs Confirmed, `1.1.1` JAR Built)**
- **Why & Decisions:** Give Alex & Steve an illustrated, zero-dependency in-game guidebook granted once on first login and cheaply craftable (`Book + Gold Nugget`), covering Phases 1–6:
  1. **Per-player starter grant (`FieldGuideData`, `ArtilianAttachments.FIELD_GUIDE`, `copyOnDeath()`):** `FieldGuideService.handleLogin` grants 1 `FieldGuideItem` on first join and sets `starterGuideGranted = true` so subsequent logins never duplicate it.
  2. **Dist-safe content & screen (`FieldGuideContent`, `FieldGuideItem`, `FieldGuideScreen`):** 8 chapters / 18 pages with `Supplier<Item>` showcase icons, hover item tooltips, wrapped early-reader text, `DESIGN.md` arcane slate/gold/teal styling, keyboard navigation, and `isPauseScreen() == false` for LAN co-op.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Data, attachment, service & events | `phase-7-stage-1-field-guide` | `FieldGuideData`, `ArtilianAttachments.FIELD_GUIDE`, `FieldGuideService`, `FieldGuideEvents`. |
  | 2 Content model, item, screen & art | `phase-7-stage-1-field-guide` | `FieldGuideContent` (8 chapters / 18 pages), `FieldGuideItem`, `FieldGuideScreen`, `ArtilianClient`, `make_field_guide_art.py`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `ArtilianLanguageProvider`. |
  | 3 GameTests, red-proofs & `1.1.1` build | `phase-7-stage-1-field-guide` | `FieldGuideGameTests` (`4` new tests, `288/288` green), `mod_version=1.1.1` (`adventures-in-artilian-1.1.1.jar`). |

- **Tests & Red-proofs (`FieldGuideGameTests`, `288/288` green):**
  - Red-proof #1: bypassed `if (data.isStarterGuideGranted()) return false;` in `FieldGuideService.handleLogin` → `firstlogingrantsfieldguideonceandsecondlogindoesnotduplicate` failed (exit 1) → restored green.
  - Red-proof #2: skipped `KEY_STARTER_GUIDE_GRANTED` in `FieldGuideData.serializeNBT` → `fieldguidedatasurvivessaveloadanddeathcopy` failed (exit 1) → restored green.
- **Security Gate:** `n/a` (client-side read-only UI + per-player starter grant flag).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`288/288` green), `adventures-in-artilian-1.1.1.jar` built.

#### Phase 7 — Stage 2: Co-op Player Locator Bar (`1.1.2`)
- [x] **Complete (`298/298` GameTests Green, `P7-01` Red-Proofs Confirmed, `1.1.2` JAR Built)**
- **Why & Decisions:** Let Alex & Steve spot each other at a glance anywhere in co-op without typing coordinates or opening F3:
  1. **HUD Layout (Ages 5 & 7, `DESIGN.md` compliant):** Slim `182×14` top-center compass strip styled in Artilian's slate/gold/teal palette (`#2B2338` / `#3A2F4D` / `#6A5A8C` / `#FF9F38`), auto-shifting down when vanilla Boss Bars are visible (`CustomizeGuiOverlayEvent.BossEventProgress`) so it never overlaps Boss Bars, XP, `ManaHudOverlay`, or `ArmorSetHudOverlay`. Auto-hides in singleplayer (when no other players are online).
  2. **Markers, Distance & Elevation:** Renders each other same-dimension player's `8×8` skin face (with crisp colored frame) sliding horizontally across a `±75°` view arc (`PlayerLocatorMath`); players behind the viewer clamp to the left/right bar edge with `<` / `>` chevrons. Shows compact distance (`42m` / `1.2km`) and a small `▲` / `▼` elevation indicator when `|ΔY| >= 12` blocks.
  3. **Cross-Dimension Badges:** Players in another dimension (Overworld, Nether, End, Eye Realm, Dragon Jungle) display as a compact dimension-tinted badge below the bar so siblings never wonder where the other player went.
  4. **Server-Authoritative Sync (`PlayerLocatorSyncPayload`):** Lightweight server-to-client NeoForge `CustomPacketPayload` (zero `net.minecraft.client.*` imports) broadcast every `10` ticks and on login/logout/respawn/dimension-change so tracking works across unlimited distance.
  5. **Kid-Safe Config (`ArtilianConfig`):** `enablePlayerLocator` (default `true`) and `hideSneakingPlayersOnLocator` (default `false` so younger kids don't accidentally vanish when crouching; toggleable for hide-and-seek). Spectators are always excluded from non-spectators' snapshots (`P7-01`).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Config, server snapshot service & payload | Pending commit | `ArtilianConfig` (`enablePlayerLocator`, `hideSneakingPlayersOnLocator`), `PlayerLocatorEntry`, `PlayerLocatorMath`, `PlayerLocatorService`, `PlayerLocatorSyncPayload`, `PlayerLocatorEvents`, `ArtilianMod`. |
  | 2 Client cache, HUD overlay & lang | Pending commit | `PlayerLocatorClientCache`, `PlayerLocatorHudOverlay`, `ArtilianClient` GUI layer + handler wiring, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.1.2` build | Pending commit | `PlayerLocatorGameTests` (`5` new tests, `298/298` green), `P7-01` red-proofs (bypassed spectator, kill-switch, and sneak-hide guards → all `3` tests failed, exit `3`; restored green), `mod_version=1.1.2`, `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`adventures-in-artilian-1.1.2.jar`). |

- **Tests & Red-proofs (`PlayerLocatorGameTests`):**
  - `sameDimensionPlayersIncludedWithAccurateRelativeCoordinates`
  - `crossDimensionPlayersReportedWithDimensionKey`
  - `spectatorsHiddenFromSurvivalPlayers` (red-proof: bypass spectator filter → red)
  - `configKillSwitchDisablesLocatorSnapshots` (red-proof: ignore `enablePlayerLocator` → red)
  - `optionalSneakHidingRespectsConfigToggle` (red-proof: ignore `hideSneakingPlayersOnLocator` → red)
- **Security Gate:** `P7-01` (`HELD` in `security/FINDINGS.md`: spectator privacy enforcement, `enablePlayerLocator` kill-switch, sneak-hide toggle, and strictly read-only client HUD).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green (`298/298`), `adventures-in-artilian-1.1.2.jar` built; live `./gradlew runClient` / LAN co-op check pending family playtest.

#### Phase 7 — Stage 3: Advancement Tree & Progression Tracker (`1.1.3`)
- [x] **Complete (`302/302` GameTests Green, Red-Proofs Confirmed, `1.1.3` JAR Built)**
- **Why & Decisions:** Give Alex & Steve a full `artilian` Advancement tab (20 milestones spanning Starter, Pets, Bosses, Eye Realm, Dragon Jungle, and Twin-Star Endgame) plus a kid-friendly **Adventure Tracker** integrated into the Artilian Field Guide (`FieldGuideScreen`):
  1. **Single Source of Truth (`PlayerAdvancements` + `ArtilianAdvancements`):** All 20 milestones (`root` → `twin_star_legend`) are standard datagen advancements in `data/artilian/advancement/*.json` using vanilla triggers (`inventory_changed`, `player_killed_entity`, `changed_dimension`, `location`) plus server-authoritative custom triggers (`ProgressionService` for pet capture, Blinky capture, Level 5 / 50 Friendship bond, dragon egg hatch, and full 4-piece Artilian armor sets).
  2. **Field Guide Adventure Tracker (`ProgressionSyncPayload` + `ProgressionClientCache` + `FieldGuideScreen`):** Syncs `completedIds` to the client on login, respawn, and advancement earn (with `hasChannel` guard). `FieldGuideScreen` adds a `Progress (X/20)` / `Guide` header toggle, progress bar, highlighted **"Next Adventure"** hint card, and 4 paginated checklist pages with hover tooltips.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Progression catalog, service, payload & hooks | `phase-7-stage-3-advancements` | `ArtilianAdvancements` (20 milestones), `ProgressionSnapshot`, `ProgressionService`, `ProgressionSyncPayload`, `ProgressionEvents`, `ArtilianMod`, `PetService` & `DragonEggBlock` hooks. |
  | 2 Datagen, client cache & Field Guide Tracker | `phase-7-stage-3-advancements` | `ArtilianAdvancementProvider`, `ArtilianDataGen`, `ArtilianLanguageProvider`, `ProgressionClientCache`, `ArtilianClient`, `FieldGuideScreen` (`Progress` mode), `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.1.3` build | `phase-7-stage-3-advancements` | `AdvancementProgressionGameTests` (`4` new tests, `302/302` green), red-proofs confirmed, `mod_version=1.1.3`, `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`adventures-in-artilian-1.1.3.jar`). |

- **Tests & Red-proofs (`AdvancementProgressionGameTests`, `302/302` green):**
  - `allTwentyAdvancementsLoadWithValidLangKeysAndParentChain`
  - `inventoryTriggersGrantRootSunsteelAndTwinStarAdvancements`
  - `customMilestonesGrantOnPetCaptureBlinkyLevelingDragonHatchAndFullArmor` (red-proof: `ProgressionService.isAdvancementGrantingEnabled() = false` → failed, exit 2)
  - `progressionSnapshotTracksCountsAndSuggestsNextMilestone` (red-proof #1: `isAdvancementGrantingEnabled() = false` → failed; red-proof #2: `collectSnapshot` returning `EMPTY` → failed, exit 1)
- **Security Gate:** `n/a` (server-authoritative `PlayerAdvancements` + read-only client HUD/tracker).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green (`302/302`), `adventures-in-artilian-1.1.3.jar` built; live `./gradlew runClient` / LAN co-op check pending family playtest.

#### Phase 7 — Stage 4: Bestiary & Pet-Dex Discovery Log (`1.1.4`)
- [x] **Complete (`307/307` GameTests Green, Red-Proofs Confirmed, `1.1.4` JAR Built)**
- **Why & Decisions:** Give Alex & Steve an automatic, kid-friendly Bestiary & Pet-Dex inside the Artilian Field Guide covering all **31** Artilian creatures (`18` Pets, `6` Mobs, `3` Wild Dragons, `4` Bosses):
  1. **Authoritative Catalog & Matchups (`BestiaryCatalog`, `BestiaryCategory`, `DiscoveryStatus`):** Monotonic per-creature progression (`UNDISCOVERED` → `SEEN` → `MASTERED`) with element summaries, `Strong vs` / `Weak vs` computed from `PetElement`, habitats, pet care hints, and Field Tips (`All-Types` support for `Prismling`).
  2. **Automatic Discovery & Co-op Boss Credit (`BestiaryData` with `copyOnDeath()`, `BestiaryService`, `BestiaryEvents`, `BestiarySyncPayload`):** `24`-block periodic proximity scan records `SEEN`; feeding/befriending pets or hatching Dragon Eggs (`16`-block co-op radius) records `SEEN`; capturing a pet (`PetService`) or defeating a mob/dragon records `MASTERED`; defeating any Boss credits `MASTERED` to the killer and all co-op players within `48` blocks.
  3. **Field Guide Bestiary UI (`BestiaryClientCache`, `FieldGuideScreen`):** Adds `Bestiary (X/31)` header toggle, category filter sidebar (`All`, `Pets`, `Mobs`, `Dragons`, `Bosses`), paginated discovery list, and clickable Detail Card view with `< Back` navigation, status badges, and `BiomeTreat` care hints.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Catalog, data, service, events & payload | `phase-7-stage-4-bestiary` | `BestiaryCategory`, `DiscoveryStatus`, `BestiaryCatalog` (31 entries), `BestiaryData` (`copyOnDeath()`), `BestiarySyncPayload`, `BestiaryService`, `BestiaryEvents`, `ArtilianAttachments`, `ArtilianMod`, `PetService` & `DragonEggBlock` hooks. |
  | 2 Client cache, Field Guide Bestiary UI & lang | `phase-7-stage-4-bestiary` | `BestiaryClientCache`, `ArtilianClient`, `FieldGuideScreen` (`ViewMode.BESTIARY` list + detail card), `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.1.4` build | `phase-7-stage-4-bestiary` | `BestiaryGameTests` (`5` new tests, `307/307` green), red-proofs confirmed, `mod_version=1.1.4`, `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`adventures-in-artilian-1.1.4.jar`). |

- **Tests & Red-proofs (`BestiaryGameTests`, `307/307` green):**
  - `allThirtyOneEntriesHaveValidEntitiesIconsElementsAndLangKeys`
  - `nearbyScanDiscoversCreaturesAndCaptureOrDefeatUpgradesToMastered`
  - `bossDefeatCreditsNearbyCoopPlayersAndDragonHatchRecordsSeen`
  - `bestiaryDataSurvivesSaveLoadAndDeathCopy` (red-proof #2: omitted `"Entries"` in `BestiaryData.serializeNBT` → failed, exit 1)
  - `elementalMatchupsReflectPetElementTable`
  - Red-proof #1: `BestiaryService.isAutoDiscoveryEnabled() = false` → `bossdefeatcreditsnearbycoopplayersanddragonhatchrecordsseen` & `nearbyscandiscoverscreaturesandcaptureordefeatupgradestomastered` failed (exit 2) → restored green.
- **Security Gate:** `n/a` (per-player `BestiaryData` attachment + read-only client cache/UI).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green (`307/307`), `adventures-in-artilian-1.1.4.jar` built; live `./gradlew runClient` / LAN co-op check pending family playtest.

#### Phase 7 — Stage 5: Co-op Quest Board & `1.2.0` Checkpoint
- [x] **Complete (`312/312` GameTests Green, `P7-02` Red-Proofs Confirmed, `1.2.0` JAR Built)**
- **Why & Decisions:** Give Alex & Steve a shared **Co-op Quest Board** block + Field Guide `Quests` tab where both siblings contribute to the same 3 active bounties and each player claims their own Biome Treats & fun/cosmetic rewards:
  1. **Shared World Bounties (`QuestBoardSavedData`, `QuestCatalog`):** 12 repeatable kid-friendly quests across Gathering (`MINE_SUNSTEEL`, `MINE_STARLIGHT`, `CHOP_ARTILIAN_LOGS`), Pet Care (`FEED_PET_TREATS`, `BOND_WITH_PET`, `CAPTURE_PET`, `HATCH_OR_FEED_DRAGON`), Combat (`DEFEAT_HOSTILES`, `DEFEAT_ARTILIAN_ENEMIES`, `DEFEAT_ARTILIAN_BOSS`), and Exploration (`VISIT_EYE_REALM`, `VISIT_DRAGON_JUNGLE`). Stored on Overworld `DimensionDataStorage` (`artilian_quest_board`) with 3 active slots, per-slot `instanceId`, and `claimedBy` UUID set.
  2. **Server-Authoritative Claim & Rotation (`QuestBoardService`, `QuestActionPayload`, `P7-02`):** Enforces `!player.isSpectator()`, valid `slotIndex`, matching `instanceId`, completed progress, and one claim per player per `instanceId`. Auto-rotates when all online non-spectators claim; manual swaps enforce a `200`-tick cooldown on incomplete slots while completed+claimed slots swap immediately.
  3. **Block, Keepsake & UI (`QuestBoardBlock`, `AdventureBadgeItem`, `QuestBoardScreen`, `FieldGuideScreen`):** Placeable/craftable `Co-op Quest Board` block, celebratory `Adventure Badge` item (firework/sparkle burst + `Speed I` + `Glowing` on 40-tick cooldown), `DESIGN.md`-styled `QuestBoardScreen`, and `Quests (!)` header button in `FieldGuideScreen`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art, core quest catalog, saved data, service & payloads | `phase-7-stage-5-quest-board` | `make_quest_board_art.py`, `QuestCategory`, `QuestObjectiveType`, `QuestReward`, `QuestDefinition`, `QuestCatalog` (12 quests), `QuestBoardSavedData`, `QuestBoardSyncPayload`, `QuestActionPayload`, `QuestBoardService`, `QuestEvents`, `QuestBoardBlock`, `AdventureBadgeItem`, `PetService` & `DragonEggBlock` hooks. |
  | 2 Client screen, Field Guide button & datagen | `phase-7-stage-5-quest-board` | `QuestBoardClientCache`, `QuestBoardScreen`, `FieldGuideScreen` (`Quests` header button), `ArtilianClient`, `ArtilianBlocks`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianMod`, datagen providers, `./gradlew runData`. |
  | 3 GameTests, `P7-02` red-proofs & `1.2.0` build | `phase-7-stage-5-quest-board` | `QuestBoardGameTests` (`5` new tests, `312/312` green), `P7-02` & persistence red-proofs confirmed, `mod_version=1.2.0`, `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`adventures-in-artilian-1.2.0.jar`). |

- **Tests & Red-proofs (`QuestBoardGameTests`, `312/312` green):**
  - `allTwelveQuestsHaveValidIconsRewardsAndLangKeys`
  - `coopProgressSharedAcrossPlayersAndCompletesQuest`
  - `p7_02_claimValidationPreventsUncompletedDuplicateStaleAndSpectatorClaims` (red-proof #1: bypassed `slot.claimedBy().contains(player.getUUID())` in `QuestBoardService.tryClaimReward` → failed, exit 1)
  - `questBoardSavedDataSurvivesSaveAndReload` (red-proof #2: omitted `KEY_SLOTS` in `QuestBoardSavedData.save` → failed, exit 1)
  - `refreshRotatesToFreshNonDuplicateQuestAndRespectsCooldown`
- **Security Gate:** `P7-02` (`HELD` in `security/FINDINGS.md`: server-authoritative claim validation preventing uncompleted, duplicate, stale-`instanceId`, and spectator claims).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` green (`312/312`), `adventures-in-artilian-1.2.0.jar` built; live `./gradlew runClient` / LAN co-op check pending family playtest.

### Phase 8: Pet Evolution, Rideable Dragons & Battle Arenas (`1.2.1` → `1.3.0`)

- **Goal:** Deepen the pet bond with leveling, evolved forms, rideable dragon mounts, and safe friendly sparring.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.2.1` | Pet Leveling, XP & Friendship Progression | Stored on `PetRosterData` (`copyOnDeath()`), stat scaling & milestone perks | ✅ Complete (`1.2.1`) |
| 2 | `1.2.2` | Pet Evolution System & Evolved Forms | Evolution Shards/Stones + bespoke Art-Gate GeckoLib evolved models & glowmasks (Flagship batch first) | ✅ Complete (`1.2.2`) |
| 3 | `1.2.3` | Rideable Adult Dragon Mounts | Grow hatched dragonlings into rideable `Canopy`/`Amber`/`Storm` dragons with kid-friendly flying controls & zero fall-death dismount | ✅ Complete (`1.2.3`) |
| 4 | `1.2.4` | Pet Battle Arena & Friendly Sparring | Non-lethal co-op duels between Alex & Steve's teams (`P8-01` zero loss + auto-heal) | ✅ Complete (`1.2.4`) |
| 5 | `1.3.0` | Phase 8 Art Pass, Co-op Playtest & `1.3.0` Checkpoint | Art lint + co-op verification and `1.3.0` CurseForge JAR | ✅ Complete (`1.3.0`) |

#### Phase 8 — Stage 1: Pet Leveling, XP & Friendship Progression (`1.2.1`)
- [x] **Complete (`293/293` GameTests Green, Red-Proofs Confirmed, `1.2.1` JAR Built)**
- **Why & Decisions:** Researched Cobblemon (player-scoped persistent storage + combat XP + friendship tiers) and Doggy Talents Next (treat-driven leveling + petting care loop so younger players can progress without grinding kills):
  1. **Dual Progression Path (`PetProgression`):** Pets level `1 → 20` (`xpRequiredForNextLevel = 20 + (level - 1) * 15`) via combat hits/kills (`5` XP/hit, `15` XP/kill, `+2` Friendship/kill) **and** owner Biome Treats (`12` XP, `+15` Friendship) + owner petting (`+5` Friendship on `600`t cooldown).
  2. **Authoritative Persistence (`PetRosterData` + `CapturedPetData`):** `level`, `xp`, and `friendship` are stored on `PetRosterData` (`copyOnDeath()`) and mirrored into `CapturedPetData` with backward-compatible optional codec defaults (`1`, `0`, `0`).
  3. **Idempotent Attribute Scaling & Milestones:** Named `AttributeModifier`s (`pet_level_health` `+1.0/lv`, `pet_level_attack` `+0.35/lv`, `pet_level_speed` `+1%/lv`) prevent modifier stacking across recalls. Milestones: Lv 5 (`-20`t faint recovery), Lv 10 (`45`t signature cooldown), Lv 15 (owner `Speed I` on signature), Lv 20 (`1.10x` Apex Companion damage), plus Friendship tiers (`Buddy` → `Soulbound` at 100 for `1.15x` damage, `Regeneration I` on signature, and `-20`t faint recovery).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Core progression, roster & crystal data | `phase-8-stage-1-pet-leveling` | `PetProgression`, `PetRosterData`, `CapturedPetData` (backward-compatible codec). |
  | 2 Entity/service wiring, tooltip & lang | `phase-8-stage-1-pet-leveling` | `ArtilianPetEntity`, `PetService`, `CaptureCrystalItem`, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, red-proofs & `1.2.1` build | `phase-8-stage-1-pet-leveling` | `PetLevelingGameTests` (`5` new tests, `293/293` green), `mod_version=1.2.1` (`adventures-in-artilian-1.2.1.jar`). |

- **Tests & Red-proofs (`PetLevelingGameTests`, `293/293` green):**
  - Red-proof #1: returned `false` in `PetProgression.isProgressionScalingEnabled()` → `combatandtreatawardxplevelupandscalestats` failed (exit 1) → restored green.
  - Red-proof #2: commented out `tag.putInt(KEY_LEVEL, record.level())` in `PetRosterData.serializeNBT` → `progressionpersistsinrostersaveloadanddeathcopy` failed (exit 1) → restored green.
- **Security Gate:** `n/a` (owner-only checks on `feedBiomeTreat` and `petCompanion` verified in `nonOwnerCannotFeedOrPetToModifyProgression`).
- **Evidence & Done When:** `./gradlew runData`, `./gradlew build`, `./gradlew runGameTestServer` (`293/293` green), `adventures-in-artilian-1.2.1.jar` built.

#### Phase 8 — Stage 2: Pet Evolution System & Evolved Forms — Flagship + Standard Batch (`1.2.2`)
- [x] **Complete (`322/322` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `1.2.2` JAR Built)**
- **Art Brief (Pass-1 Evolved Forms, `256×128` + `_glowmask.png`):**
  1. **Prismtail Fox (`crystal_fox_evolved`):** `~1.05`b tall armored crystalline fox; dark twilight-slate undercoat + frost-white coat + starlight-cyan & prism-amethyst facets; sculpted shoulder pauldrons, recessed 3D eye sockets, floating angled prismatic crown shard, and twin fanned crystal-tipped tails; `_glowmask.png` on eyes, chest crystal, spine ridge, crown shard, and tail tips.
  2. **Solarwing Drake (`ember_drake_evolved`):** `~1.2`b tall mature drake; volcanic-obsidian + canopy-emerald scales + sunsteel-gold horns/chest plate + ember-flame wings; broad 2-segment swept wings and forked blazing-tip tail; `_glowmask.png` on eyes, chest core, wing membranes, and tail forks.
  3. **Tempestcorn (`galecorn_evolved`):** `~1.2`b tall storm-alicorn fox; storm-navy barding + cloud-ivory coat + sky-cyan horn/hooves; tall angled spiral storm horn, shoulder wind-crest winglets, and layered cyclone-plume tail; `_glowmask.png` on eyes, horn, winglets, hooves, and tail crest.
  4. **Magma Titan (`cinder_crag_evolved`):** `~1.5`b tall volcanic colossus; charred basalt + crimson stone strata + blazing magma core; broad beveled shoulder pauldrons, 5-spire angled lava crown, recessed 3D furnace visor, and heavy gauntlet fists; `_glowmask.png` on visor, furnace core, crown spires, and gauntlets.
  5. **Voltphox (`zaphox_evolved`):** Sleek, crouched winged lightning-cheetah / fox-elephant (`~1.05`b tall); 2-segment tapered feline torso (`body` + tucked `waist`) with storm-indigo collar and organic cheetah spots, digitigrade 2-segment cheetah legs with swept hocks & cyan-striped paws, forward-reaching neck, expressive Zaphox eyes with cheetah tear-marks, bold S-curving trumpeting elephant trunk with plasma tip, 2-segment sweeping curved ivory tusks, hybrid flared elephant side-ears + pointed fox ear tips, swept-back lightning crown crest, V-splayed jagged cyan/volt/white-hot lightning-bolt wings (zero fire tones), and Z-kink whip-bolt tail; `_glowmask.png` on eyes, forehead gem, trunk plasma tip, ear/crown accents, lightning-bolt wings, paw stripes, and tail fin.
  6. **Starweaver (`peepkin_evolved`):** Celestial hovering star-oracle (`~1.15`b tall); twilight-slate lower robe & crescent shoulder mantle anchoring frost-white body, star-halo crown arch, recessed 3D central star-eye socket with vertical slit pupil & amethyst/cyan iris, twin arched orbital eyebud stalks with crown tufts, swept feathered star-plume ear-wings, and hanging star-lantern pendulum tail; `_glowmask.png` on central iris, orbital eyebuds, crown halo runes, ear-plume star tips, and tail eye.
  7. **Solarchon (`sunbeam_evolved`):** Radiant hovering/striding legendary Sunsteel seraph-colossus (`~1.85`b tall); volcanic-obsidian trim & beveled pauldrons anchoring forged Sunsteel-gold cuirass, recessed solar chest core, long front flame-streamer banner, smiling golden sun-head with 3D sunburst ray-crown, 2-tier bladed spiky solar wings (`4` wings + tips), and armored Sunsteel greave legs; `_glowmask.png` on solar chest core, eyes, crown ray tips, wing blade edges, and front flame-streamer core.
  8. **Stargazer (`blinky_evolved`):** Hovering Eye Realm astral orb guardian (`~1.3`b tall); volcanic-obsidian & twilight-slate armored shell anchoring recessed gold ocular frame, cosmic magenta/cyan eye with vertical slit pupil, angled 3D astrolabe halo ring, flanking floating crystal prisms, and 3 trailing arcane energy tendrils; `_glowmask.png` on cosmic iris & glint, astrolabe ring runes, crystal prism cores, and tendril tips.
  9. **Tidebloom (`viner_evolved`):** Grounded botanical-tidal lotus sentinel (`~1.45`b tall); splayed articulated root-feet, emerald-teal vine stalk with twilight-slate calyx, long hooked vine arms with water-thorn tips, and water-core blossom face ringed by golden & teal lotus petals; `_glowmask.png` on water-core eyes, forehead dewdrop, inner petal veins, and vine-hook water tips.
  10. **Prismarch (`prismling_evolved`):** Legendary all-types prismatic sovereign knight (`~4.5`b tall at `2.0F` scale); obsidian/slate armored greaves & torso with frost-white breastplate, recessed glowing amethyst/cyan chest prism core, layered crystal shoulder pauldrons, 3-spire prismatic crown, faceted crystal gauntlets with energy-blade claws, and a 6-shard floating elemental crystal halo arch; `_glowmask.png` on eyes, chest prism core, crown spires, gauntlet crystals/claws, and halo shards.
  11. **Glaciara (`flurrywing_evolved`):** Ascended 4-winged frost-seraph snow monarch (`~3.1`b tall at `2.0F` scale); sculpted snow base with glacial icicle skirt, royal storm-indigo winter mantle & glowing snowflake chest core, expressive icy-cyan eyes with carrot nose & crystal-trimmed crown-hat, winter-mittened branch arms with glowing frost-crystal wand, and 4 grand aurora-frost cutout fairy wings; `_glowmask.png` on eyes, icicle skirt, chest snowflake, crown crystal, wand tip, and aurora wing veins.
  12. **Tidequack (`frogduck_evolved`):** Royal amphibious lily-armor frog & golden-winged duck duo (`~1.58`b tall at `1.15F` scale); storm-teal armored frog torso with emerald lily-cap, bright cyan front chest-face, glowing tidal chest crest, angled side gill-fins, 4 webbed legs, and perched golden-orange royal duck with cyan tidal crown & outstretched gold/cyan cutout wings; `_glowmask.png` on frog eyes, chest crest, gill-fins, duck eyes, crown, and wing feather tips.
  13. **Voltkin (`zapkin_evolved`):** Supercharged tesla striker (`~1.75`b tall at `1.25F` scale); storm-indigo insulator armor & sprinter legs with volt boots, blazing lightning-bolt chest core, angled pauldrons, twin angled back tesla coils, swept-back jagged lightning horns, glowing plasma-orb gauntlets, and flanking cutout lightning arcs; `_glowmask.png` on eyes, chest core, boots, horns, tesla coils, plasma gauntlets, and floating sparks.
  14. **Umbrax (`shadow_wisp_evolved`):** Ascended umbral wraith sovereign (`~3.0`b tall at `2.2F` scale); tapered volcanic-obsidian & twilight-slate wraith cloak with glowing amethyst rift chest core, spectral shoulder pauldrons, iconic blocky head with horned obsidian hood-crest, floating amethyst crescent halo, 3-pronged glowing amethyst shadow claws, and trailing violet wisp-tipped legs; `_glowmask.png` on eyes, chest rift, crescent halo, claws, and leg wisp tips.
  15. **Dreadwing (`fangwing_evolved`):** Ascended twilight bat sovereign (`~1.6`b tall / `~2.3`b wingspan at `1.15F` scale); armored obsidian/slate torso with glowing crimson/amethyst chest sigil, fierce crimson-magenta eyes, prominent ivory fangs, tall angled bat ears with glowing inner membranes, twin hanging shadow-tail ribbons, and broad 2-segment cutout twilight-amethyst/crimson bat wings; `_glowmask.png` on eyes, chest sigil, ear membranes, wing veins, and tail tips.
- **Why & Decisions:**
  1. **Evolution Requirements (`PetEvolution`):** Tamed flagship pets at **Level `10+`** and **Friendship `50+` (`Devoted`)** can evolve via right-click with an **Evolution Stone** (crafted from **Evolution Shards** + Starlight Crystal).
  2. **Stat & Combat Scaling:** Evolved pets gain idempotent named modifiers (`pet_evolved_health` `+8.0`, `pet_evolved_attack` `+2.5`, `pet_evolved_speed` `+8%`), `1.20x` combat damage multiplier, `-10`t signature cooldown (min `30`t), and `+1` max target / `+1.5F` bonus damage on flagship signature abilities (`Chain Arc Dash` scales to `3` targets / `4.0F` for Voltphox).
  3. **Authoritative Persistence & Client Model Swapping:** `evolved` persists in `PetRosterData` (`copyOnDeath()`), `CapturedPetData` (using a `MapCodec` for progression fields to keep flat JSON/NBT keys under DFU's 16-field `group()` limit), `ArtilianPetEntity` synched data + NBT, and `CrystalFoxModel`/`EmberDrakeModel`/`GalecornModel`/`CinderCragModel`/`ZaphoxModel` (`AutoGlowingGeoLayer` automatically renders `*_evolved_glowmask.png`).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief & Evolved GeckoLib Assets | `phase-8-stage-2-pet-evolution` | `tools/art/make_evolved_pets_art.py` (`4` evolved `.geo.json`, `.png`, `_glowmask.png`, `.animation.json` + `evolution_shard.png`, `evolution_stone.png`), `lint_art.py --strict` clean. |
  | 2 Evolution System, Items, Persistence & Models | `phase-8-stage-2-pet-evolution` | `PetEvolution`, `EvolutionStoneItem`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `ArtilianLanguageProvider`, `PetRosterData`, `CapturedPetData`, `ArtilianPetEntity`, `PetService`, `PetSignatureAbilities`, `CaptureCrystalItem`, 4 client `GeoModel`s. |
  | 3 GameTests, Red-Proofs & `1.2.2` Build | `phase-8-stage-2-pet-evolution` | `PetEvolutionGameTests` (`5` new tests, `317/317` green), `mod_version=1.2.2` (`adventures-in-artilian-1.2.2.jar`). |
  | 4 Voltphox (`zaphox_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Rebuilt `build_zaphox_evolved()` as a distinct cheetah-sprinter rig (`--zaphox` flag), `qa/evidence/previews/zaphox_evolved.png` 4-angle preview, `lint_art.py --strict` clean, `PetEvolution`, `ZaphoxModel`, `PetSignatureAbilities` (`triggerChainArcDash`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`317/317` green). |
  | 5 Starweaver (`peepkin_evolved`) & Solarchon (`sunbeam_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Added `build_peepkin_evolved()` (`--peepkin`) & `build_sunbeam_evolved()` (`--sunbeam`), `qa/evidence/previews/peepkin_evolved.png` & `sunbeam_evolved.png` 4-angle previews, `lint_art.py --strict` clean, `PetEvolution`, `PeepkinModel`, `SunbeamModel`, `PetSignatureAbilities` (`triggerStarlitBlinkHex`, `triggerSolarHaloPulse`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`318/318` green). |
  | 6 Stargazer (`blinky_evolved`) & Tidebloom (`viner_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Added `build_blinky_evolved()` (`--blinky`) & `build_viner_evolved()` (`--viner`), `qa/evidence/previews/blinky_evolved.png` & `viner_evolved.png` 4-angle previews, `lint_art.py --strict` clean, `PetEvolution`, `BlinkyModel`, `VinerModel`, `PetSignatureAbilities` (`triggerOcularGazeBeam`, `triggerTidalVineSnare`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`319/319` green). |
  | 7 Prismarch (`prismling_evolved`) & Glaciara (`flurrywing_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Added `build_prismling_evolved()` (`--prismling`) & `build_flurrywing_evolved()` (`--flurrywing`), `qa/evidence/previews/prismling_evolved.png` & `flurrywing_evolved.png` 4-angle previews, `lint_art.py --strict` clean, `PetEvolution`, `PrismlingModel`, `FlurrywingModel`, `PetSignatureAbilities` (`triggerPrismaticAdaptation`, `triggerFrostGaleRing`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`320/320` green). |
  | 8 Tidequack (`frogduck_evolved`) & Voltkin (`zapkin_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Added `build_frogduck_evolved()` (`--frogduck`) & `build_zapkin_evolved()` (`--zapkin`), `qa/evidence/previews/frogduck_evolved.png` & `zapkin_evolved.png` 4-angle previews, `lint_art.py --strict` clean, `PetEvolution`, `FrogduckModel`, `ZapkinModel`, `PetSignatureAbilities` (`triggerTidalSplashHop`, `triggerStaticOvercharge`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`321/321` green). |
  | 9 Umbrax (`shadow_wisp_evolved`) & Dreadwing (`fangwing_evolved`) | `plan/2026-12-03-buildable-mech-suits` | Added `build_shadow_wisp_evolved()` (`--shadow-wisp`) & `build_fangwing_evolved()` (`--fangwing`), `qa/evidence/previews/shadow_wisp_evolved.png` & `fangwing_evolved.png` 4-angle previews, `lint_art.py --strict` clean, `PetEvolution`, `ShadowWispModel`, `FangwingModel`, `PetSignatureAbilities` (`triggerUmbralSiphon`, `triggerNightfangLunge`), `ArtilianLanguageProvider`, `PetEvolutionGameTests` (`322/322` green). |

- **Tests & Red-proofs (`PetEvolutionGameTests`, `317/317` green):**
  - Red-proof #1: returned `false` in `PetEvolution.isEvolutionEnabled()` → `evolutionrequiresleveltenanddevotedfriendship` failed (exit 5) → restored green.
  - Red-proof #2: commented out `tag.putBoolean(KEY_EVOLVED, record.evolved())` in `PetRosterData.serializeNBT` → `evolvedstatepersistsacrossrecallfaintsaveloadanddeathcopy` failed (exit 1) → restored green.
- **Security Gate:** `n/a` (owner-only, tamed-only, and species/requirement checks verified in `nonOwnerWildAndAlreadyEvolvedPetsAreBlocked`).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`322/322` green), `adventures-in-artilian-1.2.2.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 8 — Stage 3: Rideable Adult Dragon Mounts (`1.2.3`)
- [x] **Complete (`327/327` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `1.2.3` JAR Built)**
- **Art Brief (Pass-1 Adult Dragon Mounts, `256×128` + `_glowmask.png`):**
  1. **Canopy Sky-Wyvern (`canopy_dragon_adult`):** 4-legged jungle dragon (`~2.0`b tall) with dark jungle-slate/emerald scales, amber horns/claws, sculpted leather & Sunsteel-trimmed 3D riding saddle + backrest + side stirrups, snout bridle, and `_glowmask.png` on eyes, horns, wing veins, and emerald saddle crest.
  2. **Amber Flame-Wyvern (`amber_dragon_adult`):** Bipedal volcanic wyvern (`~2.1`b tall) with obsidian armor plates, molten belly/chest vents, dark-steel & amber-trimmed 3D riding saddle + pommel + stirrups, barbed stinger tail, and `_glowmask.png` on eyes, chest vents, wing edges, tail stinger, and saddle core.
  3. **Storm Sky-Dragon (`storm_dragon_adult`):** Sleek sky-strider dragon (`~1.95`b tall) with storm-indigo scales, electric-cyan & gold crests, Starlight-trimmed 3D riding saddle + stirrups, forked lightning tail, and `_glowmask.png` on eyes, horn/spine bolts, wing filaments, tail forks, and saddle trim.
- **Why & Decisions:**
  1. **Dragon Saddle Growth (`DragonMount` & `DragonSaddleItem`):** Tamed hatched `Canopy`, `Amber`, and `Storm` dragonlings at **Level `8+`** and **Friendship `40+`** grow into saddled rideable adult mounts via right-click with a craftable **Dragon Saddle** (Leather + Dragon Scale + Sunsteel Ingot + Saddle + Starlight Crystal), leaving `EvolutionStoneItem` rejecting dragonlings as tested in Stage 2.
  2. **Kid-Friendly Flight & Species Perks (`PetDragonEntity` & `DragonMountInputPayload`):** Owner-only mounting (`canAddPassenger` / `getControllingPassenger`), stable airborne hover (zero downward drop when neutral), `Space` to climb, `C` (`key.artilian.dragon_descend`) to descend, gentle look-pitch glide, `1.0`b step-height boost on ground, and species perks (`Storm` fastest flight `0.68`, `Amber` grants rider `Fire Resistance` + `+18` HP, `Canopy` emerald trail + verdant breath).
  3. **Zero Fall-Death Dismount Protection (`DragonMount.applySafeDismountProtection`):** Dismounting, recalling, or fainting while airborne clears `fallDistance` and grants `Slow Falling` (`160`t) + `Damage Resistance` (`60`t).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief & Adult Mount Assets | `phase-8-stage-3-dragon-mounts` | `tools/art/make_dragon_mounts_art.py` (`3` adult `.geo.json`, `.png`, `_glowmask.png`, `.animation.json` with `fly` clip + `dragon_saddle.png`), `qa/evidence/previews/*_dragon_adult.png`, `lint_art.py --strict` clean. |
  | 2 Mount Rules, Saddle, Flight & Persistence | `phase-8-stage-3-dragon-mounts` | `DragonMount`, `DragonSaddleItem`, `DragonMountInputPayload`, `DragonMountClientEvents`, `ArtilianPetEntity`, `PetDragonEntity`, `PetService`, `CaptureCrystalItem`, `PetSignatureAbilities`, `PetDragonModel`, `PetDragonRenderer`, `ArtilianMod`, `ArtilianClient`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, Red-Proofs & `1.2.3` Build | `phase-8-stage-3-dragon-mounts` | `DragonMountGameTests` (`5` new tests, `327/327` green), `mod_version=1.2.3` (`adventures-in-artilian-1.2.3.jar`). |

- **Tests & Red-proofs (`DragonMountGameTests`, `327/327` green):**
  - Red-proof #1: returned `false` in `DragonMount.isDragonMountingEnabled()` → all `5` `DragonMountGameTests` failed (exit 5) → restored green.
  - Red-proof #2: returned `false` in `DragonMount.isSafeDismountEnabled()` → `airborneDismountAndFaintGrantZeroFallDeathSlowFalling` failed (exit 1) → restored green.
- **Security Gate:** `n/a` (owner-only saddling/riding, wild-dragonling rejection, and safe-dismount on faint/recall verified in `DragonMountGameTests`).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`327/327` green), `adventures-in-artilian-1.2.3.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 8 — Stage 4: Pet Battle Arena & Friendly Sparring (`1.2.4`)
- [x] **Complete (`332/332` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `P8-01` HELD, `1.2.4` JAR Built)**
- **Why & Decisions:** Let Alex and Steve run friendly co-op pet duels without risking fainting cooldowns, lost items, or bystander harm:
  1. **Craftable `PetBattleArenaBlock` & `PetBattleArenaBlockEntity`:** Two players right-click to register Corner A and Corner B (each selecting their nearest alive, tamed, non-ridden pet within `14.0` blocks), triggering a `40`-tick countdown followed by an `ACTIVE` spar (`2400`-tick max timeout, `18.0`-block leash). Spectators, same-player double-entry, and 3rd-player hijacks are blocked; `Shift + Right-Click` or breaking the block safely cancels and auto-heals both pets. Active state is transient across restarts so stale UUIDs never wedge an arena.
  2. **Non-Lethal Sparring & `P8-01` Auto-Heal (`PetSparringService`):** `ArtilianPetEntity#actuallyHurt` and `#die` intercept knockouts while sparring before `PetService.faintPet`, restoring both pets to `getMaxHealth()`, clearing fire and negative effects, syncing healthy snapshots to `PetRosterData` and `CaptureCrystalItem`, awarding friendly spar XP/friendship (`+20` XP / `+8` Friendship winner, `+12` XP / `+6` Friendship runner-up), and resetting the arena to `IDLE`.
  3. **Strict Bystander & Kid-Safe Isolation:** `KidSafeTargets` and `PetService#isValidBattleTarget` remain untouched; `PetService#isValidCombatTargetForPet` and `PetSignatureAbilities#findValidHostiles` restrict sparring attacks and AoE/chain signatures exclusively to the registered `sparOpponent`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Arena Block Textures | `phase-8-stage-4-pet-battle-arena` | `tools/art/make_pet_arena_art.py` (`pet_battle_arena_top.png`, `pet_battle_arena_side.png`, `pet_battle_arena_bottom.png`), `lint_art.py --strict` clean. |
  | 2 Sparring Service, Arena Block & Datagen | `phase-8-stage-4-pet-battle-arena` | `PetSparringService`, `PetBattleArenaBlock`, `PetBattleArenaBlockEntity`, `ArtilianPetEntity`, `PetService`, `PetSignatureAbilities`, `ArtilianBlocks`, `ArtilianBlockEntities`, `ArtilianItems`, `ArtilianCreativeTabs`, datagen providers, `./gradlew runData`. |
  | 3 GameTests, Red-Proofs, `P8-01` & `1.2.4` Build | `phase-8-stage-4-pet-battle-arena` | `PetBattleArenaGameTests` (`5` new tests, `332/332` green), `security/FINDINGS.md` (`P8-01` HELD), `mod_version=1.2.4` (`adventures-in-artilian-1.2.4.jar`). |

- **Tests & Red-proofs (`PetBattleArenaGameTests`, `332/332` green):**
  - Red-proof #1 (`P8-01`): returned `false` in `PetSparringService.isSparringProtectionEnabled()` → `p8_01_sparringknockoutnevercausesfaintcrystalcooldownoritemloss` failed (`EXPLOITED P8-01`, exit 3) → restored green.
  - Red-proof #2: returned `false` in `PetSparringService.isSparringEnabled()` → `twoplayersregisterandcompletefriendlysparwithfullautohealandrewards` failed (exit 4) → restored green.
- **Security Gate:** `P8-01` (`HELD` in `security/FINDINGS.md`: non-lethal knockout interception, zero faint/crystal cooldown, full auto-heal, and bystander/non-sparring pet isolation).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`332/332` green), `adventures-in-artilian-1.2.4.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 8 — Stage 5: Phase 8 Art Pass, Co-op Playtest & `1.3.0` Checkpoint
- [x] **Complete (`334/334` GameTests Green, `lint_art.py --strict` Clean, Red-Proof Confirmed, `1.3.0` JAR Built)**
- **Why & Decisions:** Run a final Phase 8 art/asset audit, close cross-feature interaction edges between adult dragon mounts and Pet Battle Arena sparring, document Phase 8 features in the Artilian Field Guide, and ship the `1.3.0` milestone JAR:
  1. **Cross-Feature Dragon Mount & Arena Guards (`PetDragonEntity`):** Added `PetWhistleItem` pass-through in `mobInteract` so whistle stance/rally commands reach adult mounts cleanly, and added `!this.isSparring()` guards to `tryMount` and `canAddPassenger` so an adult dragon actively sparring in a Pet Battle Arena cannot be mounted mid-duel.
  2. **Field Guide Phase 8 Pages (`FieldGuideContent`, `ArtilianLanguageProvider`, `FieldGuideGameTests`):** Expanded the Field Guide from `18` to `21` illustrated pages across 8 chapters, adding `Pet Leveling & Evolution`, `Pet Battle Arena` (under `Pets`), and `Rideable Dragon Mounts` (under `Dragon Jungle`).
  3. **Full-Roster & Checkpoint Sign-Off (`Phase8SignOffGameTests`):** Verified all 4 Phase 8 recipes, all 6 Phase 8 item/block textures, all `15` evolved pet `.geo.json`/`.png`/`_glowmask.png`/`.animation.json`/lang bundles, all `3` adult dragon mount bundles, kid-safe defaults, and the live sparring-blocks-mounting cross-feature guard.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Cross-feature guards & Field Guide pages | `phase-8-stage-5-checkpoint` | `PetDragonEntity` (`PetWhistleItem` pass-through + `!isSparring()` mount guards), `FieldGuideContent` (`18` → `21` pages), `ArtilianLanguageProvider`, `FieldGuideGameTests`, `./gradlew runData`. |
  | 2 Sign-off tests, red-proof, art lint & `1.3.0` build | `phase-8-stage-5-checkpoint` | `Phase8SignOffGameTests` (`2` new tests, `334/334` green), red-proof confirmed, `lint_art.py --strict` clean across all 56 models, `mod_version=1.3.0` (`adventures-in-artilian-1.3.0.jar`). |

- **Tests & Red-proofs (`Phase8SignOffGameTests`, `334/334` green):**
  - `phase8ArtAssetsRecipesLangAndFullRosterCoverage`
  - `phase8CoopSafetyInvariantsAndCrossFeatureGuardsHold` (red-proof: removed `!this.isSparring()` from `PetDragonEntity#tryMount` and `#canAddPassenger` → `phase8coopsafetyinvariantsandcrossfeatureguardshold` failed, exit 1 → restored green)
- **Security Gate:** `P8-01` + Phase 8 cross-feature guard (`!isSparring()` mount block) verified green.
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`334/334` green), `adventures-in-artilian-1.3.0.jar` built; live `./gradlew runClient` / LAN co-op check pending family playtest.

### Phase 9: Co-op Home, Chester Upgrades & Magic Expansion (`1.3.1` → `1.4.0`)

- **Goal:** Reward base-building, expand Chester & magic progression, and elevate audio/VFX polish.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.3.1` | Chester Upgrades & Cosmetics | Expandable pouches (`27` → `54` slots), optional pickup magnet, craftable Chester hats/themes while keeping sleeping disguise & `P1-01`–`P1-06` / `P9-01` owner-only security | ✅ Complete (`1.3.1`) |
| 2 | `1.3.2` | Magic Expansion & New Staves | Mana Crystal max-mana upgrades + 4 new playful `KidSafeTargets`-safe spells/staves & HUD polish | ✅ Complete (`1.3.2`) |
| 3 | `1.3.3` | Co-op Base Decor & Trophy Displays | Boss trophy pedestals, pet beds/perches, biome lanterns, weapon/armor racks | ✅ Complete (`1.3.3`) |
| 4 | `1.4.0` | Custom Soundscape, VFX Pass & `1.4.0` Checkpoint | Custom spell/pet/boss sound & particle polish and `1.4.0` CurseForge JAR | ✅ Complete (`1.4.0`) |

#### Phase 9 — Stage 1: Chester Upgrades & Cosmetics (`1.3.1`)
- [x] **Complete (`339/339` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `P9-01` HELD, `1.3.1` JAR Built)**
- **Art Brief (Chester Hats, Paint Themes & Upgrade Icons, `256×128` sheets):**
  - Expanded `chester.geo.json` (`128×64` UV layout) with 3 lid-mounted 3D hat groups (`hat_explorer`, `hat_crown`, `hat_wizard` + angled `hat_wizard_tip`) in `[64..128, 0..64]` with zero UV overlap; `chester_sleep.geo.json` untouched so sleeping disguise stays 1:1 vanilla oak chest.
  - Updated `tools/art/make_chester_art.py` to generate 6–8 stop shaded `256×128` sheets for `oak` (`chester.png`), `starlight` (`chester_starlight.png`), and `dragonscale` (`chester_dragonscale.png`), plus 7 crisp `16×16` item icons (`chester_pouch_upgrade.png`, `chester_magnet_charm.png`, `chester_explorer_hat.png`, `chester_crown.png`, `chester_wizard_hat.png`, `chester_starlight_paint.png`, `chester_dragonscale_paint.png`); 4-angle preview rendered at `qa/evidence/previews/chester_hats.png`.
- **Why & Decisions:**
  1. **54-Slot Pouch Expansion (`ChesterData` + `ChesterEntity#createMenu`):** `ChesterData` keeps `SLOTS = 27` for fresh players and adds `EXPANDED_SLOTS = 54`, using `resizePreservingItems()` before/after `ItemStackHandler#setSize` so existing items never wipe on upgrade or reload. `ChesterEntity#createMenu` opens `ChestMenu.sixRows` when upgraded.
  2. **Owner-Only Pickup Magnet (`ChesterUpgrades#tickPickupMagnet`):** Craftable `Chester Magnet Charm` installs and enables a `5.0`-block item vacuum (when awake, magnet ON, and owner within `16` blocks) that skips `hasPickUpDelay()` drops and skips any `ItemEntity` targeted to another player (`P9-01`). `Shift + Right-Click` with `Chester Whistle` (or reusing the charm) toggles magnet ON/OFF.
  3. **Reusable Cosmetics & Preserved Sleep Disguise (`ChesterHat`, `ChesterTheme`, `ChesterModel`):** Craftable `Explorer Hat`, `Royal Crown`, `Wizard Hat`, `Starlight Paint`, and `Dragonscale Paint` toggle cleanly on right-click and sync via `EntityDataAccessor`s; `ChesterModel` hides all hats and switches to `VANILLA_CHEST_TEXTURE` whenever `chester.isAsleep()`.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art Brief, Geo Hats, Themes & Icons | `phase-9-stage-1-chester-upgrades` | `chester.geo.json`, `make_chester_art.py`, `chester.png`, `chester_starlight.png`, `chester_dragonscale.png`, 7 item icons, `qa/evidence/previews/chester_hats.png`, `lint_art.py --strict` clean across all 56 models. |
  | 2 Upgrades, Cosmetics, Registry & Datagen | `phase-9-stage-1-chester-upgrades` | `ChesterHat`, `ChesterTheme`, `ChesterUpgrades`, `ChesterUpgradeItem`, `ChesterCosmeticItem`, `ChesterData`, `ChesterEntity`, `ChesterService`, `ChesterModel`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, Red-Proofs, `P9-01` & `1.3.1` Build | `phase-9-stage-1-chester-upgrades` | `ChesterUpgradesGameTests` (`5` new tests, `339/339` green), `security/FINDINGS.md` (`P9-01` HELD), `mod_version=1.3.1` (`adventures-in-artilian-1.3.1.jar`). |

- **Tests & Red-proofs (`ChesterUpgradesGameTests`, `339/339` green):**
  - Red-proof #1: returned `false` in `ChesterUpgrades.isUpgradesEnabled()` → `4` `ChesterUpgradesGameTests` failed (exit 4) → restored green.
  - Red-proof #2 (`P9-01`): bypassed `chester.isOwner(player)` in `ChesterUpgrades.tryApplyUpgradeOrCosmetic` → `p9_01_nonownercannotapplyupgradestogglemagnetchangecosmeticsorhijackmagnet` failed (exit 1) → restored green.
- **Security Gate:** `P9-01` (`HELD` in `security/FINDINGS.md`: owner-only upgrade/cosmetic/magnet mutations and `ItemEntity#getTarget()` isolation).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`339/339` green), `adventures-in-artilian-1.3.1.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 9 — Stage 2: Magic Expansion & New Staves (`1.3.2`)
- [x] **Complete (`344/344` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `P9-02` HELD, `1.3.2` JAR Built)**
- **Art Brief (`16×16` Item Icons in `tools/art/make_wand_art.py`):**
  - Added 5 distinct `DESIGN.md`-palette silhouettes: `mana_crystal.png` (faceted `#47B8FF`/`#9C5CFF` gem in Sunsteel setting), `frost_blossom_staff.png` (6-point ice-snowflake blossom), `bubble_bounce_wand.png` (iridescent sky-cyan & rose-pink bubble ring), `starfall_lantern_staff.png` (curved staff with glowing Sunsteel lantern), and `starlight_vortex_staff.png` (swirling violet/cyan gravity orb).
- **Why & Decisions:**
  1. **Mana Crystal Max-Mana Upgrades (`ManaData`, `ManaCrystalItem`, `ManaService#tryUseManaCrystal`):** Consumable `Mana Crystal` permanently raises max Mana by `+20` per crystal up to `5` times (`100` → `200` max Mana), refills Mana on upgrade, scales auto-regen (`5` → `7` per interval), persists via NBT (`CrystalUpgrades`) and `copyOnDeath()`, rejects spectators and over-cap usage without consuming items, and keeps `ManaSyncPayload(mana, maxMana)` wire-compatible.
  2. **4 New Kid-Safe Playful Staves & Wands (`WandSpell`, `ManaService`):** `Frost Blossom Staff` (`25` Mana, `20`t, AoE `6.0`b magic chill + Slowness III + Weakness + `180` freeze ticks), `Bubble Bounce Wand` (`20` Mana, `18`t, ray-snapped `6.5`b bounce + Levitation + Glowing on foes + Jump Boost II & Slow Falling on nearby allies), `Starfall Lantern Staff` (`35` Mana, `25`t, up to `3` starbeams for `8.0F` + Glowing + Night Vision `400`t for nearby players), and `Starlight Vortex Staff` (`40` Mana, `30`t, ray-snapped `6.5`b inward pull + `7.0F` + Slowness II + Glowing). All 4 filter offensive targets via `KidSafeTargets.isValidOffensiveTarget` with zero block griefing.
  3. **Mana HUD Polish (`ManaHudOverlay`):** Smooth client fill interpolation, Mana Crystal upgrade pips (`1..5`) along the top border, and held-wand/staff preview (Starlight Cyan / Brimstone Coral border tint, track cost notch, and `-<cost>` badge).
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Item Art (`make_wand_art.py`) | `phase-9-stage-2-magic-expansion` | `mana_crystal.png`, `frost_blossom_staff.png`, `bubble_bounce_wand.png`, `starfall_lantern_staff.png`, `starlight_vortex_staff.png`, `lint_art.py --strict` clean. |
  | 2 Mana Crystal, 4 Staves, HUD & Datagen | `phase-9-stage-2-magic-expansion` | `ManaData`, `ManaCrystalItem`, `WandSpell`, `ManaService`, `ManaHudOverlay`, `ArtilianItems`, `ArtilianCreativeTabs`, `ArtilianItemModelProvider`, `ArtilianRecipeProvider`, `ArtilianLanguageProvider`, `./gradlew runData`. |
  | 3 GameTests, Red-Proofs, `P9-02` & `1.3.2` Build | `phase-9-stage-2-magic-expansion` | `MagicExpansionGameTests` (`5` new tests, `344/344` green), `security/FINDINGS.md` (`P9-02` HELD), `mod_version=1.3.2` (`adventures-in-artilian-1.3.2.jar`). |

- **Tests & Red-proofs (`MagicExpansionGameTests`, `344/344` green):**
  - Red-proof #1: returned `false` in `ManaService.isManaCrystalUpgradeEnabled()` → `manaCrystalUpgradesMaxManaUpToCapPersistsAndRejectsSpectator` failed (exit 1) → restored green.
  - Red-proof #2 (`P9-02`): replaced `isValidOffensiveTarget(caster, e)` with `e != caster` in `ManaService.castFrostBlossomStaff` → `p9_02_allNewStavesStrictlyRespectKidSafeTargetsAndZeroBlockGriefing` & `frostBlossomAndBubbleBounceSpellsWorkAndProtectAllies` failed (exit 2) → restored green.
- **Security Gate:** `P9-02` (`HELD` in `security/FINDINGS.md`: all 4 new staves enforce `KidSafeTargets.isValidOffensiveTarget` and zero block griefing).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`344/344` green), `adventures-in-artilian-1.3.2.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 9 — Stage 3: Co-op Base Decor & Trophy Displays (`1.3.3`)
- [x] **Complete (`349/349` GameTests Green, `lint_art.py --strict` Clean, Red-Proofs Confirmed, `P9-03` HELD, `1.3.3` JAR Built)**
- **Art Brief (`16×16` Textures in `tools/art/make_base_decor_art.py` & Sculpted Non-Boxy 3D Block Models):**
  - Generated 6–8 stop shaded `DESIGN.md`-palette textures for `trophy_pedestal_{top,side,bottom}.png`, `pet_bed_{top,side,bottom}.png`, `pet_perch_{top,side}.png`, `display_rack_{wood,trim}.png`, and 4 biome lanterns (`crystal_lantern.png`, `ember_lantern.png`, `eye_lantern.png`, `dragon_lantern.png` in vanilla `template_lantern` UV layout + matching `16×16` item icons).
  - Authored sculpted non-boxy 3D block models (`trophy_pedestal.json`, `pet_bed.json`, `pet_perch.json`, `display_rack.json`) with stepped plinths, rimmed cushions, elevated crossbars, and twin-post armor/weapon frames.
- **Why & Decisions:**
  1. **Boss Trophy Pedestal (`TrophyPedestalBlock`, `TrophyPedestalBlockEntity`, `TrophyPedestalRenderer`):** Displays `BossTrophyItem` or `AdventureBadgeItem` floating/spinning above the plinth (`OCCUPIED` toggles light `4` → `12`, themed particles every `40`t), supports clean swap and single-drop `onRemove`, and exposes zero `Container`/`IItemHandler` capabilities.
  2. **Pet Bed & Pet Perch (`PetBedBlock`, `PetPerchBlock`, `PetRestBlockEntity`):** Assigns the nearest owner-tamed non-sparring pet within `8` blocks, gently places it in `PetStance.HOLD`, heals `+2.0F` every `40`t (+`1` affinity every `200`t), enforces owner-only release (`P9-03`), and safely returns the pet to `PetStance.GUARD` on owner click or block break.
  3. **4 Biome Lanterns (`BiomeLanternBlock`):** `Crystal Lantern`, `Ember Lantern`, `Eye Lantern`, and `Dragon Lantern` extend `LanternBlock` with standing/hanging cutout models, full light level `15`, and subtle biome-matched `animateTick` particles.
  4. **Weapon & Armor Display Rack (`DisplayRackBlock`, `DisplayRackBlockEntity`, `DisplayRackRenderer`):** Stores 1 weapon/wand/tool (slot `0`) + 4 armor pieces (`HEAD`/`CHEST`/`LEGS`/`FEET` in slots `1..4`), supports `Shift + Right-Click` quick-swap armor with the player's worn slots, and exposes zero `Container`/`IItemHandler` capabilities.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Art & Sculpted 3D Models | `phase-9-stage-3-base-decor` | `make_base_decor_art.py`, 18 block/item textures, `trophy_pedestal.json`, `pet_bed.json`, `pet_perch.json`, `display_rack.json`. |
  | 2 Decor Blocks, BlockEntities & Renderers | `phase-9-stage-3-base-decor` | `BaseDecorService`, `TrophyPedestalBlock/Entity`, `PetBedBlock`, `PetPerchBlock`, `PetRestBlockEntity`, `BiomeLanternBlock`, `DisplayRackBlock/Entity`, `TrophyPedestalRenderer`, `DisplayRackRenderer`, `ArtilianClient`. |
  | 3 Registries & Datagen | `phase-9-stage-3-base-decor` | `ArtilianBlocks`, `ArtilianBlockEntities`, `ArtilianItems`, `ArtilianCreativeTabs`, `BlockState`, `ItemModel`, `BlockLoot`, `BlockTags`, `Recipe`, `Language` providers, `./gradlew runData`. |
  | 4 GameTests, Red-Proofs, `P9-03` & `1.3.3` Build | `phase-9-stage-3-base-decor` | `BaseDecorGameTests` (`5` new tests, `349/349` green), `security/FINDINGS.md` (`P9-03` HELD), `mod_version=1.3.3` (`adventures-in-artilian-1.3.3.jar`). |

- **Tests & Red-proofs (`BaseDecorGameTests`, `349/349` green):**
  - Red-proof #1: returned `false` in `BaseDecorService.isDecorInteractionsEnabled()` → `4` `BaseDecorGameTests` failed (exit 4) → restored green.
  - Red-proof #2 (`P9-03`): bypassed `assignedOwnerUuid` owner check in `PetRestBlockEntity#handleInteract` → `p9_03_baseDecorEnforcesHopperImmunitySpectatorGateBreakIntegrityAndPetOwnerProtection` failed (exit 1) → restored green.
- **Security Gate:** `P9-03` (`HELD` in `security/FINDINGS.md`: hopper/capability immunity on Trophy Pedestal & Display Rack, spectator rejection, exact-once item drop on break, and owner-only Pet Bed/Perch release).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`349/349` green), `adventures-in-artilian-1.3.3.jar` built; live `./gradlew runClient` check pending family playtest.

#### Phase 9 — Stage 4: Custom Soundscape, VFX Pass & `1.4.0` Checkpoint
- [x] **Complete (`351/351` GameTests Green, `lint_art.py --strict` Clean, Red-Proof Confirmed, `1.4.0` JAR Built)**
- **Art & Audio Brief:**
  - Synthesized `12` mono `44.1 kHz` OGG Vorbis sound effects in `tools/audio/make_soundscape.py` (`<= 0.85` peak, smooth ADSR envelopes, zero clipping): 5 spell SFX (`spell/mana_crystal_chime`, `spell/frost_blossom`, `spell/bubble_bounce`, `spell/starfall_lantern`, `spell/starlight_vortex`), 3 pet SFX (`pet/pet_capture`, `pet/pet_evolve`, `pet/pet_spar_bell`), 2 boss SFX (`boss/telegraph_bell`, `boss/impact_boom`), `chester/chester_upgrade`, and `decor/trophy_chime`.
  - Generated `3` animated `16×16` RGBA particle sprite families (`starlight_spark_0..2`, `frost_petal_0..2`, `trophy_glint_0..2`) via `tools/art/make_particle_art.py` + `particles/*.json` manifests.
- **Why & Decisions:**
  1. **Custom Soundscape & Particle Registries (`ArtilianSounds`, `ArtilianParticles`, `ArtilianSparkleParticle`):** Registered all 12 variable-range `SoundEvent`s, 3 `SimpleParticleType`s, fullbright `ArtilianSparkleParticle` client renderer, and `ArtilianSoundDefinitionsProvider` generating `sounds.json` with subtitles.
  2. **Shared VFX Helper & System Wiring (`ArtilianVfx`):** Added `ArtilianVfx` (`isCustomSoundscapeEnabled`, `resolveSound`, `playSound`, `spawnRing`, `spawnSpiral`) and wired custom audio/particles into `ManaService`, `PetService`, `PetSparringService`, `BossTelegraphs`, `ArtilianBossEntity`, `ChesterUpgrades`, and `TrophyPedestalBlockEntity`.
  3. **Field Guide Phase 9 Pages & `1.4.0` Checkpoint (`FieldGuideContent`, `Phase9SignOffGameTests`):** Expanded Field Guide from `21` to `24` pages (`chester_upgrades`, `magic_expansion`, `coop_base_decor`) and verified all 12 OGGs, 3 particle bundles, 20 Phase 9 recipes, and kid-safe defaults.
- **Sub-stages:**

  | Sub-stage | Commit | Summary & Verification |
  |---|---|---|
  | 1 Soundscape & Particle Art | `phase-9-stage-4-soundscape-vfx` | `tools/audio/make_soundscape.py` (12 OGGs), `tools/art/make_particle_art.py` (9 PNGs + 3 JSON manifests). |
  | 2 Registries, `ArtilianVfx` & System Wiring | `phase-9-stage-4-soundscape-vfx` | `ArtilianSounds`, `ArtilianParticles`, `ArtilianSparkleParticle`, `ArtilianVfx`, `ArtilianMod`, `ArtilianClient`, and wiring in `ManaService`, `PetService`, `PetSparringService`, `BossTelegraphs`, `ArtilianBossEntity`, `ChesterUpgrades`, `TrophyPedestalBlockEntity`. |
  | 3 Datagen, Field Guide & `1.4.0` Checkpoint | `phase-9-stage-4-soundscape-vfx` | `ArtilianSoundDefinitionsProvider`, `FieldGuideContent` (`21` → `24` pages), `ArtilianLanguageProvider`, `Phase9SignOffGameTests` (`2` new tests, `351/351` green), red-proof confirmed, `mod_version=1.4.0` (`adventures-in-artilian-1.4.0.jar`). |

- **Tests & Red-proofs (`Phase9SignOffGameTests`, `351/351` green):**
  - `phase9SoundscapeParticlesRecipesAndArtAssetsComplete`
  - `phase9SoundscapeWiringVfxAndCoopSafetyInvariantsHold` (red-proof: flipped `ArtilianVfx.isCustomSoundscapeEnabled()` to `false` → `phase9soundscapewiringvfxandcoopsafetyinvariantshold` failed, exit 1 → restored green)
- **Security Gate:** `n/a` (audio, particle VFX, Field Guide pages, and checkpoint sign-off only; `P9-01`–`P9-03` and kid-safe defaults re-verified green).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, `./gradlew runGameTestServer` (`351/351` green), `adventures-in-artilian-1.4.0.jar` built; live `./gradlew runClient` check pending family playtest.

### Phase 10: Pilotable Buildable Mech Suits (`1.4.1` → `1.5.0`)

- **Goal:** Let Alex & Steve design, assemble, customize, and pilot modular GeckoLib mech suits—with kid-safe non-lethal shutdown, player-bound persistence, and a pet co-pilot perch—ready to bring into the `2.0` dimension.
- **Target Scale & Giant-Mech Feel:** **8–10 blocks tall** (towering Jaeger/kaiju scale—taller than oak trees, large chest cockpit, and prominent shoulder Pet Co-Pilot perch), auto-zoomed 3rd-person piloting camera so the whole mech fits on screen, `2.5`–`3.0`-block step height to stride effortlessly over hills and fences, and one-click `Mech Recall Beacon` fold/deploy anywhere so it never gets stuck in caves or bases.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.4.1` | Mech Assembly Bay & Modular Frame Core | Placeable `MechBayBlock` + assembly UI, modular slots (Chassis, Left Arm, Right Arm, Legs/Thrusters, Power Core, Paint), player-bound `MechHangarData` (`copyOnDeath()`), one-click `Mech Recall Beacon` fold/deploy anywhere, Pass-1 Art-Gate GeckoLib mech (`512×512` + `_glowmask.png`, `9.0` blocks tall, v3-grade sculpted plates & curved cutout fins/wings), owner-only & anti-dupe security (`P10-01`) | ✅ Complete |
| 2 | `1.4.2` | Kid-Friendly Piloting, Safe Eject & Mobility Modules | Giant-scale `2.5`–`3.0`-block step height, auto-zoomed 3rd-person piloting camera, cockpit HUD (Integrity/Energy bar non-overlapping with Boss/Locator/Mana HUD), non-lethal shutdown & safe eject (`Slow Falling`, returns to Recall Beacon with zero lost parts, `P10-02`), plus swappable `Stomp Striders`, `Hover Jets`, and `Aqua Treads` | ✅ Complete |
| 3 | `1.4.3` | Swappable Arm Modules — Combat, Mining & Co-op Utility | Visually rendered left/right arms (`Sunsteel Shield Arm`, `Starlight Plasma Cannon`, `Prismatic Drill Arm`, `Grapple/Magnet Claw`, `Dragonfire/Frost Blaster`) with strict `KidSafeTargets` filtering, `BlockEntity` protection, and configurable terrain-mining safety (`P10-03`) | ✅ Complete |
| 4 | `1.4.4` | Material Chassis Tiers, Liveries & Pet Co-Pilot Perch | Upgrade tiers (`Sunsteel Mk.I` → `Starlight Mk.II` → `Prismatic Mk.III` → `Dragonscale Mk.IV` → `Twin-Star Mk.V`), Eye Realm & Dragon Jungle paint liveries, shoulder Pet Co-Pilot perch (active pet rides and triggers signature abilities), plus Field Guide, Advancement & Quest Board integration | ✅ Complete |
| 5 | `1.5.0` | Phase 10 Art Pass, Co-op Mech Playtest & `1.5.0` Checkpoint | `lint_art.py --strict` across all modular chassis/arms/legs & glowmasks, custom stomp/jet/latch SFX & VFX, dual-mech LAN co-op playtest, and `adventures-in-artilian-1.5.0.jar` | 🔨 Built; playtest outstanding |

- **Key Invariants & Security Gates (`P10-01`–`P10-03`):**
  - `P10-01`: Owner-only piloting/docking/customization by default (optional explicit co-op share toggle), zero part/mech duplication on recall/dock, hopper/capability immunity on the Mech Assembly Bay.
  - `P10-02`: Non-lethal mech shutdown (ejects pilot with `Slow Falling` + brief `Resistance`, folds mech into Recall Beacon with all modules intact—never destroyed or lost on death).
  - `P10-03`: All offensive arms filter through `KidSafeTargets`; Drill Arm strictly skips `BlockEntity` blocks and respects kid-safe mining config.

#### Phase 10 — Stage 1 (`1.4.1`): Mech Assembly Bay & Modular Frame Core

- **Status:** ✅ Complete (`phase-10-stage-1-mech-assembly-bay`, `356/356` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.4.1.jar` built)
- **Art Brief (`artilian_mech`):**
  - **Target Height & Scale:** `144` model units (`9.0` blocks tall, `3.2`-block collision width, `4.75`-block shoulder span) — towering Jaeger/kaiju silhouette with `2.5`-block step height and chest cockpit seat at `y = 5.6`.
  - **Silhouette & 3D Depth:** V-tapered waist-to-chest torso with diagonal hydraulic pistons, angled beveled pec plates, chamfered 3D panoramic cockpit frame, circular Arc-Reactor core, octagonal shoulder `pet_perch`, sloped pauldrons, articulated hands, angled hip skirts/tasset, flared shin greaves with rear calf pistons, splayed 3-toe stabilizer feet, and 0-thickness curved alpha-cutout V-crest crown, ear/shoulder fins, and swept scalloped dorsal thruster wings.
  - **Palette & Glowmask:** Forged Arcane Slate (`#161320`–`#767098`) + Gunmetal (`#101118`–`#545A6E`) base anchored against Sunsteel Gold (`#7A3E0C`–`#FFE4A8`) trim/pauldrons, with Starlight Teal (`#38D9C0` / `#A8FFF0`) `_glowmask.png` on cockpit visor, circular reactor core, optic slit, knee slits, forearm conduits, thruster nozzles, swept wing veins, and shoulder perch ring (`512×512` non-overlapping UV sheet in `tools/art/make_mech_art.py`, inspected via `qa/evidence/previews/artilian_mech.png`).
- **Why & Decisions:**
  - `MechHangarData` is attached to the player via `ArtilianAttachments.MECH_HANGAR` with `.copyOnDeath()` so modules, unlocked parts, and mech identity survive death without item loss.
  - `MechRecallBeaconItem` and `MechService.toggleDeployOrFold` provide one-click fold/deploy anywhere while scanning all `ServerLevel`s via `findActiveMech` to guarantee at most one active mech entity per owner.
  - `ArtilianMechEntity` uses `512×512` UV packing with v3-grade chamfered armor plates and 0-thickness alpha-cutout fins/wings so 1:1 texel density on `9.0`-block plates passes `lint_art.py --strict` with zero flat faces or UV overlaps.
- **Tests & Red-proofs (`MechAssemblyBayGameTests` — `5` new tests, `356/356` total):**
  - `mechBayCustomizationAndPersistenceAcrossDeathCopy`
  - `mechRecallBeaconOneClickDeployFoldAndGiantScale`
  - `p10_01_ownerOnlyPilotingCustomizationAndCoopShareToggle` (red-proof #2: bypassed owner/`coopShared` check in `MechService#canPilot` → failed, exit 1 → restored green)
  - `p10_01_antiDuplicationOnRecallDeployAndHopperImmunity` (red-proof #1: bypassed `existing != null` check in `MechService#deployMech` → failed, exit 1 → restored green)
  - `mechStage1RecipesAndArtAssetsExist`
- **Security Gate:** `P10-01` logged as `FIXED` in `security/FINDINGS.md` (owner-only piloting/folding/customization with explicit `coopShared` toggle, spectator gate, zero-duplication deploy, and zero `IItemHandler` capability on `MechBayBlockEntity`).
- **Evidence & Done When:** `qa/evidence/previews/artilian_mech.png` inspected; `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, and `./gradlew runGameTestServer` (`356/356` green) all passed; `adventures-in-artilian-1.4.1.jar` built.

#### Phase 10 — Stage 2 (`1.4.2`): Kid-Friendly Piloting, Safe Eject & Mobility Modules

- **Status:** ✅ Complete (`phase-10-stage-2-mech-piloting-mobility`, `361/361` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.4.2.jar` built)
- **Why & Decisions:**
  - `MechPilotClientEvents` auto-switches first-person pilots to `THIRD_PERSON_BACK` (restored on dismount) and pulls the detached camera back to `14.5F` via `CalculateDetachedCameraDistanceEvent` so the `9.0`-block mech fits cleanly on screen.
  - `MechCockpitHudOverlay` renders Integrity, Energy (synced via `SynchedEntityData`), and active Legs module + mode badge in the bottom-left corner (`x = 10, y = screenHeight - 54`), non-overlapping with Boss/Locator, Hotbar, and Mana/ArmorSet overlays.
  - `MechMobility` & `ArtilianMechEntity#travel` implement `Stomp Striders` (`3.0`-block step height + `KidSafeTargets`-filtered landing shockwave), `Hover Jets` (energy-powered climb/hover/descend with automatic safe-glide fallback when depleted), and `Aqua Treads` (brisk underwater/surface stride + pilot `Water Breathing`).
  - `MechService#emergencyFold` & `ArtilianMechEntity#removePassenger` enforce `P10-02` non-lethal shutdown and safe eject (`fallDistance = 0`, `Slow Falling`, `Damage Resistance`, and zero lost modules in `MechHangarData`).
- **Tests & Red-proofs (`MechPilotingMobilityGameTests` — `5` new tests, `361/361` total):**
  - `p10_02_nonLethalShutdownSafeEjectAndZeroLostParts` (red-proof #1: disabled `MechMobility#isSafeEjectEnabled()` → `p10_02_nonlethalshutdownsafeejectandzerolostparts` & `normaldismountgrantssafeejectprotectionfromgiantcockpit` failed, exit 2 → restored green)
  - `normalDismountGrantsSafeEjectProtectionFromGiantCockpit`
  - `stompStridersBoostStepHeightAndTriggerKidSafeShockwave` (red-proof #2: disabled `MechMobility#isMobilityModulesEnabled()` → `stompstridersbooststepheightandtriggerkidsafeshockwave`, `hoverjetsclimbconsumeenergyandsafeglidewhendepleted`, & `aquatreadswaterstrideandpilotwaterbreathing` failed, exit 3 → restored green)
  - `hoverJetsClimbConsumeEnergyAndSafeGlideWhenDepleted`
  - `aquaTreadsWaterStrideAndPilotWaterBreathing`
- **Security Gate:** `P10-02` logged as `FIXED` in `security/FINDINGS.md` (non-lethal shutdown, safe eject `Slow Falling` + `Resistance` on both emergency fold and normal dismount, zero lost modules, and `KidSafeTargets` shockwave filtering).
- **Evidence & Done When:** `./gradlew runData`, `python tools/art/lint_art.py --strict`, `./gradlew build`, and `./gradlew runGameTestServer` (`361/361` green) all passed; `adventures-in-artilian-1.4.2.jar` built.

#### Phase 10 — Stage 3 (`1.4.3`): Swappable Arm Modules — Combat, Mining & Co-op Utility

- **Status:** ✅ Complete (`phase-10-stage-3-mech-arms`, `366/366` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.4.3.jar` built)
- **Art Brief (`artilian_mech` Swappable 3D Arm Attachments, `512×1024` sheet + `_glowmask.png`):**
  - Expanded `tools/art/make_mech_art.py` UV sheet to `512×1024` (`EMBER_RAMP` + `FROST_RAMP` added alongside `SLATE_RAMP`, `GUNMETAL_RAMP`, `GOLD_RAMP`, `TEAL_RAMP`) and refactored default hands into `left_arm_standard_fist` / `right_arm_standard_fist` child bones under `left_forearm` / `right_forearm`.
  - Authored 5 sculpted 3D attachment child bones per arm (`sunsteel_shield_arm`, `starlight_plasma_cannon`, `prismatic_drill_arm`, `grapple_magnet_claw`, `dragonfire_frost_blaster`) with 6–8 stop shaded metal/crystal/elemental ramps, emissive `_glowmask.png` zones, zero UV overlap, and 4-angle preview inspected at `qa/evidence/previews/artilian_mech_arms.png`.
- **Why & Decisions:**
  - `ArtilianMechModel#setCustomAnimations` toggles visibility of `left_arm_<moduleId>` and `right_arm_<moduleId>` bones so each side renders its equipped module and animates a forearm recoil kick on `LEFT_ARM_SWING` / `RIGHT_ARM_SWING`.
  - `MechPilotClientEvents` adds `KEY_MECH_LEFT_ARM` (`R`) and `KEY_MECH_RIGHT_ARM` (`F`) firing `MechArmFirePayload(entityId, rightArm)` to `MechArmModules#fireArm`; `MechCockpitHudOverlay` displays `[L]` and `[R]` equipped arm names in the bottom-left cockpit panel (`156×64`).
  - `ArtilianConfig.ALLOW_MECH_TERRAIN_MINING` (`allowMechTerrainMining`, default `false`) keeps `Prismatic Drill Arm` non-destructive by default; even when enabled, it strictly skips all `BlockEntity` blocks, fluids, and unbreakable/obsidian-hard blocks (`destroySpeed < 0 || >= 50`).
  - All combat/utility arms (`Standard Gauntlet`, `Sunsteel Shield Arm`, `Starlight Plasma Cannon`, `Prismatic Drill Arm`, `Grapple / Magnet Claw`, `Dragonfire / Frost Blaster`) filter offensive hits via `KidSafeTargets.isValidOffensiveTarget`, while `Grapple / Magnet Claw` respects `ItemEntity#getTarget()` ownership.
- **Tests & Red-proofs (`MechArmModulesGameTests` — `5` new tests, `366/366` total):**
  - `p10_03_allCombatArmsStrictlyFilterKidSafeTargetsAndZeroBlockGriefing` (red-proof #3: bypassed `KidSafeTargets.isValidOffensiveTarget` in `MechArmModules#fireStandardFist` → failed, exit 1 → restored green)
  - `p10_03_prismaticDrillRespectsMiningConfigAndProtectsBlockEntities` (red-proof #2: bypassed `!ArtilianConfig.isMechTerrainMiningAllowed()` in `MechArmModules#firePrismaticDrill` → failed, exit 1 → restored green)
  - `sunsteelShieldArmProtectsAlliesHealsMechAndRepelsHostiles`
  - `grappleMagnetClawPullsUnownedLootRespectsTargetOwnerAndYanksHostiles`
  - `swappableArmModulesEquipPersistAndHaveGeoBonesAndLang`
  - Red-proof #1: returned `false` in `MechArmModules#isArmModulesEnabled()` → `4` arm module tests failed (exit 4) → restored green.
- **Security Gate:** `P10-03` logged as `FIXED` in `security/FINDINGS.md` (`KidSafeTargets` filtering including befriended pets, `allowMechTerrainMining` default `false`, `BlockEntity` protection, `ItemEntity#getTarget()` anti-hijack, and server-side pilot validation).
- **Evidence & Done When:** `qa/evidence/previews/artilian_mech_arms.png` inspected; `python tools/art/lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` (`366/366` green) all passed; `adventures-in-artilian-1.4.3.jar` built.

#### Phase 10 — Stage 4 (`1.4.4`): Material Chassis Tiers, Liveries & Pet Co-Pilot Perch

- **Status:** ✅ Complete (`phase-10-stage-4-mech-tiers-copilot`, `372/372` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.4.4.jar` built)
- **Art Brief (`6` bespoke `512×1024` liveries + `_glowmask.png` & `4` upgrade kit icons):**
  - Refactored `tools/art/make_mech_art.py` to paint 6 full `512×1024` livery sheets + matching `_glowmask.png` files over the clean non-overlapping `artilian_mech.geo.json` layout: `sunsteel_gold` (`artilian_mech`), `starlight_teal` (Astral Navy + Cyan-Star glow), `arcane_slate` (Midnight Violet + Arcane Violet glow), `eye_realm` (Ocular Plum + Twilight Magenta trim + Pupil Cyan glow), `dragon_jungle` (Canopy Jade + Ember Amber trim + Emerald glow), and `twin_star_royal` (Celestial Indigo + Twin-Gold trim + Dual Solar-Gold glow).
  - Created 4 crisp `16×16` RGBA upgrade core module icons (`starlight_mech_upgrade`, `prismatic_mech_upgrade`, `dragonscale_mech_upgrade`, `twin_star_mech_upgrade`) and extended `lint_art.py --strict` + `preview_geo.py` to validate and preview all livery variants (`qa/evidence/previews/artilian_mech_eye_realm.png`, `artilian_mech_dragon_jungle.png`, `artilian_mech_twin_star_royal.png`).
- **Why & Decisions:**
  - `MechTiers` scales chassis integrity (`200` → `500`), armor (`14` → `24`), speed multiplier (`1.00×` → `1.20×`), arm damage multiplier (`1.00×` → `1.65×`), fire immunity (`Dragonscale Mk.IV` & `Twin-Star Mk.V` via `ArtilianMechEntity#fireImmune()`), core energy (`100` → `260`), regen (`0.45` → `1.10`), and passive effects (Night Vision, Fire Resistance, auto-repair, Speed).
  - `MechModuleCatalog` locks `Mk.II`–`Mk.V` chassis and cores until unlocked via crafted `MechUpgradeItem` kits (`MechService#tryUnlockTier`), while keeping all 6 liveries, arm modules, and legs available immediately.
  - `MechCoPilotService` + `MechCoPilotPayload` (`[C]` keybind, `[X]+[C]` dismount) seat a tamed pet on the yaw-rotated right-shoulder perch (`(-2.06, 7.75, 0.0)`), separate `getPilot()` from `getCoPilotPet()`, fire kid-safe `PetSignatureAbilities` with `+8` Mech energy synergy, and preserve both pilot and Co-Pilot safely on emergency eject (`Slow Falling` + `Resistance`, zero fainting).
  - Integrated into Field Guide (`gear` chapter `24` → `26` pages, keeping 8 sidebar tabs), Advancements (`20` → `23`: `mech_engineer`, `copilot_buddies`, `twin_star_titan`), and Co-op Quest Board (`12` → `14`: `mech_test_drive`, `copilot_patrol`).
- **Tests & Red-proofs (`MechTiersLiveriesCoPilotGameTests` — `6` new tests, `372/372` total):**
  - `chassisTiersAndPowerCoresScaleStatsArmorEnergyAndArmDamage` (red-proof #1: flipped `MechTiers#isTierScalingEnabled()` to `false` → `2` tests failed, exit 2 → restored green)
  - `lockedChassisTiersRejectForgedEquipAndUpgradeKitUnlocksPersistAcrossDeath`
  - `petCoPilotPerchBoardsTriggersKidSafeSignatureAndSurvivesEmergencyEject` (red-proof #2: flipped `MechCoPilotService#isCoPilotEnabled()` to `false` → `3` tests failed, exit 3 → restored green)
  - `p10_04_petCoPilotEnforcesOwnerOnlyBoardingDismountSpectatorGateAndSparProtection` (red-proof #3: bypassed `pet.isOwner(player)` in `MechCoPilotService#canBoardPet` → `EXPLOITED P10-04: Non-owner boarded Alex's pet onto Steve's mech`, exit 1 → restored green)
  - `allSixLiveriesHaveTexturesGlowmasksLangAndUpgradeRecipesExist`
  - `phase10FieldGuideAdvancementsAndQuestBoardIntegrationWorks`
- **Security Gate:** `P10-04` logged as `FIXED` in `security/FINDINGS.md` (owner-only Pet Co-Pilot boarding/dismount, spectator gate on perches & tier unlocks, non-owner upgrade kit block, sparring pet exclusion, and `KidSafeTargets` exclusion for `ArtilianMechEntity`).
- **Evidence & Done When:** `qa/evidence/previews/artilian_mech_eye_realm.png`, `qa/evidence/previews/artilian_mech_dragon_jungle.png`, and `qa/evidence/previews/artilian_mech_twin_star_royal.png` inspected; `python tools/art/lint_art.py --strict`, `./gradlew runData`, `./gradlew build`, and `./gradlew runGameTestServer` (`372/372` green) all passed; `adventures-in-artilian-1.4.4.jar` built.

#### Phase 10 — Stage 5 (`1.5.0`): Phase 10 Art Pass, Co-op Mech Playtest & Checkpoint

- **Status:** 🔨 Built, playtest outstanding (`phase-10-stage-5-art-pass-checkpoint`, `385/385` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.5.0.jar` built)
- **Art Brief (3 leg modules, 12 new bones):** each has to be recognizable from its outline at piloting distance.
  - `stomp_striders`: oversized hazard-striped boots with a pile-driver ram beside each shin.
  - `hover_jets`: rocket nacelles outboard and behind each calf, glowing nozzles, a swept stabilizer.
  - `aqua_treads`: a tank tread each side of the foot and a fish-tail dive fin behind the shin.
  - Cubes are appended after every existing bone, so older geometry and UVs are unchanged. All 6 liveries regenerated. `preview_geo.py` gained `--loadout left_arm,right_arm,legs`.
- **Sound & VFX:** six synthesized sounds (`mech.step`, `mech.stomp`, `mech.jet_ignite`, `mech.jet_hover`, `mech.latch`, `mech.power_down`) with subtitles, from `make_soundscape.py --only mech`; the 12 older tracks are unchanged. Latch plays on deploy, module swap and co-pilot boarding.
- **Why & Decisions:**
  - Fixed `QA-16`: jump, hover, stomp and grapple launch did nothing for a real pilot. Movement now runs on the pilot's client; energy, stomp and effects run on the server.
  - Tests for piloted movement must go through `tickRidden` and vehicle packets. Calling `travel()` on the server tests a path the game never takes.
- **Tests & Red-proofs (`8` new, `385/385` total):**
  - `serverAuthoritativeHoverRunsWithoutTravel`, `stompFiresFromServerTrackedFallWithoutTravel`, `jumpAndStompRoundTripThroughVehiclePackets` (red-proof #1: removed the `tickPilotSystems` call → all three and `hoverJetsClimbConsumeEnergyAndSafeGlideWhenDepleted` failed → restored green)
  - `jumpAndStompRoundTripThroughVehiclePackets` (red-proof #2: ignored the jump key in `travel()` → "peaked at 0.0" → restored green)
  - `phase10MechSoundsLegArtAndRecipesComplete` (red-proof #3: renamed one leg bone → "Leg module has no 3D art: left_foot_aqua_treads" → restored green)
  - `grappleLaunchIsSentToThePilotsClient` (red-proof #4: removed the launch velocity → "strongest was 0.0" → restored green; removing only `hurtMarked` left it green, so that flag is not what the test proves)
  - `hoverModePrecedenceAndEnergyThresholds`, `twoMechsSideBySideStayIndependent`, `phase10KidSafeInvariantsHold` (no red-proof run)
  - Unrelated tests also failed in 4 of the 5 broken-on-purpose runs: see `QA-18`.
- **Evidence:** `qa/evidence/previews/artilian_mech_legs_stomp_striders.png`, `artilian_mech_legs_hover_jets.png` and `artilian_mech_legs_aqua_treads.png` inspected.
- **Outstanding:** two real clients against one server. An automated run was tried on 2026-12-23, but the PC was locked and Minecraft could not find a monitor. Nobody has yet heard the sounds or seen the leg art in game.

### Phase 11: Next-Tier Dimension(s), Bosses & `2.0.0` Grand Finale (`1.5.1` → `2.0.0`)

- **Goal:** Deliver a third signature dimension chosen with Alex & Steve, culminating in the `2.0.0` Grand Finale.

| Stage | Checkpoint | Name | Scope | Status |
|---|---|---|---|---|
| 1 | `1.5.1` | `2.0` Dimension Concept & Safe Portal Ritual | Theme chosen with Alex & Steve; safe arrival pad (`P11-01`) | 🔨 Built with a placeholder theme (`406/406`) |
| 2 | `1.5.2` | `2.0` Dimension Biomes, Worldgen & Structures | Dark Sky: horror-movie storm terrain, random red rain, hand-built 3D landmarks & loot | 🔨 Built (`417/417`), playtest outstanding |
| One Road | set when built | One path through the whole mod | Five steps: guide text, realm gates, boss homes, Eye Realm material, side systems | 🔨 All 5 steps built (`464/464`) |
| 3 | `1.5.3` | `2.0` Dimension Enemies, New Pets & Mini-Boss | Art-Gate pass-1 entities, capturable pets & mid-tier boss | ⏹ Planned |
| 4 | `1.5.4` | `2.0` Apex Boss & Mythic Co-op Finale Gear | Multi-phase telegraphed apex boss (`>= 30`t windup), zero griefing, Mythic rewards uniting all 3 dimensions | ⏹ Planned |
| 5 | `2.0.0` | `2.0.0` Final Art Pass, Full Security & Co-op Sign-Off | `lint_art.py --strict`, full GameTests, and `adventures-in-artilian-2.0.0.jar` | ⏹ Planned |

#### Phase 11 — Stage 1 (`1.5.1`): Third Realm Dimension & Safe Portal Ritual

- **Status:** 🔨 Built (`phase-11-stage-1-third-realm-portal`, `406/406` GameTests green, `lint_art.py --strict` clean, `adventures-in-artilian-1.5.1.jar` built). Outstanding: the kids' theme and a look in a real client.
- **What players get:** Build a portal frame from Gaze Stone (Eye Realm) and Primal Basalt (Dragon Jungle) in any mix, then right-click inside it with a Twin-Star Core. The Core is kept. It opens `artilian:third_realm`, a flat, bright, mob-free world for now. New Field Guide page, `Third Realm Pathfinder` advancement (24 milestones) and Player Locator label.
- **Why & Decisions:**
  - No theme has been picked, so everything here works with any theme. The id `third_realm` is neutral and must not change once a world has used it; a theme changes the `en_us` names, colors and terrain.
  - The ritual needs a stone from each kid's realm plus the item made from both final bosses, so the realm opens only after the first two are beaten.
  - `RealmPortalBlock` now holds what the three portals share. The Gazing and Primal Portals keep their frames, pads and particles; the only change is that the Primal Portal's hum is pitched very slightly higher.
  - Chunks explored on the flat terrain will stay flat after Stage 2 changes worldgen.
- **Tests & Red-proofs (6 new in `ThirdRealmPortalGameTests`):**
  - `p11_01_landingPadNeverReplacesAChest` (red-proof #1: skipped `aboveBlockEntities` → `EXPLOITED P11-01: landing pad of portal 0 deleted a chest and its items` → restored green)
  - `p11_01_arrivalIsNeverInVoidOrRockAndHasAWayBack` (red-proof #2: used the raw hint height → this, `P4-01` and `P5-01` failed → restored green)
  - `twinStarCoreLightsMixedStoneFrameAndIsKept`, `thirdRealmPortalNeedsTheRightFrameAndKey` (red-proof #3: swapped in the Primal Portal frame tag → both failed → restored green)
  - `thirdRealmDimensionLoadsWithSafePlaceholderTerrain`, `enteringThirdRealmGrantsPathfinder` (no red-proof run)
- **Real server check (2026-12-23):** GameTests only create the Overworld, so a throwaway `runServer` world was used. Terrain, biome and portal loaded; a pig went through, the return portal and pad were built, and a second pig came back out of the original portal. A control pig used the Primal Portal.
- **Security Gate:** `P11-01` logged as `FIXED` in `security/FINDINGS.md`.
- **Not checked:** nothing was seen in a client (portal look, sounds, sky, guide page layout), and no real player has walked through.

##### Follow-up in `1.5.1`: dragon flight controls (`QA-17`, `QA-22`)

- **What changed:** Space climbs and C descends on an adult dragon, and hovering no longer gets the rider kicked from a server.
- **Why it broke:** Same cause as the mechs (`QA-16`). Vanilla moves a ridden dragon only on the rider's own client, but the keys were sent only to the server, and the server never switched gravity off.
- **Test & red-proofs:** `DragonMountGameTests.climbHoverAndDescendRoundTripWithoutAFlyingKick` flies a dragon through the real vehicle packet handler.
  - Server gravity switch off → `Hovering must not get the rider kicked for flying`, and the log shows vanilla's own kick → restored green.
  - Climb speed set to 0 → this test and `kidFriendlyFlightAscendHoverDescendAndSpeciesSpeeds` failed → restored green.
- **Not checked:** the line in `DragonMountClientEvents` that hands the keys to the client's dragon. GameTests cannot run client code, and `runClient` could not open a window (no monitor attached). It needs the playtest.

#### Phase 11 — Stage 2 (`1.5.2`): Dark Sky Terrain, Sky & Landmarks

- **Status:** 🔨 Built (`417/417` GameTests, `./gradlew build` green, `adventures-in-artilian-1.5.2.jar`). Outstanding: the family playtest and a look at the textures changed after the critic.
- **What players get:** 25 new blocks, jagged black hills with dead trees and pools, a storm sky with two cloud layers and far-off lightning, a face in the clouds during some flashes, and gray rain that turns red about one storm in ten. A Hollow House and a Graveyard to loot. No mobs until Stage 3.
- **Theme:** Alex and Steve picked dark sky: storm-dark, scary like a horror movie, with a random red rain that looks like blood.
- **Asset list and drafts:** `qa/reference/dark-sky/ASSETS.md`.
- **Why & Decisions:**
  - Black, ash and bone, with red saved for the red rain and the pools it turns. The first draft (gold lightning, teal grass) was dropped the same day: it looked like a fantasy storm.
  - The scares are things you notice: a face in the clouds during a flash, handprints, a lit window with someone in it. No gore.
  - Black pools are always there and turn to blood while the red rain falls (a kid's idea). The change is only in how they are drawn. No blocks are placed, so player builds are safe.
  - The kids draw the creatures. The agent drafts blocks, plants, sky and landmarks, and the owner approves the pictures.
  - Lightning in the sky is a picture far away, one flash at a time: no strobing, no damage, no fires.
  - Every kid-safe default stays: pets faint and never die, Chester is safe, nothing breaks blocks.
  - Red rain lasts two to three minutes and is worked out from the world's clock, so everyone in the realm sees it at once. It changes the look and sound only. Somebody with cheats can start one with `/artilian redrain`.
  - Pools are one block deep and harmless to walk through.
  - `showDarkSkyScares` is a setting for each player (Mods menu, Adventures in Artilian, Config). Off hides the face, the red rain and the blood pools.
  - Both landmarks share one structure set. With a set each, the first look in the game found a house built on top of a graveyard.
- **Tests & Red-proofs (11 new in `DarkSkyGameTests`, one replaced in `ThirdRealmPortalGameTests`).** Each control was switched off alone, only its own test failed, and all `417` passed with everything back on:
  - `p11_02_deadTreesNeverReplaceAChestOrABuild`: branches ignore what is in the way → `EXPLOITED P11-02: a dead tree (seed 0) deleted a chest and its items`
  - `p11_02_poolsOnlyReplaceDeadTurf`: pools ignore the ground they dig into → `EXPLOITED P11-02: a black pool (seed 0) replaced a build`
  - `onlyCheatersCanCallTheRedRain`: permission check removed → failed
  - `lightningNeverStrobes`: gap between flashes removed → failed, 69 ticks apart where 80 is the least allowed
  - `landmarksOnlyGenerateInTheDarkSky`: graveyard also given its own set → failed
  - No red-proof run on the other six.
- **Security Gate:** `P11-02` logged as `FIXED` in `security/FINDINGS.md`.
- **Art pipeline:** all ten texture briefs went through the checks and a critic (a fresh Claude that saw only the sheets): five passed, five needed fixes. One round of fixes was made and nobody has reviewed the result yet. Changed: Thundercloud, Charged Thunderstone, Dead Turf, Haunted Glass, Screaming Log, log ends, Tattered Leaves, Dead Sapling, both plants, Gravestone, Watcher Lantern, the portal, both pools, the rain and the particles.
- **Seen in the real client (2026-12-25):** a throwaway creative world, by an agent and a script, not by a player. Pictures in `qa/evidence/phase-11-stage-2/`. The first look showed rain so thick it hid the world; it has a third of the drops now. About 1,600 to 2,100 frames a second on the dev PC in a small window.
- **Art Brief, Hollow House:** 15 x 24 x 15. A rotting two-storey house with a tower whose top half sits one block out of line. Rotten planks, dead-log beams, thunderstone roof with holes. One lit window with a figure in it.
- **Art Brief, Graveyard:** 15 x 14 x 15. A broken fence, two lantern posts, a black crypt with an open door, crooked gravestones, one open grave, one bare tree.
- **Tools:** `make_dark_sky_art.py` (textures), `preview_blocks.py` (draws block scenes without the game), `dark_sky_scenes.py` (landmarks and pictures), `lint_blocks.py` (checks).
- **Checks on `lint_blocks.py`:** five textures were broken on purpose on a scratch copy: a line along the edge, a flat color, a wrong size, a half see-through leaf and a missing animation file. The edge line got past the first version, which was fixed. All five are now refused.
- **Not checked:** nobody has heard the sounds or played in the realm. The scare setting was opened but not switched in the game. A real `runServer` was not started (GameTests do run as a dedicated server). Chunks explored in `1.5.1` keep their flat ground.

#### Phase 11 — One Road: make the game follow one path

- **Status:** 🔨 Step 1 built on `plan/2026-12-25-one-road`, step 2 on `one-road-step-2-gates`, step 3 on `one-road-step-3-boss-homes`, step 4 on `one-road-step-4-eye-realm-gear`, step 5 on `one-road-step-5-side-systems`. Each gets its own branch, PR and jar.
- **Why:** The owner said the mod feels disjointed. A read-through of the code (2026-12-25) agreed: the path exists in the advancement tree and the Field Guide, but recipes, gates and drops mostly ignore it. Dark Sky is the exception, because its portal needs both realms, and the other steps copy that idea.
- **The road:** Overworld, then two branches in either order (Crystal Colossus → Eye Realm, and Captain Brimstone → Dragon Jungle), then Twin-Star Core → Dark Sky.
- **Order:** step 2 lands before Stage 3, so new Dark Sky creatures are not added on top of loose gates.

| Step | What changes | Status |
|---|---|---|
| 1 | Guide, hints and bestiary say what the game really does | 🔨 Built (`418/418`) |
| 2 | The gates enforce the road | 🔨 Built (`424/424`) |
| 3 | Every boss has a home with an altar | 🔨 Built (`431/431`) |
| 4 | The Eye Realm gets its own material and gear | 🔨 Built (`453/453`) |
| 5 | Mechs, magic, pets and quests hang off the road | 🔨 Built (`464/464`) |

##### Step 1: guide text

- **What changed (`QA-29`):** 30 lines of `en_us` text. Three Overworld biomes with their real names, real structure names, summon items and Boss Altars named on every boss page and hint, how to open the Dragon Jungle, where eggs come from, and Dark Sky called Dark Sky everywhere players can see. Ids are unchanged. Counts that had gone stale ("18 pets", "20 milestones") are gone rather than updated.
- **Test & red-proof:** `FieldGuideGameTests.fieldGuideUsesTheNamesPlayersSeeInTheGame`, written first and run against the old text → `17 wrong names in the Field Guide text`, only this test failed → green after the fix. It checks names, not whether every sentence is true.
- **Security Gate:** n/a, text only.
- **Not checked:** the pages have not been seen in a client.
- **Left for later:** Dark Sky pages sit in the Dragon Jungle chapter and mech pages in Gear & Ores. Ember Drake evolves into "Solarwing Drake", which clashes with the pet Solarwing. `PRODUCT.md` still describes two dimensions, and `DESIGN.md` has no Dark Sky colors.

##### Step 2: gates

- **What changed** (`one-road-step-2-gates`, cut from step 1's `20a652e`):
  - The Gazing Eye recipe needs a Prism Core, so the Crystal Colossus opens the Eye Realm.
  - Only a Brimstone Doubloon turns a Nether Portal into a Primal Portal, so Captain Brimstone opens the Dragon Jungle. Steve's throw-it-in ritual is unchanged.
  - Any other boss trophy thrown into a Nether Portal stays where it is, and players within 16 blocks are told which trophy is needed. Before, every trophy opened the portal; without this, a wrong one would now drop through to the Nether.
  - The Ocular Key is made with Gaze Stone in place of a Gazing Eye, so an All-Seer rematch costs no Prism Core. Gaze Stone is found only in the Eye Realm.
  - The two bosses are side by side in the advancement tree. Brimstone used to hang under the Colossus.
  - Guide pages, hints and trophy tooltips say all of this.
- **Decision (owner, 2026-12-25):** the two realms open in either order. Dark Sky still needs both.
- **Other ways in, checked:** no Artilian chest holds a Prism Core or a Doubloon, and only the two Eye Realm buildings hold a Gazing Eye.
- **Existing worlds:** nothing reads the new rules once a portal is open, and Gazing Eyes and Ocular Keys already crafted work as before (`gazingEyeLightsValidFrameAndCollapsesOnBreak`, `primalPortalTransitionsBidirectionallyAndCollapsesOnBreak`). Not tried on a real saved world.
- **Tests & red-proofs:** `RealmGateGameTests` (6 new) and new checks in `fieldGuideUsesTheNamesPlayersSeeInTheGame`.
  - Against the old gates, red: `onlyABrimstoneDoubloonOpensTheDragonJungle`, `gazingEyeNeedsAPrismCore`, `ocularKeyIsMadeFromGazeStoneNotAnotherGazingEye`, `theTwoRealmsCanBeOpenedInEitherOrder`, and the guide test (6 wrong names).
  - With a Gazing Eye put in the Colossus arena chest, red: `chestsNeverGiveAwayARealmKeyEarly`.
  - With every item held back instead of only trophies, red: `ordinaryItemsStillTravelThroughNetherPortals`.
- **Result:** `424/424`, `runData` and `build` pass. 8 of 10 runs of the finished code were fully green; the other 2 hit the `QA-18` flake in a pet bed test. Step 1's commit also hit it, in 1 of 12 runs.
- **Security Gate:** `P5-01` updated, because its portal guard is now narrower.
- **Not checked:** nothing has been seen in a client: the throw, the message, the recipes or the pages. The jar still says `1.5.2`.

##### Step 3: boss homes

- **What changed** (`one-road-step-3-boss-homes`, cut from step 2's `951b895`):
  - The Gazing Sanctum has a working Boss Altar on a glowing crystal eye in the floor, in place of the decorative one. The chest moved back one block to make room.
  - New **Dragon Sanctum** in the Dragon Jungle biome (not the Amber Grove), as rare as the other two boss arenas: a stone dragon crouched over a Boss Altar. Its chest always holds one Primal Dragon Crest and Biome Treats, like the Overworld arenas hold their boss's item.
  - Guide pages, hints and the Bestiary say where each of the two bosses lives.
  - `QA-26` fixed on the way, because both buildings are edged with it: Gaze Stone and Primal Basalt stairs, slabs and walls now look like their own stone. This also changes the look of the Observatory, Dragon Roost and Amber Temple, and of anything players built with them.
  - Crafted altars still work anywhere.
- **Art Brief (Dragon Sanctum):** full spec in `qa/reference/structures/dragon-sanctum.md`.
  - **Target height/scale:** `15 x 17 x 15`, the crown about 15 blocks above the platform.
  - **Silhouette:** a crouching dragon with five gold horns, an open mouth and two raised wings that form the arena's side walls. The front is open.
  - **Palette:** dark Primal Basalt, with gold, burnt orange and pale stone.
  - **3D features:** hanging jaw with teeth, eyes set back beside the snout, stepped shoulders, wing fingers with a scalloped edge.
  - **Glow:** eyes, throat and heart (Shroomlight).
- **Existing worlds:** only newly explored chunks get the new buildings. A Gazing Sanctum that already stands keeps its decorative altar.
- **Tests & red-proofs:** `BossHomeGameTests` (7 new), plus checks in the guide test and `phase5TelegraphsRecipesDimensionAndLootReady`.
  - Before the change, red: `greatAllSeerCanBeSummonedAtHome` (0 altars), `embercrownSovereignCanBeSummonedAtHome`, `dragonSanctumChestHoldsTheCrestAndNothingInItBurns`, `everyBossHomeGeneratesOnlyInItsOwnBiome`, `stairsSlabsAndWallsLookLikeTheirOwnStone` (16 models), the guide test (4 places) and the Phase 5 loot check. The Colossus and Brimstone tests passed from the start.
  - With a stone block beside the altar at head height, red: `embercrownSovereignCanBeSummonedAtHome` ("stuck in a block"). With the Amber Grove added to its biomes, red: `everyBossHomeGeneratesOnlyInItsOwnBiome`.
- **Seen in the real client (2026-12-25):** throwaway creative worlds driven by a script, not a player. Two of each building were found in fresh terrain, all on the ground, and both bosses came out of their altars with room to stand. Pictures in `qa/evidence/one-road-step-3/`.
- **Result:** `431/431`, `runData` and `build` pass.
- **Not checked:** nobody has fought either boss there, Steve has not seen the Dragon Sanctum, and it was not tried in an existing world. The jar still says `1.5.2`.
- **Open question:** the Gazing Sanctum is now the only boss home whose chest does not hold its boss's item (an Ocular Key). Left alone because the plan did not mention it.

##### Step 4: Eye Realm material and gear

- **Now:** the Dragon Jungle has Dragon Scales and a full gear set. The Eye Realm's mobs drop amethyst, slime balls and Starlight Crystals.
- **Change:** one material found only in the Eye Realm, used for its own gear, at the same strength as Dragonscale but with a different style of power.
- **The brief (owner, 2026-12-25):** "This is very mysterious, always being watched paranoia dimension so go ahead and take that and make something with the eye domension".
- **The idea:** in the Eye Realm everything watches you. The gear turns that round: you see everything, and nothing sees you. Dragonscale is fire and force; this is watching and hiding.
- **The material: Watcherglass.** Its ore is Gaze Stone full of open eyes. Look straight at a vein and every eye in it shuts, so it looks like plain stone. Look away and they open again behind you. Wearing two pieces of the armor, the eyes stop hiding from you. Needs a diamond pickaxe. Also dropped by Lens Guardians, sometimes by Peepers, by the Great All-Seer (3 to 6), and found in both Eye Realm chests.
- **Unseen:** a new effect with its own icon. Monsters cannot pick you as a target and forget you if they already had. Your next hit does 6 more damage and ends it. Bosses always see you.

| Piece | Power | Dragonscale's match |
|---|---|---|
| Sword | Hits from outside a foe's view do 4 more. Right-Click (30 Mana) **Unblinking Stare**: 12 damage to foes you can see in a narrow 10-block cone, and they cannot move for 2 seconds | Burn on hit, Dragonfire Breath (12) |
| Pickaxe | Mining an ore gives Haste II, pulls drops in, and a trail points to the next ore within 8 blocks. Shift + Right-Click (25) **Look Through**: pulls up to 9 ores out of the rock behind a wall and leaves the wall standing | Auto-smelt, 3x3 tunnel |
| Axe | Right-Click (30) **Look Away**: 11.5 damage around you, foes forget you, and you and friends nearby are Unseen for 4 seconds. Shift + Right-Click (20) **Long Look**: fells a tree you look at from up to 20 blocks away | Wingbeat Roar (11.5), Canopy Fell |
| Shovel | Speed II, Haste I, pulls drops in. Shift + Right-Click (25) **Hide-Out**: digs 3x3x2 and leaves you Unseen for 5 seconds | Terra Rake |
| Hoe | Right-Click (25) **Planted Eye**: 5 damage, slows, weakens and marks foes around the spot you look at, up to 16 blocks away. Shift + Right-Click crops **Watched Pot**: grows a 5x5 patch | Primal Vines (5), instant sapling |
| Armor, 2 pieces | **Eyes in the Back of Your Head**: Night Vision, and anything hunting you glows through walls. A quiet click comes from its direction if it is behind you | Fire Resistance, glide |
| Armor, 4 pieces | **Unwatched**: Speed I, and sneaking for 1.5 seconds makes you Unseen. When hit, **A Hundred Eyes** opens: 7 damage around you, foes cannot move, you get Resistance and are Unseen for 3 seconds | Strength I, Dragon Vortex (7) |

- **Kid-safe rules:** every power picks targets through `KidSafeTargets`. Long Look only takes trees with natural leaves, so nobody's log cabin comes down from 20 blocks away. Look Through leaves gaps and never refills them, because refilling would copy blocks. Spooky, not scary: no jump scares, and the click is quiet.
- **Art Brief (armor):**
  1. **Scale:** player-sized, 256x256 sheet, same builder as the other late sets.
  2. **Silhouette:** the Watcher, a hooded figure with one big eye where the face should be. No horns, wings or halo: a crown of lashes, an eye on each shoulder, and one on the back.
  3. **Colors:** violet-black glass (`#120C1E` to `#6A4E94`) as the anchor, Twilight Magenta `#D946EF` lids, Pupil Glow `#7DF9FF` eyes.
  4. **Depth:** cut-out hood over a black inner face, angled lash planes, shoulder eyes as real cubes with lids, a trailing cloak plane down the back.
  5. **Glow:** irises and pupil rings only, so in the dark all you see is eyes.
- **Left out:** no mech part, Chester paint, block set or extra mob. They can follow if Alex wants them.
- **Also check here:** Prismatic gear takes about 10 Colossus and 4 Brimstone kills for the full set and tools (worked out from recipes and drops, not played), so it is easily skipped for Dragonscale. Not changed in this step.
- **Built** (`one-road-step-4-eye-realm-gear`, cut from step 3's `a477e68`): everything in the table, a Field Guide page, an advancement and its hint, recipes and loot.
- **Tool icons (all sets):**
  - The owner found the old weapons had "weird curves and parts that don't look sharp", so swords, staves and tools were redrawn with straight edges.
  - The asset pipeline's art critic saw that redraw once and said FIX on all three sheets (tools, swords and staves, Watcherglass). One round of fixes followed. It has not judged anything since.
  - One of the kids then called the new pickaxes and axes "funky", and one of them Christmas themed (most likely Prismatic: colored gems on a red stick).
  - **Decision (owner, 2026-12-25):** tools are "exact color reskins of the tools already in the game", with something added. `tools/art/make_tool_icons_art.py` reads the shape from Minecraft's diamond tools and changes only colors, then adds one moving extra per set: flames, a twinkling star, sliding crystal colors, bone claws with an ember, a blinking eye, or a gold and an ice star.
  - The swords and staves keep the straight-edged redraw. The Prismatic sword lost its gems and red handle to match its tools.
- **Found in the real client and fixed:**
  - The ore's eyes shut only if you looked exactly at an ore block. Now a look within two blocks counts.
  - About 5 ore blocks per chunk, nearly all buried. Now about 9 per chunk between y 0 and 90, with extra veins placed where a cave has a ceiling. Counted in 25 chunks of one world.
  - The Eye Realm sky had big flat purple shapes in it (`QA-31`, older than this step).
- **Tests & red-proofs:** `WatcherglassGameTests` (19 new) and `WatcherglassSecurityProbes` (3 new).
  - With the powers, Unseen, the ore's blinking and the biome and loot entries off, 16 went red: `attackingFromHidingHitsHarderAndGivesYouAway`, `eyeRealmMobsAndChestsGiveWatcherglass`, `fullSetHidesWhileSneakingButNotRightAway`, `longLookFellsAFarTree`, `lookAwayMakesFoesForgetYouAndHidesFriends`, `monstersCannotTargetTheUnseenButBossesCan`, `oreEyesDoNotHideFromTwoPiecesOfTheArmor`, `oreEyesShutWhileLookedAtAndOpenBehindYou`, `p11_03_everySkillSparesFriends`, `p11_03_hideOutDigsOnlyItsOwnKindOfBlock`, `pickaxeFindsTheNextOreAndPullsOresThroughAWall`, `plantedEyeReachesFarFoesAndWatchedPotGrowsCrops`, `stareHurtsAndHoldsOnlyFoesItCanSee`, `swordHitsHarderWhenTheTargetIsNotLooking`, `twoPiecesShowWhateverIsHuntingYou`, `watcherglassIsFoundOnlyInTheEyeRealm`.
  - With only the protections off, 6 went red: the three `p11_03_*` probes, `attackingFromHiding...` ("Attacking must give you away"), `monstersCannotTarget...` ("A boss must always see you") and `oreEyesDoNotHide...`.
  - `oreEyesShutWhenYouLookRightBesideThem` was written before its fix and was red.
  - Not red-proven: needing a diamond pickaxe, matching Dragonscale's numbers, the recipes, and Look Through costing nothing on an empty wall.
- **Security Gate:** `P11-03`.
- **Seen in the real client (2026-12-25):** throwaway creative worlds driven by a script, not a player. The ore open and shut in real terrain, the armor worn, all the tools held, the swords, and the sky from four sides. Pictures in `qa/evidence/one-road-step-4/`.
- **Result:** `453/453`, `runData` and `build` pass.
- **Not checked:** nobody has played with it. The powers, the Unseen icon, the quiet click and the new guide page have been tested by code only, not seen or heard. Not tried in an existing world, where only new chunks get the ore. The jar still says `1.5.2`.
- **Known limit:** Long Look can take up to 24 matching logs that touch a natural tree, so a log house built against one could lose some.

##### Step 5: side systems

- **Mechs:** every arm, leg and paint is unlocked from the start. Unlock them with the gear tier or realm they are named after. Anything already unlocked or installed in a saved world stays.
- **Magic and pets:** later staves and evolutions use realm materials.
- **Quests:** the board only offers quests for places somebody in the world has reached, and gets its first Dark Sky quest.
- **Decision (owner, 2026-12-25):** new worlds start with fewer mech parts, and existing worlds keep everything they have.
- **Built** (`one-road-step-5-side-systems`, cut from step 4's `33e71ad`):

| Mech parts | How a player gets them |
|---|---|
| Sunsteel Mk.I and core, Standard Gauntlet, Sunsteel Shield Arm, Hydraulic Striders, Sunsteel Gold | From the start |
| Starlight Plasma Cannon, Stomp Striders, Starlight Teal, Arcane Slate | Use the Starlight Mk.II kit |
| Prismatic Drill Arm, Hover Jets | Use the Prismatic Mk.III kit |
| Grapple / Magnet Claw, Eye Realm paint | Visit the Eye Realm |
| Aqua Treads, Dragon Jungle paint | Visit the Dragon Jungle |
| Dragonfire / Frost Blaster | Use the Dragonscale Mk.IV kit |
| Twin-Star Royal | Use the Twin-Star Mk.V kit |

  - Stomp Striders, Hover Jets, Aqua Treads, the Grapple Claw and Arcane Slate are not named after a tier or realm. Their places were picked by Claude Code so that every kit and both realms bring something. The table is `MechPartSource`.
  - The Mech Bay shows how many parts of each kind are earned, and pointing at a row lists the missing ones and how to get them. New parts are announced in chat.
  - Hangars saved from now on carry a `PartsAreEarned` mark. One without it is from an older version and keeps every arm, leg and paint. A fitted part always counts as unlocked.
  - **Staves:** the two that cost the most Mana of the four added in Phase 9. Starfall Lantern needs Watcherglass (was a Sunsteel Ingot), Starlight Vortex needs a Dragon Scale (was an Amethyst Shard).
  - **Evolutions:** on top of the Evolution Stone, Blinky, Shadow Wisp and Fangwing need 2 Watcherglass, and Ember Drake and Cinder Crag need 2 Dragon Scales. The other ten still need only the stone. Pets that already evolved stay evolved.
  - **Quests:** the board remembers which realms anybody has been to. Eye Realm Scouts waits for the Eye Realm, Jungle Explorers and Dragon Caretaker for the Dragon Jungle. New: **Lightning Collectors**, mine 8 Charged Thunderstone, once somebody has reached the Dark Sky. Trips from before this step count when that player joins. Quests already on an old board stay until they are finished or swapped.
- **Tests & red-proofs:** `SideSystemsGameTests` (11 new).
  - With earning, the place check, the realm materials, the memory of places, the thunderstone count and the new recipes off, 7 went red: `boardOffersOnlyQuestsForReachedPlaces`, `boardRemembersReachedPlacesIncludingOldTrips`, `miningChargedThunderstoneFillsTheDarkSkyQuest`, `reachingARealmBringsItsMechParts`, `realmPetsNeedTheirRealmMaterialToEvolve`, `theLastTwoStavesNeedRealmMaterials`, `upgradeKitsBringThePartsOfTheirTier`.
  - With everything unlocked from the start again, `newPlayersStartWithSunsteelPartsAndCannotFitTheRest` went red, and the kit and realm tests with it.
  - With older saves treated like new ones and fitted parts ignored, `hangarsFromOlderWorldsKeepEveryPart` and `savingANewHangarDoesNotUnlockParts` went red.
  - Not red-proven: `everyMechPartIsEarnedInOnePlaceAndSaysWhere`.
  - The older mech tests now unlock all parts first, because they test what parts do.
- **Security Gate:** no new entry. The server already refuses to fit a locked part (Phase 10), and an evolution only takes items from the player who owns the pet.
- **Seen in the real client (2026-12-25):** driven by a script, not a player. A new world: 6 parts, the Mech Bay hints, a Starlight kit, the first Eye Realm visit, the "needs 2 Watcherglass" message, the quest on the board and three guide pages. An old world: made by running step 4's code (`33e71ad`) with jets, blaster and Eye Realm paint fitted, then opened with this code: all 18 parts still there, the three still fitted, and the earlier Eye Realm trip remembered. Pictures in `qa/evidence/one-road-step-5/`.
- **Result:** `464/464`, `runData` and `build` pass.
- **Not checked:** nobody has played it, and the family's own world has not been opened with it. The new pet guide page and the Capture Crystal hint were not seen. "Eye Realm" became "Eye Realm paint" in the chat message after the pictures. The two mech quests can still come up before anybody owns a mech.

##### Questions for the owner

1. **Step 4:** answered 2026-12-25, see the brief under step 4. Alex has not seen the result yet.
2. **Step 5:** answered 2026-12-25: yes, new worlds may start with fewer mech parts, and existing worlds keep everything they have.

---

## Security Gates Summary (`P1-01`–`P11-03`)

All probes are red-proven (`EXPLOITED` with control off, `HELD` with control on) and logged in `security/FINDINGS.md`. Current suite: **`464/464`** GameTests passing.

| IDs | Phase / Stage | Area | GameTest Class | Index |
|---|---|---|---|---|
| `P1-01`–`P1-06` | Phase 1 Stage 2 | Chester ownership, death safety, anti-duplication, hopper immunity | `ChesterSecurityProbes` | `security/chester/README.md` |
| `P1-07`–`P1-10` | Phase 1 Stage 4 | `allowDestructiveCustomTnt` default off, Cluster Quarry & safe TNTs | `TntSecurityProbes` | `security/tnt/README.md` |
| `P2-01`–`P2-04` | Phase 2 Stages 3–4 | Pet crystal ownership, non-lethal fainting, anti-duplication, battle safety | `PetSecurityProbes` | `security/pets/README.md` |
| `P2-05` | Phase 2 Stage 6C | Sunbeam chest `minecraft:light` air-only placement & removal cleanup | `PetRosterGameTests` | `security/FINDINGS.md` |
| `P3-01`–`P3-03` | Phase 3 Stages 1–3 | Boss Altar anti-spam & Crystal Colossus / Captain Brimstone non-griefing / Chester safety | `BossSecurityProbes` | `security/bosses/README.md` |
| `P4-01` | Phase 4 Stage 1 | Gazing Portal safe arrival pad & obsidian frame ordering | `EyeRealmPortalGameTests` | `security/FINDINGS.md` |
| `P5-01`–`P5-02` | Phase 5 Stages 1 & 7 | Primal Portal safe arrival pad & Dragonfire Mega TNT `allowDestructiveCustomTnt` gate | `DragonJunglePortalGameTests`, `TntSecurityProbes` | `security/FINDINGS.md` |
| `P6-01` | Phase 6 Stage 4 | Phase 6 weapons/tools, armor sets, pet signatures & whistle `KidSafeTargets` / `BlockEntity` / owner audit | `Phase6SecurityProbes` | `security/abilities/README.md` |
| `P7-01` | Phase 7 Stage 2 | Co-op Player Locator spectator privacy, config kill-switch & sneak-hide toggle | `PlayerLocatorGameTests` | `security/FINDINGS.md` |
| `P7-02` | Phase 7 Stage 5 | Co-op Quest Board server-authoritative claim validation (uncompleted, duplicate, stale-instance, spectator) | `QuestBoardGameTests` | `security/FINDINGS.md` |
| `P8-01` | Phase 8 Stage 4 | Pet Battle Arena non-lethal sparring knockout, zero faint/crystal cooldown, auto-heal & bystander isolation | `PetBattleArenaGameTests` | `security/FINDINGS.md` |
| `P9-01` | Phase 9 Stage 1 | Chester upgrades/cosmetics/magnet owner-only gate & `ItemEntity#getTarget()` isolation | `ChesterUpgradesGameTests` | `security/FINDINGS.md` |
| `P9-02` | Phase 9 Stage 2 | New Phase 9 staves/wands `KidSafeTargets` (including befriended pets) & zero block griefing | `MagicExpansionGameTests` | `security/FINDINGS.md` |
| `P9-03` | Phase 9 Stage 3 | Base decor hopper/capability immunity, spectator gate, break drop integrity & pet rest owner-only release | `BaseDecorGameTests` | `security/FINDINGS.md` |
| `P10-01` | Phase 10 Stage 1 | Mech owner-only piloting/docking/customization (`coopShared` toggle), spectator gate, anti-duplication deploy & Mech Bay hopper immunity | `MechAssemblyBayGameTests` | `security/FINDINGS.md` |
| `P10-02` | Phase 10 Stage 2 | Non-lethal Mech shutdown, safe eject (`Slow Falling` + `Resistance`, zero lost parts) & `KidSafeTargets` Stomp Striders shockwave | `MechPilotingMobilityGameTests` | `security/FINDINGS.md` |
| `P10-03` | Phase 10 Stage 3 | Mech Arm Modules `KidSafeTargets` filtering, `allowMechTerrainMining` default `false`, `BlockEntity` protection & `ItemEntity` anti-hijack | `MechArmModulesGameTests` | `security/FINDINGS.md` |
| `P10-04` | Phase 10 Stage 4 | Pet Co-Pilot owner-only boarding/dismount, spectator gate, non-owner upgrade kit block, sparring pet exclusion & `KidSafeTargets` Mech protection | `MechTiersLiveriesCoPilotGameTests` | `security/FINDINGS.md` |
| `P11-01` | Phase 11 Stage 1 | Third Realm safe arrival, and landing pads of all three portals never replace a chest or other block entity | `ThirdRealmPortalGameTests` | `security/FINDINGS.md` |
| `P11-02` | Phase 11 Stage 2 | Dead trees and black pools never replace a chest or a build, and `/artilian redrain` needs cheats | `DarkSkyGameTests` | `security/FINDINGS.md` |
| `P11-03` | Phase 11 One Road step 4 | Watcherglass skills spare friends, chests and log houses | `WatcherglassSecurityProbes` | `security/FINDINGS.md` |

---

## Open & Parked

- **Exact pet & dragon count per biome:** expand after core rosters are tested and fun for Alex & Steve.
- **Open-licensed creature assets:** not yet searched; worth a look in Phase 3 Stages 2–3 if agent-built bosses look too rough.
- **Restoring Phase 1 review notes (optional):** PR #2 (`d9ee782`) dropped early Phase 1 review notes from `qa/FINDINGS.md` on `main`; restorable from git history if ever needed.
