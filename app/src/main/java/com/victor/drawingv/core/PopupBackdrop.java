package com.victor.drawingv.core;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
/** Fundo das janelas flutuantes: veu leve + RESERVA alinhada.
 *
 *  1.85 (relato dele, print de Pranchetas > Adicionar estudo): o
 *  fundo dentro da janela era SIMULADO e nao correspondia ao que
 *  estava atras (miniaturas/textos nitidos fora, manchas falsas
 *  dentro). Verdade: ate a 1.84 quem pintava era uma captura da
 *  tela reduzida a 1/4, esmagada de novo p/ ~76px de largura e
 *  esticada com box blur, opaca por cima de tudo — e o blur real
 *  do sistema, embora chamado, nunca aparecia (janela sem tema
 *  translucido e captura opaca cobrindo). As formas se perdiam.
 *
 *  Agora o caminho principal e o desfoque REAL do sistema
 *  (GlassPopup31: setBackgroundBlurRadius, so dentro da janela,
 *  fora nitido) e este arquivo so entrega:
 *  1. veil(): o veu leve arredondado (tinta do tema 35%/50% +
 *     brilho fosco no topo) que e o fundo da JANELA — o sistema
 *     borra atras dele, recortado nos mesmos cantos. Com o
 *     regulador em 0% e so ele sobre o fundo real nitido.
 *  2. applyFallback(): RESERVA somente onde o sistema nao borra
 *     entre janelas (API < 31 ou isCrossWindowBlurEnabled falso:
 *     GPU sem suporte, economia de bateria, HyperOS). Captura a
 *     regiao EXATA da janela ja posicionada (com margem do raio
 *     p/ a borda ter continuidade com o fora), a 1/2 do tamanho,
 *     box blur deslizante 3 passadas no raio do regulador e
 *     recorta a area exata: forma/cor dentro = a de fora borrada,
 *     no mesmo lugar. Nunca captura estimada pre-show, nunca
 *     esmagar p/ mancha generica. Se nem capturar der, quem chama
 *     usa o vidro quase opaco do tema (leitura nunca sobre fundo
 *     nitido sem veu).
 *
 *  1.86 (print dele: esporas pontudas claras nos 4 cantos):
 *  causa provada - a regiao do blur real do sistema imita os
 *  limites/cantos do OUTLINE do fundo da janela, e o
 *  Drawable.getOutline padrao e o retangulo QUADRADO dos
 *  limites. VeilDrawable/StretchDrawable desenhavam
 *  arredondado mas nao declaravam getOutline: o sistema
 *  borrava o quadrado inteiro e sobrava blur claro fora dos
 *  cantos 36dp. Agora os dois declaram outline arredondado
 *  (mesmo raio) e recortam o desenho pelo mesmo canto; o
 *  vidro reserva (GradientDrawable) ja declarava. Nenhuma
 *  camada quadrada fora do outline, em janela nenhuma. */
final class PopupBackdrop{
 // 1.81: veu LEVE (escuro 35%, claro 50%). O veu antigo (60%/80%)
 // escondia o desfoque ate virar cor chapada. Mantido na 1.85:
 // sobre o blur real ele so da contraste de leitura.
 static final int BACKDROP_TINT_DARK=0x590E1B20;  // veu escuro 35% (teal 2.06)
 static final int BACKDROP_TINT_LIGHT=0x80E8EEF5; // veu claro 50% (azul palido 2.06)
 static final int BACKDROP_TINT_RENA=0x59140E08; // veu Renascimento 35% (marrom 1.92)
 // 2.05 fosco: mesmo veu leve, na tinta do tecido (azul-
 // noite 35% / branco frio 50%), sem o roxo/lavanda antigos.
 static final int BACKDROP_TINT_DARK_FOSCO=0x59050A14;
 static final int BACKDROP_TINT_LIGHT_FOSCO=0x80F1F4F7;
 static int tintFor(Theme t){
  return t.renaissance?BACKDROP_TINT_RENA
   :t.fosco?(t.dark?BACKDROP_TINT_DARK_FOSCO:BACKDROP_TINT_LIGHT_FOSCO)
   :t.dark?BACKDROP_TINT_DARK:BACKDROP_TINT_LIGHT;}
 private static final float FALLBACK_SCALE=0.5f;  // reserva a 1/2, sem esmagar
 private PopupBackdrop(){}

 /** Veu leve arredondado: fundo da janela sobre o blur real. */
 static Drawable veil(Theme t,float radiusPx){
  return new VeilDrawable(tintFor(t),
   t.dark,radiusPx,Depth.windowEdgeColor(t.depth,t.dark));
 }
 /** Veu + brilho fosco dissolvendo do topo, cantos da janela. */
 static final class VeilDrawable extends Drawable{
  private final int tint;private final boolean dark;
  private final float radius;private final int edge;
  private final Paint paint=new Paint();
  VeilDrawable(int tint,boolean dark,float radius,int edge){
   this.tint=tint;this.dark=dark;this.radius=radius;this.edge=edge;}
  // 1.86: outline arredondado = regiao do blur do sistema e
  // da sombra; sem ele o padrao e quadrado (esporas nos cantos).
  public void getOutline(Outline outline){
   Rect b=getBounds();
   outline.setRoundRect(b.left,b.top,b.right,b.bottom,radius);
   outline.setAlpha(1f);
  }
  public void draw(Canvas canvas){
   Rect b=getBounds();if(b.width()<1||b.height()<1)return;
   RectF rf=new RectF(b);
   int save=canvas.save();
   Path clip=new Path();
   clip.addRoundRect(rf,radius,radius,Path.Direction.CW);
   canvas.clipPath(clip);
   paint.setShader(null);paint.setColor(tint);
   canvas.drawRoundRect(rf,radius,radius,paint);
   // Brilho fosco elegante: luz difusa no topo dissolvendo p/
   // baixo, sem borda nem faixa — reflexo do vidro, nao tile.
   paint.setShader(new LinearGradient(0,b.top,0,b.bottom,
    dark?0x2EFFFFFF:0x40FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));
   canvas.drawRoundRect(rf,radius,radius,paint);
   paint.setShader(null);
   // 1.90: borda luminosa fina de proximidade, recortada pelo
   // mesmo canto (dentro do clip acima, sem espora); alpha 0
   // em depth=0 mantem o veu exato da 1.89.
   if(Color.alpha(edge)>0){
    float lw=Math.max(1f,radius/36f);
    paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(lw);
    paint.setColor(edge);
    RectF inner=new RectF(rf);inner.inset(lw/2f,lw/2f);
    canvas.drawRoundRect(inner,Math.max(0f,radius-lw/2f),
     Math.max(0f,radius-lw/2f),paint);
    paint.setStyle(Paint.Style.FILL);}
   canvas.restoreToCount(save);
  }
  public void setAlpha(int a){paint.setAlpha(a);}
  public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  public int getIntrinsicWidth(){return -1;}
  public int getIntrinsicHeight(){return -1;}
 }

 /** RESERVA alinhada (so sem blur real do sistema, regulador
  *  > 0): captura a regiao exata da janela ja na tela, borra no
  *  raio do regulador e pinta como fundo da janela. Devolve
  *  false se nao deu p/ capturar (quem chama usa o vidro opaco).
  *  Idempotente pela chave posicao+tamanho+tema+intensidade:
  *  teclado/redimensionar recaptura no lugar novo. */
 static boolean applyFallback(Dialog d,Theme t){
  try{
   Activity a=activityOf(d.getContext());
   if(a==null||a.getWindow()==null||d.getWindow()==null)return false;
   View behind=a.getWindow().getDecorView();
   View decor=d.getWindow().getDecorView();
   int bw=behind.getWidth(),bh=behind.getHeight();
   int width=decor.getWidth(),height=decor.getHeight();
   if(bw<2||bh<2||width<2||height<2||!d.isShowing())return false;
   int blur=Theme.clampPopupBlur(t.popupBlur);
   if(blur<=0)return false; // 0%: veu sobre o fundo real nitido
   int[] dl=new int[2],bl=new int[2];
   decor.getLocationOnScreen(dl);behind.getLocationOnScreen(bl);
   int left=dl[0]-bl[0],top=dl[1]-bl[1];
   String key="fb"+left+","+top+" "+width+"x"+height
    +t.mode+"b"+blur+"p"+Depth.clamp(t.depth);
   if(key.equals(decor.getTag(0x64767732))){
    // Ja capturado: repinta o mesmo fundo (um apply() posterior
    // pode ter posto o veu por cima no caminho).
    Object prev=decor.getTag(0x64767736);
    if(prev instanceof Drawable)
     d.getWindow().setBackgroundDrawable((Drawable)prev);
    return true;
   }
   int radiusPx=Math.round(GlassPopup.POPUP_BLUR_RADIUS*blur/70f);
   // Margem do raio em volta: a borda borrada nasce do que esta
   // fora da janela tambem, continuidade igual ao blur real.
   int rx=Math.max(0,left-radiusPx),ry=Math.max(0,top-radiusPx);
   int rw=Math.min(bw,left+width+radiusPx)-rx;
   int rh=Math.min(bh,top+height+radiusPx)-ry;
   if(rw<2||rh<2)return false;
   float scale=FALLBACK_SCALE;
   if((long)rw*rh>1600000L)scale=0.35f; // teto de memoria
   int sw=Math.max(2,Math.round(rw*scale));
   int sh=Math.max(2,Math.round(rh*scale));
   Bitmap shot=Bitmap.createBitmap(sw,sh,Bitmap.Config.ARGB_8888);
   Canvas sc=new Canvas(shot);
   // Base do tema onde a tela de tras for transparente: nunca
   // buraco mostrando o fundo nitido atraves da reserva.
   sc.drawColor(t.bg());
   sc.scale(scale,scale);
   sc.translate(-rx,-ry);
   behind.draw(sc); // a janela e outra window, nao entra
   // Blur no raio do regulador (3 passadas de box deslizante
   // aproxima o gaussiano do sistema), sem reduzir as formas.
   int r=Math.max(1,Math.round(radiusPx*scale/2f));
   Bitmap blurred=boxBlur(shot,r);
   // Recorte da area EXATA da janela dentro da captura com margem.
   int cx=clamp(Math.round((left-rx)*scale),0,sw-1);
   int cy=clamp(Math.round((top-ry)*scale),0,sh-1);
   int cw=clamp(Math.round(width*scale),1,sw-cx);
   int ch=clamp(Math.round(height*scale),1,sh-cy);
   Bitmap out=Bitmap.createBitmap(cw,ch,Bitmap.Config.ARGB_8888);
   Canvas oc=new Canvas(out);
   Path clip=new Path();
   float corner=GlassPopup.POPUP_RADIUS_DP
    *decor.getResources().getDisplayMetrics().density*scale;
   clip.addRoundRect(new RectF(0,0,cw,ch),corner,corner,
    Path.Direction.CW);
   oc.clipPath(clip);
   Paint p=new Paint(Paint.FILTER_BITMAP_FLAG);
   oc.drawBitmap(blurred,new Rect(cx,cy,cx+cw,cy+ch),
    new RectF(0,0,cw,ch),p);
   blurred.recycle();
   oc.drawColor(tintFor(t));
   Paint sheen=new Paint();
   int fh=ch;
   sheen.setShader(new LinearGradient(0,0,0,fh,
    t.dark?0x2EFFFFFF:0x40FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));
   oc.drawRect(0,0,cw,ch,sheen);
   StretchDrawable bg=new StretchDrawable(out,
    GlassPopup.POPUP_RADIUS_DP
     *decor.getResources().getDisplayMetrics().density,
    Depth.windowEdgeColor(t.depth,t.dark));
   d.getWindow().setBackgroundDrawable(bg);
   decor.setTag(0x64767736,bg);
   decor.setTag(0x64767732,key);
   return true;
  }catch(Exception e){return false;}
 }
 /** Fundo que estica p/ os limites da janela SEM impor tamanho
  *  minimo: o BitmapDrawable antigo tinha a altura do bitmap como
  *  minimo e a janela de um campo so nascia com um vazio gigante
  *  embaixo (print do "Ex.: maos — alta"). Blur esticado nao marca. */
 static final class StretchDrawable extends Drawable{
  private final Bitmap bmp;private final float radius;
  private final int edge;
  private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
  StretchDrawable(Bitmap b,float radiusPx,int edge){
   bmp=b;radius=radiusPx;this.edge=edge;}
  // 1.86: mesmo outline arredondado do veu (sombra/blur nao
  // podem nascer do retangulo quadrado padrao).
  public void getOutline(Outline outline){
   Rect b=getBounds();
   outline.setRoundRect(b.left,b.top,b.right,b.bottom,radius);
   outline.setAlpha(1f);
  }
  public void draw(Canvas canvas){
   if(bmp==null||bmp.isRecycled())return;
   Rect b=getBounds();if(b.width()<1||b.height()<1)return;
   int save=canvas.save();
   Path clip=new Path();
   clip.addRoundRect(new RectF(b),radius,radius,Path.Direction.CW);
   canvas.clipPath(clip);
   canvas.drawBitmap(bmp,null,b,paint);
   // 1.90: mesma borda luminosa da reserva, dentro do canto.
   if(Color.alpha(edge)>0){
    float lw=Math.max(1f,radius/36f);
    Paint ep=new Paint(Paint.ANTI_ALIAS_FLAG);
    ep.setStyle(Paint.Style.STROKE);ep.setStrokeWidth(lw);
    ep.setColor(edge);
    RectF inner=new RectF(b);inner.inset(lw/2f,lw/2f);
    canvas.drawRoundRect(inner,Math.max(0f,radius-lw/2f),
     Math.max(0f,radius-lw/2f),ep);}
   canvas.restoreToCount(save);}
  public void setAlpha(int a){paint.setAlpha(a);}
  public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  public int getIntrinsicWidth(){return -1;}
  public int getIntrinsicHeight(){return -1;}
 }
 static Activity activityOf(Context c){
  while(c instanceof ContextWrapper){
   if(c instanceof Activity)return (Activity)c;
   c=((ContextWrapper)c).getBaseContext();
  }
  return c instanceof Activity?(Activity)c:null;
 }
 static int clamp(int v,int lo,int hi){return Math.max(lo,Math.min(hi,v));}
 /** Box blur separavel deslizante, 3 passadas (aproxima gaussiano),
  *  borda replicada sem escurecer as pontas. Custo O(pixels),
  *  independente do raio: raio grande nao trava a abertura. */
 static Bitmap boxBlur(Bitmap src,int r){
  int w=src.getWidth(),h=src.getHeight();
  int[] px=new int[w*h],tmp=new int[w*h];
  src.getPixels(px,0,w,0,0,w,h);
  for(int pass=0;pass<3;pass++){
   blurPass(px,tmp,w,h,r,true);
   blurPass(tmp,px,w,h,r,false);
  }
  Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  out.setPixels(px,0,w,0,0,w,h);
  src.recycle();
  return out;
 }
 static void blurPass(int[] in,int[] out,int w,int h,int r,boolean horiz){
  int n=2*r+1;
  int lines=horiz?h:w,length=horiz?w:h;
  for(int line=0;line<lines;line++){
   int a=0,red=0,g=0,b=0;
   for(int k=-r;k<=r;k++){
    int c=in[idx(line,clamp(k,0,length-1),w,horiz)];
    a+=Color.alpha(c);red+=Color.red(c);
    g+=Color.green(c);b+=Color.blue(c);
   }
   for(int i=0;i<length;i++){
    out[idx(line,i,w,horiz)]=Color.argb(a/n,red/n,g/n,b/n);
    int sub=in[idx(line,clamp(i-r,0,length-1),w,horiz)];
    int add=in[idx(line,clamp(i+r+1,0,length-1),w,horiz)];
    a+=Color.alpha(add)-Color.alpha(sub);
    red+=Color.red(add)-Color.red(sub);
    g+=Color.green(add)-Color.green(sub);
    b+=Color.blue(add)-Color.blue(sub);
   }
  }
 }
 private static int idx(int line,int i,int w,boolean horiz){
  return horiz?line*w+i:i*w+line;
 }
}
