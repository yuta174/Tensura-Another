# Checkpoint results

Java 21 compiled both production classes, the trace checks and the isolated NeoForge verification fixture against the cached dependency binaries. No Tensura Another Gradle build was run. No installable addon JAR is supplied.

## Pure Java

Twelve assertion statements passed with assertions enabled. Coverage includes indirect descendants, branch isolation, same-actor independent roots, original and second controller protection, exclusion of beneficial consequences, one visit per relation and bounded transformation history. This exercises explicit traces, not native attack propagation.

## Dedicated server

The fixture created a cow and zombie in a disposable Minecraft 1.21.1 server level. It registered the real Tensura hooks with a test decision that recognizes only the designated cow. See server-checks.txt for final observed assertions.

An initial high-balance check failed: a request for 99,999,999,999 current magicules did not survive a storage write intact. Inspection of ExistenceStorage#setMagicule showed the explicit upper bound 2,147,483,647. The corrected run verified the exact capped result and checked both balances before and after the veto. Without the test protection the same native path debited 50. This establishes nothing about the maximum representable total EP. In production a transaction must check real write limits and read back the committed delta.

The plunder tests invoked the real event before acquisition, not a full player-cast skill. The prison test used the native effect and checked release plus retention of an independent buff. Controls, player skill ownership, cross-addon propagation, in-game activation and player login were not tested. No frame-time, network-rate or tick-time benchmark was performed.

The server ran offline in an isolated workspace. An initial repeat launch encountered a locked disposable world; a separate test world was used for the final run. No primary world was touched.

## Reproduction

Use a disposable server with the game, loader and dependency versions in RESEARCH.md. The build_probe.py positional arguments identify the named client JAR, server library directory, extracted ManasCore module JAR directory, server mods directory and destination verification JAR. It compiles and runs trace checks. Place the resulting fixture JAR only in the disposable server and run python3 verification/run_probe.py with that server directory. See the script for its bounded startup/shutdown checks. Do not package verification sources in Tensura Another.

The first full assertion run timed out during world saving after all 16 checks. A rerun allowed the new world to settle, reduced the disposable world's spawn chunk radius, and exited normally after saving all dimensions. The final harness returned exit code 0.

## 0.1.12-dev player Possession

The 209-check dedicated regression completed on NeoForge 21.1.262 with Tensura Reincarnated 2.0.1.5 and ManasCore 4.0.0.2. The fixture-free addon reached the dedicated server ready state and saved all dimensions after normal shutdown. An earlier shutdown attempt timed out while saving right after startup. The successful repeat waited for native Labyrinth generation and reduced the disposable spawn radius before stopping. A separate two-client run verified the actual native slot handler, charged Absolute Defense, free PvP and team policy vetoes in Manual, and native player body takeover with temporary skill transfer under unrestricted PvP. Old-build and patched results are in `evidence/player-possession-multiplayer.txt`. The player scenario uses the server slot handler and does not retest hardware input or test the separate aspectual spell cast.

## 0.1.13-dev native Rob

All 211 dedicated checks passed. Two graphical clients exercised five native Rob paths through the server slot handler. The gameplay JAR started and saved a fresh dedicated world without fixtures. See docs/SKILL_TRANSFER.md for the exact outcomes, evidence and candidate coverage.

## 0.1.14-dev Limit Breaker

All 230 dedicated-server assertions passed on NeoForge 21.1.262, Tensura Reincarnated 2.0.1.5 and ManasCore 4.0.0.2. The 19 new assertions cover the native grant, Unique skill tags, native slot dispatch, invalid target and insufficient funds, one debit and cooldown, observations after committed health loss, 30% and 40% caps, independent damage, a temporary region ban and resumption after its removal, the melee and arrow distinction, native command mastery, expiry, recast, and loss of the skill. The server fixture used simulated mobs and explicit damage source calls. The camera, action-bar display, human-operated controls, connected player PvP and session cleanup were not exercised in this checkpoint.

A separate dedicated server without the probe reached ready state and saved all dimensions on shutdown. The offline Gradle build succeeded, and the Python fallback produced matching class and resource contents. See the limit-breaker files in evidence/.

## 0.1.15-dev Amatsu-Mikaboshi

The dedicated server passed 264 checks, including 34 new assertions. Suppressor ran through native slots. The fixture verified Spatial Blockade under Automatic and Manual, sourced State Reversal, the victim-only position return after Swap, and separate effects for Wither and Mining Fatigue. Liberation preserved the exact seal and balance when removal was vetoed. A nested request reached the native removal event exactly once. Both Magic Bullet Battlewills used their native press, held charge, and release methods. Their projectiles were reflected through the native Amatsu slot and verified with explicit calls to their native detonation methods. No networked projectile aiming or camera-shake observation was performed for these two Battlewills.

Holy Field used native ticks for suppression, traversal policy, region handling, and ownership restoration after Release. The server fixture advanced the game clock across two staggered claims to verify natural expiry order. Two connected graphical clients verified the native slot dispatch, the PvP flag off and on, and restoration after Release. The clients logged the Authority cue. The multiplayer fixture invoked the server slot handler. No physical input device was part of that test.

An independent fixture-free server reached ready state and saved all dimensions. See the amatsu-continuation files in evidence/.

## 0.1.16-dev Amatsu Authority Reversal

The dedicated server passed all 276 checks on NeoForge 21.1.262 and Tensura Reincarnated 2.0.1.5, with 12 new assertions. The fixture applies a native sourced Infinity Prison with Tensura's effect writer, then uses the native Amatsu slot. Removal veto, application veto, an independent seal added during the callback, and reentrant activation preserve the expected effects and magicule balances. Successful reversal updates the source, caps duration at 200 ticks, spends 50,000 once, and allows Release to remove the tracked seal. The fixture uses simulated entities and directly installs veto listeners.

Additional checks preserve Inverted World when Authority is banned at its anchor, block new claims, terminate existing claims, and verify that lifting the ban does not revive one. Two fixture-free dedicated servers reached ready state and saved all dimensions. One also loaded TRBeyond Reforged 0.5.5-alpha-port2. This is a startup and shutdown compatibility check for that port. Its gameplay was outside the smoke test. See evidence/amatsu-seal-*.txt.

## 0.1.17-dev Amatsu compatibility

The dedicated server passed 293 checks with the local TRBeyond Reforged 0.5.5-alpha-port2 build. The 17 additional assertions exercise native Acid Rain ticks, control and attachment to the original moving anchor, recipient-region policy, return of the original exemption, the separate fixture addon's direct permanent Ultimate writes, and Stellar Mimic's committed displacement. For Stellar Mimic the fixture selects a real attack state and invokes the boss's native AI step. It verifies one paid rewind and invalidation after later movement.

Two connected graphical clients on the same build verified PvP-off denial, copy-only behavior, charged defense, and unrestricted Manual transfer through the independent fixture writer. They also verified native AI pulling a player during coin drain, a Causal activation dispatched through the server slot, and retention of the real coin loss. The server saved all dimensions. The test did not use physical input. The TRBeyond port logged animation and texture errors during client startup, outside the Amatsu gameplay checks.

A separate fixture-free server without TRBeyond started and saved correctly. See evidence/amatsu-compat-*.txt for the Gradle build and test traces.

## 0.1.18-dev Plunder and Nightmare

A clean dedicated server started and saved normally. The full base regression passed 287 checks without optional addons. A dedicated test installed the published Tensura Plunder 6.0.0 NeoForge JAR (SHA-1 189296b171eb258ec8794b2164d309260726547a) and ran five assertions, using its modifications to the real Usurper copy and Rob methods. The test activates the server methods directly and sets the addon chance and eligibility controls so the result is deterministic. Automatic Amatsu stopped both copy and Rob at 25,000 magicules per attempt. Manual confirmed that copy leaves the exact original in place and Rob moves a permanent Ultimate. These five assertions also passed with the original 0.1.17-dev JAR.

A separate server installed TR Nightmare 1.0.6.6, Nightmare's Tensura Utils 0.1.0 (CurseForge file 9075116) and Plunder 6.0.0 together. Five assertions verified the actual Memory Seal writer with simulated server players. The fixture mirrors the server's PvP flag through the simulated players' combat permission. Automatic Defense rejected both removal and entry into sealed storage, PvP-off denied the transfer at zero cost, Manual allowed native sealing, and the native expiry restored the saved permanent mastery and settings. Full activation and target selection from a networked client, and other Nightmare abilities, remain outside this test.

## 0.1.19-dev perception movement

295 dedicated assertions passed on Minecraft 1.21.1 with NeoForge 21.1.262, Tensura Reincarnated 2.0.1.5 and ManasCore 4.0.0.2. Eight additions cover native Sakanade acquisition, Visual navigation isolation, Motor retreat direction, route cleanup and preservation of a newer native route. The fixture-free dedicated server started and saved all dimensions. Two connected graphical clients confirmed the boat's actual fore-and-aft inputs before, during and after native Motor. See docs/PERCEPTION_MOVEMENT.md and evidence/perception-*.txt.

## 0.1.20-dev Nightmare ricochet volleys

The base dedicated server passed all 295 assertions and a fixture-free server reached ready state and saved all dimensions. A follow-up server with TR Nightmare 1.0.6.6 and Nightmare's Tensura Utils 0.1.0 passed nine targeted assertions on the same gameplay JAR. After server startup, the fixture set up simulated combatants and fixed charge, ran registered Breaker and Abaddon release handlers, and reflected one bullet per volley through the native Amatsu slot for 5,000 magicules. Real projectile ticks drove both shots into a stone wall and through the rest of their flight. Each bounce kept the owner and UUID, increased the damage rating from 125 to 131.25, and retained both Amatsu participants' exemptions. Other bullets in the volley kept their original ownership. Each reflected shot passed the original caster at 809 health and hit a separate unprotected zombie, reducing its health from 20 to 0. The fixture positions the combatants and ticks the projectile on the dedicated server. It does not exercise client aiming or connected-player PvP. Herritt's legacy arrow entity was unregistered in this Nightmare build and is outside this adapter. See the amatsu-ricochet logs in evidence/.

The PvP follow-up passed 12 checks on the same 0.1.20-dev JAR. With PvP off, Vector Reflection preserved the shot's trajectory and ownership and charged zero magicules. With PvP on, it spent 5,000 magicules and transferred only the selected shot. Both reflected projectiles bounced off stone, passed their protected original caster, and dealt 131.25 damage to a third survival player. The fixture used three server-side survival players with embedded connections, skipped the login grace period, and invoked the server slot. Run it with both `-Dinversion.nightmareBouncingBullet=true` and `-Dinversion.nightmareRicochetPvp=true`. The test does not cover connected client input or rendering. See evidence/amatsu-ricochet-pvp.txt.

## 0.1.21-dev shared inversion paths

The final JAR passed 303 base assertions, 12 TR Nightmare ricochet/PvP assertions, three real Asmodeus on-hit drain assertions, and five native Stopped World assertions. A separate server without Nightmare or probes reached ready state. All five servers saved all dimensions at shutdown. Logs are in evidence/amatsu-shared-*.

The eight added base checks cover live automatic reflection of the two native Magic Bullet Battlewills, fractional conservation for the shared energy path including capped aura, flat combined EP, percentage aura and no-gain drain denial, and real status application with living and projectile sources. The Asmodeus callback ran with its native status on a server-side survival player. Under Energy Reversal it moved 30,000 aura and 30,000 magicules from the attacker to the target. Stopped World used Nightmare's production field writer and native freeze tick. These fixtures invoke native server paths with controlled starting states. They do not exercise connected-client input or rendering.

## 0.1.22-dev barrier and direct writer coverage

The same gameplay JAR passed 342 dedicated-server assertions across six fixtures. The base suite passed 306. The targeted suites passed seven for Ranged Barrier, 12 for Nightmare ricochet PvP, five for Stopped World, eight for Asmodeus, and four for the uploaded NEB 2.0.0.3 Luminous. Fixture-free dedicated servers also tested startup and shutdown with the base pack and with NEB and Nightmare installed together. The supplied Tensura 2.0.1.5, ManasCore 4.0.0.2, SmartBrainLib 1.16.7 and TR Nightmare 1.0.6.6 JARs match the test binaries byte for byte. See evidence/amatsu-coverage-*.

The native Ranged Barrier took four damage before Hijack, zero with the claimant's toggled Physical Attack Nullification, and four after Release. Its original owner, position, and UUID were preserved. The three native permanent-capacity operations left the capacity of both actors untouched. Memory End Requiem's native cooldown still applied when Energy Reversal vetoed both losses. Held Seduction reduced spiritual health and applied charm in Manual. Automatic spiritual defense held the victim at 30.5 spiritual health without charm and charged 50,000 magicules once. Luminous's native Embracement applied its status and drained in the control. With Energy Reversal, its delayed tick sent 2,500 aura and 2,500 magicules back to the target, with equal debits from Luminous.

The fixtures invoke native server casts, tick methods and effect callbacks with controlled combatants. These checks do not establish connected client traversal, input, or rendering for the added paths.

## 0.1.23-dev Disintegration Authority

The same gameplay JAR passed the 306 base checks, seven Ranged Barrier checks, eight Asmodeus checks, and seven Disintegration checks, for 328 dedicated-server assertions. The Disintegration fixture invokes the real Luminous spell from the uploaded NEB 2.0.0.3 JAR, then exercises the original candidate rules, native Amatsu slot, lease, release, and two actual native field ticks. At age 220, a naturally spawned field applied Movement Interference to the exposed target and left the claimant clear. NEB sets no damage on that field. For a separate check at age 240, the fixture enabled the base entity's damage path. The unprotected target took damage and the claimant remained unharmed. This fixture control leaves the damage of the real NEB spell unchanged.

The work covers the recurring server field. The immediate relocation and status applied by the original NEB cast and connected-client presentation were outside this test. See evidence/amatsu-domain-*.

## 0.1.24-dev committed movement and targeted freezes

The same gameplay JAR passed 306 base checks, 15 Luminous Disintegration checks, seven Nightmare temporal checks covering Chrono Lock and Stopped World, two actual Arcane Dragon Lord checks, and 12 Nightmare ricochet PvP regression checks. A separate dedicated server without optional addons or probes started and saved all dimensions. Logs are in evidence/amatsu-causal-*.

The Luminous fixture invokes the boss's original cast and the sustained native field. It verifies both actual relocations, reversal of their exact movement lock, one charge for each rewind, rejection of replay, and preservation of a later independent move. The temporal fixtures verify that a native Chrono Lock or Dragon Lord cast leaves an unprotected control frozen while a qualifying Amatsu wielder pays 25,000 magicules and preserves movement. Stopped World continues to charge once per pulse. These dedicated-server fixtures use native callbacks and simulated participants. Connected-client movement and rendering were outside these follow-up tests.

## 0.1.25-dev Anti-Skill contact and Tantalus soul harvest

The same packaged JAR passed 342 assertions across five dedicated-server fixtures. The base suite ran 310 checks, including four native Anti-Skill checks. TR Nightmare's actual Tantalus cast ran seven new checks. Luminous Disintegration, Arcane Dragon Lord and Asmodeus added 15, two and eight regression checks. All five fixtures and a separate server without probes or optional addons saved every dimension. See evidence/amatsu-soul-*.

The Anti-Skill test verifies the original damage value, one charge, exact preservation of a tagged effect, and native removal under Manual. Tantalus verifies one charge with no reward, independent cancellation before death, normal Manual sacrifice, and a mixed cast that pays only for the defeated target. These fixtures invoke real ability callbacks on the dedicated server with simulated participants. They do not exercise network input or the user's full mod stack.

## 0.1.26-dev Beelzebuth Soul Steal

The exact distributed JAR passed 344 assertions across five dedicated-server fixtures. The base suite ran 310 checks. Native Beelzebuth Soul Steal passed four checks, Tantalus passed seven, Asmodeus passed eight, and NEB Luminous Disintegration passed 15. Beelzebuth's real held callback spent 50,000 magicules on the Amatsu target, left that target at one health, still killed an unprotected target in the same cast, and killed the original target when switched to Manual.

A probe-free base server started, generated the labyrinth and saved all dimensions. A combined server also started with TR Nightmare 1.0.6.6, Nightmare Utils 0.1.0, TRBeyond Reforged 0.5.5-alpha-port2, Tensura Plunder 6.0.0, and NEB 2.0.0.3. The combined stack completed startup and saved all dimensions on a second run after the first shutdown timed out. The same stack without Amatsu also completed startup and saved every dimension. The interaction fixtures ran in separate disposable worlds with simulated entities and native callbacks. See evidence/amatsu-execution-*.

## 0.1.27-dev ownership and direct spiritual damage

The exact distributed JAR passed 340 assertions in six dedicated-server fixtures. The base suite ran 310 assertions, native Dominate ran five, Synthetic Mammon ran 12, Tantalus ran seven, Beelzebuth ran four, and the Synthetic Mammon PvP fixture ran two. The four optional addons used in the previous smoke test also loaded together on the probe-free combined server, which saved all dimensions.

Dominate used the registered spell's commit method. Synthetic Mammon used the addon’s native press callbacks and default skill settings. The fixtures verified that the caster must fund the cast before Amatsu charges, that a successful ownership defense leaves both temporary ownership and Mind Control untouched, and that Manual permits the native writes. Soul Plunder and Steal Life covered lethal and nonlethal outcomes, Efficient, Manual, a separate damage veto, controlled and unowned targets, and an off/on PvP control with server-side survival players. The dedicated fixtures do not cover graphical input, the full user mod pack, or unrelated force-tame callers. See evidence/amatsu-conquest-*.

## 0.1.28-dev Inverted World lifecycle and performance

The exact packaged JAR passed 310 base checks and 12 isolated Inverted World checks. The original 0.1.27-dev JAR failed the restricted-anchor Hijack regression. The isolated test uses the native activation slot and 320 mobs. With 32 overlapping radius-128 fields, the sampled field update took 1.229 ms median and 2.026 ms p95 across 100 calls after 20 warmups. These are field-update timings under a stationary dedicated-server fixture. They do not describe whole-server tick time.

Both probe-free installations reached ready state and saved all dimensions. The second included TR Nightmare, Nightmare Utils, Tensura Plunder, NEB and the local TRBeyond port. The combined pack emitted an existing TRBeyond advancement parsing error during loading. Optional addon gameplay and client rendering were not exercised in these smoke tests. See docs/INVERTED_WORLD_LOAD.md and evidence/amatsu-world-*.txt.

## 0.1.29-dev Perception payment and Release

The exact packaged JAR passed 336 dedicated-server assertions across three disposable fixtures. The base regression passed 310, the new perception and release fixture passed 14, and the Inverted World regression passed 12. Running the new fixture on 0.1.28-dev reproduced the loss of magicules when a listener rejected a Sakanade cast. The corrected JAR checked refunds, the exact charge on partial success, area targets, the native current-magicule cap, and scope of effect removal.

Both fixture-free installations reached ready state and saved all dimensions. The second used the optional stack from 0.1.28-dev and emitted the same TRBeyond advancement parsing error. Client playback of the area cue was not retested. See docs/PERCEPTION_TRANSACTIONS.md and evidence/perception-transactions-*.txt.

## 0.1.30-dev Held Vector

The exact packaged JAR passed 336 dedicated-server assertions across three fixtures. The base regression passed 310, the held Vector fixture passed 12, and the perception/Release regression passed 14 through the native timer. The same held Vector fixture on the 0.1.29-dev JAR failed because the first held tick spent magicules and ran an interception immediately.

The survival ServerPlayer fixture exercised native slot dispatch, actual ManasCore timer callbacks and release, controlled arrow trajectories, and a solid block in the projected path. It checked both positive and negative ownership changes and exact charges. Paging, repaging, rearming on a second slot, releasing a stale slot, and releasing the active slot were covered. Client packets and hardware input were outside this run.

Fixture-free base and combined optional-stack servers reached ready state and saved all dimensions. The combined pack again logged the TRBeyond advancement parsing error. This fixture establishes startup and shutdown, with optional-addon gameplay evidence retained from earlier builds. See docs/HELD_VECTOR.md and evidence/amatsu-held-*.txt.
