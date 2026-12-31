package com.victor.drawingv.core;

/** Quatro temas mutuamente exclusivos (1.93, diagnostico dele
 *  2026-12-28: a foto propria predominava sempre e Claro/Escuro/
 *  Renascimento mudavam por baixo sem aparecer — o app tinha um
 *  tema so). Fonte unica do tema ativo (chave themeMode):
 *  claro, escuro, renascimento ou usuario. O escolhido e o que
 *  aparece no app inteiro: fundo e grading nascem dele, sem
 *  fonte concorrente. A foto propria (bgphoto) e os ajustes
 *  dela (nitidez, textos claros/escuros, acentos da paleta da
 *  foto) sao o Tema do usuario: escolher outro tema nao apaga
 *  nada e voltar restaura tudo como estava. */
public final class ThemeModes{
 private ThemeModes(){}
 public static final String CLARO="claro";
 public static final String ESCURO="escuro";
 public static final String RENASCIMENTO=Renaissance.MODE;
 public static final String USUARIO="usuario";
 public static final String CLARO_FOSCO="claro-fosco"; // 2.04 tecido fosco
 public static final String ESCURO_FOSCO="escuro-fosco";
 public static boolean fosco(String m){return CLARO_FOSCO.equals(m)||ESCURO_FOSCO.equals(m);}
 // Ajustes guardados do Tema do usuario (sobrevivem a troca).
 public static final String K_USER_DARK="userThemeDark";
 public static final String K_USER_SHARP="userBgSharp";
 public static final String K_USER_ACCENT="userAccent";
 public static final String K_USER_ACCENT2="userAccent2";
 static final String K_BEFORE_ACCENT="accentBeforeUser";
 static final String K_BEFORE_ACCENT2="accent2BeforeUser";
 static final String K_MIGRATED="themeV193";

 public static boolean valid(String m){
  return CLARO.equals(m)||ESCURO.equals(m)||fosco(m)
   ||RENASCIMENTO.equals(m)||USUARIO.equals(m);}
 public static boolean isUser(Store st){
  return st!=null&&USUARIO.equals(resolve(st));}
 /** Textos escuros ou claros conforme o tema: claro = textos
  *  pretos, escuro/Renascimento = brancos, usuario = como ele
  *  deixou (padrao: o dark guardado de antes da 1.93). */
 public static boolean darkFor(String mode,Store st){
  if(CLARO.equals(mode)||CLARO_FOSCO.equals(mode))return false;
  if(USUARIO.equals(mode))
   return st.b(K_USER_DARK,st.b("dark",false));
  return true;}

 /** Tema ativo, migrando uma vez (1.93): quem tinha foto de
  *  fundo aplicada migra com o Tema do usuario ativo e o
  *  visual identico ao de antes ate escolher outro; quem nao
  *  tinha mantem o claro/escuro/Renascimento que estava. */
 public static String resolve(Store st){
  String mode=st.s("themeMode","");
  if(!st.b(K_MIGRATED,false)){
   boolean hasPhoto=!st.s("bgphoto","").isEmpty();
   if(hasPhoto){
    if(!st.p.contains(K_USER_DARK))
     st.putB(K_USER_DARK,st.b("dark",false));
    if(!st.p.contains(K_USER_SHARP))
     st.putI(K_USER_SHARP,
      clampSharp(st.i("bgsharp",st.i("bgop",55))));
    if(st.p.contains("accent")&&!st.p.contains(K_USER_ACCENT))
     st.putI(K_USER_ACCENT,st.i("accent",0));
    if(st.p.contains("accent2")&&!st.p.contains(K_USER_ACCENT2))
     st.putI(K_USER_ACCENT2,st.i("accent2",0));
    mode=USUARIO;
   }else if(!valid(mode))
    mode=st.b("dark",false)?ESCURO:CLARO;
   st.putS("themeMode",mode);
   st.putB("dark",darkFor(mode,st));
   st.putB(K_MIGRATED,true);
   return mode;
  }
  if(!valid(mode)){
   mode=st.b("dark",false)?ESCURO:CLARO;
   st.putS("themeMode",mode);}
  return mode;
 }

 /** Escolhe o tema ativo. Sair do Tema do usuario guarda os
  *  ajustes dele; voltar restaura foto, nitidez, textos e
  *  acentos como estavam. A foto nunca e apagada aqui. */
 public static void apply(Store st,String mode){
  if(!valid(mode))return;
  String cur=resolve(st);
  if(USUARIO.equals(cur)&&!USUARIO.equals(mode)){
   st.putI(K_USER_SHARP,
    clampSharp(st.i("bgsharp",st.i("bgop",55))));
   st.putB(K_USER_DARK,st.b(K_USER_DARK,st.b("dark",false)));
   if(st.p.contains("accent"))
    st.putI(K_USER_ACCENT,st.i("accent",0));
   if(st.p.contains("accent2"))
    st.putI(K_USER_ACCENT2,st.i("accent2",0));
   // Acentos de fora do tema dele voltam (ou o padrao do tema
   // novo): a cor da foto nao vaza p/ claro/escuro/Renascimento.
   if(st.p.contains(K_BEFORE_ACCENT)){
    st.putI("accent",st.i(K_BEFORE_ACCENT,0));
    st.putI("accent2",st.i(K_BEFORE_ACCENT2,0));
   }else{
    int[] pal=RENASCIMENTO.equals(mode)
     ?Renaissance.paletteFor(null)
     :ThemeIdentity.paletteForMode(mode,darkFor(mode,st));
    st.putI("accent",pal[0]);st.putI("accent2",pal[1]);}
  }
  if(USUARIO.equals(mode)&&!USUARIO.equals(cur)){
   if(st.p.contains("accent"))
    st.putI(K_BEFORE_ACCENT,st.i("accent",0));
   if(st.p.contains("accent2"))
    st.putI(K_BEFORE_ACCENT2,st.i("accent2",0));
   if(st.p.contains(K_USER_SHARP)){
    int sharp=clampSharp(st.i(K_USER_SHARP,55));
    st.putIQuiet("bgsharp",sharp);
    st.putIQuiet("bgop",sharp);}
   if(st.p.contains(K_USER_ACCENT))
    st.putI("accent",st.i(K_USER_ACCENT,0));
   if(st.p.contains(K_USER_ACCENT2))
    st.putI("accent2",st.i(K_USER_ACCENT2,0));
  }
  st.putS("themeMode",mode);
  st.putB("dark",darkFor(mode,st));
  st.putB(K_MIGRATED,true);
 }
 public static int clampSharp(int v){
  return Math.max(0,Math.min(100,v));}
}
