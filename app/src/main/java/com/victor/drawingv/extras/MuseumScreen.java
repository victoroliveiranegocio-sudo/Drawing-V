package com.victor.drawingv.extras;
import android.content.*;import android.graphics.*;import android.text.*;
import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;
import java.util.*;

/** MUSEU DE BOLSO (1.92, ideia dele 2026-12-28): pagina dedicada
 *  ao Renascimento, a virada de chave da arte — acervo offline
 *  dentro do app, em portugues: o movimento e por que ele mudou
 *  tudo, linha do tempo, artistas de peso com ficha, obras com
 *  imagem (os 12 fundos aprovados do tema + fichas citadas) e o
 *  que cada mestre ensina hoje, ligando as paginas do app.
 *  Entrada: Funcoes > Descobrir, Inspiracao e Temas. Visual no
 *  sistema do app (fundo do tema, cards com profundidade,
 *  rolagem fluida, voltar onde estava), busca no acervo. */
public class MuseumScreen{
 public static final String TITLE="Museu de Bolso";
 static String norm(String s){
  return java.text.Normalizer.normalize(s==null?"":s,
   java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","")
   .toLowerCase(Locale.ROOT);}
 static boolean hit(String q,String... fields){
  if(q.isEmpty())return true;
  for(String f:fields)if(norm(f).contains(q))return true;
  return false;}

 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"🏛 Museu de Bolso",28,true));
  col.addView(Ui.sub(c,t,"O Renascimento — a virada de chave da arte. "
   +"Artistas, obras e o que cada mestre ainda ensina ao seu desenho. "
   +"Tudo offline, dentro do app."));
  EditText q=new EditText(c);
  q.setHint("Buscar no acervo (artista, obra, tema…)");
  q.setTextColor(t.text());q.setHintTextColor(t.sub());
  Ui.readableShadow(q,t);q.setBackgroundColor(Color.TRANSPARENT);
  q.setTypeface(t.typeface(false));col.addView(q);
  LinearLayout body=Ui.col(c);body.setPadding(0,0,0,0);
  col.addView(body);
  Runnable[] render={null};
  render[0]=()->fill(h,body,norm(q.getText().toString().trim()));
  q.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int n){}
   public void onTextChanged(CharSequence s,int a,int b,int n){
    render[0].run();}
   public void afterTextChanged(Editable s){}});
  render[0].run();
  h.setPlusOptions(
   PlusOption.page("Temas","✎",()->h.go("Temas")).dup(),
   PlusOption.page("Inspiração","✦",()->h.go("Inspiração")).dup(),
   PlusOption.page("Cores","◐",()->h.go("Cores")).dup(),
   new PlusOption("Início","⌂",()->h.go("Início")).dup());
  return Ui.scroll(c,col);}

 static void section(Host h,LinearLayout col,String title){
  Context c=h.activity();Theme t=h.theme();
  if(t.textOnly()){ // 2.08 grupo nomeado + fio 1px
   TextView hd=Ui.groupHeader(c,t,col,title,13);
   hd.setAllCaps(true);return;}
  TextView hd=Ui.text(c,t,title,13,true);hd.setAllCaps(true);
  hd.setPadding(12,t.scaled(44,t.buttonScale),12,6);
  col.addView(hd);}

 static void fill(Host h,LinearLayout col,String q){
  Context c=h.activity();Theme t=h.theme();
  col.removeAllViews();
  int shown=0;
  // O movimento
  List<String[]> mov=new ArrayList<>();
  for(String[] m:MuseumData.MOVIMENTO)if(hit(q,m))mov.add(m);
  if(!mov.isEmpty()){
   section(h,col,"O movimento — por que foi a virada de chave");
   for(String[] m:mov){
    col.addView(Ui.text(c,t,m[0],19,true));
    col.addView(Ui.sub(c,t,m[1]));shown++;}}
  // Linha do tempo
  List<String[]> lin=new ArrayList<>();
  for(String[] m:MuseumData.LINHA)if(hit(q,m))lin.add(m);
  if(!lin.isEmpty()){
   section(h,col,"Linha do tempo");
   for(String[] m:lin){
    col.addView(Ui.text(c,t,m[0],17,true));
    col.addView(Ui.sub(c,t,m[1]));shown++;}}
  // Artistas
  List<View> artists=new ArrayList<>();
  for(int i=0;i<MuseumData.ARTISTAS.length;i++){
   final int idx=i;String[] a=MuseumData.ARTISTAS[i];
   if(!hit(q,a))continue;
   artists.add(Icons.menuTile(c,t,"✎",a[0]+" · "+a[1],i,
    v->h.show(artist(h,idx),a[0],()->artist(h,idx))));shown++;}
  if(!artists.isEmpty())
   PinterestMenu.section(c,t,col,"Artistas de peso — toque na ficha",artists);
  // Obras com imagem (12 fundos) + fichas citadas
  List<String[]> works=new ArrayList<>();
  for(String[] w:MuseumData.OBRAS)if(hit(q,w))works.add(w);
  if(!works.isEmpty()){
   section(h,col,"Obras do acervo — toque para estudar");
   for(String[] w:works){col.addView(workCard(h,w));shown++;}}
  // Para estudar hoje
  List<String[]> est=new ArrayList<>();
  for(String[] m:MuseumData.ESTUDAR)if(hit(q,m))est.add(m);
  if(!est.isEmpty()){
   section(h,col,"Para estudar hoje");
   for(String[] m:est){
    col.addView(Ui.text(c,t,m[0],17,true));
    col.addView(Ui.sub(c,t,m[1]));
    final String page=m[2];
    if(page!=null&&!page.isEmpty())
     col.addView(Ui.pill(c,t,"Abrir "+page,v->h.go(page)));
    shown++;}}
  if(shown==0)col.addView(Ui.sub(c,t,
   "Nada no acervo com esse termo. Tente um artista (Leonardo), "
   +"uma obra (Vênus) ou um tema (perspectiva)."));}

 static View workCard(Host h,String[] w){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout card=Ui.col(c);card.setPadding(10,18,10,18);
  String art=w.length>6?w[6]:"";
  if(art!=null&&!art.isEmpty()){
   ImageView iv=new ImageView(c);
   iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
   iv.setBackgroundColor(t.card());
   int height=t.scaled(560,t.buttonScale);
   card.addView(iv,new LinearLayout.LayoutParams(
    ViewGroup.LayoutParams.MATCH_PARENT,height));
   Depth.card(iv,t,36);
   Renaissance.loadThumb(c,art,720,bmp->{
    if(bmp!=null)iv.setImageBitmap(bmp);});}
  card.addView(Ui.text(c,t,w[0],19,true));
  card.addView(Ui.sub(c,t,w[1]+" · "+w[2]+" · "+w[4]));
  card.setOnClickListener(v->h.show(work(h,w),w[0],()->work(h,w)));
  return card;}

 static View work(Host h,String[] w){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,w[0],26,true));
  col.addView(Ui.sub(c,t,w[1]+" · "+w[2]));
  String art=w.length>6?w[6]:"";
  if(art!=null&&!art.isEmpty()){
   ImageView iv=new ImageView(c);
   iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
   iv.setBackgroundColor(t.card());
   col.addView(iv,new LinearLayout.LayoutParams(
    ViewGroup.LayoutParams.MATCH_PARENT,t.scaled(1100,t.buttonScale)));
   Depth.card(iv,t,36);
   Renaissance.loadThumb(c,art,1080,bmp->{
    if(bmp!=null)iv.setImageBitmap(bmp);});}
  col.addView(Ui.text(c,t,"Técnica",17,true));
  col.addView(Ui.sub(c,t,w[3]));
  col.addView(Ui.text(c,t,"Onde está hoje",17,true));
  col.addView(Ui.sub(c,t,w[4]));
  col.addView(Ui.text(c,t,"O que observar — olhar de desenhista",17,true));
  col.addView(Ui.sub(c,t,w[5]));
  h.setPlusOptions(
   PlusOption.page("Museu de Bolso","🏛",()->h.go(TITLE)).dup(),
   PlusOption.page("Pranchetas","▣",()->h.go("Pranchetas")).dup(),
   new PlusOption("Início","⌂",()->h.go("Início")).dup());
  return Ui.scroll(c,col);}

 static View artist(Host h,int idx){
  Context c=h.activity();Theme t=h.theme();
  String[] a=MuseumData.ARTISTAS[idx];
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,a[0],26,true));
  col.addView(Ui.sub(c,t,a[1]+" · "+a[2]));
  col.addView(Ui.text(c,t,"Por que ele importa",17,true));
  col.addView(Ui.sub(c,t,a[3]));
  col.addView(Ui.text(c,t,"Técnica e assinatura",17,true));
  col.addView(Ui.sub(c,t,a[4]));
  col.addView(Ui.text(c,t,"Obras principais",17,true));
  col.addView(Ui.sub(c,t,a[5]));
  // Obras do acervo deste artista, se houver ficha com imagem.
  List<View> mine=new ArrayList<>();
  for(String[] w:MuseumData.OBRAS)
   if(norm(w[1]).contains(norm(a[0].split(" ")[0])))
    mine.add(Icons.menuTile(c,t,"▣",w[0]+" · "+w[2],mine.size(),
     v->h.show(work(h,w),w[0],()->work(h,w))));
  if(!mine.isEmpty())
   PinterestMenu.section(c,t,col,"No acervo do museu",mine);
  h.setPlusOptions(
   PlusOption.page("Museu de Bolso","🏛",()->h.go(TITLE)).dup(),
   PlusOption.page("Aulas","▶",()->h.go("Aulas")).dup(),
   new PlusOption("Início","⌂",()->h.go("Início")).dup());
  return Ui.scroll(c,col);}
}
