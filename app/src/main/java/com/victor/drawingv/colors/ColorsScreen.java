package com.victor.drawingv.colors;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;
import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.util.*;
public class ColorsScreen{
 /** Estado DESTA tela de Cores. Antes era estatico (hue/mode/
  *  wheelRef/amostras): abrir Cores de novo sobrescrevia as
  *  referencias e a tela retida na pilha, ao voltar, girava a roda
  *  atualizando as amostras da OUTRA tela (invisivel). Agora cada
  *  build() tem o seu estado; hue/mode persistem no Store. */
 static class State{
  float hue=210;String mode="Análogas";Wheel wheel;Store store;
  final List<Swatch> harmonySwatches=new ArrayList<>();
  final List<Swatch> mixSwatches=new ArrayList<>();
  long lastHueSave=0;
  void saveHue(boolean force){
   // 1.54: grava SO ao soltar o dedo / trocar de harmonia. Gravar
   // durante o giro avisava a rede de acao e a pagina se
   // reconstruia debaixo do dedo: a roda se auto resetava.
   if(store!=null&&force){lastHueSave=System.currentTimeMillis();
    store.putI("colorHue",Math.round(hue)%360);}}
 }
 // Respiro entre os botoes de harmonia: sem margem eles encostavam um no
 // outro (print dele); cada botao ganha metade do vao de cada lado.
 static final int HARMONY_BUTTON_GAP=32;
 // Amostras vivas: girar a roda so troca cor/hex no lugar, sem reconstruir
 // a pagina (reconstruir a cada evento do dedo era a tremulacao: removeAllViews,
 // grade nova e decode da foto da paleta por quadro).
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();
  State st=new State();st.store=h.store();
  st.hue=h.store().i("colorHue",210);st.mode=h.store().s("colorMode","Análogas");
  LinearLayout col=Ui.col(c);col.addView(Ui.text(c,t,"Cores",28,true));
  LinearLayout results=new LinearLayout(c);results.setOrientation(LinearLayout.VERTICAL);
  LinearLayout palette=new LinearLayout(c);palette.setOrientation(LinearLayout.VERTICAL);
  Wheel wheel=new Wheel(c,st,()->updateColors(st));st.wheel=wheel;
  col.addView(wheel,new LinearLayout.LayoutParams(-1,760));
  String[] modes={"Análogas","Complementar","Tríade","Tetrádica","Quadrada","Monocromática"};
  LinearLayout row=Ui.row(c);row.setPadding(4,14,4,14);
  HorizontalScrollView hs=new HorizontalScrollView(c);hs.setClipToPadding(false);hs.addView(row);
  java.util.Map<String,Button> modeButtons=new java.util.HashMap<>();
  for(int mi=0;mi<modes.length;mi++){final String m=modes[mi];final int idx=mi;
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
   lp.setMargins(HARMONY_BUTTON_GAP/2,8,HARMONY_BUTTON_GAP/2,8);
   Button b=Ui.pill(c,t,m,v->{
    st.saveHue(true); // matiz atual gravada antes de trocar: sem reset
    st.mode=m;h.store().putS("colorMode",m);
    for(java.util.Map.Entry<String,Button> e:modeButtons.entrySet())
     Ui.restylePill(e.getValue(),t,java.util.Arrays.asList(modes).indexOf(e.getKey()),
      e.getKey().equals(m));
    wheel.invalidate();render(h,st,results);},idx,m.equals(st.mode));
   modeButtons.put(m,b);row.addView(b,lp);}
  col.addView(hs);
  LinearLayout extractRow=Ui.row(c);
  extractRow.addView(Ui.pill(c,t,"Extrair paleta de imagem",v->h.pickImage(35)));
  col.addView(extractRow);
  col.addView(results);col.addView(palette);
  render(h,st,results);renderPalette(h,st,palette);
  // Opcoes da pagina na janela do + (o MainActivity junta "Inicio"):
  // extrair paleta e acesso direto a pasta Paletas do usuário.
  // Extras no + abrindo tela nova (retorno por gesto), sem poluir
  // a pagina de Cores: paletas nomeadas, mesclar e meu material.
  h.setPlusOptions(
   new PlusOption("Extrair paleta de imagem","◐",()->h.pickImage(35)),
   PlusOption.page("Paletas salvas","▦",()->PalettesScreen.open(h)),
   PlusOption.page("Mesclar cores","◑",()->MergeScreen.open(h)),
   PlusOption.page("Meu material","✎",()->MaterialScreen.open(h)),
   new PlusOption("Usar harmonia atual nos Temas","◐",()->{
    PalettesScreen.mirrorThemePalette(h.store(),harmonyHexes(h.store()),
     h.store().s("colorMode","Análogas"),"harmonia",false);
    h.toast("Harmonia pronta para Temas aplicar");}),
   PlusOption.page("Paletas do usuário","▤",()->h.go(PaletteSaver.FOLDER)));
  return Ui.scroll(c,col);
 }
 // Fonte unica dos pontos da harmonia: a roda e as amostras leem daqui,
 // entao o numero de marcadores sempre bate com o numero de cores.
 static float[] harmonyOffsets(String mode){
  switch(mode){case "Complementar":return new float[]{0,180};
   case "Tríade":return new float[]{0,120,240};
   case "Tetrádica":return new float[]{0,60,180,240};
   case "Quadrada":return new float[]{0,90,180,270};
   case "Monocromática":return new float[]{0,0,0,0};
   default:return new float[]{-30,0,30};} // Analogas: base no meio
 }
 static int baseIndex(String mode){return mode.equals("Análogas")?1:0;}
 static int harmonyColor(State st,int i,float off,float[] hsv){
  hsv[0]=(st.hue+off+360)%360;
  hsv[1]=st.mode.equals("Monocromática")?.35f+.18f*i:.75f;
  hsv[2]=st.mode.equals("Monocromática")?.55f+.13f*i:.92f;
  return Color.HSVToColor(hsv);
 }
 static List<Integer> harmony(State st){
  float[] offs=harmonyOffsets(st.mode);float[] hsv=new float[3];List<Integer> o=new ArrayList<>();
  for(int i=0;i<offs.length;i++)o.add(harmonyColor(st,i,offs[i],hsv));
  return o;
 }
 /** Harmonia atual a partir do Store (p/ telas novas do pacote). */
 static List<String> harmonyHexes(Store store){
  State st=new State();st.store=store;
  st.hue=store.i("colorHue",210);st.mode=store.s("colorMode","Análogas");
  List<String> out=new ArrayList<>();
  for(int col:harmony(st))out.add(PaletteExtractor.hex(col));
  return out;
 }
 static int mix(int a,int b,float f){return Color.rgb(
  (int)(Color.red(a)+(Color.red(b)-Color.red(a))*f),
  (int)(Color.green(a)+(Color.green(b)-Color.green(a))*f),
  (int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
 // Estrutura (titulo + grades) so nasce ao abrir a pagina ou trocar a
 // harmonia; durante o giro quem muda e updateColors(), no lugar.
 static void render(Host h,State st,LinearLayout out){
  out.removeAllViews();Context c=h.activity();Theme t=h.theme();
  st.harmonySwatches.clear();st.mixSwatches.clear();
  out.addView(Ui.text(c,t,st.mode,20,true));
  int n=harmonyOffsets(st.mode).length;List<View> sw=new ArrayList<>();
  // 1.70: ordem das cores numerada (1 -> 2 -> 3) na harmonia, nos
  // pontos da roda e em cada mescla (ex.: 1+2), sem poluir: so o
  // numero pequeno acima da amostra. Vale p/ harmonias futuras,
  // pois nasce da mesma lista de deslocamentos.
  StringBuilder seq=new StringBuilder("Ordem das cores: ");
  for(int i=0;i<n;i++){if(i>0)seq.append(" → ");seq.append(i+1);}
  out.addView(Ui.sub(c,t,seq.toString()));
  for(int i=0;i<n;i++){Swatch s=new Swatch(c,t);s.setOrder(""+(i+1));
   st.harmonySwatches.add(s);sw.add(s.root);}
  Ui.grid(c,out,sw,Math.min(4,sw.size()));
  out.addView(Ui.text(c,t,"Mesclas (até 6)",20,true));
  out.addView(Ui.sub(c,t,"Cada mescla mostra as cores usadas (ex.: 1+2)"));
  int mixes=Math.max(1,Math.min(6,n*(n-1)/2));List<View> mx=new ArrayList<>();
  for(int i=0;i<mixes;i++){Swatch s=new Swatch(c,t);st.mixSwatches.add(s);mx.add(s.root);}
  Ui.grid(c,out,mx,3);
  updateColors(st);
 }
 // Tempo real sincronizado: pontos da roda, amostras e mesclas leem o
 // mesmo hue no mesmo quadro; nada de layout novo, so cor e hex.
 static void updateColors(State st){
  float[] offs=harmonyOffsets(st.mode);float[] hsv=new float[3];
  int[] cols=new int[offs.length];
  for(int i=0;i<offs.length;i++){
   cols[i]=harmonyColor(st,i,offs[i],hsv);
   if(i<st.harmonySwatches.size())st.harmonySwatches.get(i).set(cols[i]);}
  int k=0;
  for(int i=0;i<cols.length&&k<st.mixSwatches.size();i++)
   for(int j=i+1;j<cols.length&&k<st.mixSwatches.size();j++){
    Swatch ms=st.mixSwatches.get(k++);
    ms.set(mix(cols[i],cols[j],.5f));ms.setOrder((i+1)+"+"+(j+1));}
  if(k==0&&!st.mixSwatches.isEmpty()){
   st.mixSwatches.get(0).set(mix(cols[0],Color.WHITE,.4f));
   st.mixSwatches.get(0).setOrder("1+branco");}
 }
 // Paleta extraida da ultima imagem escolhida (galeria/pasta), com hex;
 // tocar numa cor copia o hex e leva a matiz dela para a roda. Nasce uma
 // vez por abertura da pagina, fora do caminho do giro.
 static void renderPalette(Host h,State st,LinearLayout out){
  Context c=h.activity();Theme t=h.theme();
  List<String> hexes=h.store().list("palette");
  if(hexes.isEmpty())return;
  out.addView(Ui.text(c,t,"Paleta da imagem",20,true));
  String palettePath=h.store().s("paletteImage","");
  if(!palettePath.isEmpty()){
   ImageView iv=new ImageView(c);
   iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
   ImageActions.attach(h,iv,palettePath,"paletteImage");
   out.addView(iv,new LinearLayout.LayoutParams(-1,420));
   // Decode fora da UI (antes travava a abertura de Cores).
   ImageLoader.into(iv,palettePath,800);}
  // Paleta gerada acessivel p/ Temas aplicar (chave themePalette),
  // so quando a extracao muda: abrir Cores nao sobrescreve uma
  // mescla/harmonia guardada depois dela.
  PalettesScreen.mirrorThemePalette(h.store(),hexes,
   "Paleta da imagem","extraida",true);
  List<View> sw=new ArrayList<>();
  for(int hi=0;hi<hexes.size();hi++){String hx=hexes.get(hi);
   int color;try{color=Color.parseColor(hx);}catch(Exception e){continue;}
   Swatch s=new Swatch(c,t);s.set(color);s.setOrder(""+(hi+1));
   s.root.setOnClickListener(x->{
    ClipboardManager cm=(ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);
    if(cm!=null)cm.setPrimaryClip(ClipData.newPlainText("cor",hx));
    float[] hsv=new float[3];Color.colorToHSV(color,hsv);st.hue=hsv[0];
    st.saveHue(true);
    h.toast(hx+" copiado");if(st.wheel!=null)st.wheel.invalidate();updateColors(st);});
   sw.add(s.root);}
  LinearLayout saveRow=Ui.row(c);saveRow.setPadding(4,18,4,6);
  saveRow.addView(Ui.pill(c,t,"Salvar em Paletas do usuário",
   v->h.toast(PaletteSaver.save(h,hexes))));
  out.addView(saveRow);
  Ui.grid(c,out,sw,4);
  out.addView(Ui.sub(c,t,"Toque numa cor para copiar o hex e usar na roda"));
 }
 static class Swatch{
  final LinearLayout root;final GradientDrawable bg;final TextView hex;
  TextView order; // numero da ordem, so nasce quando pedido
  /** Rotulo de ordem (1, 2, 1+2...) acima da amostra, pequeno e
   *  legivel com a sombra difusa padrao; sem tile/borda. */
  void setOrder(String label){
   if(order==null){
    order=Ui.text(root.getContext(),lastTheme,label,13,true);
    order.setGravity(Gravity.CENTER);order.setPadding(4,2,4,2);
    root.addView(order,0,new LinearLayout.LayoutParams(-1,-2));}
   else if(!label.equals(order.getText().toString()))
    order.setText(label);}
  Theme lastTheme;
  Swatch(Context c,Theme t){lastTheme=t;
   root=new LinearLayout(c);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER);
   View v=new View(c);bg=new GradientDrawable();v.setBackground(bg); // amostra sem borda
   root.addView(v,new LinearLayout.LayoutParams(-1,180));
   hex=Ui.sub(c,t,"#000000");
   // Largura cheia: trocar o hex nao muda medida nem treme; fonte do app.
   hex.setGravity(Gravity.CENTER);
   root.addView(hex,new LinearLayout.LayoutParams(-1,-2));}
  void set(int color){bg.setColor(color);
   hex.setText(String.format("#%06X",color&0xFFFFFF));}
 }
 static class Wheel extends View{
  final State st;final Runnable cb;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path path=new Path();final float[] hsv=new float[3];
  float cx,cy,r;boolean framePending;
  Wheel(Context c,State st,Runnable cb){super(c);this.st=st;this.cb=cb;}
  protected void onSizeChanged(int w,int h,int ow,int oh){
   cx=w/2f;cy=h/2f;r=Math.min(cx,cy)-30;
   int[] cols=new int[13];for(int i=0;i<13;i++)cols[i]=Color.HSVToColor(new float[]{i*30,.8f,.95f});
   paint.setShader(new SweepGradient(cx,cy,cols,null));}
  // Posicao de cada marcador: angulo = matiz+deslocamento da harmonia;
  // monocromatica varia o raio (mesma matiz, saturacao/valor crescentes).
  float markerR(int i){return st.mode.equals("Monocromática")?r*(.34f+.16f*i):r*.82f;}
  void drawHarmonyMarkers(Canvas cv){
   float[] offs=harmonyOffsets(st.mode);
   float[] xs=new float[offs.length],ys=new float[offs.length];
   for(int i=0;i<offs.length;i++){
    double a=Math.toRadians(st.hue+offs[i]);float rr=markerR(i);
    xs[i]=cx+(float)Math.cos(a)*rr;ys[i]=cy+(float)Math.sin(a)*rr;}
   Paint p=paint;p.setShader(null);
   // Linhas ligando os pontos: poligono fechado (triade/tetradica/quadrada),
   // reta pelo centro (complementar), leque (analogas), raio (monocromatica).
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   for(int pass=0;pass<2;pass++){
    p.setColor(pass==0?0x66000000:0xE6FFFFFF);p.setStrokeWidth(pass==0?9f:4.5f);
    path.reset();path.moveTo(xs[0],ys[0]);
    for(int i=1;i<xs.length;i++)path.lineTo(xs[i],ys[i]);
    if(xs.length>2&&!st.mode.equals("Análogas")&&!st.mode.equals("Monocromática"))path.close();
    cv.drawPath(path,p);}
   // Marcadores: anel branco, contorno escuro e miolo na cor da harmonia;
   // o ponto base e maior para se distinguir dos demais.
   for(int i=0;i<xs.length;i++){
    float mr=i==baseIndex(st.mode)?36f:29f;
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
    cv.drawCircle(xs[i],ys[i],mr,p);
    p.setColor(harmonyColor(st,i,offs[i],hsv));cv.drawCircle(xs[i],ys[i],mr-8f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3f);p.setColor(0x99000000);
    cv.drawCircle(xs[i],ys[i],mr-1.5f,p);
    // Numero da ordem dentro do ponto, contraste pela cor dele.
    int mc=harmonyColor(st,i,offs[i],hsv);
    double lum=(0.299*Color.red(mc)+0.587*Color.green(mc)
     +0.114*Color.blue(mc))/255.0;
    p.setStyle(Paint.Style.FILL);
    p.setColor(lum>0.62?0xFF111111:0xFFFFFFFF);
    p.setTextAlign(Paint.Align.CENTER);p.setFakeBoldText(true);
    p.setTextSize(mr*0.95f);
    Paint.FontMetrics fm=p.getFontMetrics();
    cv.drawText(""+(i+1),xs[i],
     ys[i]-(fm.ascent+fm.descent)/2f,p);}}
  protected void onDraw(Canvas cv){
   paint.setStyle(Paint.Style.FILL);paint.setColor(0xFFFFFFFF);
   if(paint.getShader()==null)onSizeChanged(getWidth(),getHeight(),0,0);
   cv.drawCircle(cx,cy,r,paint);
   Shader sh=paint.getShader();drawHarmonyMarkers(cv);paint.setShader(sh);}
  // Um quadro por vsync: eventos do dedo mais rapidos que a tela sao
  // juntados no proximo quadro, com o angulo mais recente (sem salto,
  // sem fila atrasada) e amostras/mesclas atualizando no mesmo quadro.
  void scheduleFrame(){
   if(framePending)return;framePending=true;
   postOnAnimation(()->{framePending=false;invalidate();cb.run();});}
  public boolean onTouchEvent(MotionEvent e){
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
    st.saveHue(true); // soltar o dedo grava a matiz final
    scheduleFrame();return true;}
   if(a!=MotionEvent.ACTION_DOWN&&a!=MotionEvent.ACTION_MOVE)return true;
   // A pagina nao rola junto com o giro (era parte da tremulacao).
   if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
   float dx=e.getX()-cx,dy=e.getY()-cy;
   // Perto do centro o angulo e instavel: mantem a matiz em vez de pirar.
   if(dx*dx+dy*dy>r*r*.0144f)
    st.hue=(float)(Math.toDegrees(Math.atan2(dy,dx))+360)%360;
   scheduleFrame();return true;}}
}
