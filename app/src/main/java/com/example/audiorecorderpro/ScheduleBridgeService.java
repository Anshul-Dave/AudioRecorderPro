package com.example.audiorecorderpro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

/**
 * A lightweight "bridge" foreground service that can be launched from a BroadcastReceiver
 * even on Android 14+ (it uses dataSync / shortService type, not microphone).
 *
 * Once running in the foreground, it immediately starts AudioRecordingService (microphone type),
 * because a foreground service IS allowed to start another foreground service.
 * It also launches RecordingActivity as a secondary path so the user sees the UI.
 *
 * This two-step approach is the only reliable way to record audio from a scheduled alarm
 * on Android 14+ without requiring the user to interact with the notification first.
 */
public class ScheduleBridgeService extends Service {

    static final String ACTION_LAUNCH = "com.example.audiorecorderpro.BRIDGE_LAUNCH";

    private static final String CHANNEL_ID = "schedule_bridge_channel";
    private static final int NOTIF_ID = 55555;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_LAUNCH.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        long runId = intent.getLongExtra("scheduleRunId", 0L);
        int minutes = intent.getIntExtra("scheduleMinutes", 0);

        // Step 1: Become a foreground service immediately (required on Android 8+).
        startForegroundCompat();

        // Step 2: From our foreground context, start AudioRecordingService (microphone type).
        //         This succeeds because we are already a running foreground service.
        Intent startRecording = new Intent(this, AudioRecordingService.class);
        startRecording.setAction(AudioRecordingService.ACTION_START_RECORDING);
        startRecording.putExtra("scheduleRunId", runId);
        startRecording.putExtra("scheduleMinutes", minutes);
        boolean recordingStarted = false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(startRecording);
            } else {
                startService(startRecording);
            }
            recordingStarted = true;
        } catch (RuntimeException e) {
            // Still blocked (e.g. microphone permission revoked at runtime).
            long storedRunId = RecorderUtils.prefs(this).getLong("activeRunId", runId);
            long failRunId = storedRunId > 0 ? storedRunId : runId;
            if (failRunId > 0) {
                ScheduleStore.failRun(this, failRunId,
                        "Android blocked the microphone foreground service from starting: " + e.getMessage(),
                        null);
            }
        }

        // Step 3: Also launch RecordingActivity so the user can see the recording UI.
        //         From a foreground service context this is allowed on all Android versions.
        try {
            Intent activityIntent = new Intent(this, RecordingActivity.class);
            activityIntent.setAction(Intent.ACTION_MAIN);
            activityIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            activityIntent.putExtra("extra_schedule_auto_start", true);
            activityIntent.putExtra("scheduleRunId", runId);
            activityIntent.putExtra("scheduleMinutes", minutes);
            startActivity(activityIntent);
        } catch (Exception ignored) {
            // Activity launch failed (device locked / restricted). Recording service still runs.
        }

        // Step 4: Stop ourselves — we have handed off to AudioRecordingService.
        //         Delay slightly to ensure AudioRecordingService has time to call startForeground.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
        }, 3000L);

        return START_NOT_STICKY;
    }

    private void startForegroundCompat() {
        createChannel();

        Intent openIntent = new Intent(this, ScheduledActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notif = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_mic)
                .setContentTitle("Scheduled Recording")
                .setContentText("Starting scheduled recording…")
                .setContentIntent(pi)
                .setOngoing(true)
                .build();

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
                // Use SHORT_SERVICE on API 34+ to avoid 6-hour time limit and be exempt from
                // microphone-type restrictions. SHORT_SERVICE is allowed from BroadcastReceiver.
                startForeground(NOTIF_ID, notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIF_ID, notif);
            }
        } catch (RuntimeException e) {
            startForeground(NOTIF_ID, notif);
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID,
                        "Scheduled Recording Launch",
                        NotificationManager.IMPORTANCE_LOW
                );
                ch.setDescription("Used briefly when a scheduled recording is starting");
                nm.createNotificationChannel(ch);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
