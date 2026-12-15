# Tensura Another 0.1.31-rc1

A development addon for **Minecraft Java Edition 1.21.1**, built for the NeoForge ecosystem and the Tensura Reincarnated mod stack.

Tensura Another adds and extends high-complexity gameplay systems, including Sakanade, Amatsu modes, Limit Breaker, perception and movement effects, field interactions, and multiplayer-aware ability behavior. This repository contains development source, technical notes, test evidence, and release-candidate materials.

> **Status:** This is a development release candidate, not a stable release. Compatibility depends on the exact dependency versions listed below. Back up worlds and test in a disposable instance before installing. Features and verification coverage are described in the sections and documents below; unverified integrations are explicitly called out.

See the bundled installation and results documents for the current release-candidate instructions and verification details.

Development build for Minecraft Java 1.21.1 and Java 21. Install the addon on both the client and server with NeoForge 21.1.262, Tensura Reincarnated 2.0.1.5, ManasCore 4.0.0.2, Architectury 13.0.8, GeckoLib 4.9.3, SmartBrainLib 1.16.7 and TerraBlender 4.1.0.8. Copy tensura-another-0.1.30-dev.jar into mods and start a disposable world. The verification fixtures belong only in development.

See docs/SKILL_TRANSFER.md for Usurper and PvP policy. See docs/POSSESSION_DEFENSE.md for the native Possession controls and connected-player PvP test. docs/SPIRITUAL_DEFENSE.md covers the 0.1.10-dev spiritual damage changes. docs/AUTOMATIC_DEFENSE.md covers the 0.1.9-dev defense decisions. docs/VECTOR_GUIDANCE.md covers the 0.1.8-dev guidance changes. docs/WORLD_RESTRICTIONS.md covers the 0.1.6-dev region checks. docs/FIRE_BALL.md covers 0.1.5-dev. docs/CAUSAL_AND_WORLD.md describes the 0.1.4-dev changes. docs/SPLASH_AND_RELEASE.md covers 0.1.3-dev.

[Sensory movement and cleanup](docs/PERCEPTION_MOVEMENT.md) covers current mob route behavior and the boat fixture.

[Perception costs and effect release](docs/PERCEPTION_TRANSACTIONS.md) covers the current rules for blocked casts, held casts and removal vetoes.

[Held Vector and slot lifetime](docs/HELD_VECTOR.md) describes the current interception rules and controls.

## Playing

[Amatsu controls and coverage](docs/AMATSU_CONTINUATION.md) cover Energy Reversal, native spell reflection, Nightmare Stopped World, and other supported interactions. [Development ledger](DEVELOPMENT_LEDGER.md)

Limit Breaker adds Combat Analysis and Reactive Adaptation. An operator can grant it with `/tensura edit ability grant @s tensura_another:limit_breaker`. Equip it in a Tensura ability slot and activate while aiming at a target. [Limit Breaker controls](docs/LIMIT_BREAKER.md)

New players have a one-time 1% chance to receive permanent Sakanade after selecting a race. See docs/STARTER_SAKANADE.md for configuration and the 177-check server test.

Sneak and use a spyglass under Blindness with permanent magicule capacity above the native acquisition cost (60,000 with the default cost multiplier). Equip Sakanade in a Tensura ability slot. Use the mapped next-mode modifier (default left Alt) with the slot button to cycle modes. Sneak and activate Sensory to select Visual, Movement, or Complete. Aim at a living target and activate without sneaking to cast. Cognitive breaks mob target recognition. Linguistic affects custom floating mob names as seen by an affected player. Camera roll and language intensity are adjustable in the client configuration.

Master Sakanade, reach 2 million current EP, then use Cognitive Inversion against a vex that targets you and has a living evoker owner. This encounter is an addon progression decision. The server test uses native skill storage on a simulated player, explicitly sets mastery and EP, and exercises the evolution cast.

Amatsu has seven native modes. Sneak and activate to select a subfunction. Scroll in World to adjust radius in powers of two from 16 to 128. Scroll in Release to select defensive preference. Release All clears owned transient inversions. The server defaults to Lore Accurate and Absolute Defense. See Amatsu.java for the complete mode table and exact costs.

### Inverted World controls

In Law & Rule Reversal, sneak and activate to select the law. Switch to World, choose its targeting mode and radius, then activate to open the field. After mastery, select another law and activate World again to add it free. Repeating an existing selection leaves the field intact. The radius and target filter are fixed when the field opens. To remove one law from a combination, choose it in Law and activate Release → Release selected field law. Releasing the last selected law closes the field immediately. Release → Field closes the entire field at once. The original anchor pays upkeep during a Hijack. The current controller determines targeting and exemptions.

### Visual and sound effects

Sakanade's victim hears a stereo sweep moving across and back. Nearby observers hear a positional mono version. The Ultimate uses a separate perception motif. Vector draws converging violet sparks, Authority switches two ascending strands, Causal folds a ring inward and back out, and Release opens the ring. World marks a short arc on the actual field radius at activation. A quiet descending pair signals a failed activation to the caster. All cues use the Players audio channel and localized subtitles. Minimal uses two particle submissions for a cue, Standard up to twenty, Cinematic up to seventy-two. At most eight animations run per client. Camera roll remains independently adjustable.

The source contains the original synthesizer and all ten Ogg Vorbis files. The audio preview plays Sakanade, Ultimate perception, Law, Authority, Vector, Causal, World, Release and failure, in order. Headphones reveal Sakanade's left/right motion.

## Evidence and limits

The 91 assertions recorded in evidence/native-server.txt ran in one disposable dedicated-server fixture. They cover native acquisition, slot dispatch, cognitive interruption and cleanup, payment, cooldown, foreign Healing Rain ownership and beneficiary checks, projectile reversal, independent damage, bounded health restoration, a real potion-to-cloud spawn, field debuff exemption, entity serialization, fractional energy transfer, native seal defense, Liberation and evolution. The native cloud creation test invokes the potion impact method. The evolution test uses a server player fixture. The other logs record fixture-free server startup and graphical client asset rendering. Historical RESEARCH.md, ACCEPTANCE.md and TEST_RESULTS.md describe the earlier integration checkpoint.

| Subsystem | Current evidence and limitations |
|---|---|
| Sakanade | Cognitive runtime verified on mobs. Visual roll, restoration and Motor forward reversal verified on two connected clients. Boat steering runtime verified. Custom-name rendering and other mounts remain unverified. |
| Sovereign Exemption | Reflected arrows, both native Aura Bullet detonations, and native potion cloud weakness runtime verified. Native Full Counter, passive Echo retaliation and crystal detonation tested. Gluttony mist adapter compiles. Native Echo → Vector → Retaliation → third-party MAGIC_FULL mine → MagicExplosion is runtime verified. See docs/MAGIC_LANDMINE.md for the independent attack, flash, drain and ownership controls. Other field implementations require their own adapters. |
| Law | Fractional current-magicule transfer and full recipient runtime verified. Vitality also reverses supported Healing Rain healing into damage. Elemental handles incoming fire damage. Enhancement and Resistance cover explicit vanilla properties. |
| Authority | Healing Rain effective owner, beneficiary predicate, and release runtime verified. Native healing ticks raised the original owner from 10 to 13 health, healed only the new controller after Hijack, then raised the original owner to 16 after Release. Two connected Healing Rain claimants and disconnect of the latest claimant were verified on 0.1.4-dev. Infinity Prison Liberation and Authority Reversal, including native effect vetoes, are verified. Holy Field suppression, traversal, and lease expiry are verified. Acid Rain transfers damage and Fatal Poison while following the original anchor. |
| Causal | Two actual hits with intervening ordinary healing restore once. State Reversal restored one committed random teleport, refused an obstructed destination, and preserved a later movement update. Runtime checks include hostile Slowness, Blindness, Wither, Mining Fatigue, Spatial Blockade, Suppressor Swap, and a versioned TRBeyond Stellar Mimic adapter. Other debuff and displacement writers remain open. |
| World and Release | Field targeting, upkeep, claimed control and cleanup implemented. A stress fixture timed 32 overlapping radius-128 fields with 320 mobs. See [Inverted World load and lifecycle](docs/INVERTED_WORLD_LOAD.md). Switching modes preserved gravity and release stopped it. Overlap fallback, selected-target release and later effect replacement were tested. Native Tensura region restrictions work on verified field, perception and causal return paths. Third-party claims remain open. One active field law before mastery, up to three afterwards. Native two-claim handoffs and restoration after unloading were exercised on mobs. |
| Passive | Seal blocking, Manual control and projectile-specific immunity runtime verified. Merciless held consumption, slotted drain and Predator skill copy tested with native controls. Native Spatial Blockade and opt-in direct permanent Ultimate transfer are tested. Native Anti-Skill contact suppression and TR Nightmare 1.0.6.6 Tantalus Soul Destruction and Beelzebuth Soul Steal are covered. Authority also contests Dominate and Synthetic Mammon’s Overwrite Loyalty. Causal responds to Synthetic Mammon’s direct soul loss. Other suppression and independent transfer writers remain open. |
| Multiplayer | Two graphical clients connected. Native slot and mode packets, target camera and effective movement were exercised. Mobile and hardware controllers remain unverified. |

## Build and resume

The distributed binary was compiled with the Java 21 compiler against the named Minecraft client, patched NeoForge server, NeoForge runtime libraries, the base mods and the extracted ManasCore modules and MixinExtras. Production class files and src/main/resources alone are packaged. The Gradle project pins userdev 7.1.38, NeoForge 21.1.262 and the official Gradle 9.2.1 wrapper. Place the exact mod dependencies and their extracted compile-time modules in deps/ for the Gradle path. This build used tools/build_cached.py with Java 21 and the named client, patched NeoForge server, and extracted compile-time modules. ENGINEERING.md describes the cached Gradle path. Third-party dependencies and worlds are external to this source distribution.

Use verification/SkillProbe.java with the production addon on a separate disposable test installation. The probe is a separate mod named skillprobe. The original InversionProbe uses a different, synthetic defense policy and must run separately. See ENGINEERING.md and evidence/connected-clients.txt for the network fixture. Extend causal evidence one verified spawn or mutation edge at a time, prioritizing additional native attack families, independent soul writers, actual theft/removal, and the field performance matrix.

**Build identity.** The packaged addon is `build/libs/tensura-another-0.1.30-dev.jar`, 222593 bytes, SHA-256 `f759764b1cfe580665d5603cdb413a07d1cbf044d3b64aa0d95f32a8ba6fa07b`. Replace the previous Tensura Another development JAR in both mods directories. Keep a backup of the gameplay world when trying a development build. The source ZIP includes the test-only mods as source. Install only the gameplay JAR in a normal pack.

## Release-candidate build

The icon-updated JAR is in [downloads](downloads/). See [installation](RC1-INSTALL.md) and [RC1 results](RC1-RESULTS.md). The supplied icon is included in this repository; the replacement artwork has not been checked in-game. This is a release candidate, not a stable release.
