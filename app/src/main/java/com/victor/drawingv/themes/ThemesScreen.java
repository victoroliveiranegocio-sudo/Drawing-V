
package com.victor.drawingv.themes;
/** Página Temas: seis temas exclusivos (1.93 + Claro/Escuro
 *  Fosco 2.04/2.05) + seções por página (ThemeSections). */
import android.content.*;import android.graphics.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.util.*;
public class ThemesScreen{
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);col.addView(Ui.text(c,t,"Temas",28,true));
  // 1.93/2.05: seis temas mutuamente exclusivos — o escolhido
  // e o que aparece no app inteiro (fundo e cores nascidos
  // dele). Fosco: tecido e o fundo, sem foto de fundo, grading
  // total sem roxo (branco frio / azul profundo).
  // A foto propria e o Tema do usuario, com tudo dele num lugar
  // so (UserThemeSettings); trocar nao apaga foto nem ajustes.
  String activeName=t.userTheme?"Tema do usuário"
   :t.renaissance?"Renascimento":ThemeModes.CLARO_FOSCO.equals(t.mode)?"Claro Fosco":ThemeModes.ESCURO_FOSCO.equals(t.mode)?"Escuro Fosco":t.dark?"Escuro":"Claro";
  col.addView(Ui.sub(c,t,"Tema ativo: "+activeName
   +". Em Ícones, além dos quatorze pacotes, a opção "
   +"Só Texto desativa os ícones e deixa só textos à "
   +"esquerda no app inteiro. Claro é azul pálido, textos pretos. "
   +"Escuro é teal escuro, textos brancos. Os dois "
   +"combinam com os ícones Gotas de Tinta (adaptativo) "
   +"e Gradiente Pastel nas 4 combinações, em Ícones. "
   +"Claro Fosco é "
   +"tecido fosco branco frio e Escuro Fosco é tecido fosco "
   +"preto/azul profundo, sem roxo mandando: nos dois, a "
   +"textura do tecido é o fundo (sem foto de fundo), com "
   +"janelas, cartões, acentos e textos no tecido e a "
   +"entrada em estampa mesclada. Renascimento traz "
   +"uma obra por página. Tema do usuário é a sua foto "
   +"predominando, com as cores nascendo dela."));
  java.util.List<View> aparencia=new ArrayList<>();
  aparencia.add(Icons.menuTile(c,t,"☀",
   (ThemeModes.CLARO.equals(t.mode)?"✓ ":"")+"Claro",0,
   v->{ThemeModes.apply(st,ThemeModes.CLARO);h.rebuild();}));
  aparencia.add(Icons.menuTile(c,t,"☾",
   (ThemeModes.ESCURO.equals(t.mode)?"✓ ":"")+"Escuro",1,
   v->{ThemeModes.apply(st,ThemeModes.ESCURO);h.rebuild();}));
  aparencia.add(Icons.menuTile(c,t,"☀",
   (ThemeModes.CLARO_FOSCO.equals(t.mode)?"✓ ":"")+"Claro Fosco",0,
   v->{ThemeModes.apply(st,ThemeModes.CLARO_FOSCO);h.rebuild();}));
  aparencia.add(Icons.menuTile(c,t,"☾",
   (ThemeModes.ESCURO_FOSCO.equals(t.mode)?"✓ ":"")+"Escuro Fosco",1,
   v->{ThemeModes.apply(st,ThemeModes.ESCURO_FOSCO);h.rebuild();}));
  aparencia.add(Icons.menuTile(c,t,"🏛",
   (ThemeModes.RENASCIMENTO.equals(t.mode)?"✓ ":"")+"Renascimento",3,
   v->{ThemeModes.apply(st,ThemeModes.RENASCIMENTO);
    h.toast("Tema Renascimento: uma obra por página");h.rebuild();}));
  aparencia.add(Icons.menuTile(c,t,"▣",
   (ThemeModes.USUARIO.equals(t.mode)?"✓ ":"")+"Tema do usuário",2,
   v->{
    if(st.s("bgphoto","").isEmpty()){
     ThemeModes.apply(st,ThemeModes.USUARIO);
     h.toast("Tema do usuário: escolha sua foto");
     UserThemeSettings.open(h);}
    else{ThemeModes.apply(st,ThemeModes.USUARIO);
     h.toast("Tema do usuário ativo");h.rebuild();}}));
  aparencia.add(Icons.menuTile(c,t,"✦","Configurar Tema do usuário",5,
   v->UserThemeSettings.open(h)));
  aparencia.add(Icons.menuTile(c,t,"🏛","Museu de Bolso",4,
   v->h.go("Museu de Bolso")));
  aparencia.add(Icons.menuTile(c,t,"✎","Ícones",7,
   v->h.show(IconPackSettings.build(h),"Ícones",
    ()->IconPackSettings.build(h))));
  aparencia.add(Icons.menuTile(c,t,"◎","Profundidade de campo",6,
   v->h.show(DepthSettings.build(h),"Profundidade de campo",
    ()->DepthSettings.build(h))));
  PinterestMenu.section(c,t,col,"Aparência",aparencia);
  java.util.List<View> porPagina=new ArrayList<>();
  for(int i=0;i<ThemeSections.SECTIONS.length;i++){
   final String key=ThemeSections.SECTIONS[i][0];
   porPagina.add(Icons.menuTile(c,t,ThemeSections.SECTIONS[i][1],
    ThemeSections.SECTIONS[i][2],i,
    v->ThemeSections.open(h,key)));}
  PinterestMenu.section(c,t,col,"Configurações por página",porPagina);
  // 2.07 So Texto: tudo isto esta na pagina/secoes — sem flutuante.
  h.setPlusOptions(
   PlusOption.page("App inteiro","✦",()->ThemeSections.open(h,"app")).dup(),
   PlusOption.page("Início","⌂",()->ThemeSections.open(h,"inicio")).dup(),
   PlusOption.page("Paleta do app","◐",()->h.show(AppPaletteSettings.build(h),"Paleta do app",()->AppPaletteSettings.build(h))).dup(),
   PlusOption.page("Foto de perfil","◉",()->h.show(ProfilePhotoSettings.build(h),"Foto de perfil",()->ProfilePhotoSettings.build(h))).dup(),
   PlusOption.page("Animações e transições","◷",()->h.show(AnimSpeed.build(h),"Animações e transições",()->AnimSpeed.build(h))).dup(),
   PlusOption.page("Tema do usuário","▣",()->UserThemeSettings.open(h)).dup());
  return Ui.scroll(c,col);
 }
 static void palette(Host h){
  // Decode + amostragem fora da UI (antes travava ao tocar).
  String path=h.store().s("bgphoto","");
  com.victor.drawingv.core.ActionNet.io(null,()->{
   Bitmap b=Ui.load(path,200);
   if(b==null){h.activity().runOnUiThread(()->
    h.toast("Escolha a foto do seu tema primeiro"));return;}
   long r=0,g=0,bl=0;int n=0;
   for(int x=0;x<b.getWidth();x+=8)for(int y=0;y<b.getHeight();y+=8){int px=b.getPixel(x,y);
    r+=Color.red(px);g+=Color.green(px);bl+=Color.blue(px);n++;}
   if(n==0)return;
   int avg=Color.rgb((int)(r/n),(int)(g/n),(int)(bl/n));
   float[] hsv=new float[3];Color.colorToHSV(avg,hsv);
   int a1=Color.HSVToColor(new float[]{hsv[0],.8f,.95f});
   int a2=Color.HSVToColor(new float[]{(hsv[0]+60)%360,.8f,.95f});
   // 1.93: acentos da foto sao do Tema do usuario; so mandam
   // ao vivo com ele ativo, guardados p/ quando ele voltar.
   h.store().putI(ThemeModes.K_USER_ACCENT,a1);
   h.store().putI(ThemeModes.K_USER_ACCENT2,a2);
   if(ThemeModes.isUser(h.store())){
    h.store().putI("accent",a1);h.store().putI("accent2",a2);}
   h.activity().runOnUiThread(()->{
    if(h.activity().isFinishing())return;
    h.toast("Paleta aplicada da foto");h.rebuild();});
  });}
}
