package com.victor.drawingv.core;
import android.content.Context;
import android.graphics.*;
import java.io.InputStream;

/**
 * Identidades visuais dos temas claro/escuro (1.83, imagens dele):
 *  - CLARO: branco com manchas suaves rosa pastel e azul/violeta
 *    pastel (assets/fundo-claro.jpg.b64); textos PRETOS.
 *  - ESCURO: roxo profundo sobre preto, brilho violeta central
 *    (assets/fundo-escuro.jpg.b64); textos BRANCOS.
 * As imagens sao o fundo predominante quando claro/escuro e o
 * tema ATIVO (1.93, quatro temas exclusivos): a foto propria
 * guardada so predomina no Tema do usuario, e o grading segue
 * o tema ativo (ButtonColors modo fundo). O grading geral
 * (botoes/icones/menus/janelas/cartoes/destaques) nasce destas
 * paletas, amostradas das imagens e aprofundadas so o bastante
 * p/ contraste de botao (texto do modo ja contrasta: preto sobre
 * a mancha azul mais forte = 8:1; branco sobre o brilho roxo
 * central = 9,6:1). Atualizacao TOTAL: nenhum lugar do app usa
 * cor de tema fora daqui/Theme/ButtonColors.
 */
public final class ThemeIdentity{
 private ThemeIdentity(){}
 public static final String ASSET_LIGHT="fundo-claro.jpg.b64";
 public static final String ASSET_DARK="fundo-escuro.jpg.b64";
 public static final String ASSET_LIGHT_FOSCO="fundo-claro-fosco.webp.b64";
 public static final String ASSET_DARK_FOSCO="fundo-escuro-fosco.webp.b64";
 public static final int BG_LIGHT_FOSCO=0xFFF2F4F6,TEXT_LIGHT_FOSCO=0xFF23282E,SUB_LIGHT_FOSCO=0xFF5A636E,CARD_LIGHT_FOSCO=0xCCF7F9FA,GLASS_LIGHT_FOSCO=0xB3F4F7F8;
 public static final int BG_DARK_FOSCO=0xFF0A0B0C,TEXT_DARK_FOSCO=0xFFF2F4F5,SUB_DARK_FOSCO=0xFFB9C0C6,CARD_DARK_FOSCO=0xCC17191B,GLASS_DARK_FOSCO=0xB317191B;
 public static final int[] PALETTE_LIGHT_FOSCO={0xFF5B7C99,0xFFC46A7A,0xFF4E9A8F};
 public static final int[] PALETTE_DARK_FOSCO={0xFF8FB4D9,0xFFE08AA0,0xFF7FC9BB};
 // Bases amostradas das imagens dele.
 public static final int BG_LIGHT=0xFFFBF7FF;   // branco lavanda
 public static final int BG_DARK=0xFF0D0218;    // preto roxo
 public static final int TEXT_LIGHT=0xFF000000; // preto (pedido dele)
 public static final int TEXT_DARK=0xFFFFFFFF;  // branco (pedido dele)
 public static final int SUB_LIGHT=0xFF3A2E4F;  // violeta escuro
 public static final int SUB_DARK=0xFFE4D8F5;   // lavanda clara
 public static final int CARD_LIGHT=0xCCFFFBFF;
 public static final int CARD_DARK=0xCC1D0A38;
 public static final int GLASS_LIGHT=0xB3FDF4FF;
 public static final int GLASS_DARK=0xB31D0A38;
 // Acentos/botoes: rosa e azul/violeta pastel aprofundados (claro);
 // violeta, magenta-violeta e azul-violeta do brilho (escuro).
 public static final int[] PALETTE_LIGHT=
  {0xFF5B54D6,0xFFC24FA6,0xFF7C4DE0};
 public static final int[] PALETTE_DARK=
  {0xFFB07CFF,0xFFC86BFF,0xFF7C8CFF};
 public static int bg(boolean dark){return dark?BG_DARK:BG_LIGHT;}
 public static int[] palette(boolean dark){
  return (dark?PALETTE_DARK:PALETTE_LIGHT).clone();}
 public static String asset(boolean dark){
  return dark?ASSET_DARK:ASSET_LIGHT;}

 private static Bitmap cachedLight,cachedDark,cachedLightFosco,cachedDarkFosco;
 static{ActionNet.registerCache("theme-identity",level->{
  cachedLight=null;cachedDark=null;cachedLightFosco=null;cachedDarkFosco=null;});}
 public static boolean foscoMode(String m){return ThemeModes.fosco(m);}
 public static String assetForMode(String m,boolean dark){return ThemeModes.CLARO_FOSCO.equals(m)?ASSET_LIGHT_FOSCO:ThemeModes.ESCURO_FOSCO.equals(m)?ASSET_DARK_FOSCO:asset(dark);}
 public static String stampForMode(String m,boolean dark){return ThemeModes.fosco(m)?"tema:"+m:stampFor(dark);}
 public static Bitmap cachedForMode(String m,boolean dark){return ThemeModes.CLARO_FOSCO.equals(m)?cachedLightFosco:ThemeModes.ESCURO_FOSCO.equals(m)?cachedDarkFosco:dark?cachedDark:cachedLight;}
 public static Bitmap decodeForModeSync(Context c,String m,boolean dark){if(!ThemeModes.fosco(m))return decodeBackgroundSync(c,dark);Bitmap hit=cachedForMode(m,dark);if(hit!=null)return hit;Bitmap b=null;try(InputStream in=c.getApplicationContext().getAssets().open(assetForMode(m,dark))){java.io.ByteArrayOutputStream txt=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)txt.write(buf,0,n);byte[] img=android.util.Base64.decode(txt.toByteArray(),android.util.Base64.DEFAULT);b=BitmapFactory.decodeByteArray(img,0,img.length);}catch(Exception ignored){}if(b!=null){if(ThemeModes.CLARO_FOSCO.equals(m))cachedLightFosco=b;else cachedDarkFosco=b;}return b;}
 public static void loadPreparedMode(Context c,String m,boolean dark,Theme t,java.util.function.Consumer<Bitmap> cb){if(!ThemeModes.fosco(m)){loadPrepared(c,dark,t,cb);return;}final String stamp=stampForMode(m,dark);Bitmap hit=Depth.prepared(stamp,t,true);if(hit!=null){cb.accept(hit);return;}final Context app=c.getApplicationContext();ActionNet.interactive("identity-prepared:"+stamp+"|"+t.depth,()->{Bitmap out=prepareMode(app,m,dark,t);ActionNet.ui(null,()->cb.accept(out));});}
 static Bitmap prepareMode(Context app,String m,boolean dark,Theme t){String stamp=stampForMode(m,dark);Bitmap hit=Depth.prepared(stamp,t,true);if(hit!=null)return hit;Bitmap disk=Depth.loadDisk(app,stamp,t,true);if(disk!=null)return disk;Bitmap src=decodeForModeSync(app,m,dark);if(src==null)return null;Bitmap out=Depth.prepareSync(stamp,src,t,true);if(out!=null)Depth.storeDisk(app,stamp,t,true,out);return out;}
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
  return "tema:"+(dark?"escuro":"claro");}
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
  String stamp=stampFor(dark);
  Bitmap hit=Depth.prepared(stamp,t,true);
  if(hit!=null)return hit;
  Bitmap disk=Depth.loadDisk(app,stamp,t,true);
  if(disk!=null)return disk;
  Bitmap src=decodeBackgroundSync(app,dark);
  if(src==null)return null;
  Bitmap out=Depth.prepareSync(stamp,src,t,true);
  if(out!=null)Depth.storeDisk(app,stamp,t,true,out);
  return out;}
 /** Pre-carrega claro E escuro preparados: trocar entre
  *  eles tambem nasce pronto, sem fundo surgindo depois. */
 public static void preloadBoth(Context c,Theme t){
  if(c==null||t==null)return;
  final Context app=c.getApplicationContext();
  ActionNet.io("identity-preload:"+t.depth+"|"+t.bgSharpness,()->{
   prepareOne(app,t.dark,t);
   prepareOne(app,!t.dark,t);});}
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
