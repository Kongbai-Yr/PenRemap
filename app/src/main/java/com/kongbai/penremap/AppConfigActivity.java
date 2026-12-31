package com.kongbai.penremap;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AppConfigActivity extends AppCompatActivity {

    private String pkg;
    private String[] actionIds;
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_config);

        String label = getIntent().getStringExtra("label");
        pkg = getIntent().getStringExtra("pkg");
        if (pkg == null) pkg = "global";
        if (label == null) label = "全局默认";

        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvAppPkg = findViewById(R.id.tvAppPkg);
        tvAppName.setText(label);
        tvAppPkg.setText("global".equals(pkg) ? "所有未单独配置的应用" : pkg);

        actionIds = ConfigStore.load(this, pkg);

        ListView lvBinds = findViewById(R.id.lvBinds);
        adapter = new BaseAdapter() {
            @Override public int getCount() { return ConfigStore.SLOTS.length; }
            @Override public Object getItem(int position) { return actionIds[position]; }
            @Override public long getItemId(int position) { return position; }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout row = new LinearLayout(AppConfigActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(40, 36, 40, 36);

                TextView tvSlot = new TextView(AppConfigActivity.this);
                tvSlot.setText(ConfigStore.SLOT_LABELS[position]);
                tvSlot.setTextSize(16);
                tvSlot.setTextColor(0xFF111827);
                tvSlot.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                row.addView(tvSlot);

                TextView tvAction = new TextView(AppConfigActivity.this);
                tvAction.setText(ConfigStore.findAction(actionIds[position]).label + "  ›");
                tvAction.setTextSize(16);
                tvAction.setTextColor(0xFF2563EB);
                row.addView(tvAction);
                return row;
            }
        };
        lvBinds.setAdapter(adapter);
        lvBinds.setOnItemClickListener((parent, view, position, id) -> pickAction(position));
    }

    private void pickAction(int slot) {
        String[] labels = new String[ConfigStore.ACTIONS.length];
        int checked = 0;
        for (int i = 0; i < ConfigStore.ACTIONS.length; i++) {
            labels[i] = ConfigStore.ACTIONS[i].label;
            if (ConfigStore.ACTIONS[i].id.equals(actionIds[slot])) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(ConfigStore.SLOT_LABELS[slot])
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    actionIds[slot] = ConfigStore.ACTIONS[which].id;
                    ConfigStore.save(this, pkg, actionIds);
                    adapter.notifyDataSetChanged();
                    dialog.dismiss();
                })
                .show();
    }
}