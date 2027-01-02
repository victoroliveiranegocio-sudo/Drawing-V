package com.victor.drawingv.themes;
import android.content.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import com.victor.drawingv.home.*;
import java.io.*;import java.util.*;
/** Capa da inicial em Temas (1.96, pedido dele): trocar e
 *  remover a capa moram aqui, em Temas > Inicio — segurar
 *  na capa/inferior da inicial nao abre menu de arquivo.
 *  A mesma capa vale p/ Inicial e Perfil (chave "cover");
 *  trocar/remover remonta a composta da inicial e o Perfil
 *  volta atualizado pela rede de acao. */
public class HomeCoverSettings{
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Capa da inicial",28,true));
  col.addView(Ui.sub(c,t,"A imagem de cima da tela inicial (a mesma do Perfil), dissolvendo no fundo. Na inicial ela é só ambientação: tocar ou segurar não abre nada — a configuração fica aqui em Temas."));
  String cur=st.s("cover","");
  if(!cur.isEmpty()&&new File(cur).exists()){
   CoverFadeView preview=new CoverFadeView(c);
   preview.setFallbackColor(t.accent);
   col.addView(preview,new LinearLayout.LayoutParams(-1,560));
   // Previa hi-res, mesmo caminho da Inicial/Perfil (1.82).
   boolean cached=ImageLoader.cachedHiRes(cur,
    ImageLoader.DISPLAY_MAX)!=null;
   ImageLoader.loadDisplayFor(preview,cur,ImageLoader.DISPLAY_MAX,
    bmp->preview.post(()->{if(bmp==null)return;
     preview.setImageBitmap(bmp);
     if(!cached)Motion.fadeIn(preview);}));
   col.addView(Ui.sub(c,t,"Atual — trocar ou remover aqui; a inicial remonta a cena já pronta."));
  }else col.addView(Ui.sub(c,t,"Nenhuma capa ainda — a inicial fica com o fundo do tema até você escolher uma."));
  List<View> choose=new ArrayList<>();
  choose.add(Icons.menuTile(c,t,"▣","Trocar capa (galeria)",0,
   v->h.pickImage(31)));
  PinterestMenu.section(c,t,col,"Escolher imagem",choose);
  List<View> now=new ArrayList<>();
  now.add(Icons.menuTile(c,t,"⌂","Ver na inicial",4,
   v->h.go("Início")));
  if(!cur.isEmpty())now.add(Icons.menuTile(c,t,"✕","Remover capa",5,
   v->{st.putS("cover","");h.toast("Capa removida");h.rebuild();}));
  PinterestMenu.section(c,t,col,"Atual",now);
  h.setPlusOptions(
   new PlusOption("Trocar capa (galeria)","▣",()->h.pickImage(31)).dup(), // tile na pagina
   PlusOption.page("Imagem inferior","▭",
    ()->h.show(HomeLowerImage.build(h),"Imagem inferior de início",
     ()->HomeLowerImage.build(h))).dup(), // Temas > Inicio
   PlusOption.page("Temas","✎",()->h.go("Temas")).dup()); // voltar
  return Ui.scroll(c,col);
 }
}
