package com.victor.drawingv.core;
import android.view.Window;
/** So e carregado no Android 12+ (API 31): blur real do que esta
 *  atras da janela popup, visivel pelo fundo transparente. */
class GlassPopup31{
 static void apply(Window w,int radius){
  w.setBackgroundBlurRadius(radius);
 }
}
