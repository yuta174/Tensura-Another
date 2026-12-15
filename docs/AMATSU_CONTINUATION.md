# Amatsu-Mikaboshi

## Ownership and Synthetic Mammon in 0.1.27-dev

- **Authority defense** can contest native Dominate and TR Nightmare 1.0.6.6 Synthetic Mammon’s Overwrite Loyalty for 25,000 magicules. Defense runs after the attacker pays and before the cast can set temporary ownership or apply Mind Control.
- **Causal defense** can preserve spiritual health against Synthetic Mammon’s Soul Plunder and Steal Life for 50,000 magicules. Efficient permits nonlethal loss. Manual leaves the original attack available, including when aimed at the caster’s own subordinate. If another defense vetoes the lethal hit, the execution preserves the victim’s prior spiritual health.

## Beelzebuth Soul Steal in 0.1.26-dev

**Causal defense** can contest Beelzebuth's Soul Steal mode in TR Nightmare 1.0.6.6 for 50,000 magicules. Each target resolves separately. The native cast still chooses who is weak enough to consume. Manual leaves that lethal branch available.

## Anti-Skill and Soul Destruction in 0.1.25-dev

- **Authority defense** can contest Tensura's Anti-Skill contact suppression for 25,000 magicules. On success, the wielder keeps existing effects that the native cast would have stripped. The original melee attack continues to resolve normally. Manual leaves both suppression and effect removal to Tensura.
- **Causal defense** can contest TR Nightmare 1.0.6.6 Tantalus Soul Destruction before it kills a subordinate. A successful contest costs 50,000 magicules. Each target resolves separately. Only a committed death can award that target's souls or make its eligible skills available to copy. Manual preserves a valid native sacrifice.

## Rewinding Disintegration and resisting Chrono Lock in 0.1.24-dev

- **Causal → State Reversal** records the relocation performed by Luminous’s initial Disintegration cast in NEB 2.0.0.3 and actual movement from the native field’s recurring pull. It also records the freshly applied Movement Interference from those same writers. Each successful rewind costs 250,000 magicules and consumes one record. The initial movement and status are separate. A later position change or merged status invalidates the affected record, and a field still covering the target may pull them again.
- **Temporal Authority defense** responds to Nightmare’s targeted freeze writer before it stores the freeze, resets movement, or applies a player lock. A successful contest costs 25,000 magicules. Native immunity has priority. Manual keeps native behavior. This shares the temporal rules with Stopped World, which stores its paid exemption on a pulse. Chrono Lock and the Arcane Dragon Lord’s native time stop were both verified on TR Nightmare 1.0.6.6.

## Disintegration in 0.1.23-dev

**Authority → Hijack** can take over the combat targeting and damage credit of a native Disintegration field for 150,000 magicules. The original caster remains its stored owner, and its position, timer, and traversal behavior keep their native values. While the claim holds, the field leaves the controller untouched and evaluates other living targets using the controller's PvP, allegiance, and region rules. Release restores the native targeting and attribution. Causal support for the initial movement and recurring effects was added in 0.1.24-dev.

Luminous in NEB 2.0.0.3 spawns the field with zero configured damage. The server test verifies her real field's delayed movement lock and separately enables the base field's native damage path for validation.

## Barrier and direct drain coverage in 0.1.22-dev

- **Authority → Hijack** can lease the damage defenses of Tensura's native Ranged Barrier. The claimant's native physical resistance and owner-based break rules apply for the existing 200-tick lease. The original caster retains placement, traversal and the native dismissal controls.
- **Energy Reversal** prevents hostile native permanent-capacity writes for MAX_AURA, MAX_MAGICULE and MAX_EP. It also prevents TR Nightmare's Memory End Requiem from subtracting current aura and magicules directly. Requiem retains its native activation cost and cooldown.
- **Spiritual defense** responds to the direct spiritual loss from TR Nightmare's held Seduction. A successful defense charges 50,000 magicules and prevents the charm that depends on that same loss. Native Manual behavior is preserved.

## Shared inversion paths in 0.1.21-dev

- **Absolute Defense** reflects eligible native flying spells when their server-side collision reaches Amatsu. A successful automatic reflection costs 5,000 magicules. The projectile resumes movement on its new trajectory on the next tick.
- **Law & Rule Reversal → Energy** reverses current magicule, aura, and combined EP drains sent through Tensura's native energy writer. Combined EP is two current-pool operations. Hostile no-gain drains of those pools are canceled. Credits stay within each pool's capacity. The Asmodeus on-hit energy drain from TR Nightmare 1.0.6.6 uses this path.
- **Causal Reversal → State Reversal** can remove freshly sourced finite vanilla harmful statuses, including a projectile-sourced status if its living attacker is identifiable. Other suitable effects can opt in via the `tensura_another:reversible_ailments` mob-effect tag. Normal source eligibility, recent-effect, merge, and removal-veto checks apply.
- **Temporal Authority defense** can exempt the wielder from an eligible hostile Nightmare Stopped World pulse for 25,000 magicules. A pulse charges once for the wielder. Manual uses native freeze behavior. Other entities still follow the pulse's native rules. The adapter targets TR Nightmare 1.0.6.6.

## Nightmare's ricochet volleys in 0.1.20-dev

When an Amatsu wielder releases Breaker or Abaddon's bouncing Aura Bullet volley, each launched bullet carries its own original protection. **Vector Reversal → Reflection** can reverse an eligible projectile and transfer that bullet to the new controller. A native ricochet preserves the projectile identity, its native damage scaling, and the protection for both participants. Other bullets from the same volley keep their own ownership and protection. The additional launch adapter activates only on TR Nightmare 1.0.6.6.

On the dedicated server, reflected Breaker and Abaddon shots bounced off a stone wall, passed the protected original caster unharmed, and damaged an unprotected target behind them. The test used the distributed 0.1.20-dev JAR. A follow-up with server-side survival players verified that PvP off rejects Reflection for free. With PvP on, each reflected shot spared its original caster and dealt its native damage to a third player.

## Tensura Plunder and TR Nightmare in 0.1.18-dev

Tensura Plunder 6.0.0's Usurper copy and Rob paths use the same existing plunder-event defense. When Plunder allows eligible Ultimate skills, Absolute Defense can spend 25,000 magicules to stop the gain or removal. Manual keeps the native addon outcome.

TR Nightmare 1.0.6.6 Memory Seal uses a different writer. Amatsu now checks before Nightmare removes the original skill or places it in its sealed storage. A successful automatic defense costs 25,000 magicules. Manual preserves Nightmare's native seal and expiry behavior. The adapter activates only for the stated Nightmare build. Nightmare's Tensura Utils is needed in the Nightmare test installation.

## Acid Rain and TRBeyond in 0.1.17-dev

**Authority Inversion → Hijack** can claim native Acid Rain for 150,000 magicules. While claimed, the same field applies damage and Fatal Poison according to the effective controller's PvP, allegiance, and region rules. Its location continues to follow the original native anchor. Releasing control restores the original damage exemption. Existing poison instances expire according to their native durations.

**Causal Reversal → State Reversal** can undo committed Stellar Mimic pulls in the local TRBeyond Reforged 0.5.5-alpha-port2 build. Only the supported teleport writers contribute history. The return costs 250,000 magicules, affects the victim's position, and consumes the recent displacement record. Native damage and coin drain retain their own outcomes. Later independent movement invalidates a recorded return. Other versions of TRBeyond load without this targeted adapter.

### Permanent skill transfer integration

A hostile skill writer that already invokes Tensura's `SKILL_PLUNDER` event uses the existing listener. A writer that changes ManasCore inventories directly can call `com.vance.tensura_another.Defense.blocksSkillTransfer(victim, attacker, removesOriginal)` once before it changes either inventory. When the call returns true, skip the whole transfer. A successful automatic defense can charge 25,000 magicules. The calling addon owns skill eligibility, rollback for its writes, and the remaining transaction when the call returns false. Copy-only and removal transactions use the same policy as the native event.

## Authority Reversal in 0.1.16-dev

Use **Authority Inversion → Reversal** when an eligible hostile living source has placed Infinity Prison on you. For 50,000 magicules, a successful cast frees you and places a prison lasting up to 200 ticks on that source. The resulting effect lists you as its source and can be removed with Release. If removal or reapplication is vetoed, the original seal stays in place and the wielder keeps their magicules. If another listener installs an independent seal during the transfer, that seal is preserved. The native contest and restrictions apply.

An Authority ban at an Inverted World anchor blocks new claims and ends temporary leases there. The original anchor regains control and the field can continue where World mode is allowed. Lifting the Authority ban allows new claims.

## Authority and Causal in 0.1.15-dev

Use **Authority Inversion → Hijack** within range of a supported hostile field. Healing Rain and ordinary Holy Field use the same lease rules. A qualifying cast costs 150,000 magicules and lasts 10 seconds. An earlier qualifying lease can resume when a later claimant releases it or leaves. The Holy Field redirects its native suppression and traversal checks to the current controller. A claimed field respects the current controller's PvP, allegiance, and target-region rules. Its already-applied effects expire on their native timers. Hinata's boss-owned Holy Field retains its native controller.

Suppressor's **Spatial Blockade** is now a native seal recognized by automatic Authority defense. The normal contest, 25,000 magicule cost, region rules, and Manual preference apply. **Causal Reversal → State Reversal** can remove a fresh, sourced Blockade for 250,000 magicules. If Suppressor's Swap commits, the targeted wielder can restore their own earlier position for the same cost while it remains valid. The source keeps their later position, and the return consumes its record.

State Reversal additionally recognizes sourced Wither, Mining Fatigue, Hunger, Levitation, Darkness, and Tensura Fragility. It removes only the original unmerged effect instance. Liberation checks the native removal veto before charging 25,000 magicules. A recursive request on the same pending effect cannot charge or remove it again.

## Vector in 0.1.15-dev

The two native Battlewills **Magic Bullet** and **Maximum Magic Bullet** are supported by Vector. Reflection keeps the projectile identity and blast size while transferring control and reversing velocity. The carrier's protection covers collision eligibility, explosion damage and knockback, and the projectile's native camera-shake recipient selection. A genuine launch by an Amatsu wielder carries that wielder's protection, including after later skill loss. The known behavior applies to the supported carrier and its native explosion.

## Remaining release checks

Additional foreign domains and skill writers require their own compatibility tests. The direct Ultimate transfer is verified with the separately packaged test writer. A gameplay addon's independent inventory writer must emit the native event or use the opt-in decision to receive this behavior. Other forced-movement and persistent status writers remain open. Project Cosmic Fear is paused while Amatsu completion work continues.
