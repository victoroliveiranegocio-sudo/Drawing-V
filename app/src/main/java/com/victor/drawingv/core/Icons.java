package com.victor.drawingv.core;
import android.content.Context;import android.graphics.*;import android.graphics.drawable.*;import android.view.View;import android.widget.*;
/** Icones do app (1.70, refinamento dele sobre a referencia):
 *  SEM tile, squircle ou borda em volta do icone ou do botao —
 *  so a forma/glifo, em gradiente das cores do fundo/tema, com
 *  sombra difusa de 50% de opacidade e aspecto 3D (luz no topo,
 *  corpo em gradiente, sombra colorida difusa embaixo). Vale
 *  para menu do +, Temas, Perfil, Backup, flutuante e previas:
 *  todos nascem aqui. 1.98: com o pacote Vidro Pastel ativo
 *  (Temas > Icones), o mesmo caminho unico entrega o icone
 *  do pacote pela funcao (rotulo+glifo, core/IconPack) em
 *  TODAS as ocorrencias; o glifo abaixo continua sendo o
 *  pacote padrao, exatamente como era, e a reserva se a
 *  folha do pacote nao carregar. 2.07: com SO TEXTO ativo
 *  (Temas > Icones), tile/menuTile viram linha de texto a
 *  esquerda em largura cheia — sem ImageView, sem buraco,
 *  sem chevron, texto sem corte e toque generoso — e
 *  icon/iconFor devolvem null (quem chama nao cria caixa
 *  vazia). Capas/fotos de conteudo nao passam por aqui. */
public class Icons{
 static int[] cols={0xFF06B6D4,0xFF8B5CF6,0xFFEC4899,0xFFF59E0B,0xFF22C55E,0xFF3B82F6,0xFFEF4444,0xFF14B8A6};
 public static final int SHADOW_ALPHA=128; // 50%
 public static Drawable icon(String glyph,int idx,Theme t){
  return iconFor(null,glyph,idx,t);}
 /** Icone pela funcao (rotulo+glifo): pacote ativo manda,
  *  padrao = glifo em gradiente de sempre. */
 public static Drawable iconFor(String label,String glyph,
   int idx,Theme t){
  if(IconPack.textOnly(t))return null; // 2.07 so textos
  if(IconPack.art(t)){
   Drawable d=IconPack.drawable(IconPack.active(t),
    IconPack.keyFor(label,glyph));
   if(d!=null)return d;}
  return glyphIcon(glyph,idx,t.dark,t.buttonPalette);}
 /** Previa forcada de um pacote (Temas > Icones mostra os
  *  dois lado a lado sem trocar o ativo). */
 public static Drawable iconForced(String pack,String label,
   String glyph,int idx,Theme t){
  // Previa forcada do So Texto nao tem desenho: quem
  // mostra a previa usa a lista de textos (IconPackSettings).
  if(IconPack.SO_TEXTO.equals(IconPack.valid(pack)))return null;
  if(!IconPack.PADRAO.equals(IconPack.valid(pack))){
   Drawable d=IconPack.drawable(pack,
    IconPack.keyFor(label,glyph));
   if(d!=null)return d;}
  return glyphIcon(glyph,idx,t.dark,t.buttonPalette);}
 public static Drawable icon(String glyph,int idx,boolean dark){
  if(IconPack.textOnlyCurrent())return null; // 2.07 so textos
  if(IconPack.artCurrent()){
   Drawable d=IconPack.drawable(IconPack.currentPack(),
    IconPack.keyForGlyph(glyph));
   if(d!=null)return d;}
  return glyphIcon(glyph,idx,dark,cols);}
 /** Amostra de cor (previa de paleta): glifo sempre, nao e
  *  icone de funcao — a cor da amostra e o assunto. */
 public static Drawable sampleIcon(String glyph,int idx,
   boolean dark,int[] palette){
  return glyphIcon(glyph,idx,dark,palette);}
 static Drawable glyphIcon(String glyph,int idx,boolean dark,int[] palette){
  final int ci=Math.floorMod(idx,palette.length),cj=Math.floorMod(idx+1,palette.length);
  final String g=glyph==null?"":glyph;
  return new Drawable(){
   public void draw(Canvas c){
    Rect b=getBounds();float w=b.width(),h=b.height();
    if(w<=0||h<=0||g.isEmpty())return;
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setTextAlign(Paint.Align.CENTER);p.setFakeBoldText(true);
    float size=Math.min(w,h)*0.66f;
    p.setTextSize(size);
    float tw=p.measureText(g);
    if(tw>w*0.94f){size*=w*0.94f/tw;p.setTextSize(size);}
    Paint.FontMetrics fm=p.getFontMetrics();
    float x=b.left+w/2f,y=b.top+h/2f-(fm.ascent+fm.descent)/2f;
    int c1=palette[ci],c2=palette[cj];
    int shadow=ButtonColors.withAlpha(
     ButtonColors.blend(c1,dark?0xFF000000:0xFF1B2A3A,.35f),
     SHADOW_ALPHA);
    p.setShadowLayer(Math.max(6f,w*0.10f),0f,Math.max(3f,h*0.045f),shadow);
    int light=ButtonColors.blend(c1,0xFFFFFFFF,dark?.28f:.38f);
    int deep=ButtonColors.blend(c2,0xFF000000,.18f);
    p.setShader(new LinearGradient(0,b.top+h*0.14f,0,b.top+h*0.88f,
     new int[]{light,c1,deep},new float[]{0f,.45f,1f},
     Shader.TileMode.CLAMP));
    c.drawText(g,x,y,p);
    p.setShadowLayer(0f,0f,0f,0);
    p.setShader(null);
    p.setColor(dark?0x40FFFFFF:0x59FFFFFF);
    c.drawText(g,x,y-Math.max(1f,h*0.012f),p);
   }
   public void setAlpha(int a){} public void setColorFilter(ColorFilter f){}
   public int getOpacity(){return PixelFormat.TRANSLUCENT;}};
 }
 public static LinearLayout tile(Context ctx,Theme t,String glyph,String label,int idx,View.OnClickListener cb){
  return buildTile(ctx,t,glyph,label,idx,cb,false);}
 /** Tile de MENU: segue o estilo de organizacao escolhido em Temas >
  *  Menu e tamanhos. Sem tile/borda atras em nenhum estilo. */
 public static LinearLayout menuTile(Context ctx,Theme t,String glyph,String label,int idx,View.OnClickListener cb){
  return buildTile(ctx,t,glyph,label,idx,cb,true);}
 /** Marca da linha So Texto: Ui.grid colapsa grades so
  *  destas linhas p/ 1 coluna (conteudo nao e afetado). */
 public static final int TEXT_ONLY_TAG=0x64767760;
 /** Linha So Texto (2.07): texto a esquerda em largura
  *  cheia, sem icone/buraco/chevron, sem corte (quebra em
  *  quantas linhas precisar) e altura de toque generosa.
  *  Vale p/ tile e menuTile em qualquer estilo de menu. */
 public static LinearLayout textRow(Context ctx,Theme t,
   String label,int idx,View.OnClickListener cb){
  LinearLayout l=new LinearLayout(ctx);
  l.setOrientation(LinearLayout.HORIZONTAL);
  l.setGravity(android.view.Gravity.CENTER_VERTICAL);
  int padV=t.scaled(t.a11y?20:12,t.buttonScale); // 2.08 grupo juntinho
  l.setPadding(0,padV,t.scaled(16,t.buttonScale),padV);
  l.setBackgroundColor(Color.TRANSPARENT); // sem tile/borda
  l.setOnClickListener(cb);l.setContentDescription(label);
  l.setMinimumHeight(t.scaled(t.a11y?140:104,t.buttonScale)); // 2.08
  l.setTag(TEXT_ONLY_TAG,Boolean.TRUE);
  TextView tv=Ui.text(ctx,t,IconPack.displayLabel(label,t),17,true);
  tv.setGravity(android.view.Gravity.CENTER_VERTICAL
   |android.view.Gravity.START);
  tv.setSingleLine(false);tv.setEllipsize(null);
  tv.setLineSpacing(0,1.12f);
  l.addView(tv,new LinearLayout.LayoutParams(0,
   LinearLayout.LayoutParams.WRAP_CONTENT,1));
  return l;}
 static LinearLayout buildTile(Context ctx,Theme t,String glyph,String label,int idx,View.OnClickListener cb,boolean menu){
  if(IconPack.textOnly(t))return textRow(ctx,t,label,idx,cb);
  if(menu&&PinterestMenu.active(t))return PinterestMenu.row(ctx,t,glyph,label,idx,cb);
  String style=menu?t.menuStyle:"grade2";
  boolean list="lista".equals(style),textOnly="texto".equals(style),iconOnly="icones".equals(style);
  LinearLayout l=new LinearLayout(ctx);
  l.setOrientation(list||textOnly?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
  l.setGravity(list||textOnly?android.view.Gravity.CENTER_VERTICAL:android.view.Gravity.CENTER);
  int pad=t.scaled(14,t.buttonScale);
  l.setPadding(t.scaled(10,t.buttonScale),pad,t.scaled(10,t.buttonScale),pad);
  l.setBackgroundColor(Color.TRANSPARENT);
  l.setOnClickListener(cb);l.setContentDescription(label);
  l.setMinimumHeight(t.scaled(t.a11y?180:120,t.buttonScale));
  if(!textOnly){ImageView iv=new ImageView(ctx);
   iv.setImageDrawable(iconFor(label,glyph,idx,t));
   int icon=t.scaled(110,t.iconScale);
   l.addView(iv,new LinearLayout.LayoutParams(icon,icon));}
  if(!iconOnly){TextView tv=Ui.text(ctx,t,IconPack.displayLabel(label,t),list||textOnly?17:14,true);
   tv.setGravity(list||textOnly?android.view.Gravity.CENTER_VERTICAL:android.view.Gravity.CENTER);
   l.addView(tv);}
  return l;}
}
