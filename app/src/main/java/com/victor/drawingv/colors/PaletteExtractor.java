package com.victor.drawingv.colors;
import android.content.*;import android.graphics.*;import android.net.*;
import java.io.*;import java.util.*;
/** Extrai a paleta dominante de uma imagem (galeria ou pasta do aparelho). */
public class PaletteExtractor{
 public static final int MAX_COLORS=8;
 public static List<Integer> extract(Context c,Uri uri){
  Bitmap bmp=decode(c,uri,192);if(bmp==null)return new ArrayList<>();
  // Agrupa pixels em baldes de 4 bits por canal, pesando pela frequencia
  // e guardando a soma real para a cor media de cada balde.
  Map<Integer,long[]> buckets=new HashMap<>();
  int w=bmp.getWidth(),h=bmp.getHeight();
  int[] px=new int[w*h];bmp.getPixels(px,0,w,0,0,w,h);
  for(int p:px){
   if(Color.alpha(p)<128)continue;
   int key=((Color.red(p)>>4)<<8)|((Color.green(p)>>4)<<4)|(Color.blue(p)>>4);
   long[] a=buckets.get(key);if(a==null){a=new long[4];buckets.put(key,a);}
   a[0]++;a[1]+=Color.red(p);a[2]+=Color.green(p);a[3]+=Color.blue(p);}
  List<long[]> sorted=new ArrayList<>(buckets.values());
  Collections.sort(sorted,(a,b)->Long.compare(b[0],a[0]));
  // Escolhe as mais frequentes mantendo distancia minima entre si,
  // para a paleta nao virar oito tons quase iguais da cor dominante.
  List<Integer> out=new ArrayList<>();
  for(long[] a:sorted){
   if(out.size()>=MAX_COLORS)break;
   int col=Color.rgb((int)(a[1]/a[0]),(int)(a[2]/a[0]),(int)(a[3]/a[0]));
   boolean far=true;
   for(int o:out)if(distance(col,o)<42){far=false;break;}
   if(far)out.add(col);}
  // Imagem quase monocromatica: completa com os baldes seguintes.
  for(long[] a:sorted){
   if(out.size()>=Math.min(4,sorted.size()))break;
   int col=Color.rgb((int)(a[1]/a[0]),(int)(a[2]/a[0]),(int)(a[3]/a[0]));
   if(!out.contains(col))out.add(col);}
  return out;
 }
 static double distance(int a,int b){
  int dr=Color.red(a)-Color.red(b),dg=Color.green(a)-Color.green(b),db=Color.blue(a)-Color.blue(b);
  return Math.sqrt(dr*dr+dg*dg+db*db);}
 static Bitmap decode(Context c,Uri uri,int max){
  try{
   BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
   InputStream in=c.getContentResolver().openInputStream(uri);
   BitmapFactory.decodeStream(in,null,o);if(in!=null)in.close();
   int s=1;while(o.outWidth/s>max||o.outHeight/s>max)s*=2;
   BitmapFactory.Options o2=new BitmapFactory.Options();o2.inSampleSize=s;
   in=c.getContentResolver().openInputStream(uri);
   Bitmap b=BitmapFactory.decodeStream(in,null,o2);if(in!=null)in.close();return b;
  }catch(Exception e){return null;}}
 public static String hex(int color){return String.format("#%06X",color&0xFFFFFF);}
}
