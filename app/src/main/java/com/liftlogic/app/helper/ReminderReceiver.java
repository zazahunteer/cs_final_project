package com.liftlogic.app.helper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.liftlogic.app.R;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "reminders";
    private static final int NOTIFICATION_ID = 1;

    @Override
    public void onReceive(Context context, Intent intent) {
        showNotification(context);
        ReminderScheduler.scheduleNext(context);
    }

    private void showNotification(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.reminders), NotificationManager.IMPORTANCE_DEFAULT));

        Intent openApp = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(context, CHANNEL_ID);
        builder.setSmallIcon(R.drawable.ic_launcher_foreground);
        builder.setContentTitle(context.getString(R.string.reminder_title));
        builder.setContentText(context.getString(R.string.reminder_text));
        builder.setContentIntent(pendingIntent);
        builder.setAutoCancel(true);
        manager.notify(NOTIFICATION_ID, builder.build());
    }
}
