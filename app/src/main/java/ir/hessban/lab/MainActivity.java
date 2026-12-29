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
  int navy=Color.rgb(26,48,82), blue=Color.rgb(55,112,205), bg=Color.rgb(244,247,252), ink=Color.rgb(42,53,72), teal=Color.rgb(32,160,145);
  LinearLayout root; SharedPreferences prefs; int grade=7;
  String[] grades={"اول","دوم","سوم","چهارم","پنجم","ششم","هفتم","هشتم","نهم","دهم","یازدهم","دوازدهم"};
  String[] subjects={"فارسی","ریاضی","علوم","مطالعات اجتماعی","عربی","زبان انگلیسی","قرآن و پیام‌های آسمان","نگارش","کار و فناوری"};
  String[] icons={"📖","➗","🔬","🌍","🕌","🔤","📿","✍️","💻"};
  String[][] units={
   {"درس ۱: آفرینش","درس ۲: دانایی","درس ۳: دوستی","درس ۴: داستان‌خوانی"},
   {"عددهای صحیح","جبر و معادله","هندسه و رسم","آمار و احتمال"},
   {"تجربه و تفکر","اندازه‌گیری در علوم","اتم‌ها و مواد","انرژی و تبدیل‌ها"},
   {"حقوق و مسئولیت","تعاون و همکاری","سفر و گردشگری","محیط زندگی"},
   {"واژه‌های کاربردی","گفت‌وگو و جمله","تمرین ترجمه"},
   {"Vocabulary","Reading","Grammar","Conversation"},
   {"پیام‌های قرآنی","آداب زندگی","داستان‌های قرآنی"},
   {"درست‌نویسی","جمله‌سازی","نوشتن یک متن"},
   {"آشنایی با رایانه","جست‌وجوی امن","حل مسئله"}
  };
  @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("faradars",0);grade=prefs.getInt("grade",7);home();}
  GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
  TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_RTL);return t;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void init(String title){ScrollView sc=new ScrollView(this);root=col();root.setPadding(16,14,16,26);root.setBackgroundColor(bg);sc.addView(root);setContentView(sc);TextView h=txt(title,24,navy,true);h.setGravity(Gravity.CENTER);h.setPadding(0,8,0,14);root.addView(h);}
  void card(LinearLayout parent,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;v.setPadding(15,13,15,13);v.setBackground(shape(Color.WHITE,20));parent.addView(v,p);}
  Button btn(String label){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));return b;}
  void hero(String title,String subtitle,String emoji){LinearLayout box=col();box.setPadding(18,18,18,18);box.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(37,89,164),Color.rgb(72,157,191)}));TextView art=txt(emoji,36,Color.WHITE,true);art.setGravity(Gravity.CENTER);box.addView(art);TextView a=txt(title,21,Color.WHITE,true);a.setGravity(Gravity.CENTER);box.addView(a);TextView b=txt(subtitle,13,Color.WHITE,false);b.setGravity(Gravity.CENTER);box.addView(b);card(root,box);}
  void home(){
    init("فَرادرس");
    hero("یادگیری، قدم به قدم","کتاب‌ها • درس‌ها • تمرین‌ها • پیشرفت تو","🎓  📚  ✨");
    LinearLayout gradeBox=col();gradeBox.addView(txt("پایه تحصیلی",16,navy,true));
    Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,grades));sp.setSelection(grade-1);gradeBox.addView(sp);
    sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){}public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long id){grade=p+1;prefs.edit().putInt("grade",grade).apply();}});
    card(root,gradeBox);
    TextView title=txt("بخش‌های آموزشی",18,navy,true);title.setPadding(2,8,2,10);root.addView(title);
    String[][] menu={{"📚","کتاب‌ها و درس‌ها","subjects"},{"🔎","جست‌وجوی درس و صفحه","search"},{"📝","آزمون و تمرین","quiz"},{"🎬","ویدئوهای آموزشی","videos"},{"📅","برنامه هفتگی","week"},{"⭐","علاقه‌مندی‌ها","saved"},{"📊","دفتر نمرات","marks"},{"📌","یادداشت‌ها و تکالیف","notes"}};
    for(String[] m:menu){LinearLayout r=row();TextView ic=txt(m[0],27,blue,true);ic.setGravity(Gravity.CENTER);r.addView(ic,new LinearLayout.LayoutParams(58,62));LinearLayout labels=col();labels.addView(txt(m[1],16,ink,true));labels.addView(txt("مشاهده و استفاده",12,Color.GRAY,false));r.addView(labels,new LinearLayout.LayoutParams(0,-2,1));r.addView(txt("‹",26,blue,true));r.setOnClickListener(v->open(m[2]));card(root,r);}
    TextView note=txt("فَرادرس یک پروژه مستقل آموزشی است؛ محتوای نمونه با برچسب نمونه مشخص شده است.",11,Color.GRAY,false);note.setGravity(Gravity.CENTER);root.addView(note);
  }
  void open(String p){switch(p){case "subjects":subjectsPage();break;case "search":searchPage();break;case "quiz":quizPage();break;case "videos":videosPage();break;case "week":weekPage();break;case "saved":savedPage();break;case "marks":marksPage();break;case "notes":notesPage();break;}}
  void back(){Button b=btn("⌂  بازگشت به خانه");b.setOnClickListener(v->home());root.addView(b);}
  void subjectsPage(){init("کتاب‌های پایه "+grades[grade-1]);TextView hint=txt("یک کتاب را انتخاب کن تا فهرست درس‌ها و صفحه‌ها را ببینی.",14,Color.GRAY,false);card(root,hint);for(int i=0;i<subjects.length;i++){final int ix=i;LinearLayout r=row();TextView icon=txt(icons[i],30,blue,true);icon.setGravity(Gravity.CENTER);r.addView(icon,new LinearLayout.LayoutParams(58,60));r.addView(txt(subjects[i],17,ink,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(txt("›",24,blue,true));r.setOnClickListener(v->unitPage(ix));card(root,r);}back();}
  void unitPage(int ix){init(icons[ix]+"  "+subjects[ix]);TextView cap=txt("پایه "+grades[grade-1]+" • فهرست فصل‌ها و درس‌ها",14,Color.GRAY,false);card(root,cap);for(int i=0;i<units[ix].length;i++){final int u=i;LinearLayout c=col();c.addView(txt("📘  "+units[ix][i],17,navy,true));c.addView(txt("درس‌نامه کوتاه، نکته‌ها، پرسش‌های متن و تمرین",12,Color.GRAY,false));c.setOnClickListener(v->lessonPage(ix,u));card(root,c);}back();}
  void lessonPage(int subject,int unit){init(units[subject][unit]);TextView badge=txt("پایه "+grades[grade-1]+"  |  "+subjects[subject]+"  |  محتوای آموزشی نمونه",12,teal,true);card(root,badge);
    LinearLayout intro=col();intro.addView(txt("📖 درس‌نامه",18,navy,true));intro.addView(txt(lessonText(subject,unit),15,ink,false));card(root,intro);
    LinearLayout key=col();key.addView(txt("💡 نکته‌های مهم",18,navy,true));key.addView(txt("• ابتدا مفهوم اصلی را با دقت بخوان.\n• مثال‌ها را خودت حل کن و سپس پاسخ را بررسی کن.\n• نکته‌های مهم را در یادداشت‌ها ذخیره کن.",14,ink,false));card(root,key);
    LinearLayout q=col();q.addView(txt("❓ پرسش‌های متن و تمرین",18,navy,true));q.addView(txt("۱) موضوع اصلی این درس چیست؟\n۲) یک مثال از مفهوم درس بنویس.\n۳) آموخته‌ات را در یک جمله توضیح بده.",14,ink,false));Button show=btn("نمایش پاسخ پیشنهادی");q.addView(show);show.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("پاسخ پیشنهادی").setMessage("پاسخ را با توجه به متن کتاب و توضیح معلم کامل کن. این پرسش‌ها نمونه تمرینی هستند، نه پاسخ رسمی کتاب.").setPositiveButton("متوجه شدم",null).show());card(root,q);
    Button save=btn("☆ افزودن به علاقه‌مندی‌ها");save.setOnClickListener(v->{HashSet<String>s=new HashSet<>(prefs.getStringSet("saved",new HashSet<String>()));s.add(subjects[subject]+" - "+units[subject][unit]);prefs.edit().putStringSet("saved",s).apply();Toast.makeText(this,"به علاقه‌مندی‌ها اضافه شد",0).show();});root.addView(save);back();}
  String lessonText(int s,int u){if(s==1&&u==0)return "عدد صحیح می‌تواند مثبت، منفی یا صفر باشد. روی محور اعداد، عددهای بزرگ‌تر در سمت راست و عددهای کوچک‌تر در سمت چپ قرار می‌گیرند. فاصله هر عدد تا صفر را قدرمطلق آن می‌نامیم.";if(s==2&&u==0)return "در علوم، برای شناخت پدیده‌ها از مشاهده، پرسش، فرضیه‌سازی و آزمایش استفاده می‌کنیم. ثبت دقیق نتیجه‌ها کمک می‌کند درباره آنچه بررسی کرده‌ایم بهتر نتیجه‌گیری کنیم.";if(s==0)return "در خواندن یک متن، به موضوع اصلی، واژه‌های تازه و پیام نویسنده توجه می‌کنیم. بازگویی متن با زبان خودمان نشان می‌دهد مفهوم آن را فهمیده‌ایم.";return "این بخش برای آشنایی با موضوع "+units[s][u]+" طراحی شده است. هنگام مطالعه، واژه‌های کلیدی را مشخص کن، مثال‌ها را بخوان و آنچه یاد گرفته‌ای با زبان خودت توضیح بده.";}
  void searchPage(){init("جست‌وجوی درس و صفحه");EditText e=new EditText(this);e.setSingleLine(true);e.setHint("مثلاً: ریاضی، صفحه ۲۵ یا عدد صحیح");card(root,e);Button b=btn("جست‌وجو");root.addView(b);TextView result=txt("",15,ink,false);card(root,result);b.setOnClickListener(v->{String q=e.getText().toString().trim();StringBuilder out=new StringBuilder();for(int i=0;i<subjects.length;i++)if(subjects[i].contains(q)||q.contains(subjects[i]))out.append("📘 ").append(subjects[i]).append("\n");if(q.matches(".*[0-9۰-۹]+.*"))out.append("\nشماره صفحه واردشده: ").append(q).append("\nبرای دیدن محتوا، کتاب مربوط را از بخش کتاب‌ها باز کن.");if(out.length()==0)out.append("نتیجه‌ای در فهرست نمونه پیدا نشد. نام درس را کوتاه‌تر وارد کن.");result.setText(out.toString());});back();}
  void quizPage(){init("آزمون و تمرین");String[] names={"ریاضی","علوم","فارسی","زبان انگلیسی"};for(String n:names){Button b=btn("✏️  آزمون "+n);root.addView(b);b.setOnClickListener(v->runQuiz(n));}back();}
  void runQuiz(String subject){init("آزمون "+subject);String[][] qs={{"حاصل ۷ × ۸ کدام است؟","۵۴","۵۶","۶۴","۱"},{"آب در دمای معمولی چه حالتی دارد؟","جامد","مایع","گاز","۲"},{"کدام واژه هم‌معنی شادی است؟","اندوه","خشم","خوشحالی","۳"},{"معنی واژه book چیست؟","کتاب","مداد","دفتر","۱"}};for(String[] q:qs){TextView t=txt(q[0],16,navy,true);card(root,t);for(int i=1;i<=3;i++){final int choice=i;Button b=btn(q[i]);root.addView(b);b.setOnClickListener(v->new AlertDialog.Builder(this).setMessage(choice==Integer.parseInt(q[4])?"آفرین! پاسخ درست است.":"این پاسخ درست نیست؛ دوباره تلاش کن.").setPositiveButton("ادامه",null).show());}}back();}
  void videosPage(){init("ویدئوهای آموزشی");TextView t=txt("🎬 بخش ویدئوهای آموزشی\n\nدر نسخه فعلی، فهرست ویدئوها آماده‌سازی نشده است. این قسمت برای افزودن آموزش‌های تصویری هر درس در نسخه بعدی در نظر گرفته شده است.",16,ink,false);card(root,t);back();}
  void savedPage(){init("علاقه‌مندی‌ها");for(String s:prefs.getStringSet("saved",new HashSet<String>()))card(root,txt("⭐  "+s,16,ink,true));back();}
  void notesPage(){init("یادداشت‌ها و تکالیف");EditText e=new EditText(this);e.setGravity(Gravity.TOP|Gravity.RIGHT);e.setMinLines(7);e.setText(prefs.getString("notes",""));e.setHint("یادداشت‌ها و تکالیف خود را بنویس...");card(root,e);Button b=btn("ذخیره یادداشت");root.addView(b);b.setOnClickListener(v->{prefs.edit().putString("notes",e.getText().toString()).apply();Toast.makeText(this,"ذخیره شد",0).show();});back();}
  void marksPage(){init("دفتر نمرات");for(String name:new String[]{"فارسی","ریاضی","علوم","مطالعات","عربی","زبان"}){LinearLayout r=row();r.addView(txt(name,16,ink,true),new LinearLayout.LayoutParams(0,-2,1));EditText e=new EditText(this);e.setInputType(8194);e.setSingleLine(true);e.setHint("نمره");e.setText(prefs.getString("mark_"+name,""));e.setEms(5);e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){prefs.edit().putString("mark_"+name,s.toString()).apply();}public void afterTextChanged(android.text.Editable x){}});r.addView(e);card(root,r);}back();}
  void weekPage(){init("برنامه هفتگی");for(String day:new String[]{"شنبه","یکشنبه","دوشنبه","سه‌شنبه","چهارشنبه","پنجشنبه"}){LinearLayout c=col();c.addView(txt("📅 "+day,17,navy,true));EditText e=new EditText(this);e.setMinLines(2);e.setHint("درس‌ها و ساعت‌ها...");e.setText(prefs.getString("day_"+day,""));c.addView(e);e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){prefs.edit().putString("day_"+day,s.toString()).apply();}public void afterTextChanged(android.text.Editable x){}});card(root,c);}back();}
}
