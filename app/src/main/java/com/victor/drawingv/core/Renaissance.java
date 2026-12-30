package com.victor.drawingv.core;
import android.content.Context;
import android.graphics.*;
import java.io.*;
import java.util.*;

/** Tema RENASCIMENTO (1.92, ideia dele 2026-12-28): cada pagina
 *  com um fundo inspirado no que ela faz, obra consagrada tratada
 *  com o Pipeline dele e aprovada uma a uma (12 fundos verticais
 *  1080px, centro calmo p/ texto). Mesmas configuracoes dos temas
 *  claro/escuro: nitidez do fundo, profundidade de campo,
 *  parallax e grading nascendo da obra da pagina. Um dos
 *  quatro temas exclusivos (1.93): ativo, a obra e o fundo;
 *  a foto propria guardada so aparece no Tema do usuario. Pagina sem obra propria herda a mais
 *  proxima coerente (mapa abaixo). Imagens viajam em base64 em
 *  assets (repositorio so aceita texto, mesmo caminho das
 *  identidades 1.83), decode fora da UI. 1.98: o fundo de
 *  cada pagina e PREPARADO antes (final distante dimensionado
 *  em core/Depth, memoria+disco, as 12 obras) e pre-carregado
 *  ao abrir/trocar p/ o tema — apresentar a pagina aplica o
 *  fundo certo no mesmo quadro. Era: cache de 3 obras cheias
 *  + decode na fila IO + render distante depois = obra
 *  surgindo atrasada em todo o app. O cache de 3 fontes cheias
 *  fica so p/ composta da inicial/Museu/previa de regulador. */
public final class Renaissance{
 private Renaissance(){}
 public static final String MODE="renascimento";
 // Pagina -> fundo aprovado (arquivo em assets, sem prefixo).
 static final String[][] PAGE_ART={
  {"Início","inicio-criacao-de-adao"},
  {"Funções","inicio-criacao-de-adao"},
  {"Perfil","perfil-homem-vitruviano"},
  {"Estatísticas de estudo","perfil-homem-vitruviano"},
  {"Foto de perfil","perfil-homem-vitruviano"},
  {"Pastas","pastas-escola-de-atenas"},
  {"Pastas do app","pastas-escola-de-atenas"},
  {"Pastas e miniaturas","pastas-escola-de-atenas"},
  {"Selecionar imagens","pastas-escola-de-atenas"},
  {"Pranchetas","pranchetas-estudo-anatomico-leonardo"},
  {"Cores","cores-capela-sistina"},
  {"Paleta da imagem","cores-capela-sistina"},
  {"Paletas salvas","cores-capela-sistina"},
  {"Paletas do usuário","cores-capela-sistina"},
  {"Mesclar cores","cores-capela-sistina"},
  {"Meu material","cores-capela-sistina"},
  {"Paleta do app","cores-capela-sistina"},
  {"Cores dos botões","cores-capela-sistina"},
  {"Livros","livros-sao-jeronimo-durer"},
  {"Sites","sites-torre-de-babel"},
  {"Sites salvos","sites-torre-de-babel"},
  {"Site","sites-torre-de-babel"},
  {"Aulas","aulas-nascimento-de-venus"},
  {"Aula","aulas-nascimento-de-venus"},
  {"Inspiração","inspiracao-a-tempestade"},
  {"Museu de Bolso","pastas-escola-de-atenas"},
  {"Temas","temas-a-primavera"},
  {"Tema do usuário","temas-a-primavera"}, // 1.93
  {"Backup","backup-o-diluvio"},
  {"Ajuda","ajuda-sobre-autorretrato-durer"},
  {"Sobre","ajuda-sobre-autorretrato-durer"}};
 /** Fundo da pagina; subpagina herda a obra mais proxima pelo
  *  prefixo do titulo (pasta aberta, prancheta, leitor, secao
  *  de Temas...), nunca fica sem fundo no tema. */
 public static String artFor(String title){
  if(title!=null){
   for(String[] p:PAGE_ART)if(p[0].equals(title))return p[1];
   if(title.startsWith("Prancheta"))return "pranchetas-estudo-anatomico-leonardo";
   if(title.startsWith("Leitor"))return "livros-sao-jeronimo-durer";
   if(title.startsWith("Paletas"))return "cores-capela-sistina";
   if(title.startsWith("Mesclar"))return "cores-capela-sistina";
   if(title.startsWith("Estatísticas"))return "perfil-homem-vitruviano";
   if(title.startsWith("Gradiente")||title.startsWith("Imagem inferior")
     ||title.startsWith("Gerar com IA")
     ||title.equals("Capa da inicial"))return "inicio-criacao-de-adao";
   // 1.98: subpaginas de Temas herdam A Primavera (antes
   // caiam no padrao Escola de Atenas: fundo pronto, mas
   // da area errada — conferido na varredura pagina a pagina).
   if(title.startsWith("Temas")||title.equals("Ícones")
     ||title.equals("Animações e transições")
     ||title.equals("Janelas flutuantes")
     ||title.equals("Menu e tamanhos")
     ||title.equals("Profundidade de campo")
     ||title.equals("Fontes"))return "temas-a-primavera";
   if(title.equals("Compartilhado"))return "sites-torre-de-babel";
  }
  // Pasta aberta/visualizador e secoes de Temas: herdam a obra
  // da area (Pastas/Temas) pelo chamador via ultimo fundo; o
  // padrao seguro e a Escola de Atenas (acervo).
  return "pastas-escola-de-atenas";}
 public static String asset(String art){
  return "renascimento-"+art+".webp.b64";}
 // Grading nascido de cada obra: ouro/terracota/lapis-lazuli e
 // variacoes amostradas do clima de cada fundo aprovado.
 public static int[] paletteFor(String title){
  String a=artFor(title);
  if(a.contains("criacao"))return new int[]{0xFFE8B04B,0xFFD96C4A,0xFF7FA8C9};
  if(a.contains("vitruviano"))return new int[]{0xFFD9A441,0xFFB5651D,0xFF8A6D3B};
  if(a.contains("atenas"))return new int[]{0xFFE0A458,0xFFC96F4A,0xFF6E8FB2};
  if(a.contains("anatomico"))return new int[]{0xFFD9A441,0xFFA63D2A,0xFFC9B18C};
  if(a.contains("sistina"))return new int[]{0xFFE8B04B,0xFFC94F6D,0xFF5B7FB9};
  if(a.contains("jeronimo"))return new int[]{0xFFD9A441,0xFF8A5A2B,0xFF7A8B5A};
  if(a.contains("babel"))return new int[]{0xFFE0A458,0xFFB5651D,0xFF6E8FB2};
  if(a.contains("venus"))return new int[]{0xFFF0C987,0xFFE88CA0,0xFF7FB2A5};
  if(a.contains("tempestade"))return new int[]{0xFFC9B458,0xFF5A7A6E,0xFF8A6D3B};
  if(a.contains("primavera"))return new int[]{0xFFF0C987,0xFFE88CA0,0xFF8FAE6E};
  if(a.contains("diluvio"))return new int[]{0xFFC9B18C,0xFF8A6D3B,0xFF6E7A8B};
  return new int[]{0xFFD9A441,0xFFA63D2A,0xFF8A6D3B};} // Dürer
 public static final int BG=0xFF140E08;      // marrom-noite de afresco
 public static final int TEXT=0xFFFFFFFF;    // branco (centro escuro)
 public static final int SUB=0xFFF0E2C8;     // pergaminho claro
 public static final int CARD=0xCC241708;
 public static final int GLASS=0xB3241708;

 private static final LinkedHashMap<String,Bitmap> CACHE=
  new LinkedHashMap<String,Bitmap>(4,0.75f,true){
   protected boolean removeEldestEntry(Map.Entry<String,Bitmap> e){
    return size()>3;}};
 static{ActionNet.registerCache("renaissance-bg",level->{
  synchronized(CACHE){CACHE.clear();}});}
 /** Fundo cheio da pagina fora da UI (cache de 3 fontes);
  *  devolve ja se estiver em memoria. */
 public static void loadBackground(Context c,String title,
  java.util.function.Consumer<Bitmap> cb){
  final String art=artFor(title);
  synchronized(CACHE){Bitmap hit=CACHE.get(art);
   if(hit!=null){cb.accept(hit);return;}}
  final Context app=c.getApplicationContext();
  ActionNet.interactive("renaissance:"+art,()->{
   Bitmap b=decodeAsset(app,art,0);
   if(b!=null)synchronized(CACHE){CACHE.put(art,b);}
   final Bitmap out=b;
   ActionNet.ui(null,()->cb.accept(out));});}
 public static String stampFor(String title){
  return "renascimento:"+artFor(title);}
 public static Bitmap cachedSource(String title){
  synchronized(CACHE){return CACHE.get(artFor(title));}}
 /** Todas as obras unicas, na ordem das paginas. */
 static List<String> allArts(){
  List<String> out=new ArrayList<>();
  for(String[] p:PAGE_ART)if(!out.contains(p[1]))out.add(p[1]);
  return out;}
 /** Prepara o fundo final da pagina (disco -> decode ->
  *  render distante) fora da UI, na lane prioritaria: e o
  *  caminho de quem chegou numa pagina ainda nao preparada
  *  (primeira vez), sem fila IO atras de miniatura. */
 public static void loadPrepared(Context c,String title,
   Theme t,java.util.function.Consumer<Bitmap> cb){
  final String stamp=stampFor(title);
  Bitmap hit=Depth.prepared(stamp,t,true);
  if(hit!=null){cb.accept(hit);return;}
  final Context app=c.getApplicationContext();
  final String art=artFor(title);
  ActionNet.interactive("rena-prepared:"+stamp+"|"+t.depth,()->{
   Bitmap out=prepareArt(app,art,t);
   ActionNet.ui(null,()->cb.accept(out));});}
 static Bitmap prepareArt(Context app,String art,Theme t){
  String stamp="renascimento:"+art;
  Bitmap hit=Depth.prepared(stamp,t,true);
  if(hit!=null)return hit;
  Bitmap disk=Depth.loadDisk(app,stamp,t,true);
  if(disk!=null)return disk;
  Bitmap src;
  synchronized(CACHE){src=CACHE.get(art);}
  if(src==null){
   src=decodeAsset(app,art,0);
   if(src!=null)synchronized(CACHE){CACHE.put(art,src);}}
  if(src==null)return null;
  Bitmap out=Depth.prepareSync(stamp,src,t,true);
  if(out!=null)Depth.storeDisk(app,stamp,t,true,out);
  return out;}
 /** Pre-carrega os fundos preparados de TODAS as paginas
  *  fora da UI (uma thread da lane IO, pagina atual primeiro):
  *  ao abrir com Renascimento ativo, ao trocar p/ ele e ao
  *  mudar profundidade/nitidez. Depois disso, trocar de
  *  pagina e voltar nao decodifica nem renderiza nada — o
  *  fundo ja esta pronto quando a pagina aparece. Em
  *  profundidade 0 (obra cheia exata, ~9,8MB cada) prepara
  *  so atual/Inicio/Temas e as recentes ficam em cache;
  *  primeira visita as demais decodifica na lane prioritaria. */
 public static void preloadAll(Context c,Theme t,
   String currentTitle){
  if(c==null||t==null||!t.renaissance)return;
  final Context app=c.getApplicationContext();
  final String first=artFor(currentTitle);
  String key="rena-preload:"+t.depth+"|"+t.bgSharpness
   +"|"+(t.dark?"d":"l")+"|"+first;
  ActionNet.io(key,()->{
   List<String> arts=allArts();
   arts.remove(first);arts.add(0,first);
   if(t.depth<=0){
    for(String art:new String[]{"inicio-criacao-de-adao",
      "temas-a-primavera",first}) // atual por ultimo: nao despeja
     prepareArt(app,art,t);
    return;}
   for(String art:arts)prepareArt(app,art,t);
   // Fontes de Temas/Inicio pinadas p/ previa de regulador
   // e composta (cache de 3; o resto vive no preparado).
   for(String art:new String[]{"temas-a-primavera",
     "inicio-criacao-de-adao"}){
    synchronized(CACHE){if(CACHE.containsKey(art))continue;}
    Bitmap b=decodeAsset(app,art,0);
    if(b!=null)synchronized(CACHE){CACHE.put(art,b);}}});}
 /** Miniatura da obra p/ os cards do Museu (decode amostrado,
  *  fora da UI, sem guardar bitmap cheio). */
 public static void loadThumb(Context c,String art,int maxPx,
  java.util.function.Consumer<Bitmap> cb){
  final Context app=c.getApplicationContext();
  ActionNet.io("museum:"+art,()->{
   Bitmap b=decodeAsset(app,art,maxPx);
   final Bitmap out=b;
   ActionNet.ui(null,()->cb.accept(out));});}
 /** 1.95: obra do Inicio sincrona p/ a montagem da composta
  *  unica (ja fora da UI); mesmo cache de fundos. */
 public static Bitmap decodeHomeBackground(Context c){
  String art=artFor("Início");
  synchronized(CACHE){Bitmap hit=CACHE.get(art);
   if(hit!=null)return hit;}
  Bitmap b=decodeAsset(c.getApplicationContext(),art,0);
  if(b!=null)synchronized(CACHE){CACHE.put(art,b);}
  return b;}
 static Bitmap decodeAsset(Context app,String art,int maxPx){
  try(InputStream in=app.getAssets().open(asset(art))){
   ByteArrayOutputStream txt=new ByteArrayOutputStream();
   byte[] buf=new byte[8192];int n;
   while((n=in.read(buf))>0)txt.write(buf,0,n);
   byte[] webp=android.util.Base64.decode(txt.toByteArray(),
    android.util.Base64.DEFAULT);
   if(maxPx<=0)return BitmapFactory.decodeByteArray(webp,0,webp.length);
   BitmapFactory.Options o=new BitmapFactory.Options();
   o.inJustDecodeBounds=true;
   BitmapFactory.decodeByteArray(webp,0,webp.length,o);
   int s=1;while(Math.max(o.outWidth,o.outHeight)/s>maxPx*2)s*=2;
   o.inJustDecodeBounds=false;o.inSampleSize=s;
   return BitmapFactory.decodeByteArray(webp,0,webp.length,o);
  }catch(Exception ignored){return null;}}
}
