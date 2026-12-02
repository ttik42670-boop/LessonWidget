package com.lesson.glass;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;
import java.util.Calendar;
import java.util.Locale;

public class LessonWidgetProvider extends AppWidgetProvider {
    public static final String ACTION = "com.lesson.glass.UPDATE";

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context);
        schedule(context);
    }

    @Override public void onEnabled(Context context) { schedule(context); }

    @Override public void onDisabled(Context context) {
        Intent intent = new Intent(context, LessonWidgetProvider.class).setAction(ACTION);
        PendingIntent pending = PendingIntent.getBroadcast(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.cancel(pending);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && (ACTION.equals(intent.getAction()) || Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))) {
            updateAll(context);
            schedule(context);
        }
    }

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName provider = new ComponentName(context, LessonWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(provider);
        for (int id : ids) render(context, manager, id);
    }

    private static void schedule(Context context) {
        Intent intent = new Intent(context, LessonWidgetProvider.class).setAction(ACTION);
        PendingIntent pending = PendingIntent.getBroadcast(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + 60000L, 60000L, pending);
    }

    private static int value(Context c, int day, String field, int fallback) {
        return c.getSharedPreferences(MainActivity.PREF, Context.MODE_PRIVATE)
            .getInt("day_" + day + "_" + field, fallback);
    }

    private static String subject(Context c, int day, int index) {
        return c.getSharedPreferences(MainActivity.PREF, Context.MODE_PRIVATE)
            .getString("day_" + day + "_subject_" + index, "Урок " + (index + 1));
    }

    private static String clock(int minutes) {
        return String.format(Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60);
    }

    private static void render(Context context, AppWidgetManager manager, int id) {
        Calendar calendar = Calendar.getInstance();
        int dow = calendar.get(Calendar.DAY_OF_WEEK);
        int day = dow == Calendar.SUNDAY ? -1 : dow - Calendar.MONDAY;
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.lesson_widget);
        String dayLabel = day < 0 ? "ВОСКРЕСЕНЬЕ" : MainActivity.SHORT_DAYS[day];
        views.setTextViewText(R.id.widget_day, dayLabel + "  •  РАСПИСАНИЕ");

        String headline;
        String detail;
        if (day < 0) {
            headline = "Сегодня выходной";
            detail = "Можно отдохнуть ✦";
        } else {
            int count = value(context, day, "count", 6);
            int now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
            int active = -1, next = -1;
            for (int i = 0; i < count; i++) {
                int start = value(context, day, "start_" + i, 510 + i * 55);
                int end = value(context, day, "end_" + i, start + 45);
                if (now >= start && now < end) active = i;
                if (now < start && next < 0) next = i;
            }
            if (active >= 0) {
                int end = value(context, day, "end_" + active, 555 + active * 55);
                int start = value(context, day, "start_" + active, 510 + active * 55);
                headline = subject(context, day, active);
                detail = "До звонка " + (end - now) + " мин.  •  " + clock(start) + "–" + clock(end);
            } else if (next >= 0) {
                int start = value(context, day, "start_" + next, 510 + next * 55);
                headline = "Далее: " + subject(context, day, next);
                detail = "Начало через " + (start - now) + " мин.  •  " + clock(start);
            } else {
                headline = "Уроки закончились";
                detail = "Хорошего отдыха!";
            }
        }

        views.setTextViewText(R.id.widget_subject, headline);
        views.setTextViewText(R.id.widget_timer, detail);
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent click = PendingIntent.getActivity(context, 1, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, click);
        manager.updateAppWidget(id, views);
    }
}
