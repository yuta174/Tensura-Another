package com.vance.tensura_another;

public final class CausalWindowChecks {
    public static void main(String[] args) {
        assert CausalWindow.active(1, 99, 100);
        assert !CausalWindow.active(0, 99, 100);
        assert !CausalWindow.active(-1, 99, 100);
        assert !CausalWindow.active(1, 100, 100);
        assert !CausalWindow.active(1, 101, 100);
        assert CausalWindow.active(Integer.MAX_VALUE, Long.MAX_VALUE - 1, Long.MAX_VALUE);
        System.out.println("6 Causal window boundaries passed");
    }
}
