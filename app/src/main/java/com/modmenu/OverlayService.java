package com.modmenu;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.widget.Toast;

public class OverlayService extends Service {
    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            float px = intent.getFloatExtra("px", 0.85f);
            float py = intent.getFloatExtra("py", 0.85f);
            AimService.setAttackButton(px, py);
        }
        Toast.makeText(this, "Aimbot Active! Buka MLBB.", Toast.LENGTH_SHORT).show();
        return START_STICKY;
    }
}
