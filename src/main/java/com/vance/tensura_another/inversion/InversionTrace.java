package com.vance.tensura_another.inversion;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Immutable branch of one server-observed interaction. Never accept traces from a client. */
public final class InversionTrace {
    public enum Relation { TRAJECTORY, TARGET, CONTROLLER, VITALITY, BENEFICIARY }
    private record Participation(UUID owner, Relation relation) {}
    private static final int MAX_TRANSFORMATIONS = 12;
    private final UUID root;
    private final UUID event;
    private final UUID parent;
    private final Set<Participation> path;

    private InversionTrace(UUID root, UUID event, UUID parent, Set<Participation> path) {
        this.root = root;
        this.event = event;
        this.parent = parent;
        this.path = path;
    }

    public static InversionTrace begin() {
        UUID id = UUID.randomUUID();
        return new InversionTrace(id, id, null, Set.of());
    }

    /** Only call at a verified creation edge, e.g. a registered on-hit child factory. */
    public InversionTrace child() {
        return new InversionTrace(root, UUID.randomUUID(), event, path);
    }

    /** An empty result requests neutralization of the disputed component. */
    public Optional<InversionTrace> invert(UUID owner, Relation relation) {
        var participation = new Participation(Objects.requireNonNull(owner), Objects.requireNonNull(relation));
        if (path.size() >= MAX_TRANSFORMATIONS || path.contains(participation)) {
            return Optional.empty();
        }
        var next = new HashSet<>(path);
        next.add(participation);
        return Optional.of(new InversionTrace(root, UUID.randomUUID(), event, Set.copyOf(next)));
    }

    public boolean exempts(UUID victim, boolean harmful) {
        return harmful && path.stream().anyMatch(step -> step.owner().equals(victim));
    }

    public UUID root() { return root; }
    public UUID event() { return event; }
    public Optional<UUID> parent() { return Optional.ofNullable(parent); }
}
