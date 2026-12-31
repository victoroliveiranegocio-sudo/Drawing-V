package com.victor.drawingv.core;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.View;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.*;
/** Desfoque atras do icone AMOLED Neon translucido (2.00,
 *  aprovado 2026-12-30 "Aprovado translucido, pode colocar
 *  no app"): a placa do icone e vidro preto com alfa parcial
 *  (~52%), entao atras dela tem de aparecer o FUNDO REAL DA
 *  PAGINA desfocado em gaussiano de 55% FIXO — nunca PNG
 *  fingido nem fundo generico.
 *
 *  Mecanismo (honesto): o blur real do sistema
 *  (GlassPopup31.setBackgroundBlurRadius) so existe ENTRE
 *  janelas; nao ha API publica de backdrop blur p/ uma view
 *  dentro da mesma janela, e uma janela por icone (dezenas
 *  por tela, rolando) travaria a rolagem e quebraria o
 *  recorte. Entao vale a reserva alinhada exata, no mesmo
 *  espirito da reserva das janelas (PopupBackdrop): o fundo
 *  final da pagina (o bitmap que o bgView esta mostrando:
 *  identidade, obra do Renascimento ou foto do usuario, ja
 *  com profundidade/nitidez) e desfocado UMA vez fora da UI
 *  (reducao + box blur deslizante 3 passadas, que aproxima
 *  o gaussiano; 55% fixo calibrado pela folha aprovada,
 *  sigma ~1,9% da largura da tela, ~20px no POCO) e fica em
 *  cache por pagina/tema/ajustes. Cada icone so RECORTA
 *  desse cache a regiao alinhada a posicao real dele na
 *  tela (CENTER_CROP + zoom + parallax do bgView entram na
 *  conta) e desenha atras da placa, recortado no squircle
 *  do icone, SEM borda desenhada. Rolar nao desfoca nada:
 *  e um drawBitmap por icone visivel, com o recorte andando
 *  junto (o fundo atras do vidro muda como mudaria no blur
 *  real). Trocar pagina/tema/fundo/profundidade/nitidez
 *  reprepara fora da UI (ultimo valor vence) e redesenha os
 *  icones visiveis; enquanto prepara, o vidro mostra o
 *  fundo real ainda sem o desfoque extra por um instante —
 *  nunca um fundo falso. Dentro de janela flutuante, o
 *  recorte ganha o veu da janela por cima (o interior dela
 *  e o fundo da pagina borrado pelo sistema + veu), igual
 *  ao que esta atras do icone la dentro.
 *
 *  Limite conhecido: o recorte e do fundo da PAGINA (o que
 *  foi pedido), nao de conteudo intermediario (capa da
 *  inicial composta, foto de capa do Perfil, miniatura):
 *  icone sobre esses conteudos mostra o fundo da pagina
 *  desfocado atras do vidro. A composta da inicial nao foi
 *  tocada (decisao dele na 1.97). So o POCO confirma
 *  fluidez/efeito. */
public final class IconBackdrop{
 private IconBackdrop(){}
 public static final int BLUR_PCT=55; // fixo, sem regulador
 // Sigma do gaussiano de 55% na folha aprovada: 26px numa
 // folha de 1376 de largura = ~1,9% da largura da tela.
 static final float SIGMA_WIDTH_FRACTION=0.019f;
 // Placa do icone aprovado: margem 4,5% e canto 22,5% do
 // tamanho (mesma mascara do gerador); o recorte segue ela.
 static final float PLATE_INSET=0.045f,PLATE_RADIUS=0.225f;
 private static final int CACHE_MAX=8;
 private static final long CACHE_MAX_BYTES=8L*1024*1024;

 private static WeakReference<ImageView> bgRef;
 private static volatile int bgColor=0xFF000000;
 private static volatile int veilTint=0;
 private static volatile String currentKey="";
 private static volatile Entry current;
 private static final LinkedHashMap<String,Entry> CACHE=
  new LinkedHashMap<String,Entry>(16,0.75f,true);
 private static long cacheBytes=0;
 private static final Set<View> hosts=
  Collections.newSetFromMap(new WeakHashMap<View,Boolean>());
 // Ultimo sync p/ repreparar (previa da Loja, cache podado).
 private static ImageView lastBg;private static Theme lastTheme;
 private static String lastStamp="";private static boolean lastIdentity=true;
 // Render fora da UI, ultimo valor vence (como Depth 1.91).
 private static String pendingKey="";private static Bitmap pendingSrc;
 private static float pendingSigmaSrc;private static int pendingBgColor;
 private static boolean rendering=false;

 static final class Entry{
  final Bitmap blur;final float scale; // blur / fonte
  final int srcW,srcH,bgColor;
  Entry(Bitmap b,float s,int w,int h,int bg){
   blur=b;scale=s;srcW=w;srcH=h;bgColor=bg;}}
 static{ActionNet.registerCache("icon-backdrop",level->{
  synchronized(CACHE){CACHE.clear();cacheBytes=0;}
  current=null;currentKey="";});}

 /** MainActivity avisa a cada fundo aplicado (pagina, tema,
  *  fundo, profundidade, nitidez, previa de regulador). So
  *  reprepara se a chave mudou; o resto e um equals. */
 public static void sync(ImageView bg,Theme t,
   String stamp,boolean identity){
  // Sem o pacote translucido ativo nao ha custo nenhum:
  // so registra o fundo p/ a previa da Loja preparar.
  syncInternal(bg,t,stamp,identity,IconPack.neon(t));}
 static synchronized void syncInternal(ImageView bg,Theme t,
   String stamp,boolean identity,boolean render){
  if(bg==null||t==null)return;
  bgRef=new WeakReference<>(bg);
  lastBg=bg;lastTheme=t;lastStamp=stamp==null?"":stamp;
  lastIdentity=identity;
  bgColor=t.bg();
  // 2.06: veu do tema ativo pelo caminho unico (corrige o
  // fosco, que caia no veu claro/escuro comum).
  veilTint=PopupBackdrop.tintFor(t);
  Bitmap src=null;
  Drawable d=bg.getDrawable();
  if(d instanceof BitmapDrawable)
   src=((BitmapDrawable)d).getBitmap();
  if(src!=null&&src.isRecycled())src=null;
  int bw=Math.max(1,bg.getWidth()),bh=Math.max(1,bg.getHeight());
  String key=lastStamp+"|"+t.depth+"|"+t.bgSharpness+"|"
   +(t.dark?"d":"l")+(t.renaissance?"r":"")
   +(identity?"i":"u")+"|"+bw+"x"+bh+"|"
   +(src==null?"neutro":System.identityHashCode(src)
     +"@"+src.getWidth()+"x"+src.getHeight());
  if(!render)return;
  if(key.equals(currentKey)&&current!=null)return;
  synchronized(CACHE){
   Entry hit=CACHE.get(key);
   if(hit!=null&&!hit.blur.isRecycled()){
    current=hit;currentKey=key;invalidateHosts();return;}}
  // Sigma de 55% na tela; fundo ja desfocado pela nitidez
  // (profundidade 0, foto do usuario) soma em quadratura,
  // como dois gaussianos em serie.
  float sigmaScreen=Math.max(6f,bw*SIGMA_WIDTH_FRACTION);
  if(t.depth<=0&&!identity){
   float disp=BackgroundBlur.radius(t.bgSharpness)*0.5f;
   sigmaScreen=(float)Math.sqrt(
    sigmaScreen*sigmaScreen+disp*disp);}
  float sigmaSrc=sigmaScreen;
  if(src!=null){
   float crop=Math.max((float)bw/src.getWidth(),
    (float)bh/src.getHeight());
   float zoom=Math.max(0.1f,bg.getScaleX());
   sigmaSrc=sigmaScreen/Math.max(0.01f,crop*zoom);}
  synchronized(IconBackdrop.class){
   pendingKey=key;pendingSrc=src;
   pendingSigmaSrc=sigmaSrc;pendingBgColor=bgColor;
   if(rendering)return;
   rendering=true;}
  ActionNet.interactive(null,IconBackdrop::renderLoop);
 }
 /** Previa da Loja / primeiro uso: garante o cache do fundo
  *  atual preparado fora da UI, sem esperar trocar pagina. */
 public static void prepare(){
  ImageView bg=lastBg;Theme t=lastTheme;
  if(bg!=null&&t!=null)
   syncInternal(bg,t,lastStamp,lastIdentity,true);}
 private static void renderLoop(){
  while(true){
   final String key;final Bitmap src;
   final float sigmaSrc;final int bg;
   synchronized(IconBackdrop.class){
    key=pendingKey;src=pendingSrc;
    sigmaSrc=pendingSigmaSrc;bg=pendingBgColor;}
   Entry out=null;
   try{out=render(src,sigmaSrc,bg);}catch(Throwable ignored){}
   if(out!=null){
    putCache(key,out);
    final Entry done=out;
    ActionNet.ui(null,()->{
     // So vira o atual se ninguem pediu um fundo mais novo
     // no meio (troca de pagina/tema durante o render).
     synchronized(IconBackdrop.class){
      if(!key.equals(pendingKey))return;}
     current=done;currentKey=key;invalidateHosts();});}
   synchronized(IconBackdrop.class){
    if(key.equals(pendingKey)){rendering=false;return;}}
  }
 }
 static Entry render(Bitmap src,float sigmaSrc,int bg){
  if(src==null||src.isRecycled()){
   // Fundo neutro do tema ativo (pagina ainda preparando):
   // desfocado ele e ele mesmo — cor real, nao generica.
   Bitmap one=Bitmap.createBitmap(2,2,Bitmap.Config.ARGB_8888);
   one.eraseColor(bg);
   return new Entry(one,1f,2,2,bg);}
  int sw=src.getWidth(),sh=src.getHeight();
  // Reduz antes de desfocar: sigma pequeno na copia, custo
  // baixo e teto de memoria; ampliar o recorte com filtro
  // completa a suavidade (o fundo ja e o plano distante).
  float f=Math.max(0.06f,Math.min(1f,6f/Math.max(1f,sigmaSrc)));
  int tw=Math.max(24,Math.round(sw*f));
  int th=Math.max(24,Math.round(sh*f));
  if(tw>480){float g=480f/tw;tw=480;th=Math.max(24,Math.round(th*g));}
  f=(float)tw/sw;
  Bitmap small=Bitmap.createScaledBitmap(src,tw,th,true);
  if(small==src)small=src.copy(Bitmap.Config.ARGB_8888,true);
  int r=Math.max(1,Math.round(sigmaSrc*f));
  Bitmap blurred=PopupBackdrop.boxBlur(small,r); // recicla small
  if(blurred==null)return null;
  return new Entry(blurred,f,sw,sh,bg);
 }
 static void putCache(String key,Entry e){
  synchronized(CACHE){
   Entry old=CACHE.put(key,e);
   if(old!=null&&old!=e)cacheBytes-=old.blur.getByteCount();
   if(old!=e)cacheBytes+=e.blur.getByteCount();
   Iterator<Map.Entry<String,Entry>> it=CACHE.entrySet().iterator();
   while((cacheBytes>CACHE_MAX_BYTES||CACHE.size()>CACHE_MAX)
     &&it.hasNext()){
    Map.Entry<String,Entry> en=it.next();
    if(en.getKey().equals(key))continue;
    cacheBytes-=en.getValue().blur.getByteCount();it.remove();}}}
 static void invalidateHosts(){
  List<View> vs;
  synchronized(hosts){vs=new ArrayList<>(hosts);}
  for(View v:vs)if(v.isShown())ActionNet.invalidate(v);}

 /** Desenha atras da placa: recorte alinhado do fundo da
  *  pagina desfocado 55%, no squircle do icone, sem borda.
  *  Custo por quadro: um drawBitmap (rolagem nao desfoca). */
 public static void draw(Canvas c,Rect bounds,Drawable self){
  int w=bounds.width(),h=bounds.height();
  if(w<=0||h<=0)return;
  View host=null;
  Drawable.Callback cb=self==null?null:self.getCallback();
  if(cb instanceof View){
   host=(View)cb;
   synchronized(hosts){hosts.add(host);}}
  float inset=Math.min(w,h)*PLATE_INSET;
  RectF plate=new RectF(bounds.left+inset,bounds.top+inset,
   bounds.right-inset,bounds.bottom-inset);
  float radius=Math.min(w,h)*PLATE_RADIUS;
  int save=c.save();
  Path clip=new Path();
  clip.addRoundRect(plate,radius,radius,Path.Direction.CW);
  c.clipPath(clip);
  Entry e=current;
  ImageView bg=bgRef==null?null:bgRef.get();
  boolean drawn=false;
  if(e!=null&&bg!=null&&host!=null&&bg.getWidth()>0
    &&!e.blur.isRecycled()){
   try{drawn=drawAligned(c,bounds,host,bg,e);}
   catch(Throwable ignored){drawn=false;}}
  if(!drawn){
   // Ainda preparando / sem posicao: neutro real do tema
   // ativo atras do vidro por um instante (nunca generico
   // de outra pagina); o render avisa e redesenha.
   Paint p=new Paint();
   p.setColor(e!=null?e.bgColor:bgColor);
   c.drawRect(plate,p);
   prepare();}
  // Dentro de janela flutuante o fundo atras do icone e o
  // interior dela: fundo da pagina borrado + veu leve.
  if(host!=null&&bg!=null&&host.getRootView()!=bg.getRootView()
    &&veilTint!=0){
   Paint v=new Paint();v.setColor(veilTint);
   c.drawRect(plate,v);}
  c.restoreToCount(save);
 }
 static boolean drawAligned(Canvas c,Rect bounds,View host,
   ImageView bg,Entry e){
  int[] hl=new int[2],bl=new int[2];
  host.getLocationOnScreen(hl);bg.getLocationOnScreen(bl);
  // Escala acumulada do hospedeiro (transicao de pagina).
  float hsx=1f,hsy=1f;View v=host;
  while(v!=null){hsx*=v.getScaleX();hsy*=v.getScaleY();
   android.view.ViewParent p=v.getParent();
   v=p instanceof View?(View)p:null;}
  float bgSx=Math.max(0.1f,bg.getScaleX());
  float bgSy=Math.max(0.1f,bg.getScaleY());
  int bw=bg.getWidth(),bh=bg.getHeight();
  float crop=Math.max((float)bw/e.srcW,(float)bh/e.srcH);
  float offX=(bw-e.srcW*crop)/2f,offY=(bh-e.srcH*crop)/2f;
  // Icone na tela -> local do bgView (zoom/parallax ja
  // estao na posicao dele) -> bitmap fonte -> cache borrado.
  float x0=hl[0]+bounds.left*hsx,x1=hl[0]+bounds.right*hsx;
  float y0=hl[1]+bounds.top*hsy,y1=hl[1]+bounds.bottom*hsy;
  float sx0=((x0-bl[0])/bgSx-offX)/crop*e.scale;
  float sx1=((x1-bl[0])/bgSx-offX)/crop*e.scale;
  float sy0=((y0-bl[1])/bgSy-offY)/crop*e.scale;
  float sy1=((y1-bl[1])/bgSy-offY)/crop*e.scale;
  // Recorte fora do bitmap: encolhe destino na mesma
  // proporcao, sem esticar forma nem inventar fundo.
  RectF dst=new RectF(bounds);
  float iw=e.blur.getWidth(),ih=e.blur.getHeight();
  float spanX=sx1-sx0,spanY=sy1-sy0;
  float dstW=dst.width(),dstH=dst.height();
  if(sx1<=0||sy1<=0||sx0>=iw||sy0>=ih
    ||spanX<=0||spanY<=0)return false;
  if(sx0<0){dst.left+=(0-sx0)/spanX*dstW;sx0=0;}
  if(sy0<0){dst.top+=(0-sy0)/spanY*dstH;sy0=0;}
  if(sx1>iw){dst.right-=(sx1-iw)/spanX*dstW;sx1=iw;}
  if(sy1>ih){dst.bottom-=(sy1-ih)/spanY*dstH;sy1=ih;}
  if(dst.width()<=0||dst.height()<=0)return false;
  Paint p=new Paint(Paint.FILTER_BITMAP_FLAG);
  Matrix m=new Matrix();
  m.setRectToRect(new RectF(sx0,sy0,sx1,sy1),dst,
   Matrix.ScaleToFit.FILL);
  c.drawBitmap(e.blur,m,p);
  return true;
 }
}
