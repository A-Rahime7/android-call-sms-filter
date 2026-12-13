package com.example.homework;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

public class MyService extends Service {

    private static final String CHANNEL_ID = "alert_channel";
    public static final String ACTION_START_ALERT = "com.example.homework.action.START_ALERT";
    public static final String ACTION_STOP_ALERT = "com.example.homework.action.STOP_ALERT";

    /** How long the foreground alert runs (seconds of alarm). */
    private static final long ALARM_DURATION_MS = 5000L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable stopRunnable = this::stopSelf;

    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setContentTitle("SMS blocked")
                        .setContentText("Playing alert for a few seconds")
                        .setSmallIcon(R.drawable.ic_stat_notify);

        startForeground(1, builder.build());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_STOP_ALERT.equals(action)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!ACTION_START_ALERT.equals(action)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        handler.removeCallbacks(stopRunnable);

        releasePlayer();

        mediaPlayer = MediaPlayer.create(this, R.raw.alert);
        if (mediaPlayer == null) {
            Uri tone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (tone != null) {
                mediaPlayer = MediaPlayer.create(this, tone);
            }
        }

        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }

        handler.postDelayed(stopRunnable, ALARM_DURATION_MS);

        return START_NOT_STICKY;
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
            } catch (IllegalStateException ignored) {
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(stopRunnable);
        stopForeground(true);
        releasePlayer();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Alert Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
