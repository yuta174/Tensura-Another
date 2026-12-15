# Tensura world restrictions

Tensura Reincarnated 2.0.1.5 reads world restrictions from the overworld's storage. At activation, the native code compares each rule's dimension, bounding box, skill and mode to the casting player. Amatsu's continuous field and later teleport destination need their own checks because those positions can change after activation.

The addon uses the native restriction instances and reads the current rules on every relevant check. Inverted World ignores targets inside a World-banned region. If the anchor crosses the boundary, the field stops applying immediately and closes on the next upkeep update before charging. A previously closed field needs a fresh cast after the anchor leaves. A World ban does not disable Law mode. Native ownership, visibility and PvP checks still apply.

The dedicated fixture creates a real cuboid rule through Tensura storage in a disposable world. It checks caster and recipient crossings, unchanged resources on rejected casts and upkeep, and reopening. It checks targeted Perception before payment and Causal return independently at a banned destination. Removing the relevant ban permits the same native cast or saved return. Evidence is in evidence/regions-server.txt.

Additional repository guards cover held casts, personal laws, causal negation, selected Authority interactions and projectile interception. These compile and passed the general regression suite. Targeted tests for each guard, boss arena policies, independent region mods, and delayed consequences from earlier casts remain open. Intrinsic Sovereign Exemption still recognizes previously marked attacks. Zone configuration does not retroactively remove applied potion effects.
