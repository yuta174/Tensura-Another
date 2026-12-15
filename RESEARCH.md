# Amatsu-Mikaboshi integration checkpoint

The shared workspace contained Tensura Reincarnated and a previously assembled NeoForge runtime. The Tensura Another Gradle project, mod entry point, BeetleEntity source and local uncommitted work were unavailable. Work here is limited to independently mergeable code, dependency investigation and an isolated server fixture. There is no release build, mod version assignment or installation procedure at this stage. Never install the verification fixture on a gameplay server. It installs a synthetic protection policy for test entities.

## Binary evidence

| Dependency inspected | Exact identity |
|---|---|
| Tensura | 2.0.1.5, SHA-256 e89a4c8d3c67082ce4c21e8f0bf53098cf4cccf1b26499aa1ebb7b38b5540549 |
| ManasCore | 4.0.0.2, SHA-256 29c4bbdb2ff97518a655d189cb94fdca1f8807380e93c27d260bd75a188a508d |
| Test runtime | Minecraft 1.21.1, NeoForge 21.1.262, Java 21.0.13 |
| Test classpath | Included Architectury 13.0.8, GeckoLib 4.9.3, SmartBrainLib 1.16.7 and TerraBlender 4.1.0.8 |

### Native controls and progression

PredatorSkill#getModes returns five. Its mode IDs correspond to Predation, Analysis, Stomach, Mimicry and Isolation. nextMode accepts reverse cycling. In Predation, onPressed reads entity.isShiftKeyDown(), changes blockMode in the specific ManasSkillInstance tag, calls markDirty and uses the action bar for feedback. canIgnoreCoolDown makes an exception for this selector. A Shift subfunction can therefore follow a real native precedent. The physical Alt binding and client controller dispatch need separate inspection. A server method accepting a mode does not establish which client key triggered it.

GluttonySkill has seven modes. It handles onHeld and onScroll. Scrolling changes range on its tagged instance, capped according to mastery. TensuraSkill#getAcquiringMagiculeCost distinguishes temporary and negative-mastery instances from permanent learned instances. getMagiculeCost and isOutOfEnergy handle activation separately. An addon charging permanent capacity in both its evolution callback and the acquisition path risks charging twice. Inspect the actual acquisition caller before enabling evolution.

### Consequences and compatibility

| Native path | Observed behavior | Integration status |
|---|---|---|
| PredatorMistProjectile#hitEntity / devourTarget | Calls the beam superclass before invoking its living-target devour logic on a qualifying hit. Death branches can involve EP, copied skills and item storage. | Inspected. No full attack encounter tested. |
| PredatorMistProjectile#devourRandomSkill / devourAllSkills | Raises SKILL_PLUNDER before the attacker's learnSkill. The random list removal operates on a local candidate list. Native canDevour normally filters Ultimate-tagged skills. | Callback adapter compiled and exercised directly. No ownership transfer or deletion test. |
| EnergyHelper#drainEnergy | Checks native immunity and enchantment reduction, then raises ENERGY_DRAIN_EVENT before mutations. The event supplies victim, optional attacker, drain and gain types, amount and percentage flag. Callers may do further work. | Veto adapter implemented. See runtime observations. No inverted transfer implemented. |
| InfinityPrisonSkill#onPressed, mode 0 | Uses INFINITE_IMPRISONMENT, through TensuraMobEffect.addEffect(target, prison, entity, this, mode). Mode 1 opens spatial storage. | Self-liberation adapter implemented and tested on the real effect. No domain takeover claimed. |
| InfiniteImprisonmentEffect#applyEffectTick | Reads effect source, drains 500 × (amplifier + 1) current magicules per eligible tick with GainType.NONE, and disables supported flight. Interval is every ten remaining-duration ticks. | Releasing the effect leaves unrelated effects intact. Retroactive energy refunds and flight re-enabling are excluded. |
| Gluttony corrosion, Greed, custom domains, soul damage/death | Separate code paths. | No defensive coverage established. |

## Implementation decisions

Use mechanic-level callbacks for transactions and specific adapters for effects with unique state. A damage listener alone cannot cover the independently verified skill-learning and resource writes. Implementing exclusively per skill would repeat permission, recursion and accounting checks across attacks. A central resolver can decide what to do, but only each verified adapter knows whether it can block *all* mutations or only a single component.

InversionTrace creates independent roots and immutable transformation branches. A child inherits only its actual parent's successful controllers. A sibling rooted before the reflection does not inherit that reflection. The pair of controller and relationship may transform once per branch. A second controller can contest the same relationship. The capacity bound contains unusually long chains of distinct authorities. An exhausted or repeated transformation returns empty, requiring the caller to neutralize only the disputed component. Server producers must attach delayed children explicitly. The class alone cannot discover a retaliation, persist an entity or prevent repeated delivery of the same callback. Separate commit-once processing for costs, mastery and effect delivery remains necessary.

The native drain and plunder events do not carry an inversion root. A victim UUID or a recent attacker match cannot substitute for it. The test fixture injects an explicit target decision to exercise veto semantics. Production integration must distinguish ordinary independent hostility, successful causal descent, skill retention, alliances and voluntary transfers. A null attacker does not establish hostility.

For overlapping domain claims, retain the original controller and time-bounded overrides separately. Resolve valid contenders deterministically, preserving the incumbent on ties. Resolve again on release rather than blindly writing a saved former controller. A genuine Hijack adapter must change targeting, access and benefit permissions of the original construct and restore them individually. Infinity Prison's observed status application is a good Liberation test, but provides no evidence of such a domain model.

Reject automatic refunds for effects with GainType.NONE. A prison drain has no native beneficiary to reverse. Prevention is meaningful here. Artificially crediting the prisoner or subtracting a balance from an unrelated source would invent a transfer. As an additional contextual application, let a successful domain inversion reverse the direction of a one-way gate only when the adapter supplies source and destination permissions. No global teleport hook should infer this rule.

## Resuming in the actual repository

1. Inspect the repository status, wrapper, declared loader, dependencies and existing mod startup without disturbing uncommitted files. Reuse its registrations and metadata. Compare the local dependency hashes above.
2. Bring in the two production Java files and trace checks. Keep the standalone verification fixture out of release sources. Register the native hooks once after building the real owner/hostility/contest policy. The callbacks are global.
3. Verify native registry, skill slots, client key dispatch, per-instance serialization and acquisition/evolution callback ordering. Implement and runtime-test Sakanade through those native entry points before connecting the Ultimate.
4. Exercise Predator from activation through targeting and actual ownership/accounting state. Include an unrelated simultaneous attack. Run tests with automatic defense off and a verified reflected branch. Audit each other skill independently.
5. All seven active modes, skill registration, natural evolution, client presentation, full server policy, addon integrations, player networking, release packaging, in-game gameplay evaluation and performance measurement remain outstanding. No global completion or performance claim is justified.

### Additional soul-path evidence

MercilessSkill#onHeld mode 0 checks target health, relative max EP or fear, creates a SOUL_CONSUMED damage source with dodge bypass, and calls hurt for ten times target maximum health. Its onDamageEntity callback with mode 1 slotted instead applies a sourced SOUL_DRAIN effect after its energy check. These provide two distinct future tests: intercept immediate typed damage and separately intercept the sourced debuff, then inspect downstream soul state. No soul protection was runtime verified.
