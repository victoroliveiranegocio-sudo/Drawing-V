package com.victor.drawingv.core;
import android.content.Context;import android.graphics.*;
import android.os.Build;import android.view.*;
import android.widget.*;
import java.io.*;import java.lang.ref.WeakReference;
import java.util.*;
/** Profundidade de campo (1.90, aprovado 2026-12-28): tres
 *  planos de foto valendo TOTAL onde ha fundo/card/janela.
 *  1) Fundo distante: a imagem de fundo (identidade claro/
 *     escuro ou foto propria) levemente fora de foco + vinheta
 *     suave nas bordas, PRE-CALCULADA uma vez por troca de
 *     fundo/tema/regulador (bitmap em cache, fora da UI) —
 *     nenhum custo por quadro; o conteudo continua nitido.
 *  2) Meio: cards/pastas/pranchetas/livros/sites/miniaturas
 *     com sombra macia de elevacao coerente (flutuando sobre
 *     o fundo), sem tile/caixa nova onde nao existe.
 *  3) Primeiro: janela flutuante (blur real dentro mantido,
 *     1.85/1.86) com sombra mais presente e borda luminosa
 *     fina de proximidade, sem veu na tela inteira nem espora
 *     (a borda nasce dentro do mesmo canto 36dp).
 *  Parallax leve ao rolar: o fundo anda mais devagar que o
 *  conteudo nas paginas rolaveis (Ui.scroll), sutil e com
 *  teto na margem do zoom; rolagem/retorno intactos.
 *  Regulador em Temas (chave "depth", 0-100, padrao 55):
 *  0 = visual anterior EXATO (fundo pelo caminho antigo,
 *  elevacao 0, janela como na 1.89, sem parallax). */
public final class Depth{
 public static final String KEY="depth";
 public static final int DEFAULT=55;
 private Depth(){}
 public static int clamp(int v){return Math.max(0,Math.min(100,v));}
 public static int value(Store st){
  return st==null?DEFAULT:clamp(st.i(KEY,DEFAULT));}
 static float strength(int depth){return clamp(depth)/100f;}

 // ---------- plano distante: fundo pre-calculado ----------
 private static Bitmap cachedSrc,cachedOut;
 private static String cachedKey="",wantedKey="";
 // 1.98: fundos PREPARADOS (bitmap final do plano distante,
 // ja dimensionado) por pagina/tema/ajustes. Causa do fundo
 // Renascimento atrasado em todo o app: cache de so 3 obras
 // cheias (12 paginas = despejo e re-decode a cada troca),
 // decode assincrono na fila IO atras das miniaturas e um
 // SEGUNDO salto assincrono aqui (render do plano distante
 // com cache de 1 entrada) — a pagina aparecia com o fundo
 // anterior/neutro e a obra surgia depois. Agora o final de
 // cada pagina fica pronto em cache (memoria, teto em bytes)
 // + disco, pre-carregado fora da UI; apresentar a pagina
 // aplica o fundo certo no mesmo quadro, sem decode nem
 // render no caminho. Profundidade/parallax/blur intactos:
 // o bitmap preparado e exatamente o render de sempre.
 static final long PREPARED_MAX_BYTES=28L*1024*1024;
 private static final LinkedHashMap<String,Bitmap> PREPARED=
  new LinkedHashMap<String,Bitmap>(16,0.75f,true);
 private static long preparedBytes=0;
 // 1.91: previa de regulador em tempo real — ultimo valor vence.
 // Antes: faixa de 5 em 5 + fila IO compartilhada com decodes,
 // render velho rodando ate o fim e o novo esperando atras: a
 // barra nao atuava em tempo real nem em sincronia com o dedo
 // (relato dele 2026-12-28). Agora valor EXATO, lane interativa,
 // coalescencia pelo mais recente (o intermediario nem renderiza)
 // e base reduzida em cache p/ cada render ser pequeno.
 private static Bitmap baseSrc,baseBmp;private static float baseFactor=1f;
 private static String pendingKey="";
 private static Bitmap pendingSrc;
 private static int pendingSharp,pendingDepth;
 private static boolean pendingDark,pendingFosco,rendering=false;
 private static WeakReference<ImageView> bgRef;
 private static int parallaxDepth=DEFAULT;
 static{ActionNet.registerCache("depth-bg",level->{
  cachedOut=null;cachedKey="";
  synchronized(PREPARED){PREPARED.clear();preparedBytes=0;}});}
 /** Chave do fundo preparado: pagina/tema (stamp do
  *  MainActivity) + nitidez efetiva + profundidade + modo. */
 public static String preparedKey(String stamp,Theme t,
   boolean identity){
  int sharp=t.depth<=0?(identity?100:t.bgSharpness)
   :effectiveSharpness(t,identity);
  return stamp+"|"+sharp+"|"+clamp(t.depth)
   +"|"+(t.dark?"d":"l");}
 public static Bitmap prepared(String stamp,Theme t,
   boolean identity){
  if(stamp==null)return null;
  synchronized(PREPARED){
   Bitmap b=PREPARED.get(preparedKey(stamp,t,identity));
   return b!=null&&!b.isRecycled()?b:null;}}
 public static void putPrepared(String stamp,Theme t,
   boolean identity,Bitmap bmp){
  if(stamp==null||bmp==null||bmp.isRecycled())return;
  putPreparedKey(preparedKey(stamp,t,identity),bmp);}
 static void putPreparedKey(String key,Bitmap bmp){
  if(key==null||bmp==null||bmp.isRecycled())return;
  synchronized(PREPARED){
   Bitmap old=PREPARED.put(key,bmp);
   if(old!=null&&old!=bmp)
    preparedBytes-=old.getByteCount();
   if(old!=bmp)preparedBytes+=bmp.getByteCount();
   // Teto em bytes: despeja o menos recente (nunca o que
   // acabou de entrar). No padrao (55%) as 12 obras do
   // Renascimento preparadas somam ~11MB e cabem todas.
   Iterator<Map.Entry<String,Bitmap>> it=
    PREPARED.entrySet().iterator();
   while(preparedBytes>PREPARED_MAX_BYTES&&it.hasNext()){
    Map.Entry<String,Bitmap> e=it.next();
    if(e.getKey().equals(key))continue;
    preparedBytes-=e.getValue().getByteCount();it.remove();}}}
 /** Prepara o final fora da UI (chamador em lane de fundo):
  *  profundidade>0 = render distante de sempre; 0 = a fonte
  *  exata (visual anterior, sem reduzir). Guarda e devolve. */
 public static Bitmap prepareSync(String stamp,Bitmap src,
   Theme t,boolean identity){
  if(src==null)return null;
  Bitmap hit=prepared(stamp,t,identity);
  if(hit!=null)return hit;
  Bitmap out;
  if(t.depth<=0)out=src;
  else{
   int sharp=effectiveSharpness(t,identity);
   synchronized(Depth.class){
    out=render(baseFor(src),sharp,clamp(t.depth),t.dark,t.fosco);}}
  if(out!=null)putPrepared(stamp,t,identity,out);
  return out;}
 /** Aplica o fundo preparado no mesmo quadro (sem decode,
  *  sem render): true se estava pronto. Parallax/zoom os
  *  mesmos do caminho de sempre. */
 public static boolean applyPrepared(ImageView view,
   String stamp,Theme t,boolean identity){
  if(view==null||stamp==null)return false;
  Bitmap bmp=prepared(stamp,t,identity);
  if(bmp==null)return false;
  bgRef=new WeakReference<>(view);
  parallaxDepth=clamp(t.depth);
  wantedKey=preparedKey(stamp,t,identity);
  view.setBackgroundColor(t.bg());
  if(t.depth<=0){
   view.setTranslationY(0f);
   BackgroundBlur.apply(view,bmp,identity?100:t.bgSharpness);
   return true;}
  view.setAlpha(1f);
  float zoom=1.14f*(1f+0.07f*strength(t.depth));
  view.setScaleX(zoom);view.setScaleY(zoom);
  BackgroundBlur.clearEffect(view);
  view.setImageBitmap(bmp);
  return true;}
 // Cache persistente do preparado (so profundidade>0: o
 // bitmap distante dimensionado; 0% e a obra cheia exata e
 // nao vai p/ disco). Primeira abertura prepara e grava;
 // as seguintes pre-carregam do disco, sem re-decodificar
 // a obra cheia nem re-renderizar pagina por pagina.
 static File diskFile(Context c,String stamp,Theme t,
   boolean identity){
  try{
   String key=preparedKey(stamp,t,identity);
   byte[] hash=java.security.MessageDigest
    .getInstance("SHA-256").digest(key.getBytes("UTF-8"));
   StringBuilder hex=new StringBuilder();
   for(byte b:hash)hex.append(String.format("%02x",b));
   File dir=new File(c.getApplicationContext().getFilesDir(),
    "bg-prepared");dir.mkdirs();
   return new File(dir,hex+".img");
  }catch(Exception e){return null;}}
 public static Bitmap loadDisk(Context c,String stamp,
   Theme t,boolean identity){
  if(c==null||t.depth<=0)return null;
  Bitmap hit=prepared(stamp,t,identity);
  if(hit!=null)return hit;
  File f=diskFile(c,stamp,t,identity);
  if(f==null||!f.isFile()||f.length()<=0)return null;
  try{
   Bitmap bmp=BitmapFactory.decodeFile(f.getAbsolutePath());
   if(bmp!=null)putPrepared(stamp,t,identity,bmp);
   return bmp;
  }catch(Throwable e){return null;}}
 public static void storeDisk(Context c,String stamp,
   Theme t,boolean identity,Bitmap bmp){
  if(c==null||bmp==null||t.depth<=0)return;
  File f=diskFile(c,stamp,t,identity);if(f==null)return;
  File tmp=new File(f.getParentFile(),f.getName()+".tmp");
  try(OutputStream out=new BufferedOutputStream(
    new FileOutputStream(tmp))){
   Bitmap.CompressFormat fmt=Build.VERSION.SDK_INT>=30
    ?Bitmap.CompressFormat.WEBP_LOSSLESS
    :Bitmap.CompressFormat.PNG;
   if(bmp.compress(fmt,100,out)){
    out.flush();out.close();
    if(!tmp.renameTo(f))tmp.delete();
   }else tmp.delete();
  }catch(Exception e){try{tmp.delete();}catch(Exception x){}}}

 /** Nitidez efetiva do fundo: a profundidade desfoca leve
  *  (teto 100-0.35*depth); foto propria ja mais desfocada
  *  pela barra de nitidez continua como ele deixou. */
 public static int effectiveSharpness(Theme t,boolean identity){
  int cap=Math.round(100-0.35f*clamp(t.depth));
  return identity?cap:Math.min(t.bgSharpness,cap);}

 /** Aplica o fundo no plano distante. depth=0 delega ao
  *  caminho anterior sem tocar em nada (visual exato). */
 public static void applyBackground(ImageView view,Bitmap src,
   Theme t,boolean identity){
  applyBackground(view,src,t,identity,null);}
 public static void applyBackground(ImageView view,Bitmap src,
   Theme t,boolean identity,String stamp){
  if(view==null)return;
  if(stamp!=null&&applyPrepared(view,stamp,t,identity))
   return;
  bgRef=new WeakReference<>(view);
  parallaxDepth=clamp(t.depth);
  if(t.depth<=0){
   wantedKey="";
   view.setTranslationY(0f);
   BackgroundBlur.apply(view,src,identity?100:t.bgSharpness);
   return;}
  view.setAlpha(1f);
  if(src==null){view.setImageBitmap(null);
   BackgroundBlur.clearEffect(view);return;}
  int sharp=effectiveSharpness(t,identity);
  String key=stamp!=null?preparedKey(stamp,t,identity)
   :System.identityHashCode(src)+":"+sharp
   +":"+clamp(t.depth)+":"+(t.dark?"d":"l");
  wantedKey=key;
  // Zoom estavel durante o arrasto da nitidez (1.91): margem
  // cheia do blur + margem do parallax pela profundidade; so
  // o desfoque muda com o dedo, o fundo nao anda/escala junto.
  float zoom=1.14f*(1f+0.07f*strength(t.depth));
  view.setScaleX(zoom);view.setScaleY(zoom);
  BackgroundBlur.clearEffect(view); // pre-calculado, sem GPU/quadro
  if(key.equals(cachedKey)&&cachedOut!=null&&!cachedOut.isRecycled()){
   view.setImageBitmap(cachedOut);return;}
  // Fora da UI, ultimo valor vence: o fundo atual fica na tela
  // ate o novo ficar pronto (sem piscar, sem travar a pagina) e
  // soltar a barra nao troca de caminho — o valor final e o
  // mesmo render da previa, sem salto.
  synchronized(Depth.class){
   pendingKey=key;pendingSrc=src;pendingSharp=sharp;
   pendingDepth=clamp(t.depth);pendingDark=t.dark;
   pendingFosco=t.fosco;
   if(rendering)return;
   rendering=true;}
  ActionNet.interactive(null,Depth::renderLoop);
 }
 private static void renderLoop(){
  while(true){
   final String key;final Bitmap src;
   final int sharp,depth;final boolean dark,fosco;
   synchronized(Depth.class){
    key=pendingKey;src=pendingSrc;sharp=pendingSharp;
    depth=pendingDepth;dark=pendingDark;fosco=pendingFosco;}
   Bitmap out;
   synchronized(Depth.class){
    out=src==null?null:render(baseFor(src),sharp,depth,dark,fosco);}
   if(out!=null)putPreparedKey(key,out);
   if(out!=null)ActionNet.ui(null,()->{
    if(!key.equals(wantedKey))return; // troca mais nova venceu
    cachedSrc=src;cachedOut=out;cachedKey=key;
    ImageView v=bgRef==null?null:bgRef.get();
    if(v!=null)v.setImageBitmap(out);});
   synchronized(Depth.class){
    if(key.equals(pendingKey)){rendering=false;return;}
    // dedo andou durante o render: vai direto ao valor atual,
    // sem renderizar os intermediarios (sincronia com o dedo).
   }
  }
 }
 /** 1.95: plano distante assado p/ a composta unica da
  *  inicial — mesmo render (desfoque + vinheta), fora da UI. */
 public static Bitmap renderDistant(Bitmap src,int sharp,
   int depth,boolean dark){
  return renderDistant(src,sharp,depth,dark,false);}
 public static Bitmap renderDistant(Bitmap src,int sharp,
   int depth,boolean dark,boolean fosco){
  if(src==null)return null;
  synchronized(Depth.class){
   return render(baseFor(src),sharp,depth,dark,fosco);}}
 /** Base reduzida do fundo (lado maior 720) em cache por fonte:
  *  o render da previa parte dela, nao da foto inteira a cada
  *  evento do dedo. O bitmap final continua o mesmo tamanho. */
 private static Bitmap baseFor(Bitmap src){
  synchronized(Depth.class){
   if(src==baseSrc&&baseBmp!=null&&!baseBmp.isRecycled())
    return baseBmp;}
  int big=Math.max(src.getWidth(),src.getHeight());
  Bitmap base=src;
  if(big>720){
   float f=720f/big;
   try{base=Bitmap.createScaledBitmap(src,
     Math.max(48,Math.round(src.getWidth()*f)),
     Math.max(48,Math.round(src.getHeight()*f)),true);}
   catch(Throwable ignored){base=src;}}
  synchronized(Depth.class){baseSrc=src;baseBmp=base;
   baseFactor=base==src?1f:big/720f;}
  return base;
 }
 /** Bitmap do fundo distante: reduz + box blur deslizante
  *  (formas suaves, sem detalhe) + vinheta radial nas bordas.
  *  Tamanho pequeno de proposito: a vista amplia com filtro. */
 static Bitmap render(Bitmap src,int sharp,int depth,boolean dark){
  return render(src,sharp,depth,dark,false);}
 static Bitmap render(Bitmap src,int sharp,int depth,boolean dark,
   boolean fosco){
  try{
   float radius=BackgroundBlur.radius(sharp);
   float scale=1f/(1f+radius/16f);
   scale=Math.max(0.12f,Math.min(0.72f,scale));
   // base reduzida no lugar da fonte: compensa p/ o bitmap
   // final ter o mesmo tamanho/blur de antes (fator 1 = fonte
   // ja pequena, nada muda).
   scale=Math.min(1f,scale*baseFactor);
   int w=Math.max(48,Math.round(src.getWidth()*scale));
   int h=Math.max(48,Math.round(src.getHeight()*scale));
   Bitmap small=Bitmap.createScaledBitmap(src,w,h,true);
   int r=Math.max(1,Math.min(18,Math.round(radius*scale/2.2f)));
   Bitmap out=radius<1f
    ?small.copy(Bitmap.Config.ARGB_8888,true)
    :PopupBackdrop.boxBlur(small,r); // recicla "small"
   if(out==null)return null;
   // Vinheta suave: centro limpo, bordas escurecem (escuro)
   // ou ganham azul-ardosia (claro 2.06) sem lavar o texto —
   // o conteudo nitido fica por cima, fora do bitmap.
   // 2.05 fosco: borda azul-noite/cinza-azulada fria, o
   // violeta do claro antigo nao vaza p/ o tecido.
   float s=strength(depth);
   int edgeAlpha=Math.round((dark?72:46)*s);
   int edge=(edgeAlpha<<24)|(fosco?(dark?0x01040A:0x2A3D52)
    :dark?0x000000:0x1D3A4A);
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   float cx=out.getWidth()/2f,cy=out.getHeight()/2f;
   float rad=Math.max(out.getWidth(),out.getHeight())*0.72f;
   p.setShader(new RadialGradient(cx,cy,rad,
    new int[]{0x00000000,0x00000000,edge},
    new float[]{0f,0.58f,1f},Shader.TileMode.CLAMP));
   new Canvas(out).drawRect(0,0,out.getWidth(),out.getHeight(),p);
   return out;
  }catch(Throwable e){return null;}
 }

 // ---------- plano do meio: cards flutuando ----------
 public static void card(View v,Theme t,float radiusPx){
  card(v,t==null?DEFAULT:t.depth,t!=null&&t.dark,radiusPx,false,
   t!=null&&t.fosco);}
 public static void card(View v,Theme t,float radiusPx,boolean oval){
  card(v,t==null?DEFAULT:t.depth,t!=null&&t.dark,radiusPx,oval,
   t!=null&&t.fosco);}
 /** Sombra macia de elevacao no card que ja existe (sem
  *  tile/caixa nova). depth=0: elevacao 0, nada muda. O
  *  outline segue o canto que o card ja tem (radiusPx/oval
  *  declarados por quem chama, igual ao recorte dele). */
 public static void card(View v,int depth,boolean dark,
   final float radiusPx,final boolean oval){
  card(v,depth,dark,radiusPx,oval,false);}
 public static void card(View v,int depth,boolean dark,
   final float radiusPx,final boolean oval,boolean fosco){
  if(v==null)return;
  if(depth<=0){v.setElevation(0f);return;}
  float dens=v.getResources().getDisplayMetrics().density;
  float s=strength(depth);
  v.setOutlineProvider(new ViewOutlineProvider(){
   public void getOutline(View view,Outline o){
    if(oval)o.setOval(0,0,view.getWidth(),view.getHeight());
    else o.setRoundRect(0,0,view.getWidth(),view.getHeight(),
     Math.max(0f,radiusPx));}});
  v.setElevation(dens*(4f+14f*s)); // 55% ~11.7dp, 100% 18dp
  if(Build.VERSION.SDK_INT>=28){
   int alpha=Math.round(90+90*s);
   int col=(alpha<<24)|(fosco?(dark?0x01040A:0x2A3D52)
    :dark?0x000000:0x1D3A4A); // 2.05 sombra fria no fosco
   v.setOutlineAmbientShadowColor(col);
   v.setOutlineSpotShadowColor(col);}
  // 1.91: NAO desligar o recorte do pai. A 1.90 punha
  // clipChildren=false em toda linha/coluna com card e isso
  // derrubava a otimizacao de dano da rolagem (a tela inteira
  // redesenhava a cada quadro: o leve engasgo em todas as
  // paginas, mais evidente em Pastas). A sombra continua
  // desenhando dentro dos limites do pai — as celulas tem
  // respiro entre si; so a cauda na borda extrema do pai
  // recorta, como em qualquer grade do Android.
 }

 // ---------- primeiro plano: janela proxima ----------
 /** Elevacao/sombra da janela conforme a profundidade.
  *  depth=0 devolve exatamente os valores da 1.89. */
 public static float windowElevationDp(int depth){
  return 24f+20f*strength(depth);}
 public static int windowShadowAlpha(int depth){
  return GlassPopup.POPUP_SHADOW_ALPHA
   +Math.round(0x40*strength(depth));}
 /** Borda luminosa fina (alpha 0 em depth=0): luz na borda
  *  do vidro, desenhada DENTRO do canto da janela. */
 public static int windowEdgeColor(int depth,boolean dark){
  float s=strength(depth);
  int alpha=Math.round((dark?96:128)*s);
  return (alpha<<24)|0xFFFFFF;}

 // ---------- parallax leve ao rolar ----------
 /** Liga o parallax num ScrollView de pagina (Ui.scroll).
  *  Ouvinte de arvore, nao setOnScrollChangeListener: nao
  *  rouba o ouvinte que a pagina ja tinha (Livros). */
 public static void parallax(final ScrollView s){
  if(s==null)return;
  final ViewTreeObserver.OnScrollChangedListener cb=
   ()->onScrollY(s.getScrollY());
  s.addOnAttachStateChangeListener(
   new View.OnAttachStateChangeListener(){
    public void onViewAttachedToWindow(View v){
     s.getViewTreeObserver().addOnScrollChangedListener(cb);}
    public void onViewDetachedFromWindow(View v){
     try{s.getViewTreeObserver()
       .removeOnScrollChangedListener(cb);}catch(Exception ignored){}}});
 }
 /** Grade reciclada fora de ScrollView (seletor de imagens):
  *  posicao aproximada pelo primeiro item visivel. */
 public static void parallaxGrid(final GridView grid,
   final int cols,final int cellH){
  if(grid==null)return;
  grid.setOnScrollListener(new AbsListView.OnScrollListener(){
   public void onScrollStateChanged(AbsListView v,int state){}
   public void onScroll(AbsListView v,int first,int visible,
     int total){
    int y=(first/Math.max(1,cols))*cellH;
    View child=v.getChildAt(0);
    if(child!=null)y-=child.getTop();
    onScrollY(Math.max(0,y));}});
 }
 /** Fundo anda mais devagar que o conteudo, com teto na
  *  margem do zoom (nunca revela vazio nem salta ao voltar:
  *  rolagem 0 = fundo no lugar). */
 private static int lastShiftPx=Integer.MIN_VALUE;
 public static void onScrollY(int scrollY){
  ImageView bg=bgRef==null?null:bgRef.get();
  if(bg==null)return;
  if(parallaxDepth<=0){
   if(lastShiftPx!=0){lastShiftPx=0;bg.setTranslationY(0f);}
   return;}
  float s=strength(parallaxDepth);
  float margin=bg.getHeight()>0
   ?bg.getHeight()*(bg.getScaleY()-1f)/2f*0.92f:0f;
  float shift=Math.min(Math.max(0,scrollY)*0.045f*s,margin);
  // 1.91: so mexer no fundo quando o deslocamento muda de
  // pixel inteiro — evento de rolagem sub-pixel nao invalida
  // a tela toda de novo (custo por quadro da rolagem).
  int px=Math.round(shift);
  if(px==lastShiftPx)return;
  lastShiftPx=px;
  bg.setTranslationY(-px);
 }
 /** Pagina nova/retida: fundo acompanha a rolagem dela (ou
  *  volta ao lugar se a pagina nao rola). */
 public static void syncTo(View page){
  ScrollView s=findScroll(page);
  if(s!=null)onScrollY(s.getScrollY());
  else onScrollY(0);
 }
 static ScrollView findScroll(View v){
  if(v instanceof ScrollView)return (ScrollView)v;
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++){
    ScrollView found=findScroll(g.getChildAt(i));
    if(found!=null)return found;}}
  return null;
 }
}
