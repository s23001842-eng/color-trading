package com.colortrading.overlay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingService extends Service {

    private static final String APP_URL = "https://s23001842-eng.github.io/color-trading/";
    private WindowManager windowManager;
    private WindowManager.LayoutParams params;
    private FrameLayout rootLayout;
    private LinearLayout panelLayout;
    private TextView bubbleBtn;
    private WebView webView;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startOverlayForeground();
        setupFloatingView();
    }

    private void startOverlayForeground() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    "overlay_ch", "Floating Overlay", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
            builder = new Notification.Builder(this, "overlay_ch");
        } else {
            builder = new Notification.Builder(this);
        }

        Notification notif = builder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("COLUR TRADING 9X")
                .setContentText("Floating signal active")
                .build();

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, notif);
        }
    }

    private void enableFocus(boolean focusable) {
        int desired = focusable
                ? (WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH)
                : (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);
        if (params.flags != desired) {
            params.flags = desired;
            windowManager.updateViewLayout(rootLayout, params);
        }
    }

    private void setupFloatingView() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        int winType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                dp(250),
                dp(360),
                winType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 30;
        params.y = 140;

        rootLayout = new FrameLayout(this);
        rootLayout.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_OUTSIDE) {
                enableFocus(false);
            }
            return false;
        });

        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(Color.parseColor("#EE000000"));
        panelBg.setCornerRadius(dp(14));
        panelBg.setStroke(dp(2), Color.parseColor("#00F7C5"));

        panelLayout = new LinearLayout(this);
        panelLayout.setOrientation(LinearLayout.VERTICAL);
        panelLayout.setBackground(panelBg);
        panelLayout.setPadding(dp(4), dp(4), dp(4), dp(4));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(Color.parseColor("#111111"));
        header.setPadding(dp(8), dp(6), dp(8), dp(6));

        TextView dragTitle = new TextView(this);
        dragTitle.setText("☰ 9X FLOAT");
        dragTitle.setTextColor(Color.parseColor("#00FFBF"));
        dragTitle.setTextSize(12);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        dragTitle.setLayoutParams(titleLp);
        attachDrag(dragTitle, false);
        header.addView(dragTitle);

        TextView minBtn = new TextView(this);
        minBtn.setText(" — ");
        minBtn.setTextColor(Color.WHITE);
        minBtn.setTextSize(14);
        minBtn.setPadding(dp(6), 0, dp(6), 0);
        minBtn.setOnClickListener(v -> {
            panelLayout.setVisibility(View.GONE);
            bubbleBtn.setVisibility(View.VISIBLE);
            params.width = WindowManager.LayoutParams.WRAP_CONTENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            enableFocus(false);
            windowManager.updateViewLayout(rootLayout, params);
        });
        header.addView(minBtn);

        TextView closeBtn = new TextView(this);
        closeBtn.setText(" ✕ ");
        closeBtn.setTextColor(Color.parseColor("#FF4D4D"));
        closeBtn.setTextSize(14);
        closeBtn.setPadding(dp(6), 0, dp(4), 0);
        closeBtn.setOnClickListener(v -> stopSelf());
        header.addView(closeBtn);

        panelLayout.addView(header);

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webView.setBackgroundColor(Color.BLACK);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (!url.contains("s23001842-eng.github.io")) {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    return true;
                }
                return false;
            }
        });
        webView.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                enableFocus(true);
                webView.requestFocus();
            }
            return false;
        });
        webView.loadUrl(APP_URL);

        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        webView.setLayoutParams(webLp);
        panelLayout.addView(webView);

        rootLayout.addView(panelLayout);

        GradientDrawable bubbleBg = new GradientDrawable();
        bubbleBg.setColor(Color.parseColor("#E6000000"));
        bubbleBg.setCornerRadius(dp(26));
        bubbleBg.setStroke(dp(2), Color.parseColor("#00FFBF"));

        bubbleBtn = new TextView(this);
        bubbleBtn.setText("9X");
        bubbleBtn.setTextColor(Color.parseColor("#00FFBF"));
        bubbleBtn.setTextSize(15);
        bubbleBtn.setGravity(Gravity.CENTER);
        bubbleBtn.setBackground(bubbleBg);
        bubbleBtn.setWidth(dp(50));
        bubbleBtn.setHeight(dp(50));
        bubbleBtn.setVisibility(View.GONE);
        attachDrag(bubbleBtn, true);
        rootLayout.addView(bubbleBtn);

        windowManager.addView(rootLayout, params);
    }

    private void attachDrag(View view, boolean isBubble) {
        view.setOnTouchListener(new View.OnTouchListener() {
            int initX, initY;
            float touchX, touchY;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initX = params.x;
                        initY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - touchX);
                        int dy = (int) (event.getRawY() - touchY);
                        if (Math.abs(dx) > 8 || Math.abs(dy) > 8) moved = true;
                        params.x = initX + dx;
                        params.y = initY + dy;
                        windowManager.updateViewLayout(rootLayout, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (isBubble && !moved) {
                            bubbleBtn.setVisibility(View.GONE);
                            panelLayout.setVisibility(View.VISIBLE);
                            params.width = dp(250);
                            params.height = dp(360);
                            windowManager.updateViewLayout(rootLayout, params);
                        }
                        return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (rootLayout != null && windowManager != null) {
            windowManager.removeView(rootLayout);
        }
        if (webView != null) {
            webView.destroy();
        }
    }
}
