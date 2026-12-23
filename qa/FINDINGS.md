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

### QA-16 — Field Guide, Quest Board and Mech Bay panels are blurred and dark — FIXED (`cleanup/2026-12-23-tech-debt`) — needs a look in game
- **Steps:** Open any of the three screens.
- **Expected:** A sharp panel.
- **Actual:** Each screen drew its panel and then called `super.render`, which draws the blurred background again on top of it.
- **Where:** `client/FieldGuideScreen`, `client/QuestBoardScreen`, `client/MechBayScreen`
- **Fix:** `PanelScreen.renderWidgets` draws the buttons without a second background.

### QA-17 — Field Guide and Quest Board text is covered — FIXED (`cleanup/2026-12-23-tech-debt`) — needs a look in game
- **Steps:** Read any Field Guide page, or a long quest description.
- **Expected:** All text is visible.
- **Actual:** Measured with the game's font: on all 26 guide pages the text ran 5 to 45 pixels under the tip box, 12 milestone hints ran out of their card, 3 quest descriptions ran under the Swap button, and the Quests button covered the end of the guide title.
- **Where:** `client/FieldGuideScreen`, `client/QuestBoardScreen`
- **Fix:** The guide uses up to 400x240 when the window has room, tip boxes grow with their text, and text shrinks only if it still does not fit (at most to 80% for guide pages on the smallest window). Quest buttons moved below the description.
