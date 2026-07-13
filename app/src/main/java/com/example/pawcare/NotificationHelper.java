package com.example.pawcare;

import android.content.Context;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class NotificationHelper {

    public static void scheduleReminder(Context context, String title, String body, String dateStr, String tag) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date dueDate = sdf.parse(dateStr);
            if (dueDate == null) return;
            scheduleReminderAt(context, title, body, dueDate.getTime(), tag);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void scheduleReminderAt(Context context, String title, String body, long timeInMillis, String tag) {
        try {
            long delay = Math.max(0, timeInMillis - System.currentTimeMillis());

            Data data = new Data.Builder()
                    .putString("title", title)
                    .putString("body", body)
                    .build();

            OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .addTag(tag)
                    .build();

            WorkManager.getInstance(context).enqueue(workRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
