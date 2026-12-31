package com.killfx.sound;

import net.minecraft.client.sounds.JOrbisAudioStream;

import com.killfx.util.KillFX;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

public final class CustomAudio {
    private static final Map<String, Decoded> CACHE = new HashMap<String, Decoded>();
    private static final int MAX_CONCURRENT = 8;
    private static int active = 0;

    private CustomAudio() {
    }

        public static void play(Path file, double volume, double pitch) {
        try {
            Decoded d = CustomAudio.decode(file);
            if (d == null) {
                return;
            }
            Class<CustomAudio> clazz = CustomAudio.class;
            synchronized (CustomAudio.class) {
                if (active >= 8) {
                    // ** MonitorExit[var6_5] (shouldn't be in output)
                    return;
                }
                // ** MonitorExit[var6_5] (shouldn't be in output)
                float pitchF = (float)Math.max(0.25, Math.min(4.0, pitch));
                AudioFormat fmt = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, d.sampleRate * pitchF, 16, d.channels, d.channels * 2, d.sampleRate * pitchF, false);
                AudioInputStream ais = new AudioInputStream(new ByteArrayInputStream(d.pcm), fmt, d.pcm.length / Math.max(1, fmt.getFrameSize()));
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                CustomAudio.setGain(clip, volume);
                Class<CustomAudio> clazz2 = CustomAudio.class;
                synchronized (CustomAudio.class) {
                    ++active;
                    // ** MonitorExit[var10_11] (shouldn't be in output)
                    clip.addLineListener(e -> {
                        if (e.getType() != LineEvent.Type.STOP) return;
                        clip.close();
                        Class<CustomAudio> clazz = CustomAudio.class;
                        synchronized (CustomAudio.class) {
                            active = Math.max(0, active - 1);
                            // ** MonitorExit[var2_2] (shouldn't be in output)
                            return;
                        }
                    });
                    clip.start();
                    return;
                }
            }
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] couldn't play custom hit sound {}", (Object)file.getFileName(), (Object)t);
        }
    }

        private static synchronized Decoded decode(Path file) {
        String key = file.toString();
        Decoded cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try (BufferedInputStream raw = new BufferedInputStream(Files.newInputStream(file, new OpenOption[0]));){
            Decoded decoded;
            try (JOrbisAudioStream ogg = new JOrbisAudioStream((InputStream)raw);){
                AudioFormat src = ogg.getFormat();
                ByteBuffer buf = ogg.readAll();
                byte[] pcm = CustomAudio.toPcm16(buf, src);
                Decoded d = new Decoded(pcm, src.getSampleRate(), Math.max(1, src.getChannels()));
                CACHE.put(key, d);
                decoded = d;
            }
            return decoded;
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] couldn't decode custom hit sound {}", (Object)file.getFileName(), (Object)t);
            CACHE.put(key, null);
            return null;
        }
    }

    private static byte[] toPcm16(ByteBuffer buf, AudioFormat src) {
        boolean isFloat;
        buf.order(src.isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
        boolean bl = isFloat = src.getEncoding() == AudioFormat.Encoding.PCM_FLOAT || src.getSampleSizeInBits() == 32;
        if (!isFloat && src.getSampleSizeInBits() == 16) {
            byte[] out = new byte[buf.remaining()];
            buf.get(out);
            if (src.isBigEndian()) {
                CustomAudio.swap16(out);
            }
            return out;
        }
        int floats = buf.remaining() / 4;
        byte[] out = new byte[floats * 2];
        for (int i = 0; i < floats; ++i) {
            float f = buf.getFloat();
            int s = Math.round(Math.max(-1.0f, Math.min(1.0f, f)) * 32767.0f);
            out[i * 2] = (byte)(s & 0xFF);
            out[i * 2 + 1] = (byte)(s >> 8 & 0xFF);
        }
        return out;
    }

    private static void swap16(byte[] a) {
        int i = 0;
        while (i + 1 < a.length) {
            byte t = a[i];
            a[i] = a[i + 1];
            a[i + 1] = t;
            i += 2;
        }
    }

    private static void setGain(Clip clip, double volume) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl g = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
                double v = Math.max(1.0E-4, Math.min(1.0, volume));
                float db = (float)(20.0 * Math.log10(v));
                g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static synchronized void clearCache() {
        CACHE.clear();
    }

    private record Decoded(byte[] pcm, float sampleRate, int channels) {
    }
}

