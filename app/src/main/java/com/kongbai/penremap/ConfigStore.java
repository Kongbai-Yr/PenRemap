package com.kongbai.penremap;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

public class ConfigStore {

    public static class Action {
        public final String id;
        public final String label;
        public final int keyCode;
        public final int metaState;

        Action(String id, String label, int keyCode, int metaState) {
            this.id = id;
            this.label = label;
            this.keyCode = keyCode;
            this.metaState = metaState;
        }
    }

    // keyCode 是 Android 标准键值，metaState 4096 = Ctrl
    public static final Action[] ACTIONS = {
            new Action("original", "系统原样", 0, 0),
            new Action("none", "无动作（禁用）", 0, 0),
            new Action("dpad_up", "方向上 ↑", 19, 0),
            new Action("dpad_down", "方向下 ↓", 20, 0),
            new Action("dpad_left", "方向左 ←", 21, 0),
            new Action("dpad_right", "方向右 →", 22, 0),
            new Action("space", "空格", 62, 0),
            new Action("enter", "回车", 66, 0),
            new Action("esc", "Esc", 111, 0),
            new Action("tab", "Tab", 61, 0),
            new Action("page_up", "PageUp", 92, 0),
            new Action("page_down", "PageDown", 93, 0),
            new Action("home_key", "Home", 122, 0),
            new Action("end_key", "End", 123, 0),
            new Action("backspace", "退格", 67, 0),
            new Action("ctrl_z", "Ctrl+Z 撤销", 54, 4096),
            new Action("ctrl_y", "Ctrl+Y 重做", 53, 4096),
            new Action("ctrl_c", "Ctrl+C 复制", 31, 4096),
            new Action("ctrl_v", "Ctrl+V 粘贴", 50, 4096),
            new Action("ctrl_s", "Ctrl+S 保存", 47, 4096),
            new Action("back", "返回", 4, 0),
            new Action("home", "桌面", 3, 0),
            new Action("recents", "最近任务", 187, 0),
            new Action("volume_up", "音量 +", 24, 0),
            new Action("volume_down", "音量 −", 25, 0),
            new Action("media_play_pause", "播放 / 暂停", 85, 0),
            new Action("media_prev", "上一首", 88, 0),
            new Action("media_next", "下一首", 87, 0),
    };

    public static final String[] SLOTS = {"shortUp", "shortDown", "longUp", "longDown"};
    public static final String[] SLOT_LABELS = {"短按上键", "短按下键", "长按上键", "长按下键"};
    private static final String[] DEFAULTS = {"page_up", "page_down", "original", "original"};

    public static Action findAction(String id) {
        for (Action action : ACTIONS) {
            if (action.id.equals(id)) return action;
        }
        return ACTIONS[0];
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("penremap_config", Context.MODE_PRIVATE);
    }

    public static String[] load(Context context, String pkg) {
        String[] result = DEFAULTS.clone();
        String json = prefs(context).getString(pkg, null);
        if (json == null) return result;
        try {
            JSONObject obj = new JSONObject(json);
            for (int i = 0; i < SLOTS.length; i++) {
                result[i] = obj.optString(SLOTS[i], DEFAULTS[i]);
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public static void save(Context context, String pkg, String[] actionIds) {
        try {
            JSONObject obj = new JSONObject();
            for (int i = 0; i < SLOTS.length; i++) {
                obj.put(SLOTS[i], actionIds[i]);
            }
            prefs(context).edit().putString(pkg, obj.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    public static boolean isConfigured(Context context, String pkg) {
        return prefs(context).contains(pkg);
    }
}