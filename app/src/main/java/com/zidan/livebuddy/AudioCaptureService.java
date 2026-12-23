package com.zidan.livebuddy;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.media.projection.MediaProjection;
import android.media.AudioPlaybackCaptureConfiguration;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

public class AudioCaptureService extends Service {

    private static final String CHANNEL_ID = "livebuddy_audio";
    private static final String TAG = "LiveBuddy";
    private MediaProjection projection;
    private AudioRecord recorder;
    private Thread captureThread;
    private volatile boolean running = false;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        createNotificationChannel();

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("LiveBuddy Audio Bridge")
            .setContentText("Audio capture aktif")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            );
        } else {
            startForeground(1, notification);
        }

        int resultCode = intent.getIntExtra("resultCode", 0);
        android.content.Intent data =
            intent.getParcelableExtra("data");

        MediaProjectionManager manager =
            (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);

        projection = manager.getMediaProjection(resultCode, data);

        if (projection == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        startCapture();
        return START_NOT_STICKY;
    }

    private void startCapture() {
        // Implementasi capture akan ditambahkan setelah
        // lifecycle MediaProjection dan izin diuji.
        Log.i(TAG, "MediaProjection berhasil dibuat.");
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "LiveBuddy Audio",
                NotificationManager.IMPORTANCE_LOW
            );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        running = false;

        if (recorder != null) recorder.release();
        if (projection != null) projection.stop();

        if (captureThread != null) captureThread.interrupt();

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
