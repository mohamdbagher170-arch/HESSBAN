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
import java.net.*;
import org.json.*;
import android.util.Base64;

public class MainActivity extends Activity {
  static final int PICK_IMAGE=10, SAVE_IMAGE=11, PICK_LAYER=12;
  static class Layer { Bitmap bitmap; String sticker; boolean textLayer=false; float x=.5f,y=.5f,scale=.28f,angle=0; Layer(Bitmap b){bitmap=b;} Layer(String e){sticker=e;} }
  ArrayList<Layer> layers=new ArrayList<>(); ArrayList<Path> strokes=new ArrayList<>(); Path activeStroke; boolean drawMode=false, mirrored=false; int selectedLayer=-1, frameStyle=0;
  Bitmap original, edited;
  ImageView preview;
  TextView fileInfo, empty;
  SeekBar brightBar, contrastBar, saturationBar, warmthBar, vignetteBar;
  String overlayText="";
  String geminiApiKey=null;
  int drawingColor=Color.WHITE;
  float drawingWidth=.004f;
  ProgressDialog aiProgress;
  EditText aiCommandInput;
  Button geminiButton;
  int rotation=0, filter=0;
  boolean showingOriginal=false;
  float brightness=0f, contrast=1f, saturation=1f, warmth=0f, vignette=0f;
  int bg=Color.rgb(13,16,29), panel=Color.rgb(25,30,49), accent=Color.rgb(139,92,246), white=Color.WHITE, muted=Color.rgb(166,174,197);
  LinearLayout root, controls;

  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(bg);
    getWindow().setNavigationBarColor(bg);
    getWindow().getDecorView().setSystemUiVisibility(0);
    geminiApiKey=getSharedPreferences("pixel_lab_settings",MODE_PRIVATE).getString("gemini_key",null);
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
    getWindow().setStatusBarColor(Color.rgb(12,14,25));
    getWindow().setNavigationBarColor(Color.rgb(12,14,25));
    ScrollView scroll=new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.setBackgroundColor(Color.rgb(12,14,25));
    root=vertical();
    root.setPadding(dp(14),dp(10),dp(14),dp(26));
    scroll.addView(root);
    setContentView(scroll);

    LinearLayout header=horizontal();
    header.setPadding(dp(2),dp(4),dp(2),dp(12));
    TextView brand=text("PIXEL LAB",22,white,true);
    header.addView(brand,new LinearLayout.LayoutParams(0,dp(42),1));
    TextView pro=text("✦  PHOTO EDITOR",10,Color.rgb(184,164,255),true);
    pro.setGravity(Gravity.CENTER);
    pro.setPadding(dp(10),dp(7),dp(10),dp(7));
    pro.setBackground(shape(Color.rgb(42,31,76),30));
    header.addView(pro);
    root.addView(header);

    LinearLayout action=horizontal();
    Button open=button("＋  عکس جدید");
    open.setOnClickListener(v->pickImage());
    LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,dp(48),1);
    action.addView(open,op);
    Button save=button("↓  خروجی");
    save.setOnClickListener(v->saveImage());
    LinearLayout.LayoutParams sv=new LinearLayout.LayoutParams(0,dp(48),1);
    sv.leftMargin=dp(8);action.addView(save,sv);
    root.addView(action);

    LinearLayout aiCard=vertical();
    aiCard.setPadding(dp(12),dp(10),dp(12),dp(12));
    aiCard.setBackground(shape(Color.rgb(24,27,47),16));
    LinearLayout aiHead=horizontal();
    aiHead.addView(text("✦ دستیار هوشمند Gemini",15,white,true),new LinearLayout.LayoutParams(0,dp(34),1));
    Button aiKey=button(geminiApiKey==null?"اتصال":"متصل ✓");
    geminiButton=aiKey;
    aiHead.addView(aiKey,new LinearLayout.LayoutParams(dp(88),dp(36)));
    aiKey.setOnClickListener(v->showAiKeyDialog());
    aiCard.addView(aiHead);
    aiCommandInput=new EditText(this);
    aiCommandInput.setSingleLine(false);aiCommandInput.setMinLines(2);
    aiCommandInput.setTextColor(white);aiCommandInput.setHintTextColor(muted);
    aiCommandInput.setHint("مثلاً: تصویر را گرم‌تر کن، متن اضافه کن و قاب طلایی بگذار");
    aiCommandInput.setPadding(dp(12),dp(9),dp(12),dp(9));
    aiCommandInput.setBackground(shape(Color.rgb(14,17,31),11));
    aiCard.addView(aiCommandInput,new LinearLayout.LayoutParams(-1,dp(72)));
    Button run=button("✦ اجرای دستور هوشمند");
    run.setOnClickListener(v->runAiCommand());
    LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(42));rp.topMargin=dp(8);
    aiCard.addView(run,rp);
    root.addView(aiCard);

    TextView previewTitle=text("پیش‌نمایش ویرایش",14,white,true);
    previewTitle.setPadding(dp(3),dp(15),dp(3),dp(8));root.addView(previewTitle);
    FrameLayout frame=new FrameLayout(this);
    GradientDrawable previewBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(35,39,65),Color.rgb(17,20,34)});
    previewBg.setCornerRadius(dp(18));frame.setBackground(previewBg);
    frame.setMinimumHeight(dp(330));
    preview=new ImageView(this){float downX,downY;boolean dragging=false;
      @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        if(drawMode&&activeStroke!=null&&getWidth()>0&&getHeight()>0){
          float[] r=imageRect();canvas.save();canvas.translate(r[0],r[1]);canvas.scale(r[2],r[3]);
          Paint ink=new Paint(3);ink.setColor(drawingColor);ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(drawingWidth);
          ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);canvas.drawPath(activeStroke,ink);canvas.restore();
        }
      }
      @Override public boolean onTouchEvent(android.view.MotionEvent e){
        if(drawMode){
          float[] p=toImagePoint(e.getX(),e.getY());
          if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){activeStroke=new Path();activeStroke.moveTo(p[0],p[1]);strokes.add(activeStroke);invalidate();return true;}
          if(e.getAction()==android.view.MotionEvent.ACTION_MOVE&&activeStroke!=null){activeStroke.lineTo(p[0],p[1]);invalidate();return true;}
          if(e.getAction()==android.view.MotionEvent.ACTION_UP||e.getAction()==android.view.MotionEvent.ACTION_CANCEL){activeStroke=null;render();return true;}
          return true;
        }
        if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){
          float[] p=toImagePoint(e.getX(),e.getY());selectedLayer=findLayerAt(p[0],p[1]);
          downX=e.getX();downY=e.getY();dragging=selectedLayer>=0;render();return true;
        }
        if(e.getAction()==android.view.MotionEvent.ACTION_MOVE&&dragging&&selectedLayer>=0){
          float[] r=imageRect();float dx=(e.getX()-downX)/Math.max(1,r[2]),dy=(e.getY()-downY)/Math.max(1,r[3]);
          downX=e.getX();downY=e.getY();Layer l=layers.get(selectedLayer);
          l.x=Math.max(.02f,Math.min(.98f,l.x+dx));l.y=Math.max(.02f,Math.min(.98f,l.y+dy));render();return true;
        }
        if(e.getAction()==android.view.MotionEvent.ACTION_UP||e.getAction()==android.view.MotionEvent.ACTION_CANCEL){dragging=false;return true;}
        return true;
      }
    };
    preview.setScaleType(ImageView.ScaleType.FIT_CENTER);preview.setAdjustViewBounds(true);
    FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(-1,-1);ip.setMargins(dp(8),dp(8),dp(8),dp(8));frame.addView(preview,ip);
    empty=text("＋\n\nبرای شروع، یک عکس انتخاب کن",16,muted,true);empty.setGravity(Gravity.CENTER);
    frame.addView(empty,new FrameLayout.LayoutParams(-1,-1));
    root.addView(frame,new LinearLayout.LayoutParams(-1,dp(350)));
    fileInfo=text("آماده برای ویرایش  •  JPG / PNG",11,muted,false);
    fileInfo.setGravity(Gravity.CENTER);fileInfo.setPadding(0,dp(8),0,dp(4));root.addView(fileInfo);

    section("ابزارهای اصلی");
    HorizontalScrollView mainScroll=new HorizontalScrollView(this);mainScroll.setHorizontalScrollBarEnabled(false);
    LinearLayout mainTools=horizontal();
    addTool(mainTools,"✎ نقاشی",()->toggleDrawMode());
    addTool(mainTools,"T متن",()->addText());
    addTool(mainTools,"☺ استیکر",()->chooseSticker());
    addTool(mainTools,"▧ قاب",()->chooseFrame());
    addTool(mainTools,"◩ برش",()->cropSquare());
    addTool(mainTools,"◐ فیلتر",()->showFilterPanel());
    mainScroll.addView(mainTools);root.addView(mainScroll);

    section("فیلترهای سینمایی");
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout filters=horizontal();
    String[] names={"اصلی","سیاه‌وسفید","گرم","سرد","دراماتیک","روشن"};
    for(int i=0;i<names.length;i++){final int ix=i;Button f=button(names[i]);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(40));p.rightMargin=dp(7);filters.addView(f,p);f.setOnClickListener(v->{filter=ix;render();});}
    hsv.addView(filters);root.addView(hsv);

    section("تنظیم دقیق رنگ و نور");
    brightBar=slider("روشنایی",-100,100,0);
    contrastBar=slider("کنتراست",50,200,100);
    saturationBar=slider("اشباع رنگ",0,200,100);
    warmthBar=slider("دمای رنگ",-100,100,0);
    vignetteBar=slider("تیرگی گوشه‌ها",0,100,0);

    section("لایه‌ها و عناصر");
    LinearLayout layerRow=horizontal();
    addTool(layerRow,"＋ عکس",()->pickLayer());addTool(layerRow,"متن",()->addText());addTool(layerRow,"استیکر",()->chooseSticker());addTool(layerRow,"حذف",()->removeLayer());
    root.addView(layerRow);
    LinearLayout transformRow=horizontal();
    addTool(transformRow,"بزرگ‌تر",()->resizeLayer(1.15f));addTool(transformRow,"کوچک‌تر",()->resizeLayer(.87f));addTool(transformRow,"چرخش",()->rotateLayer());
    root.addView(transformRow);
    TextView tip=text("برای انتخاب لایه روی آن بزن و با انگشت جابه‌جایش کن.",11,muted,false);
    tip.setPadding(dp(3),dp(6),dp(3),dp(6));root.addView(tip);
    LinearLayout moveRow=horizontal();
    addTool(moveRow,"↑ بالا",()->moveLayer(0,-.025f));addTool(moveRow,"↓ پایین",()->moveLayer(0,.025f));addTool(moveRow,"← چپ",()->moveLayer(-.025f,0));addTool(moveRow,"راست →",()->moveLayer(.025f,0));
    root.addView(moveRow);

    section("نقاشی و اصلاح");
    LinearLayout inkRow=horizontal();
    addTool(inkRow,"رنگ قلم",()->chooseDrawingColor());addTool(inkRow,"ضخامت",()->chooseDrawingWidth());addTool(inkRow,"برگشت خط",()->undoStroke());addTool(inkRow,"پاک‌کردن خطوط",()->{strokes.clear();render();});
    root.addView(inkRow);
    LinearLayout extraRow=horizontal();
    addTool(extraRow,"↻ چرخش عکس",()->{rotation=(rotation+90)%360;render();});
    addTool(extraRow,"↔ قرینه",()->{mirrored=!mirrored;render();});
    addTool(extraRow,"مقایسه",()->toggleOriginal());
    addTool(extraRow,"برش ۴:۳",()->cropRatio(4,3));
    root.addView(extraRow);
    LinearLayout extraRow2=horizontal();
    addTool(extraRow2,"برش ۱۶:۹",()->cropRatio(16,9));
    addTool(extraRow2,"PIP",()->pickLayer());
    addTool(extraRow2,"بازنشانی",()->reset());
    Button reset=button("بازنشانی کامل ویرایش");
    reset.setOnClickListener(v->reset());
    LinearLayout.LayoutParams resetP=new LinearLayout.LayoutParams(-1,dp(44));resetP.topMargin=dp(8);root.addView(reset,resetP);
    TextView foot=text("PIXEL LAB  •  ویرایش عکس روی دستگاه",10,muted,false);
    foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(18),0,0);root.addView(foot);
    setControlsEnabled(false);
  }
  void showFilterPanel(){toast("فیلتر دلخواه را از نوار فیلترهای سینمایی انتخاب کن");}
  float[] imageRect(){
    float vw=Math.max(1,preview.getWidth()),vh=Math.max(1,preview.getHeight());Bitmap b=showingOriginal?original:edited;
    if(b==null)return new float[]{0,0,vw,vh};float scale=Math.min(vw/b.getWidth(),vh/b.getHeight());
    float dw=b.getWidth()*scale,dh=b.getHeight()*scale;return new float[]{(vw-dw)/2f,(vh-dh)/2f,dw,dh};
  }
  float[] toImagePoint(float x,float y){float[] r=imageRect();return new float[]{Math.max(0,Math.min(1,(x-r[0])/Math.max(1,r[2]))),Math.max(0,Math.min(1,(y-r[1])/Math.max(1,r[3])))};}
  int findLayerAt(float x,float y){
    for(int i=layers.size()-1;i>=0;i--){Layer l=layers.get(i);float dx=x-l.x,dy=y-l.y;float radius=l.bitmap!=null?Math.max(.09f,l.scale*.55f):.13f;if(dx*dx+dy*dy<=radius*radius)return i;}return -1;
  }
  void moveLayer(float dx,float dy){if(selectedLayer<0||selectedLayer>=layers.size()){toast("ابتدا متن یا استیکر را لمس کن");return;}Layer l=layers.get(selectedLayer);l.x=Math.max(.02f,Math.min(.98f,l.x+dx));l.y=Math.max(.02f,Math.min(.98f,l.y+dy));render();}
  void undoStroke(){if(strokes.isEmpty()){toast("خطی برای برگشت وجود ندارد");return;}strokes.remove(strokes.size()-1);render();}
  void chooseDrawingColor(){String[] names={"سفید","مشکی","قرمز","آبی","زرد","سبز"};int[] colors={Color.WHITE,Color.BLACK,Color.RED,Color.BLUE,Color.YELLOW,Color.GREEN};new AlertDialog.Builder(this).setTitle("رنگ قلم").setItems(names,(d,w)->{drawingColor=colors[w];toast("رنگ قلم تغییر کرد");}).show();}
  void chooseDrawingWidth(){String[] names={"نازک","متوسط","ضخیم"};float[] widths={.002f,.004f,.008f};new AlertDialog.Builder(this).setTitle("ضخامت قلم").setItems(names,(d,w)->{drawingWidth=widths[w];toast("ضخامت قلم تغییر کرد");}).show();}
  void section(String s){TextView t=text(s,16,white,true);t.setPadding(dp(2),dp(17),dp(2),dp(8));root.addView(t);}
  void addTool(LinearLayout row,String label,Runnable action){
    LinearLayout tile=vertical();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(4),dp(7),dp(4),dp(7));
    tile.setBackground(shape(Color.rgb(27,31,51),13));
    String icon=label;String caption=label;
    int space=label.indexOf(' ');if(space>0){icon=label.substring(0,space);caption=label.substring(space+1);}
    TextView glyph=text(icon,19,Color.rgb(190,166,255),true);glyph.setGravity(Gravity.CENTER);
    TextView name=text(caption,10,white,true);name.setGravity(Gravity.CENTER);name.setMaxLines(2);
    tile.addView(glyph,new LinearLayout.LayoutParams(-1,dp(27)));
    tile.addView(name,new LinearLayout.LayoutParams(-1,dp(27)));
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(62),1);p.rightMargin=dp(5);row.addView(tile,p);
    tile.setOnClickListener(v->{if(original!=null)action.run();else toast("ابتدا یک عکس انتخاب کن");});
  }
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
    if(saturationBar!=null)saturationBar.setEnabled(enabled);
    if(warmthBar!=null)warmthBar.setEnabled(enabled);
    if(vignetteBar!=null)vignetteBar.setEnabled(enabled);
  }
  void pickImage(){
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);
    startActivityForResult(i,PICK_IMAGE);
  }
  @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
    super.onActivityResult(requestCode,resultCode,data);
    if(resultCode!=RESULT_OK||data==null)return;
    Uri uri=data.getData();
    if(requestCode==PICK_LAYER){
      try{
        if(data.getClipData()!=null){
          android.content.ClipData clip=data.getClipData();
          for(int n=0;n<clip.getItemCount();n++)addImageLayer(clip.getItemAt(n).getUri());
        }else addImageLayer(uri);
        render();toast("عکس‌ها به‌صورت لایه اضافه شدند؛ هر لایه را انتخاب و جابه‌جا کن");
      }catch(Exception e){toast("افزودن عکس ناموفق بود: "+e.getMessage());}
    }else if(requestCode==PICK_IMAGE){
      if(uri==null){toast("فایلی انتخاب نشد");return;}
      try{
        getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
      }catch(Exception ignored){}
      try{
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
        InputStream a=getContentResolver().openInputStream(uri);BitmapFactory.decodeStream(a,null,opts);if(a!=null)a.close();
        int sample=1;while(opts.outWidth/sample>2000||opts.outHeight/sample>2000)sample*=2;
        BitmapFactory.Options real=new BitmapFactory.Options();real.inSampleSize=sample;real.inPreferredConfig=Bitmap.Config.ARGB_8888;
        InputStream in=getContentResolver().openInputStream(uri);Bitmap loaded=BitmapFactory.decodeStream(in,null,real);if(in!=null)in.close();
        if(loaded==null){toast("خواندن عکس ناموفق بود");return;}
        if(edited!=null&&edited!=original&&!edited.isRecycled())edited.recycle();
        if(original!=null&&!original.isRecycled())original.recycle();
        original=loaded;edited=null;
        rotation=0;filter=0;brightness=0;contrast=1;saturation=1;warmth=0;vignette=0;overlayText="";clearLayers();strokes.clear();drawMode=false;mirrored=false;frameStyle=0;
        brightBar.setProgress(100);contrastBar.setProgress(50);saturationBar.setProgress(100);
        fileInfo.setText(original.getWidth()+" × "+original.getHeight()+" پیکسل");
        empty.setVisibility(View.GONE);setControlsEnabled(true);render();
      }catch(Exception e){toast("خطا در باز کردن عکس");}
    }else if(requestCode==SAVE_IMAGE){
      if(uri==null){toast("محل ذخیره انتخاب نشد");return;}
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
    cm.postConcat(extra);
    if(warmth!=0){float w=warmth/100f*28f;cm.postConcat(new ColorMatrix(new float[]{1,0,0,0,w,0,1,0,0,w*.15f,0,0,1,0,-w,0,0,0,1,0}));}
    if(filter==1){cm.setSaturation(0);}
    if(filter==2){cm.postConcat(new ColorMatrix(new float[]{1.08f,0,0,0,8,0,1.00f,0,0,2,0,0,0.90f,0,-5,0,0,0,1,0}));}
    if(filter==3){cm.postConcat(new ColorMatrix(new float[]{0.92f,0,0,0,0,0,1.02f,0,0,0,0,0,1.10f,0,5,0,0,0,1,0}));}
    if(filter==4){cm.postConcat(new ColorMatrix(new float[]{1.25f,0,0,0,-20,0,1.25f,0,0,-20,0,0,1.25f,0,-20,0,0,0,1,0}));}
    if(filter==5){cm.postConcat(new ColorMatrix(new float[]{1.08f,0,0,0,15,0,1.08f,0,0,15,0,0,1.08f,0,15,0,0,0,1,0}));}
    p.setColorFilter(new ColorMatrixColorFilter(cm));if(mirrored){c.save();c.scale(-1,1,out.getWidth()/2f,out.getHeight()/2f);c.drawBitmap(b,0,0,p);c.restore();}else c.drawBitmap(b,0,0,p);p.setColorFilter(null);
    for(Layer layer:layers){
      float cx=out.getWidth()*layer.x, cy=out.getHeight()*layer.y;
      c.save();c.translate(cx,cy);c.rotate(layer.angle);
      if(layer.bitmap!=null){
        float maxW=out.getWidth()*layer.scale;
        float ratio=Math.min(maxW/layer.bitmap.getWidth(),(out.getHeight()*.55f)/layer.bitmap.getHeight());
        float w=layer.bitmap.getWidth()*ratio,h=layer.bitmap.getHeight()*ratio;
        RectF dst=new RectF(-w/2,-h/2,w/2,h/2);Paint lp=new Paint(3);lp.setAlpha(245);c.drawBitmap(layer.bitmap,null,dst,lp);
        if(layers.indexOf(layer)==selectedLayer){Paint edge=new Paint(3);edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(Math.max(2,out.getWidth()/350f));edge.setColor(Color.WHITE);c.drawRect(dst,edge);}
      }else if(layer.sticker!=null){
        Paint ep=new Paint(3);ep.setTextAlign(Paint.Align.CENTER);
        if(layer.textLayer){ep.setColor(Color.WHITE);ep.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));ep.setTextSize(out.getWidth()*.075f*(layer.scale/.28f));ep.setShadowLayer(5,2,2,Color.BLACK);}else ep.setTextSize(out.getWidth()*.13f*(layer.scale/.28f));
        c.drawText(layer.sticker,0,ep.getTextSize()*.35f,ep);
      }
      c.restore();
    }
    if(frameStyle!=0){
      Paint fp=new Paint(3);fp.setStyle(Paint.Style.STROKE);fp.setStrokeWidth(Math.max(8,out.getWidth()*.025f));
      fp.setColor(frameStyle==1?Color.WHITE:frameStyle==2?Color.BLACK:frameStyle==3?Color.rgb(255,190,70):Color.WHITE);
      c.drawRect(fp.getStrokeWidth()/2,fp.getStrokeWidth()/2,out.getWidth()-fp.getStrokeWidth()/2,out.getHeight()-fp.getStrokeWidth()/2,fp);
      if(frameStyle==4){fp.setStrokeWidth(Math.max(2,out.getWidth()*.008f));fp.setColor(Color.WHITE);c.drawRect(out.getWidth()*.045f,out.getHeight()*.045f,out.getWidth()*.955f,out.getHeight()*.955f,fp);}
    }
    if(!strokes.isEmpty()){c.save();c.scale(out.getWidth(),out.getHeight());Paint dp=new Paint(3);dp.setColor(drawingColor);dp.setStyle(Paint.Style.STROKE);dp.setStrokeWidth(drawingWidth);dp.setStrokeCap(Paint.Cap.ROUND);dp.setStrokeJoin(Paint.Join.ROUND);dp.setAntiAlias(true);for(Path path:strokes)c.drawPath(path,dp);c.restore();}
    if(vignette>0){Paint vp=new Paint(3);RadialGradient rg=new RadialGradient(out.getWidth()/2f,out.getHeight()/2f,Math.max(out.getWidth(),out.getHeight())*.72f,new int[]{Color.TRANSPARENT,Color.argb((int)(vignette*170),0,0,0)},null,Shader.TileMode.CLAMP);vp.setShader(rg);c.drawRect(0,0,out.getWidth(),out.getHeight(),vp);}
    if(!overlayText.isEmpty()){Paint tp=new Paint(3);tp.setColor(Color.WHITE);tp.setTextSize(Math.max(28,out.getWidth()/18f));tp.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));tp.setShadowLayer(5,2,2,Color.BLACK);c.drawText(overlayText,dp(18),out.getHeight()-dp(28),tp);}
    if(b!=src)b.recycle();return out;
  }
  void render(){if(original==null)return;showingOriginal=false;Bitmap next=transform(original);if(edited!=null&&edited!=original)edited.recycle();edited=next;preview.setImageBitmap(edited);}
  void cropSquare(){
    if(original==null)return;Bitmap old=original;Bitmap base=rotation==0?old:Bitmap.createBitmap(old,0,0,old.getWidth(),old.getHeight(),rotateMatrix(),true);
    int size=Math.min(base.getWidth(),base.getHeight());int x=(base.getWidth()-size)/2,y=(base.getHeight()-size)/2;
    Bitmap cropped=Bitmap.createBitmap(base,x,y,size,size);if(base!=old&&base!=cropped)base.recycle();
    if(old!=cropped&&!old.isRecycled())old.recycle();original=cropped;rotation=0;strokes.clear();render();fileInfo.setText(original.getWidth()+" × "+original.getHeight()+" پیکسل • برش مربعی");
  }
  Matrix rotateMatrix(){Matrix m=new Matrix();m.postRotate(rotation);return m;}
  void toggleDrawMode(){drawMode=!drawMode;toast(drawMode?"حالت نقاشی روشن است؛ روی عکس بکش":"حالت نقاشی خاموش شد");}
  void cropRatio(int rw,int rh){
    if(original==null)return;Bitmap base=rotation==0?original:Bitmap.createBitmap(original,0,0,original.getWidth(),original.getHeight(),rotateMatrix(),true);
    int w=base.getWidth(),h=base.getHeight();float target=(float)rw/rh;int cw=w,ch=h;
    if((float)w/h>target)cw=Math.max(1,(int)(h*target));else ch=Math.max(1,(int)(w/target));
    int x=(w-cw)/2,y=(h-ch)/2;Bitmap cropped=Bitmap.createBitmap(base,x,y,cw,ch);if(base!=original&&base!=cropped)base.recycle();
    if(original!=cropped&&!original.isRecycled())original.recycle();original=cropped;rotation=0;strokes.clear();render();fileInfo.setText(cw+" × "+ch+" پیکسل • برش "+rw+":"+rh);
  }
  void pickLayer(){
    if(original==null){toast("ابتدا عکس اصلی را انتخاب کن");return;}
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);startActivityForResult(i,PICK_LAYER);
  }
  void addImageLayer(Uri uri)throws Exception{
    if(uri==null)throw new IOException("فایل تصویر انتخاب نشده است");
    BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;InputStream q=getContentResolver().openInputStream(uri);BitmapFactory.decodeStream(q,null,o);if(q!=null)q.close();int sample=1;while(o.outWidth/sample>1200||o.outHeight/sample>1200)sample*=2;BitmapFactory.Options z=new BitmapFactory.Options();z.inSampleSize=sample;InputStream q2=getContentResolver().openInputStream(uri);Bitmap layer=BitmapFactory.decodeStream(q2,null,z);if(q2!=null)q2.close();if(layer!=null){Layer l=new Layer(layer);l.x=.5f+(layers.size()%4)*.04f;l.y=.5f+(layers.size()%4)*.04f;layers.add(l);selectedLayer=layers.size()-1;}}
  void chooseSticker(){
    if(original==null){toast("ابتدا عکس اصلی را انتخاب کن");return;}
    String[] stickers={"⭐","❤️","🔥","✨","🌈","🌸","🦋","☀️","🌙","💎","🎉","😎","🐱","🐼","🌿","⚡","👑","💫"};
    new AlertDialog.Builder(this).setTitle("انتخاب استیکر").setItems(stickers,(d,w)->{Layer l=new Layer(stickers[w]);layers.add(l);selectedLayer=layers.size()-1;render();toast("استیکر اضافه شد؛ روی پیش‌نمایش بکش");}).show();
  }
  void chooseFrame(){
    String[] frames={"بدون قاب","قاب سفید","قاب مشکی","قاب طلایی","قاب دوخط سفید"};
    new AlertDialog.Builder(this).setTitle("قاب عکس").setItems(frames,(d,w)->{frameStyle=w;render();}).show();
  }
  void resizeLayer(float factor){if(selectedLayer<0||selectedLayer>=layers.size()){toast("اول یک لایه اضافه کن");return;}Layer l=layers.get(selectedLayer);l.scale=Math.max(.08f,Math.min(1.2f,l.scale*factor));render();}
  void rotateLayer(){if(selectedLayer<0||selectedLayer>=layers.size()){toast("اول یک لایه اضافه کن");return;}layers.get(selectedLayer).angle=(layers.get(selectedLayer).angle+15)%360;render();}
  void removeLayer(){if(selectedLayer<0||selectedLayer>=layers.size()){toast("لایه‌ای انتخاب نشده");return;}Layer l=layers.remove(selectedLayer);if(l.bitmap!=null&&!l.bitmap.isRecycled())l.bitmap.recycle();selectedLayer=layers.isEmpty()?-1:Math.min(selectedLayer,layers.size()-1);render();}
  void clearLayers(){for(Layer l:layers)if(l.bitmap!=null&&!l.bitmap.isRecycled())l.bitmap.recycle();layers.clear();selectedLayer=-1;}
  void addText(){
    EditText input=new EditText(this);input.setSingleLine(true);input.setHint("متن روی عکس");
    new AlertDialog.Builder(this).setTitle("افزودن نوشته").setView(input).setNegativeButton("لغو",null).setPositiveButton("افزودن",(d,w)->{String value=input.getText().toString().trim();if(!value.isEmpty()){Layer l=new Layer(value);l.textLayer=true;l.x=.5f;l.y=.5f;layers.add(l);selectedLayer=layers.size()-1;render();toast("متن اضافه شد؛ با کشیدن روی عکس جابه‌جایش کن");}}).show();
  }
  void reset(){if(original==null)return;clearLayers();strokes.clear();drawMode=false;mirrored=false;frameStyle=0;rotation=0;filter=0;brightness=0;contrast=1;saturation=1;warmth=0;vignette=0;overlayText="";brightBar.setProgress(100);contrastBar.setProgress(50);saturationBar.setProgress(100);warmthBar.setProgress(100);vignetteBar.setProgress(0);render();}
  void toggleOriginal(){if(original==null)return;showingOriginal=!showingOriginal;preview.setImageBitmap(showingOriginal?original:edited);}
  void saveImage(){
    if(edited==null){toast("ابتدا یک عکس انتخاب کن");return;}
    Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/jpeg");i.putExtra(Intent.EXTRA_TITLE,"PixelLab-"+System.currentTimeMillis()+".jpg");startActivityForResult(i,SAVE_IMAGE);
  }

  void showAiKeyDialog(){
    EditText input=new EditText(this);
    input.setSingleLine(true);
    input.setHint("Gemini API Key را فقط یک‌بار وارد کن");
    input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
    if(geminiApiKey!=null)input.setText(geminiApiKey);
    TextView note=text("کلید پس از ورود در فضای خصوصی برنامه روی همین گوشی ذخیره می‌شود تا هر بار نیاز به ورود نباشد. کلید داخل APK یا GitHub قرار نمی‌گیرد؛ برای نسخه عمومی، کلید اختصاصی سرور امن‌تر است.",12,muted,false);
    LinearLayout box=vertical();box.setPadding(dp(18),dp(8),dp(18),dp(4));box.addView(note);box.addView(input);
    new AlertDialog.Builder(this).setTitle("اتصال Gemini AI").setView(box)
      .setNegativeButton("لغو",null)
      .setPositiveButton("ذخیره روی گوشی",(d,w)->{
        String key=input.getText().toString().trim();
        if(key.length()<20){toast("کلید واردشده معتبر به نظر نمی‌رسد");return;}
        geminiApiKey=key;getSharedPreferences("pixel_lab_settings",MODE_PRIVATE).edit().putString("gemini_key",key).apply();if(geminiButton!=null)geminiButton.setText("Gemini آماده ✓");
        toast("Gemini آماده است؛ دیگر لازم نیست هر بار کلید را وارد کنی");
      }).setNeutralButton("پاک‌کردن کلید",(d,w)->{
        geminiApiKey=null;getSharedPreferences("pixel_lab_settings",MODE_PRIVATE).edit().remove("gemini_key").apply();if(geminiButton!=null)geminiButton.setText("اتصال Gemini");
        toast("کلید ذخیره‌شده پاک شد");
      }).show();
  }
  void analyzeWithAi(){
    if(original==null||edited==null){toast("ابتدا یک عکس انتخاب کن");return;}
    if(geminiApiKey==null||geminiApiKey.trim().isEmpty()){showAiKeyDialog();return;}
    final Bitmap source=edited;
    aiProgress=new ProgressDialog(this);aiProgress.setMessage("هوش مصنوعی در حال بررسی عکس است…");aiProgress.setCancelable(false);aiProgress.show();
    new Thread(()->{
      HttpURLConnection conn=null;
      try{
        int max=1280;float scale=Math.min(1f,Math.min((float)max/source.getWidth(),(float)max/source.getHeight()));
        Bitmap send=scale<1f?Bitmap.createScaledBitmap(source,Math.max(1,(int)(source.getWidth()*scale)),Math.max(1,(int)(source.getHeight()*scale)),true):source;
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        send.compress(Bitmap.CompressFormat.JPEG,82,bytes);
        if(send!=source)send.recycle();
        String encoded=Base64.encodeToString(bytes.toByteArray(),Base64.NO_WRAP);
        JSONObject imagePart=new JSONObject();imagePart.put("mimeType","image/jpeg");imagePart.put("data",encoded);
        JSONObject inline=new JSONObject();inline.put("inlineData",imagePart);
        JSONObject prompt=new JSONObject();prompt.put("text","این تصویر را به فارسی تحلیل کن. اشیای قابل مشاهده، حیوانات یا افراد (بدون حدس هویت)، رنگ‌های غالب، عناصر و ترکیب‌بندی را فهرست کن. اگر گونه جانوری را با اطمینان نمی‌دانی، عدم قطعیت را واضح بگو. چیزی را که در تصویر نیست اختراع نکن. پاسخ را با عنوان‌های کوتاه و خوانا ارائه کن.");
        JSONArray parts=new JSONArray();parts.put(prompt);parts.put(inline);
        JSONObject content=new JSONObject();content.put("parts",parts);
        JSONArray contents=new JSONArray();contents.put(content);
        JSONObject body=new JSONObject();body.put("contents",contents);
        JSONObject gen=new JSONObject();gen.put("temperature",0.2);gen.put("maxOutputTokens",700);body.put("generationConfig",gen);
        URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent");
        conn=(HttpURLConnection)url.openConnection();conn.setRequestMethod("POST");conn.setConnectTimeout(20000);conn.setReadTimeout(60000);conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        conn.setRequestProperty("x-goog-api-key",geminiApiKey);
        byte[] payload=body.toString().getBytes("UTF-8");conn.setFixedLengthStreamingMode(payload.length);
        OutputStream os=conn.getOutputStream();os.write(payload);os.flush();os.close();
        int status=conn.getResponseCode();
        InputStream responseStream=status>=200&&status<300?conn.getInputStream():conn.getErrorStream();
        ByteArrayOutputStream responseBytes=new ByteArrayOutputStream();
        if(responseStream!=null){byte[] buf=new byte[4096];int n;while((n=responseStream.read(buf))!=-1)responseBytes.write(buf,0,n);responseStream.close();}
        String response=new String(responseBytes.toByteArray(),"UTF-8");
        if(status<200||status>=300){
          String msg="خطای ارتباط با سرویس (HTTP "+status+")";
          try{JSONObject er=new JSONObject(response).optJSONObject("error");if(er!=null)msg=er.optString("message",msg);}catch(Exception ignored){}
          throw new IOException(msg);
        }
        JSONObject rootJson=new JSONObject(response);JSONArray candidates=rootJson.optJSONArray("candidates");
        if(candidates==null||candidates.length()==0)throw new IOException("پاسخی از هوش مصنوعی دریافت نشد");
        JSONObject c0=candidates.getJSONObject(0).optJSONObject("content");
        JSONArray outParts=c0==null?null:c0.optJSONArray("parts");
        StringBuilder answer=new StringBuilder();
        if(outParts!=null)for(int i=0;i<outParts.length();i++){String t=outParts.getJSONObject(i).optString("text","");if(!t.isEmpty()){if(answer.length()>0)answer.append("\n\n");answer.append(t);}}
        if(answer.length()==0)throw new IOException("متن قابل‌نمایشی در پاسخ نبود");
        final String result=answer.toString();
        runOnUiThread(()->{if(aiProgress!=null&&aiProgress.isShowing())aiProgress.dismiss();new AlertDialog.Builder(MainActivity.this).setTitle("نتیجه تحلیل هوشمند").setMessage(result).setPositiveButton("باشه",null).setNeutralButton("کپی نتیجه",(d,w)->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("Pixel Lab AI",result));toast("نتیجه کپی شد");}).show();});
      }catch(Exception e){
        final String err=e.getMessage()==null?"خطای ناشناخته":e.getMessage();
        runOnUiThread(()->{if(aiProgress!=null&&aiProgress.isShowing())aiProgress.dismiss();new AlertDialog.Builder(MainActivity.this).setTitle("تحلیل انجام نشد").setMessage(err+"\n\nاتصال اینترنت، اعتبار کلید و محدودیت درخواست API را بررسی کن.").setPositiveButton("باشه",null).show();});
      }finally{if(conn!=null)conn.disconnect();}
    }).start();
  }

  void runAiCommand(){
    if(original==null){toast("ابتدا یک عکس انتخاب کن");return;}String command=aiCommandInput.getText().toString().trim();if(command.isEmpty()){toast("دستور ویرایش را بنویس");return;}if(geminiApiKey==null||geminiApiKey.trim().isEmpty()){showAiKeyDialog();return;}
    aiProgress=new ProgressDialog(this);aiProgress.setMessage("در حال تبدیل دستور به ویرایش…");aiProgress.setCancelable(false);aiProgress.show();final String userCommand=command;
    new Thread(()->{HttpURLConnection conn=null;try{
      JSONObject prompt=new JSONObject();prompt.put("text","Convert this Persian request into ONLY JSON: {actions:[{type:string,value:string or number}]}. Supported types: filter (original,black-white,warm,cool,dramatic,bright), brightness (-100..100), contrast (50..200), saturation (0..200), warmth (-100..100), rotate (90|180|270), mirror (true|false), frame (none|white|black|gold|double), add_text (string), add_sticker (emoji). Include only supported actions. If unsupported, return empty actions and a short Persian message. Request: "+userCommand);
      JSONArray parts=new JSONArray();parts.put(prompt);JSONObject content=new JSONObject();content.put("parts",parts);JSONArray contents=new JSONArray();contents.put(content);JSONObject body=new JSONObject();body.put("contents",contents);JSONObject cfg=new JSONObject();cfg.put("temperature",0.1);cfg.put("maxOutputTokens",500);body.put("generationConfig",cfg);
      URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent");conn=(HttpURLConnection)url.openConnection();conn.setRequestMethod("POST");conn.setConnectTimeout(20000);conn.setReadTimeout(60000);conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json; charset=UTF-8");conn.setRequestProperty("x-goog-api-key",geminiApiKey);
      byte[] payload=body.toString().getBytes("UTF-8");conn.setFixedLengthStreamingMode(payload.length);OutputStream os=conn.getOutputStream();os.write(payload);os.flush();os.close();int status=conn.getResponseCode();InputStream stream=status>=200&&status<300?conn.getInputStream():conn.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();if(stream!=null){byte[] buf=new byte[4096];int n;while((n=stream.read(buf))!=-1)out.write(buf,0,n);stream.close();}String response=new String(out.toByteArray(),"UTF-8");if(status<200||status>=300)throw new IOException("خطای API (HTTP "+status+")");
      JSONArray candidates=new JSONObject(response).optJSONArray("candidates");if(candidates==null||candidates.length()==0)throw new IOException("پاسخ هوش مصنوعی خالی است");JSONArray outParts=candidates.getJSONObject(0).getJSONObject("content").optJSONArray("parts");String raw="";if(outParts!=null)for(int i=0;i<outParts.length();i++)raw+=outParts.getJSONObject(i).optString("text","");raw=raw.trim();if(raw.startsWith("```")){int first=raw.indexOf("\n");if(first>=0)raw=raw.substring(first+1);int last=raw.lastIndexOf("```");if(last>=0)raw=raw.substring(0,last);}JSONObject plan=new JSONObject(raw.trim());JSONArray actions=plan.optJSONArray("actions");String note=plan.optString("message","");final String info=note;
      runOnUiThread(()->{if(aiProgress!=null&&aiProgress.isShowing())aiProgress.dismiss();int done=0;if(actions!=null)for(int i=0;i<actions.length();i++){try{if(applyAiAction(actions.getJSONObject(i)))done++;}catch(Exception ignored){}}render();String msg=done>0?"انجام شد: "+done+" تغییر اعمال شد.":(info.isEmpty()?"دستور به عملیات پشتیبانی‌شده تبدیل نشد.":info);new AlertDialog.Builder(MainActivity.this).setTitle(done>0?"ویرایش هوشمند انجام شد":"نتیجه دستور").setMessage(msg+"\n\nابزارهای فعلی از فیلتر، تنظیم رنگ، چرخش، قرینه، قاب، متن و استیکر پشتیبانی می‌کنند.").setPositiveButton("باشه",null).show();});
    }catch(Exception e){final String msg=e.getMessage()==null?"خطای نامشخص":e.getMessage();runOnUiThread(()->{if(aiProgress!=null&&aiProgress.isShowing())aiProgress.dismiss();new AlertDialog.Builder(MainActivity.this).setTitle("اجرای دستور ناموفق بود").setMessage(msg).setPositiveButton("باشه",null).show();});}finally{if(conn!=null)conn.disconnect();}}).start();
  }
  boolean applyAiAction(JSONObject a){String type=a.optString("type","").toLowerCase(Locale.ROOT);String value=a.optString("value","");
    if(type.equals("filter")){String v=value.toLowerCase(Locale.ROOT);if(v.equals("original"))filter=0;else if(v.equals("black-white"))filter=1;else if(v.equals("warm"))filter=2;else if(v.equals("cool"))filter=3;else if(v.equals("dramatic"))filter=4;else if(v.equals("bright"))filter=5;else return false;return true;}
    if(type.equals("brightness")){brightness=Math.max(-100,Math.min(100,a.optInt("value",0)));brightBar.setProgress((int)brightness+100);return true;}if(type.equals("contrast")){int v=Math.max(50,Math.min(200,a.optInt("value",100)));contrast=v/100f;contrastBar.setProgress(v-50);return true;}
    if(type.equals("saturation")){int v=Math.max(0,Math.min(200,a.optInt("value",100)));saturation=v/100f;saturationBar.setProgress(v);return true;}if(type.equals("warmth")){warmth=Math.max(-100,Math.min(100,a.optInt("value",0)));warmthBar.setProgress((int)warmth+100);return true;}
    if(type.equals("rotate")){rotation=(rotation+a.optInt("value",90)+360)%360;return true;}if(type.equals("mirror")){mirrored=value.isEmpty()||value.equalsIgnoreCase("true")?!mirrored:value.equalsIgnoreCase("on");return true;}if(type.equals("frame")){String v=value.toLowerCase(Locale.ROOT);frameStyle=v.equals("white")?1:v.equals("black")?2:v.equals("gold")?3:v.equals("double")?4:0;return true;}
    if(type.equals("add_text")){if(value.trim().isEmpty())return false;Layer l=new Layer(value.trim());l.textLayer=true;layers.add(l);selectedLayer=layers.size()-1;return true;}if(type.equals("add_sticker")){if(value.trim().isEmpty())return false;Layer l=new Layer(value.trim());layers.add(l);selectedLayer=layers.size()-1;return true;}return false;
  }
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  @Override protected void onDestroy(){super.onDestroy();if(original!=null&&!original.isRecycled())original.recycle();if(edited!=null&&edited!=original&&!edited.isRecycled())edited.recycle();clearLayers();}
}