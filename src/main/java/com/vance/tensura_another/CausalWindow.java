package com.vance.tensura_another;

// Only finite, positive durations can enter the ailment history.
final class CausalWindow {
    private CausalWindow() {}

    static boolean active(int duration, long now, long expiry) {
        return duration > 0 && now < expiry;
    }
}
