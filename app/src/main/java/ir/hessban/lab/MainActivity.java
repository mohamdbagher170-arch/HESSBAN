package ir.hessban.lab;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;

public class MainActivity extends Activity {
  int navy=Color.rgb(24,43,78), blue=Color.rgb(48,105,190), bg=Color.rgb(245,247,252), ink=Color.rgb(35,47,68);
  LinearLayout root, body; SharedPreferences prefs; int grade=7;
  String[] grades={"اول","دوم","سوم","چهارم","پنجم","ششم","هفتم","هشتم","نهم","دهم","یازدهم","دوازدهم"};
  String[] subjects={"فارسی","ریاضی","علوم","مطالعات اجتماعی","عربی","زبان انگلیسی","قرآن و پیام‌های آسمان","نگارش","کار و فناوری"};
  String[][] topics={
   {"نشانه‌ها و واژه‌ها","داستان‌خوانی","درک مطلب"},{"جمع و تفریق","ضرب و تقسیم","اندازه‌گیری"},{"گیاهان و جانوران","مواد پیرامون ما","زمین و آسمان"},
   {"خانه و خانواده","محله و شهر","ایران ما"},{"آشنایی با واژه‌ها","گفت‌وگو","جمله‌های ساده"},{"واژه‌های پایه","معرفی خود","گفت‌وگوی روزمره"},
   {"آداب زندگی","داستان‌های قرآنی","مهربانی"},{"جمله‌سازی","املا","متن‌نویسی"},{"مهارت‌های زندگی","فناوری و ساخت","حل مسئله"}
  };
  @Override public void onCreate(Bundle b){super.onCreate(b); prefs=getSharedPreferences("faradars",0); grade=prefs.getInt("grade",7); home();}
  GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
  TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);t.setGravity(Gravity.RIGHT);return t;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void init(String title){ScrollView sc=new ScrollView(this);root=col();root.setPadding(18,18,18,28);root.setBackgroundColor(bg);sc.addView(root);setContentView(sc); TextView h=text(title,25,navy,true);h.setGravity(Gravity.CENTER);h.setPadding(0,8,0,14);root.addView(h);}
  void card(LinearLayout parent,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;v.setPadding(15,14,15,14);v.setBackground(shape(Color.WHITE,22));parent.addView(v,p);}
  Button btn(String label){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));return b;}
  void home(){
    init("فَرادرس");
    TextView sub=text("همراه هوشمند یادگیری • پایه‌های اول تا دوازدهم",14,Color.GRAY,false);sub.setGravity(Gravity.CENTER);root.addView(sub);
    LinearLayout gradeCard=col();TextView gl=text("پایه تحصیلی شما",17,navy,true);gradeCard.addView(gl);
    Spinner sp=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,grades);sp.setAdapter(ad);sp.setSelection(grade-1);gradeCard.addView(sp);sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){} public void onItemSelected(android.widget.AdapterView<?> a,View v,int pos,long id){grade=pos+1;prefs.edit().putInt("grade",grade).apply();}});card(root,gradeCard);
    TextView welcome=text("سلام! آماده‌ای امروز چیز تازه‌ای یاد بگیری؟",16,ink,true);card(root,welcome);
    String[][] menu={{"📚","درس‌ها و آموزش","subjects"},{"📝","آزمون تمرینی","quiz"},{"📅","برنامه هفتگی","week"},{"📊","دفتر نمرات","marks"},{"📌","یادداشت‌های من","notes"},{"✅","تکالیف من","tasks"}};
    for(String[] m:menu){LinearLayout r=row();TextView icon=text(m[0],25,blue,true);icon.setGravity(Gravity.CENTER);r.addView(icon,new LinearLayout.LayoutParams(55,-2));TextView label=text(m[1],17,ink,true);r.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("‹",26,blue,true);r.addView(arrow);r.setOnClickListener(v->open(m[2]));card(root,r);}
    TextView foot=text("نسخه آموزشی مستقل • داده‌ها روی گوشی ذخیره می‌شوند",12,Color.GRAY,false);foot.setGravity(Gravity.CENTER);root.addView(foot);
  }
  void open(String page){switch(page){case "subjects":subjectsPage();break;case "quiz":quizPage();break;case "week":weekPage();break;case "marks":marksPage();break;case "notes":notesPage();break;case "tasks":tasksPage();break;}}
  void back(LinearLayout target){Button b=btn("بازگشت به خانه");b.setOnClickListener(v->home());target.addView(b);}
  void subjectsPage(){init("درس‌های پایه "+grades[grade-1]);for(int i=0;i<subjects.length;i++){final int ix=i;TextView t=text(subjects[i]+"   ›",18,ink,true);t.setOnClickListener(v->topicPage(ix));card(root,t);}back(root);}
  void topicPage(int ix){init(subjects[ix]);TextView info=text("پایه "+grades[grade-1]+" • سرفصل‌های پیشنهادی برای تمرین",14,Color.GRAY,false);card(root,info);for(String topic:topics[ix]){LinearLayout c=col();TextView h=text(topic,18,navy,true);c.addView(h);TextView p=text("در این بخش، مفهوم درس را مرور کن، نکته‌های مهم را یادداشت کن و با تمرین‌های کوتاه دانسته‌هایت را بسنج.",14,ink,false);p.setPadding(0,8,0,0);c.addView(p);card(root,c);}back(root);}
  void quizPage(){init("آزمون تمرینی");TextView q=text("برای شروع، یک درس را انتخاب کن:",17,ink,true);card(root,q);String[] opts={"ریاضی","علوم","فارسی","زبان انگلیسی"};for(String s:opts){Button b=btn(s);root.addView(b);b.setOnClickListener(v->runQuiz(s));}back(root);}
  void runQuiz(String subject){init("تمرین "+subject);String[][] qs={{"حاصل ۷ × ۸ کدام است؟","۵۴","۵۶","۶۴","۱"},{"آب در دمای معمولی چه حالتی دارد؟","جامد","مایع","گاز","۲"},{"کدام واژه هم‌معنی شادی است؟","اندوه","خشم","خوشحالی","۳"},{"معنی واژه book چیست؟","کتاب","مداد","دفتر","۱"}};int n=0;for(String[] q:qs){final String answer=q[4];TextView title=text(q[0],17,navy,true);card(root,title);for(int i=1;i<=3;i++){final int choice=i;Button b=btn(q[i]);root.addView(b);b.setOnClickListener(v->{new AlertDialog.Builder(this).setMessage(choice==Integer.parseInt(answer)?"آفرین! پاسخ درست است.":"این پاسخ درست نیست؛ یک بار دیگر مرور کن.").setPositiveButton("ادامه",null).show();});}}back(root);}
  void notesPage(){init("یادداشت‌های من");EditText e=new EditText(this);e.setGravity(Gravity.TOP|Gravity.RIGHT);e.setMinLines(8);e.setText(prefs.getString("notes",""));e.setHint("نکته‌ها، فرمول‌ها و یادآوری‌ها...");card(root,e);Button s=btn("ذخیره یادداشت");root.addView(s);s.setOnClickListener(v->{prefs.edit().putString("notes",e.getText().toString()).apply();Toast.makeText(this,"ذخیره شد",0).show();});back(root);}
  void marksPage(){init("دفتر نمرات");String[] names={"فارسی","ریاضی","علوم","مطالعات","عربی","زبان"};for(String name:names){LinearLayout r=row();TextView t=text(name,16,ink,true);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));EditText e=new EditText(this);e.setInputType(8194);e.setSingleLine(true);e.setHint("نمره");e.setText(prefs.getString("mark_"+name,""));e.setEms(5);r.addView(e);e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){prefs.edit().putString("mark_"+name,s.toString()).apply();}public void afterTextChanged(android.text.Editable x){}});card(root,r);}back(root);}
  void weekPage(){init("برنامه هفتگی");String[] days={"شنبه","یکشنبه","دوشنبه","سه‌شنبه","چهارشنبه","پنجشنبه"};for(String day:days){LinearLayout c=col();c.addView(text(day,17,navy,true));EditText e=new EditText(this);e.setSingleLine(false);e.setMinLines(2);e.setHint("درس‌ها و ساعت‌ها...");e.setText(prefs.getString("day_"+day,""));c.addView(e);e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){prefs.edit().putString("day_"+day,s.toString()).apply();}public void afterTextChanged(android.text.Editable x){}});card(root,c);}back(root);}
  void tasksPage(){init("تکالیف من");EditText input=new EditText(this);input.setHint("تکلیف جدید...");card(root,input);Button add=btn("افزودن تکلیف");root.addView(add);LinearLayout list=col();root.addView(list);ArrayList<String> items=new ArrayList<>(prefs.getStringSet("tasks",new HashSet<String>()));Runnable render=()->{list.removeAllViews();for(String item:items){CheckBox cb=new CheckBox(this);cb.setText(item);list.addView(cb);}};render.run();add.setOnClickListener(v->{String s=input.getText().toString().trim();if(!s.isEmpty()){items.add(s);prefs.edit().putStringSet("tasks",new HashSet<>(items)).apply();input.setText("");render.run();}});back(root);}
}
