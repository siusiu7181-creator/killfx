package com.killfx.config;


public enum CritEvent {
    ANY_HIT,
    PLAYER_HIT,
    MOB_HIT,
    PLAYER_KILL,
    MOB_KILL;


    public static CritEvent from(String name) {
        if (name == null) {
            return ANY_HIT;
        }
        try {
            return CritEvent.valueOf(name);
        }
        catch (IllegalArgumentException e) {
            return ANY_HIT;
        }
    }
}

