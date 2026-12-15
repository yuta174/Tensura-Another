# Permanent skill transfer and player combat rules

On Tensura Reincarnated 2.0.1.5, Usurper's Rob uses the native ray, capacity comparison and chance roll before reaching SKILL_PLUNDER. A successful grant precedes victim removal when native skill theft is enabled. The event can veto both operations. The 0.1.12-dev control reproduced a transfer between survival players with PvP disabled.

The shared listener now checks vanilla player combat policy for callbacks that report theft. It runs before optional Amatsu defense. With native theft disabled, the callback still permits the copy-only transaction under Manual. The native skill and its own activation costs and cooldowns remain in control. The optional defense checks the target's Authority restriction before spending magicules.

Two connected graphical clients using server-side native slot dispatch verified all five cases below. The fixture sets the native Rob chance to 100 percent and restores it afterward. It gives the target higher native maximum EP than the caster, as required by the base skill, with permanent Telepathy as the only eligible candidate.

| Case | Verified result |
|---|---|
| Absolute Defense | Preserves exact victim instance and denies attacker grant for 25,000 magicules. |
| PvP disabled, Manual | Preserves both skill inventories without a defensive charge. |
| PvP disabled and native theft disabled, Manual | Grants the caster a copy while the target keeps the exact original. |
| Same team with friendly fire off, Manual | Preserves both inventories without a defensive charge. |
| PvP allowed, native theft enabled, Manual | Removes victim's Telepathy and grants a distinct permanent instance to caster. Victim keeps Amatsu. |

A separate dedicated fixture verified a native region ban on Authority prevents the optional veto and its charge. The 211-check dedicated regression, fixture-free fresh-world startup and save, and two-client results are in evidence/robbery-*.txt.

## Candidate and writer audit

Usurper's Rob accepts eligible common, extra and copiable magic skills. Spearhead, Chosen One and Unyielding reject Ultimate-tagged skills in the inspected death-triggered transfer paths. Degenerate's hostile separation removes only common or extra skills. Intrinsic Possession's player control removes temporary skills. Its mob route can copy a permanent Ultimate into a temporary instance while killing the mob. Native filters and the Possession control are covered individually in the existing evidence. Permanent Ultimate removal by a foreign addon has not been exercised. Administrator removal and intentional skill replacement are outside this event.

For the two-client fixture, compile NetworkProbe.java and NetworkClient.java with networkprobe.mods.toml and launch a disposable server with -Dinversion.playerRobbery=true. Use player names SakanadeCaster and InversionTarget. Require all five MP-ROBBERY markers.
