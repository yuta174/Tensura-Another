# Native Possession in 0.1.11-dev

Tensura Reincarnated 2.0.1.5 checks Possession eligibility, then invokes POSSESSION_EVENT before changing position, race and combat state or copying skills. A non-player target that reaches the last phase can die. Unlike multiple plunder candidates, the examined native copy path can copy an eligible permanent Ultimate from a mob with its own serialized state. The recipient's copy is marked temporary. Permanent Ultimate ownership is a separate operation.

Amatsu handles the native event. Optional defense checks the Authority mode region policy, a hostile living source, an authority contest, and the normal Manual preference before spending 50,000 current magicules. An already recognized source that carries a supported provenance record is handled before optional defense. Native target filters and the rest of the native Possession sequence remain authoritative.

The two-client fixture uses a connected player with real slot activation in spiritual form, and a wounded mob holding mastered Amatsu. On Absolute Defense, the mob stays alive with the exact original Ultimate instance, its account pays exactly 50,000, the attacker stays at the prior position in spiritual form, and the attacker has no Amatsu. Under Manual, the same native slot moves the attacker into the target position, exits spiritual form, kills the mob and grants a distinct temporary Amatsu instance. The original instance remains in the fixture's reference to the victim's storage. This verifies native body takeover and Ultimate-copy prevention. Permanent Ultimate theft and hostile takeover of an actual player are separate unverified paths.

The 209-assertion dedicated regression, fixture-free startup and clean save, and the connected player logs are included under evidence/possession-*.txt.

## Connected player target and PvP in 0.1.12-dev

On two connected graphical clients, Possession used Tensura's server-side native slot dispatch. The server fixture put the living attacker in spiritual form, aimed at a survival target four blocks away, and lowered the target's physical and spiritual health to satisfy the native eligibility check. The target had mastered permanent Amatsu and a temporary Telepathy instance. The server test invoked the native slot handler directly.

| Case | Expected state |
|---|---|
| Absolute Defense, PvP on | Pays 50,000 magicules once. Both original skill inventories, the attacker's position and spiritual form, and the target's flight permissions and body remain intact. |
| Manual, PvP off | Server denies before any body, skill or magicule mutation. |
| Manual, team friendly fire off | Server denies before any body, skill or magicule mutation. |
| Manual, unrestricted PvP | The attacker teleports, exits spiritual form and receives a distinct temporary Telepathy instance. The target survives in spiritual form with flight, loses temporary Telepathy, and keeps the exact permanent Amatsu instance. |

Version 0.1.11-dev passed the paid defense and successful Manual cases but failed the PvP-disabled case. The base skill checks possession eligibility and invokes its event without consulting vanilla's PvP policy. The addon now calls `ServerPlayer.canHarmPlayer` at the native possession event for distinct player participants. The policy guard precedes provenance and optional defense, so it also applies when the victim lacks Amatsu. It leaves non-player targets and self-target checks to Tensura's original rules.

The intrinsic route is covered by the runtime fixture. Bytecode inspection confirms the aspectual Possession spell delegates to the same writer and event. The spell's own cast and targeting path remains untested. The player control establishes temporary skill removal and acquisition. Native filters kept the permanent Ultimate out of the transaction, so this does not establish protection from arbitrary permanent Ultimate theft.

To replay, compile `verification/NetworkProbe.java` and `verification/NetworkClient.java` with the matching `networkprobe.mods.toml`. Use two clients named `SakanadeCaster` and `InversionTarget` on a disposable server started with `-Dinversion.playerPossession=true` and normal PvP enabled. The fixture temporarily disables PvP and restores the prior value, then creates and removes a temporary scoreboard team. Require all four `MP-PLAYER-POSSESSION-` markers. The verification sources are excluded from the gameplay JAR.
