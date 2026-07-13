package com.example.pawcare;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * NotificationReceiver — BroadcastReceiver placeholder.
 * WorkManager (ReminderWorker) handles the actual notification firing.
 * This receiver is kept for future direct alarm-based notifications if needed.
 */
public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Handled by ReminderWorker — no action needed here
    }
}
