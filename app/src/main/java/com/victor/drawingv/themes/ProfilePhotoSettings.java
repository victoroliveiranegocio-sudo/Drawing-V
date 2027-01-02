package com.victor.drawingv.themes;
import android.content.*;import android.graphics.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.util.*;
/** Temas > Foto de perfil (1.70): formato (quadrada arredondada,
 *  circulo, oval, squircle), tamanho e borda nenhuma ou na cor
 *  da roda com espessura — valendo na inicial E no perfil, com
 *  sombra difusa de 50% nas cores do fundo/tema. Previa com a
 *  foto real; aplicar reconstrói no lugar (permanencia). */
public class ProfilePhotoSettings{
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Foto de perfil",28,true));
  col.addView(Ui.sub(c,t,"Formato, tamanho e borda valem na tela inicial e no perfil. Sombra difusa nas cores do fundo/tema. Arraste da borda para voltar."));
  // Previa real, no tamanho escolhido.
  ProfilePhotoView preview=new ProfilePhotoView(c);preview.configure(t);
  // 1.82: previa hi-res, mesmo pedido da Inicial/Perfil.
  ImageLoader.loadDisplayFor(preview,st.s("profile",""),
   ImageLoader.PROFILE_MAX,bmp->preview.post(()->
   preview.setImageBitmap(bmp)));
  int ph=Math.round(300*t.profileSize/100f);
  int pw=ProfilePhotoView.widthFor(t.profileShape,ph);
  LinearLayout prow=Ui.row(c);prow.setGravity(Gravity.CENTER);
  prow.addView(preview,new LinearLayout.LayoutParams(pw,ph));
  col.addView(prow);
  Ui.groupHeader(c,t,col,"Formato",19); // 2.08 grupo nomeado
  List<View> shapes=new ArrayList<>();
  String[] glyphs={"▣","◉","⬭","▢"};
  for(int i=0;i<ProfilePhotoView.SHAPES.length;i++){
   final String key=ProfilePhotoView.SHAPES[i];
   final String label=ProfilePhotoView.SHAPE_LABELS[i];
   shapes.add(Icons.tile(c,t,glyphs[i],
    (key.equals(t.profileShape)?"✓ ":"")+label,i,
    v->{st.putS("profileShape",key);h.toast("Foto: "+label);h.rebuild();}));}
  Ui.grid(c,col,shapes,2);
  slider(h,col,"Tamanho da foto",t.profileSize,70,140,"%","profileSize",preview,prow);
  Ui.groupHeader(c,t,col,"Borda",19); // 2.08 grupo nomeado
  col.addView(Ui.sub(c,t,t.profileBorderHue<0||t.profileBorderWidth<=0
   ?"Sem borda. Arraste a cor da roda para ligar."
   :"Borda na cor da roda, espessura "+t.profileBorderWidth+"."));
  LinearLayout brow=Ui.row(c);
  brow.addView(Ui.pill(c,t,"Sem borda",v->{
   st.putI("profileBorderHue",-1);st.putI("profileBorderWidth",0);
   h.toast("Foto sem borda");h.rebuild();},0,
   t.profileBorderHue<0||t.profileBorderWidth<=0));
  col.addView(brow);
  // Cor da roda: matiz 0-359, com amostra viva ao lado.
  final TextView hueLabel=Ui.text(c,t,"Cor da borda (roda de cores)",17,true);
  col.addView(hueLabel);
  final View hueSample=new View(c);
  hueSample.setBackgroundColor(t.profileBorderHue<0
   ?Color.TRANSPARENT:Color.HSVToColor(
     new float[]{t.profileBorderHue,.78f,.92f}));
  col.addView(hueSample,new LinearLayout.LayoutParams(-1,56));
  SeekBar hue=Ui.seek(c,t);hue.setMax(359);
  hue.setProgress(Math.max(0,t.profileBorderHue));
  hue.setContentDescription("Cor da borda na roda de cores");
  hue.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(!u)return;
    hueSample.setBackgroundColor(Color.HSVToColor(
     new float[]{p,.78f,.92f}));
    // 1.91: previa viva na foto, sem reconstruir a pagina.
    t.profileBorderHue=p;
    if(t.profileBorderWidth<=0)t.profileBorderWidth=8;
    preview.configure(t);}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    // 1.91: grava sem reconstruir/pular; inicial/perfil atualizam.
    st.putIQuiet("profileBorderHue",s.getProgress());
    if(st.i("profileBorderWidth",0)<=0)
     st.putIQuiet("profileBorderWidth",8);
    h.sliderSaved();}});
  col.addView(hue);
  slider(h,col,"Espessura da borda",t.profileBorderWidth,0,28,"","profileBorderWidth",preview,prow);
  PinterestMenu.section(c,t,col,"Foto",Arrays.asList(
   Icons.menuTile(c,t,"◉","Trocar foto",0,v->h.pickImage(32)),
   Icons.menuTile(c,t,"◉","Abrir Perfil",1,v->h.go("Perfil")),
   Icons.menuTile(c,t,"⌂","Ver na inicial",2,v->h.go("Início"))));
  h.setPlusOptions(
   new PlusOption("Trocar foto","◉",()->h.pickImage(32)).dup(), // tile na pagina
   PlusOption.page("Perfil","◉",()->h.go("Perfil")).dup(), // tile/Funcoes
   PlusOption.page("Temas","✎",()->h.go("Temas")).dup()); // voltar
  return Ui.scroll(c,col);
 }
 static void slider(Host h,LinearLayout col,String label,int value,
   int min,int max,String suffix,String key,
   ProfilePhotoView preview,LinearLayout prow){
  Context c=h.activity();Theme t=h.theme();
  TextView tv=Ui.text(c,t,label+": "+value+suffix,17,true);col.addView(tv);
  SeekBar sb=Ui.seek(c,t);sb.setMax(max-min);
  sb.setProgress(Math.max(min,Math.min(max,value))-min);
  sb.setContentDescription(label);
  sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(!u)return;
    tv.setText(label+": "+(p+min)+suffix);
    // 1.91: previa viva (tamanho/borda na foto) com o dedo,
    // pagina parada; gravar so ao soltar, sem reconstruir.
    if("profileSize".equals(key)){
     t.profileSize=p+min;
     int ph=Math.round(300*t.profileSize/100f);
     int pw=ProfilePhotoView.widthFor(t.profileShape,ph);
     preview.setLayoutParams(new LinearLayout.LayoutParams(pw,ph));
    }else if("profileBorderWidth".equals(key)){
     t.profileBorderWidth=p+min;preview.configure(t);}}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    h.store().putIQuiet(key,s.getProgress()+min);
    h.sliderSaved();}});
  col.addView(sb);
  col.addView(Ui.sub(c,t,"Esquerda: menor • Direita: maior"));
 }
}
