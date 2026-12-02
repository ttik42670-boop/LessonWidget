package com.lesson.glass;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.*;
import android.os.SystemClock;
import android.widget.RemoteViews;
import java.util.*;

public class LessonWidgetProvider extends AppWidgetProvider {
    public static final String ACTION="com.lesson.glass.UPDATE";
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){schedule(c);for(int id:ids)render(c,m,id);}
    @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(ACTION.equals(i.getAction())||Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new android.content.ComponentName(c,LessonWidgetProvider.class)))render(c,m,id);schedule(c);}}
    public static void updateAll(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new android.content.ComponentName(c,LessonWidgetProvider.class)))render(c,m,id);}
    private static void schedule(Context c){Intent i=new Intent(c,LessonWidgetProvider.class).setAction(ACTION);PendingIntent p=PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime()+60000,60000,p);}
    private static void render(Context c,AppWidgetManager m,int id){
        String raw=c.getSharedPreferences("lesson_glass",0).getString("subjects","Математика|Русский язык|История|Английский|Физкультура|Литература|География|Биология");String[] s=raw.split("\\|",-1);
        String t=c.getSharedPreferences("lesson_glass",0).getString("times","08:30,09:15;09:25,10:10;10:20,11:05;11:25,12:10;12:20,13:05;13:15,14:00;14:10,14:55;15:05,15:50").split(";")[0];String[] p=t.split(",");int now=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)*60+Calendar.getInstance().get(Calendar.MINUTE);int idx=-1,next=-1;String[] slots=c.getSharedPreferences("lesson_glass",0).getString("times","08:30,09:15;09:25,10:10;10:20,11:05;11:25,12:10;12:20,13:05;13:15,14:00;14:10,14:55;15:05,15:50").split(";");
        for(int n=0;n<slots.length;n++){String[] z=slots[n].split(",");int st=min(z[0]),en=min(z.length>1?z[1]:"00:00");if(now>=st&&now<en)idx=n;if(now<st&&next<0)next=n;}
        String subject=idx>=0?(idx<s.length?s[idx]:"Урок "+(idx+1)):next>=0?"Далее: "+(next<s.length?s[next]:"Урок "+(next+1)):"Уроки закончились";
        String status=idx>=0?"До звонка "+(min(slots[idx].split(",")[1])-now)+" мин.":next>=0?"Начало через "+(min(slots[next].split(",")[0])-now)+" мин.":"Хорошего отдыха!";
        String[] days={"Вс","Пн","Вт","Ср","Чт","Пт","Сб"};RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.lesson_widget);v.setTextViewText(R.id.widget_day,days[Calendar.getInstance().get(Calendar.DAY_OF_WEEK)-1]+"  •  УРОКИ");v.setTextViewText(R.id.widget_subject,subject);v.setTextViewText(R.id.widget_timer,status);Intent open=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_subject,pi);m.updateAppWidget(id,v);
    }
    private static int min(String x){try{String[] a=x.split(":");return Integer.parseInt(a[0])*60+Integer.parseInt(a[1]);}catch(Exception e){return 0;}}
}
