package local.pico.sleep;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import android.content.Context;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.nio.channels.FileLock;

public final class Guardian {
    private static final String TAG = "PicoSplitDisplay";
    private static final String KEY = "pico_split_never_sleep_enabled";
    private static final String PROP = "pvr.factorytest.never.sleep";
    private final DisplayPolicy policy = new DisplayPolicy();
    private final File owned = new File(".owned"), blanked = new File(".blanked");
    private final File disable = new File("disable"), remove = new File("remove");
    private final Method get, set, displayMode;
    private final IBinder token;
    private final PowerManager power;
    private Guardian() throws Exception {
        if (Looper.getMainLooper() == null) Looper.prepareMainLooper();
        Class<?> at = Class.forName("android.app.ActivityThread");
        Object thread = at.getMethod("systemMain").invoke(null);
        Context context = (Context) at.getMethod("getSystemContext").invoke(thread);
        power = context.getSystemService(PowerManager.class);
        Class<?> sp = Class.forName("android.os.SystemProperties");
        get = sp.getMethod("get", String.class, String.class);
        set = sp.getMethod("set", String.class, String.class);
        Class<?> sc = Class.forName("android.view.SurfaceControl");
        IBinder display;
        try { display = (IBinder) sc.getMethod("getInternalDisplayToken").invoke(null); }
        catch (NoSuchMethodException old) {
            display = (IBinder) sc.getMethod("getBuiltInDisplay", int.class).invoke(null, 0);
        }
        if (display == null || power == null) throw new IllegalStateException("display unavailable");
        token = display;
        displayMode = sc.getMethod("setDisplayPowerMode", IBinder.class, int.class);
    }

    private String prop(String name) throws Exception { return (String) get.invoke(null, name, ""); }
    // app_process is not a registered ActivityManager application. Use the fixed
    // settings service query; never interpret its response as an argument or script.
    private boolean requested() throws Exception {
        Process query = new ProcessBuilder("/system/bin/cmd", "settings", "get", "global", KEY).start();
        try (BufferedReader input = new BufferedReader(new InputStreamReader(query.getInputStream()))) {
            if (!query.waitFor(1500, TimeUnit.MILLISECONDS)) return false;
            return query.exitValue() == 0 && "1".equals(input.readLine());
        } finally {
            query.destroy();
        }
    }

    private void awake(boolean on) throws Exception {
        if (on && !owned.exists()) {
            if (!"0".equals(prop(PROP)) && !prop(PROP).isEmpty()) return;
            if (!owned.createNewFile()) throw new IllegalStateException("ownership marker");
        }
        if (!owned.exists()) return;
        String value = on ? "1" : "0";
        if (!value.equals(prop(PROP))) {
            set.invoke(null, PROP, value);
            if (!value.equals(prop(PROP))) throw new IllegalStateException("property not applied");
            Log.i(TAG, "neverSleep=" + value);
        }
        if (!on) {
            if (!owned.delete()) throw new IllegalStateException("ownership cleanup");
        }
    }

    private void panel(boolean blank, boolean interactive) throws Exception {
        if (blank == blanked.exists()) return;
        // When Android itself sleeps, PowerManager handles the next real wake.
        if (blank && !blanked.createNewFile()) throw new IllegalStateException("display marker");
        if (interactive) displayMode.invoke(null, token, blank ? 0 : 2);
        if (!blank && !blanked.delete()) throw new IllegalStateException("display cleanup");
        Log.i(TAG, "blank=" + blank + " interactive=" + interactive);
    }

    private void release() throws Exception {
        try { panel(false, power.isInteractive()); }
        finally { awake(false); }
    }

    private void run() throws Exception {
        Log.i(TAG, "ready");
        try {
            if (blanked.exists()) panel(false, power.isInteractive());
            long nextRead = 0;
            boolean enabled = false;
            while (!disable.exists() && !remove.exists()) {
                if (SystemClock.elapsedRealtime() >= nextRead) {
                    enabled = requested();
                    nextRead = SystemClock.elapsedRealtime() + 800;
                }
                if (enabled) awake(true);
                boolean active = enabled && owned.exists();
                boolean interactive = (active || blanked.exists()) && power.isInteractive();
                boolean blank = policy.blank(active, interactive, active ? prop("sys.pxr.psensor.status") : "",
                        active ? prop("persist.psensor.screenoff.delay") : "0", SystemClock.elapsedRealtime());
                panel(blank, interactive);
                if (!enabled) awake(false);
                Thread.sleep(active ? 300 : 1000);
            }
        } finally { release(); }
    }

    public static void main(String[] args) {
        int result = 0;
        try (RandomAccessFile f = new RandomAccessFile(".lock", "rw"); FileLock lock = f.getChannel().tryLock()) {
            if (lock != null) new Guardian().run();
        } catch (Throwable error) {
            Log.e(TAG, "service failed", error);
            result = 1;
        }
        System.exit(result);
    }
}
