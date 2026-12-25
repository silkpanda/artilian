# QA findings — Adventures in Artilian

Whether the mod works smoothly for Alex, Steve, and the owner. Security/ownership/anti-griefing findings go in `security/FINDINGS.md`, and code-health items in `TECH_DEBT.md`.

Log each finding the moment it's found, with an ID (`QA-01`, `QA-02`, ...) and a status in its heading: OPEN, FIXED (with the commit), or ACCEPTED (with the reason).

Template for an entry:

### QA-01 — [short description] — OPEN
- **Steps:** [as which player, what you did]
- **Expected:** [what should happen]
- **Actual:** [what happened]
- **Where:** [file:line, entity, or in-game scenario]
- **Fix:** [what changed, the commit, and the test that covers it]

### QA-04 — Walking Sun light flickers while standing still — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Wear 2 Sunsteel pieces and stand still.
- **Expected:** One steady light at head height.
- **Actual:** The light hopped between head and feet every tick, because the search only accepts air and its own light block is not air.
- **Where:** `gear/ArmorSetBonuses.updateWalkingSunLight`
- **Fix:** Keep the current light while it is still at the head or feet. Test: `walkingSunLightStaysPutWhileStandingStill` in `CleanupReviewGameTests`, seen red first.

### QA-05 — Twin-Star 4-piece Regeneration never heals — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Wear all 4 Twin-Star pieces while hurt.
- **Expected:** Regeneration I heals half a heart every 2.5 s.
- **Actual:** No healing. The effect was re-added at 60 ticks every tick, so it never counted down to the tick that heals. Every set also sent its effects to the client every tick.
- **Where:** `gear/ArmorSetBonuses.tickPlayerArmor`
- **Fix:** Effects are topped up every 50 ticks. Test: `twinStarRegenerationActuallyHeals`, seen red first.

### QA-06 — Return trips miss existing portals and build a new one — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Build a portal in a basement, or at an odd offset from where the far side points, then come back through.
- **Expected:** You arrive at the portal you built.
- **Actual:** The search checked every second column and only near the surface. On a miss, a 5x5 pad and a new portal were built at the surface, over whatever was there (a roof, for example).
- **Where:** `dimension/GazingPortalBlock`, `dimension/PrimalPortalBlock`
- **Fix:** `ReturnPortals.findClosest` checks every column at every height, skipping chunk sections with no portal. It also returns the bottom block, so players no longer arrive with their head in the frame. Tests: `portalSearchFindsPortalAtOddOffset`, `portalSearchFindsPortalFarBelowRoof`, both seen red.

### QA-07 — Eclipse Harmony Night Vision flickers — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Bring a Starlight pet and a Shadow pet along.
- **Expected:** Steady Night Vision.
- **Actual:** The screen pulsed the whole time. The effect lasted 160 ticks and Minecraft flickers Night Vision at 200 or less.
- **Where:** `pet/PetElementalSynergies`
- **Fix:** 160 → 260 ticks. Test: `eclipseHarmonyNightVisionNeverFlickers`, seen red first.

### QA-08 — Pet Command Whistle does nothing when clicked on a pet — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Right-click your own non-dragon pet with the whistle.
- **Expected:** Its stance changes.
- **Actual:** The pet got petted instead. The old tests called the item method directly, so they missed it.
- **Where:** `pet/ArtilianPetEntity.mobInteract`
- **Fix:** The whistle is on the list of items the pet leaves alone. Test: `whistleClickOnPetChangesStance`, which clicks the way a player does, seen red first.

### QA-09 — Dispensers spit out three TNTs as items — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Put Starlight Gravity, Brimstone Meteor or Dragonfire Mega TNT in a dispenser and power it.
- **Expected:** It comes out primed, like the other four.
- **Actual:** It dropped as an item.
- **Where:** `tnt/ArtilianTntBlock.registerDispenserBehaviors`
- **Fix:** Registers every `TntVariant`, so a new one cannot be forgotten. World protection is unchanged: they all spawn `ArtilianPrimedTnt`. Test: `dispenserPrimesEveryTntVariant`, seen red first.

### QA-10 — Removing a quest from the catalog scrambles the Quest Board — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Load a world whose board holds a quest that a later version removed.
- **Expected:** That one slot gets a new quest.
- **Actual:** The other quests moved up a slot but kept their old numbers, so buttons acted on the wrong quest.
- **Where:** `quest/QuestBoardSavedData.load`
- **Fix:** Slots keep their position; an unknown quest is swapped in place. Test: `questBoardReloadKeepsSlotIndexesUnique`, seen red first.

### QA-11 — Sunsteel and Prismatic walking trails do not show — FIXED (`cleanup/2026-12-23-tech-debt`) — needs a look in game
- **Steps:** Walk in 2 pieces of Sunsteel or Prismatic.
- **Expected:** A particle trail.
- **Actual:** The check read server-side velocity, which stays near zero for a real player because movement comes from the client. Found by reading the code, not seen in a client.
- **Where:** `gear/ArmorSetBonuses.tickPlayerArmor`
- **Fix:** Reads `getKnownMovement()`. Test: `armorTrailSeesClientReportedMovement`; red with the fix switched off.

### QA-12 — Solar Flare lights and Sun Bridges can become permanent — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Cast one, then leave the area or quit before it expires.
- **Expected:** It disappears.
- **Actual:** It stopped being tracked if its chunk was unloaded at expiry, and all tracking was lost on quit.
- **Where:** `gear/SunsteelAbilities`
- **Fix:** Blocks stay tracked until their chunk is loaded, and are removed before the final save when the server stops. A crash can still leave one behind. Tests: `solarFlareLightInUnloadedChunkIsStillRemoved`, `stoppingServerRemovesTemporaryBlocks`; both red with the fix switched off.

### QA-13 — Pet signature damage did nothing to the main target — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Let a pet use its signature ability on a mob.
- **Expected:** The signature hit adds damage.
- **Actual:** The normal hit lands first in the same tick, and Minecraft ignores a weaker second hit right after it.
- **Where:** `pet/PetSignatureAbilities`, `pet/PetElement`
- **Fix:** Owner decision 2026-12-23: signature hits land. They now ignore the short invulnerability after a hit, and count as the pet's damage so a finishing blow still credits its owner's quests and bestiary. Test: `petSignatureDamageLandsAfterNormalHit`, red with the fix off. `PetBattleGameTests` and `PetRosterGameTests` had expected the lost damage and now check the combined numbers.

### QA-14 — "Next" on the Quest Board erased a sibling's unclaimed reward — FIXED (`cleanup/2026-12-23-tech-debt`)
- **Steps:** Finish a quest together. One player claims, then presses Next before the other claims.
- **Expected:** The other player still gets their reward.
- **Actual:** The slot rotated right away and the unclaimed reward was gone.
- **Where:** `quest/QuestBoardService.rotateSlot`, `quest/QuestBoardSavedData`
- **Fix:** Owner decision 2026-12-23: protect it. Before a finished quest leaves the board, online players who had not claimed are paid, and absent players who helped (or were online when it was finished) are paid when they next join. Tests: `questSwapPaysSiblingsWhoHaveNotClaimed`, `questSwapOfUnfinishedQuestPaysNobody`, both red with their check off.

### QA-15 — Smaller problems noticed in the review — OPEN
- **Steps:** Read-through only; none of these were reproduced.
- **Expected:** —
- **Actual:** (1) A boss altar may start a second boss while the first is in unloaded chunks. (2) An altar on Peaceful may use up the summon item while the boss despawns. (3) The armor display rack swaps off Curse of Binding armor. (4) A pet leaving a bed or perch always goes back to Guard, not its earlier stance.
- **Where:** `boss/BossAltarBlockEntity`, `decor/`, `decor/PetRestBlockEntity`
- **Fix:** Not started.

### QA-16 — Mech jump, hover, stomp and grapple launch do nothing for a real pilot — FIXED (Phase 10 Stage 5) — needs a look in game
- **Steps:** Pilot a Mech in `1.4.2`–`1.4.5`. Press Space or X, land a jump with Stomp Striders, or grapple a wall.
- **Expected:** Jump, hover, descend, a stomp shockwave, energy use, and a pull toward the wall.
- **Actual:** None of it. Walking works. Found by reading the code against the vanilla source, not in a play session.
- **Where:** `ArtilianMechEntity#travel`, `MechPilotClientEvents`. Minecraft moves a piloted vehicle on the pilot's own client and never calls `travel()` for it on the server. The key flags were set only on the server, and the energy, stomp and jet effects sat in `travel()` behind server checks, so each half waited on the other. The GameTests stayed green because they called `travel()` on the server directly.
- **Fix:** The client entity now gets the key flags and `travel()` only moves the Mech. The server runs energy, hover state, stomp and effects in `tickPilotSystems`. The grapple launch is picked up on the pilot's client in `lerpMotion`. Covered by `serverAuthoritativeHoverRunsWithoutTravel`, `stompFiresFromServerTrackedFallWithoutTravel`, `jumpAndStompRoundTripThroughVehiclePackets` and `grappleLaunchIsSentToThePilotsClient`. Not covered by a test: the key press itself and the client side of `lerpMotion`.

### QA-17 — Space and C do nothing on a rideable dragon — FIXED (Phase 11 Stage 1), needs a playtest
- **Steps:** Ride an adult dragon and hold Space or C.
- **Expected:** Climb or descend.
- **Actual:** By reading the code, nothing: `DragonMountClientEvents` sends the flags only to the server, and `PetDragonEntity#travel` reads them on the client. Looking up or down while flying forward should still climb and dive. Not reproduced in game.
- **Where:** `client/DragonMountClientEvents.java`, `pet/PetDragonEntity.java` (Phase 8 Stage 3).
- **Fix:** Same shape as `QA-16`: the client event now also calls `dragon.setFlightControls(...)` on its own dragon. `climbHoverAndDescendRoundTripWithoutAFlyingKick` covers the flight, but not the key press itself, which has not been seen working in a real client.

### QA-18 — Two GameTests sometimes fail alongside an unrelated failure — OPEN
- **Steps:** Run `./gradlew runGameTestServer` during the Phase 10 Stage 5 red-proofs (a control switched off on purpose).
- **Expected:** Only the tests for that control go red.
- **Actual:** In 4 of 5 such runs an unrelated test failed too: `petBedAndPetPerchAssignHoldHealAndSafelyReleasePets` (3 times) or `p10_03_allCombatArmsStrictlyFilterKidSafeTargetsAndZeroBlockGriefing` (once). With the code intact the branch passed 22 of 22 runs, and `5ea4999` never showed it in 36 runs, including 8 with a planted failure and 10 under full CPU load.
- **Where:** Cause unknown. Each time, the entity that was missed stood across a chunk border from the test's corner, and one `5ea4999` run showed pets standing in chunks that were not ticking yet, so chunk timing is the first thing to check.
- **Fix:** None yet.
- **Update 2026-12-23 (Phase 11 Stage 1):** It also happens with nothing switched off. `sunsteelShieldArmProtectsAlliesHealsMechAndRepelsHostiles` failed once ("Pilot must receive Absorption") in 14 full runs of the intact branch; the 12 runs after it all passed. Same shape: an area scan missed an entity that was there.
- **Update 2026-12-25 (One Road step 2):** 3 of 22 full runs with nothing switched off. `p9_03_baseDecorEnforcesHopperImmunitySpectatorGateBreakIntegrityAndPetOwnerProtection` ("Alex must assign pet to Pet Bed") failed in 2 of 10 runs of the step 2 code, and `jumpAndStompRoundTripThroughVehiclePackets` ("must stomp the Zombie") in 1 of 12 runs of `20a652e`. In all three the missed entity stood across a chunk border from the test's corner.

### QA-19 — Field Guide, Quest Board and Mech Bay panels are blurred and dark — FIXED (`cleanup/2026-12-23-tech-debt`) — needs a look in game
- **Steps:** Open any of the three screens.
- **Expected:** A sharp panel.
- **Actual:** Each screen drew its panel and then called `super.render`, which draws the blurred background again on top of it.
- **Where:** `client/FieldGuideScreen`, `client/QuestBoardScreen`, `client/MechBayScreen`
- **Fix:** `PanelScreen.renderWidgets` draws the buttons without a second background.

### QA-20 — Field Guide and Quest Board text is covered — FIXED (`cleanup/2026-12-23-tech-debt`) — needs a look in game
- **Steps:** Read any Field Guide page, or a long quest description.
- **Expected:** All text is visible.
- **Actual:** Measured with the game's font: on all 26 guide pages the text ran 5 to 45 pixels under the tip box, 12 milestone hints ran out of their card, 3 quest descriptions ran under the Swap button, and the Quests button covered the end of the guide title.
- **Where:** `client/FieldGuideScreen`, `client/QuestBoardScreen`
- **Fix:** The guide uses up to 400x240 when the window has room, tip boxes grow with their text, and text shrinks only if it still does not fit (at most to 80% for guide pages on the smallest window). Quest buttons moved below the description.

### QA-21 — Dragon Jungle hint in the Field Guide describes a portal that does not exist — FIXED (Phase 11 Stage 1)
- **Steps:** Open the Field Guide progress page before visiting the Dragon Jungle.
- **Expected:** The hint explains how to get in.
- **Actual:** It said "Light an Amber Moss / Dragonwood frame with Brimstone gear." That has never worked. The real way is to throw a boss trophy into a lit Nether Portal.
- **Where:** `datagen/ArtilianLanguageProvider.java` (`progression.artilian.hint.dragon_jungle_traveler`)
- **Fix:** The hint now reads "Throw a boss trophy into a lit Nether Portal." Text only, no test.

### QA-22 — Hovering on a dragon kicks the rider from a dedicated server — FIXED (Phase 11 Stage 1)
- **Steps:** On a server with `allow-flight=false`, ride an adult dragon and hover in open air for more than 4 seconds.
- **Expected:** The dragon hovers.
- **Actual:** Vanilla disconnects the rider ("kicked for floating a vehicle too long!"). Reproduced in a GameTest through the real packet handler. LAN worlds allow flight, so they were not affected.
- **Where:** `pet/PetDragonEntity.java`: gravity was switched off only in `travel`, which the server never runs for a ridden dragon.
- **Fix:** `tickRidden` now sets no-gravity on the server while the dragon is airborne. Test: `DragonMountGameTests.climbHoverAndDescendRoundTripWithoutAFlyingKick` (red-proven).

### QA-23 — The art preview turned parts the wrong way round the upright axis — FIXED (`phase-11-stage-2-dark-sky`)
- **Steps:** Draw any model that has a bone or cube with a Y rotation using `tools/art/preview_geo.py`.
- **Expected:** The part turns the way it does in the game.
- **Actual:** It turned the opposite way. X and Z rotations were right. Found when a face that should swing open like two doors folded back into the skull.
- **Where:** `tools/art/preview_geo.py`, `_apply_bone_transform`; copied into `tools/art/creature_moves_picture.py`. Only the pictures were wrong: the model files and the game were not. Older models with Y rotations may have been posed by eye against the wrong picture, and **have not been looked at again**.
- **Fix:** Y keeps its sign. Checked against GeckoLib 4.9.3's own `BakedModelFactory` (it flips x positions and X and Y rotations): 500 random points and turns now agree to within rounding, and were up to 69 units off before. No automated test covers it.

### QA-24 — The sides of the sculpted eyes would flicker — FIXED (`phase-11-stage-2-dark-sky`)
- **Steps:** Draw a Dark Sky creature's eye from the side.
- **Expected:** Clean edges.
- **Actual:** Speckles, because after rounding two of the eye's boxes had their sides on the same plane. The same thing would flicker in the game. Found on the Seraph; the pets, the Thunderbolt and the screamer had it too.
- **Where:** `orb` in `tools/art/creature_sculpt.py`.
- **Fix:** No two boxes in an eye share a side now. All the creatures were rebuilt. Nothing had shipped. No automated test covers it, and it has not been seen in the game.

### QA-25 — A haunted house generated on top of a graveyard — FIXED (`phase-11-stage-2-dark-sky`)
- **Steps:** Make a world with the seed `20261225` and look at the landmarks nearest the middle of the Dark Sky.
- **Expected:** A house or a graveyard.
- **Actual:** Both on the same spot, one through the other. Each had its own structure set, and two sets can pick the same chunk.
- **Where:** `worldgen/ArtilianStructures.java`
- **Fix:** Both share the set `dark_sky_landmarks`. Test: `DarkSkyGameTests.landmarksOnlyGenerateInTheDarkSky` (red-proven).
- **Still open:** the other realms also give each landmark its own set, so the same could happen there. Not looked for.

### QA-26 — Gaze Stone and Primal Basalt stairs, slabs and walls look like Starlight Slate — FIXED (`one-road-step-3-boss-homes`)
- **Steps:** Place Gaze Stone Stairs next to Gaze Stone.
- **Expected:** The same stone.
- **Actual:** By the code, they get the Starlight Slate texture. Found by reading it, not seen in the game.
- **Where:** `slateVariants` in `datagen/ArtilianBlockStateProvider.java` always uses `starlight_slate`.
- **Fix:** It uses the stone the stairs are named after. Test: `BossHomeGameTests.stairsSlabsAndWallsLookLikeTheirOwnStone`, seen red first with 16 wrong models. Seen in the real client, purple before and basalt after.

### QA-27 — Ocular Sapling and Dragonwood Sapling have no item picture — OPEN
- **Steps:** Start the client and read the log.
- **Actual:** `Unable to load model: 'artilian:item/ocular_sapling'`, and the same for `dragonwood_sapling`. Such items show as purple and black squares.
- **Where:** `datagen/ArtilianItemModelProvider.java`

### QA-28 — Two mech tests failed now and then — cause not proven (`phase-11-stage-2-dark-sky`)
- **Steps:** Run the whole GameTest suite several times with the Dark Sky tests added.
- **Actual:** `mechRecallBeaconOneClickDeployFoldAndGiantScale` and `stompFiresFromServerTrackedFallWithoutTravel` failed once each in about six runs. The branch without the Dark Sky tests passed 10 out of 10.
- **Likely cause:** both run in the 3-block `empty` arena but use a mech and mobs that reach outside it, into whichever test is next door. New tests change the neighbors.
- **Done:** both now use the larger `structure_arena`. No mech failure in the 16 full runs since. The exact neighbor was never identified, so if either fails again, look at the mech code too.

### QA-29 — The Field Guide names places and items that do not exist — FIXED (`plan/2026-12-25-one-road`)
- **Steps:** Follow the Field Guide, the progress hints or the Bestiary.
- **Expected:** They describe what is in the game.
- **Actual:** Four Overworld biomes were listed, three of them made up or misnamed (there are three biomes). The last boss was at a "Dragon Sanctum" that does not exist, and the All-Seer at the Gazing Sanctum, where the altar is decoration. The Colossus Heart was called a "Crystal Colossus Core", the Brimstone Compass was said to point the way, and dragon eggs were said to be in nests (wild dragons drop them). Found by reading the code.
- **Where:** `datagen/ArtilianLanguageProvider.java`
- **Fix:** 30 lines of text. Test: `fieldGuideUsesTheNamesPlayersSeeInTheGame`, seen red first with 17 wrong names. Not seen in the game.

### QA-30 — One boss opens both realms, and the Eye Realm needs no boss at all — FIXED (`one-road-step-2-gates`)
- **Steps:** Craft a Gazing Eye without fighting anything. Beat the Crystal Colossus and throw its Prism Core into a Nether Portal.
- **Expected:** Each realm is opened by its own boss.
- **Actual:** The Gazing Eye needed no boss drop, and any boss trophy opened the Dragon Jungle, so Captain Brimstone could be skipped. Found by reading the code.
- **Where:** `datagen/ArtilianRecipeProvider.java`, `dimension/PrimalPortalEvents.java`
- **Fix:** The Gazing Eye needs a Prism Core, and only a Brimstone Doubloon opens the Dragon Jungle. Tests: `RealmGateGameTests`, seen red first. Not seen in the game.

### QA-31 — Big flat purple shapes in the Eye Realm sky — FIXED (`one-road-step-4-eye-realm-gear`)
- **Steps:** Stand somewhere high in the Eye Realm and look at the horizon in each direction.
- **Expected:** An even twilight sky all round.
- **Actual:** Three of the four sky walls were folded or left open, so bright purple fog showed through as slabs and a triangle. There since Eye Realm Stage 2.
- **Where:** the corner order in `drawTwilightSkybox`, `client/EyeRealmSkyEffects.java`
- **Fix:** The corners go round each wall in order. No GameTest, because the sky is only drawn in a client. Seen before and after in the real client, from four sides.
