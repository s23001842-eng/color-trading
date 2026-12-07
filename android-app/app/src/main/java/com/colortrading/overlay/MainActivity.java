package com.colortrading.overlay;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#0A0A0A"));
        layout.setPadding(60, 60, 60, 60);

        TextView title = new TextView(this);
        title.setText("COLUR TRADING 9X\nFloating Overlay");
        title.setTextColor(Color.parseColor("#00FFBF"));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 50);
        layout.addView(title);

        Button startBtn = new Button(this);
        startBtn.setText("Start Floating Window");
        startBtn.setBackgroundColor(Color.parseColor("#00FFBF"));
        startBtn.setTextColor(Color.BLACK);
        startBtn.setPadding(30, 30, 30, 30);
        startBtn.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Display over other apps পারমিশন অন করুন", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                Intent svc = new Intent(this, FloatingService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(svc);
                } else {
                    startService(svc);
                }
                moveTaskToBack(true);
            }
        });
        layout.addView(startBtn);

        TextView space = new TextView(this);
        space.setPadding(0, 20, 0, 20);
        layout.addView(space);

        Button stopBtn = new Button(this);
        stopBtn.setText("Stop Floating Window");
        stopBtn.setBackgroundColor(Color.parseColor("#FF3B3B"));
        stopBtn.setTextColor(Color.WHITE);
        stopBtn.setPadding(30, 30, 30, 30);
        stopBtn.setOnClickListener(v -> {
            stopService(new Intent(this, FloatingService.class));
            Toast.makeText(this, "Floating Window বন্ধ করা হয়েছে", Toast.LENGTH_SHORT).show();
        });
        layout.addView(stopBtn);

        setContentView(layout);
    }
}
