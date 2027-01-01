package com.kongbai.penremap;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import java.util.Map;

public class ConfigProvider extends ContentProvider {

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        Bundle out = new Bundle();
        SharedPreferences main = getContext().getSharedPreferences("penremap", 0);
        main.edit().putLong("lastHeartbeat", System.currentTimeMillis()).apply();
        out.putBoolean("enabled", main.getBoolean("enabled", true));
        out.putInt("longPressMs", main.getInt("longPressMs", 400));
        SharedPreferences cfg = getContext().getSharedPreferences("penremap_config", 0);
        for (Map.Entry<String, ?> e : cfg.getAll().entrySet()) {
            out.putString("cfg:" + e.getKey(), String.valueOf(e.getValue()));
        }
        return out;
    }

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}