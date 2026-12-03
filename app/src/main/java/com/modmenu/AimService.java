package com.modmenu;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class AimService extends AccessibilityService {
    private static float attackXPct = 0.85f;
    private static float attackYPct = 0.85f;
    
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;

    public static void setAttackButton(float x, float y) {
        attackXPct = x;
        attackYPct = y;
    }

    private final Runnable loop = new Runnable() {
        @Override public void run() {
            if (!running) return;
            try { tick(); } catch (Throwable ignored) {}
            handler.postDelayed(this, 50); // Scan tiap 50ms (20 FPS)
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

        // Cari HP Bar Musuh (Warna Merah)
        int bestX = -1, bestY = -1, maxScore = 0;
        int startY = (int)(H * 0.15);
        int endY = (int)(H * 0.85);
        int startX = (int)(W * 0.10);
        int endX = (int)(W * 0.90);

        for (int y = startY; y < endY; y++) {
            int currentRun = 0;
            int runStartX = 0;
            for (int x = startX; x < endX; x++) {
                int color = px[y * W + x];
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = color & 0xFF;

                // Deteksi warna merah pekat (HP Bar)
                if (r > 140 && g < 90 && b < 90) {
                    if (currentRun == 0) runStartX = x;
                    currentRun++;
                } else {
                    if (currentRun > maxScore && currentRun > 50) { // Lebar minimal HP bar
                        maxScore = currentRun;
                        bestX = runStartX + currentRun / 2;
                        bestY = y;
                    }
                    currentRun = 0;
                }
            }
        }

        if (bestX != -1 && bestY != -1) {
            triggerAim(bestX, bestY);
        }
    }

    private void triggerAim(int targetX, int targetY) {
        int W = CaptureService.width;
        int H = CaptureService.height;
        int sx = (int)(W * attackXPct);
        int sy = (int)(H * attackYPct);

        Path path = new Path();
        path.moveTo(sx, sy);
        path.lineTo(targetX, targetY);

        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 100); // Tahan 100ms
        GestureDescription gd = new GestureDescription.Builder().addStroke(stroke).build();
        
        dispatchGesture(gd, null, null);
    }
}
