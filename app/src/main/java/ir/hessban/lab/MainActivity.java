package ir.hessban.lab;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private LinearLayout root, taskList;
    private EditText taskInput, noteInput;
    private TextView timerText, summaryText, noteStatus;
    private SharedPreferences prefs;
    private ArrayList<String> tasks = new ArrayList<>();
    private ArrayList<Boolean> done = new ArrayList<>();
    private Handler handler = new Handler();
    private int seconds = 25 * 60;
    private boolean running = false;
    private Runnable ticker;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("hamrahe_dars", MODE_PRIVATE);
        loadTasks();
        build();
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(18, 22, 18, 30);
        root.setBackgroundColor(Color.rgb(243,247,250));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("همراه‌درس");
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(20,65,90));
        title.setGravity(Gravity.CENTER);
        root.addView(title, params());
        TextView subtitle = new TextView(this);
        subtitle.setText("برنامه‌ریز درس، تکلیف و تمرکز | کاملاً آفلاین");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.rgb(80,100,115));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,6,0,18);
        root.addView(subtitle, params());

        header("کارهای درسی من");
        summaryText = new TextView(this);
        summaryText.setTextColor(Color.rgb(30,75,90));
        summaryText.setTextSize(14);
        summaryText.setPadding(4,4,4,10);
        root.addView(summaryText, params());

        taskInput = new EditText(this);
        taskInput.setSingleLine(true);
        taskInput.setTextSize(16);
        taskInput.setHint("مثلاً: حل تمرین ریاضی");
        taskInput.setPadding(14,8,14,8);
        taskInput.setBackgroundColor(Color.WHITE);
        root.addView(taskInput, params());

        Button add = button("＋ افزودن کار");
        add.setOnClickListener(v -> addTask());
        taskList = new LinearLayout(this);
        taskList.setOrientation(1);
        LinearLayout.LayoutParams listParams = params();
        listParams.topMargin = 8;
        root.addView(taskList, listParams);
        renderTasks();

        header("یادداشت سریع");
        noteInput = new EditText(this);
        noteInput.setGravity(Gravity.TOP);
        noteInput.setMinLines(4);
        noteInput.setTextSize(15);
        noteInput.setHint("نکته‌های کلاس، فرمول‌ها یا یادآوری‌ها...");
        noteInput.setPadding(12,10,12,10);
        noteInput.setBackgroundColor(Color.WHITE);
        noteInput.setText(prefs.getString("notes",""));
        root.addView(noteInput, params());
        Button save = button("ذخیره یادداشت");
        save.setOnClickListener(v -> {
            prefs.edit().putString("notes", noteInput.getText().toString()).apply();
            noteStatus.setText("یادداشت روی گوشی ذخیره شد.");
        });
        noteStatus = new TextView(this);
        noteStatus.setTextColor(Color.rgb(25,120,85));
        noteStatus.setTextSize(13);
        root.addView(noteStatus, params());

        header("زمان تمرکز");
        TextView explain = new TextView(this);
        explain.setText("۲۵ دقیقه تمرکز و سپس استراحت کوتاه");
        explain.setTextColor(Color.rgb(80,100,115));
        root.addView(explain, params());
        timerText = new TextView(this);
        timerText.setText("25:00");
        timerText.setTextSize(42);
        timerText.setTypeface(null, Typeface.BOLD);
        timerText.setTextColor(Color.rgb(20,85,100));
        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(0,10,0,10);
        root.addView(timerText, params());
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        Button start = smallButton("شروع / توقف");
        Button reset = smallButton("شروع دوباره");
        row.addView(start, new LinearLayout.LayoutParams(0,-2,1));
        row.addView(reset, new LinearLayout.LayoutParams(0,-2,1));
        root.addView(row, params());
        start.setOnClickListener(v -> toggleTimer());
        reset.setOnClickListener(v -> resetTimer());

        TextView footer = new TextView(this);
        footer.setText("اطلاعات فقط روی همین گوشی می‌ماند؛ برای استفاده نیازی به اینترنت نیست.");
        footer.setGravity(Gravity.CENTER);
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(12);
        footer.setPadding(0,24,0,0);
        root.addView(footer, params());
    }

    private LinearLayout.LayoutParams params() { return new LinearLayout.LayoutParams(-1,-2); }
    private void header(String s) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(20); t.setTypeface(null,Typeface.BOLD);
        t.setTextColor(Color.rgb(22,105,112)); t.setPadding(2,22,2,10);
        root.addView(t,params());
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(25,115,125)));
        LinearLayout.LayoutParams p=params(); p.topMargin=8; root.addView(b,p); return b;
    }
    private Button smallButton(String s) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextSize(13);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(220,235,239)));
        b.setTextColor(Color.rgb(20,70,85)); return b;
    }
    private void addTask() {
        String s=taskInput.getText().toString().trim();
        if(s.isEmpty()) { taskInput.setError("نام کار را بنویس"); return; }
        tasks.add(s); done.add(false); taskInput.setText("");
        saveTasks(); renderTasks();
    }
    private void renderTasks() {
        if(taskList==null) return;
        taskList.removeAllViews();
        int finished=0;
        for(int i=0;i<tasks.size();i++) if(done.get(i)) finished++;
        summaryText.setText("کل کارها: "+tasks.size()+"   |   انجام‌شده: "+finished);
        for(int i=0;i<tasks.size();i++) {
            final int index=i;
            LinearLayout card=new LinearLayout(this);
            card.setOrientation(0); card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(10,4,4,4); card.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams cp=params(); cp.bottomMargin=6; taskList.addView(card,cp);
            CheckBox check=new CheckBox(this);
            check.setChecked(done.get(i));
            check.setText(tasks.get(i));
            check.setTextSize(15);
            check.setTextColor(done.get(i)?Color.GRAY:Color.rgb(35,55,70));
            card.addView(check,new LinearLayout.LayoutParams(0,-2,1));
            check.setOnCheckedChangeListener((button, checked)->{
                done.set(index,checked); saveTasks(); renderTasks();
            });
            Button del=new Button(this); del.setText("حذف"); del.setTextSize(11); del.setAllCaps(false);
            card.addView(del,new LinearLayout.LayoutParams(-2,-2));
            del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("این کار حذف شود؟")
                .setNegativeButton("نه",null).setPositiveButton("حذف",(d,w)->{
                    tasks.remove(index); done.remove(index); saveTasks(); renderTasks();
                }).show());
        }
    }
    private void saveTasks() {
        try {
            JSONArray a=new JSONArray();
            for(int i=0;i<tasks.size();i++) {
                JSONObject o=new JSONObject(); o.put("name",tasks.get(i)); o.put("done",done.get(i)); a.put(o);
            }
            prefs.edit().putString("tasks",a.toString()).apply();
        } catch(Exception ignored) {}
    }
    private void loadTasks() {
        try {
            JSONArray a=new JSONArray(prefs.getString("tasks","[]"));
            for(int i=0;i<a.length();i++) {
                JSONObject o=a.getJSONObject(i); tasks.add(o.getString("name")); done.add(o.getBoolean("done"));
            }
        } catch(Exception ignored) {}
    }
    private void toggleTimer() {
        if(running) { handler.removeCallbacks(ticker); running=false; return; }
        running=true;
        ticker=new Runnable(){ public void run(){
            if(!running) return;
            seconds--;
            timerText.setText(String.format(java.util.Locale.US,"%02d:%02d",seconds/60,seconds%60));
            if(seconds<=0) {
                running=false;
                timerText.setText("زمان استراحت!");
                new AlertDialog.Builder(MainActivity.this).setMessage("آفرین! یک نوبت تمرکز تمام شد.")
                    .setPositiveButton("باشه",null).show();
            } else handler.postDelayed(this,1000);
        }};
        handler.postDelayed(ticker,1000);
    }
    private void resetTimer() {
        running=false; handler.removeCallbacks(ticker);
        seconds=25*60; timerText.setText("25:00");
    }
    @Override protected void onDestroy() {
        running=false; handler.removeCallbacksAndMessages(null); super.onDestroy();
    }
}