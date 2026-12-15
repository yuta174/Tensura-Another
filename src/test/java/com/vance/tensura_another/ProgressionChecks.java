package com.vance.tensura_another;

public final class ProgressionChecks {
    public static void main(String[] args) {
        double threshold = 2_000_000;
        assert Progression.meetsEvolutionProgress(true, false, false, threshold);
        assert Progression.meetsEvolutionProgress(true, false, false, Math.nextUp(threshold));
        assert !Progression.meetsEvolutionProgress(true, false, false, Math.nextDown(threshold));
        assert !Progression.meetsEvolutionProgress(false, false, false, threshold);
        assert !Progression.meetsEvolutionProgress(true, true, false, threshold);
        assert !Progression.meetsEvolutionProgress(true, false, true, threshold);
        assert !Progression.meetsEvolutionProgress(true, false, false, Double.NaN);
        assert !Progression.meetsEvolutionProgress(true, false, false, Double.POSITIVE_INFINITY);

        Runnable unexpectedRollback = () -> { throw new AssertionError("unexpected rollback"); };
        assert Progression.finishReplacement(() -> false, () -> true, unexpectedRollback)
                == Progression.Replacement.COMMITTED;
        assert Progression.finishReplacement(() -> true, () -> false, unexpectedRollback)
                == Progression.Replacement.ABORTED;
        var learned = new java.util.concurrent.atomic.AtomicBoolean(true);
        assert Progression.finishReplacement(() -> true, learned::get, () -> learned.set(false))
                == Progression.Replacement.ABORTED;
        assert !learned.get();
        assert Progression.finishReplacement(() -> true, () -> true, () -> {})
                == Progression.Replacement.ROLLBACK_VETOED;
        var calls = new java.util.ArrayList<String>();
        var slot = new java.util.concurrent.atomic.AtomicReference<>(new Object());
        Object provisionalGrant = slot.get();
        Object independentGrant = new Object();
        var outcome = Progression.finishReplacement(
                () -> { calls.add("precursor read"); return true; },
                () -> { calls.add("grant read"); return slot.get() == provisionalGrant; },
                () -> { calls.add("rollback"); slot.set(independentGrant); });
        assert outcome == Progression.Replacement.ABORTED;
        assert slot.get() == independentGrant;
        assert calls.equals(java.util.List.of("grant read", "precursor read", "rollback", "grant read"));

        calls.clear();
        outcome = Progression.finishReplacement(
                () -> { calls.add("precursor read"); return false; },
                () -> { calls.add("grant read"); return false; },
                unexpectedRollback);
        assert outcome == Progression.Replacement.ABORTED;
        assert calls.equals(java.util.List.of("grant read"));

        System.out.println("18 progression assertions passed");
    }
}
