package com.killfx.util;


public final class AttackTracker {
    private static volatile int lastTargetId = -1;
    private static volatile long lastTargetTimeMs = Long.MIN_VALUE;

    private AttackTracker() {
    }

    public static void record(int entityId) {
        lastTargetId = entityId;
        lastTargetTimeMs = System.currentTimeMillis();
    }

    public static boolean recentlyAttacked(int entityId, long withinMs) {
        return entityId == lastTargetId && System.currentTimeMillis() - lastTargetTimeMs <= withinMs;
    }
}

