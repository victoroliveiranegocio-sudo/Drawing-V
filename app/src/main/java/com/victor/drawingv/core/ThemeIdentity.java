package com.victor.drawingv.core;
import android.content.Context;
import android.graphics.*;
import java.io.InputStream;

/**
 * Identidades visuais dos temas claro/escuro (1.83; fundos e
 * grading refeitos na 2.06, imagens aprovadas por ele):
 *  - CLARO: azul palido (assets/fundo-claro.jpg.b64);
 *    textos PRETOS.
 *  - ESCURO: teal escuro (assets/fundo-escuro.jpg.b64);
 *    textos BRANCOS.
 * As imagens sao o fundo predominante quando claro/escuro e o
 * tema ATIVO (seis temas exclusivos): a foto propria
 * guardada so predomina no Tema do usuario, e o grading segue
 * o tema ativo (ButtonColors modo fundo). O grading geral
 * (botoes/icones/menus/janelas/cartoes/destaques) nasce destas
 * paletas, amostradas das imagens novas. Atualizacao TOTAL:
 * nenhum lugar do app usa cor de tema fora daqui/Theme/
 * ButtonColors. Os temas fosco (2.04/2.05) seguem intactos
 * abaixo: branco frio e azul profundo sem roxo.
 */
public final class ThemeIdentity{
 private ThemeIdentity(){}
 public static final String ASSET_LIGHT="fundo-claro.jpg.b64";
 public static final String ASSET_DARK="fundo-escuro.jpg.b64";
 public static final String ASSET_LIGHT_FOSCO="fundo-claro-fosco.webp.b64";
 public static final String ASSET_DARK_FOSCO="fundo-escuro-fosco.webp.b64";
 // 2.05 grading fosco total (aprovado): CLARO FOSCO branco
 // frio fosco, textos grafite-azulados definidos sem brilho
 // duro; ESCURO FOSCO preto/azul profundo de verdade (base
 // azul-noite, luz fria, sombra azul-noite), SEM roxo
 // mandando — a 2.04 nasceu preto neutro (#0A0B0C) com o
 // roxo antigo vazando em acentos/janelas/cartoes.
 public static final int BG_LIGHT_FOSCO=0xFFF1F4F7,TEXT_LIGHT_FOSCO=0xFF20262E,SUB_LIGHT_FOSCO=0xFF556270,CARD_LIGHT_FOSCO=0xCCF8FAFB,GLASS_LIGHT_FOSCO=0xB3F5F8FA;
 public static final int BG_DARK_FOSCO=0xFF050A14,TEXT_DARK_FOSCO=0xFFE9EEF4,SUB_DARK_FOSCO=0xFFA9B8C8,CARD_DARK_FOSCO=0xCC101B2A,GLASS_DARK_FOSCO=0xB3101B2A;
 // Acentos foscos: azul/rosa/teal dessaturados (tecido, nao
 // neon nem violeta); claro aprofundado p/ leitura sobre o
 // branco frio, escuro pastel frio sobre o azul-noite.
 public static final int[] PALETTE_LIGHT_FOSCO={0xFF466B8F,0xFFAE5568,0xFF37806F};
 public static final int[] PALETTE_DARK_FOSCO={0xFF8FB4D9,0xFFE08AA0,0xFF7FC9BB};
 // 2.06: bases amostradas das imagens novas dele (claro
 // azul palido, escuro teal escuro); textos preto/branco
 // de sempre. So o bloco claro/escuro muda: fosco intacto.
 public static final int BG_LIGHT=0xFFE8EEF5;   // azul palido
 public static final int BG_DARK=0xFF0E1B20;    // teal escuro
 public static final int TEXT_LIGHT=0xFF000000; // preto (pedido dele)
 public static final int TEXT_DARK=0xFFFFFFFF;  // branco (pedido dele)
 public static final int SUB_LIGHT=0xFF33475E;  // azul-ardosia
 public static final int SUB_DARK=0xFFC7D8DC;   // teal palido
 public static final int CARD_LIGHT=0xCCF4F8FB;
 public static final int CARD_DARK=0xCC162E36;
 public static final int GLASS_LIGHT=0xB3EFF5FA;
 public static final int GLASS_DARK=0xB3162E36;
 // Acentos/botoes 2.06: azul/rosa/teal no claro; teal,
 // azul e menta no escuro (sem o roxo/violeta antigo).
 public static final int[] PALETTE_LIGHT=
  {0xFF1D6FA5,0xFFC24F7C,0xFF0E7C6B};
 public static final int[] PALETTE_DARK=
  {0xFF45C4B0,0xFF6FB7E8,0xFF9AD1C8};
 public static int bg(boolean dark){return dark?BG_DARK:BG_LIGHT;}
 public static int[] palette(boolean dark){
  return (dark?PALETTE_DARK:PALETTE_LIGHT).clone();}
 /** 2.05: paleta do tema ATIVO — nos modos fosco e a paleta
  *  fosco (antes definida e nunca usada: acento/botao caiam
  *  no roxo do claro/escuro antigo); fora deles, a de sempre. */
 public static int[] paletteForMode(String mode,boolean dark){
  if(ThemeModes.CLARO_FOSCO.equals(mode))
   return PALETTE_LIGHT_FOSCO.clone();
  if(ThemeModes.ESCURO_FOSCO.equals(mode))
   return PALETTE_DARK_FOSCO.clone();
  return palette(dark);}
 public static int bgForMode(String mode,boolean dark){
  if(ThemeModes.CLARO_FOSCO.equals(mode))return BG_LIGHT_FOSCO;
  if(ThemeModes.ESCURO_FOSCO.equals(mode))return BG_DARK_FOSCO;
  return bg(dark);}
 public static String asset(boolean dark){
  return dark?ASSET_DARK:ASSET_LIGHT;}

 private static Bitmap cachedLight,cachedDark,cachedLightFosco,cachedDarkFosco;
 private static Bitmap weaveLight,weaveDark;
 static{ActionNet.registerCache("theme-identity",level->{
  cachedLight=null;cachedDark=null;cachedLightFosco=null;cachedDarkFosco=null;
  weaveLight=null;weaveDark=null;});}
 /** 2.05 estampa no tecido: trama procedural (plain weave)
  *  desenhada uma vez num tile pequeno em cache e repetida
  *  por shader — sem asset novo, sem blur por quadro. Luz
  *  fria no fio que passa por cima, sombra azul-noite (ou
  *  cinza-azulada no claro) no que passa por baixo, com
  *  ruido de fibra deterministico: a foto vira impresso
  *  gasto no tecido, nao imagem colada por cima dele. */
 public static Bitmap weaveTile(boolean dark){
  Bitmap hit=dark?weaveDark:weaveLight;
  if(hit!=null&&!hit.isRecycled())return hit;
  int n=96,thread=6;
  int[] px=new int[n*n];
  for(int y=0;y<n;y++)for(int x=0;x<n;x++){
   boolean over=((x/thread)+(y/thread))%2==0;
   float u=((over?y:x)%thread)/(float)(thread-1); // 0..1 no fio
   float cyl=(float)Math.sin(u*Math.PI);          // volume do fio
   int h=(x*374761393+y*668265263)^((x^y)*1274126177);
   float fiber=((h>>>13)&255)/255f-0.5f;          // fibra
   float v=(over?1f:-1f)*(0.25f+0.75f*cyl)+fiber*0.35f;
   int a=Math.min(72,Math.round(Math.abs(v)*72f));
   px[y*n+x]=v>=0
    ?Color.argb(a,dark?190:255,dark?215:255,dark?240:255)
    :Color.argb(a,dark?1:70,dark?4:92,dark?12:118);}
  Bitmap tile=Bitmap.createBitmap(px,n,n,Bitmap.Config.ARGB_8888);
  if(dark)weaveDark=tile;else weaveLight=tile;
  return tile;}
 /** Veu fosco + trama sobre o retangulo da imagem (dentro
  *  da camada dela, antes da mascara de dissolucao: a
  *  estampa dissolve junto, sem corte duro). */
 public static void drawStamp(Canvas cv,RectF r,boolean dark){
  Paint veil=new Paint();
  veil.setColor(dark?0x1A050A14:0x16F1F4F7);
  cv.drawRect(r,veil);
  Paint weave=new Paint(Paint.FILTER_BITMAP_FLAG);
  weave.setAlpha(dark?170:150);
  weave.setShader(new BitmapShader(weaveTile(dark),
   Shader.TileMode.REPEAT,Shader.TileMode.REPEAT));
  cv.drawRect(r,weave);}
 public static boolean foscoMode(String m){return ThemeModes.fosco(m);}
 public static String assetForMode(String m,boolean dark){return ThemeModes.CLARO_FOSCO.equals(m)?ASSET_LIGHT_FOSCO:ThemeModes.ESCURO_FOSCO.equals(m)?ASSET_DARK_FOSCO:asset(dark);}
 public static String stampForMode(String m,boolean dark){return ThemeModes.fosco(m)?"tema:"+m+"|g205":stampFor(dark);} // g205: grading 2.05, preparado da 2.04 nao reaproveita
 public static Bitmap cachedForMode(String m,boolean dark){return ThemeModes.CLARO_FOSCO.equals(m)?cachedLightFosco:ThemeModes.ESCURO_FOSCO.equals(m)?cachedDarkFosco:dark?cachedDark:cachedLight;}
 public static Bitmap decodeForModeSync(Context c,String m,boolean dark){if(!ThemeModes.fosco(m))return decodeBackgroundSync(c,dark);Bitmap hit=cachedForMode(m,dark);if(hit!=null)return hit;Bitmap b=null;try(InputStream in=c.getApplicationContext().getAssets().open(assetForMode(m,dark))){java.io.ByteArrayOutputStream txt=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)txt.write(buf,0,n);byte[] img=android.util.Base64.decode(txt.toByteArray(),android.util.Base64.DEFAULT);b=BitmapFactory.decodeByteArray(img,0,img.length);}catch(Exception ignored){}if(b!=null){if(ThemeModes.CLARO_FOSCO.equals(m))cachedLightFosco=b;else cachedDarkFosco=b;}return b;}
 public static void loadPreparedMode(Context c,String m,boolean dark,Theme t,java.util.function.Consumer<Bitmap> cb){if(!ThemeModes.fosco(m)){loadPrepared(c,dark,t,cb);return;}final String stamp=stampForMode(m,dark);Bitmap hit=Depth.prepared(stamp,t,true);if(hit!=null){cb.accept(hit);return;}final Context app=c.getApplicationContext();ActionNet.interactive("identity-prepared:"+stamp+"|"+t.depth,()->{Bitmap out=prepareMode(app,m,dark,t);ActionNet.ui(null,()->cb.accept(out));});}
 /** Theme ajustado ao modo ALVO (2.05): a chave do fundo
  *  preparado inclui dark/profundidade; preparar outro modo
  *  com o Theme ativo guardava sob a chave errada e a troca
  *  de tema nao achava o fundo pronto no mesmo quadro. */
 static Theme themeForMode(Theme t,String m,boolean dark){
  if(t.mode.equals(m)&&t.dark==dark)return t;
  Theme c=new Theme(t);c.mode=m;c.dark=dark;
  c.fosco=ThemeModes.fosco(m);
  c.renaissance=ThemeModes.RENASCIMENTO.equals(m);
  c.userTheme=ThemeModes.USUARIO.equals(m);return c;}
 static Bitmap prepareMode(Context app,String m,boolean dark,Theme t){Theme tm=themeForMode(t,m,dark);String stamp=stampForMode(m,dark);Bitmap hit=Depth.prepared(stamp,tm,true);if(hit!=null)return hit;Bitmap disk=Depth.loadDisk(app,stamp,tm,true);if(disk!=null)return disk;Bitmap src=decodeForModeSync(app,m,dark);if(src==null)return null;Bitmap out=Depth.prepareSync(stamp,src,tm,true);if(out!=null)Depth.storeDisk(app,stamp,tm,true,out);return out;}
 /** Fundo do tema decodificado fora da UI (cache por modo);
  *  devolve ja se estiver em memoria, senao chama de volta. */
 public static void loadBackground(Context c,boolean dark,
  java.util.function.Consumer<Bitmap> cb){
  Bitmap hit=dark?cachedDark:cachedLight;
  if(hit!=null){cb.accept(hit);return;}
  final Context app=c.getApplicationContext();
  ActionNet.interactive("identity:"+(dark?"escuro":"claro"),()->{
   Bitmap out=decodeBackgroundSync(app,dark);
   ActionNet.ui(null,()->cb.accept(out));
  });
 }
 public static Bitmap cachedLight(){return cachedLight;}
 public static Bitmap cachedDark(){return cachedDark;}
 public static String stampFor(boolean dark){
  // 2.06 |g206: fundo claro/escuro novo nao reaproveita o
  // preparado em disco do fundo antigo (precedente |g205).
  return dark?"tema:escuro|g206":"tema:claro|g206";}
 /** 1.98: fundo final preparado (Depth) da identidade,
  *  disco -> decode -> render, fora da UI prioritaria. */
 public static void loadPrepared(Context c,boolean dark,
   Theme t,java.util.function.Consumer<Bitmap> cb){
  final String stamp=stampFor(dark);
  Bitmap hit=Depth.prepared(stamp,t,true);
  if(hit!=null){cb.accept(hit);return;}
  final Context app=c.getApplicationContext();
  ActionNet.interactive("identity-prepared:"+stamp+"|"+t.depth,()->{
   Bitmap out=prepareOne(app,dark,t);
   ActionNet.ui(null,()->cb.accept(out));});}
 static Bitmap prepareOne(Context app,boolean dark,Theme t){
  Theme tm=themeForMode(t,dark?ThemeModes.ESCURO
   :ThemeModes.CLARO,dark);
  String stamp=stampFor(dark);
  Bitmap hit=Depth.prepared(stamp,tm,true);
  if(hit!=null)return hit;
  Bitmap disk=Depth.loadDisk(app,stamp,tm,true);
  if(disk!=null)return disk;
  Bitmap src=decodeBackgroundSync(app,dark);
  if(src==null)return null;
  Bitmap out=Depth.prepareSync(stamp,src,tm,true);
  if(out!=null)Depth.storeDisk(app,stamp,tm,true,out);
  return out;}
 /** Pre-carrega os fundos preparados de claro, escuro,
  *  claro-fosco E escuro-fosco (2.05: o fosco entrava sem
  *  preload e o fundo surgia depois da troca): trocar de
  *  tema nasce pronto no mesmo quadro, sem fundo surgindo
  *  depois. Ordem: o ativo, o par dele e o outro par. Fora
  *  da UI, na lane IO; ja preparado responde do cache. */
 public static void preloadBoth(Context c,Theme t){
  if(c==null||t==null)return;
  final Context app=c.getApplicationContext();
  final String active=t.mode;
  ActionNet.io("identity-preload:"+t.depth+"|"+t.bgSharpness,()->{
   String[] order=ThemeModes.CLARO_FOSCO.equals(active)
    ?new String[]{ThemeModes.CLARO_FOSCO,ThemeModes.ESCURO_FOSCO,
      ThemeModes.CLARO,ThemeModes.ESCURO}
    :ThemeModes.ESCURO_FOSCO.equals(active)
    ?new String[]{ThemeModes.ESCURO_FOSCO,ThemeModes.CLARO_FOSCO,
      ThemeModes.ESCURO,ThemeModes.CLARO}
    :ThemeModes.ESCURO.equals(active)
    ?new String[]{ThemeModes.ESCURO,ThemeModes.CLARO,
      ThemeModes.ESCURO_FOSCO,ThemeModes.CLARO_FOSCO}
    :new String[]{ThemeModes.CLARO,ThemeModes.ESCURO,
      ThemeModes.CLARO_FOSCO,ThemeModes.ESCURO_FOSCO};
   for(String m:order){
    boolean d=ThemeModes.ESCURO.equals(m)
     ||ThemeModes.ESCURO_FOSCO.equals(m);
    if(ThemeModes.fosco(m))prepareMode(app,m,d,t);
    else prepareOne(app,d,t);}});}
 /** 1.95: decode sincrono p/ a montagem da composta unica
  *  (ja fora da UI); mesmo cache por modo. */
 public static Bitmap decodeBackgroundSync(Context c,
   boolean dark){
  Bitmap hit=dark?cachedDark:cachedLight;
  if(hit!=null)return hit;
  Bitmap b=null;
  // Imagens viajam em base64 (repositorio/push so aceita texto,
  // mesmo caminho dos icones launcher).
  try(InputStream in=c.getApplicationContext().getAssets()
      .open(asset(dark))){
   java.io.ByteArrayOutputStream txt=
    new java.io.ByteArrayOutputStream();
   byte[] buf=new byte[8192];int n;
   while((n=in.read(buf))>0)txt.write(buf,0,n);
   byte[] jpg=android.util.Base64.decode(txt.toByteArray(),
    android.util.Base64.DEFAULT);
   b=BitmapFactory.decodeByteArray(jpg,0,jpg.length);
  }catch(Exception ignored){}
  if(b!=null){if(dark)cachedDark=b;else cachedLight=b;}
  return b;
 }
}
