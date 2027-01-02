package com.victor.drawingv.themes;
/** Tema do usuario (1.93): TODAS as configuracoes dele num unico
 *  lugar — escolher/trocar/remover a foto (galeria ou pastas do
 *  app), nitidez/desfoque com previa em tempo real (1.91), textos
 *  claros/escuros, cores nascidas da foto e previa do tema.
 *  Escolher outro tema nao apaga foto nem ajustes; voltar ao
 *  Tema do usuario restaura tudo como estava. Sem foto, convida
 *  a escolher sem quebrar (fundo de reserva ate la). */
import android.content.*;import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.io.*;import java.util.*;
public class UserThemeSettings{
 public static final String TITLE="Tema do usuário";
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  boolean active=t.userTheme;
  String path=st.s("bgphoto","");
  boolean hasPhoto=!path.isEmpty()&&new File(path).exists();
  boolean userDark=st.b(ThemeModes.K_USER_DARK,st.b("dark",false));
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,TITLE,28,true));
  col.addView(Ui.sub(c,t,active
   ?"Ativo agora: sua foto predomina no app inteiro e as cores nascem dela."
   :"Guardado: escolher outro tema não apaga sua foto nem seus ajustes. Voltar restaura tudo como estava."));
  // Previa do tema: a foto como fundo, com as cores dela.
  if(hasPhoto){
   ImageView preview=new ImageView(c);
   preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
   preview.setContentDescription("Prévia do Tema do usuário");
   Depth.card(preview,t,44f);
   col.addView(preview,new LinearLayout.LayoutParams(-1,640));
   // Previa hi-res (1.82), mesmo caminho das imagens de exibicao.
   ImageLoader.loadDisplayFor(preview,path,ImageLoader.DISPLAY_MAX,
    bmp->preview.post(()->{
     if(bmp!=null)preview.setImageBitmap(bmp);}));
   ImageActions.attach(h,preview,path,"bgphoto");
   col.addView(Ui.sub(c,t,"Sua foto de fundo. Segure nela para notas, girar e demais opções."));
   // Cores nascidas dela (previa mesmo com outro tema ativo).
   int[] cols=ButtonColors.userPalette(st,userDark,
    t.accent,t.accent2);
   col.addView(Ui.text(c,t,"Cores nascidas da foto",18,true));
   LinearLayout swatches=Ui.row(c);swatches.setPadding(4,10,4,18);
   for(int colr:cols){
    View v=new View(c);GradientDrawable g=new GradientDrawable();
    g.setColor(colr);g.setCornerRadius(18);v.setBackground(g);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,72,1);
    lp.setMargins(8,0,8,0);swatches.addView(v,lp);}
   col.addView(swatches);
  }else{
   col.addView(Ui.sub(c,t,"Nenhuma foto escolhida ainda. Escolha uma da galeria ou das pastas do app e ela vira o fundo do seu tema, com as cores nascendo dela. Até lá, o app fica no fundo de reserva, sem quebrar."));
  }
  List<View> choose=new ArrayList<>();
  if(!active)choose.add(Icons.menuTile(c,t,"✦",
   "Ativar Tema do usuário",0,v->{
    ThemeModes.apply(st,ThemeModes.USUARIO);
    h.toast(hasPhoto?"Tema do usuário ativo"
     :"Tema do usuário: escolha sua foto");
    h.rebuild();}));
  choose.add(Icons.menuTile(c,t,"▣",
   hasPhoto?"Trocar foto da galeria":"Escolher foto da galeria",1,
   v->h.pickImage(33)));
  choose.add(Icons.menuTile(c,t,"▦",
   hasPhoto?"Trocar foto das pastas":"Escolher foto das pastas",2,
   v->h.show(folders(h),"Pastas do app",()->folders(h))));
  if(hasPhoto)choose.add(Icons.menuTile(c,t,"◐","Paleta da foto",3,
   v->ThemesScreen.palette(h)));
  choose.add(Icons.menuTile(c,t,"◐","Cores dos botões",4,
   v->h.show(ButtonColorSettings.build(h),"Cores dos botões",
    ()->ButtonColorSettings.build(h))));
  if(hasPhoto)choose.add(Icons.menuTile(c,t,"✕","Remover foto",5,v->{
   st.putS("bgphoto","");
   h.toast("Foto removida — escolha outra quando quiser");
   h.rebuild();}));
  PinterestMenu.section(c,t,col,"Foto e cores",choose);
  // Textos do tema dele (legibilidade sobre a foto dele).
  List<View> texts=new ArrayList<>();
  texts.add(Icons.menuTile(c,t,"☾",
   (userDark?"✓ ":"")+"Textos brancos",6,v->{
    st.putB(ThemeModes.K_USER_DARK,true);
    if(active)st.putB("dark",true);
    h.rebuild();}));
  texts.add(Icons.menuTile(c,t,"☀",
   (!userDark?"✓ ":"")+"Textos pretos",7,v->{
    st.putB(ThemeModes.K_USER_DARK,false);
    if(active)st.putB("dark",false);
    h.rebuild();}));
  PinterestMenu.section(c,t,col,"Textos sobre a foto",texts);
  // Nitidez/desfoque dele, previa em tempo real suave (1.91):
  // arrastar e so previa sincronizada com o dedo; soltar grava
  // quieto sem reconstruir nem perder a rolagem.
  col.addView(Ui.text(c,t,"Nitidez do fundo",18,true));
  int sharp=ThemeModes.clampSharp(st.p.contains(ThemeModes.K_USER_SHARP)
   ?st.i(ThemeModes.K_USER_SHARP,55)
   :st.i("bgsharp",st.i("bgop",55)));
  SeekBar sb=Ui.seek(c,t);sb.setMax(100);sb.setProgress(sharp);
  sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(u&&active&&hasPhoto)h.previewBackground(p);}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    int p=s.getProgress();
    st.putIQuiet(ThemeModes.K_USER_SHARP,p);
    if(active){
     st.putIQuiet("bgsharp",p);
     st.putIQuiet("bgop",p);
     if(hasPhoto)h.previewBackground(p);}
    h.sliderSaved();}});
  col.addView(sb);
  col.addView(Ui.sub(c,t,"Esquerda: desfoque máximo • Direita: nítido. Vale para a sua foto, no seu tema; os outros temas têm o fundo deles."));
  // 2.07 So Texto: ativar/trocar/pastas ja estao na pagina.
  h.setPlusOptions(
   new PlusOption(active?"Tema do usuário ativo":"Ativar Tema do usuário","✦",()->{
    ThemeModes.apply(st,ThemeModes.USUARIO);h.rebuild();}).dup(),
   new PlusOption(hasPhoto?"Trocar foto da galeria":"Escolher foto da galeria","▣",
    ()->h.pickImage(33)).dup(),
   PlusOption.page("Foto das pastas","▦",
    ()->h.show(folders(h),"Pastas do app",()->folders(h))).dup(),
   PlusOption.page("Temas","✎",()->h.go("Temas")).dup());
  return Ui.scroll(c,col);
 }
 public static void open(Host h){
  h.show(build(h),TITLE,()->build(h));}
 /** Pastas do app: escolher pasta e tocar na imagem aplica
  *  como foto do Tema do usuario (copia propria, como a
  *  inferior: apagar da pasta nao apaga o fundo). */
 static View folders(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Pastas do app",28,true));
  col.addView(Ui.sub(c,t,"Escolha a pasta; tocar numa imagem coloca ela como foto do seu tema."));
  List<String> folders=st.list("folders");
  if(folders.isEmpty())
   col.addView(Ui.sub(c,t,"Nenhuma pasta ainda — importe imagens em Pastas ou escolha da galeria."));
  List<View> tiles=new ArrayList<>();
  for(int i=0;i<folders.size();i++){final String f=folders.get(i);
   int n=st.list("imgs:"+f).size();
   tiles.add(Icons.menuTile(c,t,"▦",f+" ("+n+")",i,
    v->h.show(folderImages(h,f),f,()->folderImages(h,f))));}
  PinterestMenu.section(c,t,col,"Pastas",tiles);
  h.setPlusOptions(PlusOption.page(TITLE,"▣",()->open(h)).dup()); // voltar
  return Ui.scroll(c,col);
 }
 static View folderImages(Host h,String folder){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,folder,28,true));
  col.addView(Ui.sub(c,t,"Toque numa imagem para usar como foto do seu tema."));
  List<String> imgs=new ArrayList<>();
  for(String p:st.list("imgs:"+folder))
   if(new File(p).exists())imgs.add(p);
  if(imgs.isEmpty())col.addView(Ui.sub(c,t,"Pasta vazia."));
  GridView grid=new GridView(c);
  grid.setNumColumns(3);grid.setHorizontalSpacing(10);
  grid.setVerticalSpacing(10);
  grid.setSelector(new android.graphics.drawable.ColorDrawable(
   Color.TRANSPARENT));
  int cell=Math.max(240,
   c.getResources().getDisplayMetrics().widthPixels/3-36);
  grid.setAdapter(new BaseAdapter(){
   public int getCount(){return imgs.size();}
   public Object getItem(int i){return imgs.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View convert,ViewGroup parent){
    ImageView iv=convert instanceof ImageView
     ?(ImageView)convert:new ImageView(c);
    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
    iv.setLayoutParams(new GridView.LayoutParams(-1,cell));
    iv.setContentDescription("Usar como foto do Tema do usuário");
    Depth.card(iv,t,0f);
    ImageLoader.into(iv,imgs.get(i),420);
    return iv;}});
  Depth.parallaxGrid(grid,3,cell+10);
  grid.setOnItemClickListener((parent,view,pos,id)->apply(h,imgs.get(pos)));
  col.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
  h.setPlusOptions(PlusOption.page("Pastas do app","▦",
   ()->h.show(folders(h),"Pastas do app",()->folders(h))).dup()); // voltar
  return col;
 }
 static void apply(Host h,String path){
  ActionNet.io("userTheme:apply",()->{
   String saved=HomeLowerImage.copyImage(h,path);
   h.activity().runOnUiThread(()->{
    if(h.activity().isFinishing()||h.activity().isDestroyed())return;
    if(saved==null){h.toast("Não consegui usar essa imagem");return;}
    h.store().putS("bgphoto",saved);
    ThemeModes.apply(h.store(),ThemeModes.USUARIO);
    h.toast("Tema do usuário ativo");
    h.back();});});
 }
}
