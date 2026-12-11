package com.liftlogic.app.helper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Calendar;

public class ReminderScheduler {

    public static final String PREFS_NAME = "reminder";
    public static final String KEY_HOUR = "hour";
    public static final String KEY_MINUTE = "minute";
    public static final int DEFAULT_HOUR = 18;
    private static final String KEY_DAY = "day";

    public static void saveDays(Context context, ArrayList<Integer> trainingDays) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        for (int day = 1; day <= 7; day++) {
            editor.putBoolean(KEY_DAY + day, trainingDays.contains(day));
        }
        editor.apply();
        scheduleNext(context);
    }

    public static void scheduleNext(Context context) {
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar next = findNextTime(context);
        if (next == null) {
            alarmManager.cancel(pendingIntent);
        } else {
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pendingIntent);
        }
    }

    private static Calendar findNextTime(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Calendar now = Calendar.getInstance();
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, prefs.getInt(KEY_HOUR, DEFAULT_HOUR));
        time.set(Calendar.MINUTE, prefs.getInt(KEY_MINUTE, 0));
        time.set(Calendar.SECOND, 0);
        for (int i = 0; i <= 7; i++) {
            boolean isTrainingDay = prefs.getBoolean(KEY_DAY + time.get(Calendar.DAY_OF_WEEK), false);
            if (isTrainingDay && time.after(now)) {
                return time;
            }
            time.add(Calendar.DAY_OF_MONTH, 1);
        }
        return null;
    }
}
