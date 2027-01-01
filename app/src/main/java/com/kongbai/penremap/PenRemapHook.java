package com.kongbai.penremap;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class PenRemapHook implements IXposedHookLoadPackage {

    private static final String TAG = "PenRemap";
    private static final Uri CONFIG_URI = Uri.parse("content://com.kongbai.penremap.config");

    private Context context;
    private Handler handler;
    private boolean enabled = true;
    private int longPressMs = 400;
    private final Map<String, String> configs = new HashMap<>();
    private long lastRefresh = 0;

    private int downKeyCode = -1;
    private boolean longFired = false;
    private String downPkg = "global";
    private long lastActionAt = 0;
    private int lastActionKey = -1;
    private Runnable longRunnable;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"android".equals(lpparam.packageName)) return;
        Log.i(TAG, "模块已进入 system 进程 v3");
        HandlerThread thread = new HandlerThread("PenRemap");
        thread.start();
        handler = new Handler(thread.getLooper());
        scheduleHeartbeat(5000);

        Class<?> imsClass = XposedHelpers.findClass(
                "com.android.server.input.InputManagerService", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(imsClass, "interceptKeyBeforeQueueing",
                KeyEvent.class, int.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        KeyEvent event = (KeyEvent) param.args[0];
                        if (!isPenKey(event)) return;
                        if (handlePenKey(event)) param.setResult(true);
                    }
                });
    }

    private void scheduleHeartbeat(long delayMs) {
        handler.postDelayed(() -> {
            boolean ok = refreshConfigIfStale();
            scheduleHeartbeat(ok ? 30000 : 5000);
        }, delayMs);
    }
    private boolean handlePenKey(KeyEvent event) {
        refreshConfigIfStale();
        if (!enabled) return false;
        int keyCode = event.getKeyCode();
        int action = event.getAction();

        if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            long now = SystemClock.uptimeMillis();
            if (keyCode == lastActionKey && now - lastActionAt < 80) return true;
            if (downKeyCode != -1) return true;
            downKeyCode = keyCode;
            longFired = false;
            downPkg = foregroundPackage();
            Log.i(TAG, "按下 keyCode=" + keyCode + " 前台=" + downPkg);
            if (isOriginalBoth(downPkg, keyCode)) { downKeyCode = -1; return false; }
            longRunnable = () -> {
                longFired = true;
                doAction(downPkg, keyCode, true);
            };
            handler.postDelayed(longRunnable, longPressMs);
            return true;
        }
        if (action == KeyEvent.ACTION_DOWN) return downKeyCode == keyCode;
        if (action == KeyEvent.ACTION_UP) {
            if (downKeyCode != keyCode) return false;
            handler.removeCallbacks(longRunnable);
            downKeyCode = -1;
            if (!longFired) doAction(downPkg, keyCode, false);
            return true;
        }
        return false;
    }

    private boolean isOriginalBoth(String pkg, int keyCode) {
        return "original".equals(actionId(pkg, keyCode, false))
                && "original".equals(actionId(pkg, keyCode, true));
    }

    private String actionId(String pkg, int keyCode, boolean isLong) {
        String slot = (isLong ? "long" : "short") + (keyCode == 92 ? "Up" : "Down");
        String json = configs.get(pkg);
        if (json == null) json = configs.get("global");
        if (json != null) {
            try {
                String id = new JSONObject(json).optString(slot, "");
                if (!id.isEmpty()) return id;
            } catch (Exception ignored) {}
        }
        return isLong ? "original" : (keyCode == 92 ? "page_up" : "page_down");
    }

    private void doAction(String pkg, int keyCode, boolean isLong) {
        String id = actionId(pkg, keyCode, isLong);
        lastActionAt = SystemClock.uptimeMillis();
        lastActionKey = keyCode;
        Log.i(TAG, "执行 " + pkg + " " + (isLong ? "长按" : "短按") + keyCode + " -> " + id);
        if ("none".equals(id)) return;
        if ("original".equals(id)) {
            if (!isLong) injectKey(keyCode, 0);
            return;
        }
        for (ConfigStore.Action a : ConfigStore.ACTIONS) {
            if (a.id.equals(id) && a.keyCode > 0) injectKey(a.keyCode, a.metaState);
        }
    }

    private void injectKey(int keyCode, int metaState) {
        try {
            long now = SystemClock.uptimeMillis();
            Object im = context.getSystemService(Context.INPUT_SERVICE);
            java.lang.reflect.Method inject = im.getClass().getMethod(
                    "injectInputEvent", android.view.InputEvent.class, int.class);
            for (int act : new int[]{KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP}) {
                KeyEvent ev = new KeyEvent(now, now, act, keyCode, 0, metaState,
                        -1, 0, KeyEvent.FLAG_FROM_SYSTEM, 0x101);
                inject.invoke(im, ev, 0);
            }
        } catch (Throwable t) {
            Log.e(TAG, "注入失败", t);
        }
    }

    private String foregroundPackage() {
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
            if (tasks != null && !tasks.isEmpty()) {
                ComponentName top = tasks.get(0).topActivity;
                if (top != null) return top.getPackageName();
            }
        } catch (Throwable t) {
            Log.e(TAG, "取前台失败", t);
        }
        return "global";
    }

    private boolean refreshConfigIfStale() {
        long now = SystemClock.uptimeMillis();
        if (now - lastRefresh < 1000) return true;
        lastRefresh = now;
        try {
            if (context == null) {
                Class<?> at = Class.forName("android.app.ActivityThread");
                context = (Context) at.getMethod("currentApplication").invoke(null);
                if (context == null) return false;
            }
            Bundle b = context.getContentResolver().call(CONFIG_URI, "getConfig", null, null);
            if (b == null) return false;
            enabled = b.getBoolean("enabled", true);
            longPressMs = b.getInt("longPressMs", 400);
            configs.clear();
            for (String k : b.keySet()) {
                if (k.startsWith("cfg:")) configs.put(k.substring(4), b.getString(k));
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "读配置失败（稍后重试）: " + t.getMessage());
            return false;
        }
    }

    static boolean isPenKey(KeyEvent event) {
        InputDevice device = event.getDevice();
        if (device == null) return false;
        boolean isPen = device.getName().contains("Smart Pen")
                || (device.getVendorId() == 0x1915 && device.getProductId() == 0x4d81);
        return isPen && (event.getKeyCode() == 92 || event.getKeyCode() == 93);
    }
}