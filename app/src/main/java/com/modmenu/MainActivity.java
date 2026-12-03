package com.modmenu;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_CAP = 1001;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(50, 50, 50, 50);

        TextView tv = new TextView(this);
        tv.setText("MLBB Vision Aimbot\n1. Klik START CAPTURE (Izinkan rekam layar)\n2. Klik ACCESSIBILITY (Aktifkan)\n3. Klik JALANKAN AIMBOT\n4. Buka MLBB");
        ll.addView(tv);

        Button btnCap = new Button(this);
        btnCap.setText("1. START CAPTURE (IZIN LAYAR)");
        btnCap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
                startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAP);
            }
        });
        ll.addView(btnCap);

        Button btnAcc = new Button(this);
        btnAcc.setText("2. ACCESSIBILITY");
        btnAcc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        ll.addView(btnAcc);

        final EditText etX = new EditText(this);
        etX.setHint("Attack X % (default: 85)");
        ll.addView(etX);

        final EditText etY = new EditText(this);
        etY.setHint("Attack Y % (default: 85)");
        ll.addView(etY);

        Button btnRun = new Button(this);
        btnRun.setText("3. JALANKAN AIMBOT");
        btnRun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                    Toast.makeText(MainActivity.this, "Beri izin overlay dulu!", Toast.LENGTH_SHORT).show();
                } else {
                    float px = 0.85f, py = 0.85f;
                    try {
                        if(!etX.getText().toString().isEmpty()) px = Float.parseFloat(etX.getText().toString()) / 100f;
                        if(!etY.getText().toString().isEmpty()) py = Float.parseFloat(etY.getText().toString()) / 100f;
                    } catch(Exception e){}
                    AimService.setAttackButton(px, py);
                    Toast.makeText(MainActivity.this, "Aimbot Menyala! Buka MLBB sekarang.", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
        });
        ll.addView(btnRun);
        setContentView(ll);
    }

    @Override
    protected void onActivityResult(int rq, int rc, Intent data) {
        super.onActivityResult(rq, rc, data);
        if (rq == REQ_CAP && rc == RESULT_OK && data != null) {
            Intent svc = new Intent(this, CaptureService.class);
            svc.putExtra("code", rc);
            svc.putExtra("data", data);
            startForegroundService(svc);
            Toast.makeText(this, "Izin layar OK! Lanjut ke ACCESSIBILITY.", Toast.LENGTH_SHORT).show();
        }
    }
}
