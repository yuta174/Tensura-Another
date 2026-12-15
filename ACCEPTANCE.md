# Conflict acceptance cases

These are test specifications unless marked executed in TEST_RESULTS. Each assertion must be checked against server state, ideally from two clients as well as the server.

| Case | Required observations |
|---|---|
| A. Two reflectors | On one branch A then B may redirect; a repeat of A's same relation terminates the dispute. Both are exempt from harmful descendants. A third bystander still obeys PvP/region permissions. The original projectile UUID remains unique. |
| B. Competing domain leases | Expire the lower lease first, then the upper. Effective control stays with upper until expiry and finally returns to the eligible original owner. Reversing expiry order exposes the remaining lower lease. Never restore an offline controller blindly. |
| C. Retaliation chain | Carry a verified root across creation of the retaliation entity, explosion and cloud. Remove each edge adapter in turn to expose its coverage gap. An independent cast by the retaliator must still hit under Manual. |
| D. Vitality loop | Mark converted healing as the replacement of the same component. Preserve independently initiated healing in the same tick. Dispatch at most one terminal health mutation and charge once per responding authority. |
| E. Reversed drain followed by absorption | Debit, credit and overflow handling must agree on a representable amount. Stage reservations before invoking callbacks. A full recipient, partial cancellation or duplicated callback cannot mint value. Never reverse GainType.NONE by creating a fictitious beneficiary. |
| F. Mixed attack | Health, soul state and debuff are separately observable components with one root. Cancelling health alone earns no claim for the others. Check all three and unrelated simultaneous damage. |
| G. Theft of the Ultimate | Read ownership before the transfer. Deny both removal and attacker grant as one operation. Include a caller that bypasses SKILL_PLUNDER; classify unsupported until its actual writer is intercepted. |
| H. Concurrent seal | Mode paging, domain occupancy and active-field selection cannot change the ownership check used by automatic defense. A lost contest must not silently release unrelated maintained effects. |
| I. Disconnect | Discontinue ongoing field upkeep and leases. Immutable protection travels with previously launched recognized descendants until that interaction ends. Release transient per-session data. |
| J. Delayed hostile projectile | An independent projectile created before acquisition gets current automatic-defense eligibility on impact. It does not inherit sovereign status merely because the victim now has the skill. |
| K. Skill loss after reflection | A successfully marked projectile retains its controller exemption for its lifetime. Losing the skill disables interception of unrelated new attacks. Persist only authentic attached metadata on reload. |
| L. Same caster, same tick | Start distinct roots for separate actions even when attacker, victim, skill and tick all match. Root IDs alone cannot distinguish separate siblings when only one sibling was reflected. Test branch-level derivation. |
| Extra: incarceration plus flight | After liberation, allow ordinary flight permissions and AI to decide whether flight resumes. Do not unconditionally grant flight or overwrite a subsequent legitimate player input. |
| Extra: partial plunder | Source method can learn a temporary skill without removing it from the victim. Test both players' collections and grant duration. A denied copy is neither theft recovery nor permanent acquisition. |
| Extra: causal healing after intervening healing | Record outstanding reversible loss, allocate subsequent restoration once, and reject rewind on expired or spent entries. A pre-hit health snapshot would erase legitimate later changes or restore the same loss twice. |

## Regression gates before release

Require the two actual skills in a native slot, legitimate acquisition and evolution, user input on a connected client, a dedicated server with both mods, lifecycle cleanup and a tested fault case for each compatibility claim. The verification fixture injects a target for the narrow native-hook tests. It does not fulfill these release gates.
