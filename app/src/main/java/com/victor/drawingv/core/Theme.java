
package com.victor.drawingv.core;
/** Estado visual ativo: modo, cores, fonte e intensidades (fundo, blur das janelas). */
import android.graphics.*;
public class Theme{
 static final java.util.Map<String,Typeface> FONT_CACHE=new java.util.HashMap<>();
 static{ActionNet.registerCache("theme-font",level->clearFontCache());}
 public static void clearFontCache(){synchronized(FONT_CACHE){FONT_CACHE.clear();}}
 Store store;
 public boolean dark; public boolean fosco; public boolean renaissance; public boolean userTheme; public String mode=ThemeModes.CLARO; /* 1.93: quatro temas exclusivos (core/ThemeModes) */ public String font="Padrão"; public boolean a11y; public int accent=ThemeIdentity.PALETTE_LIGHT[0], accent2=ThemeIdentity.PALETTE_LIGHT[1]; // identidade 1.83
 public int bgSharpness=55; // 0 desfocado, 100 nitido
 public int popupBlur=70; // 1.75: intensidade do desfoque real das janelas flutuantes (0-100)
 public int depth=Depth.DEFAULT; // 1.90: profundidade de campo (0-100, 0=visual anterior exato)
 public static int clampPopupBlur(int v){return Math.max(0,Math.min(100,v));}
 public String menuStyle="pinterest";
 public String iconPack=IconPack.PADRAO; // 1.98 pacote de icones (Temas > Icones)
 public String buttonColorMode=ButtonColors.FUNDO; public int[] buttonPalette;
 // Foto de perfil (1.70, Temas > Foto de perfil): formato, tamanho e
 // borda opcional valem na inicial E no perfil. Chaves Store:
 // profileShape/profileSize/profileBorderHue/profileBorderWidth.
 public String profileShape="quadrada"; public int profileSize=100;
 public int profileBorderHue=-1,profileBorderWidth=0;
 public int buttonColor(int idx){return buttonPalette[Math.floorMod(idx,buttonPalette.length)];}
 public int buttonColor2(int idx){return buttonPalette[Math.floorMod(idx+1,buttonPalette.length)];} public int buttonScale=100,iconScale=100,textScale=100; // organizacao/tamanhos do menu (1.31)
 public Theme(Store st){store=st;mode=ThemeModes.resolve(st);fosco=ThemeModes.fosco(mode);renaissance=ThemeModes.RENASCIMENTO.equals(mode);userTheme=ThemeModes.USUARIO.equals(mode);
  dark=ThemeModes.darkFor(mode,st);font=st.s("font","Padrão");a11y=st.b("a11y",false);accent=st.i("accent",renaissance?Renaissance.paletteFor(null)[0]:ThemeIdentity.paletteForMode(mode,dark)[0]);accent2=st.i("accent2",renaissance?Renaissance.paletteFor(null)[1]:ThemeIdentity.paletteForMode(mode,dark)[1]);
  // 2.05: nos temas fosco o acento e o da paleta fosco, nao
  // o roxo guardado do claro/escuro antigo (vazava em linha
  // de prancheta, ondas, capa vazia). So no Theme: o Store
  // nao muda, voltar ao tema antigo restaura o acento dele.
  if(fosco){int[] fp=ThemeIdentity.paletteForMode(mode,dark);
   accent=fp[0];accent2=fp[1];}
  // 2.06: acento salvo antigo do claro/escuro (roxo/violeta
  // das paletas anteriores) nao vaza no grading novo: so no
  // Theme, sem tocar o Store; acento escolhido de verdade
  // (fora dos seis valores antigos) fica preservado.
  if(ThemeModes.CLARO.equals(mode)
   ||ThemeModes.ESCURO.equals(mode)){
   int[] np=ThemeIdentity.paletteForMode(mode,dark);
   if(oldAccent206(accent))accent=np[0];
   if(oldAccent206(accent2))accent2=np[1];}bgSharpness=Math.max(0,Math.min(100,st.i("bgsharp",st.i("bgop",55))));menuStyle=st.s("menuStyle","pinterest");
  // 2.06 migracao unica do pacote padrao: quem nunca
  // escolheu pacote (sem a chave iconPack) ganha Gotas de
  // Tinta; quem escolheu qualquer um, inclusive o Padrao
  // (chave presente), continua nele. Instalacao nova nasce
  // Claro + Gotas de Tinta.
  if(!st.p.contains(IconPack.KEY)
   &&!st.b("iconPackV206",false)){
   st.putS(IconPack.KEY,IconPack.GOTAS_TINTA);
   st.putB("iconPackV206",true);}
  iconPack=IconPack.valid(st.s(IconPack.KEY,IconPack.PADRAO));IconPack.setCurrent(iconPack);IconPack.setMode(mode);IconPack.setDarkTheme(dark);IconPack.init(st.ctx);
  if(!st.b("menuStyleV135",false)){ // migra uma vez p/ o layout Pinterest,
   // preservando estilo diferente que ele ja tenha escolhido de proposito
   if("grade2".equals(menuStyle)){menuStyle="pinterest";st.putS("menuStyle",menuStyle);}
   st.putB("menuStyleV135",true);}buttonScale=clampScale(st.i("buttonScale",100));iconScale=clampScale(st.i("iconScale",100));textScale=clampScale(st.i("textScale",100));
  buttonColorMode=ButtonColors.valid(st.s(ButtonColors.KEY,ButtonColors.FUNDO));
  // 1.93: grading nasce do tema ATIVO; a foto so manda no Tema do usuario.
  if(renaissance&&ButtonColors.FUNDO.equals(buttonColorMode))buttonPalette=Renaissance.paletteFor(null);else buttonPalette=ButtonColors.palette(st,dark,accent,accent2);
  profileShape=ProfilePhotoView.validShape(st.s("profileShape","quadrada"));
  profileSize=Math.max(70,Math.min(140,st.i("profileSize",100)));
  profileBorderHue=st.i("profileBorderHue",-1);
  if(profileBorderHue>=0)profileBorderHue%=360;
  profileBorderWidth=Math.max(0,Math.min(28,st.i("profileBorderWidth",0)));
  popupBlur=clampPopupBlur(st.i("popupBlur",70));
  depth=Depth.value(st);}
 /** Copia leve (2.05): o preload prepara o fundo do modo
  *  ALVO com dark/modo/fosco dele — a chave do preparado
  *  (Depth.preparedKey) inclui o dark, entao preparar o
  *  modo oposto com o Theme ativo guardava sob chave que a
  *  troca de tema nunca pedia (fundo surgindo depois). */
 Theme(Theme o){store=o.store;dark=o.dark;fosco=o.fosco;
  renaissance=o.renaissance;userTheme=o.userTheme;mode=o.mode;
  font=o.font;a11y=o.a11y;accent=o.accent;accent2=o.accent2;
  bgSharpness=o.bgSharpness;popupBlur=o.popupBlur;depth=o.depth;
  menuStyle=o.menuStyle;iconPack=o.iconPack;
  buttonColorMode=o.buttonColorMode;
  buttonPalette=o.buttonPalette==null?null:o.buttonPalette.clone();
  profileShape=o.profileShape;profileSize=o.profileSize;
  profileBorderHue=o.profileBorderHue;
  profileBorderWidth=o.profileBorderWidth;
  buttonScale=o.buttonScale;iconScale=o.iconScale;
  textScale=o.textScale;}
 // Seis acentos antigos claro/escuro (paletas pre-2.06).
 static boolean oldAccent206(int c){
  return c==0xFF5B54D6||c==0xFFC24FA6||c==0xFF7C4DE0
   ||c==0xFFB07CFF||c==0xFFC86BFF||c==0xFF7C8CFF;}
 public static int clampScale(int v){return Math.max(70,Math.min(160,v));}
 public int scaled(int base,int pct){return Math.max(1,Math.round(base*clampScale(pct)/100f));}
 public float scaledText(float sp){return sp*clampScale(textScale)/100f;}
 /** 2.07 So Texto: menus/paginas/janelas so com textos
  *  a esquerda; o estilo de menu escolhido volta a valer
  *  ao escolher um pacote de icones. */
 public boolean textOnly(){return IconPack.textOnly(this);}
 public int menuCols(){if(textOnly())return 1;if("grade3".equals(menuStyle)||"icones".equals(menuStyle))return 3;if("grade4".equals(menuStyle))return 4;if("lista".equals(menuStyle)||"texto".equals(menuStyle)||PinterestMenu.STYLE.equals(menuStyle))return 1;return 2;}
 // Identidades dele (ThemeIdentity, 2.06): claro azul
 // palido com textos PRETOS; escuro teal escuro com
 // textos BRANCOS. Texto fixo do modo, sem adaptativo; grading
 // geral nasce da imagem que esta de fundo (identidade do tema
 // do tema ativo; a foto propria e o Tema do usuario, 1.93).
 public int bg(){return renaissance?Renaissance.BG:fosco?(dark?ThemeIdentity.BG_DARK_FOSCO:ThemeIdentity.BG_LIGHT_FOSCO):ThemeIdentity.bg(dark);}
 public int text(){return renaissance?Renaissance.TEXT:fosco?(dark?ThemeIdentity.TEXT_DARK_FOSCO:ThemeIdentity.TEXT_LIGHT_FOSCO):dark?ThemeIdentity.TEXT_DARK:ThemeIdentity.TEXT_LIGHT;}
 public int sub(){return renaissance?Renaissance.SUB:fosco?(dark?ThemeIdentity.SUB_DARK_FOSCO:ThemeIdentity.SUB_LIGHT_FOSCO):dark?ThemeIdentity.SUB_DARK:ThemeIdentity.SUB_LIGHT;}
 public int card(){return renaissance?Renaissance.CARD:fosco?(dark?ThemeIdentity.CARD_DARK_FOSCO:ThemeIdentity.CARD_LIGHT_FOSCO):dark?ThemeIdentity.CARD_DARK:ThemeIdentity.CARD_LIGHT;}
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
 public int glass(){return renaissance?Renaissance.GLASS:fosco?(dark?ThemeIdentity.GLASS_DARK_FOSCO:ThemeIdentity.GLASS_LIGHT_FOSCO):dark?ThemeIdentity.GLASS_DARK:ThemeIdentity.GLASS_LIGHT;}
}
