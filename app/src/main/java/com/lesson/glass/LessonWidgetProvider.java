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

    private static int[] palette(int theme) {
        switch (theme) {
            case 0: return new int[]{0xFF172B23,0xFF75E0A3,0xFFA9C9B7,0xFFF3FFF7};
            case 1: return new int[]{0xFF321B20,0xFFFF8292,0xFFD6B0B6,0xFFFFF5F6};
            case 3: return new int[]{0xFF292D33,0xFFB8C2D1,0xFFA6AFBC,0xFFF5F6F8};
            case 4: return new int[]{0xFF151515,0xFFE0E0E0,0xFFAAAAAA,0xFFFFFFFF};
            case 5: return new int[]{0xFF352316,0xFFFFB366,0xFFD9B99A,0xFFFFF7EF};
            case 6: return new int[]{0xFF29203D,0xFFC2A0FF,0xFFC0B2D8,0xFFFAF5FF};
            case 7: return new int[]{0xFF38202F,0xFFFF9BCB,0xFFD8B2C7,0xFFFFF5FA};
            default: return new int[]{0xFF1B2839,0xFF6FB5FF,0xFF9EB2C9,0xFFF4F8FF};
        }
    }

    private static int backgroundFor(int theme) {
        switch (theme) {
            case 0: return R.drawable.widget_background_green;
            case 1: return R.drawable.widget_background_red;
            case 3: return R.drawable.widget_background_gray;
            case 4: return R.drawable.widget_background_black;
            case 5: return R.drawable.widget_background_orange;
            case 6: return R.drawable.widget_background_purple;
            case 7: return R.drawable.widget_background_pink_alt;
            default: return R.drawable.widget_background;
        }
    }

    private static void render(Context context, AppWidgetManager manager, int id) {
        Calendar calendar = Calendar.getInstance();
        int dow = calendar.get(Calendar.DAY_OF_WEEK);
        int day = dow == Calendar.SUNDAY ? -1 : dow - Calendar.MONDAY;
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.lesson_widget);
        int theme = context.getSharedPreferences(MainActivity.PREF, Context.MODE_PRIVATE).getInt("theme", 2);
        int[] colors = palette(theme);
        views.setInt(R.id.widget_root, "setBackgroundResource", backgroundFor(theme));
        views.setTextColor(R.id.widget_day, colors[1]);
        views.setTextColor(R.id.widget_subject, colors[3]);
        views.setTextColor(R.id.widget_timer, colors[2]);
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
