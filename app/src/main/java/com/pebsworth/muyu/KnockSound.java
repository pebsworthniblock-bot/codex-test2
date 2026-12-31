package com.pebsworth.muyu;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;

import java.util.Random;

/**
 * 合成木鱼的「笃」声，不需要音频文件：
 * 一个快速衰减的低频共鸣 + 敲击瞬间的木头脆响。
 */
public class KnockSound {

    private static final int SAMPLE_RATE = 44100;
    private static final double DURATION_SECONDS = 0.45;

    private final short[] pcm;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public KnockSound() {
        pcm = synthesize();
    }

    private short[] synthesize() {
        int frames = (int) (SAMPLE_RATE * DURATION_SECONDS);
        short[] data = new short[frames];
        Random random = new Random(42);
        double phase = 0;
        for (int i = 0; i < frames; i++) {
            double t = (double) i / SAMPLE_RATE;
            // 频率从 920Hz 滑到 610Hz，像木腔共鸣沉下去
            double freq = 610 + 310 * Math.exp(-t * 28);
            phase += 2 * Math.PI * freq / SAMPLE_RATE;
            double envelope = Math.exp(-t * 16) * Math.min(1.0, t / 0.002);
            double tone = Math.sin(phase)
                    + 0.38 * Math.sin(2 * phase) * Math.exp(-t * 30)
                    + 0.16 * Math.sin(2.76 * phase) * Math.exp(-t * 55);
            // 敲击瞬间的木头脆响
            double click = (random.nextDouble() * 2 - 1) * Math.exp(-t * 320) * 0.55;
            double sample = (tone * 0.72 + click) * envelope;
            sample = Math.max(-1.0, Math.min(1.0, sample));
            data[i] = (short) (sample * Short.MAX_VALUE * 0.92);
        }
        return data;
    }

    public void play() {
        try {
            AudioTrack track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            track.write(pcm, 0, pcm.length);
            track.play();
            handler.postDelayed(() -> {
                try {
                    track.stop();
                } catch (IllegalStateException ignored) {
                }
                track.release();
            }, 600);
        } catch (Exception ignored) {
            // 声音失败不影响计数
        }
    }
}
