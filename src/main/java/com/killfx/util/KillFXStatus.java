package com.killfx.util;


public final class KillFXStatus {
    public static volatile boolean hookRegistered = false;
    public static volatile boolean callbackFired = false;
    public static volatile String context = "(no frame rendered yet)";
    public static volatile boolean modelBaked = false;
    public static volatile int ghostsSpawned = 0;
    public static volatile int deathMsgFired = 0;
    public static volatile String ghostDraw = "(no ghost rendered yet)";

    private KillFXStatus() {
    }
}

