package ir.hessban.lab;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {
    private LinearLayout root;
    private SensorManager sensorManager;
    private TextView sensorText;
    private Sensor accelerometer, lightSensor, magneticSensor;
    private float ax, ay, az, lux, mx, my, mz;
    private boolean hasAccel, hasLight, hasMag;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        sensorManager = (SensorManager)getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        hasAccel = accelerometer != null; hasLight = lightSensor != null; hasMag = magneticSensor != null;
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 22, 20, 28);
        root.setBackgroundColor(0xFFF2F6F8);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("حس‌بان | آزمایشگاه علمی همراه");
        title.setTextSize(24); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF123B52); title.setGravity(Gravity.CENTER);
        root.addView(title, match());
        TextView sub = new TextView(this);
        sub.setText("اندازه‌گیری، محاسبه و تحلیل داده — کاملاً آفلاین");
        sub.setTextSize(14); sub.setTextColor(0xFF526875); sub.setGravity(Gravity.CENTER);
        sub.setPadding(0,8,0,18); root.addView(sub, match());

        addHeader("۱) حسگرهای گوشی");
        sensorText = new TextView(this);
        sensorText.setTextSize(16); sensorText.setTextColor(0xFF183746);
        sensorText.setPadding(16,16,16,16); sensorText.setBackgroundColor(0xFFFFFFFF);
        root.addView(sensorText, match());
        updateSensorText();
        addHeader("۲) محاسبه‌گرهای علمی");
        addCalculator("چگالی", "جرم (گرم)", "حجم (سانتی‌متر مکعب)", 0);
        addCalculator("سرعت", "مسافت (متر)", "زمان (ثانیه)", 1);
        addCalculator("درصد تغییر", "مقدار اولیه", "مقدار نهایی", 2);
        addHeader("۳) تحلیل مجموعه داده");
        addDataAnalyzer();
        TextView foot = new TextView(this);
        foot.setText("حس‌بان نسخه ۱.۰ | داده‌ها فقط روی همین دستگاه پردازش می‌شوند.");
        foot.setTextColor(0xFF607782); foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,22,0,0); root.addView(foot, match());
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private void addHeader(String text) {
        TextView h = new TextView(this); h.setText(text); h.setTextSize(19);
        h.setTypeface(null, Typeface.BOLD); h.setTextColor(0xFF176B72);
        h.setPadding(2,22,2,10); root.addView(h, match());
    }
    private EditText input(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(15);
        e.setHint(hint); e.setInputType(8194);
        e.setPadding(12,4,12,4); e.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams p = match(); p.bottomMargin = 8; root.addView(e,p); return e;
    }
    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF176B72));
        LinearLayout.LayoutParams p = match(); p.bottomMargin = 8; root.addView(b,p); return b;
    }
    private void addCalculator(String name, String first, String second, int mode) {
        TextView label = new TextView(this); label.setText(name); label.setTextSize(16);
        label.setTypeface(null,Typeface.BOLD); label.setTextColor(0xFF183746); root.addView(label,match());
        EditText a = input(first), b = input(second);
        TextView result = new TextView(this); result.setTextSize(15); result.setTextColor(0xFF123B52);
        result.setPadding(8,6,8,10); root.addView(result,match());
        Button calc = button("محاسبه " + name);
        calc.setOnClickListener(v -> {
            try {
                double x = Double.parseDouble(a.getText().toString().trim());
                double y = Double.parseDouble(b.getText().toString().trim());
                double z;
                if (mode == 0) { if (y == 0) throw new ArithmeticException(); z=x/y; }
                else if (mode == 1) { if (y == 0) throw new ArithmeticException(); z=x/y; }
                else { if (x == 0) throw new ArithmeticException(); z=((y-x)/Math.abs(x))*100.0; }
                String unit = mode==0 ? " گرم بر سانتی‌متر مکعب" : mode==1 ? " متر بر ثانیه" : " درصد";
                result.setText("نتیجه: " + String.format(Locale.US,"%.4f",z) + unit);
            } catch (Exception ex) { result.setText("لطفاً عدد معتبر وارد کنید و مخرج صفر نباشد."); }
        });
    }
    private void addDataAnalyzer() {
        EditText values = input("اعداد را با ویرگول جدا کنید؛ مثال: 12, 15, 18, 20");
        TextView result = new TextView(this); result.setTextColor(0xFF183746);
        result.setTextSize(15); result.setPadding(8,6,8,12); root.addView(result,match());
        Button analyze = button("تحلیل داده‌ها");
        analyze.setOnClickListener(v -> {
            try {
                String[] parts = values.getText().toString().split("[,،\\s]+");
                double sum=0,min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY; int n=0;
                for(String part:parts) if(!part.trim().isEmpty()) {
                    double d=Double.parseDouble(part.trim()); sum+=d; min=Math.min(min,d); max=Math.max(max,d); n++;
                }
                if(n==0) throw new Exception();
                result.setText(String.format(Locale.US,"تعداد: %d\nمیانگین: %.3f\nکمینه: %.3f\nبیشینه: %.3f\nدامنه: %.3f",n,sum/n,min,max,max-min));
            } catch(Exception ex) { result.setText("ورودی نامعتبر است؛ فقط عدد وارد کنید."); }
        });
    }
    private void updateSensorText() {
        if(sensorText==null) return;
        String s = "شتاب‌سنج: " + (hasAccel ? String.format(Locale.US,"X %.2f | Y %.2f | Z %.2f m/s²",ax,ay,az) : "در گوشی موجود نیست")
            + "\n\nنور: " + (hasLight ? String.format(Locale.US,"%.1f لوکس",lux) : "در گوشی موجود نیست")
            + "\n\nمیدان مغناطیسی: " + (hasMag ? String.format(Locale.US,"X %.1f | Y %.1f | Z %.1f µT",mx,my,mz) : "در گوشی موجود نیست");
        sensorText.setText(s);
    }
    @Override protected void onResume() {
        super.onResume();
        if(hasAccel) sensorManager.registerListener(this,accelerometer,SensorManager.SENSOR_DELAY_UI);
        if(hasLight) sensorManager.registerListener(this,lightSensor,SensorManager.SENSOR_DELAY_UI);
        if(hasMag) sensorManager.registerListener(this,magneticSensor,SensorManager.SENSOR_DELAY_UI);
    }
    @Override protected void onPause() { super.onPause(); sensorManager.unregisterListener(this); }
    @Override public void onSensorChanged(SensorEvent e) {
        if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER){ax=e.values[0];ay=e.values[1];az=e.values[2];}
        else if(e.sensor.getType()==Sensor.TYPE_LIGHT) lux=e.values[0];
        else if(e.sensor.getType()==Sensor.TYPE_MAGNETIC_FIELD){mx=e.values[0];my=e.values[1];mz=e.values[2];}
        updateSensorText();
    }
    @Override public void onAccuracyChanged(Sensor sensor,int accuracy) {}
}
