package com.lesson.glass;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
 @Override public void onCreate(Bundle b){super.onCreate(b);init();theme=p().getInt("theme",3);font=p().getInt("font",0);day=today();if(day<0)day=0;applyColors();if(Build.VERSION.SDK_INT>=33&&p().getBoolean("notify",true)&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},33);showHome();}
 void init(){if(p().getBoolean("init",false))return;SharedPreferences.Editor e=p().edit();for(int d=0;d<6;d++){e.putInt(k(d,"count"),5);for(int i=0;i<5;i++){int s=DEFAULT_START[i];e.putString(k(d,"name"+i),SUBJECTS[i]);e.putInt(k(d,"start"+i),s);e.putInt(k(d,"end"+i),s+45);}}e.putBoolean("init",true).putBoolean("notify",true).putBoolean("vibrate",true).apply();}
 int today(){int x=Calendar.getInstance().get(Calendar.DAY_OF_WEEK);return x==1?-1:x-2;}
 String k(int d,String s){return "d"+d+"_"+s;} int count(int d){return p().getInt(k(d,"count"),5);}
 String name(int d,int i){return p().getString(k(d,"name"+i),"Урок "+(i+1));}
 int start(int d,int i){return p().getInt(k(d,"start"+i),i<5?DEFAULT_START[i]:750+(i-4)*55);}
 int end(int d,int i){return p().getInt(k(d,"end"+i),start(d,i)+45);}
 String tm(int m){return String.format(Locale.getDefault(),"%02d:%02d",m/60,m%60);}
 void applyColors(){int[] a=C[Math.max(0,Math.min(7,theme))];bg=a[0];panel=a[1];accent=p().getInt("accent_custom",a[2]);fg=a[3];muted=a[4];stroke=a[5];getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(0xFF101114);getWindow().getDecorView().setSystemUiVisibility(0);}
 GradientDrawable shape(int color,int border,int rad){int top=Color.argb( Math.min(255,Color.alpha(color)+18),Color.red(color),Color.green(color),Color.blue(color));GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top,color,Color.argb(Math.max(0,Color.alpha(color)-12),Color.red(color),Color.green(color),Color.blue(color))});d.setCornerRadius(dp(rad));d.setStroke(dp(1.15f),border);return d;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size+(font==1?2:font==2?4:0));t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void setup(String title,String sub){
  LinearLayout shell=col();
  shell.setBackgroundColor(bg);
  root=col();
  root.setPadding(dp(18),dp(15),dp(18),dp(22));
  root.setBackgroundResource(R.drawable.app_background);
  ScrollView sc=new ScrollView(this);
  sc.setFillViewport(true);
  sc.setClipToPadding(false);
  sc.addView(root);
  shell.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  shell.addView(bottomNavigation(title),new LinearLayout.LayoutParams(-1,-2));
  setContentView(shell);
  if(!title.isEmpty()){
   LinearLayout h=row();
   TextView back=text("‹",38,fg,true);
   h.addView(back,new LinearLayout.LayoutParams(dp(42),dp(48)));
   back.setOnClickListener(v->showHome());
   LinearLayout labels=col();
   labels.addView(text(title,25,fg,true));
   if(sub!=null&&!sub.isEmpty())labels.addView(text(sub,12,muted,false));
   h.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
   root.addView(h);
  }
 }
 LinearLayout bottomNavigation(String title){
  LinearLayout bar=row();
  bar.setPadding(dp(12),dp(9),dp(12),dp(10));
  bar.setBackground(shape(panel,stroke,22));
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);
  bp.setMargins(dp(12),dp(5),dp(12),dp(10));
  boolean scheduleSelected=title!=null&&title.toLowerCase(Locale.ROOT).contains("распис");
  boolean settingsSelected=title!=null&&title.equals("Настройки");
  bar.addView(navItem("▦","Расписание",scheduleSelected,()->showSchedule()),new LinearLayout.LayoutParams(0,dp(54),1));
  bar.addView(navItem("⚙","Настройки",settingsSelected,()->showSettings()),new LinearLayout.LayoutParams(0,dp(54),1));
  LinearLayout holder=col();
  holder.addView(bar,bp);
  return holder;
 }
 LinearLayout navItem(String glyph,String label,boolean selected,Runnable action){
  LinearLayout item=col();
  item.setGravity(Gravity.CENTER);
  item.setPadding(dp(8),dp(3),dp(8),dp(3));
  item.setBackground(selected?shape(0x443F8FCB,accent,17):shape(panel,stroke,17));
  TextView icon=text(glyph,20,selected?accent:muted,true);
  icon.setGravity(Gravity.CENTER);
  TextView caption=text(label,11,selected?fg:muted,selected);
  caption.setGravity(Gravity.CENTER);
  item.addView(icon);
  item.addView(caption);
  item.setOnClickListener(v->action.run());
  return item;
 }
 LinearLayout card(LinearLayout parent,int top){LinearLayout c=col();c.setPadding(dp(17),dp(16),dp(17),dp(16));c.setBackground(shape(panel,stroke,25));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);parent.addView(c,lp);return c;}
 TextView button(String s,boolean primary){TextView t=text(s,15,primary?fg:accent,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(15),dp(13),dp(15),dp(13));t.setBackground(shape(primary?panel:panel,stroke,22));return t;}
 void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 void showHome(){setup("",null);LinearLayout top=row();top.addView(text("🎓",32,fg,true));LinearLayout names=col();names.addView(text("Какой сейчас урок?",23,fg,true));names.addView(text("Узнай, какой урок сейчас и что дальше",11,muted,false));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1);np.leftMargin=dp(12);top.addView(names,np);TextView bell=text("♧",26,fg,true);top.addView(bell);bell.setOnClickListener(v->showSettings());TextView gear=text("⚙",26,fg,true);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(42),dp(42));gp.leftMargin=dp(8);top.addView(gear,gp);gear.setOnClickListener(v->showSettings());root.addView(top);gap(root,15);
 int d=today(),now=now(),active=d<0?-1:active(d,now),next=d<0?-1:next(d,now);
 LinearLayout hero=card(root,0);LinearLayout hr=row();hr.addView(text("📖",54,fg,true));LinearLayout hv=col();LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,-2,1);hp.leftMargin=dp(14);hr.addView(hv,hp);hv.addView(text(active>=0?"Сейчас:":next>=0?"Следующий урок:":"Сегодня:",13,muted,false));hv.addView(text(d<0?"Сегодня выходной":active>=0?name(d,active):next>=0?name(d,next):"Уроки закончились",23,fg,true));hv.addView(text(active>=0?"Следующий: "+(active+1<count(d)?name(d,active+1):"—"):next>=0?"Начало "+tm(start(d,next)):"Хорошего отдыха",12,muted,false));hero.addView(hr);
 LinearLayout pair=row();LinearLayout a=stat("◷  До конца урока",active>=0?(end(d,active)-now)+" мин":"—");LinearLayout b=stat("☕  Перемена",(d>=0&&next>=0?Math.max(0,start(d,next)-(active>=0?end(d,active):now)):0)+" мин");pair.addView(a,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);bp.leftMargin=dp(9);pair.addView(b,bp);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=dp(12);root.addView(pair,pp);
 LinearLayout schedule=card(root,16);LinearLayout sh=row();sh.addView(text("▦  Расписание на сегодня",16,fg,true),new LinearLayout.LayoutParams(0,-2,1));TextView all=button("Показать всё →",false);all.setTextSize(11);sh.addView(all);schedule.addView(sh);all.setOnClickListener(v->showSchedule());if(d>=0){for(int i=0;i<Math.min(5,count(d));i++){LinearLayout rr=row();rr.addView(text((i+1)+".",13,muted,true),new LinearLayout.LayoutParams(dp(30),-2));rr.addView(text(name(d,i),14,fg,i==active),new LinearLayout.LayoutParams(0,-2,1));rr.addView(text(tm(start(d,i))+" – "+tm(end(d,i)),12,muted,false));rr.setPadding(0,dp(11),0,dp(11));schedule.addView(rr);if(i<count(d)-1){View line=new View(this);line.setBackgroundColor(stroke);schedule.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}}}else schedule.addView(text("На выходных можно отдохнуть",14,muted,false));
 LinearLayout progress=card(root,12);int passed=0;if(d>=0)for(int i=0;i<count(d);i++)if(end(d,i)<=now)passed++;LinearLayout pr=row();pr.addView(text("✓",22,0xFF75DDE2,true));TextView prog=text("  Ты прошёл урок: "+passed,14,fg,false);LinearLayout.LayoutParams prp=new LinearLayout.LayoutParams(0,-2,1);prp.leftMargin=dp(8);pr.addView(prog,prp);pr.addView(text("✦",22,muted,true));progress.addView(pr);
 TextView edit=button("⚙  Редактировать расписание",true);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(15);root.addView(edit,ep);edit.setOnClickListener(v->showSchedule());TextView settings=button("Настройки",false);ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(9);root.addView(settings,ep);settings.setOnClickListener(v->showSettings());}
 LinearLayout stat(String title,String value){LinearLayout a=col();a.setPadding(dp(13),dp(13),dp(13),dp(13));a.setBackground(shape(panel,stroke,20));a.addView(text(title,12,muted,false));a.addView(text(value,25,fg,true));return a;}
 int now(){Calendar c=Calendar.getInstance();return c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);}
 int active(int d,int n){for(int i=0;i<count(d);i++)if(n>=start(d,i)&&n<end(d,i))return i;return -1;}
 int next(int d,int n){for(int i=0;i<count(d);i++)if(n<start(d,i))return i;return -1;}
 void showSettings(){setup("Настройки","");LinearLayout sc=card(root,16);sc.addView(text("🎓  Ваше расписание",17,fg,true));sc.addView(text("Управление расписанием уроков",12,muted,false));sc.setOnClickListener(v->showSchedule());section("Внешний вид");setting("Тема оформления",THEMES[theme],()->new AlertDialog.Builder(this).setTitle("Тема оформления").setSingleChoiceItems(THEMES,theme,(x,w)->{theme=w;p().edit().putInt("theme",w).apply();applyColors();x.dismiss();showSettings();LessonWidgetProvider.updateAll(this);}).setNegativeButton("Закрыть",null).show());setting("Акцентный цвет",ACCENT_NAMES[accentIndex()],()->new AlertDialog.Builder(this).setTitle("Акцентный цвет").setSingleChoiceItems(ACCENT_NAMES,accentIndex(),(x,w)->{p().edit().putInt("accent_custom",ACCENTS[w]).apply();applyColors();x.dismiss();showSettings();LessonWidgetProvider.updateAll(this);}).show());setting("Размер шрифта",new String[]{"Обычный","Большой","Очень большой"}[font],()->new AlertDialog.Builder(this).setTitle("Размер шрифта").setSingleChoiceItems(new String[]{"Обычный","Большой","Очень большой"},font,(x,w)->{font=w;p().edit().putInt("font",w).apply();x.dismiss();showSettings();}).show());section("Уведомления");toggle("Уведомления о уроках","Напоминания о начале уроков","notify");toggle("Вибрация","Вибрация при уведомлениях","vibrate");section("Дополнительно");setting("О приложении","Версия 4.0",()->new AlertDialog.Builder(this).setTitle("Какой сейчас урок?").setMessage("Расписание уроков с живым виджетом и уведомлениями.").setPositiveButton("ОК",null).show());TextView save=button("✓  Сохранить настройки",true);root.addView(save);save.setOnClickListener(v->{LessonWidgetProvider.updateAll(this);showHome();});}
 int accentIndex(){int value=p().getInt("accent_custom",C[Math.max(0,Math.min(7,theme))][2]);for(int i=0;i<ACCENTS.length;i++)if(ACCENTS[i]==value)return i;return 0;}
 void section(String s){gap(root,20);root.addView(text(s,16,muted,true));}
 void setting(String title,String desc,Runnable action){LinearLayout c=card(root,8);c.addView(text(title,15,fg,true));c.addView(text(desc,12,muted,false));c.setOnClickListener(v->action.run());}
 void toggle(String title,String desc,String key){LinearLayout c=card(root,8);LinearLayout r=row();LinearLayout l=col();l.addView(text(title,15,fg,true));l.addView(text(desc,11,muted,false));r.addView(l,new LinearLayout.LayoutParams(0,-2,1));Switch sw=new Switch(this);sw.setButtonTintList(ColorStateList.valueOf(accent));sw.setChecked(p().getBoolean(key,true));r.addView(sw);c.addView(r);sw.setOnCheckedChangeListener((b,on)->{p().edit().putBoolean(key,on).apply();if(key.equals("notify")&&on&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},33);});}
 void showSchedule(){setup("Редактирование расписания","Добавляйте, изменяйте и удаляйте уроки");LinearLayout days=row();for(int i=0;i<6;i++){final int x=i;TextView chip=button(SHORT[i],day==i);chip.setTextSize(11);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.rightMargin=dp(4);days.addView(chip,lp);chip.setOnClickListener(v->{day=x;showSchedule();});}root.addView(days);LinearLayout list=card(root,15);for(int i=0;i<count(day);i++)lessonEditor(list,i);TextView add=button("＋  Добавить урок",true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(13);root.addView(add,lp);add.setOnClickListener(v->{int n=count(day);if(n>=15){toast("Максимум 15 уроков в день");return;}int s=n==0?510:end(day,n-1)+10;p().edit().putInt(k(day,"count"),n+1).putString(k(day,"name"+n),"Новый предмет").putInt(k(day,"start"+n),s).putInt(k(day,"end"+n),s+45).apply();showSchedule();});TextView reset=button("⟳  Сбросить расписание",false);lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);root.addView(reset,lp);reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Сбросить расписание?").setMessage("Все уроки выбранного дня будут заменены стандартными.").setNegativeButton("Отмена",null).setPositiveButton("Сбросить",(a,b)->{SharedPreferences.Editor e=p().edit().putInt(k(day,"count"),5);for(int i=0;i<5;i++){int s=DEFAULT_START[i];e.putString(k(day,"name"+i),SUBJECTS[i]).putInt(k(day,"start"+i),s).putInt(k(day,"end"+i),s+45);}e.apply();showSchedule();}).show());TextView save=button("✓  Сохранить изменения",true);lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(14);root.addView(save,lp);save.setOnClickListener(v->{LessonWidgetProvider.updateAll(this);toast("Расписание сохранено");showHome();});}
 void lessonEditor(LinearLayout list,int i){LinearLayout c=col();c.setPadding(dp(10),dp(11),dp(10),dp(11));c.setBackground(shape(0x55272C35,stroke,17));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(8);list.addView(c,cp);LinearLayout r=row();r.addView(text(String.valueOf(i+1),17,accent,true),new LinearLayout.LayoutParams(dp(28),-2));EditText nm=new EditText(this);nm.setSingleLine(true);nm.setText(name(day,i));nm.setTextColor(fg);nm.setTextSize(14);nm.setPadding(dp(7),dp(5),dp(7),dp(5));nm.setBackground(shape(0x55202025,stroke,12));r.addView(nm,new LinearLayout.LayoutParams(0,dp(44),1));TextView del=button("⌫",false);LinearLayout.LayoutParams dp1=new LinearLayout.LayoutParams(dp(45),dp(44));dp1.leftMargin=dp(6);r.addView(del,dp1);del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Удалить урок?").setMessage(name(day,i)).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(a,b)->remove(i)).show());c.addView(r);LinearLayout times=row();TextView st=button("◷  "+tm(start(day,i)),false),en=button("◷  "+tm(end(day,i)),false);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.topMargin=dp(8);times.addView(st,tp);tp=new LinearLayout.LayoutParams(0,-2,1);tp.leftMargin=dp(6);tp.topMargin=dp(8);times.addView(en,tp);c.addView(times);st.setOnClickListener(v->pick(i,true));en.setOnClickListener(v->pick(i,false));nm.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){String value=s.toString().trim();if(!value.isEmpty())p().edit().putString(k(day,"name"+i),value).apply();}public void afterTextChanged(Editable e){}});}
 void pick(int i,boolean isStart){int val=isStart?start(day,i):end(day,i);new TimePickerDialog(this,(v,h,m)->{int t=h*60+m;if(isStart){p().edit().putInt(k(day,"start"+i),t).putInt(k(day,"end"+i),Math.max(t+5,end(day,i))).apply();}else{if(t<=start(day,i)){toast("Окончание должно быть позже начала");return;}p().edit().putInt(k(day,"end"+i),t).apply();}showSchedule();},val/60,val%60,true).show();}
 void remove(int i){int n=count(day);SharedPreferences.Editor e=p().edit();for(int j=i;j<n-1;j++)e.putString(k(day,"name"+j),name(day,j+1)).putInt(k(day,"start"+j),start(day,j+1)).putInt(k(day,"end"+j),end(day,j+1));e.remove(k(day,"name"+(n-1))).putInt(k(day,"count"),n-1).apply();showSchedule();}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
