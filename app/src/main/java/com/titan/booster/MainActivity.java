package com.titan.booster;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvRam;
    private TextView tvBattery;
    private TextView tvTemp;
    private TextView tvShizukuStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvRam = findViewById(R.id.tvRam);
        tvBattery = findViewById(R.id.tvBattery);
        tvTemp = findViewById(R.id.tvTemp);
        tvShizukuStatus = findViewById(R.id.tvShizukuStatus);
        MaterialButton btnRefresh = findViewById(R.id.btnRefresh);

        btnRefresh.setOnClickListener(v -> refreshTelemetry());
        refreshTelemetry();
    }

    private void refreshTelemetry() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(memInfo);
            double availMb = memInfo.availMem / (1024.0 * 1024.0);
            double totalMb = memInfo.totalMem / (1024.0 * 1024.0);
            tvRam.setText(String.format(Locale.US, "RAM: %.0f / %.0f MB free (lowMem=%s)",
                    availMb, totalMb, memInfo.lowMemory));
        }

        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = registerReceiver(null, filter);
        if (batteryStatus != null) {
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int tempTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);

            if (level >= 0 && scale > 0) {
                int pct = (level * 100) / scale;
                tvBattery.setText(String.format(Locale.US, "Battery: %d%%", pct));
            } else {
                tvBattery.setText("Battery: unavailable");
            }

            if (tempTenths > 0) {
                double tempC = tempTenths / 10.0;
                tvTemp.setText(String.format(Locale.US, "Temperature: %.1f °C", tempC));
            } else {
                tvTemp.setText("Temperature: unavailable");
            }
        }

        tvShizukuStatus.setText(ShizukuBridge.getStatusSummary(this));
    }
}
