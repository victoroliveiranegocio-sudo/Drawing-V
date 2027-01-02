package com.victor.drawingv.themes;
import android.app.*;import android.content.*;import android.view.*;
import android.widget.*;
import com.victor.drawingv.core.*;
/** Profundidade de campo (1.90): regulador unico dos tres
 *  planos de foto no app inteiro — fundo distante levemente
 *  fora de foco com vinheta suave (pre-calculado, sem custo
 *  por quadro), cards/pastas/pranchetas/livros flutuando com
 *  sombra macia, janela flutuante proxima com sombra e borda
 *  luminosa fina (blur real dentro mantido) e parallax leve
 *  do fundo ao rolar. 0% = visual anterior exato; padrao 55%.
 *  Arrastar mostra ao vivo (fundo atras desta pagina e
 *  cartoes de amostra); soltar grava e reconstrói. Chave
 *  "depth" no Store e no backup (clamp; antigo mantem). */
public class DepthSettings{
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Profundidade de campo",28,true));
  col.addView(Ui.sub(c,t,"Como numa foto: o fundo fica levemente fora de foco com vinheta suave nas bordas, os cartões flutuam com sombra macia e a janela flutuante fica perto, com sombra e borda luminosa fina. Ao rolar, o fundo anda mais devagar que o conteúdo. Vale para o app inteiro, nos seis temas: Claro, Escuro, Claro Fosco, Escuro Fosco, Renascimento e Tema do usuário. Arraste da borda para voltar."));
  final int[] value={Depth.value(st)};
  TextView label=Ui.text(c,t,"Intensidade: "+value[0]+"%",17,true);
  col.addView(label);
  // Amostra ao vivo do plano do meio: dois cartoes de vidro
  // com a sombra que pastas/livros/cartões ganham.
  LinearLayout sampleRow=Ui.row(c);
  final View[] samples=new View[2];
  for(int i=0;i<2;i++){
   LinearLayout card=new LinearLayout(c);
   card.setOrientation(LinearLayout.VERTICAL);
   card.setPadding(26,26,26,22);
   card.setBackground(Ui.glass(t,44));
   card.addView(Ui.text(c,t,i==0?"Pasta":"Livro",17,true));
   card.addView(Ui.sub(c,t,"flutuando sobre o fundo"));
   samples[i]=card;
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
   lp.setMargins(10,18,10,18);
   sampleRow.addView(card,lp);}
  col.addView(sampleRow);
  Runnable refreshSample=()->{
   for(View s:samples)Depth.card(s,value[0],t.dark,44f,false);};
  refreshSample.run();
  SeekBar sb=Ui.seek(c,t);sb.setMax(100);sb.setProgress(value[0]);
  sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(!u)return;value[0]=Depth.clamp(p);
    label.setText("Intensidade: "+value[0]+"%");
    h.previewDepth(value[0]); // fundo ao vivo atras da pagina
    refreshSample.run();}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    // 1.91: grava sem reconstruir (previa ja e o efeito final).
    st.putIQuiet(Depth.KEY,Depth.clamp(s.getProgress()));
    h.previewDepth(Depth.clamp(s.getProgress()));
    h.sliderSaved();}});
  col.addView(sb);
  col.addView(Ui.sub(c,t,"Esquerda (0%): visual anterior exato, sem efeito nenhum • Padrão 55%: moderado • Direita (100%): profundidade máxima. O conteúdo continua nítido e legível em qualquer intensidade."));
  LinearLayout row=Ui.row(c);
  row.addView(Ui.pill(c,t,"Testar janela",v->{
   st.putIQuiet(Depth.KEY,value[0]);h.previewDepth(value[0]);
   h.sliderSaved();
   Motion.showDialog(new AlertDialog.Builder(c)
    .setTitle("Janela de teste")
    .setMessage("Primeiro plano em "+value[0]+"%: desfoque real só dentro da janela, sombra de proximidade e borda luminosa fina. Fora, tudo nítido.")
    .setPositiveButton("Fechar",null));}));
  row.addView(Ui.pill(c,t,"Voltar ao padrão (55%)",v->{
   value[0]=Depth.DEFAULT;sb.setProgress(Depth.DEFAULT);
   label.setText("Intensidade: "+Depth.DEFAULT+"%");
   h.previewDepth(Depth.DEFAULT);refreshSample.run();
   st.putIQuiet(Depth.KEY,Depth.DEFAULT);h.sliderSaved();}));
  col.addView(row);
  h.setPlusOptions(PlusOption.page("Temas","✎",()->h.go("Temas")).dup());
  return Ui.scroll(c,col);
 }
}
