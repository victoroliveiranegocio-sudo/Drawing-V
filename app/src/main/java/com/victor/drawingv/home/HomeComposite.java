package com.victor.drawingv.home;
import android.content.Context;import android.graphics.*;
import android.media.ExifInterface;import android.os.Build;
import android.view.View;import android.widget.TextView;
import com.victor.drawingv.core.*;
import java.io.*;import java.lang.ref.WeakReference;
import java.security.MessageDigest;import java.util.*;

/** COMPOSTA UNICA da tela inicial (1.95, ideia do Victor
 *  2026-12-28: "a capa de cima e a imagem de baixo sao a mesma
 *  cena partida em dois; tratar como uma so" + "talvez seja so
 *  trocar a ordem de surgimento").
 *
 *  Causa dos videos 1.93/1.94: fundo do tema, capa e inferior
 *  eram tres decodes/camadas que chegavam em quadros
 *  diferentes — a inicial nascia com o fundo Renascimento
 *  dourado (e o perfil roxo) e depois se arrumava de repente
 *  quando capa/inferior entravam por cima. Pre-carga e cache
 *  (1.94) so encurtaram a corrida; nao a eliminaram.
 *
 *  Agora a cena inteira — fundo do tema ATIVO (com a
 *  profundidade/nitidez dele) + capa dissolvendo em alfa real
 *  + imagem inferior com ambiente/blur/nitida e o gradiente
 *  regulavel — e pre-montada num bitmap unico dimensionado a
 *  tela, guardado em cache persistente sem perda
 *  (files/home-composite, WebP lossless) com chave por
 *  conteudo/ajustes. Abertura: UM decode da composta pronta
 *  ANTES do primeiro quadro (preload sincrono no onCreate) e
 *  um desenho — nenhuma camada chega depois, nenhum fundo de
 *  tema nao ativo aparece, em nenhuma abertura, fria ou
 *  repetida, nos quatro temas. Se a composta ainda nao
 *  existe (primeira vez, cache limpo), a primeira tela e
 *  SEGURADA no fundo neutro do tema ativo com os textos
 *  finais — nunca camada intermediaria — e a cena entra
 *  inteira de uma vez quando fica pronta.
 *
 *  Remontagem: trocar capa, inferior, gradiente, tema ativo,
 *  foto do Tema do usuario, nitidez ou profundidade muda a
 *  chave e dispara a remontagem fora da UI (ultimo valor
 *  vence); a composta antiga fica na tela ate a nova estar
 *  pronta e a troca e atomica, sem salto nem piscar. Perfil,
 *  nome, foco, data, objetivo, ondas e controles continuam
 *  por cima, interativos e nitidos (nao fazem parte do
 *  bitmap). A composta nao entra no backup (e derivado):
 *  restaurar remonta a partir das imagens/ajustes voltados.
 *
 *  1.96 (video dele na 1.95: inferior deslocada vazando por
 *  cima da capa e outra imagem aparecendo embaixo; inferior
 *  ainda surgindo atrasada): causas provadas no codigo —
 *  (a) capa/inferior desenhadas SEM recorte: a foto que
 *  sobrava do encaixe (CENTER_CROP/base) passava do
 *  retangulo dela e a mascara DST_IN so apaga DENTRO do
 *  retangulo, entao o excesso vazava opaco p/ fora (a vista
 *  antiga era recortada pelo proprio tamanho); agora cada
 *  camada e recortada (clipRect) no retangulo exato dela,
 *  dissolucao real so na faixa de transicao, nada por baixo
 *  nem por cima; (b) geometria so pelo displayMetrics: a
 *  vista antiga crescia no layout ate a base coincidir com
 *  a base real da janela (1.55) e a composta perdeu isso —
 *  agora totalH nasce da janela real (bounds/override do
 *  layout medido) e a inferior desce ate a base dela;
 *  (c) sem cache a cena entrava depois sobre o neutro
 *  (inferior atrasada): agora ensureSync SEGURA o primeiro
 *  quadro e monta a cena antes de apresentar; cache antigo
 *  vazado invalidado (RENDERER_V=2).
 *
 *  1.97 (print dele na 1.96: pedaco da inferior — braco/
 *  orelha — vazando na lateral esquerda por cima da capa,
 *  da altura do perfil ate a orelha, fora da faixa de
 *  dissolucao): o clipRect ANTES do saveLayer nao recorta
 *  o conteudo da camada no aparelho (a camada nasce com
 *  clip proprio = bounds, e a composicao ignora o clip
 *  anterior), entao o excesso do encaixe ancorado na base
 *  continuava fora da mascara DST_IN e vazava. Agora
 *  nenhuma camada desenha fora do retangulo dela: origem
 *  recortada (srcRect) e destino EXATAMENTE o retangulo
 *  da camada (drawExact), com clipRect DEPOIS do
 *  saveLayer como segunda barreira — capa, inferior
 *  nitida/blur/ambiente e fundo. Cache vazado da 1.96
 *  invalidado (RENDERER_V=3). Nao volte a desenhar foto
 *  com destino maior que o retangulo da camada contando
 *  com clip/mascara p/ apagar o excesso. */
public final class HomeComposite{
 private HomeComposite(){}
 static final int RENDERER_V=3; // 1.97: invalida cache vazado da 1.96
 private static final long DISK_CAP=32L*1024*1024;
 private static final int DISK_FILES=4;

 /** Geometria + entradas da cena. Tudo que muda o desenho
  *  entra na chave; nada fora daqui decide a composta. */
 public static final class Spec{
  public final int width,screenH,viewportH,heroH,wavesH,infoH;
  public final int lowerTop,lowerH,totalH;
  public final boolean hasLower,userPhoto,identity,dark;
  public final int depth,sharp,bgColor,accent,accent2;
  public final String mode,coverPath,lowerPath,bgPath;
  public final LowerGradientConfig gradient;
  public final String key;
  Spec(int width,int screenH,int viewportH,int heroH,int wavesH,int infoH,
    int lowerTop,int lowerH,int totalH,boolean hasLower,
    boolean userPhoto,boolean dark,int depth,int sharp,
    int bgColor,int accent,int accent2,String mode,
    String coverPath,String lowerPath,String bgPath,
    LowerGradientConfig gradient,String key){
   this.width=width;this.screenH=screenH;this.viewportH=viewportH;
   this.heroH=heroH;
   this.wavesH=wavesH;this.infoH=infoH;this.lowerTop=lowerTop;
   this.lowerH=lowerH;this.totalH=totalH;this.hasLower=hasLower;
   this.userPhoto=userPhoto;this.identity=!userPhoto;
   this.dark=dark;this.depth=depth;this.sharp=sharp;
   this.bgColor=bgColor;this.accent=accent;this.accent2=accent2;
   this.mode=mode;this.coverPath=coverPath;
   this.lowerPath=lowerPath;this.bgPath=bgPath;
   this.gradient=gradient;this.key=key;}
 }
 public static final class Result{
  public final String key;public final Bitmap bitmap;
  public final int[] waveColors;public final boolean persisted;
  public final int width,totalH;
  Result(String k,Bitmap b,int[] w,boolean p,int width,int totalH){
   key=k;bitmap=b;waveColors=w;persisted=p;
   this.width=width;this.totalH=totalH;}
 }
 public interface Listener{void onReady(Result r);}

 private static Context appCtx;
 private static int viewportOverrideW=0,viewportOverrideH=0;
 private static Result ready;          // composta na tela
 private static Spec pending;          // remontagem pedida
 private static String wantedKey="";   // ultima chave pedida
 private static boolean building=false;
 private static int requestGen=0;
 private static final List<WeakReference<Listener>> LISTENERS=
  new ArrayList<>();
 static{ActionNet.registerCache("home-composite",level->{
  // Trim completo solta o bitmap (10MB no POCO); voltar a
  // inicial decodifica o cache persistente antes de mostrar
  // (ensureSync), sem piscar nem camada intermediaria.
  if(level>=android.content.ComponentCallbacks2
      .TRIM_MEMORY_COMPLETE)
   synchronized(HomeComposite.class){ready=null;}});}

 private static String stamp(String path){
  if(path==null||path.isEmpty())return "-";
  File f=new File(path);
  return f.exists()?path+"@"+f.lastModified()+":"+f.length()
   :path+"@missing";}
 /** Mede data/objetivo como a inicial monta (mesmos textos,
  *  fonte e escala) p/ a inferior nascer no mesmo lugar de
  *  sempre: hero + info - 220 de sobreposicao (1.53). */
 static int measureInfoH(Context c,Store st,Theme t,int width){
  TextView date=Ui.sub(c,t,HomeScreen.dateText());
  TextView goal=Ui.text(c,t,
   "Objetivo: "+st.s("goal","Estudar desenho todos os dias"),
   16,false);
  int wSpec=View.MeasureSpec.makeMeasureSpec(
   Math.max(1,width-72),View.MeasureSpec.AT_MOST);
  int hSpec=View.MeasureSpec.makeMeasureSpec(
   0,View.MeasureSpec.UNSPECIFIED);
  date.measure(wSpec,hSpec);goal.measure(wSpec,hSpec);
  return 10+date.getMeasuredHeight()+goal.getMeasuredHeight();}
 /** Especificacao da cena atual. Chamar na UI (mede textos). */
 public static Spec spec(Context c,Store st,Theme t){
  if(c!=null)appCtx=c.getApplicationContext();
  android.util.DisplayMetrics dm=
   c.getResources().getDisplayMetrics();
  int width=dm.widthPixels,screenH=dm.heightPixels;
  // 1.96: janela REAL (a vista antiga crescia no layout ate
  // a base dela, 1.55): bounds da janela; o layout medido da
  // inicial (viewportChanged) manda quando ja conhecido.
  int viewportH=screenH;
  if(viewportOverrideW>0&&viewportOverrideH>0){
   width=viewportOverrideW;viewportH=viewportOverrideH;
  }else if(Build.VERSION.SDK_INT>=30
      &&c instanceof android.app.Activity){
   try{Rect bounds=((android.app.Activity)c)
     .getWindowManager().getCurrentWindowMetrics().getBounds();
    if(bounds.width()>0&&bounds.height()>0){
     width=bounds.width();viewportH=bounds.height();}}
   catch(Throwable ignored){}}
  int heroH=Math.max(920,Math.min(1440,
   Math.round(screenH*HomeScreen.COVER_SCREEN_FRACTION)));
  int wavesH=Math.round(heroH*0.36f);
  int infoH=measureInfoH(c,st,t,width);
  String lowerPath=st.s("homeLower","");
  boolean hasLower=!lowerPath.isEmpty()
   &&new File(lowerPath).exists();
  int lowerTop,lowerH,totalH;
  if(hasLower){
   // 1.53/1.55: metade da tela subindo 220 sobre data/
   // objetivo e descendo ate a base da tela (a folga que a
   // vista ganhava no layout entra aqui na geometria).
   lowerTop=heroH+infoH-220;
   int baseH=Math.max(860,Math.min(1320,
    Math.round(screenH*0.50f)));
   totalH=Math.max(viewportH,lowerTop+baseH);
   lowerH=totalH-lowerTop;
  }else{
   lowerTop=heroH+infoH;lowerH=0;
   totalH=Math.max(viewportH,heroH+infoH+160);}
  String coverPath=st.s("cover","");
  String bgPath=st.s("bgphoto","");
  boolean userPhoto=t.userTheme&&!bgPath.isEmpty()
   &&new File(bgPath).exists();
  int depth=Depth.clamp(t.depth);
  int sharp=depth>0
   ?Depth.effectiveSharpness(t,!userPhoto)
   :(!userPhoto?100:t.bgSharpness);
  LowerGradientConfig grad=LowerGradientConfig.fromStore(st);
  String key="v"+RENDERER_V+"|"+width+"x"+totalH
   +"|vp"+viewportH
   +"|hero"+heroH+"|info"+infoH+"|lower"+lowerTop+":"+lowerH
   +"|mode="+t.mode+"|dark="+(t.dark?1:0)
   +"|depth="+depth+"|sharp="+sharp
   +"|bg="+Integer.toHexString(t.bg())
   +"|accent="+Integer.toHexString(t.accent)
   +":"+Integer.toHexString(t.accent2)
   +"|cover="+stamp(coverPath)
   +"|inferior="+stamp(lowerPath)
   +"|foto="+(userPhoto?stamp(bgPath):"-")
   +"|grad="+grad.format+","+grad.intensity+","+grad.top
   +","+grad.bottom+","+grad.left+","+grad.right
   // 2.05: estampa fosco nova nao reaproveita a composta
   // da 2.04 em cache (RENDERER_V fica: temas antigos
   // mantem o cache deles intacto).
   +(t.fosco?"|estampa=205":"")
   // 2.06: fundo claro/escuro novo nao reaproveita a
   // composta com o fundo antigo em cache.
   +((ThemeModes.CLARO.equals(t.mode)
     ||ThemeModes.ESCURO.equals(t.mode))?"|fundo=206":"");
  return new Spec(width,screenH,viewportH,heroH,wavesH,infoH,lowerTop,
   lowerH,totalH,hasLower,userPhoto,t.dark,depth,sharp,
   t.bg(),t.accent,t.accent2,t.mode,coverPath,lowerPath,
   bgPath,grad,key);}
 /** Composta pronta p/ esta spec, se ja montou (fecha a
  *  corrida montagem terminando antes do registro). */
 public static Result readyFor(Spec s){
  synchronized(HomeComposite.class){
   return ready!=null&&ready.key.equals(s.key)?ready:null;}}
 public static void register(Listener l){
  if(l==null)return;
  synchronized(LISTENERS){
   LISTENERS.add(new WeakReference<>(l));}}
 private static void notifyReady(Result r){
  List<Listener> alive=new ArrayList<>();
  synchronized(LISTENERS){
   Iterator<WeakReference<Listener>> it=LISTENERS.iterator();
   while(it.hasNext()){
    Listener l=it.next().get();
    if(l==null)it.remove();else alive.add(l);}}
  for(Listener l:alive)l.onReady(r);}

 /** Abertura do processo: decodifica a composta persistente
  *  ANTES do primeiro quadro (um decode, cena pronta). Sem
  *  cache, pede a montagem fora da UI e a inicial segura no
  *  neutro do tema ativo ate ela ficar pronta. */
 public static void preload(Context c,Store st,Theme t){
  if(c==null||st==null||t==null)return;
  ensureSync(c,spec(c,st,t));}
 /** Composta pronta p/ a chave (memoria ou cache persistente
  *  decodificado agora, antes de apresentar a inicial); se
  *  ainda nao existe, dispara a montagem e devolve a antiga
  *  (remontagem invisivel) ou null (segurar no neutro). */
 public static Result ensureSync(Context c,Spec s){
  if(c!=null)appCtx=c.getApplicationContext();
  synchronized(HomeComposite.class){
   if(ready!=null&&ready.key.equals(s.key))return ready;
   wantedKey=s.key;}
  Result disk=readPersistent(s);
  if(disk!=null){
   synchronized(HomeComposite.class){
    if(s.key.equals(wantedKey))ready=disk;}
   return disk;}
  // 1.96: sem cache, SEGURA o primeiro quadro e monta a
  // cena agora, antes de apresentar — nunca neutro com a
  // inferior chegando depois (video da 1.95). So a primeira
  // vez apos trocar algo paga a montagem; depois e um
  // decode do cache sem perda. Falhando, reserva antiga.
  Result built=null;
  try{built=build(s);}catch(Throwable ignored){}
  if(built!=null){
   synchronized(HomeComposite.class){
    if(s.key.equals(wantedKey))ready=built;}
   if(!built.persisted){
    final Result out=built;
    ActionNet.heavy(null,()->writePersistent(s,out));}
   return built;}
  requestAsync(s);
  synchronized(HomeComposite.class){return ready;}}
 /** 1.96: tamanho real medido da janela da inicial (layout).
  *  Se difere do usado na geometria, remonta fora da UI e a
  *  inicial troca a cena inteira (antiga fica ate a nova). */
 public static void viewportChanged(Context c,Store st,Theme t,
   int w,int h){
  if(c==null||st==null||t==null||w<=0||h<=0)return;
  if(w==viewportOverrideW&&h==viewportOverrideH)return;
  Spec before=spec(c,st,t);
  viewportOverrideW=w;viewportOverrideH=h;
  Spec after=spec(c,st,t);
  if(!before.key.equals(after.key))refreshAsync(c,st,t);}
 /** Troca que afeta a cena (tema/capa/inferior/gradiente/
  *  nitidez/profundidade/backup): remonta fora da UI, ultimo
  *  valor vence, antiga fica ate a nova pronta. Chamar na UI. */
 public static void refreshAsync(Context c,Store st,Theme t){
  if(c==null||st==null||t==null)return;
  Spec s=spec(c,st,t);
  final int gen;
  synchronized(HomeComposite.class){
   if(ready!=null&&ready.key.equals(s.key))return;
   // Arrastar regulador gera dezenas de pedidos: espera o
   // dedo assentar (250ms) e monta so o ultimo valor, sem
   // disputar CPU com a previa ao vivo da pagina.
   wantedKey=s.key;pending=s;gen=++requestGen;}
  ActionNet.uiDelayed(null,250,()->{
   synchronized(HomeComposite.class){
    if(gen!=requestGen)return;}
   requestAsync(s);});}
 static void requestAsync(Spec s){
  synchronized(HomeComposite.class){
   wantedKey=s.key;
   if(ready!=null&&ready.key.equals(s.key))return;
   pending=s; // ultimo valor vence (arrastar regulador)
   if(building)return;
   building=true;}
  ActionNet.interactive(null,HomeComposite::loop);}
 private static void loop(){
  while(true){
   Spec s;
   synchronized(HomeComposite.class){
    s=pending;pending=null;
    if(s==null){building=false;return;}}
   Result r=null;
   try{r=build(s);}catch(Throwable ignored){}
   if(r!=null){
    boolean publish;
    synchronized(HomeComposite.class){
     publish=s.key.equals(wantedKey)
      &&(ready==null||!ready.key.equals(s.key));
     if(publish)ready=r;}
    if(publish){
     final Result out=r;
     ActionNet.ui(null,()->notifyReady(out));
     // Grava o cache persistente depois, na heavy: encode
     // sem perda nao segura a cena nem a proxima remontagem.
     if(!out.persisted)
      ActionNet.heavy(null,
       ()->writePersistent(s,out));}}
   // Se chegou pedido mais novo durante a montagem, o laco
   // monta ele em seguida; intermediarios nem montam.
  }
 }

 // ---------- montagem da cena (fora da UI) ----------
 static Result build(Spec s){
  Context c=appCtx;if(c==null)return null;
  Bitmap bgSrc=null,coverSrc=null,lowerSrc=null;
  boolean bgOwned=false;
  try{
   if(ThemeModes.RENASCIMENTO.equals(s.mode))
    bgSrc=Renaissance.decodeHomeBackground(c);
   else if(s.userPhoto){
    bgSrc=decodeForCrop(s.bgPath,s.width,s.totalH);
    bgOwned=bgSrc!=null;
    if(bgSrc==null)bgSrc=ThemeIdentity.decodeForModeSync(c,s.mode,s.dark);
   }else bgSrc=ThemeIdentity.decodeForModeSync(c,s.mode,s.dark);
   if(!s.coverPath.isEmpty())
    coverSrc=decodeForCrop(s.coverPath,s.width,s.heroH);
   if(s.hasLower)
    lowerSrc=decodeForCrop(s.lowerPath,s.width,s.lowerH);
   // Ondas: cores da mesma fonte de antes (foto do Tema do
   // usuario, senao a capa), calculadas na montagem — nao
   // chegam depois mudando a onda na abertura.
   int[] waveColors=null;
   Bitmap waveSrc=s.userPhoto?bgSrc:coverSrc;
   if(waveSrc!=null){
    // WallpaperPalette so precisa de acentos/reserva do tema;
    // um Theme leve a partir do Store nao existe aqui, entao
    // a reserva usa os acentos da propria spec.
    waveColors=WallpaperPalette.waveColors(waveSrc,
     s.accent,s.accent2,s.bgColor,s.dark);}
   Bitmap out=render(s,bgSrc,coverSrc,lowerSrc,1f);
   if(out==null)out=render(s,bgSrc,coverSrc,lowerSrc,0.5f);
   if(out==null)return null;
   return new Result(s.key,out,waveColors,
    out.getWidth()==s.width&&out.getHeight()==s.totalH
     &&persistentExists(s),s.width,s.totalH);
  }finally{
   if(bgOwned&&bgSrc!=null)bgSrc.recycle();
   if(coverSrc!=null)coverSrc.recycle();
   if(lowerSrc!=null)lowerSrc.recycle();}
 }
 private static Bitmap render(Spec s,Bitmap bgSrc,
   Bitmap coverSrc,Bitmap lowerSrc,float scale){
  Bitmap out=null;
  try{
   out=Bitmap.createBitmap(
    Math.max(1,Math.round(s.width*scale)),
    Math.max(1,Math.round(s.totalH*scale)),
    Bitmap.Config.ARGB_8888);
   Canvas cv=new Canvas(out);
   if(scale!=1f)cv.scale(scale,scale);
   Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG
    |Paint.FILTER_BITMAP_FLAG);
   cv.drawColor(s.bgColor); // base neutra do tema ativo
   drawBackground(cv,s,bgSrc,paint);
   drawCover(cv,s,coverSrc,paint);
   if(s.hasLower&&lowerSrc!=null)
    drawLower(cv,s,lowerSrc,paint);
   return out;
  }catch(Throwable e){
   if(out!=null)out.recycle();
   return null;}
 }
 private static void drawBackground(Canvas cv,Spec s,
   Bitmap bgSrc,Paint paint){
  if(bgSrc==null)return;
  Bitmap bmp=bgSrc;boolean owned=false;float zoom=1f;
  if(s.depth>0){
   // Plano distante 1.90: mesmo render pre-calculado
   // (desfoque leve + vinheta) e mesmo zoom estavel.
   Bitmap distant=Depth.renderDistant(bgSrc,s.sharp,
    s.depth,s.dark,ThemeModes.fosco(s.mode));
   if(distant!=null){bmp=distant;owned=true;}
   zoom=1.14f*(1f+0.07f*(s.depth/100f));
  }else if(s.sharp<100){
   // Nitidez do Tema do usuario (depth=0): mesmo raio/zoom
   // do caminho anterior, assado na composta.
   float r=BackgroundBlur.radius(s.sharp);
   zoom=1f+Math.min(0.14f,r/1100f);
   Bitmap blurred=BackgroundBlur.bake(bgSrc,s.sharp,r);
   if(blurred!=null){bmp=blurred;owned=true;}}
  drawCrop(cv,bmp,0,0,s.width,s.totalH,zoom,paint);
  if(owned&&bmp!=bgSrc)bmp.recycle();}
 private static void drawCover(Canvas cv,Spec s,
   Bitmap coverSrc,Paint paint){
  // 1.96: recorte exato no retangulo da capa (a vista antiga
  // era recortada pelo tamanho dela): o excesso do encaixe
  // nao vaza por baixo sobre fundo/inferior.
  int save=cv.save();
  int layer=cv.saveLayer(0,0,s.width,s.heroH,null);
  // 1.97: clip DEPOIS do saveLayer (antes ele nao recorta
  // o conteudo da camada no aparelho — print da 1.96).
  cv.clipRect(0,0,s.width,s.heroH);
  if(coverSrc!=null){
   // 2.04 fosco: capa como estampa mesclada no tecido —
   // copia desfocada/difusa por baixo + nitida com alfa
   // parcial, sem corte; dissolucao abaixo funde ao fundo.
   if(ThemeModes.fosco(s.mode)){
    Bitmap soft=Bitmap.createScaledBitmap(coverSrc,
     Math.max(24,coverSrc.getWidth()/4),
     Math.max(24,coverSrc.getHeight()/4),true);
    Bitmap bl=blurCopy(soft,6);soft.recycle();
    if(bl!=null){drawCrop(cv,bl,0,0,s.width,s.heroH,1.04f,paint);bl.recycle();}
    Paint pa=new Paint(paint);pa.setAlpha(205);
    drawCrop(cv,coverSrc,0,0,s.width,s.heroH,1f,pa);
    // 2.05: trama do tecido POR CIMA da capa (estampa
    // impressa/gasta) + veu fosco fundindo ao fundo;
    // dentro da camada, dissolve junto na mascara abaixo.
    ThemeIdentity.drawStamp(cv,
     new RectF(0,0,s.width,s.heroH),s.dark);
   }else drawCrop(cv,coverSrc,0,0,s.width,s.heroH,1f,paint);}
  else{Paint fill=new Paint();fill.setColor(s.accent);
   cv.drawRect(0,0,s.width,s.heroH,fill);}
  // Dissolucao real da capa (CoverFadeView): smootherstep de
  // 34% da altura ate alfa 0 exato na base, mascara DST_IN.
  int n=25;int[] cols=new int[n];float[] pos=new float[n];
  for(int i=0;i<n;i++){float x=i/(float)(n-1);pos[i]=x;
   float smooth=x*x*x*(x*(x*6f-15f)+10f);
   cols[i]=Color.argb(Math.round(255f*(1f-smooth)),0,0,0);}
  Paint mask=new Paint(Paint.ANTI_ALIAS_FLAG);
  mask.setShader(new LinearGradient(0,
   s.heroH*CoverFadeView.FADE_START,0,s.heroH,
   cols,pos,Shader.TileMode.CLAMP));
  mask.setXfermode(new PorterDuffXfermode(
   PorterDuff.Mode.DST_IN));
  cv.drawRect(0,0,s.width,s.heroH,mask);
  cv.restoreToCount(save);}
 private static void drawLower(Canvas cv,Spec s,
   Bitmap lowerSrc,Paint paint){
  // Ambiente/blur/nitida assados juntos (1.45-1.53): soft de
  // 1/4 com blur assado aproximando o RenderEffect 18/28 da
  // vista antiga, alfa real do gradiente regulavel por camada.
  Bitmap soft=null,blurred=null,ambient=null;
  try{
   int w=Math.max(24,lowerSrc.getWidth()/4);
   int h=Math.max(24,lowerSrc.getHeight()/4);
   soft=Bitmap.createScaledBitmap(lowerSrc,w,h,true);
   blurred=blurCopy(soft,4);  // ~18px na tela (soft x4)
   ambient=blurCopy(soft,7);  // ~28px na tela
   if(ambient!=null){drawLowerLayer(cv,s,ambient,2,paint);
    if(ThemeModes.fosco(s.mode))drawLowerLayer(cv,s,ambient,2,paint);}
   if(blurred!=null)drawLowerLayer(cv,s,blurred,1,paint);
   if(ThemeModes.fosco(s.mode)){
    // 2.05: a inferior tambem e estampa — nitida com alfa
    // parcial sobre a copia desfocada (difusao, sem corte
    // duro) e trama/veu por cima dentro da camada dela
    // (drawLowerLayer), dissolvendo no gradiente de sempre.
    Paint pa=new Paint(paint);pa.setAlpha(212);
    drawLowerLayer(cv,s,lowerSrc,0,pa);
   }else drawLowerLayer(cv,s,lowerSrc,0,paint);
  }finally{
   if(soft!=null)soft.recycle();
   if(blurred!=null)blurred.recycle();
   if(ambient!=null)ambient.recycle();}}
 private static Bitmap blurCopy(Bitmap src,int r){
  Bitmap cur=src.copy(Bitmap.Config.ARGB_8888,true);
  if(cur==null)return null;
  for(int i=0;i<3;i++){
   Bitmap next=BackgroundBlur.boxBlur(cur,r);
   if(next==null||next==cur)break;
   cur.recycle();cur=next;}
  return cur;}
 private static void drawLowerLayer(Canvas cv,Spec s,
   Bitmap bmp,int layerKind,Paint paint){
  int top=s.lowerTop,h=s.lowerH;
  // 1.96: recorte exato no retangulo da inferior: foto/
  // ambiente que sobram do encaixe ancorado na base nao
  // vazam por cima da capa nem pelas bordas (video 1.95).
  int save=cv.save();
  int layer=cv.saveLayer(0,top,s.width,top+h,null);
  // 1.97: clip DEPOIS do saveLayer (antes ele nao recorta
  // o conteudo da camada no aparelho — print da 1.96).
  cv.clipRect(0,top,s.width,top+h);
  // Encaixe 1.53: preenche largura/altura ancorada na base —
  // base e laterais coincidem com as bordas, so o topo (e o
  // lado regulado) dissolve.
  float scale=Math.max(s.width/(float)bmp.getWidth(),
   h/(float)bmp.getHeight());
  float dw=bmp.getWidth()*scale,dh=bmp.getHeight()*scale;
  float dl=(s.width-dw)/2f,dt=top+h-dh;
  // 1.97: destino exato do retangulo da inferior, origem
  // recortada — o excesso ancorado na base nem e desenhado.
  drawExact(cv,bmp,0,top,s.width,h,scale,dl,dt,paint);
  // 2.05 fosco: trama/veu so na camada nitida (ambiente e
  // blur ja sao a difusao dela), antes da mascara.
  if(layerKind==0&&ThemeModes.fosco(s.mode))
   ThemeIdentity.drawStamp(cv,
    new RectF(0,top,s.width,top+h),s.dark);
  // Mascara de alfa real igual a da vista antiga.
  boolean sides=s.gradient.leftExtent()>0.001f
   ||s.gradient.rightExtent()>0.001f;
  int mw=sides?192:4,mh=sides?192:256;
  int[] px=new int[mw*mh];
  for(int j=0;j<mh;j++){float y=(j+0.5f)/mh;
   for(int i=0;i<mw;i++){float x=sides?(i+0.5f)/mw:0.5f;
    int alpha=Math.round(255f
     *s.gradient.alpha(layerKind,x,y));
    px[j*mw+i]=Color.argb(alpha,0,0,0);}}
  Bitmap maskBmp=Bitmap.createBitmap(px,mw,mh,
   Bitmap.Config.ARGB_8888);
  Paint mask=new Paint(Paint.ANTI_ALIAS_FLAG
   |Paint.FILTER_BITMAP_FLAG);
  mask.setXfermode(new PorterDuffXfermode(
   PorterDuff.Mode.DST_IN));
  cv.drawBitmap(maskBmp,null,
   new RectF(0,top,s.width,top+h),mask);
  maskBmp.recycle();
  cv.restoreToCount(save);}
 /** CENTER_CROP com zoom, como as vistas antigas desenhavam,
  *  mas 1.97: destino EXATAMENTE o retangulo pedido e
  *  origem recortada (drawExact) — o excesso do encaixe
  *  nao e desenhado, entao nao depende de clip/mascara
  *  p/ sumir fora do retangulo (vazamento da 1.96). */
 private static void drawCrop(Canvas cv,Bitmap bmp,
   float left,float top,float w,float h,float zoom,
   Paint paint){
  float scale=Math.max(w/bmp.getWidth(),h/bmp.getHeight())
   *zoom;
  float dw=bmp.getWidth()*scale,dh=bmp.getHeight()*scale;
  float dl=left+(w-dw)/2f,dt=top+(h-dh)/2f;
  drawExact(cv,bmp,left,top,w,h,scale,dl,dt,paint);}
 /** Desenha so a parte da foto que cai dentro do retangulo
  *  (left,top,w,h), dado o encaixe (scale,dl,dt) dela:
  *  srcRect e o recorte correspondente na foto e o destino
  *  e o retangulo exato — nada fora dele, em nenhuma
  *  borda (esquerda/direita/topo/base). */
 private static void drawExact(Canvas cv,Bitmap bmp,
   float left,float top,float w,float h,float scale,
   float dl,float dt,Paint paint){
  int bw=bmp.getWidth(),bh=bmp.getHeight();
  int sx0=Math.max(0,Math.min(bw-1,
   (int)Math.floor((left-dl)/scale)));
  int sy0=Math.max(0,Math.min(bh-1,
   (int)Math.floor((top-dt)/scale)));
  int sx1=Math.max(sx0+1,Math.min(bw,
   (int)Math.ceil((left+w-dl)/scale)));
  int sy1=Math.max(sy0+1,Math.min(bh,
   (int)Math.ceil((top+h-dt)/scale)));
  cv.drawBitmap(bmp,new Rect(sx0,sy0,sx1,sy1),
   new RectF(left,top,left+w,top+h),paint);}
 /** Decode amostrado p/ o recorte exibido: nunca abaixo do
  *  tamanho da tela no recorte (sem teto de miniatura, sem
  *  degradar), sem decodificar o original cheio a toa. */
 static Bitmap decodeForCrop(String path,int targetW,
   int targetH){
  try{
   BitmapFactory.Options bounds=new BitmapFactory.Options();
   bounds.inJustDecodeBounds=true;
   BitmapFactory.decodeFile(path,bounds);
   int w=bounds.outWidth,h=bounds.outHeight;
   if(w<=0||h<=0)return null;
   int deg=0;
   try{ExifInterface ex=new ExifInterface(path);
    int ori=ex.getAttributeInt(
     ExifInterface.TAG_ORIENTATION,1);
    deg=ori==6?90:ori==3?180:ori==8?270:0;}
   catch(Exception ignored){}
   int ew=(deg==90||deg==270)?h:w;
   int eh=(deg==90||deg==270)?w:h;
   int sample=1;
   while(ew/(sample*2)>=targetW&&eh/(sample*2)>=targetH)
    sample*=2;
   while(Math.max(ew,eh)/(sample*2)>=2560)sample*=2;
   BitmapFactory.Options o=new BitmapFactory.Options();
   o.inSampleSize=sample;
   Bitmap bmp=BitmapFactory.decodeFile(path,o);
   if(bmp!=null&&deg!=0){
    Matrix m=new Matrix();m.postRotate(deg);
    Bitmap rot=Bitmap.createBitmap(bmp,0,0,
     bmp.getWidth(),bmp.getHeight(),m,true);
    if(rot!=bmp)bmp.recycle();
    bmp=rot;}
   return bmp;
  }catch(Throwable e){return null;}}

 // ---------- cache persistente sem perda ----------
 private static File dir(){
  Context c=appCtx;if(c==null)return null;
  File d=new File(c.getFilesDir(),"home-composite");
  d.mkdirs();return d;}
 private static String hash(String key){
  try{MessageDigest md=MessageDigest.getInstance("SHA-256");
   byte[] h=md.digest(key.getBytes("UTF-8"));
   StringBuilder b=new StringBuilder();
   for(byte x:h)b.append(String.format("%02x",x));
   return b.toString();}
  catch(Exception e){
   return Integer.toHexString(key.hashCode());}}
 private static boolean persistentExists(Spec s){
  File d=dir();if(d==null)return false;
  String name=hash(s.key);
  return new File(d,name+".webp").exists()
   ||new File(d,name+".png").exists();}
 private static Result readPersistent(Spec s){
  File d=dir();if(d==null)return null;
  String name=hash(s.key);
  for(String ext:new String[]{".webp",".png"}){
   File f=new File(d,name+ext);
   if(!f.exists()||f.length()==0)continue;
   Bitmap b=null;
   try{b=BitmapFactory.decodeFile(f.getAbsolutePath());}
   catch(Throwable ignored){}
   if(b!=null&&b.getWidth()==s.width
     &&b.getHeight()==s.totalH){
    if(System.currentTimeMillis()-f.lastModified()>86400000L)
     f.setLastModified(System.currentTimeMillis());
    return new Result(s.key,b,readMeta(d,name),true,
     s.width,s.totalH);}
   if(b!=null)b.recycle();
   f.delete(); // corrompida/dimensao errada: remonta
   new File(d,name+".meta").delete();}
  return null;}
 private static int[] readMeta(File d,String name){
  try{
   File f=new File(d,name+".meta");
   if(!f.exists())return null;
   byte[] buf=new byte[(int)Math.min(256,f.length())];
   FileInputStream in=new FileInputStream(f);
   int n=in.read(buf);in.close();
   if(n<=0)return null;
   String[] parts=new String(buf,0,n,"UTF-8").trim()
    .split(",");
   if(parts.length<3)return null;
   return new int[]{Integer.parseInt(parts[0]),
    Integer.parseInt(parts[1]),Integer.parseInt(parts[2])};
  }catch(Exception e){return null;}}
 private static void writePersistent(Spec s,Result r){
  File d=dir();
  if(d==null||r.bitmap==null||r.bitmap.isRecycled())return;
  if(r.bitmap.getWidth()!=s.width
    ||r.bitmap.getHeight()!=s.totalH)return; // meia-res: nao
  String name=hash(s.key);
  boolean webp=Build.VERSION.SDK_INT>=30;
  File out=new File(d,name+(webp?".webp":".png"));
  if(!out.exists()){
   File tmp=new File(d,out.getName()+"."
    +System.nanoTime()+".tmp");
   try{
    FileOutputStream os=new FileOutputStream(tmp);
    // SEM PERDA: a cena exata da tela, sem recompressao.
    boolean ok=webp?r.bitmap.compress(
      Bitmap.CompressFormat.WEBP_LOSSLESS,20,os)
     :r.bitmap.compress(Bitmap.CompressFormat.PNG,100,os);
    os.close();
    if(!ok||!tmp.renameTo(out))tmp.delete();
   }catch(Exception e){tmp.delete();}}
  if(r.waveColors!=null&&r.waveColors.length>=3){
   try{
    FileOutputStream os=new FileOutputStream(
     new File(d,name+".meta"));
    os.write((r.waveColors[0]+","+r.waveColors[1]+","
     +r.waveColors[2]).getBytes("UTF-8"));
    os.close();
   }catch(Exception ignored){}}
  prune(d,name);}
 private static void prune(File d,String keepName){
  try{
   File[] files=d.listFiles();if(files==null)return;
   List<File> imgs=new ArrayList<>();long total=0;
   for(File f:files){
    if(f.getName().endsWith(".tmp")){
     if(System.currentTimeMillis()-f.lastModified()>3600000L)
      f.delete();
     continue;}
    if(f.getName().endsWith(".webp")
      ||f.getName().endsWith(".png")){
     imgs.add(f);total+=f.length();}}
   if(imgs.size()<=DISK_FILES&&total<=DISK_CAP)return;
   imgs.sort(Comparator.comparingLong(File::lastModified));
   int count=imgs.size();
   for(File f:imgs){
    if(count<=DISK_FILES&&total<=DISK_CAP)break;
    if(f.getName().startsWith(keepName))continue;
    total-=f.length();count--;
    String base=f.getName().substring(
     0,f.getName().lastIndexOf('.'));
    f.delete();new File(d,base+".meta").delete();}
  }catch(Exception ignored){}}
}
