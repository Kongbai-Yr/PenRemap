package com.kongbai.penremap;

import android.graphics.Color;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("penremap", MODE_PRIVATE);
        tvStatus = findViewById(R.id.tvStatus);

        Switch swMaster = findViewById(R.id.swMaster);
        SeekBar sbLongPress = findViewById(R.id.sbLongPress);
        TextView tvLongPress = findViewById(R.id.tvLongPress);
        Button btnApps = findViewById(R.id.btnApps);
        Button btnGlobal = findViewById(R.id.btnGlobal);

        swMaster.setChecked(prefs.getBoolean("enabled", true));
        int longPressMs = prefs.getInt("longPressMs", 400);
        sbLongPress.setProgress(longPressMs - 250);
        tvLongPress.setText("长按判定时间：" + longPressMs + "ms");

        swMaster.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean("enabled", checked).apply();
            Toast.makeText(this, checked ? "改键已开启" : "改键已关闭", Toast.LENGTH_SHORT).show();
        });

        sbLongPress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvLongPress.setText("长按判定时间：" + (progress + 250) + "ms");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                prefs.edit().putInt("longPressMs", seekBar.getProgress() + 250).apply();
            }
        });

        btnApps.setOnClickListener(v ->
                startActivity(new Intent(this, AppListActivity.class)));
        btnGlobal.setOnClickListener(v -> {
            Intent intent = new Intent(this, AppConfigActivity.class);
            intent.putExtra("label", "全局默认");
            intent.putExtra("pkg", "global");
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateModuleStatus();
    }

    private void updateModuleStatus() {
        long last = prefs.getLong("lastHeartbeat", 0);
        long age = System.currentTimeMillis() - last;
        if (last > 0 && age < 90000) {
            tvStatus.setText("模块状态：已激活");
            tvStatus.setTextColor(Color.parseColor("#16A34A"));
        } else {
            tvStatus.setText("模块状态：未激活（请在 LSPosed 启用并勾选系统框架后重启）");
            tvStatus.setTextColor(Color.parseColor("#DC2626"));
        }
    }
}