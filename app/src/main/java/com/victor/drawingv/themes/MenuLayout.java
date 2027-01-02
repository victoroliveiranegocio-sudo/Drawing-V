package com.victor.drawingv.themes;
import android.content.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.util.*;
/** Organizacao do menu + tamanhos (1.31): estilos de grade/lista e
 *  controles separados de botoes, icones e textos, com previa ao vivo.
 *  Vale para o menu do + e os menus de funcoes (Temas, Perfil, Backup,
 *  compartilhado); pastas/imagens seguem grade 3x3 e conteudo intacto.
 *  Pagina nova, retorno por gesto de borda. */
public class MenuLayout{
 static final String[][] STYLES={
  {"pinterest","☰","Pinterest (lista)"},
  {"grade2","▦","Grade 2 colunas"},
  {"grade3","▦","Grade 3 colunas"},
  {"grade4","▦","Grade 4 colunas"},
  {"lista","☰","Lista"},
  {"icones","◉","Só ícones"},
  {"texto","Aa","Só texto"}};
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Menu e tamanhos",28,true));
  col.addView(Ui.sub(c,t,t.textOnly()
   ?"Só Texto ativo (Temas > Ícones): menus, páginas e janelas ficam em lista de textos à esquerda, sem ícones. A organização e o tamanho dos ícones abaixo voltam a valer ao escolher um pacote de ícones; tamanho de botões e textos manda agora. Arraste da borda para voltar."
   :"Padrão Pinterest: lista com ícone à esquerda e seções, como as configurações dele. Tamanho de botões, ícones e textos abaixo. Arraste da borda para voltar."));
  Ui.groupHeader(c,t,col,"Organização do menu",19); // 2.08 grupo nomeado
  List<View> styles=new ArrayList<>();
  for(int i=0;i<STYLES.length;i++){final String key=STYLES[i][0];final String name=STYLES[i][2];
   String label=(key.equals(t.menuStyle)?"✓ ":"")+STYLES[i][2];
   styles.add(Icons.tile(c,t,STYLES[i][1],label,i,v->{
    st.putS("menuStyle",key);h.toast("Menu: "+name);h.rebuild();}));}
  Ui.grid(c,col,styles,3);
  Ui.groupHeader(c,t,col,"Tamanhos",19); // 2.08 grupo nomeado
  slider(h,col,"Tamanho dos botões","buttonScale",t.buttonScale);
  slider(h,col,"Tamanho dos ícones","iconScale",t.iconScale);
  slider(h,col,"Tamanho dos textos","textScale",t.textScale);
  LinearLayout row=Ui.row(c);
  row.addView(Ui.pill(c,t,"Voltar ao padrão (100%)",v->{
   st.putI("buttonScale",100);st.putI("iconScale",100);st.putI("textScale",100);
   st.putS("menuStyle","pinterest");h.toast("Menu no padrão");h.rebuild();}));
  col.addView(row);
  Ui.groupHeader(c,t,col,"Prévia do menu",19); // 2.08 grupo nomeado
  List<View> preview=new ArrayList<>();
  String[][] sample={{"▦","Pastas"},{"▣","Pranchetas"},{"◎","Sites"},{"◐","Cores"}};
  for(int i=0;i<sample.length;i++){final String nm=sample[i][1];
   preview.add(Icons.menuTile(c,t,sample[i][0],nm,i,v->h.toast(nm)));}
  PinterestMenu.section(c,t,col,"Estudar",preview);
  h.setPlusOptions(PlusOption.page("Temas","✎",()->h.go("Temas")).dup());
  return Ui.scroll(c,col);
 }
 static void slider(Host h,LinearLayout col,String label,String key,int value){
  Context c=h.activity();Theme t=h.theme();
  TextView tv=Ui.text(c,t,label+": "+value+"%",17,true);col.addView(tv);
  SeekBar sb=Ui.seek(c,t);sb.setMax(90); // 70% a 160%
  sb.setProgress(Theme.clampScale(value)-70);
  sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(!u)return;int v=Theme.clampScale(p+70);
    tv.setText(label+": "+v+"%");} // sem putI por evento do dedo
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    // 1.91: grava sem reconstruir/pular; menus voltam atualizados.
    h.store().putIQuiet(key,Theme.clampScale(s.getProgress()+70));
    h.sliderSaved();}});
  col.addView(sb);
  col.addView(Ui.sub(c,t,"Esquerda: menor • Direita: maior"));
 }
}
