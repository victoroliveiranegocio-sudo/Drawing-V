
package com.victor.drawingv.core;
/** Estado visual ativo: modo, cores, fonte e intensidades (fundo, blur das janelas). */
import android.graphics.*;
public class Theme{
 static final java.util.Map<String,Typeface> FONT_CACHE=new java.util.HashMap<>();
 static{ActionNet.registerCache("theme-font",level->clearFontCache());}
 public static void clearFontCache(){synchronized(FONT_CACHE){FONT_CACHE.clear();}}
 Store store;
 public boolean dark; public String font="Padrão"; public boolean a11y; public int accent=0xFF2F7FC4, accent2=0xFF7FB6DE; // azul gelo (ref. claro)
 public int bgSharpness=55; // 0 desfocado, 100 nitido
 public int popupBlur=70; // 1.75: intensidade do desfoque real das janelas flutuantes (0-100)
 public static int clampPopupBlur(int v){return Math.max(0,Math.min(100,v));}
 public String menuStyle="pinterest";
 public String buttonColorMode=ButtonColors.FUNDO; public int[] buttonPalette;
 // Foto de perfil (1.70, Temas > Foto de perfil): formato, tamanho e
 // borda opcional valem na inicial E no perfil. Chaves Store:
 // profileShape/profileSize/profileBorderHue/profileBorderWidth.
 public String profileShape="quadrada"; public int profileSize=100;
 public int profileBorderHue=-1,profileBorderWidth=0;
 public int buttonColor(int idx){return buttonPalette[Math.floorMod(idx,buttonPalette.length)];}
 public int buttonColor2(int idx){return buttonPalette[Math.floorMod(idx+1,buttonPalette.length)];} public int buttonScale=100,iconScale=100,textScale=100; // organizacao/tamanhos do menu (1.31)
 public Theme(Store st){store=st;dark=st.b("dark",false);font=st.s("font","Padrão");a11y=st.b("a11y",false);accent=st.i("accent",accent);accent2=st.i("accent2",accent2);bgSharpness=Math.max(0,Math.min(100,st.i("bgsharp",st.i("bgop",55))));menuStyle=st.s("menuStyle","pinterest");
  if(!st.b("menuStyleV135",false)){ // migra uma vez p/ o layout Pinterest,
   // preservando estilo diferente que ele ja tenha escolhido de proposito
   if("grade2".equals(menuStyle)){menuStyle="pinterest";st.putS("menuStyle",menuStyle);}
   st.putB("menuStyleV135",true);}buttonScale=clampScale(st.i("buttonScale",100));iconScale=clampScale(st.i("iconScale",100));textScale=clampScale(st.i("textScale",100));
  buttonColorMode=ButtonColors.valid(st.s(ButtonColors.KEY,ButtonColors.FUNDO));
  buttonPalette=ButtonColors.palette(st,dark,accent,accent2);
  profileShape=ProfilePhotoView.validShape(st.s("profileShape","quadrada"));
  profileSize=Math.max(70,Math.min(140,st.i("profileSize",100)));
  profileBorderHue=st.i("profileBorderHue",-1);
  if(profileBorderHue>=0)profileBorderHue%=360;
  profileBorderWidth=Math.max(0,Math.min(28,st.i("profileBorderWidth",0)));
  popupBlur=clampPopupBlur(st.i("popupBlur",70));}
 public static int clampScale(int v){return Math.max(70,Math.min(160,v));}
 public int scaled(int base,int pct){return Math.max(1,Math.round(base*clampScale(pct)/100f));}
 public float scaledText(float sp){return sp*clampScale(textScale)/100f;}
 public int menuCols(){if("grade3".equals(menuStyle)||"icones".equals(menuStyle))return 3;if("grade4".equals(menuStyle))return 4;if("lista".equals(menuStyle)||"texto".equals(menuStyle)||PinterestMenu.STYLE.equals(menuStyle))return 1;return 2;}
 // 1.70 referencias dele: claro = azul gelo/branco frio (imagem 1),
 // escuro = preto/cinza prata (imagem 3). Texto fixo do modo, sem
 // adaptativo; harmonia com o fundo vem das cores dos botoes/icones
 // (ButtonColors modo fundo/paleta) mescladas sobre estas bases.
 public int bg(){return dark?0xFF050607:0xFFF2F7FC;}
 public int text(){return dark?0xFFFFFFFF:0xFF0B1622;}
 public int sub(){return dark?0xFFD6DADE:0xFF2B3D52;} // prata no escuro
 public int card(){return dark?0xCC17191C:0xCCFFFFFF;}
 public Typeface typeface(boolean bold){Typeface base=null;
  if(font!=null&&font.startsWith("ext:")&&store!=null){ // fonte externa instalada
   java.io.File ff=new java.io.File(store.dir("fonts"),font.substring(4));
   String key=ff.getAbsolutePath()+"@"+ff.lastModified();
   synchronized(FONT_CACHE){base=FONT_CACHE.get(key);}
   if(base==null&&ff.exists()){try{base=Typeface.createFromFile(ff);}catch(Exception ignored){}
    if(base!=null)synchronized(FONT_CACHE){FONT_CACHE.put(key,base);}}}
  if(base!=null)return bold?Typeface.create(base,Typeface.BOLD):base;
  if("Serifada".equals(font))base=Typeface.SERIF;
  else if("Monoespaçada".equals(font))base=Typeface.MONOSPACE;
  else if("Condensada".equals(font))base=Typeface.create("sans-serif-condensed",Typeface.NORMAL);
  else if("Arredondada".equals(font))base=Typeface.create("sans-serif-rounded",Typeface.NORMAL);
  else base=Typeface.DEFAULT;
  return bold?Typeface.create(base,Typeface.BOLD):base;}
 public int glass(){return dark?0xB317191C:0xB3F4F9FF;}
}
