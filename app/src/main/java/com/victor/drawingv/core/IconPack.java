package com.victor.drawingv.core;
import android.content.Context;import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.io.*;import java.util.*;

/** Pacotes de icones (1.98, tema Vidro Pastel aprovado por
 *  ele em 2026-12-30): o pacote PADRAO e o de sempre (glifo
 *  em gradiente de core/Icons, intocado); o VIDRO PASTEL e
 *  um pacote A MAIS, selecionavel em Temas > Icones, com os
 *  55 icones aprovados (squircle vidro pastel em degrade,
 *  glifo branco em relevo) cobrindo TODAS as ocorrencias
 *  mapeadas do app. Trocar e voltar e um toque; o padrao
 *  continua sendo o atual (nada e imposto nem apagado).
 *  Os 55 viajam numa folha unica WebP com alfa em base64
 *  (assets/icones-vidro-pastel.webp.b64, celula 256px,
 *  grade 8x7, ~269KB — mesmo caminho dos fundos 1.83/1.92),
 *  decodificada uma vez e guardada em cache; cada icone e
 *  recortado da folha. Capas de pasta/prancheta/livro e
 *  fotos do usuario NAO sao icones e nao entram aqui: so
 *  a capa VAZIA (sem foto) usa o icone da funcao, como ja
 *  usava o glifo. Tamanho: o mesmo controle de sempre
 *  (Temas > Menu e tamanhos > Tamanho dos icones, chave
 *  iconScale); no tamanho padrao o squircle ocupa a caixa
 *  do icone inteira (presenca da referencia, nada minusculo
 *  nem encolhido dentro de tile/caixa extra). 1.99:
 *  RENASCIMENTO sem bordas (aprovado 2026-12-30, ele
 *  odeia bordas em qualquer coisa) como terceiro pacote
 *  A MAIS, nao atrelado ao tema Renascimento, mesma
 *  folha/mapa/tamanho; nenhum contorno/moldura e
 *  desenhado em volta do icone no app. 2.00: AMOLED NEON
 *  TRANSLUCIDO (aprovado 2026-12-30 "Aprovado translucido,
 *  pode colocar no app") como quarto pacote A MAIS, nao
 *  atrelado a tema: squircle preto fosco de vidro com alfa
 *  parcial (~52% na placa), glifo em relevo, neon vazando
 *  de um canto, SEM borda alguma. Atras da placa vai o
 *  fundo real da pagina desfocado em gaussiano de 55%
 *  fixo (core/IconBackdrop, recorte alinhado em cache —
 *  nunca PNG fingido). Padrao, Vidro Pastel e Renascimento
 *  preservados exatamente. 2.01: NEUMORFICO BRANCO e
 *  NEUMORFICO PRETO AZULADO (aprovado 2026-12-30 15:10
 *  "Dois pacotes separados") como quinto e sexto pacotes
 *  A MAIS, DOIS pacotes independentes selecionaveis
 *  manualmente (nunca um adaptativo que troca sozinho),
 *  nao atrelados a tema: 55 icones aprovados em cada um,
 *  desenhos elaborados com identidade, degrade de cor
 *  unica por icone, brilho difuso 50% numa extremidade +
 *  sombra difusa 50% na oposta definindo a forma, SEM
 *  borda/contorno algum e sem particulas. Padrao, Vidro
 *  Pastel, Renascimento sem bordas e AMOLED Neon
 *  translucido preservados exatamente. 2.02: XIAOMI
 *  DESENHADOS (aprovado 2026-12-31 08:55 "Aprovado,
 *  pode colocar no app") como setimo pacote A MAIS,
 *  nao atrelado a tema: 55 icones gerados UM A UM como
 *  imagem (amostra aprovada + restantes), estilo Xiaomi
 *  HyperOS — squircle degrade vivo mesclado com cor
 *  propria, objeto 3D glossy detalhado com sombra suave
 *  e brilho de vidro, SEM borda e sem particulas.
 *  Os seis pacotes anteriores preservados exatamente.
 *  2.03: CORINGA TECIDO (aprovado 2026-12-31, amostra
 *  "isso exatamente isso" + cava perceptivel no escuro)
 *  como oitavo pacote A MAIS e o ADAPTATIVO pedido por
 *  ele: fundo-tecido deformado pelo peso do botao, cava
 *  suave em baixo-relevo, simbolo simples em cor unica
 *  CHAPADA (sem degrade), sem placa e sem borda; a
 *  folha troca com o tema ativo (claro/escuro noite/
 *  renascimento afresco/usuario paleta da foto) p/
 *  ficar imerso em cada um. Os sete anteriores
 *  preservados exatamente. 2.04/2.05: quatro Tecido Fosco
 *  (icone por baixo do tecido, folha clara/escura).
 *  2.06: GOTAS DE TINTA adaptativo (folha clara/escura
 *  pela claridade do tema ativo: escuro no Escuro, Escuro
 *  Fosco, Renascimento e Tema do usuario escuro; claro
 *  nos demais) e GRADIENTE PASTEL em folha unica legivel
 *  sobre os dois fundos, sem variantes — decimo terceiro
 *  e decimo quarto pacotes, combinaveis com Claro (azul
 *  palido), Escuro (teal escuro) e os demais temas.
 *  Quem nunca escolheu pacote ganha Gotas de Tinta na
 *  migracao unica do Theme (iconPackV206); quem escolheu
 *  qualquer um, inclusive o Padrao, continua nele.
 *  Backup sem mudanca de codigo: a mesma chave iconPack
 *  validada ja cobre gotas-tinta/gradiente-pastel.
 *  2.07: SO TEXTO como 15a opcao de Temas > Icones (valor
 *  "so-texto" na mesma chave): desativa os icones e deixa
 *  so textos alinhados a esquerda em todas as paginas,
 *  menus e janelas — sem buraco onde havia icone e sem
 *  decodificar folha alguma enquanto ativo. Os quatorze
 *  pacotes e os seis temas ficam preservados; backup
 *  antigo sem a chave mantem a escolha atual e valor
 *  desconhecido cai no Padrao, como sempre. */
public final class IconPack{
 private IconPack(){}
 public static final String KEY="iconPack";
 public static final String PADRAO="padrao";
 public static final String VIDRO_PASTEL="vidro-pastel";
 public static final String RENASCIMENTO="renascimento";
 public static final String AMOLED_NEON="amoled-neon"; // 2.00
 public static final String NEUMORFICO_BRANCO=
  "neumorfico-branco"; // 2.01 pacote separado
 public static final String NEUMORFICO_PRETO_AZULADO=
  "neumorfico-preto-azulado"; // 2.01 pacote separado
 public static final String XIAOMI_DESENHADOS=
  "xiaomi-desenhados"; // 2.02 desenhados um a um
 public static final String CORINGA_TECIDO=
  "coringa-tecido"; // 2.03 adaptativo ao tema ativo
 public static final String RELEVO_FOSCO="relevo-fosco"; //2.04
 public static final String ESTILO1_FOSCO="estilo1-fosco";
 public static final String ESTILO3_FOSCO="estilo3-fosco";
 public static final String CORINGA_FOSCO="coringa-fosco";
 public static final String GOTAS_TINTA="gotas-tinta"; // 2.06 adaptativo claro/escuro
 public static final String GRADIENTE_PASTEL=
  "gradiente-pastel"; // 2.06 folha unica
 public static final String SO_TEXTO="so-texto"; // 2.07 sem icones, so textos
 public static boolean foscoPack(String v){return RELEVO_FOSCO.equals(v)||ESTILO1_FOSCO.equals(v)||ESTILO3_FOSCO.equals(v)||CORINGA_FOSCO.equals(v);}
 public static String valid(String v){
  return VIDRO_PASTEL.equals(v)?VIDRO_PASTEL
   :RENASCIMENTO.equals(v)?RENASCIMENTO
   :AMOLED_NEON.equals(v)?AMOLED_NEON
   :NEUMORFICO_BRANCO.equals(v)?NEUMORFICO_BRANCO
   :NEUMORFICO_PRETO_AZULADO.equals(v)
   ?NEUMORFICO_PRETO_AZULADO
   :XIAOMI_DESENHADOS.equals(v)
   ?XIAOMI_DESENHADOS
   :SO_TEXTO.equals(v)?SO_TEXTO
   :GOTAS_TINTA.equals(v)?GOTAS_TINTA
   :GRADIENTE_PASTEL.equals(v)?GRADIENTE_PASTEL
   :CORINGA_TECIDO.equals(v)?CORINGA_TECIDO:foscoPack(v)?v:PADRAO;}
 /** Pacote translucido 2.00: placa de vidro, backdrop
  *  blur real 55% atras (core/IconBackdrop). */
 public static boolean neon(Theme t){
  return t!=null&&AMOLED_NEON.equals(t.iconPack);}
 public static boolean pastel(Theme t){
  return t!=null&&VIDRO_PASTEL.equals(t.iconPack);}
 /** Pacote de arte ativo (Vidro Pastel ou Renascimento
  *  1.99, sem bordas, nao atrelado ao tema): vale TOTAL
  *  pelo mesmo caminho unico; PADRAO = glifo de sempre. */
 public static boolean art(Theme t){
  return t!=null&&!PADRAO.equals(valid(t.iconPack))
   &&!SO_TEXTO.equals(valid(t.iconPack));}
 /** 2.07 So Texto ativo: nenhum icone/glifo de funcao,
  *  so textos; folha nenhuma e decodificada neste modo. */
 public static boolean textOnly(Theme t){
  return t!=null&&SO_TEXTO.equals(valid(t.iconPack));}
 public static boolean textOnlyCurrent(){
  return SO_TEXTO.equals(current);}
 public static String active(Theme t){
  return t==null?PADRAO:valid(t.iconPack);}
 // Pacote vigente p/ chamada so com glifo (capa vazia,
 // placeholder de livro): Theme atualiza a cada leitura.
 static volatile String current=PADRAO;
 // 2.03: tema ativo p/ o Coringa trocar a folha junto.
 static volatile String currentMode=ThemeModes.CLARO;
 // 2.06: claridade do tema ativo p/ o Gotas de Tinta
 // resolver a folha no Tema do usuario (foto escura/clara).
 static volatile boolean currentDark=false;
 public static void setCurrent(String v){current=valid(v);}
 public static void setMode(String m){
  if(ThemeModes.valid(m))currentMode=m;}
 public static void setDarkTheme(boolean dark){
  currentDark=dark;}
 public static boolean coringa(Theme t){
  return t!=null&&CORINGA_TECIDO.equals(t.iconPack);}
 // Folha efetiva: coringa resolve pelo tema ativo.
 static String sheetKey(String pack){
  if(CORINGA_TECIDO.equals(pack)){
   if(ThemeModes.CLARO_FOSCO.equals(currentMode))return CORINGA_FOSCO+"-claro";
   if(ThemeModes.ESCURO_FOSCO.equals(currentMode))return CORINGA_FOSCO+"-escuro";
   return CORINGA_TECIDO+"-"+currentMode;}
  if(foscoPack(pack))return pack+"-"+(ThemeModes.ESCURO_FOSCO.equals(currentMode)||ThemeModes.ESCURO.equals(currentMode)||ThemeModes.RENASCIMENTO.equals(currentMode)?"escuro":"claro");
  // 2.06 Gotas de Tinta adaptativo pela claridade; o
  // Gradiente Pastel e folha unica (cai no return abaixo).
  if(GOTAS_TINTA.equals(pack)){
   boolean escuro=ThemeModes.ESCURO.equals(currentMode)
    ||ThemeModes.ESCURO_FOSCO.equals(currentMode)
    ||ThemeModes.RENASCIMENTO.equals(currentMode)
    ||(ThemeModes.USUARIO.equals(currentMode)&&currentDark);
   return GOTAS_TINTA+"-"+(escuro?"escuro":"claro");}
  return pack;}
 public static boolean pastelCurrent(){
  return VIDRO_PASTEL.equals(current);}
 public static boolean artCurrent(){
  return !PADRAO.equals(current)
   &&!SO_TEXTO.equals(current);}
 public static String currentPack(){return current;}
 // Ordem da folha (grade 8 colunas x 7 linhas, celula 256):
 // os 55 icones aprovados, um por funcao semantica.
 static final String[] KEYS={
  "inicio","pastas","pranchetas","cores","livros","aulas",
  "inspiracao","sites","museu","ajuda","temas","backup",
  "perfil","adicionar","buscar","ordenar","selecionar",
  "limpar-selecao","importar","importar-pastas","excluir",
  "lixeira","conectar","enquadrar","zoom-normal",
  "girar-recarregar","avancar","retornar","copiar-link",
  "abrir-externo","voltar-padrao","tirar","favorito",
  "fonte","senha","drive","mini-player","acessibilidade",
  "limpar-cache","tempo-estudo","animacoes","menu-tamanhos",
  "janelas","profundidade","mesclar","paletas","galeria",
  "imagem-inferior","claro","escuro","grade",
  "configuracoes","quadrada","arredondada","sobre"};
 static final int COLS=8,CELL=256;
 public static int count(){return KEYS.length;}
 static int indexOf(String key){
  for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(key))return i;
  return -1;}

 private static final java.util.Map<String,Bitmap> sheets=
  new java.util.HashMap<>();
 private static Context appCtx;
 static{ActionNet.registerCache("icon-pack",level->{
  synchronized(IconPack.class){sheets.clear();}});}
 /** Contexto p/ ler a folha (MainActivity/Theme registram). */
 public static void init(Context c){
  if(c!=null)appCtx=c.getApplicationContext();}
 /** Prepara a folha fora da UI (abrir Temas > Icones ou
  *  ligar o pacote): trocar nao espera decode. */
 public static void preload(Context c){
  init(c);
  ActionNet.interactive("iconpack:sheet",()->{
   // 2.05: a folha ATIVA primeiro (e o par claro/escuro
   // dela em seguida, p/ trocar de tema sem esperar
   // decode) — antes ela podia ser a ultima das 18.
   // Todas continuam pre-carregadas (repetida responde
   // do cache), mesmo comportamento.
   String active=sheetKey(current);
   // 2.07: So Texto/Padrao nao tem folha — preload so
   // existe p/ previa dos pacotes em Temas > Icones.
   if(!PADRAO.equals(active)&&!SO_TEXTO.equals(active))
    sheet(active);
   if(active.endsWith("-claro"))
    sheet(active.substring(0,active.length()-5)+"escuro");
   else if(active.endsWith("-escuro"))
    sheet(active.substring(0,active.length()-6)+"claro");
   sheet(VIDRO_PASTEL);sheet(RENASCIMENTO);
   sheet(AMOLED_NEON);sheet(NEUMORFICO_BRANCO);
   sheet(NEUMORFICO_PRETO_AZULADO);
   sheet(XIAOMI_DESENHADOS);
   sheet(CORINGA_TECIDO+"-"+ThemeModes.CLARO);
   sheet(CORINGA_TECIDO+"-"+ThemeModes.ESCURO);
   sheet(CORINGA_TECIDO+"-"+ThemeModes.RENASCIMENTO);
   sheet(CORINGA_TECIDO+"-"+ThemeModes.USUARIO);
   for(String fp:new String[]{RELEVO_FOSCO,ESTILO1_FOSCO,ESTILO3_FOSCO,CORINGA_FOSCO}){sheet(fp+"-claro");sheet(fp+"-escuro");}
   // 2.06: as 3 folhas novas no preload (gotas claro/
   // escuro + gradiente pastel folha unica).
   sheet(GOTAS_TINTA+"-claro");sheet(GOTAS_TINTA+"-escuro");
   sheet(GRADIENTE_PASTEL);});
  IconBackdrop.prepare();}
 // Folha com asset proprio pelo nome (adaptativos/fosco
 // 2.06 gotas-tinta-claro/escuro e gradiente-pastel):
 // "icones-"+pack+".webp.b64".
 static boolean sheetAsset(String pack){
  return pack!=null
   &&(pack.startsWith(CORINGA_TECIDO+"-")
    ||pack.contains("-fosco-")
    ||pack.startsWith(GOTAS_TINTA+"-")
    ||GRADIENTE_PASTEL.equals(pack));}
 static String assetFor(String pack){
  return RENASCIMENTO.equals(pack)
   ?"icones-renascimento.webp.b64"
   :AMOLED_NEON.equals(pack)
   ?"icones-amoled-neon.webp.b64"
   :NEUMORFICO_BRANCO.equals(pack)
   ?"icones-neumorfico-branco.webp.b64"
   :NEUMORFICO_PRETO_AZULADO.equals(pack)
   ?"icones-neumorfico-preto-azulado.webp.b64"
   :XIAOMI_DESENHADOS.equals(pack)
   ?"icones-xiaomi-desenhados.webp.b64"
    :sheetAsset(pack)
   ?"icones-"+pack+".webp.b64"
   :"icones-vidro-pastel.webp.b64";}
 static Bitmap sheet(String pack){
  String p=sheetAsset(pack)?pack:valid(pack);
  if(PADRAO.equals(p)||SO_TEXTO.equals(p))return null;
  synchronized(IconPack.class){
   Bitmap s=sheets.get(p);
   if(s!=null&&!s.isRecycled())return s;}
  // 2.05: decode FORA do lock — o preload das 18 folhas
  // segurava o monitor durante cada decode e um drawable()
  // na UI esperava atras dele; agora so o mapa sincroniza.
  Context c=appCtx;if(c==null)return null;
  Bitmap s=null;
   try(InputStream in=c.getAssets().open(assetFor(p))){
    ByteArrayOutputStream txt=new ByteArrayOutputStream();
    byte[] buf=new byte[8192];int n;
    while((n=in.read(buf))>0)txt.write(buf,0,n);
    byte[] webp=android.util.Base64.decode(txt.toByteArray(),
     android.util.Base64.DEFAULT);
    // Folha so e desenhada (nunca lida): bitmap de hardware
    // (API 26+) tira ~15MB por folha do heap e ajuda a
    // rolagem com quatro pacotes; sem suporte, software.
    BitmapFactory.Options opt=new BitmapFactory.Options();
    opt.inPreferredConfig=Bitmap.Config.HARDWARE;
    s=BitmapFactory.decodeByteArray(webp,0,webp.length,opt);
    if(s==null)
     s=BitmapFactory.decodeByteArray(webp,0,webp.length);
   }catch(Exception ignored){s=null;}
  if(s!=null)synchronized(IconPack.class){
   Bitmap prev=sheets.get(p);
   if(prev!=null&&!prev.isRecycled())return prev;
   sheets.put(p,s);}
  return s;}
 /** Drawable do icone da chave, ocupando a caixa inteira
  *  (o squircle ja tem respiro proprio na arte aprovada).
  *  Folha indisponivel = null e quem chama cai no glifo
  *  padrao (nunca icone em branco). */
 public static Drawable drawable(String key){
  return drawable(current,key);}
 public static Drawable drawable(final String pack,
   final String key){
  final int idx=indexOf(key);if(idx<0)return null;
  if(SO_TEXTO.equals(valid(pack)))return null; // 2.07 sem folha
  final String p=sheetKey(valid(pack));
  if(PADRAO.equals(p)||sheet(p)==null)return null;
  return new Drawable(){
   public void draw(Canvas c){
    Bitmap s=sheet(p);if(s==null)return;
    Rect b=getBounds();if(b.width()<=0||b.height()<=0)return;
    // 2.00: vidro translucido — fundo real da pagina
    // desfocado 55% atras da placa, antes do icone.
    if(AMOLED_NEON.equals(p))IconBackdrop.draw(c,b,this);
    int sx=(idx%COLS)*CELL,sy=(idx/COLS)*CELL;
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG
     |Paint.FILTER_BITMAP_FLAG);
    c.drawBitmap(s,new Rect(sx,sy,sx+CELL,sy+CELL),b,p);}
   public void setAlpha(int a){}
   public void setColorFilter(ColorFilter f){}
   public int getOpacity(){return PixelFormat.TRANSLUCENT;}};}

 /** Chave do pacote p/ um rotulo+glifo do app. O rotulo
  *  manda (funcao semantica); o glifo e a reserva p/ rotulo
  *  dinamico (nome de pasta/site/aula/artista/obra) e p/
  *  chamada so com glifo (capa vazia, placeholder, +).
  *  Retorna null so p/ glifo desconhecido sem rotulo
  *  conhecido — ai o glifo padrao continua (nao e funcao
  *  mapeada). */
 public static String keyFor(String label,String glyph){
  String l=label==null?"":label.trim();
  if(l.startsWith("✓ "))l=l.substring(2).trim();
  String s=l.toLowerCase(Locale.ROOT);
  if(!s.isEmpty()){
   // especificos primeiro: a palavra forte da funcao
   if(has(s,"museu"))return "museu";
   if(has(s,"com senha"))return "senha";
   if(has(s,"drive"))return "drive";
   if(has(s,"mini player"))return "mini-player";
   if(has(s,"acessibilidade"))return "acessibilidade";
   if(has(s,"limpar cache"))return "limpar-cache";
   if(has(s,"tempo de estudo"))return "tempo-estudo";
   if(has(s,"animações")||has(s,"animacoes"))return "animacoes";
   if(has(s,"janelas flutuantes"))return "janelas";
   if(has(s,"profundidade"))return "profundidade";
   if(has(s,"mesclar"))return "mesclar";
   if(has(s,"imagem inferior")||has(s,"usar como inferior")
     ||has(s,"usar imagem lida como inferior")
     ||has(s,"regular gradiente")||has(s,"gradiente da"))
    return "imagem-inferior";
   if(has(s,"menu e tamanhos"))return "menu-tamanhos";
   if(has(s,"conectar"))return "conectar";
   if(has(s,"enquadrar"))return "enquadrar";
   if(has(s,"zoom normal"))return "zoom-normal";
   if(has(s,"girar")||has(s,"recarregar"))
    return "girar-recarregar";
   if(has(s,"avançar")||has(s,"avancar"))return "avancar";
   if(has(s,"copiar link"))return "copiar-link";
   if(has(s,"abrir no navegador")||has(s,"abrir o link")
     ||has(s,"abrir fora"))return "abrir-externo";
   if(has(s,"voltar ao padrão")||has(s,"voltar ao padrao"))
    return "voltar-padrao";
   if(has(s,"retornar")||has(s,"voltar ao começo")
     ||has(s,"voltar ao comeco"))return "retornar";
   if(has(s,"tirar selecionada"))return "tirar";
   if(has(s,"favorit"))return "favorito";
   if(has(s,"lixeira"))return "lixeira";
   if(has(s,"excluir"))return "excluir";
   if(has(s,"selecionar todas")||has(s,"selecionar tudo"))
    return "selecionar";
   if(has(s,"limpar seleção")||has(s,"limpar selecao")
     ||has(s,"limpar busca")||has(s,"limpar escolha")
     ||s.equals("neutro"))return "limpar-selecao";
   if(has(s,"ordenar"))return "ordenar";
   if(has(s,"buscar"))return "buscar";
   if(has(s,"adicionar das pastas")
     ||has(s,"importar selecionadas"))return "importar-pastas";
   if(has(s,"copiar para pasta")||has(s,"mover para pasta"))
    return "pastas";
   if(has(s,"enviar para prancheta"))return "pranchetas";
   if(has(s,"baixar fonte")||has(s,"site de fontes")
     ||s.equals("fonte")||s.equals("fontes")
     ||has(s,"instalar da memória")
     ||has(s,"instalar da memoria"))return "fonte";
   if(has(s,"baixar")||has(s,"exportar"))return "backup";
   if(has(s,"importar imagens"))return "adicionar";
   if(has(s,"importar"))return "importar";
   if(has(s,"nova pasta")||has(s,"nova prancheta")
     ||has(s,"nova inspiração")||has(s,"adicionar")
     ||has(s,"salvar site"))return "adicionar";
   if(has(s,"remover"))return "tirar";
   if(has(s,"como usar")||s.equals("ajuda"))return "ajuda";
   if(s.equals("sobre")||has(s,"sobre o drawing"))
    return "sobre";
   if(has(s,"ver na inicial")||has(s,"ver inicial")
     ||s.equals("início")||s.equals("inicio"))return "inicio";
   if(has(s,"claro")||has(s,"textos pretos"))return "claro";
   if(has(s,"escuro")||has(s,"textos brancos"))
    return "escuro";
   if(has(s,"quadrada"))return "quadrada";
   if(has(s,"arredondada")||has(s,"redonda")
     ||has(s,"círculo")||has(s,"circulo")||has(s,"oval")
     ||has(s,"squircle"))return "arredondada";
   if(has(s,"panorâmica")||has(s,"panoramica"))
    return "imagem-inferior";
   if(has(s,"detalhada")||s.equals("lista")
     ||has(s,"pinterest (lista)")||s.equals("só texto")
     ||s.equals("so texto"))return "menu-tamanhos";
   if(has(s,"grade")||has(s,"organização")
     ||has(s,"organizacao")||has(s,"miniaturas")
     ||has(s,"ir para a página")||has(s,"ir para a pagina")
     ||s.equals("só ícones")||s.equals("so icones")
     ||has(s,"pinterest (padrão)")
     ||has(s,"pinterest (padrao)"))return "grade";
   if(has(s,"paleta do app")||has(s,"cores dos botões")
     ||has(s,"cores dos botoes")||has(s,"extrair paleta")
     ||has(s,"gerar paleta")||has(s,"harmonia"))
    return "cores";
   if(has(s,"paleta"))return "paletas";
   if(has(s,"estilo das"))return "grade";
   if(has(s,"foto de perfil"))return "perfil";
   if(has(s,"galeria")||has(s,"trocar foto")
     ||has(s,"escolher foto")||has(s,"trocar capa")
     ||has(s,"capa da inicial")||has(s,"imagem de fundo"))return "galeria";
   if(has(s,"tema do usuário")||has(s,"tema do usuario")
     ||has(s,"perfil")||has(s,"nome e foco"))
    return "perfil";
   if(has(s,"gerar com ia")||has(s,"app inteiro")
     ||has(s,"inspiração")||has(s,"inspiracao"))
    return "inspiracao";
   if(has(s,"aula")||has(s,"youtube"))return "aulas";
   if(has(s,"livros")||has(s,"leitor")||has(s,"pdf"))
    return "livros";
   if(has(s,"prancheta"))return "pranchetas";
   if(has(s,"pasta"))return "pastas";
   if(has(s,"cores")||s.equals("cor"))return "cores";
   if(has(s,"site")||has(s,"redes")
     ||has(s,"bancos referência")
     ||has(s,"bancos referencia"))return "sites";
   if(has(s,"backup"))return "backup";
   if(has(s,"temas")||has(s,"editar")||has(s,"renomear")
     ||has(s,"notas")||has(s,"material")
     ||has(s,"tema em uso"))return "temas";
   if(has(s,"configurar")||has(s,"configurações")
     ||has(s,"configuracoes")||s.equals("ícones")
     ||s.equals("icones"))return "configuracoes";
  }
  return keyForGlyph(glyph);}
 static boolean has(String s,String part){return s.contains(part);}
 /** Reserva pelo glifo atual: cada glifo do app cai na
  *  funcao dele no pacote (capa vazia de pasta ▦ =
  *  pastas, de prancheta ▣ = pranchetas, placeholder de
  *  livro ▤ = livros, + flutuante ＋ = adicionar...). */
 public static String keyForGlyph(String glyph){
  if(glyph==null)return null;
  switch(glyph){
   case "⌂":return "inicio";
   case "▦":return "pastas";
   case "▣":return "pranchetas";
   case "◐":return "cores";
   case "▤":return "livros";
   case "▶":return "aulas";
   case "✦":return "inspiracao";
   case "◎":return "sites";
   case "🏛":return "museu";
   case "?":return "ajuda";
   case "✎":return "temas";
   case "⬇":return "backup";
   case "◉":return "perfil";
   case "＋":case "+":return "adicionar";
   case "⌕":return "buscar";
   case "⇅":return "ordenar";
   case "✓":return "selecionar";
   case "○":return "limpar-selecao";
   case "⬆":return "importar";
   case "📥":return "importar-pastas";
   case "🗑":return "excluir";
   case "♻":return "lixeira";
   case "🔗":return "conectar";
   case "⌖":return "enquadrar";
   case "⟳":return "girar-recarregar";
   case "→":return "avancar";
   case "↩":return "retornar";
   case "⧉":return "copiar-link";
   case "↗":return "abrir-externo";
   case "↺":return "voltar-padrao";
   case "−":case "✕":return "tirar";
   case "★":return "favorito";
   case "Aa":return "fonte";
   case "🔒":return "senha";
   case "☁":return "drive";
   case "♪":return "mini-player";
   case "♿":return "acessibilidade";
   case "🧹":return "limpar-cache";
   case "◷":return "tempo-estudo";
   case "☰":return "menu-tamanhos";
   case "▭":return "imagem-inferior";
   case "☀":return "claro";
   case "☾":return "escuro";
   default:return null;}}
 /** Rotulo de exibicao no pacote: tira o glifo solto que
  *  alguns rotulos carregam no texto (ex.: "⟳ Recarregar
  *  página" do site aberto) p/ nao vazar icone antigo ao
  *  lado do Vidro Pastel. No padrao, texto intacto. */
 public static String displayLabel(String label,Theme t){
  if(label==null||(!art(t)&&!textOnly(t)))return label;
  // 2.07: no So Texto (e nos pacotes de arte) nenhum glifo
  // solto acompanha o texto; o "✓ " de selecionado fica,
  // porque e texto de estado, nao icone.
  String[] pre={"▭ ","⟳ ","→ ","⧉ ","↗ ","↩ ","🏛 ","⬇ ","← ",
   "＋ ","+ ","✕ ","☑ ","☐ ","Aa ","🛡 ","⏮ ","⏯ ","⏭ ",
   "▶ ","⏸ ","✦ ","⌕ ","⇅ ","★ ","🔗 ","⌖ ","↺ ","⬆ ",
   "📥 ","🗑 ","♻ ","🔒 ","☁ ","♪ ","♿ ","🧹 ","◷ ","☰ ",
   "☀ ","☾ ","⌂ ","▦ ","▣ ","◐ ","▤ ","◎ ","◉ ","− "};
  String out=label;
  for(String p:pre)if(out.startsWith(p)){
   out=out.substring(p.length());break;}
  if(out.endsWith(" →"))out=out.substring(0,out.length()-2);
  if(out.endsWith(" ›"))out=out.substring(0,out.length()-2);
  return out;}
}
