package com.victor.drawingv.core;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;
/** Janela popup unica do DRAWING V: vidro fosco elegante
 *  desfocando o que ha atras (core/PopupBackdrop + blur do sistema
 *  no Android 12+), opcoes em grade 3 colunas x 3 linhas visiveis
 *  rolando para as proximas. TODA janela do app passa por aqui via
 *  Motion.showDialog/showProgress — atuais e futuras. Dentro dela
 *  NAO ha tiles (1.66, pedido dele): botoes, opcoes e campos sao
 *  so texto, com sombra difusa de 50% abaixo p/ leitura. */
public final class GlassPopup{
 public static final int POPUP_GRID_COLS=3;
 public static final int POPUP_GRID_ROWS=3;
 public static final int POPUP_BLUR_RADIUS=140; // raio no padrao 70%
 public static final int POPUP_SHADOW_ALPHA=0x80; // sombra desfocada 50% (1.75)
 // 1.60: janela abraca o conteudo e cabe na tela — largura por
 // tipo (opcoes mais largas, campo/mensagem mais estreitos),
 // altura do conteudo (nunca quadrado vazio) com teto da tela.
 public static final int POPUP_OPTIONS_MAX_DP=640;
 public static final int POPUP_FORM_MAX_DP=560;
 public static final int POPUP_MAX_HEIGHT_PCT=88;
 private GlassPopup(){}
 public static void apply(Dialog d,Theme t){
  if(d==null||d.getWindow()==null)return;
  Context c=d.getContext();
  DisplayMetrics dm=c.getResources().getDisplayMetrics();
  float dens=dm.density;
  boolean hasOptions=findList(d.getWindow().getDecorView())!=null;
  int side=Math.min(dm.widthPixels*(hasOptions?94:88)/100,
   Math.round((hasOptions?POPUP_OPTIONS_MAX_DP:POPUP_FORM_MAX_DP)*dens));
  side=Math.max(Math.round(280*dens),side);
  Window w=d.getWindow();
  WindowManager.LayoutParams a=w.getAttributes();
  a.gravity=Gravity.CENTER;a.dimAmount=0f;
  // Teclado aberto encolhe a janela em vez de empurrar/cortar.
  a.softInputMode=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
  a.flags&=~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
  w.setBackgroundDrawable(glass(t,64));
  if(Build.VERSION.SDK_INT>=31)GlassPopup31.apply(w,
   Math.round(200f*Theme.clampPopupBlur(t.popupBlur)/100f));
  View decor=w.getDecorView();
  decor.setBackgroundColor(Color.TRANSPARENT);
  decor.setClipToOutline(true);decor.setElevation(24f*dens);
  // 1.75: sombra desfocada com 50% de opacidade atras da janela.
  if(Build.VERSION.SDK_INT>=28){
   decor.setOutlineAmbientShadowColor(POPUP_SHADOW_ALPHA<<24);
   decor.setOutlineSpotShadowColor(POPUP_SHADOW_ALPHA<<24);}
  decor.setOutlineProvider(new ViewOutlineProvider(){
   public void getOutline(View v,Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),64f);}});
  // A lista de opcoes so existe depois do show (o AlertDialog monta o
  // conteudo ao mostrar). Antes a tag era marcada ja na passada
  // pre-show, a transformacao nao achava lista nenhuma e a passada
  // pos-show desistia pela tag: a grade 3x3 nunca aparecia. Agora a
  // tag so entra quando a grade foi montada de verdade.
  boolean grid=Boolean.TRUE.equals(decor.getTag(0x64767731));
  if(d.isShowing()&&!grid){
   grid=transformList(d,decor,t,side);
   if(grid)decor.setTag(0x64767731,Boolean.TRUE);
  }else if(!d.isShowing()){
   // garante a passada pos-show mesmo se quem chamou so aplicou antes
   decor.post(()->{if(d.isShowing())apply(d,t);});
  }
  // Altura SEMPRE do conteudo: grade com poucas opcoes nao vira
  // quadrado vazio, campo/mensagem abracam o que tem. O teto de
  // altura entra no pos-layout (refit), p/ nunca passar da tela.
  a.width=side;
  a.height=WindowManager.LayoutParams.WRAP_CONTENT;
  w.setAttributes(a);
  final int fside=side;
  if(d.isShowing())decor.post(()->refit(d,t,fside));
  style(decor,t);
  // Desfoque proprio por cima do estilo (style zera fundos): captura
  // desfocada do fundo real + veu do tema, sem depender do blur entre
  // janelas do sistema, que pode estar desligado no aparelho e deixar
  // a janela transparente sobre a imagem nitida (leitura prejudicada).
  // Sem captura possivel, vidro quase opaco do tema: nunca transparente
  // sobre fundo nitido.
  int bh=decor.getHeight()>1?decor.getHeight():side*3/5;
  if(!PopupBackdrop.apply(d,t,side,bh))decor.setBackground(glass(t,64));
  if(d instanceof AlertDialog){
   AlertDialog ad=(AlertDialog)d;
   for(int which:new int[]{DialogInterface.BUTTON_POSITIVE,
     DialogInterface.BUTTON_NEGATIVE,DialogInterface.BUTTON_NEUTRAL}){
    Button b=ad.getButton(which);
    if(b!=null)styleActionButton(b,t,
     which==DialogInterface.BUTTON_POSITIVE,dm.density);
   }
  }
 }
 /** Pos-layout: teto de altura da tela e fundo desfocado no
  *  tamanho real medido (sem vazio, sem corte). Idempotente. */
 static void refit(Dialog d,Theme t,int side){
  try{
   if(d==null||!d.isShowing()||d.getWindow()==null)return;
   View decor=d.getWindow().getDecorView();
   DisplayMetrics dm=decor.getResources().getDisplayMetrics();
   int cap=dm.heightPixels*POPUP_MAX_HEIGHT_PCT/100;
   WindowManager.LayoutParams a=d.getWindow().getAttributes();
   if(decor.getHeight()>cap&&a.height!=cap){
    a.height=cap;d.getWindow().setAttributes(a);
    decor.post(()->refit(d,t,side));return;}
   if(decor.getHeight()>1)
    PopupBackdrop.apply(d,t,side,decor.getHeight());
  }catch(Exception ignored){}}
 /** Botoes de acao da janela (1.70): sem tile/pilula — principal
  *  em cor dos botoes + negrito + sombra difusa 50%, secundarios
  *  discretos, altura de toque confortavel e respiro. */
 static void styleActionButton(Button b,Theme t,boolean primary,float dens){
  // Sem tile: so o texto sobre o vidro fosco, sombra difusa 50%.
  b.setAllCaps(false);
  b.setMinHeight(Math.round(48*dens));
  b.setPadding(Math.round(20*dens),Math.round(10*dens),
   Math.round(20*dens),Math.round(10*dens));
  b.setBackgroundColor(Color.TRANSPARENT);
  // Principal na cor dos botoes + negrito, sem tile (1.70).
  b.setTextColor(primary?t.buttonColor(0):t.sub());
  b.setTypeface(t.typeface(primary));
  if(primary)b.setShadowLayer(14f,0f,4f,ButtonColors.withAlpha(
   t.buttonColor(0),Ui.TEXT_SHADOW_ALPHA));
  else Ui.readableShadow(b,t);
  ViewGroup.LayoutParams lp=b.getLayoutParams();
  if(lp instanceof ViewGroup.MarginLayoutParams){
   ViewGroup.MarginLayoutParams m=(ViewGroup.MarginLayoutParams)lp;
   int mg=Math.round(6*dens);
   m.setMargins(mg,mg,mg,mg);b.setLayoutParams(m);}}
 static GradientDrawable glass(Theme t,int radius){
  // Reserva sem captura: quase opaco na cor do tema, para o texto
  // nunca ficar sobre fundo nitido. Sem borda/contorno.
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
   new int[]{t.dark?0xF217191C:0xF7FFFFFF,t.dark?0xED050607:0xF2E3EEF8});
  g.setCornerRadius(radius);return g;
 }
 /** Opcoes do dialogo viram grade 3x3 (3 colunas, 3 linhas visiveis,
  *  rolando para as proximas), mantendo o clique original. */
 static boolean transformList(Dialog d,View root,Theme t,int side){
  ListView list=findList(root);
  if(list==null||list.getParent()==null||list.getAdapter()==null
   ||list.getAdapter().getCount()==0)return false;
  ListAdapter adapter=list.getAdapter();
  final AdapterView.OnItemClickListener listener=list.getOnItemClickListener();
  final String[] items=new String[adapter.getCount()];
  for(int i=0;i<items.length;i++){
   Object o=adapter.getItem(i);items[i]=o==null?"":o.toString();}
  Context c=root.getContext();
  final int cellH=Math.max(104,Math.min(150,side/6)),spacing=14,pad=20;
  GridView grid=new GridView(c);
  grid.setNumColumns(POPUP_GRID_COLS);
  grid.setHorizontalSpacing(spacing);grid.setVerticalSpacing(spacing);
  grid.setPadding(pad,pad,pad,pad);grid.setClipToPadding(false);
  grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
  grid.setAdapter(new BaseAdapter(){
   public int getCount(){return items.length;}
   public Object getItem(int i){return items[i];}
   public long getItemId(int i){return i;}
   public View getView(int i,View convert,ViewGroup parent){
    TextView tv;
    if(convert instanceof TextView)tv=(TextView)convert;
    else{tv=new TextView(c);tv.setTag("glassPopupCell");
     tv.setGravity(Gravity.CENTER);tv.setPadding(14,10,14,10);
     tv.setMaxLines(3);tv.setEllipsize(TextUtils.TruncateAt.END);
     tv.setTextSize(t.scaledText(15));tv.setTextColor(t.text());
     tv.setTypeface(t.typeface(true));
     tv.setBackgroundColor(Color.TRANSPARENT); // sem tile, so texto
     Ui.readableShadow(tv,t);}
    tv.setMinHeight(cellH);tv.setText(items[i]);return tv;
   }});
  grid.setOnItemClickListener((parent,view,pos,id)->{
   if(listener!=null)listener.onItemClick(parent,view,pos,id);
   if(d.isShowing())d.dismiss();
  });
  ViewGroup parent=(ViewGroup)list.getParent();
  int index=parent.indexOfChild(list);
  ViewGroup.LayoutParams lp=list.getLayoutParams();
  if(lp==null)lp=new ViewGroup.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
  int rows=Math.min(POPUP_GRID_ROWS,
   Math.max(1,(items.length+POPUP_GRID_COLS-1)/POPUP_GRID_COLS));
  lp.width=ViewGroup.LayoutParams.MATCH_PARENT;
  lp.height=rows*cellH+(rows-1)*spacing+pad*2; // 3 linhas visiveis
  parent.removeView(list);
  parent.addView(grid,index,lp);
  return true;
 }
 static ListView findList(View v){
  if(v instanceof ListView&&!(v instanceof GridView))return (ListView)v;
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++){
    ListView found=findList(g.getChildAt(i));
    if(found!=null)return found;
   }
  }
  return null;
 }
 /** Conteudo transparente sobre o vidro; textos na cor do modo,
  *  legiveis sobre o fundo desfocado. */
 static void style(View v,Theme t){
  if("glassPopupCell".equals(v.getTag())){
   v.setBackgroundColor(Color.TRANSPARENT);
   if(v instanceof TextView)Ui.readableShadow((TextView)v,t);
   return;}
  if(v instanceof EditText){
   EditText e=(EditText)v;e.setTextColor(t.text());
   e.setHintTextColor(t.sub());
   e.setBackgroundColor(Color.TRANSPARENT); // campo sem tile
   Ui.readableShadow(e,t);
   e.setMinHeight(132);e.setPadding(28,20,28,20);return;
  }
  if(v instanceof ProgressBar){
   ((ProgressBar)v).setProgressTintList(
    android.content.res.ColorStateList.valueOf(t.buttonColor(0)));
   v.setBackgroundColor(Color.TRANSPARENT);
   return;
  }
  if(v instanceof Button){
   Button b=(Button)v;
   b.setTag(Ui.PILL_POPUP_TAG,Boolean.TRUE);
   boolean selected=!Boolean.FALSE.equals(
    b.getTag(Ui.PILL_SELECTED_TAG));
   // Reaplica pela fonte unica: texto sem tile, selecionado em cor.
   Ui.restylePill(b,t,0,selected);
   return;
  }
  if(v instanceof TextView){
   TextView tv=(TextView)v;
   tv.setTextColor(tv.getId()==android.R.id.message?t.sub():t.text());
   tv.setBackgroundColor(Color.TRANSPARENT);
   Ui.readableShadow(tv,t);
   if(tv.getId()==android.R.id.title){
    tv.setTypeface(t.typeface(true));tv.setTextSize(t.scaledText(19));}
   else if(tv.getId()==android.R.id.message){
    tv.setTextSize(t.scaledText(15));tv.setLineSpacing(0,1.15f);}
   return;
  }
  if(v instanceof ViewGroup){
   v.setBackgroundColor(Color.TRANSPARENT);
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++)style(g.getChildAt(i),t);
  }
 }
}
