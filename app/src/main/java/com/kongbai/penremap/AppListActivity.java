package com.kongbai.penremap;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppListActivity extends AppCompatActivity {

    static class AppInfo {
        String label;
        String pkg;
        Drawable icon;
    }

    private final List<AppInfo> allApps = new ArrayList<>();
    private final List<AppInfo> shownApps = new ArrayList<>();
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_list);

        loadApps();
        shownApps.addAll(allApps);

        ListView lvApps = findViewById(R.id.lvApps);
        adapter = new BaseAdapter() {
            @Override public int getCount() { return shownApps.size(); }
            @Override public Object getItem(int position) { return shownApps.get(position); }
            @Override public long getItemId(int position) { return position; }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout row = new LinearLayout(AppListActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(36, 28, 36, 28);

                ImageView iv = new ImageView(AppListActivity.this);
                iv.setLayoutParams(new LinearLayout.LayoutParams(110, 110));
                iv.setImageDrawable(shownApps.get(position).icon);
                row.addView(iv);

                LinearLayout texts = new LinearLayout(AppListActivity.this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.setPadding(36, 0, 0, 0);

                TextView tvLabel = new TextView(AppListActivity.this);
                tvLabel.setText(shownApps.get(position).label);
                tvLabel.setTextSize(16);
                tvLabel.setTextColor(0xFF111827);
                texts.addView(tvLabel);

                TextView tvPkg = new TextView(AppListActivity.this);
                tvPkg.setText(shownApps.get(position).pkg);
                tvPkg.setTextSize(12);
                tvPkg.setTextColor(0xFF6B7280);
                texts.addView(tvPkg);

                row.addView(texts);
                return row;
            }
        };
        lvApps.setAdapter(adapter);
        lvApps.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, AppConfigActivity.class);
            intent.putExtra("label", shownApps.get(position).label);
            intent.putExtra("pkg", shownApps.get(position).pkg);
            startActivity(intent);
        });

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString().trim().toLowerCase());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = pm.queryIntentActivities(intent, 0);
        Set<String> seen = new HashSet<>();
        for (ResolveInfo info : resolved) {
            String pkg = info.activityInfo.packageName;
            if (!seen.add(pkg)) continue;
            AppInfo app = new AppInfo();
            app.label = info.loadLabel(pm).toString();
            app.pkg = pkg;
            app.icon = info.loadIcon(pm);
            allApps.add(app);
        }
        Collections.sort(allApps, (a, b) -> a.label.compareTo(b.label));
    }

    private void filter(String keyword) {
        shownApps.clear();
        for (AppInfo app : allApps) {
            if (keyword.isEmpty()
                    || app.label.toLowerCase().contains(keyword)
                    || app.pkg.toLowerCase().contains(keyword)) {
                shownApps.add(app);
            }
        }
        adapter.notifyDataSetChanged();
    }
}