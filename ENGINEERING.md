# Engineering record for 0.1.2-dev

## Reviews and outcomes

| Review | Finding and change | Verification or boundary |
|---|---|---|
| Concept | Infinity Prison exposes a restriction. Healing Rain reads its owner to decide who can benefit. Implemented Liberation against the effect and a temporary controller override on the existing Healing Rain entity. | The original owner, competing target, changed beneficiary eligibility and restoration were observed on the dedicated server. |
| Architecture | Independent damage listeners miss native resource, soul and copy writers. A single central damage coordinator would see these too late. Chose specific mixins for producer/child or writer boundaries and shared ownership, contest, and exemption policy for downstream hooks. | A native potion spawn carries provenance into its real cloud. End Crystal receives provenance only when a particular hurt call actually reaches its explosion. |
| Hostile interactions | Full Counter resets invulnerability ticks before dealing return damage. Blocking health damage alone leaves that earlier write. Guarded both operations on the exact parent source. | Held Full Counter changes neither captured health nor immunity frames on the recognized branch. A same-owner independent projectile receives counter damage. |
| Implementation | Native Ultimate classification and the datapack tag serve different callers. Added the Ultimate tag and validated both the Ultimate and aggregate skill tags. Slot and mode are separate client-supplied values. Added server-side ownership and slot validation. | Native tags pass. Mismatched mode and out-of-range slot are rejected. Checked progression after the two rejected inputs. |
| Gameplay | Health lost after native mitigation can be less than ordinary healing. Test now measures committed loss and preserves ordinary healing. Perception also needs proof on the receiving client's render and input events. | The connected recipient observed camera roll and restoration plus reversed effective forward input. The caster received the native mode change. |
| Adversarial audit | Owner-based immunity would also shield an independent same-tick enemy attack. The reflected carrier and retaliation child carry branch state. The player can lose the Ultimate after launch. | Native Echo retaliation inherits both protected actors. Its damage source triggers a vanilla crystal explosion. Health and knockback stay unchanged on the protected victim. Independent enemy damage goes through under Manual. Separate real potion cloud and native drain tests verify debuff and source-bearing drain edges. The later MAGIC_FULL landmine test exercises an end-to-end native branch. See docs/MAGIC_LANDMINE.md. |

## Reproducing the observed build

Use Java 21, Gradle 9.2.1, a Minecraft 1.21.1 client JAR mapped to official names, and a prepared NeoForge 21.1.262 server with libraries/ and mods/. Supply the embedded ManasCore module JARs and NeoForge's MixinExtras 0.5.5 in a separate folder. Check the base-mod hashes in RESEARCH.md. The cached build uses the patched server JAR first for NeoForge-added common methods. For the offline build, run from a disposable copy of the project. Save the userdev build script and copy the cached build script into its place for that run.

```sh
cp build.gradle build.gradle.userdev
cp cached.gradle build.gradle
./gradlew --offline -PcachedRuntime=/absolute/server -PnamedClient=/absolute/client-named.jar -Pmodules=/absolute/embedded build
mv build.gradle.userdev build.gradle
```

The official wrapper distribution must already be available for offline use. The cached build produces a versioned JAR in build/libs/. The alternative userdev project is pinned in build.gradle. Its online dependency-resolution run did not produce the distributed binary.

## Reproducing the fixtures

In a separate copy of the server installation, build SkillProbe.java against the production JAR and the same mapped dependency classpath. Use the supplied skillprobe.mods.toml as META-INF/neoforge.mods.toml in this test-only JAR. Start the server with an empty disposable world and require the SKILL-PROBE-DONE marker plus the individual results in evidence/native-server.txt. Evolving the test server player deliberately sets mastery and EP. Predator creates its native mist by skill activation and the fixture invokes the actual hit callback. Merciless mode 0 uses its held callback. Mode 1 is tested through the slotted damage callback. Serialized cloud state is loaded into a fresh entity.

For the network check, install a separate fixture containing NetworkProbe.java and NetworkClient.java under the supplied networkprobe.mods.toml on a disposable local server and two graphical clients. Use player names SakanadeCaster and InversionTarget and a fresh world. All three participants need the production JAR. The clients programmatically press and release through the real Tensura client dispatcher. The fixture supplies the sneak state, uses the native mode packet and observes low-priority camera and effective input events. It does not measure the feel of a physical keyboard, controller or mobile touch layout. No test mod belongs in a gameplay installation.

## Coverage by mechanism

- Native Full Counter and manual Echo discharge are distinct. The former reuses the original source for synchronous counter damage. Echo charges accumulate and a later deliberate discharge cannot be attributed to one incoming hit solely by amount. The addon supports own recognized Echo casts and separately creates an exactly parented Echo when its own Retaliation preference replaces a projectile consequence.
- Merciless held soul consumption was tested with a low-health control that dies. The protected actor remained alive with the same spiritual health and soul points. Its slotted attack was tested with a second actor who received the sourced SOUL_DRAIN effect. Independent permanent soul writers remain outside that evidence.
- Predator hit protection was tested with both skill collections. Switching the same target to Manual allowed lethal native predation and acquisition of the common skill. The native Ultimate tag excluded the Ultimate from that copy path. This is not evidence about arbitrary direct removal or theft APIs.
- Field ownership is transient. The original anchor is retained during a claim. Server updates use local spatial queries every ten ticks, a maximum of 32 active fields and 256 matching entities per field. The benchmark in evidence/measurements.txt isolates repeated updates at one loaded location. Its median and p95 do not predict whole-server TPS. Multi-field contention and high-density workloads still need measurements.
- The future Manas query API is InversionInsight.assess. It returns the available costs, configured preference, a contest prediction and direct-carrier protection on the server thread. It cannot be used to submit combat results.
- Outstanding release gates include retaliation coverage for additional foreign attack types, player logout during multi-claim control, movement exceptions on mounts and in flight, live linguistic intensity, complete specialized defense and direct-write coverage, all active subfunctions in multiplayer, full interaction matrix for combined laws, extensive region integration, production performance tests, mobile and controller input.

## Field control, persistence and presentation review

The cast stores the active laws on the live field. Changes to the Law selector alone are free and leave the field untouched. One selected field wins an overlap by anchor UUID order. Personal Law takes precedence over all field laws for that actor. Within a combined field, Vitality or eligible Elemental conversion terminates the damage event after a single heal. Releasing one bit preserves the other laws and the claim stack.

An early handoff test inadvertently starved the original owner by setting EP to one. Upkeep then closed the field. A second run left enough energy but the challenger lost the configured contest, as expected at those EP values. The final fixture independently funds upkeep and both claims. It observes the force applied to each character after A → B → C, release of C, reacquisition, removal of displaced B, and removal of C. The restart fixture uses two independent JVMs with the same saved and force-loaded chunk. Native skill ownership persists, the earlier field expires, and a new field works.

The server sends only outbound cue packets. The recipient's client chooses particle count and plays the matching original sample. The target alone receives Sakanade's stereo presentation. Nearby observers receive a spatial mono sound. Failed activations are private with an eight-tick cue rate limit. Field boundary cues show the original radius only on activation or law addition. There is no persistent boundary mesh.

Run verification/restart_check.py from the prepared test installation to repeat the two-process test. Source and binary omit dependencies; sound generation uses Python, NumPy and ffmpeg. Committed Ogg assets are sufficient to build and play.

## Audio and client verification

All ten original Ogg assets passed full FFmpeg decode. The two graphical game clients independently reported the selected SoundInstance when a normal mapped Sakanade slot cast hit the second player. The caster observed sakanade and the affected player observed sakanade_inner. The two-client fixture captured 42 consecutive framebuffer images of the first cast; the MP4 uses these frames at 30 frames/second with the original observer cue added during encoding. The test uses software rendering and a null audio output device. Listening on a physical device and all Ultimate cue shapes in live multiplayer remain unverified.

## Foreign Healing Rain health check

Two wounded opponents started at 10 health. On three successive native Healing Rain ticks, health (caster, original owner) was (10,13), (13,13) after Hijack, and (13,16) after Release. The test configured a three-point heal and a one-tick interval on the same entity. See verification/SkillProbe.java and evidence/native-server.txt.

## Native Usurper robbery on 0.1.2-dev

A disposable dedicated server ran 95 assertions with Tensura 2.0.1.5, ManasCore 4.0.0.2 and NeoForge 21.1.262. See evidence/usurper-server.txt. SkillProbe calls UsurperSkill.robRandomSkill on an attacker holding Usurper and a target holding Amatsu. SKILL_STEAL is true during the test. The native candidate filter admits common skills, extra skills and copiable magic, subject to mastery, temporary status and NO_PLUNDERING. With only Amatsu present, Manual incurred zero cost. With Telepathy added, Absolute Defense preserved the exact victim instance and blocked attacker acquisition. Its balance fell from 999900 to 974900. Manual then permitted the same native writer to move Telepathy with no further defensive charge. Initial fixture failures exposed insufficient acquisition funds and the native 100 magicule cost of learning Telepathy. The balance assertion now samples immediately before robbery. This exercises the transaction directly. Usurper slot targeting, its EP and random activation gates, and foreign Ultimate-eligible theft remain unverified.

### Soul execution fixtures

Use TR Nightmare 1.0.6.6 with Nightmare Utils 0.1.0 for the targeted fixtures. Set `-Dinversion.tantalusHarvest=true` for Tantalus or `-Dinversion.soulExecutions=true` for Beelzebuth. Run each property in a separate server JVM with the shipped gameplay JAR, the compiled SkillProbe, and a fresh world. The supplied fixture expects the default Tantalus soul divisor of 1000. Running SkillProbe without either property includes the core Anti-Skill tests. Remove the probe before installing the JAR in a normal server.

### Ownership and Synthetic Mammon fixtures

Use `-Dinversion.nativeDominate=true` on the base pack to exercise the registered Dominate spell's native commit method. Use `-Dinversion.syntheticMammon=true` with TR Nightmare 1.0.6.6 and Nightmare Utils 0.1.0 to run the original Overwrite Loyalty, Soul Plunder, and Steal Life press callbacks. Run each fixture in a fresh dedicated-server world. These tests assume the default Synthetic Mammon configuration.

Set `-Dinversion.syntheticMammonPvp=true` in a separate run to compare PvP off and on with simulated survival players. The same release JAR handles both cases.
