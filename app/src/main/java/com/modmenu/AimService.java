package com.modmenu;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class AimService extends AccessibilityService {
    // Posisi default tombol serang di pojok kanan bawah (85% X, 85% Y)
    private static final float ATTACK_X_PCT = 0.85f;
    private static final float ATTACK_Y_PCT = 0.85f;
    
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;

    private final Runnable loop = new Runnable() {
        @Override public void run() {
            if (!running) return;
            try { tick(); } catch (Throwable ignored) {}
            handler.postDelayed(this, 100); // Scan tiap 100ms
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        running = true;
        handler.post(loop);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void tick() {
        Bitmap bm = CaptureService.grab();
        if (bm == null) return;

        int W = bm.getWidth();
        int H = bm.getHeight();
        int[] px = new int[W * H];
        bm.getPixels(px, 0, W, 0, 0, W, H);
        bm.recycle();

        int bestX = -1, bestY = -1, maxScore = 0;
        int startY = (int)(H * 0.15);
        int endY = (int)(H * 0.85);
        int startX = (int)(W * 0.10);
        int endX = (int)(W * 0.90);

        // Deteksi HP Bar Musuh (Warna Merah)
        for (int y = startY; y < endY; y++) {
            int currentRun = 0;
            int runStartX = 0;
            for (int x = startX; x < endX; x++) {
                int color = px[y * W + x];
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = color & 0xFF;

                if (r > 140 && g < 90 && b < 90) {
                    if (currentRun == 0) runStartX = x;
                    currentRun++;
                } else {
                    if (currentRun > maxScore && currentRun > 30) {
                        maxScore = currentRun;
                        bestX = runStartX + currentRun / 2;
                        bestY = y;
                    }
                    currentRun = 0;
                }
            }
        }

        if (bestX != -1 && bestY != -1) {
            triggerAim(bestX, bestY, W, H);
        }
    }

    private void triggerAim(int targetX, int targetY, int W, int H) {
        int sx = (int)(W * ATTACK_X_PCT);
        int sy = (int)(H * ATTACK_Y_PCT);

        // Tarik garis dari tombol attack ke arah musuh
        Path path = new Path();
        path.moveTo(sx, sy);
        path.lineTo(targetX, targetY);

        // Tahan 50ms biar sistem game ngebaca ini sebagai "Drag Aim", bukan pencetan biasa
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 50); 
        GestureDescription gd = new GestureDescription.Builder().addStroke(stroke).build();
        
        dispatchGesture(gd, null, null);
    }
}
