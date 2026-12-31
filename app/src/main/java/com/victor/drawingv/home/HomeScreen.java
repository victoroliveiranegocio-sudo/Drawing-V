package com.victor.drawingv.home;
/** Tela inicial limpa: composta unica (fundo do tema ativo +
 *  capa + inferior fundidos, 1.95) com ondas, foto de perfil,
 *  nome/foco e data/objetivo por cima, interativos e nitidos. */
import android.content.*;import android.graphics.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.text.*;import java.util.*;
public class HomeScreen{
 // Capa grande, proporcional a tela do aparelho.
 static final float COVER_SCREEN_FRACTION=0.54f;
 /** 1.82/1.94: foto de perfil pelo caminho hi-res de
  *  exibicao (sem teto de miniatura nem cache recomprimido);
  *  em cache, entrega sincrona durante a construcao. */
 static void loadHiAsync(View target,String path,int max,
   java.util.function.BiConsumer<Bitmap,Boolean> done){
  if(path==null||path.isEmpty())return;
  boolean cached=ImageLoader.cachedHiRes(path,max)!=null;
  ImageLoader.loadDisplayFor(target,path,max,
   bmp->{if(bmp!=null)done.accept(bmp,cached);});
 }
 /** 1.95: ordem de surgimento garantida na abertura do
  *  processo, ANTES de montar fundo/pagina e do primeiro
  *  quadro: primeiro a composta unica pronta (um decode do
  *  cache persistente sem perda), depois a foto de perfil
  *  pronta do cache dela. A primeira tela nasce com a cena
  *  final — nunca fundo de tema nao ativo, nunca capa/
  *  inferior chegando depois, nunca perfil roxo. Sem cache
  *  da composta, a montagem comeca ja fora da UI e a inicial
  *  segura no neutro do tema ativo ate ela ficar pronta. */
 public static void preload(Store st){
  if(st==null)return;
  HomeComposite.preload(st.ctx,st,new Theme(st));
  if(ImageLoader.preloadDisplaySync(st.s("profile",""),
      ImageLoader.PROFILE_MAX)==null)
   ImageLoader.preloadDisplay(st.s("profile",""),
    ImageLoader.PROFILE_MAX);
 }
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  // Cena pre-montada: geometria/chave da composta; pronta em
  // memoria ou decodificada agora do cache persistente (antes
  // de apresentar). Mudou algo: a antiga fica ate a nova
  // pronta (troca atomica pelo listener). Nunca existiu:
  // segura no neutro do tema ativo, sem camada intermediaria.
  HomeComposite.Spec spec=HomeComposite.spec(c,st,t);
  HomeComposite.Result scene=HomeComposite.ensureSync(c,spec);
  int heroH=spec.heroH,wavesH=spec.wavesH;
  LinearLayout col=Ui.col(c);
  col.setPadding(0,0,0,0);
  FrameLayout stage=new FrameLayout(c);
  // Fundo neutro do tema ATIVO enquanto a composta monta
  // (primeira vez/cache limpo): placeholder coerente, nunca
  // fundo Renascimento nem camada de outro tema.
  stage.setBackgroundColor(t.bg());
  ImageView composite=new ImageView(c);
  composite.setScaleType(ImageView.ScaleType.FIT_XY);
  composite.setContentDescription("Cena da tela inicial");
  if(scene!=null)composite.setImageBitmap(scene.bitmap);
  stage.addView(composite,
   new FrameLayout.LayoutParams(-1,spec.totalH));
  // 1.96 (pedido dele, repetido): segurar na capa/inferior
  // da inicial NAO abre menu de arquivo (homelower...,
  // girar/deletar/compartilhar). A configuracao de capa,
  // inferior e gradiente mora em Temas > Inicio (capa:
  // trocar/remover; inferior: trocar/remover/gradiente;
  // nitidez no Tema do usuario). Tocar tambem nao abre nada:
  // a cena e so ambientacao, sem zona de toque propria.
  // Nome do app no canto superior esquerdo, sobre a capa, com
  // veu em gradiente transparente no topo p/ ler na foto.
  View topScrim=new View(c);
  topScrim.setBackground(
   new android.graphics.drawable.GradientDrawable(
    android.graphics.drawable.GradientDrawable
     .Orientation.TOP_BOTTOM,
    // 2.05 fosco: veu frio do tecido (azul-noite/branco
    // frio), nao preto/branco duros sobre a estampa.
    new int[]{t.fosco?(t.dark?0x59050A14:0x59F1F4F7)
     :t.dark?0x59000000:0x59FFFFFF,0x00000000}));
  stage.addView(topScrim,new FrameLayout.LayoutParams(
   -1,Math.round(heroH*0.22f),Gravity.TOP));
  TextView appName=Ui.text(c,t,"DRAWING V",17,true);
  appName.setLetterSpacing(0.22f);
  appName.setPadding(0,0,0,0);
  FrameLayout.LayoutParams an=new FrameLayout.LayoutParams(
   -2,-2,Gravity.TOP|Gravity.START);
  an.setMargins(40,88,0,0);stage.addView(appName,an);
  // Versao do app no canto superior direito, lida do app.
  TextView appVersion=Ui.text(c,t,version(c),15,true);
  appVersion.setPadding(0,0,0,0);
  FrameLayout.LayoutParams av=new FrameLayout.LayoutParams(
   -2,-2,Gravity.TOP|Gravity.END);
  av.setMargins(0,88,40,0);stage.addView(appVersion,av);
  // Ondas desfocadas animadas atras do perfil, cores nascidas
  // na montagem da composta (foto do Tema do usuario, senao a
  // capa — 1.93): nao chegam depois mudando a onda. Enquanto
  // a cena monta, ondas esperam invisiveis com ela.
  CoverWaves waves=new CoverWaves(c,t,
   scene!=null?scene.waveColors:null);
  if(scene==null)waves.setVisibility(View.INVISIBLE);
  FrameLayout.LayoutParams wlp=new FrameLayout.LayoutParams(
   -1,Math.round(wavesH*1.45f),Gravity.TOP);
  wlp.topMargin=heroH-Math.round(wavesH*1.45f);
  stage.addView(waves,wlp);
  // Foto de perfil configuravel (1.70), nitida e opaca na
  // frente (1.71). Com foto escolhida mas ainda decodificando
  // (sem cache), segura invisivel: nunca o glifo roxo
  // intermediario do video da 1.94.
  ProfilePhotoView prof=new ProfilePhotoView(c);
  prof.configure(t);
  String profilePath=st.s("profile","");
  boolean hasProfile=!profilePath.isEmpty()
   &&new java.io.File(profilePath).exists();
  if(hasProfile&&ImageLoader.cachedHiRes(profilePath,
      ImageLoader.PROFILE_MAX)==null)
   prof.setVisibility(View.INVISIBLE);
  loadHiAsync(prof,profilePath,ImageLoader.PROFILE_MAX,
   (bmp,cached)->{prof.setImageBitmap(bmp);
    prof.setVisibility(View.VISIBLE);});
  int profH=Math.round(260*t.profileSize/100f);
  int profW=ProfilePhotoView.widthFor(t.profileShape,profH);
  FrameLayout.LayoutParams pl=new FrameLayout.LayoutParams(
   profW,profH,Gravity.TOP|Gravity.START);
  pl.setMargins(40,heroH-Math.round(wavesH*0.22f)-profH,0,0);
  stage.addView(prof,pl);
  ImageActions.attach(h,prof,profilePath,"profile");
  // Nome do usuario ao lado da foto, sobre as ondas.
  LinearLayout userBox=Ui.col(c);userBox.setPadding(0,0,0,0);
  TextView userName=Ui.text(c,t,
   st.s("name","Victor Oliveira"),28,true);
  userBox.addView(userName);
  TextView userFocus=Ui.sub(c,t,st.s("focus",
   "Dominar gestual e desenho de imaginação"));
  userBox.addView(userFocus);
  // Mede p/ encostar a base na mesma linha do perfil, como
  // o Gravity.BOTTOM do hero antigo fazia.
  int ubW=Math.max(1,spec.width-(40+profW+24)-36);
  userBox.measure(
   View.MeasureSpec.makeMeasureSpec(ubW,
    View.MeasureSpec.EXACTLY),
   View.MeasureSpec.makeMeasureSpec(0,
    View.MeasureSpec.UNSPECIFIED));
  FrameLayout.LayoutParams ub=new FrameLayout.LayoutParams(
   ubW,-2,Gravity.TOP|Gravity.START);
  ub.setMargins(40+profW+24,
   heroH-Math.round(wavesH*0.22f)
    -userBox.getMeasuredHeight(),0,0);
  stage.addView(userBox,ub);
  prof.setAlpha(1f);prof.bringToFront();
  // Data/objetivo na mesma posicao de sempre (logo abaixo do
  // hero, sobre a dissolucao da inferior), textos finais ja
  // na primeira tela mesmo segurando no neutro.
  LinearLayout info=Ui.col(c);info.setPadding(36,10,36,0);
  TextView dateView=Ui.sub(c,t,dateText());
  info.addView(dateView);
  android.os.Handler dateHandler=
   new android.os.Handler(android.os.Looper.getMainLooper());
  Runnable[] dateTick={null};
  dateTick[0]=()->{
   if(!dateView.isAttachedToWindow())return;
   if(dateView.isShown())dateView.setText(dateText());
   dateHandler.postDelayed(dateTick[0],20000);};
  col.addOnAttachStateChangeListener(
   new View.OnAttachStateChangeListener(){
    public void onViewAttachedToWindow(View v){
     dateHandler.removeCallbacks(dateTick[0]);
     dateTick[0].run();}
    public void onViewDetachedFromWindow(View v){
     dateHandler.removeCallbacks(dateTick[0]);}});
  info.addView(Ui.text(c,t,
   "Objetivo: "+st.s("goal","Estudar desenho todos os dias"),
   16,false));
  FrameLayout.LayoutParams ilp=new FrameLayout.LayoutParams(
   -1,spec.infoH,Gravity.TOP);
  ilp.topMargin=heroH;
  stage.addView(info,ilp);
  // Remontagem pronta: troca atomica da cena inteira (e das
  // cores das ondas), sem salto. Listener preso a vista pela
  // tag p/ viver enquanto a inicial retida viver.
  String[] curKey={spec.key};
  HomeComposite.Listener listener=r->{
   if(!curKey[0].equals(r.key))return;
   composite.setImageBitmap(r.bitmap);
   // 1.96: cena remontada p/ a janela real medida: palco e
   // imagem acompanham a altura exata dela (base na base).
   if(r.totalH>0&&composite.getLayoutParams()!=null
       &&composite.getLayoutParams().height!=r.totalH){
    composite.getLayoutParams().height=r.totalH;
    composite.requestLayout();
    if(stage.getLayoutParams()!=null){
     stage.getLayoutParams().height=r.totalH;
     stage.requestLayout();}}
   if(r.waveColors!=null)waves.setWaveColors(r.waveColors);
   waves.setVisibility(View.VISIBLE);};
  stage.setTag(listener);
  HomeComposite.register(listener);
  HomeComposite.Result done=HomeComposite.readyFor(spec);
  if(done!=null)listener.onReady(done);
  col.addView(stage,new LinearLayout.LayoutParams(
   -1,spec.totalH));
  View scroll=Ui.scroll(c,col);
  // 1.96: janela real medida no layout manda na geometria
  // (a vista antiga crescia ate a base dela, 1.55); se o
  // bounds pre-layout divergir, remonta e troca inteira.
  scroll.addOnLayoutChangeListener(
   (v,l,top,r,b,ol,ot,or,ob)->{
    int w=r-l,hh=b-top;
    if(w<=0||hh<=0)return;
    HomeComposite.viewportChanged(c,st,t,w,hh);
    curKey[0]=HomeComposite.spec(c,st,t).key;});
  return scroll;
 }
 static String dateText(){
  return new SimpleDateFormat("EEEE, d 'de' MMMM • HH:mm",
   new Locale("pt","BR")).format(new Date());}
 static String version(Context c){try{return c.getPackageManager()
  .getPackageInfo(c.getPackageName(),0).versionName;}catch(Exception e){return "";}}
}
