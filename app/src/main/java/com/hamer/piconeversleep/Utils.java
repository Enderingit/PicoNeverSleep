package com.hamer.piconeversleep;

import android.content.Context;
import android.content.ContentResolver;
import java.util.UUID;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.provider.Settings;
import de.robv.android.xposed.XposedBridge;

public final class Utils {
    public static final String TAG = "PicoNeverSleepSplit";
    public static final String SETTING_NEVER_SLEEP = "pico_split_never_sleep_enabled";
    public static final String MODULE_PACKAGE = "com.hamer.piconeversleep.split";

    public static int GetGlobalInt(Context context, String key, int fallback) {
        try {
            return Settings.Global.getInt(context.getContentResolver(), key, fallback);
        } catch (RuntimeException e) {
            XposedBridge.log(TAG + ": read failed " + e);
            return fallback;
        }
    }

    public static boolean PutGlobalInt(Context context, String key, int value) {
        try {
            return Settings.Global.putInt(context.getContentResolver(), key, value);
        } catch (RuntimeException e) {
            XposedBridge.log(TAG + ": write failed " + e);
            return false;
        }
    }

    public static void toggle(Context context) {
        boolean enable = GetGlobalInt(context, SETTING_NEVER_SLEEP, 0) != 1;
        if (PutGlobalInt(context, SETTING_NEVER_SLEEP, enable ? 1 : 0)) {
            try {
                ContentResolver resolver = context.getContentResolver();
                if (enable) {
                    boolean prior = GetGlobalInt(context, "pico_vsleep_enabled", 0) == 1
                            && "vsleep".equals(Settings.Global.getString(resolver, "pico_power_coord_v2_effective_owner"))
                            && "active".equals(Settings.Global.getString(resolver, "pico_power_coord_v2_phase"));
                    PutGlobalInt(context, "pico_neversleep_vsleep_was_enabled", prior ? 1 : 0);
                }
                String request = "2|" + UUID.randomUUID() + "|power|" + (enable ? "enable" : "disable");
                Settings.Global.putString(resolver, "pico_power_coord_v2_request", request);
            } catch (RuntimeException error) {
                XposedBridge.log(TAG + ": coordination failed " + error);
            }
            PlayBeepSound(enable);
        }
    }

    public static void PlayBeepSound(final boolean isEnable) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 30);
                        if (isEnable) {
                            toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 400);
                            Thread.sleep(400);
                            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 400);
                            Thread.sleep(400);
                        } else {
                            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 400);
                            Thread.sleep(400);
                            toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 400);
                            Thread.sleep(400);
                        }
                        toneGen.release();
                    } catch (Throwable ignored) {
                    }
                }
            }).start();
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to play beep sound: " + t);
        }
    }
}
