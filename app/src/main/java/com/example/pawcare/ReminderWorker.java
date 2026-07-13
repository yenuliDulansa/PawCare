package com.example.pawcare;

import android.content.Context;
import android.content.pm.PackageManager;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * ReminderWorker — WorkManager background task that fires a push notification.
 */
public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context,
                          @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Read data passed from NotificationHelper
        String title = getInputData().getString("title");
        String body  = getInputData().getString("body");

        if (title == null) title = getApplicationContext().getString(R.string.notif_title);
        if (body == null) body = "";

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(getApplicationContext(),
                        getApplicationContext().getString(R.string.notif_channel_id))
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);

        // Show the notification using NotificationManagerCompat
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());

        // Check for POST_NOTIFICATIONS permission (Android 13+)
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            // Use a unique ID so multiple reminders don't overwrite each other
            int notifId = (int) System.currentTimeMillis();
            notificationManager.notify(notifId, builder.build());
        }

        return Result.success();
    }
}
