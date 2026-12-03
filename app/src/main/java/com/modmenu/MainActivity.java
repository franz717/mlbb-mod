package com.modmenu;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(50, 50, 50, 50);

        TextView tv = new TextView(this);
        tv.setText("MLBB Vision Aimbot\n1. Beri izin Overlay & Accessibility\n2. Sesuaikan X,Y Tombol Serang (dalam %)\n3. Jalankan & Buka MLBB");
        ll.addView(tv);

        final EditText etX = new EditText(this);
        etX.setHint("Attack X % (contoh: 85)");
        ll.addView(etX);

        final EditText etY = new EditText(this);
        etY.setHint("Attack Y % (contoh: 85)");
        ll.addView(etY);

        Button btnAcc = new Button(this);
        btnAcc.setText("1. IZIN ACCESSIBILITY");
        btnAcc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        ll.addView(btnAcc);

        Button btnRun = new Button(this);
        btnRun.setText("2. JALANKAN AIMBOT");
        btnRun.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                    Toast.makeText(MainActivity.this, "Beri izin overlay dulu, lalu klik lagi", Toast.LENGTH_LONG).show();
                } else {
                    float px = 85.0f, py = 85.0f;
                    try {
                        if(!etX.getText().toString().isEmpty()) px = Float.parseFloat(etX.getText().toString());
                        if(!etY.getText().toString().isEmpty()) py = Float.parseFloat(etY.getText().toString());
                    } catch(Exception e){}
                    
                    Intent svc = new Intent(MainActivity.this, OverlayService.class);
                    svc.putExtra("px", px / 100.0f);
                    svc.putExtra("py", py / 100.0f);
                    startService(svc);
                    finish();
                }
            }
        });
        ll.addView(btnRun);
        setContentView(ll);
    }
}
