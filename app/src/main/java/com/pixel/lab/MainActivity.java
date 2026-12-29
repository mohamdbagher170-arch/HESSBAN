package com.pixel.lab;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
  static final int PICK_IMAGE=10, SAVE_IMAGE=11;
  Bitmap original, edited;
  ImageView preview;
  TextView fileInfo, empty;
  SeekBar brightBar, contrastBar, saturationBar, warmthBar, vignetteBar;
  String overlayText="";
  int rotation=0, filter=0;
  float brightness=0f, contrast=1f, saturation=1f, warmth=0f, vignette=0f;
  int bg=Color.rgb(13,16,29), panel=Color.rgb(25,30,49), accent=Color.rgb(139,92,246), white=Color.WHITE, muted=Color.rgb(166,174,197);
  LinearLayout root, controls;

  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(bg);
    getWindow().setNavigationBarColor(bg);
    getWindow().getDecorView().setSystemUiVisibility(0);
    buildUi();
  }

  GradientDrawable shape(int color,int radius){
    GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
  }
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
  TextView text(String s,int size,int color,boolean bold){
    TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
    if(bold)t.setTypeface(null,1); t.setGravity(Gravity.CENTER_VERTICAL); t.setTextDirection(View.TEXT_DIRECTION_RTL); return t;
  }
  Button button(String s){
    Button b=new Button(this); b.setText(s); b.setTextSize(13); b.setAllCaps(false);
    b.setTextColor(white); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
    return b;
  }
  LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void buildUi(){
    ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(bg);
    root=vertical(); root.setPadding(dp(16),dp(10),dp(16),dp(24)); scroll.addView(root); setContentView(scroll);
    TextView title=text("PIXEL LAB",25,white,true); title.setGravity(Gravity.CENTER); root.addView(title);
    TextView sub=text("ویرایشگر عکس همراه ابزارهای حرفه‌ای",13,muted,false); sub.setGravity(Gravity.CENTER); root.addView(sub);
    LinearLayout top=horizontal(); top.setPadding(0,dp(10),0,dp(10));
    Button open=button("＋ انتخاب عکس"); open.setOnClickListener(v->pickImage());
    top.addView(open,new LinearLayout.LayoutParams(0,dp(48),1));
    Button save=button("ذخیره خروجی"); save.setOnClickListener(v->saveImage());
    LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(48),1);sp.leftMargin=dp(8);top.addView(save,sp);root.addView(top);
    FrameLayout frame=new FrameLayout(this); frame.setBackground(shape(panel,22)); frame.setMinimumHeight(dp(245));
    preview=new ImageView(this); preview.setScaleType(ImageView.ScaleType.FIT_CENTER); preview.setAdjustViewBounds(true);
    FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(-1,-1);ip.setMargins(dp(8),dp(8),dp(8),dp(8));frame.addView(preview,ip);
    empty=text("عکس موردنظرت را انتخاب کن\n\n✦ ویرایش، فیلتر و ذخیره",16,muted,true);empty.setGravity(Gravity.CENTER);frame.addView(empty,new FrameLayout.LayoutParams(-1,-1));
    root.addView(frame,new LinearLayout.LayoutParams(-1,dp(270)));
    fileInfo=text("هنوز عکسی انتخاب نشده",12,muted,false);fileInfo.setPadding(dp(4),dp(8),dp(4),dp(8));root.addView(fileInfo);
    section("فیلترهای آماده");
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout filters=horizontal();
    String[] names={"اصلی","سیاه‌وسفید","گرم","سرد","دراماتیک","روشن"};
    for(int i=0;i<names.length;i++){final int ix=i;Button f=button(names[i]);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(43));p.rightMargin=dp(6);filters.addView(f,p);f.setOnClickListener(v->{filter=ix;render();});}
    hsv.addView(filters);root.addView(hsv);
    section("تنظیمات تصویر");
    brightBar=slider("روشنایی",-100,100,0);
    contrastBar=slider("کنتراست",50,200,100);
    saturationBar=slider("اشباع رنگ",0,200,100);\n    warmthBar=slider("دمای رنگ", -100,100,0);\n    vignetteBar=slider("تیرگی گوشه‌ها",0,100,0);
    section("ابزارها");
    LinearLayout tools=horizontal();
    addTool(tools,"↻ چرخش",()->{rotation=(rotation+90)%360;render();});
    addTool(tools,"▣ برش مربعی",()->cropSquare());
    addTool(tools,"T افزودن متن",()->addText());\n    addTool(tools,"↔ مقایسه",()->toggleOriginal());\n    addTool(tools,"↗ اشتراک",()->shareImage());
    root.addView(tools);
    LinearLayout resetRow=horizontal();Button reset=button("بازنشانی همه تغییرات");reset.setOnClickListener(v->reset());resetRow.addView(reset,new LinearLayout.LayoutParams(-1,dp(46)));root.addView(resetRow);
    TextView foot=text("پردازش عکس روی خود گوشی انجام می‌شود؛ عکس‌ها به سرور ارسال نمی‌شوند.",11,muted,false);foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(14),0,0);root.addView(foot);
    setControlsEnabled(false);
  }
  void section(String s){TextView t=text(s,16,white,true);t.setPadding(dp(2),dp(17),dp(2),dp(8));root.addView(t);}
  void addTool(LinearLayout row,String label,Runnable action){Button b=button(label);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.rightMargin=dp(5);row.addView(b,p);b.setOnClickListener(v->{if(original!=null)action.run();else toast("ابتدا یک عکس انتخاب کن");});}
  SeekBar slider(String label,int min,int max,int value){
    LinearLayout box=vertical();TextView t=text(label,13,muted,false);box.addView(t);
    SeekBar s=new SeekBar(this);s.setMax(max-min);s.setProgress(value-min);s.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));s.setThumbTintList(android.content.res.ColorStateList.valueOf(white));box.addView(s);
    root.addView(box);
    s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar b,int p,boolean user){if(!user)return;int val=p+min;
        if(b==brightBar)brightness=val;else if(b==contrastBar)contrast=val/100f;else if(b==saturationBar)saturation=val/100f;else if(b==warmthBar)warmth=val;else vignette=val/100f;
        render();
      }
      public void onStartTrackingTouch(SeekBar b){}
      public void onStopTrackingTouch(SeekBar b){}
    });return s;
  }
  void setControlsEnabled(boolean enabled){
    if(brightBar!=null)brightBar.setEnabled(enabled);
    if(contrastBar!=null)contrastBar.setEnabled(enabled);
    if(saturationBar!=null)saturationBar.setEnabled(enabled);\n    if(warmthBar!=null)warmthBar.setEnabled(enabled);\n    if(vignetteBar!=null)vignetteBar.setEnabled(enabled);
  }
  void pickImage(){
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);
    startActivityForResult(i,PICK_IMAGE);
  }
  @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
    super.onActivityResult(requestCode,resultCode,data);
    if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;
    Uri uri=data.getData();
    if(requestCode==PICK_IMAGE){
      try{
        getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
      }catch(Exception ignored){}
      try{
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
        InputStream a=getContentResolver().openInputStream(uri);BitmapFactory.decodeStream(a,null,opts);if(a!=null)a.close();
        int sample=1;while(opts.outWidth/sample>2000||opts.outHeight/sample>2000)sample*=2;
        BitmapFactory.Options real=new BitmapFactory.Options();real.inSampleSize=sample;real.inPreferredConfig=Bitmap.Config.ARGB_8888;
        InputStream in=getContentResolver().openInputStream(uri);original=BitmapFactory.decodeStream(in,null,real);if(in!=null)in.close();
        if(original==null){toast("خواندن عکس ناموفق بود");return;}
        rotation=0;filter=0;brightness=0;contrast=1;saturation=1;warmth=0;vignette=0;overlayText="";
        brightBar.setProgress(100);contrastBar.setProgress(50);saturationBar.setProgress(100);
        fileInfo.setText(original.getWidth()+" × "+original.getHeight()+" پیکسل");
        empty.setVisibility(View.GONE);setControlsEnabled(true);render();
      }catch(Exception e){toast("خطا در باز کردن عکس");}
    }else if(requestCode==SAVE_IMAGE){
      try{OutputStream out=getContentResolver().openOutputStream(uri);if(out==null)throw new IOException();edited.compress(Bitmap.CompressFormat.JPEG,94,out);out.flush();out.close();toast("عکس با موفقیت ذخیره شد");}
      catch(Exception e){toast("ذخیره عکس انجام نشد");}
    }
  }
  Bitmap transform(Bitmap src){
    Bitmap b=src;
    if(rotation!=0){Matrix m=new Matrix();m.postRotate(rotation);b=Bitmap.createBitmap(src,0,0,src.getWidth(),src.getHeight(),m,true);}
    Bitmap out=Bitmap.createBitmap(b.getWidth(),b.getHeight(),Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(out);Paint p=new Paint(3);
    float[] sat={saturation,0,0,0,0,0,saturation,0,0,0,0,0,saturation,0,0,0,0,0,1,0};
    ColorMatrix cm=new ColorMatrix(sat);
    float t=brightness;float k=contrast;
    float translate=128f*(1-k)+t;
    ColorMatrix extra=new ColorMatrix(new float[]{k,0,0,0,translate,0,k,0,0,translate,0,0,k,0,translate,0,0,0,1,0});
    cm.postConcat(extra);\n    if(warmth!=0){float w=warmth/100f*28f;cm.postConcat(new ColorMatrix(new float[]{1,0,0,0,w,0,1,0,0,w*.15f,0,0,1,0,-w,0,0,0,1,0}));}
    if(filter==1){cm.setSaturation(0);}
    if(filter==2){cm.postConcat(new ColorMatrix(new float[]{1.08f,0,0,0,8,0,1.00f,0,0,2,0,0,0.90f,0,-5,0,0,0,1,0}));}
    if(filter==3){cm.postConcat(new ColorMatrix(new float[]{0.92f,0,0,0,0,0,1.02f,0,0,0,0,0,1.10f,0,5,0,0,0,1,0}));}
    if(filter==4){cm.postConcat(new ColorMatrix(new float[]{1.25f,0,0,0,-20,0,1.25f,0,0,-20,0,0,1.25f,0,-20,0,0,0,1,0}));}
    if(filter==5){cm.postConcat(new ColorMatrix(new float[]{1.08f,0,0,0,15,0,1.08f,0,0,15,0,0,1.08f,0,15,0,0,0,1,0}));}
    p.setColorFilter(new ColorMatrixColorFilter(cm));c.drawBitmap(b,0,0,p);p.setColorFilter(null);
    if(!overlayText.isEmpty()){Paint tp=new Paint(3);tp.setColor(Color.WHITE);tp.setTextSize(Math.max(28,out.getWidth()/18f));tp.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));tp.setShadowLayer(5,2,2,Color.BLACK);c.drawText(overlayText,dp(18),out.getHeight()-dp(28),tp);}
    if(b!=src)b.recycle();return out;
  }
  void render(){if(original==null)return;Bitmap next=transform(original);if(edited!=null&&edited!=original)edited.recycle();edited=next;preview.setImageBitmap(edited);}
  void cropSquare(){
    if(original==null)return;Bitmap base=rotation==0?original:Bitmap.createBitmap(original,0,0,original.getWidth(),original.getHeight(),rotateMatrix(),true);
    int size=Math.min(base.getWidth(),base.getHeight());int x=(base.getWidth()-size)/2,y=(base.getHeight()-size)/2;
    Bitmap cropped=Bitmap.createBitmap(base,x,y,size,size);if(base!=original)base.recycle();
    original=cropped;rotation=0;render();fileInfo.setText(original.getWidth()+" × "+original.getHeight()+" پیکسل • برش مربعی");
  }
  Matrix rotateMatrix(){Matrix m=new Matrix();m.postRotate(rotation);return m;}
  void addText(){
    EditText input=new EditText(this);input.setSingleLine(true);input.setHint("متن روی عکس");
    input.setText(overlayText);
    new AlertDialog.Builder(this).setTitle("افزودن نوشته").setView(input).setNegativeButton("لغو",null).setPositiveButton("اعمال",(d,w)->{overlayText=input.getText().toString().trim();render();}).show();
  }
  void reset(){if(original==null)return;rotation=0;filter=0;brightness=0;contrast=1;saturation=1;warmth=0;vignette=0;overlayText="";brightBar.setProgress(100);contrastBar.setProgress(50);saturationBar.setProgress(100);warmthBar.setProgress(100);vignetteBar.setProgress(0);render();}
  void toggleOriginal(){if(original==null)return;if(preview.getDrawable()!=null && preview.getDrawable().getBitmap()==edited)preview.setImageBitmap(original);else preview.setImageBitmap(edited);}\n  void shareImage(){if(edited==null){toast("ابتدا عکس انتخاب کن");return;}try{File file=new File(getCacheDir(),"pixel-lab-share.jpg");FileOutputStream out=new FileOutputStream(file);edited.compress(Bitmap.CompressFormat.JPEG,92,out);out.close();Uri uri=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".provider",file);Intent send=new Intent(Intent.ACTION_SEND);send.setType("image/jpeg");send.putExtra(Intent.EXTRA_STREAM,uri);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"اشتراک عکس"));}catch(Exception e){toast("اشتراک‌گذاری در دسترس نیست");}}\n  void saveImage(){
    if(edited==null){toast("ابتدا یک عکس انتخاب کن");return;}
    Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/jpeg");i.putExtra(Intent.EXTRA_TITLE,"PixelLab-"+System.currentTimeMillis()+".jpg");startActivityForResult(i,SAVE_IMAGE);
  }
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  @Override protected void onDestroy(){super.onDestroy();if(original!=null&&!original.isRecycled())original.recycle();if(edited!=null&&edited!=original&&!edited.isRecycled())edited.recycle();}
}