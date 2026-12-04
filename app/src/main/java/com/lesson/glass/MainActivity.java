package com.lesson.glass;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import java.io.InputStream;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
 static final String PREF="lesson_glass";
 static final String[] DAYS={"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота"};
 static final String[] SHORT={"ПН","ВТ","СР","ЧТ","ПТ","СБ"};
 static final String[] SUBJECTS={"Математика","Физика","История","Английский язык","Информатика"};
 static final int[] DEFAULT_START={510,565,630,695,750};
 static final String[] THEMES={"Зелёная","Красная","Голубая","Серая","Чёрная","Оранжевая","Фиолетовая","Розовая"};
 static final int[][] C={
 {0xFF171B1A,0xCC252C29,0xFF75D6A0,0xFFEAF7F0,0xFF9BAAA2,0x66FFFFFF},
 {0xFF1D171A,0xCC33252A,0xFFFF8292,0xFFFFF0F2,0xFFD0AEB5,0x66FFFFFF},
 {0xFF171B22,0xCC252E3A,0xFF8BBEFF,0xFFF0F6FF,0xFFAEBBD0,0x66FFFFFF},
 {0xFF17191D,0xCC292D33,0xFFCAD2DF,0xFFF5F6F8,0xFFADB5C1,0x88FFFFFF},
 {0xFF08090B,0xCC202124,0xFFE0E0E0,0xFFFFFFFF,0xFFAAAAAA,0x66FFFFFF},
 {0xFF201912,0xCC3A2A1D,0xFFFFB366,0xFFFFF5E9,0xFFD7B99A,0x66FFFFFF},
 {0xFF191522,0xCC30263F,0xFFC5A6FF,0xFFFAF5FF,0xFFC3B5D9,0x77FFFFFF},
 {0xFF1E171D,0xCC3B2935,0xFFFFA6D2,0xFFFFF5FA,0xFFD7B6C8,0x77FFFFFF}};
 int theme=3,day=0,font=0,bg,panel,accent,fg,muted,stroke; LinearLayout root;
 static final String[] ACCENT_NAMES={"Серебристый","Голубой","Фиолетовый","Мятный","Розовый","Оранжевый","Красный","Зелёный"}; static final int[] ACCENTS={0xFFD9DDE5,0xFF8BBEFF,0xFFC5A6FF,0xFF79D9C0,0xFFFFA6D2,0xFFFFB366,0xFFFF8292,0xFF75D6A0};
 SharedPreferences p(){return getSharedPreferences(PREF,MODE_PRIVATE);}
 int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
 @Override public void onCreate(Bundle b){super.onCreate(b);init();theme=p().getInt("theme",3);font=p().getInt("font",0);day=today();if(day<0)day=0;if(day==5&&!p().getBoolean("saturday_enabled",true))day=4;applyColors();LessonWidgetProvider.ensureSchedule(this);if(Build.VERSION.SDK_INT>=33&&p().getBoolean("notify",true)&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},33);showHome();}
 @Override protected void onResume(){super.onResume();if(p().getBoolean("init",false))LessonWidgetProvider.updateAll(this);}
 void init(){if(p().getBoolean("init",false))return;SharedPreferences.Editor e=p().edit();for(int d=0;d<6;d++){e.putInt(k(d,"count"),5);for(int i=0;i<5;i++){int s=DEFAULT_START[i];e.putString(k(d,"name"+i),SUBJECTS[i]);e.putInt(k(d,"start"+i),s);e.putInt(k(d,"end"+i),s+45);}}e.putBoolean("init",true).putBoolean("notify",true).putBoolean("vibrate",true).apply();}
 int today(){int x=Calendar.getInstance().get(Calendar.DAY_OF_WEEK);return x==1?-1:x-2;}
 String k(int d,String s){return "d"+d+"_"+s;} int count(int d){return p().getInt(k(d,"count"),5);}
 String name(int d,int i){return p().getString(k(d,"name"+i),"Урок "+(i+1));}
 int start(int d,int i){return p().getInt(k(d,"start"+i),i<5?DEFAULT_START[i]:750+(i-4)*55);}
 int end(int d,int i){return p().getInt(k(d,"end"+i),start(d,i)+45);}
 String tm(int m){return String.format(Locale.getDefault(),"%02d:%02d",m/60,m%60);}
 void applyColors(){int[] a=C[Math.max(0,Math.min(7,theme))];bg=a[0];panel=a[1];accent=p().getInt("accent_custom",a[2]);fg=a[3];muted=a[4];stroke=a[5];getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(Color.TRANSPARENT);if(android.os.Build.VERSION.SDK_INT>=29){getWindow().setNavigationBarContrastEnforced(false);getWindow().setNavigationBarDividerColor(Color.TRANSPARENT);}if(android.os.Build.VERSION.SDK_INT>=30){getWindow().setDecorFitsSystemWindows(false);}getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);}
 GradientDrawable shape(int color,int border,int rad){int top=Color.argb( Math.min(255,Color.alpha(color)+18),Color.red(color),Color.green(color),Color.blue(color));GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top,color,Color.argb(Math.max(0,Color.alpha(color)-12),Color.red(color),Color.green(color),Color.blue(color))});d.setCornerRadius(dp(rad));d.setStroke(dp(1.15f),border);return d;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size+(font==1?2:font==2?4:0));t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 FrameLayout pageContainer; void setup(String title,String sub){pageContainer=new FrameLayout(this);pageContainer.setBackgroundColor(Color.TRANSPARENT);root=col();root.setPadding(dp(18),dp(15),dp(18),dp(96));applyPageBackground();ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setClipToPadding(false);sc.setBackgroundColor(Color.TRANSPARENT);sc.addView(root);pageContainer.addView(sc,new FrameLayout.LayoutParams(-1,-1));setContentView(pageContainer);if(!title.isEmpty()){LinearLayout h=row();TextView back=text("‹",38,fg,true);h.addView(back,new LinearLayout.LayoutParams(dp(42),dp(48)));back.setOnClickListener(v->showHome());LinearLayout labels=col();labels.addView(text(title,25,fg,true));if(sub!=null&&!sub.isEmpty())labels.addView(text(sub,12,muted,false));h.addView(labels,new LinearLayout.LayoutParams(0,-2,1));root.addView(h);}}
 LinearLayout card(LinearLayout parent,int top){LinearLayout c=col();c.setPadding(dp(17),dp(16),dp(17),dp(16));c.setBackground(shape(panel,stroke,25));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);parent.addView(c,lp);return c;}
 TextView button(String s,boolean primary){TextView t=text(s,15,primary?fg:accent,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(15),dp(13),dp(15),dp(13));t.setMinHeight(dp(52));t.setIncludeFontPadding(false);t.setBackground(shape(panel,stroke,18));return t;}
 void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 void showHome(){
 setup("",null);
 LinearLayout brand=row(),brandText=col();brandText.addView(text("LESSONGLASS   /   SMART SCHEDULE",11,muted,true));brand.addView(brandText,new LinearLayout.LayoutParams(0,-2,1));
 root.addView(brand);
 gap(root,14);root.addView(text("Какой сейчас урок?",27,fg,true));root.addView(text("Твоё расписание — под твоими правилами",14,muted,false));
 gap(root,18);
 int today=today(),n=now(),act=today<0?-1:active(today,n),nx=today<0?-1:next(today,n);
 LinearLayout hero=card(root,18);hero.addView(text("СЕЙЧАС",12,muted,true));gap(hero,7);
 hero.addView(text(today<0?"Сегодня выходной":act>=0?name(today,act):nx>=0?"Следующий: "+name(today,nx):"Уроки закончились",22,fg,true));gap(hero,5);
 hero.addView(text(act>=0?"Идёт сейчас · до конца "+Math.max(0,end(today,act)-n)+" мин.":nx>=0?"Начнётся через "+Math.max(0,start(today,nx)-n)+" мин.   •   "+tm(start(today,nx)):"На сегодня уроков больше нет",14,muted,false));
 section("Расписание по дням");root.addView(text("Выбери день, добавляй или удаляй уроки и меняй время.",13,muted,false));
 LinearLayout days=row();LinearLayout.LayoutParams dayParams=new LinearLayout.LayoutParams(-1,-2);dayParams.topMargin=dp(15);root.addView(days,dayParams);
 for(int i=0;i<(p().getBoolean("saturday_enabled",true)?6:5);i++){final int selected=i;TextView chip=button(SHORT[i],day==i);chip.setTextSize(12);chip.setPadding(dp(8),dp(13),dp(8),dp(13));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.rightMargin=dp(5);days.addView(chip,cp);chip.setOnClickListener(v->{day=selected;showHome();});}
 gap(root,20);LinearLayout heading=row();heading.addView(text(DAYS[day],21,fg,true),new LinearLayout.LayoutParams(0,-2,1));heading.addView(text(count(day)+" уроков",12,muted,false));root.addView(heading);
 for(int i=0;i<count(day);i++)lessonCard(root,i);
 TextView add=button("＋  Добавить урок",true);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(12);root.addView(add,ap);
 add.setOnClickListener(v->{int total=count(day);if(total>=15){toast("Максимум 15 уроков в день");return;}int st=total==0?510:end(day,total-1)+10;p().edit().putInt(k(day,"count"),total+1).putString(k(day,"name"+total),"Новый предмет").putInt(k(day,"start"+total),st).putInt(k(day,"end"+total),st+45).apply();LessonWidgetProvider.updateAll(this);showHome();});
  addBottomNav(0);
 }
 void lessonCard(LinearLayout parent,int i){
 LinearLayout c=card(parent,10),heading=row();c.setPadding(dp(17),dp(7),dp(17),dp(16));TextView del=text("×",25,accent,true);del.setGravity(Gravity.CENTER);del.setIncludeFontPadding(false);LinearLayout.LayoutParams deleteLp=new LinearLayout.LayoutParams(dp(30),dp(34));deleteLp.rightMargin=dp(7);heading.addView(del,deleteLp);del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Удалить урок?").setMessage(name(day,i)).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(x,w)->remove(i)).show());
 heading.addView(text(String.format(Locale.getDefault(),"%02d",i+1),14,muted,true),new LinearLayout.LayoutParams(dp(34),-2));
 heading.addView(text(name(day,i),17,fg,true),new LinearLayout.LayoutParams(0,-2,1));TextView edit=button("Изменить",false);edit.setTextSize(12);heading.addView(edit);c.addView(heading);
 edit.setOnClickListener(v->{EditText input=new EditText(this);input.setSingleLine(true);input.setText(name(day,i));input.setSelection(input.length());new AlertDialog.Builder(this).setTitle("Название урока").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{String value=input.getText().toString().trim();if(!value.isEmpty())p().edit().putString(k(day,"name"+i),value).apply();LessonWidgetProvider.updateAll(this);showHome();}).show();});
 LinearLayout times=row();times.setClipChildren(false);times.setClipToPadding(false);TextView st=button("Начало  "+tm(start(day,i)),false),en=button("Конец  "+tm(end(day,i)),false);st.setTextSize(12);en.setTextSize(12);st.setGravity(Gravity.CENTER);en.setGravity(Gravity.CENTER);st.setSingleLine(true);en.setSingleLine(true);st.setEllipsize(android.text.TextUtils.TruncateAt.END);en.setEllipsize(android.text.TextUtils.TruncateAt.END);st.setPadding(dp(5),dp(9),dp(5),dp(9));en.setPadding(dp(5),dp(9),dp(5),dp(9));st.setMinHeight(dp(64));en.setMinHeight(dp(64));st.setIncludeFontPadding(false);en.setIncludeFontPadding(false);st.setClipToOutline(false);en.setClipToOutline(false);
 LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.topMargin=dp(9);tp.bottomMargin=dp(4);times.addView(st,tp);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-2,1);ep.leftMargin=dp(7);ep.topMargin=dp(9);ep.bottomMargin=dp(4);times.addView(en,ep);c.setClipChildren(false);c.setClipToPadding(false);c.addView(times);
 st.setOnClickListener(v->pick(i,true));en.setOnClickListener(v->pick(i,false));
 
 }
 LinearLayout stat(String title,String value){LinearLayout a=col();a.setPadding(dp(13),dp(13),dp(13),dp(13));a.setBackground(shape(panel,stroke,20));a.addView(text(title,12,muted,false));a.addView(text(value,25,fg,true));return a;}
 int now(){Calendar c=Calendar.getInstance();return c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);}
 int active(int d,int n){for(int i=0;i<count(d);i++)if(n>=start(d,i)&&n<end(d,i))return i;return -1;}
 int next(int d,int n){for(int i=0;i<count(d);i++)if(n<start(d,i))return i;return -1;}
 void showSettings(){setup("Настройки","");section("Расписание");setting(p().getBoolean("saturday_enabled",true)?"Удалить субботу":"Вернуть субботу",p().getBoolean("saturday_enabled",true)?"Убрать субботу из расписания и очистить её уроки":"Снова добавить субботу в расписание",()->{boolean enabled=p().getBoolean("saturday_enabled",true);new AlertDialog.Builder(this).setTitle(enabled?"Удалить субботу?":"Вернуть субботу?").setMessage(enabled?"Все уроки субботы будут удалены.":"Суббота появится с пустым расписанием.").setNegativeButton("Отмена",null).setPositiveButton(enabled?"Удалить":"Добавить",(d,w)->{SharedPreferences.Editor e=p().edit().putBoolean("saturday_enabled",!enabled);if(enabled){e.putInt(k(5,"count"),0);for(int j=0;j<15;j++)e.remove(k(5,"name"+j)).remove(k(5,"start"+j)).remove(k(5,"end"+j));if(day==5)day=4;}else{e.putInt(k(5,"count"),0);}e.apply();LessonWidgetProvider.updateAll(this);showSettings();}).show();});LinearLayout sc=card(root,16);sc.addView(text("🎓  Ваше расписание",17,fg,true));sc.addView(text("Управление расписанием уроков",12,muted,false));sc.setOnClickListener(v->showHome());section("Внешний вид");setting("Фото для фона",p().getString("wallpaper_uri",null)==null?"Выбрать изображение из галереи":"Фото установлено · Нажми, чтобы заменить",()->pickWallpaper());if(p().getString("wallpaper_uri",null)!=null)setting("Убрать фото фона","Вернуть стандартный стеклянный фон",()->{p().edit().remove("wallpaper_uri").apply();LessonWidgetProvider.updateAll(this);showSettings();});setting("Тема оформления",THEMES[theme],()->new AlertDialog.Builder(this).setTitle("Тема оформления").setSingleChoiceItems(THEMES,theme,(x,w)->{theme=w;p().edit().putInt("theme",w).apply();applyColors();x.dismiss();showSettings();LessonWidgetProvider.updateAll(this);}).setNegativeButton("Закрыть",null).show());setting("Акцентный цвет",ACCENT_NAMES[accentIndex()],()->new AlertDialog.Builder(this).setTitle("Акцентный цвет").setSingleChoiceItems(ACCENT_NAMES,accentIndex(),(x,w)->{p().edit().putInt("accent_custom",ACCENTS[w]).apply();applyColors();x.dismiss();showSettings();LessonWidgetProvider.updateAll(this);}).show());setting("Размер шрифта",new String[]{"Обычный","Большой","Очень большой"}[font],()->new AlertDialog.Builder(this).setTitle("Размер шрифта").setSingleChoiceItems(new String[]{"Обычный","Большой","Очень большой"},font,(x,w)->{font=w;p().edit().putInt("font",w).apply();x.dismiss();showSettings();}).show());section("Уведомления");toggle("Уведомления о уроках","Напоминания о начале уроков","notify");toggle("Вибрация","Вибрация при уведомлениях","vibrate");section("Дополнительно");setting("О приложении","Версия 4.0",()->new AlertDialog.Builder(this).setTitle("Какой сейчас урок?").setMessage("Расписание уроков с живым виджетом и уведомлениями.").setPositiveButton("ОК",null).show());TextView save=button("✓  Сохранить настройки",true);root.addView(save);save.setOnClickListener(v->{LessonWidgetProvider.updateAll(this);showHome();});addBottomNav(1);}
 void pickWallpaper(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,7101);}
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==7101&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);p().edit().putString("wallpaper_uri",uri.toString()).apply();LessonWidgetProvider.updateAll(this);showSettings();toast("Фото фона сохранено");}catch(Exception e){toast("Не удалось сохранить фото");}}}
 void applyPageBackground(){String value=p().getString("wallpaper_uri",null);if(value==null){android.graphics.drawable.Drawable background=getDrawable(R.drawable.app_background).mutate();background.setColorFilter(Color.argb(58,Color.red(accent),Color.green(accent),Color.blue(accent)),android.graphics.PorterDuff.Mode.SRC_ATOP);root.setBackground(background);return;}try(InputStream in=getContentResolver().openInputStream(Uri.parse(value))){BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeStream(in,null,bounds);int sample=1;while(bounds.outWidth/sample>1200||bounds.outHeight/sample>1600)sample*=2;try(InputStream image=getContentResolver().openInputStream(Uri.parse(value))){BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;opts.inPreferredConfig=android.graphics.Bitmap.Config.RGB_565;android.graphics.Bitmap bitmap=BitmapFactory.decodeStream(image,null,opts);if(bitmap!=null)root.setBackground(new BitmapDrawable(getResources(),bitmap));else root.setBackgroundResource(R.drawable.app_background);}}catch(Exception e){root.setBackgroundResource(R.drawable.app_background);}}
 int accentIndex(){int value=p().getInt("accent_custom",C[Math.max(0,Math.min(7,theme))][2]);for(int i=0;i<ACCENTS.length;i++)if(ACCENTS[i]==value)return i;return 0;}
 void section(String s){gap(root,20);root.addView(text(s,16,muted,true));}
 void setting(String title,String desc,Runnable action){LinearLayout c=card(root,8);c.addView(text(title,15,fg,true));c.addView(text(desc,12,muted,false));c.setOnClickListener(v->action.run());}
 void toggle(String title,String desc,String key){LinearLayout c=card(root,8);LinearLayout r=row();LinearLayout l=col();l.addView(text(title,15,fg,true));l.addView(text(desc,11,muted,false));r.addView(l,new LinearLayout.LayoutParams(0,-2,1));Switch sw=new Switch(this);sw.setButtonTintList(ColorStateList.valueOf(accent));sw.setChecked(p().getBoolean(key,true));r.addView(sw);c.addView(r);sw.setOnCheckedChangeListener((b,on)->{p().edit().putBoolean(key,on).apply();if(key.equals("notify")){LessonWidgetProvider.ensureSchedule(this);if(on&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},33);}});}
 void pick(int i,boolean isStart){int val=isStart?start(day,i):end(day,i);new TimePickerDialog(this,(v,h,m)->{int t=h*60+m;if(isStart){p().edit().putInt(k(day,"start"+i),t).putInt(k(day,"end"+i),Math.max(t+5,end(day,i))).apply();}else{if(t<=start(day,i)){toast("Окончание должно быть позже начала");return;}p().edit().putInt(k(day,"end"+i),t).apply();}LessonWidgetProvider.updateAll(this);showHome();},val/60,val%60,true).show();}
 void remove(int i){int n=count(day);SharedPreferences.Editor e=p().edit();for(int j=i;j<n-1;j++)e.putString(k(day,"name"+j),name(day,j+1)).putInt(k(day,"start"+j),start(day,j+1)).putInt(k(day,"end"+j),end(day,j+1));e.remove(k(day,"name"+(n-1))).putInt(k(day,"count"),n-1).apply();LessonWidgetProvider.updateAll(this);showHome();}
 void addBottomNav(int selected){LinearLayout nav=row();nav.setGravity(Gravity.CENTER);nav.setPadding(0,dp(3),0,dp(3));nav.setBackgroundColor(Color.TRANSPARENT);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-2,-2);np.gravity=Gravity.CENTER_HORIZONTAL;np.topMargin=dp(5);np.bottomMargin=dp(28);String[] icons={"⌂","⚙"};String[] descriptions={"Расписание","Настройки"};for(int i=0;i<icons.length;i++){final int target=i;TextView b=text(icons[i],28,fg,true);b.setGravity(Gravity.CENTER);b.setPadding(0,0,0,0);b.setMinHeight(0);b.setMinWidth(0);b.setIncludeFontPadding(false);b.setContentDescription(descriptions[i]);int glass=selected==i?0x704B5868:0x49343D49;int edge=selected==i?0xE0DCE6F0:0xB8BFC9D5;b.setBackground(shape(glass,edge,18));b.setElevation(dp(3));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(70),dp(52));if(i>0)lp.leftMargin=dp(9);nav.addView(b,lp);b.setOnClickListener(v->{if(target==0)showHome();else showSettings();});}FrameLayout.LayoutParams overlay=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);overlay.bottomMargin=dp(28);pageContainer.addView(nav,overlay);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
