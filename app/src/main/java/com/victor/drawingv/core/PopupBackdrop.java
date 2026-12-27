package com.victor.drawingv.core;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
/** Desfoque proprio das janelas flutuantes (1.41).
 *
 *  O blur entre janelas do sistema (setBackgroundBlurRadius) pode
 *  estar desligado no aparelho — economia de bateria, opcao do
 *  sistema ou limite do HyperOS — e ai a janela transparente mostra
 *  o fundo NITIDO atras, prejudicando a leitura (print da prancheta).
 *  Aqui o desfoque nasce dentro do app: captura reduzida da tela real
 *  atras da janela, recorte da regiao da janela, blur forte por
 *  reducao + box blur e veu da cor do tema por cima. Resultado:
 *  vidro desfocado com contraste garantido em qualquer aparelho,
 *  claro ou escuro, ja no primeiro quadro. O blur do sistema continua
 *  ligado por cima quando o aparelho permite. */
final class PopupBackdrop{
 // 1.81: veu LEVE (escuro 35%, claro 50%). O veu antigo (60%/80%)
 // sobre captura borrada ate virar cor chapada escondia o desfoque:
 // a 1.80 nao mudou nada visivel em janela nenhuma (relato dele).
 // Agora o fundo desfocado aparece de verdade dentro da janela,
 // com texto legivel pela sombra difusa de 50%.
 static final int BACKDROP_TINT_DARK=0x590D0218;  // veu escuro 35% (roxo 1.83)
 static final int BACKDROP_TINT_LIGHT=0x80FBF7FF; // veu claro 50% (pastel 1.83)
 private static final float SCALE=0.25f;          // captura 1/4 (1.81)
 private static final int MAX_SIDE=720;           // teto de memoria
 private PopupBackdrop(){}

 /** Aplica o fundo desfocado no decor da janela. width/height sao o
  *  tamanho pretendido (pre-show) ou o medido (pos-show). Devolve
  *  false se nao deu para capturar (quem chama usa o vidro opaco). */
 static boolean apply(Dialog d,Theme t,int width,int height){
  try{
   Activity a=activityOf(d.getContext());
   if(a==null||a.getWindow()==null)return false;
   View behind=a.getWindow().getDecorView();
   View decor=d.getWindow().getDecorView();
   int bw=behind.getWidth(),bh=behind.getHeight();
   if(bw<2||bh<2||width<2||height<2)return false;
   int blur=Theme.clampPopupBlur(t.popupBlur);
   String key=width+"x"+height+(t.dark?"d":"l")+"b"+blur;
   if(key.equals(decor.getTag(0x64767732)))return true; // ja aplicado
   // Regiao da janela sobre a tela de tras (centrada, como o popup).
   int left=(bw-width)/2,top=(bh-height)/2;
   if(decor.getWidth()>1&&d.isShowing()){
    int[] dl=new int[2],bl=new int[2];
    decor.getLocationOnScreen(dl);behind.getLocationOnScreen(bl);
    left=dl[0]-bl[0];top=dl[1]-bl[1];
   }
   // Captura reduzida da tela real (a janela e outra window, nao entra).
   int sw=Math.max(2,Math.round(bw*SCALE)),sh=Math.max(2,Math.round(bh*SCALE));
   Bitmap small=Bitmap.createBitmap(sw,sh,Bitmap.Config.ARGB_8888);
   Canvas sc=new Canvas(small);
   sc.scale(SCALE,SCALE);
   behind.draw(sc);
   // Recorte da regiao da janela, na captura reduzida.
   int cx=clamp(Math.round(left*SCALE),0,sw-1);
   int cy=clamp(Math.round(top*SCALE),0,sh-1);
   int cw=clamp(Math.round(width*SCALE),1,sw-cx);
   int ch=clamp(Math.round(height*SCALE),1,sh-cy);
   Bitmap crop=Bitmap.createBitmap(small,cx,cy,cw,ch);
   small.recycle();
   // 1.75: intensidade regulavel (Temas > App inteiro > Janelas
   // flutuantes). 0 = fundo real nitido atras do veu; 100 = desfoque
   // maximo. Padrao 70 reproduz o blur forte anterior. Quanto maior
   // a intensidade, menor a copia e mais passadas de box blur; a
   // captura ja nasce reduzida (1/12,5), entao o custo continua baixo
   // e o desfoque e individual: cada janela borra o fundo real dela.
   float f=blur/100f;
   // 1.81: copia maior (captura 1/4) p/ o desfoque ser VISIVEL
   // como vidro fosco com as formas/cores reais atras, nao uma
   // cor media chapada. 0%=nitido, 70% (padrao)=fosco forte,
   // 100%=maximo; a intensidade continua mandando em tudo.
   int tw=Math.max(8,Math.min(320,Math.round(cw/(1f+3f*f))));
   int th=Math.max(8,Math.min(320,Math.round(ch/(1f+3f*f))));
   Bitmap tiny=Bitmap.createScaledBitmap(crop,tw,th,true);
   crop.recycle();
   int passes=Math.round(f*5f),radius=1+Math.round(f*4f);
   for(int i=0;i<passes;i++)tiny=boxBlur(tiny,radius);
   // Composicao final: fundo desfocado + veu do tema + cantos.
   int fw=Math.min(MAX_SIDE,width),fh=Math.max(2,Math.round(height*(fw/(float)width)));
   Bitmap out=Bitmap.createBitmap(fw,fh,Bitmap.Config.ARGB_8888);
   Canvas oc=new Canvas(out);
   Path clip=new Path();
   // Mesmo canto generoso da janela (1.80): o recorte do fundo
   // desfocado acompanha o outline, blur so dentro da janela.
   float r=GlassPopup.POPUP_RADIUS_DP
    *decor.getResources().getDisplayMetrics().density*fw/width;
   clip.addRoundRect(new RectF(0,0,fw,fh),r,r,Path.Direction.CW);
   oc.clipPath(clip);
   Paint p=new Paint(Paint.FILTER_BITMAP_FLAG);
   oc.drawBitmap(tiny,new Rect(0,0,tw,th),new RectF(0,0,fw,fh),p);
   tiny.recycle();
   oc.drawColor(t.dark?BACKDROP_TINT_DARK:BACKDROP_TINT_LIGHT);
   // Brilho fosco elegante: luz difusa no topo dissolvendo p/ baixo,
   // sem borda nem faixa — e o reflexo do vidro, nao um tile.
   Paint sheen=new Paint();
   sheen.setShader(new LinearGradient(0,0,0,fh,
    t.dark?0x2EFFFFFF:0x40FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));
   oc.drawRect(0,0,fw,fh,sheen);
   decor.setBackground(new StretchDrawable(out));
   decor.setTag(0x64767732,key);
   return true;
  }catch(Exception e){return false;}
 }
 /** Fundo que estica p/ os limites da janela SEM impor tamanho
  *  minimo: o BitmapDrawable antigo tinha a altura do bitmap como
  *  minimo e a janela de um campo so nascia com um vazio gigante
  *  embaixo (print do "Ex.: maos — alta"). Blur esticado nao marca. */
 static final class StretchDrawable extends Drawable{
  private final Bitmap bmp;private final Paint paint=
   new Paint(Paint.FILTER_BITMAP_FLAG);
  StretchDrawable(Bitmap b){bmp=b;}
  public void draw(Canvas canvas){
   if(bmp!=null&&!bmp.isRecycled())
    canvas.drawBitmap(bmp,null,getBounds(),paint);}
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
 /** Box blur separavel com borda replicada (sem escurecer as pontas). */
 static Bitmap boxBlur(Bitmap src,int r){
  int w=src.getWidth(),h=src.getHeight();
  int[] px=new int[w*h],tmp=new int[w*h];
  src.getPixels(px,0,w,0,0,w,h);
  blurPass(px,tmp,w,h,r,true);
  blurPass(tmp,px,w,h,r,false);
  Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  out.setPixels(px,0,w,0,0,w,h);
  src.recycle();
  return out;
 }
 static void blurPass(int[] in,int[] out,int w,int h,int r,boolean horiz){
  int n=2*r+1;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int a=0,red=0,g=0,b=0;
   for(int k=-r;k<=r;k++){
    int xx=horiz?clamp(x+k,0,w-1):x;
    int yy=horiz?y:clamp(y+k,0,h-1);
    int c=in[yy*w+xx];
    a+=Color.alpha(c);red+=Color.red(c);g+=Color.green(c);b+=Color.blue(c);
   }
   out[y*w+x]=Color.argb(a/n,red/n,g/n,b/n);
  }
 }
}
