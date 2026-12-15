# Sovereign Exemption and Tensura's Magic Landmine

**Runtime**: Tensura Reincarnated 2.0.1.5, Minecraft Java 1.21.1, NeoForge 21.1.262, ManasCore 4.0.0.2. This adapter targets the native MAGIC_FULL variant. Its explosion takes the form of a MagicExplosion entity with a 50-tick lifetime.

| Native producer / writer | Intervention and scope |
|---|---|
| `MagicLandmineEntity.hurt(DamageSource,float)` calls `trigger()` after `targetNotAlly` | Copy provenance from the particular direct attack into the mine only at the successful trigger branch. A timed or proximity trigger by itself establishes no relationship to earlier attacks. |
| `MagicLandmineEntity.trigger(double,double,double)` calls `Level.addFreshEntity` | Copy the mine's lineage into the spawned field. Preserve its native owner, damage, secondary damage, skill, cost metadata and lifetime. |
| `MagicExplosion.canHitEntity` | Exclude a protected recipient before the native damage writer for this carrier. The field continues to evaluate other entities. |
| `MagicExplosion.hitTarget(boolean)` | Guard the separate unsourced `ServerPlayer.addEffect(MobEffectInstance)` call for FLASHED_BLINDNESS. The server retains the exact field object at this call. Two actual connected players were exposed to the same field. The control received the flash and the protected player did not. |
| `EnergyHelper.drainEnergy` with the field as direct source | The existing source-bearing drain veto reads the field's lineage. The fixture explicitly calls this API. MAGIC_FULL does not automatically drain magicules merely because its stored cost metadata is nonzero. |
| Secondary motion | The fixture measures unchanged wielder velocity in the field. Independent evidence for active blast knockback uses the End Crystal case. The field's camera-shake call selects players using Tensura's recipient-predicate overload. It leaves any pre-existing shake intact. Terrain updates remain world mutations. |

Allegiance is evaluated on impact against online, same-level participants in the branch. A newly assigned native subordinate is protected. The identical delayed carrier can drain that subordinate after the native ownership changes. The original caster's UUID remains protected after skill loss.

## Acceptance route and controls

In the dedicated-server fixture a native Reflector is given a four-point Echo charge. Manas slot activation discharges it. Before its impact the original shooter learns Amatsu, selects Retaliation and continues holding Reflector in the slot. Vector transfers the incoming projectile; the actual flying projectile tick, bounding-box collision and native hurt pipeline cause Retaliation. Its replacement Echo travels into a MAGIC_FULL mine owned by a third actor. The native mine discards itself and creates exactly one damaging MagicExplosion. The wielder enters after the field begins. An unrelated living subject takes damage; the wielder keeps health and velocity. A second normal Reflector discharge from the same shooter is independently marked for that shooter and hits the first wielder that same server tick.

The fixture drives native projectile and field ticks synchronously to keep same-server-tick identity under test. No caller supplies a parent ID or invokes the impact callback in this case. It uses a seeded native Echo charge and resets the testing slot cooldown to permit the second deliberate discharge. Full Counter is on cooldown in the Retaliation scenario so it cannot legitimately intercept the first impact earlier. The two-player flash/shake fixture exercises the mine's real hurt entry and actual field ticks separately.

A first run with native piercing enabled produced three retaliation projectiles and three debits from one piercing carrier crossing the same defender. The fix keeps a per-carrier receipt keyed by victim UUID and registered damage type. Duplicate contacts for that response are terminal without another charge or child. A new transformation clears the carrier's receipts. Receipts are stored separately from the lineage passed to a new child. Above 32 distinct receipts, further contacts receive normal incoming damage processing without creating more automatic retaliation responses. Unknown damage-type identities do not enter this mechanism.
