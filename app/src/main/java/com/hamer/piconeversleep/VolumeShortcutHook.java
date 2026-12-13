package com.hamer.piconeversleep;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import static com.hamer.piconeversleep.Utils.*;

public final class VolumeShortcutHook {
    private static final String SYSTEM_PACKAGE = "android";
    private static boolean sVolumeUpPressed = false;
    private static boolean sVolumeDownPressed = false;

    private static final Handler sHandler = new Handler(Looper.getMainLooper());
    private static Object sPwmInstance;
    // All key state belongs to the main looper, not the input dispatcher.
    private static final Runnable trigger = () -> {
        if (sVolumeUpPressed && sVolumeDownPressed) checkAndToggle(sPwmInstance);
    };

    private static void onKey(Object pwm, int key, boolean pressed) {
        boolean both = sVolumeUpPressed && sVolumeDownPressed;
        if (key == KeyEvent.KEYCODE_VOLUME_UP) sVolumeUpPressed = pressed;
        else sVolumeDownPressed = pressed;
        if (!sVolumeUpPressed || !sVolumeDownPressed) {
            sHandler.removeCallbacks(trigger);
        } else if (!both) {
            sPwmInstance = pwm;
            sHandler.postDelayed(trigger, 2000L);
        }
    }

    public static void init(XC_LoadPackage.LoadPackageParam lp) {
        if (!SYSTEM_PACKAGE.equals(lp.packageName)) return;
        XposedBridge.log(TAG + ": Hooking " + lp.packageName + " for volume shortcuts");

        try {
            Class<?> pwmClass = XposedHelpers.findClass(
                    "com.android.server.policy.PhoneWindowManager",
                    lp.classLoader
            );

            XposedBridge.hookAllMethods(pwmClass, "interceptKeyBeforeQueueing", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    if (param.args != null && param.args.length > 0 && param.args[0] instanceof KeyEvent) {
                        KeyEvent event = (KeyEvent) param.args[0];
                        int keyCode = event.getKeyCode();
                        int action = event.getAction();

                        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) return;
                        if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() != 0) return;
                        if (action != KeyEvent.ACTION_DOWN && action != KeyEvent.ACTION_UP) return;
                        Object pwm = param.thisObject;
                        sHandler.post(() -> onKey(pwm, keyCode, action == KeyEvent.ACTION_DOWN));
                    }
                }
            });

            XposedBridge.log(TAG + ": Successfully hooked PhoneWindowManager for volume combination shortcut");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": PhoneWindowManager volume hook error: " + t);
        }
    }

    private static void checkAndToggle(Object pwmInstance) {
        try {
            Context context = null;
            try {
                context = (Context) XposedHelpers.getObjectField(pwmInstance, "mContext");
            } catch (Throwable ignored) {
                try {
                    context = (Context) XposedHelpers.callMethod(pwmInstance, "getContext");
                } catch (Throwable ignored2) {
                }
            }

            if (context != null) toggle(context);
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": checkAndTriggerStop failed: " + t);
        }
    }
}
