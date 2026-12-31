package com.killfx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import com.killfx.client.DeathTracker;
import com.killfx.util.KillFXStatus;

public final class DeathMessageDetector {
    private static final String[] BY_FORMS = new String[]{" was slain by ", " was killed by ", " was shot by ", " was blown up by ", " was fireballed by ", " was pummeled by ", " was impaled by ", " was stung to death by ", " was squashed by ", " was obliterated by ", " was killed trying to hurt "};
    private final DeathTracker tracker;

    public DeathMessageDetector(DeathTracker tracker) {
        this.tracker = tracker;
    }

    public void onGameMessage(Component message, boolean overlay) {
        if (overlay || message == null) {
            return;
        }
        try {
            double z;
            double y;
            double x;
            TranslatableContents tc;
            String victimName = null;
            String killerName = null;
            boolean isDeath = false;
            ComponentContents contents = message.getContents();
            if (contents instanceof TranslatableContents && (tc = (TranslatableContents)contents).getKey() != null && tc.getKey().startsWith("death.")) {
                isDeath = true;
                Object[] args = tc.getArgs();
                if (args.length > 0) {
                    victimName = DeathMessageDetector.plain(args[0]);
                }
                if (args.length > 1) {
                    killerName = DeathMessageDetector.plain(args[1]);
                }
            } else {
                String[] vk = DeathMessageDetector.parseLiteral(message.getString());
                if (vk != null) {
                    isDeath = true;
                    victimName = vk[0];
                    killerName = vk[1];
                }
            }
            if (!isDeath || victimName == null) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) {
                return;
            }
            String localUser = mc.player.getScoreboardName();
            String localDisplay = mc.player.getName().getString();
            boolean localKill = killerName != null && (DeathMessageDetector.eq(killerName, localUser) || DeathMessageDetector.eq(killerName, localDisplay) || DeathMessageDetector.contains(killerName, localUser));
            Player victim = DeathMessageDetector.findPlayer(victimName);
            if (victim == null && !localKill) {
                return;
            }
            if (victim != null) {
                x = victim.getX();
                y = victim.getY();
                z = victim.getZ();
            } else {
                float yaw = (float)Math.toRadians(mc.player.getYRot());
                x = mc.player.getX() - Math.sin(yaw) * 2.5;
                y = mc.player.getY();
                z = mc.player.getZ() + Math.cos(yaw) * 2.5;
            }
            ++KillFXStatus.deathMsgFired;
            this.tracker.onDeathMessage(x, y, z, (LivingEntity)victim, victim != null ? victim.getId() : -1, localKill, true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Player findPlayer(String name) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || name == null) {
            return null;
        }
        for (Player p : level.players()) {
            if (!DeathMessageDetector.eq(name, p.getScoreboardName()) && !DeathMessageDetector.eq(name, p.getName().getString())) continue;
            return p;
        }
        return null;
    }

    private static String[] parseLiteral(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        for (String f : BY_FORMS) {
            int i = s.indexOf(f);
            if (i <= 0) continue;
            String victim = DeathMessageDetector.lastToken(s.substring(0, i));
            String killerPart = s.substring(i + f.length());
            int using = killerPart.indexOf(" using ");
            if (using >= 0) {
                killerPart = killerPart.substring(0, using);
            }
            String killer = DeathMessageDetector.lastToken(killerPart);
            if (!DeathMessageDetector.isName(victim) || killer.isEmpty()) continue;
            return new String[]{victim, killer};
        }
        return null;
    }

    private static String lastToken(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        int sp = t.lastIndexOf(32);
        return sp >= 0 ? t.substring(sp + 1).trim() : t;
    }

    private static boolean isName(String s) {
        if (s == null || s.isEmpty() || s.length() > 24) {
            return false;
        }
        for (int i = 0; i < s.length(); ++i) {
            boolean ok;
            char c = s.charAt(i);
            boolean bl = ok = Character.isLetterOrDigit(c) || c == '_' || c == '.' && i == 0;
            if (ok) continue;
            return false;
        }
        return true;
    }

    private static String plain(Object arg) {
        if (arg instanceof Component) {
            Component c = (Component)arg;
            return c.getString();
        }
        return arg == null ? null : arg.toString();
    }

    private static boolean eq(String a, String b) {
        return a != null && a.equalsIgnoreCase(b);
    }

    private static boolean contains(String haystack, String needle) {
        return haystack != null && needle != null && !needle.isEmpty() && haystack.toLowerCase().contains(needle.toLowerCase());
    }
}

