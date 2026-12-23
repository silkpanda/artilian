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

### QA-13 — Pet signature damage usually does nothing to the main target — OPEN (owner decision: balance)
- **Steps:** Let a pet use its signature ability on a mob.
- **Expected:** The signature hit adds damage.
- **Actual:** The normal hit lands first in the same tick, and Minecraft ignores a smaller second hit during the brief invulnerability after it. Found by reading the code; no test yet.
- **Where:** `pet/PetService.performElementalAttack`, `pet/PetSignatureAbilities.triggerSignature`
- **Fix:** Not changed, because fixing it makes every pet stronger. `StarlightStarBrightEntity` already works around it with `invulnerableTime = 0`.

### QA-14 — "Next" on the Quest Board can erase a sibling's unclaimed reward — OPEN (owner decision)
- **Steps:** Finish a quest together. One player claims, then presses Next before the other claims.
- **Expected:** The other player still gets their reward.
- **Actual:** The slot rotates right away and the unclaimed reward is gone.
- **Where:** `quest/QuestBoardService.tryRefreshSlot`
- **Fix:** Not changed: `PLAN.md` says claimed slots swap immediately. Options: make Next wait for everyone online, or hand out unclaimed rewards when the slot rotates.

### QA-15 — Smaller problems noticed in the review — OPEN
- **Steps:** Read-through only; none of these were reproduced.
- **Expected:** —
- **Actual:** (1) A boss altar may start a second boss while the first is in unloaded chunks. (2) An altar on Peaceful may use up the summon item while the boss despawns. (3) The armor display rack swaps off Curse of Binding armor. (4) A pet leaving a bed or perch always goes back to Guard, not its earlier stance.
- **Where:** `boss/BossAltarBlockEntity`, `decor/`, `decor/PetRestBlockEntity`
- **Fix:** Not started.
