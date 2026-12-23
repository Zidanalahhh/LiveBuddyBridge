package com.zidan.livebuddy;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int REQUEST_AUDIO_CAPTURE = 1001;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);

        status = new TextView(this);
        status.setText("LiveBuddy Audio Bridge\n\nStatus: Menunggu izin");
        status.setTextSize(20);

        Button start = new Button(this);
        start.setText("Mulai izin penangkapan audio");

        start.setOnClickListener(v -> {
            MediaProjectionManager manager =
                (MediaProjectionManager) getSystemService(
                    MEDIA_PROJECTION_SERVICE
                );

            startActivityForResult(
                manager.createScreenCaptureIntent(),
                REQUEST_AUDIO_CAPTURE
            );
        });

        layout.addView(status);
        layout.addView(start);
        setContentView(layout);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != REQUEST_AUDIO_CAPTURE) return;

        if (resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, AudioCaptureService.class);
            service.putExtra("resultCode", resultCode);
            service.putExtra("data", data);

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(service);
            } else {
                startService(service);
            }

            status.setText("Izin diberikan. Service dimulai.");
        } else {
            status.setText("Izin ditolak.");
        }
    }
}
