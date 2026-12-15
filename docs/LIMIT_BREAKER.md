# Limit Breaker

Limit Breaker is a Tensura Unique Skill with one active mode, Combat Analysis. Operators can grant it and set its mastery through Tensura's existing commands. Use your player name in place of `@s` when running these from the server console.

```mcfunction
/tensura edit ability grant @s tensura_another:limit_breaker
/tensura edit ability mastery @s tensura_another:limit_breaker max
```

Equip Limit Breaker in a native ability slot. Aim at a hostile, eligible living target within 24 blocks and press the slot's usual key. A successful cast costs 5,000 current magicules and starts a 20-second cooldown. The action bar shows the analyzed target, its current and maximum health rounded up, and the focus duration.

| | Base | Mastered |
|---|---:|---:|
| Focus duration | 12 seconds | 15 seconds |
| Maximum reduction | 30% | 40% |

Reactive Adaptation learns from health damage you actually take during focus. The first qualifying hit lands at full strength. Each hit prepares 10 percentage points of reduction against the next hit of the same damage type from the selected opponent. When that opponent changes damage types, the next qualifying hit establishes a new pattern. Hits from another attacker leave the learned pattern intact. Direct attacks and owned projectile damage qualify. Explosions, invulnerability-bypassing damage, and hits with no living attacker leave the pattern intact. Tensura region restrictions and Minecraft combat eligibility apply at both endpoints.

Focus expires on its timer and is cleared upon logout or dimension change. The skill instance has to remain in native skill storage for mitigation to apply. Focus and its learned hits are held in memory for the cast. The Unique Skill itself uses native skill storage and command mastery.

This development build starts the Cosmic Fear implementation with Combat Analysis and Reactive Adaptation. The subsequent techniques and evolution are tracked in [COSMIC_FEAR_QUEUE.md](COSMIC_FEAR_QUEUE.md).
