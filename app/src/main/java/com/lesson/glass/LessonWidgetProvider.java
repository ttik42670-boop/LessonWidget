package com.lesson.glass;

import android.Manifest;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;
import android.widget.RemoteViews;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.InputStream;
import java.util.*;

public class LessonWidgetProvider extends AppWidgetProvider {
 public static final String ACTION="com.lesson.glass.UPDATE";
 static String key(int d,String s){return "d"+d+"_"+s;}
 static int value(Context c,int d,String field,int fallback){return c.getSharedPreferences(MainActivity.PREF,0).getInt(key(d,field),fallback);}
 static String subject(Context c,int d,int i){return c.getSharedPreferences(MainActivity.PREF,0).getString(key(d,"name"+i),"Урок "+(i+1));}
 static String clock(int m){return String.format(Locale.getDefault(),"%02d:%02d",m/60,m%60);}
 static int defaultStart(int i){int[] a={510,565,630,695,750};return i<5?a[i]:750+(i-4)*55;}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){updateAll(c);schedule(c);}
 @Override public void onEnabled(Context c){updateAll(c);schedule(c);}
 @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle options){render(c,m,id);}
 @Override public void onRestored(Context c,int[] oldIds,int[] newIds){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:newIds)render(c,m,id);schedule(c);}
 @Override public void onDisabled(Context c){ensureSchedule(c);}
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(i!=null&&(ACTION.equals(i.getAction())||Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()))){updateAll(c);schedule(c);notifyLessonStart(c);}}
 public static void ensureSchedule(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);boolean hasWidgets=m.getAppWidgetIds(new ComponentName(c,LessonWidgetProvider.class)).length>0;boolean notifications=c.getSharedPreferences(MainActivity.PREF,0).getBoolean("notify",true);Intent i=new Intent(c,LessonWidgetProvider.class).setAction(ACTION);PendingIntent pi=PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a==null)return;if(hasWidgets||notifications)a.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,SystemClock.elapsedRealtime()+60000,60000,pi);else a.cancel(pi);}
 static void schedule(Context c){ensureSchedule(c);}
 public static void updateAll(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);int[] ids=m.getAppWidgetIds(new ComponentName(c,LessonWidgetProvider.class));for(int id:ids){try{render(c,m,id);}catch(RuntimeException ex){RemoteViews fallback=new RemoteViews(c.getPackageName(),R.layout.lesson_widget);fallback.setViewVisibility(R.id.widget_wallpaper,android.view.View.GONE);fallback.setTextViewText(R.id.widget_subject,"Открой приложение");fallback.setTextViewText(R.id.widget_timer,"Обнови расписание");try{m.updateAppWidget(id,fallback);}catch(RuntimeException ignored){}}}}
 static void render(Context c,AppWidgetManager m,int id){
  Calendar cal=Calendar.getInstance();int dow=cal.get(Calendar.DAY_OF_WEEK),d=dow==Calendar.SUNDAY?-1:dow-2,now=cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE);
  if(d==5&&!c.getSharedPreferences(MainActivity.PREF,0).getBoolean("saturday_enabled",true))d=-1;RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.lesson_widget);String headline,detail,nextText;int remaining=0;String remainingLabel="ДО УРОКА";
  if(d<0){headline="Сегодня выходной";detail="Можно отдохнуть";nextText="До понедельника";}
  else{int n=value(c,d,"count",5),active=-1,next=-1;for(int x=0;x<n;x++){int s=value(c,d,"start"+x,defaultStart(x)),e=value(c,d,"end"+x,s+45);if(now>=s&&now<e)active=x;if(now<s&&next<0)next=x;}
   if(active>=0){int s=value(c,d,"start"+active,defaultStart(active)),e=value(c,d,"end"+active,s+45);headline=subject(c,d,active);detail=clock(s)+" – "+clock(e);remaining=e-now;remainingLabel="ДО КОНЦА";}
   else if(next>=0){int s=value(c,d,"start"+next,defaultStart(next));headline=subject(c,d,next);detail="Начало в "+clock(s);remaining=Math.max(0,s-now);}
   else{headline="Уроки закончились";detail="Хорошего отдыха!";}
   int ni=active>=0?active+1:next;if(ni>=0&&ni<n)nextText=subject(c,d,ni)+" · "+clock(value(c,d,"start"+ni,defaultStart(ni)))+" – "+clock(value(c,d,"end"+ni,defaultStart(ni)+45));else nextText="Следующих уроков нет";
  }
  v.setTextViewText(R.id.widget_day,d<0?(dow==Calendar.SUNDAY?"ВОСКРЕСЕНЬЕ · СЕЙЧАС":"ВЫХОДНОЙ · СЕЙЧАС"):"СЕЙЧАС · "+MainActivity.SHORT[d]);v.setTextViewText(R.id.widget_subject,headline);v.setTextViewText(R.id.widget_timer,detail);v.setTextViewText(R.id.widget_remaining,remaining+" мин");v.setTextViewText(R.id.widget_remaining_label,remainingLabel);v.setTextViewText(R.id.widget_next,nextText);
  int theme=c.getSharedPreferences(MainActivity.PREF,0).getInt("theme",3);int background=theme==0?R.drawable.widget_background_green:theme==1?R.drawable.widget_background_red:theme==3?R.drawable.widget_background_gray:theme==4?R.drawable.widget_background_black:theme==5?R.drawable.widget_background_orange:theme==6?R.drawable.widget_background_purple:theme==7?R.drawable.widget_background_pink_alt:R.drawable.widget_background;v.setInt(R.id.widget_root,"setBackgroundResource",background);
  int timerBackground=theme==0?R.drawable.widget_background_green:theme==1?R.drawable.widget_background_red:theme==2?R.drawable.widget_background:theme==3?R.drawable.widget_background_gray:theme==4?R.drawable.widget_background_black:theme==5?R.drawable.widget_background_orange:theme==6?R.drawable.widget_background_purple:R.drawable.widget_background_pink_alt;
  v.setInt(R.id.widget_timer_box,"setBackgroundResource",timerBackground);
  String wallpaper=c.getSharedPreferences(MainActivity.PREF,0).getString("wallpaper_uri",null);
  if(wallpaper!=null){try(InputStream in=c.getContentResolver().openInputStream(Uri.parse(wallpaper))){BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeStream(in,null,bounds);int sample=1;while(bounds.outWidth/sample>640||bounds.outHeight/sample>400)sample*=2;BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;opts.inPreferredConfig=Bitmap.Config.RGB_565;try(InputStream image=c.getContentResolver().openInputStream(Uri.parse(wallpaper))){Bitmap bitmap=BitmapFactory.decodeStream(image,null,opts);if(bitmap!=null){v.setViewVisibility(R.id.widget_wallpaper,android.view.View.VISIBLE);v.setImageViewBitmap(R.id.widget_wallpaper,bitmap);}}}catch(Exception ignored){v.setViewVisibility(R.id.widget_wallpaper,android.view.View.GONE);}}
  else v.setViewVisibility(R.id.widget_wallpaper,android.view.View.GONE);
  int textColor=theme==0?0xFFEAF7F0:theme==1?0xFFFFF0F2:theme==2?0xFFF0F6FF:theme==4?0xFFFFFFFF:theme==5?0xFFFFF5E9:theme==6?0xFFFAF5FF:theme==7?0xFFFFF5FA:0xFFF5F6F8;v.setTextColor(R.id.widget_subject,textColor);v.setTextColor(R.id.widget_remaining,textColor);v.setTextColor(R.id.widget_next,textColor);
  Intent open=new Intent(c,MainActivity.class);PendingIntent click=PendingIntent.getActivity(c,1,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_root,click);m.updateAppWidget(id,v);
 }
 static void notifyLessonStart(Context c){
  if(!c.getSharedPreferences(MainActivity.PREF,0).getBoolean("notify",true))return;Calendar cal=Calendar.getInstance();int d=cal.get(Calendar.DAY_OF_WEEK)==Calendar.SUNDAY?-1:cal.get(Calendar.DAY_OF_WEEK)-2;if(d<0||(d==5&&!c.getSharedPreferences(MainActivity.PREF,0).getBoolean("saturday_enabled",true)))return;
  int now=cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE),n=value(c,d,"count",5);
  for(int i=0;i<n;i++){if(value(c,d,"start"+i,defaultStart(i))!=now)continue;String stamp=cal.get(Calendar.YEAR)+"-"+cal.get(Calendar.DAY_OF_YEAR)+"-"+d+"-"+i;if(stamp.equals(c.getSharedPreferences(MainActivity.PREF,0).getString("last_notice","")))return;c.getSharedPreferences(MainActivity.PREF,0).edit().putString("last_notice",stamp).apply();
   if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
   String channel="lessons";NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(channel,"Уроки",NotificationManager.IMPORTANCE_DEFAULT));
   Intent open=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,7,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);b.setSmallIcon(R.drawable.ic_lesson_launcher).setContentTitle("Начинается урок").setContentText(subject(c,d,i)).setContentIntent(pi).setAutoCancel(true);if(c.getSharedPreferences(MainActivity.PREF,0).getBoolean("vibrate",true))b.setVibrate(new long[]{0,250,120,250});nm.notify(1000+i,b.build());return;
  }
 }
}