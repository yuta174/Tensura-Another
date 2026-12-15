# Tensura Another 0.1.31-rc1 | Amatsu and Sakanade
Development test build for Java 21, Minecraft Java 1.21.1, NeoForge 21.1.262, Tensura Reincarnated 2.0.1.5 and ManasCore 4.0.0.2. The tested base also used Architectury 13.0.8, GeckoLib 4.9.3, SmartBrainLib 1.16.7 and TerraBlender 4.1.0.8. Exact build inputs are listed in BUILD-DEPENDENCIES.sha256. No dependency JARs are bundled.

## Test installation
Use only a separate backed-up test profile. Back up the world, player data, previous JAR and settings while stopped. Place the same tensura-another-0.1.31-rc1.jar in mods on the dedicated server and every client. Keep only one copy of this mod ID. No QA probes are required for playing. Do not run the source archive as a mod.

**For the tested player lift**, set experimentalGravityPlayerLift = true in config/tensura_another-server.toml on the stopped server after generation. Restart. Leave normal flight validation enabled. The option defaults to false. The original velocity lift can disconnect players when this option is off. The opt-in uses genuine Levitation VI pulses, changes movement and can be affected by immunity or other effects. Test over safe terrain. For rollback restore the full backup including the save.

## Playing
Sneak and use a spyglass under Blindness with enough permanent magicule capacity (native acquisition cost 60,000 at default multiplier). A separate one-time starter chance defaults to 1%. Equip Sakanade in a Tensura ability slot. Cycle modes with the next-mode modifier and slot key. Sneak-activate Sensory for its suboptions. Cast without sneaking on an eligible target. Successful applications award native mastery. At 1,000 mastery and 2,000,000 or more current EP use Cognitive on a Vex actively targeting you with a living Evoker owner. Check the resulting Amatsu slot after awakening. See project/docs for detailed controls and inherited development notes.

## Changes from the Authority rollback
Preserves Authority Inversion. Includes Sakanade spyglass and unfinished-learner handling, awakening replacement checks, Causal expiry and callback revalidation, and experimental player Gravity Law. Mob gravity still uses native velocity updates. Source based on the combined draft f19fd650b872ac6472ce45f360efddb4cadf63e8db0360c20fa3d4af8f9c1c94. Production version updated for this test build. Test probes are compiled separately. No live server changes or publication.

## Rebuild
From the extracted root, use a clean directory and Java 21. Run python3 rebuild.py /path/to/cached-input-root with the exact modules, server/libraries and server/mods layout and hashes listed in BUILD-DEPENDENCIES.sha256. The script checks local inputs, compiles main and test code, runs standalone checks and builds a separate JAR. No downloads. The original Gradle files are retained as an alternative. Historical receipts in project/ refer to older builds.
