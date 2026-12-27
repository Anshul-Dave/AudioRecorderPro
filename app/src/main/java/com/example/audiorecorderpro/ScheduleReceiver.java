package com.example.audiorecorderpro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;

/** Fires when a scheduled recording is due or when auto-stop timer triggers. */
public class ScheduleReceiver extends BroadcastReceiver {

    private static final String START_CHANNEL = "schedule_start_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }

        String action = intent.getAction();

        if (ScheduleStore.ACTION_AUTO_STOP.equals(action)) {
            // AlarmManager auto-stop timer reached (e.g. 30 minutes)
            Intent stop = new Intent(context, AudioRecordingService.class);
            stop.setAction(AudioRecordingService.ACTION_STOP_RECORDING);
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(stop);
                } else {
                    context.startService(stop);
                }
            } catch (Exception e) {
                AudioRecordingService.stopFromReceiver(context);
            }
            return;
        }

        if (!ScheduleStore.ACTION_FIRE.equals(action)) {
            return;
        }

        long planId = intent.getLongExtra("planId", 0L);
        ScheduleStore.Plan plan = ScheduleStore.getPlan(context, planId);
        if (plan == null || !plan.active) {
            return;
        }

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wakeLock = null;
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AudioRecorderPro:ScheduleReceiverWakeLock");
            wakeLock.acquire(30000L); // 30 seconds
        }

        try {
            ScheduleStore.Run run = ScheduleStore.onAlarm(context, plan);

            if (!RecorderUtils.hasMic(context)) {
                ScheduleStore.failRun(context, run.id, "Microphone permission is not granted.", null);
                clearPendingSchedulePrefs(context);
                return;
            }
            if (AudioRecordingService.running
                    && RecorderUtils.prefs(context).getBoolean("isRecording", false)) {
                ScheduleStore.failRun(context, run.id,
                        "Another recording was already in progress at the scheduled time.", null);
                clearPendingSchedulePrefs(context);
                return;
            }

            String name = RecorderUtils.sanitizeName(plan.name);
            if (name.isEmpty()) {
                name = "Scheduled recording";
            }

            RecorderUtils.prefs(context).edit()
                    .putString(RecorderUtils.KEY_NEXT_NAME, name)
                    .putLong("activeRunId", run.id)
                    .putInt("activeLimitMinutes", plan.durationMin)
                    .putBoolean("pendingScheduleStart", true)
                    .putLong("pendingScheduleStartedAt", System.currentTimeMillis())
                    .apply();

            // Android 14+ Strategy:
            // We CANNOT start a microphone foreground service directly from a BroadcastReceiver.
            // Instead we start ScheduleBridgeService (shortService/dataSync type) which CAN be
            // started from a receiver. The bridge service then starts AudioRecordingService from
            // its own foreground context (foreground→foreground is always allowed).
            Intent bridgeIntent = new Intent(context, ScheduleBridgeService.class);
            bridgeIntent.setAction(ScheduleBridgeService.ACTION_LAUNCH);
            bridgeIntent.putExtra("scheduleRunId", run.id);
            bridgeIntent.putExtra("scheduleMinutes", plan.durationMin);
            boolean bridgeStarted = false;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(bridgeIntent);
                } else {
                    context.startService(bridgeIntent);
                }
                bridgeStarted = true;
            } catch (RuntimeException e) {
                bridgeStarted = false;
            }

            // Post the full-screen notification as a secondary path (user tap → RecordingActivity).
            // This is the fallback when even the bridge service fails (heavily restricted OEMs).
            Intent activityIntent = new Intent(context, RecordingActivity.class);
            activityIntent.setAction(Intent.ACTION_MAIN);
            activityIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            activityIntent.putExtra("extra_schedule_auto_start", true);
            activityIntent.putExtra("scheduleRunId", run.id);
            activityIntent.putExtra("scheduleMinutes", plan.durationMin);

            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                    context,
                    (int) (run.id + 30000),
                    activityIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Always show the notification (alarm category) — the full-screen intent
            // brings up RecordingActivity even on locked screen.
            notifyScheduleStarting(context, run, plan, fullScreenPendingIntent);

            // Also try launching the activity directly (setAlarmClock grants background activity exemption).
            if (!bridgeStarted) {
                // Bridge failed — last resort: direct activity launch.
                try {
                    context.startActivity(activityIntent);
                } catch (Exception ignored) {
                    // Both bridge and activity launch failed.
                    // The notification full-screen intent is the final fallback.
                }
            }
        } finally {
            if (wakeLock != null && wakeLock.isHeld()) {
                try {
                    wakeLock.release();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static void clearPendingSchedulePrefs(Context context) {
        RecorderUtils.prefs(context).edit()
                .remove("pendingScheduleStart")
                .remove("pendingScheduleStartedAt")
                .remove("activeRunId")
                .remove("activeLimitMinutes")
                .apply();
    }

    private void notifyScheduleStarting(Context context, ScheduleStore.Run run, ScheduleStore.Plan plan,
                                         PendingIntent fullScreenPendingIntent) {
        if (!RecorderUtils.hasNotificationPermission(context)) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    START_CHANNEL,
                    "Scheduled Recording Starts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alerts when a scheduled recording is starting");
            channel.enableVibration(true);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(channel);
        }

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, START_CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }

        builder.setSmallIcon(R.drawable.ic_mic)
                .setContentTitle("Scheduled Recording Starting")
                .setContentText("Starting \"" + plan.name + "\" (" + plan.durationMin + " min)")
                .setContentIntent(fullScreenPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setCategory(Notification.CATEGORY_ALARM)
                .setPriority(Notification.PRIORITY_MAX)
                .setAutoCancel(true);

        nm.notify((int) (40000 + run.id), builder.build());
    }
}
