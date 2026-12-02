package com.lesson.glass;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF="lesson_glass";
    private static final String[] DAYS={"Пн","Вт","Ср","Чт","Пт","Сб"};
    private static final String[] DEFAULTS={"Математика","Русский язык","История","Английский","Физкультура","Литература","География","Биология"};
    private LinearLayout root, scheduleBox;
    private TextView currentTitle, timerText, dayText;
    private final int bg=Color.rgb(15,23,35), panel=Color.rgb(31,45,63), blue=Color.rgb(117,185,255);

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);build();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private static String join(String[] values,String separator){StringBuilder b=new StringBuilder();for(String value:values){if(b.length()>0)b.append(separator);b.append(value);}return b.toString();}
    private void build(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(22),dp(20),dp(28));root.setBackgroundColor(bg);scroll.addView(root);setContentView(scroll);
        TextView brand=text("LESSON GLASS  •  РАСПИСАНИЕ",11,blue,true);brand.setLetterSpacing(.12f);root.addView(brand);
        TextView title=text("Какой сейчас урок?",27,Color.WHITE,true);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(10);root.addView(title,tp);
        dayText=text(dayName(),13,0xFF9FB2C9,false);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(5);root.addView(dayText,tp);
        LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);hero.setPadding(dp(20),dp(20),dp(20),dp(20));hero.setBackground(shape(panel,0xFF40536A));tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(22);root.addView(hero,tp);
        hero.addView(text("ТЕКУЩИЙ СТАТУС",10,blue,true));
        currentTitle=text("Загрузка…",23,Color.WHITE,true);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(9);hero.addView(currentTitle,tp);
        timerText=text(" ",14,0xFFB8C9DC,false);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(8);hero.addView(timerText,tp);
        Button edit=new Button(this);edit.setText("Настроить расписание");edit.setTextColor(Color.WHITE);edit.setAllCaps(false);edit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF315F8E));tp=new LinearLayout.LayoutParams(-1,dp(52));tp.topMargin=dp(16);root.addView(edit,tp);edit.setOnClickListener(v->editSchedule());
        TextView h=text("Расписание на сегодня",18,Color.WHITE,true);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(25);root.addView(h,tp);
        scheduleBox=new LinearLayout(this);scheduleBox.setOrientation(1);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(12);root.addView(scheduleBox,tp);
        TextView hint=text("Виджет обновляется автоматически. Расписание хранится на телефоне и работает без интернета.",12,0xFF8296AE,false);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(20);root.addView(hint,tp);refresh();
    }
    private String dayName(){int d=Calendar.getInstance().get(Calendar.DAY_OF_WEEK);return d==1?"Воскресенье":DAYS[Math.max(0,Math.min(5,d-2))];}
    private String[] subjects(){return getSharedPreferences(PREF,0).getString("subjects",join(DEFAULTS,"|")).split("\\|",-1);}
    private int[][] times(){String raw=getSharedPreferences(PREF,0).getString("times","08:30,09:15;09:25,10:10;10:20,11:05;11:25,12:10;12:20,13:05;13:15,14:00;14:10,14:55;15:05,15:50");String[] a=raw.split(";");int[][] out=new int[a.length][2];for(int i=0;i<a.length;i++){String[] p=a[i].split(",");out[i][0]=mins(p[0]);out[i][1]=mins(p.length>1?p[1]:"00:00");}return out;}
    private int mins(String s){try{String[] p=s.split(":");return Integer.parseInt(p[0])*60+Integer.parseInt(p[1]);}catch(Exception e){return 0;}}
    private String clock(int m){return String.format(Locale.getDefault(),"%02d:%02d",m/60,m%60);}
    private void refresh(){
        String[] subs=subjects();int[][] ts=times();Calendar c=Calendar.getInstance();int now=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);int idx=-1,next=-1;
        for(int i=0;i<ts.length;i++){if(now>=ts[i][0]&&now<ts[i][1])idx=i;if(now<ts[i][0]&&next<0)next=i;}
        if(idx>=0){currentTitle.setText(idx<subs.length?subs[idx]:"Урок "+(idx+1));timerText.setText("До звонка: "+(ts[idx][1]-now)+" мин.  •  "+clock(ts[idx][0])+"–"+clock(ts[idx][1]));}
        else if(next>=0){currentTitle.setText("Следующий: "+(next<subs.length?subs[next]:"Урок "+(next+1)));timerText.setText("Начнётся через "+(ts[next][0]-now)+" мин.  •  "+clock(ts[next][0]));}
        else{currentTitle.setText("Уроки закончились");timerText.setText("Можно отдыхать ✦");}
        scheduleBox.removeAllViews();for(int i=0;i<ts.length;i++){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(14),dp(12),dp(14),dp(12));row.setBackground(shape(0xFF202E40,0xFF34465C));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(7);scheduleBox.addView(row,rp);TextView n=text(String.valueOf(i+1),14,blue,true);row.addView(n,new LinearLayout.LayoutParams(dp(28),-2));TextView sub=text(i<subs.length?subs[i]:"Урок "+(i+1),14,Color.WHITE,true);row.addView(sub,new LinearLayout.LayoutParams(0,-2,1));row.addView(text(clock(ts[i][0])+"–"+clock(ts[i][1]),12,0xFF9FB2C9,false));}
        LessonWidgetProvider.updateAll(this);
    }
    private void editSchedule(){
        EditText input=new EditText(this);input.setText(join(subjects(),"\\n"));input.setHint("Один предмет на строку");input.setTextColor(Color.WHITE);input.setHintTextColor(0xFF91A4BA);input.setMinLines(6);input.setBackground(shape(panel,0xFF40536A));input.setPadding(dp(14),dp(12),dp(14),dp(12));
        new AlertDialog.Builder(this).setTitle("Предметы по порядку").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{String[] a=input.getText().toString().split("\\n");StringBuilder j=new StringBuilder();for(String x:a)if(!x.trim().isEmpty()){if(j.length()>0)j.append("|");j.append(x.trim());}getSharedPreferences(PREF,0).edit().putString("subjects",j.toString()).apply();refresh();}).show();
    }
}
