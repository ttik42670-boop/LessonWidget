package com.lesson.glass;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    static final String PREF = "lesson_glass";
    static final String[] DAYS = {"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота"};
    static final String[] SHORT_DAYS = {"ПН","ВТ","СР","ЧТ","ПТ","СБ"};
    static final String[] DEFAULT_SUBJECTS = {"Математика","Русский язык","История","Английский","Физкультура","Литература"};
    private int BG, PANEL, PANEL_LIGHT, ACCENT, MUTED, STROKE, PRIMARY, DANGER, TEXT;
    private static final String[] THEME_NAMES = {"Зелёная", "Красная", "Голубая", "Серая", "Чёрная", "Оранжевая", "Фиолетовая", "Розовая"};
    private static final int[][] PALETTES = {
        {0xFF0D1C17,0xFF172B23,0xFF1D3A2D,0xFF75E0A3,0xFFA9C9B7,0xFF345B48,0xFF24764F,0xFFFF9B9B,0xFFF3FFF7},
        {0xFF1D1013,0xFF321B20,0xFF46232B,0xFFFF8292,0xFFD6B0B6,0xFF70404A,0xFFA83D50,0xFFFFA0A0,0xFFFFF5F6},
        {0xFF0C131E,0xFF1B2839,0xFF1C2D42,0xFF6FB5FF,0xFF9EB2C9,0xFF405C79,0xFF285783,0xFFFF9A9A,0xFFF4F8FF},
        {0xFF17191D,0xFF292D33,0xFF343A43,0xFFB8C2D1,0xFFA6AFBC,0xFF515B68,0xFF596675,0xFFFFA0A0,0xFFF5F6F8},
        {0xFF050505,0xFF151515,0xFF202020,0xFFE0E0E0,0xFFAAAAAA,0xFF444444,0xFF383838,0xFFFF9B9B,0xFFFFFFFF},
        {0xFF20160D,0xFF352316,0xFF4A2E19,0xFFFFB366,0xFFD9B99A,0xFF76502F,0xFF9A571F,0xFFFFA0A0,0xFFFFF7EF},
        {0xFF171126,0xFF29203D,0xFF392B55,0xFFC2A0FF,0xFFC0B2D8,0xFF594779,0xFF6745A5,0xFFFFA0B0,0xFFFAF5FF},
        {0xFF21131C,0xFF38202F,0xFF4D2B40,0xFFFF9BCB,0xFFD8B2C7,0xFF75445F,0xFFA04475,0xFFFFA0B0,0xFFFFF5FA}
    };

    private LinearLayout root, dayBar, lessonsBox;
    private TextView dayHeading, currentTitle, timerText, countText;
    private int selectedDay = 0;
    private final SharedPreferences prefs() { return getSharedPreferences(PREF, MODE_PRIVATE); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        migrateAndInitialize();
        setPalette();
        getWindow().setStatusBarColor(BG);
        int today = todayIndex();
        selectedDay = today < 0 ? 0 : today;
        buildUi();
        render();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    private GradientDrawable panel(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private TextView action(String value, boolean primary) {
        TextView t = label(value, 14, primary ? TEXT : ACCENT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(15), dp(12), dp(15), dp(12));
        t.setBackground(panel(primary ? PRIMARY : PANEL, primary ? ACCENT : STROKE, 15));
        return t;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(30));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = label("LESSON GLASS   /   SMART SCHEDULE", 10, ACCENT, true);
        brand.setLetterSpacing(.15f);
        root.addView(brand);

        TextView title = label("Какой сейчас урок?", 27, Color.WHITE, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(9);
        root.addView(title, p);

        TextView subtitle = label("Твоё расписание — под твоими правилами", 13, MUTED, false);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(5); root.addView(subtitle, p);
        
        TextView themeButton = action("Цвет оформления: " + THEME_NAMES[prefs().getInt("theme", 2)], false);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(14); root.addView(themeButton, p);
        themeButton.setOnClickListener(v -> showThemePicker());

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        hero.setBackground(panel(PANEL_LIGHT, STROKE, 24));
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(20); root.addView(hero, p);
        hero.addView(label("СЕЙЧАС", 10, ACCENT, true));
        currentTitle = label("Проверяем расписание…", 22, Color.WHITE, true);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(8); hero.addView(currentTitle, p);
        timerText = label("", 13, MUTED, false);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(7); hero.addView(timerText, p);

        TextView section = label("Расписание по дням", 19, Color.WHITE, true);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(24); root.addView(section, p);
        TextView explanation = label("Выбери день, добавляй или удаляй уроки и меняй время.", 12, MUTED, false);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(5); root.addView(explanation, p);

        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        dayBar = new LinearLayout(this);
        dayBar.setOrientation(LinearLayout.HORIZONTAL);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(15); root.addView(horizontal, p);
        horizontal.addView(dayBar);

        LinearLayout dayHeader = new LinearLayout(this);
        dayHeader.setGravity(Gravity.CENTER_VERTICAL);
        dayHeader.setOrientation(LinearLayout.HORIZONTAL);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(22); root.addView(dayHeader, p);
        dayHeading = label(DAYS[0], 18, Color.WHITE, true);
        dayHeader.addView(dayHeading, new LinearLayout.LayoutParams(0, -2, 1));
        countText = label("", 12, MUTED, false);
        dayHeader.addView(countText);

        lessonsBox = new LinearLayout(this);
        lessonsBox.setOrientation(LinearLayout.VERTICAL);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(12); root.addView(lessonsBox, p);

        TextView add = action("+  Добавить урок", true);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(10); root.addView(add, p);
        add.setOnClickListener(v -> addLesson());

        TextView footer = label("Изменения сохраняются автоматически. Виджет обновляется вместе с расписанием.", 11, 0xFF8296AE, false);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(22); root.addView(footer, p);
    }

    private void setPalette() {
        int index = Math.max(0, Math.min(PALETTES.length - 1, prefs().getInt("theme", 2)));
        int[] c = PALETTES[index];
        BG=c[0]; PANEL=c[1]; PANEL_LIGHT=c[2]; ACCENT=c[3]; MUTED=c[4];
        STROKE=c[5]; PRIMARY=c[6]; DANGER=c[7]; TEXT=c[8];
    }

    private void showThemePicker() {
        int selected = prefs().getInt("theme", 2);
        new AlertDialog.Builder(this).setTitle("Цвет оформления")
            .setSingleChoiceItems(THEME_NAMES, selected, (dialog, which) -> {
                prefs().edit().putInt("theme", which).apply();
                setPalette();
                dialog.dismiss();
                buildUi();
                render();
                LessonWidgetProvider.updateAll(this);
            }).setNegativeButton("Закрыть", null).show();
    }

    private void migrateAndInitialize() {
        if (prefs().getBoolean("weekly_initialized", false)) return;
        String oldSubjects = prefs().getString("subjects", null);
        String oldTimes = prefs().getString("times", null);
        String[] oldS = oldSubjects == null ? DEFAULT_SUBJECTS : oldSubjects.split("\\|", -1);
        String[] oldT = oldTimes == null ? new String[0] : oldTimes.split(";");
        SharedPreferences.Editor e = prefs().edit();
        for (int day = 0; day < 6; day++) {
            int count = (day == 0 && oldSubjects != null) ? Math.max(1, Math.min(12, oldS.length)) : DEFAULT_SUBJECTS.length;
            e.putInt(key(day, "count"), count);
            for (int i = 0; i < count; i++) {
                String subject = (day == 0 && oldSubjects != null && i < oldS.length && !oldS[i].trim().isEmpty()) ? oldS[i].trim() : DEFAULT_SUBJECTS[i % DEFAULT_SUBJECTS.length];
                int start = 8 * 60 + 30 + i * 55 + (i >= 3 ? 10 : 0);
                int end = start + 45;
                if (day == 0 && i < oldT.length) {
                    String[] pair = oldT[i].split(",");
                    if (pair.length > 1) { start = parseTime(pair[0], start); end = parseTime(pair[1], end); }
                }
                e.putString(key(day, "subject_" + i), subject);
                e.putInt(key(day, "start_" + i), start);
                e.putInt(key(day, "end_" + i), end);
            }
        }
        e.putBoolean("weekly_initialized", true).apply();
    }

    private String key(int day, String field) { return "day_" + day + "_" + field; }
    private int count(int day) { return prefs().getInt(key(day, "count"), DEFAULT_SUBJECTS.length); }
    private String subject(int day, int i) { return prefs().getString(key(day, "subject_" + i), "Урок " + (i + 1)); }
    private int start(int day, int i) { return prefs().getInt(key(day, "start_" + i), 510 + i * 55); }
    private int end(int day, int i) { return prefs().getInt(key(day, "end_" + i), start(day, i) + 45); }
    private int parseTime(String value, int fallback) {
        try { String[] a = value.trim().split(":"); return Integer.parseInt(a[0]) * 60 + Integer.parseInt(a[1]); }
        catch (Exception ex) { return fallback; }
    }
    private String clock(int minutes) { return String.format(Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60); }

    private void render() {
        dayBar.removeAllViews();
        for (int d = 0; d < 6; d++) {
            final int day = d;
            TextView chip = label(SHORT_DAYS[d], 12, selectedDay == d ? Color.WHITE : MUTED, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(18), dp(12), dp(18), dp(12));
            chip.setBackground(panel(selectedDay == d ? PRIMARY : PANEL, selectedDay == d ? ACCENT : STROKE, 14));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, -2); cp.rightMargin = dp(7); dayBar.addView(chip, cp);
            chip.setOnClickListener(v -> { selectedDay = day; render(); });
        }
        dayHeading.setText(DAYS[selectedDay]);
        countText.setText(count(selectedDay) + " уроков");
        lessonsBox.removeAllViews();
        for (int i = 0; i < count(selectedDay); i++) addLessonRow(i);
        updateCurrentCard();
    }

    private void addLessonRow(int index) {
        final int i = index;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(panel(PANEL, STROKE, 18));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.bottomMargin = dp(9); lessonsBox.addView(card, cp);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(top);
        TextView number = label(String.format(Locale.getDefault(), "%02d", i + 1), 13, ACCENT, true);
        top.addView(number, new LinearLayout.LayoutParams(dp(34), -2));
        TextView name = label(subject(selectedDay, i), 15, Color.WHITE, true);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView editName = action("Изменить", false);
        editName.setTextSize(11);
        top.addView(editName);
        editName.setOnClickListener(v -> editSubject(i));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.topMargin = dp(10); card.addView(bottom, bp);
        TextView startTime = action("Начало  " + clock(start(selectedDay, i)), false);
        startTime.setTextSize(12);
        bottom.addView(startTime, new LinearLayout.LayoutParams(0, -2, 1));
        TextView endTime = action("Конец  " + clock(end(selectedDay, i)), false);
        endTime.setTextSize(12);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, -2, 1); ep.leftMargin = dp(7); bottom.addView(endTime, ep);
        startTime.setOnClickListener(v -> pickTime(i, true));
        endTime.setOnClickListener(v -> pickTime(i, false));

        TextView remove = label("Удалить урок", 11, 0xFFFF9A9A, true);
        remove.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.topMargin = dp(8); card.addView(remove, rp);
        remove.setOnClickListener(v -> removeLesson(i));
    }

    private void editSubject(int index) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(subject(selectedDay, index));
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(MUTED);
        input.setPadding(dp(12), dp(8), dp(12), dp(8));
        input.setBackground(panel(PANEL, ACCENT, 12));
        new AlertDialog.Builder(this).setTitle("Название предмета").setView(input)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", (dialog, which) -> {
                String value = input.getText().toString().trim();
                if (!value.isEmpty()) prefs().edit().putString(key(selectedDay, "subject_" + index), value).apply();
                afterChange();
            }).show();
    }

    private void pickTime(int index, boolean isStart) {
        int value = isStart ? start(selectedDay, index) : end(selectedDay, index);
        new TimePickerDialog(this, (view, hour, minute) -> {
            int chosen = hour * 60 + minute;
            if (isStart) {
                prefs().edit().putInt(key(selectedDay, "start_" + index), chosen)
                    .putInt(key(selectedDay, "end_" + index), chosen >= end(selectedDay, index) ? Math.min(1439, chosen + 45) : end(selectedDay, index)).apply();
            } else {
                if (chosen <= start(selectedDay, index)) { toast("Время окончания должно быть позже начала"); return; }
                prefs().edit().putInt(key(selectedDay, "end_" + index), chosen).apply();
            }
            afterChange();
        }, value / 60, value % 60, true).show();
    }

    private void addLesson() {
        int n = count(selectedDay);
        if (n >= 12) { toast("Максимум 12 уроков в день"); return; }
        int newStart = n == 0 ? 8 * 60 + 30 : Math.min(22 * 60 + 30, end(selectedDay, n - 1) + 10);
        int newEnd = Math.min(23 * 60 + 59, newStart + 45);
        SharedPreferences.Editor e = prefs().edit();
        e.putInt(key(selectedDay, "count"), n + 1);
        e.putString(key(selectedDay, "subject_" + n), "Новый предмет");
        e.putInt(key(selectedDay, "start_" + n), newStart);
        e.putInt(key(selectedDay, "end_" + n), newEnd);
        e.apply();
        afterChange();
    }

    private void removeLesson(int index) {
        int n = count(selectedDay);
        if (n <= 1) { toast("В расписании должен остаться хотя бы один урок"); return; }
        SharedPreferences.Editor e = prefs().edit();
        for (int i = index; i < n - 1; i++) {
            e.putString(key(selectedDay, "subject_" + i), subject(selectedDay, i + 1));
            e.putInt(key(selectedDay, "start_" + i), start(selectedDay, i + 1));
            e.putInt(key(selectedDay, "end_" + i), end(selectedDay, i + 1));
        }
        e.remove(key(selectedDay, "subject_" + (n - 1)));
        e.remove(key(selectedDay, "start_" + (n - 1)));
        e.remove(key(selectedDay, "end_" + (n - 1)));
        e.putInt(key(selectedDay, "count"), n - 1).apply();
        afterChange();
    }

    private void afterChange() {
        render();
        LessonWidgetProvider.updateAll(this);
        sendBroadcast(new android.content.Intent(this, LessonWidgetProvider.class).setAction(LessonWidgetProvider.ACTION));
    }

    private int todayIndex() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return day == Calendar.SUNDAY ? -1 : day - Calendar.MONDAY;
    }

    private void updateCurrentCard() {
        int day = todayIndex();
        if (day < 0) {
            currentTitle.setText("Сегодня выходной");
            timerText.setText("Можно отдохнуть ✦");
            return;
        }
        int now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 + Calendar.getInstance().get(Calendar.MINUTE);
        int active = -1, next = -1;
        for (int i = 0; i < count(day); i++) {
            if (now >= start(day, i) && now < end(day, i)) active = i;
            if (now < start(day, i) && next < 0) next = i;
        }
        if (active >= 0) {
            currentTitle.setText(subject(day, active));
            timerText.setText("До звонка " + (end(day, active) - now) + " мин.   •   " + clock(start(day, active)) + "–" + clock(end(day, active)));
        } else if (next >= 0) {
            currentTitle.setText("Следующий: " + subject(day, next));
            timerText.setText("Начнётся через " + (start(day, next) - now) + " мин.   •   " + clock(start(day, next)));
        } else {
            currentTitle.setText("Уроки закончились");
            timerText.setText("На сегодня всё. Хорошего отдыха!");
        }
    }

    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
}
