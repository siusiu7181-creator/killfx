package com.killfx.gui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.particle.Particle;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class Tips {
    private static final Map<String, String> MAP = new HashMap<String, String>();

    private Tips() {
    }

    private static void put(String label, String desc) {
        MAP.put(label.toLowerCase(Locale.ROOT), desc);
    }

    static void attach(AbstractWidget widget, String label) {
        if (widget == null || label == null) {
            return;
        }
        String desc = MAP.get(label.toLowerCase(Locale.ROOT));
        if (desc != null) {
            widget.setTooltip(Tooltip.create((Component)Component.literal((String)desc)));
        }
    }

    static {
        Tips.put("Type", "Which kind of effect this is - particles, firework, lightning, shockwave, ghost, sound, etc.");
        Tips.put("Particle", "The particle shape used. Pick \"Colored Dust\" to tint it any colour you like.");
        Tips.put("Count", "How many particles to spawn per death.");
        Tips.put("Size", "How large the effect / particles are.");
        Tips.put("Spread", "Random spread around the death spot (blocks). Higher = wider scatter.");
        Tips.put("Speed", "Initial outward speed of the particles.");
        Tips.put("Gravity", "How strongly the particles fall (0 = float, higher = drop fast).");
        Tips.put("Opacity", "Overall transparency (1.0 = fully visible, 0 = invisible).");
        Tips.put("Colour", "Quick colour presets. For any colour, use the Red/Green/Blue sliders below.");
        Tips.put("Red", "Red amount of the tint colour (0-255).");
        Tips.put("Green", "Green amount of the tint colour (0-255).");
        Tips.put("Blue", "Blue amount of the tint colour (0-255).");
        Tips.put("Rainbow", "Cycle the colour through the rainbow over time.");
        Tips.put("Fly dist", "How far the ghost drifts outward from the death spot (0 = stays put).");
        Tips.put("Fly speed", "How fast the ghost flies outward (0 = no fly).");
        Tips.put("Face victim", "Ghost faces the way the victim's body was facing when it died (off = a random facing).");
        Tips.put("Opaque (solid)", "Render the ghost as a solid model instead of a see-through one.");
        Tips.put("Victim skin", "Ghost uses the victim's own skin (off = the default Steve skin).");
        Tips.put("Ghost rise", "How fast the ghost floats upward (blocks per second).");
        Tips.put("Ghost time", "How long the ghost stays before fully fading (seconds).");
        Tips.put("Ghost spin", "How fast the ghost rotates in place (degrees per second, 0 = none).");
        Tips.put("Ghost alpha", "Peak see-through-ness of the ghost (lower = more transparent).");
        Tips.put("Sound", "Which sound plays with this effect.");
        Tips.put("Volume", "How loud the sound is.");
        Tips.put("Pitch", "Pitch of the sound (lower = deeper, higher = squeakier).");
        Tips.put("Bolts", "How many lightning bolts strike at once (Smite-style multi-strike).");
        Tips.put("Screen flash", "Flash the sky white like a real lightning strike.");
        Tips.put("Wisp particles", "The faint particle puff emitted alongside the 3D ghost (turn off for model-only).");
        Tips.put("Effect enabled", "Turn this whole effect on or off within the preset.");
        Tips.put("Fires on", "Which kills trigger this preset - any death, only your kills, players only, etc.");
        Tips.put("Victim", "Which entities this preset reacts to - any, players, hostile mobs, passive, tamed.");
        Tips.put("Add", "Choose an effect type, then press + Add to stack it onto this preset.");
        Tips.put("Custom crit", "Master switch: replace the vanilla critical-hit particle with your own PNG.");
        Tips.put("Use vanilla (override)", "Keep the normal vanilla crit even while custom crit is enabled.");
        Tips.put("Replace crit hits", "Replace the white critical-hit particles.");
        Tips.put("Replace sweep attacks", "Replace the sweep-attack arc particles.");
        Tips.put("Replace enchant hits", "Replace the blue enchanted-hit particles.");
        Tips.put("When", "Which hits show the custom particle - any/player/mob hit, or only on a kill.");
        Tips.put("Texture", "The PNG (from config/killfx/crit/) used as the particle.");
        Tips.put("Random PNG each hit", "Pick a random PNG from the crit folder on every hit.");
        Tips.put("Lifetime (s)", "How long each custom crit particle lasts (seconds).");
        Tips.put("Rotation speed", "How fast each particle spins (degrees per second).");
        Tips.put("Random rotation", "Give each particle a random starting angle.");
        Tips.put("Glow", "Make the particle full-bright so it ignores world lighting.");
        Tips.put("Additive blend", "Glowy additive blending - bright and slightly see-through.");
        Tips.put("Trails", "Leave a short fading trail behind each particle.");
        Tips.put("Velocity multiplier", "Scales how fast the particles fly out.");
        Tips.put("Gravity multiplier", "How strongly particles fall (0 = float, higher = drop fast).");
        Tips.put("Upward velocity", "A constant upward push added to every particle.");
        Tips.put("Fade-out speed", "Shape of the fade over the particle's life (higher = stays opaque longer).");
    }
}

