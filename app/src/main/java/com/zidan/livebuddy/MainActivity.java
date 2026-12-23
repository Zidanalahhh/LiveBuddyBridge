package com.zidan.livebuddy;

import android.app.Activity;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int REQUEST_AUDIO_CAPTURE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 60, 40, 40);

        TextView title = new TextView(this);
        title.setText("LiveBuddy Audio Bridge\n\nStatus: Menunggu izin audio");
        title.setTextSize(20);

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

        layout.addView(title);
        layout.addView(start);
        setContentView(layout);
    }
}
