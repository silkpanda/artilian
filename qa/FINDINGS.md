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

### QA-16 — Mech jump, hover, stomp and grapple launch do nothing for a real pilot — FIXED (Phase 10 Stage 5) — needs a look in game
- **Steps:** Pilot a Mech in `1.4.2`–`1.4.5`. Press Space or X, land a jump with Stomp Striders, or grapple a wall.
- **Expected:** Jump, hover, descend, a stomp shockwave, energy use, and a pull toward the wall.
- **Actual:** None of it. Walking works. Found by reading the code against the vanilla source, not in a play session.
- **Where:** `ArtilianMechEntity#travel`, `MechPilotClientEvents`. Minecraft moves a piloted vehicle on the pilot's own client and never calls `travel()` for it on the server. The key flags were set only on the server, and the energy, stomp and jet effects sat in `travel()` behind server checks, so each half waited on the other. The GameTests stayed green because they called `travel()` on the server directly.
- **Fix:** The client entity now gets the key flags and `travel()` only moves the Mech. The server runs energy, hover state, stomp and effects in `tickPilotSystems`. The grapple launch is picked up on the pilot's client in `lerpMotion`. Covered by `serverAuthoritativeHoverRunsWithoutTravel`, `stompFiresFromServerTrackedFallWithoutTravel`, `jumpAndStompRoundTripThroughVehiclePackets` and `grappleLaunchIsSentToThePilotsClient`. Not covered by a test: the key press itself and the client side of `lerpMotion`.

### QA-17 — Space and C probably do nothing on a rideable dragon — OPEN
- **Steps:** Ride an adult dragon and hold Space or C.
- **Expected:** Climb or descend.
- **Actual:** By reading the code, nothing: `DragonMountClientEvents` sends the flags only to the server, and `PetDragonEntity#travel` reads them on the client. Looking up or down while flying forward should still climb and dive. Not reproduced in game.
- **Where:** `client/DragonMountClientEvents.java`, `pet/PetDragonEntity.java` (Phase 8 Stage 3).
- **Fix:** Same shape as QA-16: also call `dragon.setFlightControls(...)` on the client entity.

### QA-18 — Two GameTests sometimes fail alongside an unrelated failure — OPEN
- **Steps:** Run `./gradlew runGameTestServer` during the Phase 10 Stage 5 red-proofs (a control switched off on purpose).
- **Expected:** Only the tests for that control go red.
- **Actual:** In 4 of 5 such runs an unrelated test failed too: `petBedAndPetPerchAssignHoldHealAndSafelyReleasePets` (3 times) or `p10_03_allCombatArmsStrictlyFilterKidSafeTargetsAndZeroBlockGriefing` (once). With the code intact the branch passed 22 of 22 runs, and `5ea4999` never showed it in 36 runs, including 8 with a planted failure and 10 under full CPU load.
- **Where:** Cause unknown. Each time, the entity that was missed stood across a chunk border from the test's corner, and one `5ea4999` run showed pets standing in chunks that were not ticking yet, so chunk timing is the first thing to check.
- **Fix:** None yet.
