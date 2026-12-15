# Vector Reversal guidance in 0.1.8-dev

Tensura Reincarnated 2.0.1.5 updates a flying projectile's position from current velocity and then steers the next velocity toward its native homing target. Previously the three transfer modes redirected native homing toward the former owner, even when the player explicitly chose Attraction or aimed Redirection.

| Mode | Initial movement | Ownership | Native homing |
|---|---|---|---|
| Reflection | Reverse velocity | Transfer | Existing Fire Ball guidance and Echo guidance target the previous controller |
| Momentum | Reverse velocity | Preserve | Keep original target |
| Attraction | Move toward wielder | Transfer | Clear for supported native flying projectiles |
| Redirection | Follow wielder's aim | Transfer | Clear for supported native flying projectiles |

The server fixture measured actual positions and velocity after native ticks for all four modes. Attraction and Redirection retained their heading into the second tick. Separately, two Amatsu wielders transferred the same Fire Ball. Both participants received scoped protection, and the unmarked original shooter remained eligible for normal consequences. A repeat participant terminated the carrier.

The two-client test released a native Fire Ball, reflected it by slot, then invoked the native explosion near both connected players. The reflector kept a pre-existing two-tick camera shake. The adjacent control received fresh shake. The fixture temporarily made the control invulnerable to isolate camera shake from the health outcome. A separate end-to-end dedicated-server fixture advances the actual Fire Ball by native entity ticks before and after Vector activation. The ball travels toward the reflector, changes ownership in flight, then collides with and burns its former caster. The reflector retains health and stays unburned. The fixture drives ticks synchronously in a disposable level. The camera-shake recipient comparison still uses a separate explosion. Physical camera shake feel remains untested. Fire remaining in terrain has no projectile identity.

The 191-check dedicated run, the fixture-free startup and save, and the multiplayer run are recorded under evidence/vector-*.txt. The 0.1.7 starter acquisition client trace remains in evidence/starter-client.txt.
