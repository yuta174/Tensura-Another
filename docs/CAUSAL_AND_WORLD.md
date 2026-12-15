# State Reversal and Inverted World in 0.1.4-dev

## State Reversal

State Reversal spends 250,000 current magicules to undo the newest eligible record. The queue holds 16 entries for up to 100 ticks. Teleport records retain only the latest native random teleport and require a loaded, unobstructed destination and an unchanged arrival position. For a debuff, record a successful native addEffect result with an eligible living source and an allowlisted effect. Require the exact active instance and a clean merge marker. A stronger in-place upgrade or a queued hidden effect invalidates the record. Allow the native removal event to veto or change the instance before taking payment. Run native post-removal handling after the committed removal. Earlier effect ticks, damage, energy and soul changes remain as independent committed consequences.

The fixture proved cancellation and insufficient resources preserve both state and payment. It exercised two same-tick hostile debuffs, distinct repeatable casts, preservation of a Speed buff, an in-place stronger Blindness upgrade and exclusion of self-sourced or unsourced effects. Slowness and Blindness were reversed in live server fixtures. Weakness, Poison, sourced Infinity Prison and Soul Drain use the same code and need individual reversal tests.

## Inverted World overlap

During each local query, keep eligible overlapping anchors in UUID order. Resolve the first valid instance on use. Release and out-of-range checks reveal a previously sampled runner-up immediately. Reopening a field requires its own membership scan even if the same player owns it. A field can still acquire new members on the next ten-tick update. Personal laws retain precedence. Two cast orders produced the same result in the fixture. The latest single-field query check used 64 added cows and recorded 0.048 ms median and 0.183 ms p95 across 100 synchronous dispatches after 20 warmups.

## Healing Rain and Vitality

The actual Healing Rain hands its identity to the native heal invocation. A successful post-event heal at a hostile eligible recipient inside an effective Vitality field converts the amount the recipient could actually gain into one magic-damage attempt. The damage still goes through the native pipeline. Track the generated DamageSource for the duration of the call so Vitality cannot immediately reconvert it. With ordinary healing, no rain identity is present. The fixture verified a 3-point conversion, a simultaneous independent heal, a nested independent heal from an event listener, a changed event amount, health capacity and release. This adapter covers Healing Rain, with other healing mechanisms left for verification.

## Runtime evidence

The final binary passed 144 dedicated-server assertions and was run in a fixture-free fresh world which started and saved cleanly. The same build ran with two graphical clients, which exercised Sakanade camera and movement, native mode paging, field flash and camera-shake recipient controls, and sound dispatch. The fixture transferred an existing Healing Rain between two connected claimants. Disconnecting the newest controller restored the earlier player. The remaining player released control back to the original owner. See evidence/causal-server.txt, evidence/causal-clean-start.txt and evidence/causal-multiplayer.txt. Physical mobile/controller and audio tests remain open.
