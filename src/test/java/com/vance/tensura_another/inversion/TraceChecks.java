package com.vance.tensura_another.inversion;

import java.util.UUID;

public class TraceChecks {
    public static void main(String[] args) {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        var incoming = InversionTrace.begin();
        var reflected = incoming.invert(a, InversionTrace.Relation.TRAJECTORY).orElseThrow();
        var secondary = reflected.child().child().child();
        assert secondary.exempts(a, true);
        assert !secondary.exempts(a, false);
        assert !incoming.child().exempts(a, true);
        assert !InversionTrace.begin().exempts(a, true);
        assert !secondary.exempts(b, true);
        assert reflected.root().equals(secondary.root());
        assert reflected.parent().orElseThrow().equals(incoming.event());
        assert !reflected.child().event().equals(reflected.child().event());
        var counter = secondary.invert(b, InversionTrace.Relation.TRAJECTORY).orElseThrow();
        assert counter.exempts(b, true) && counter.exempts(a, true);
        assert counter.invert(a, InversionTrace.Relation.TRAJECTORY).isEmpty();
        assert counter.invert(a, InversionTrace.Relation.BENEFICIARY).isPresent();
        var path = incoming;
        for (int i = 0; i < 12; i++) {
            path = path.invert(UUID.randomUUID(), InversionTrace.Relation.TARGET).orElseThrow();
        }
        assert path.child().invert(a, InversionTrace.Relation.CONTROLLER).isEmpty();
        System.out.println("12 trace assertions passed");
    }
}
