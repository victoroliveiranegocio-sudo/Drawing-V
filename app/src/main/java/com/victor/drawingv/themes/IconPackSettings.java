package com.victor.drawingv.themes;
import android.content.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import java.util.*;
/** Temas > Icones (1.98): pacote de icones selecionavel na
 *  Loja de temas. PADRAO = glifos em gradiente de sempre,
 *  preservados exatamente; VIDRO PASTEL e RENASCIMENTO
 *  (sem bordas, 1.99) = pacotes a mais aprovados por ele;
 *  AMOLED NEON translucido (2.00, aprovado 2026-12-30) =
 *  quarto pacote a mais, vidro preto com alfa parcial,
 *  neon vazando do canto, sem borda, com o fundo real da
 *  pagina desfocado 55% atras da placa (IconBackdrop).
 *  NEUMORFICO BRANCO e NEUMORFICO PRETO AZULADO (2.01,
 *  aprovado 2026-12-30 15:10 "Dois pacotes separados") =
 *  quinto e sexto pacotes a mais, DOIS pacotes
 *  independentes escolhidos manualmente (nunca um
 *  adaptativo que troca sozinho), brilho difuso 50% +
 *  sombra difusa 50% definindo a forma, sem borda alguma.
 *  XIAOMI DESENHADOS (2.02, aprovado 2026-12-31 08:55) =
 *  setimo pacote a mais, 55 icones desenhados um a um
 *  como imagem, squircle degrade vivo com objeto 3D
 *  glossy, sem borda e sem particulas.
 *  CORINGA TECIDO (2.03, aprovado 2026-12-31) = oitavo
 *  pacote a mais e o adaptativo: fundo-tecido deformado
 *  pelo peso, cava suave, simbolo simples em cor unica
 *  chapada, sem placa/borda; troca com o tema ativo.
 *  RELEVO FOSCO, ESTILO 1 FOSCO (Pastas), ESTILO 3 FOSCO
 *  (Livros) e CORINGA FOSCO (chapado) (2.04/2.05, amostra
 *  aprovada 2026-12-31) = nono a decimo segundo pacotes:
 *  icone POR BAIXO do tecido, tecido dobrando com volume
 *  fosco e suave, luz/sombra difusas desenhando a forma,
 *  sem placa/borda e sem brilho duro, 55 cada adaptando
 *  folha clara/escura ao Claro/Escuro Fosco (branco frio
 *  / azul profundo sem roxo). GOTAS DE TINTA (2.06,
 *  adaptativo claro/escuro pela claridade do tema) e
 *  GRADIENTE PASTEL (2.06, folha unica legivel sobre os
 *  dois fundos) = decimo terceiro e decimo quarto
 *  pacotes, combinaveis com Claro azul palido, Escuro
 *  teal escuro e os demais temas (4 combinacoes com os
 *  fundos novos). Total: quatorze pacotes.
 *  SO TEXTO (2.07) = 15a opcao, sem folha: desativa os
 *  icones e deixa so textos a esquerda em todas as
 *  paginas, menus, janelas e extras (flutuante vira
 *  Funcoes/Extras e some onde outro caminho basta).
 *  Os quatorze pacotes continuam preservados e a previa
 *  deles continua aqui p/ escolher de volta.
 *  Trocar e voltar em um toque: quem escolheu um pacote
 *  continua nele (quem nunca escolheu ganhou Gotas de
 *  Tinta na migracao unica 2.06). Tamanho pelo controle
 *  de sempre (iconScale, o mesmo de Menu e tamanhos),
 *  com previa dos quatorze pacotes. */
public class IconPackSettings{
 public static View build(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  IconPack.preload(c); // folha pronta antes de trocar
  LinearLayout col=Ui.col(c);
  col.addView(Ui.text(c,t,"Ícones",28,true));
  String active=IconPack.active(t);
  String activeName=IconPack.SO_TEXTO.equals(active)?"Só Texto":IconPack.GOTAS_TINTA.equals(active)?"Gotas de Tinta":IconPack.GRADIENTE_PASTEL.equals(active)?"Gradiente Pastel":IconPack.RELEVO_FOSCO.equals(active)?"Relevo Fosco":IconPack.ESTILO1_FOSCO.equals(active)?"Estilo 1 Fosco":IconPack.ESTILO3_FOSCO.equals(active)?"Estilo 3 Fosco":IconPack.CORINGA_FOSCO.equals(active)?"Coringa Fosco":IconPack.CORINGA_TECIDO.equals(active)
   ?"Coringa Tecido"
   :IconPack.XIAOMI_DESENHADOS.equals(active)
   ?"Xiaomi Desenhados"
   :IconPack.NEUMORFICO_BRANCO.equals(active)
   ?"Neumórfico Branco"
   :IconPack.NEUMORFICO_PRETO_AZULADO.equals(active)
   ?"Neumórfico Preto Azulado"
   :IconPack.AMOLED_NEON.equals(active)
   ?"AMOLED Neon":IconPack.RENASCIMENTO.equals(active)
   ?"Renascimento":IconPack.VIDRO_PASTEL.equals(active)
   ?"Vidro Pastel":"Padrão";
  col.addView(Ui.sub(c,t,(t.textOnly()
   ?"Em uso: ":"Pacote em uso: ")+activeName
   +". O Padrão são os glifos em gradiente de sempre; "
   +"Vidro Pastel, Renascimento, AMOLED Neon, Neumórfico "
   +"Branco, Neumórfico Preto Azulado, Xiaomi "
   +"Desenhados e Coringa Tecido são pacotes "
   +"a mais, valendo para todas as páginas e funções. O "
   +"Renascimento, sem bordas, acompanha o tema de mesmo "
   +"nome mas não é atrelado a ele. O AMOLED Neon é vidro "
   +"preto translúcido, sem borda, com brilho neon e o "
   +"fundo da página desfocado atrás do ícone; também não "
   +"é atrelado a tema: funciona com qualquer um. Os dois "
   +"Neumórficos são pacotes separados, escolhidos por "
   +"você (não trocam sozinhos): brilho difuso de um lado "
   +"e sombra difusa do outro definem a forma, sem borda "
   +"nenhuma, e também funcionam com qualquer tema. O "
   +"Xiaomi Desenhados traz cada ícone desenhado um a "
   +"um, objeto 3D sobre degradê vivo, sem borda, e "
   +"também funciona com qualquer tema. O Coringa "
   +"Tecido é o adaptativo: o fundo vira tecido "
   +"deformado pelo peso do botão, com cava suave e "
   +"símbolo simples em cor única chapada, sem placa "
   +"nem borda, e ele troca junto com o tema ativo "
   +"(Claro, Escuro em tons da noite, Renascimento "
   +"gasto e rascunhado e Tema do usuário na paleta "
   +"da sua foto) para ficar imerso em cada um. Os "
   +"quatro Tecido Fosco — Relevo Fosco, Estilo 1 Fosco "
   +"(Pastas), Estilo 3 Fosco (Livros) e Coringa Fosco "
   +"(chapado) — trazem o ícone por baixo do tecido: o "
   +"tecido dobra com volume fosco e suave e a "
   +"luz/sombra difusas desenham a forma, sem placa, "
   +"sem borda e sem brilho duro, adaptando entre a "
   +"folha clara e a escura conforme o tema (branco "
   +"frio no Claro Fosco, azul profundo sem roxo no "
   +"Escuro Fosco). O Gotas de Tinta é adaptativo: troca "
   +"entre a folha clara e a escura conforme a claridade "
   +"do tema ativo. O Gradiente Pastel é folha única, "
   +"legível sobre os dois fundos, sem variantes. Os "
   +"dois combinam com os fundos novos nas 4 "
   +"combinações: Claro (azul pálido) ou Escuro (teal "
   +"escuro) com Gotas de Tinta ou com Gradiente "
   +"Pastel — e também funcionam nos outros temas. "
   +"E a 15ª opção, Só Texto: desativa os ícones e "
   +"deixa só textos alinhados à esquerda em todas as "
   +"páginas, menus, janelas e extras, sem buraco onde "
   +"havia ícone e sem corte. O flutuante vira a "
   +"palavra Funções na inicial e Extras nas páginas "
   +"com função de acesso único; onde outro caminho "
   +"basta (botão na página, segurar para opções ou "
   +"voltar), ele nem aparece. Capa vazia mostra só o "
   +"nome; capas com foto e suas imagens ficam "
   +"intactas. Sem folha para decodificar neste modo. "
   +"Trocar "
   +"e voltar é um toque — nada do pacote atual é apagado. "
   +"Capas com foto e suas imagens não mudam. Arraste da "
   +"borda para voltar."));
  Ui.groupHeader(c,t,col,"Pacote de ícones",19); // 2.08 grupo nomeado
  List<View> packs=new ArrayList<>();
  packs.add(packTile(h,IconPack.PADRAO,"Padrão","✎","Temas",
   IconPack.PADRAO.equals(active),0));
  packs.add(packTile(h,IconPack.VIDRO_PASTEL,"Vidro Pastel",
   "✎","Temas",IconPack.VIDRO_PASTEL.equals(active),1));
  packs.add(packTile(h,IconPack.RENASCIMENTO,
   "Renascimento","✎","Temas",
   IconPack.RENASCIMENTO.equals(active),2));
  packs.add(packTile(h,IconPack.AMOLED_NEON,
   "AMOLED Neon","✎","Temas",
   IconPack.AMOLED_NEON.equals(active),3));
  packs.add(packTile(h,IconPack.NEUMORFICO_BRANCO,
   "Neumórfico Branco","✎","Temas",
   IconPack.NEUMORFICO_BRANCO.equals(active),4));
  packs.add(packTile(h,IconPack.NEUMORFICO_PRETO_AZULADO,
   "Neumórfico Preto Azulado","✎","Temas",
   IconPack.NEUMORFICO_PRETO_AZULADO.equals(active),5));
  packs.add(packTile(h,IconPack.XIAOMI_DESENHADOS,
   "Xiaomi Desenhados","✎","Temas",
   IconPack.XIAOMI_DESENHADOS.equals(active),6));
  packs.add(packTile(h,IconPack.CORINGA_TECIDO,
   "Coringa Tecido","✎","Temas",
   IconPack.CORINGA_TECIDO.equals(active),7));
  packs.add(packTile(h,IconPack.RELEVO_FOSCO,"Relevo Fosco","✎","Temas",IconPack.RELEVO_FOSCO.equals(active),8));
  packs.add(packTile(h,IconPack.ESTILO1_FOSCO,"Estilo 1 Fosco","✎","Temas",IconPack.ESTILO1_FOSCO.equals(active),9));
  packs.add(packTile(h,IconPack.ESTILO3_FOSCO,"Estilo 3 Fosco","✎","Temas",IconPack.ESTILO3_FOSCO.equals(active),10));
  packs.add(packTile(h,IconPack.CORINGA_FOSCO,"Coringa Fosco","✎","Temas",IconPack.CORINGA_FOSCO.equals(active),11));
  packs.add(packTile(h,IconPack.GOTAS_TINTA,"Gotas de Tinta","✎","Temas",IconPack.GOTAS_TINTA.equals(active),12));
  packs.add(packTile(h,IconPack.GRADIENTE_PASTEL,"Gradiente Pastel","✎","Temas",IconPack.GRADIENTE_PASTEL.equals(active),13));
  packs.add(packTile(h,IconPack.SO_TEXTO,"Só Texto","✎","Temas",IconPack.SO_TEXTO.equals(active),14));
  Ui.grid(c,col,packs,2);
  Ui.groupHeader(c,t,col,"Prévia",19); // 2.08 grupo nomeado
  col.addView(Ui.sub(c,t,"Os quatorze pacotes no tamanho "
   +"escolhido abaixo, e a prévia do Só Texto em lista "
   +"de textos. A prévia já nasce com presença: "
   +"o ícone ocupa a caixa inteira, sem encolher dentro "
   +"de caixa extra e sem borda em volta. No AMOLED Neon "
   +"dá para ver o fundo desta página desfocado através "
   +"do vidro preto translúcido."));
  String[][] sample={{"⌂","Início"},{"▦","Pastas"},
   {"▣","Pranchetas"},{"◐","Cores"},{"▤","Livros"},
   {"◎","Sites"},{"🏛","Museu de Bolso"},{"◉","Perfil"}};
  col.addView(Ui.text(c,t,"Padrão",17,true));
  col.addView(previewRow(h,sample,IconPack.PADRAO));
  col.addView(Ui.text(c,t,"Vidro Pastel",17,true));
  col.addView(previewRow(h,sample,IconPack.VIDRO_PASTEL));
  col.addView(Ui.text(c,t,"Renascimento",17,true));
  col.addView(previewRow(h,sample,IconPack.RENASCIMENTO));
  col.addView(Ui.text(c,t,"AMOLED Neon translúcido",17,true));
  col.addView(previewRow(h,sample,IconPack.AMOLED_NEON));
  col.addView(Ui.text(c,t,"Neumórfico Branco",17,true));
  col.addView(previewRow(h,sample,
   IconPack.NEUMORFICO_BRANCO));
  col.addView(Ui.text(c,t,"Neumórfico Preto Azulado",17,true));
  col.addView(previewRow(h,sample,
   IconPack.NEUMORFICO_PRETO_AZULADO));
  col.addView(Ui.text(c,t,"Xiaomi Desenhados",17,true));
  col.addView(previewRow(h,sample,
   IconPack.XIAOMI_DESENHADOS));
  col.addView(Ui.text(c,t,"Coringa Tecido (adaptativo)",
   17,true));
  col.addView(previewRow(h,sample,
   IconPack.CORINGA_TECIDO));
  col.addView(Ui.text(c,t,"Relevo Fosco",17,true));col.addView(previewRow(h,sample,IconPack.RELEVO_FOSCO));
  col.addView(Ui.text(c,t,"Estilo 1 Fosco",17,true));col.addView(previewRow(h,sample,IconPack.ESTILO1_FOSCO));
  col.addView(Ui.text(c,t,"Estilo 3 Fosco",17,true));col.addView(previewRow(h,sample,IconPack.ESTILO3_FOSCO));
  col.addView(Ui.text(c,t,"Coringa Fosco",17,true));col.addView(previewRow(h,sample,IconPack.CORINGA_FOSCO));
  col.addView(Ui.text(c,t,"Gotas de Tinta (adaptativo)",17,true));col.addView(previewRow(h,sample,IconPack.GOTAS_TINTA));
  col.addView(Ui.text(c,t,"Gradiente Pastel",17,true));col.addView(previewRow(h,sample,IconPack.GRADIENTE_PASTEL));
  col.addView(Ui.text(c,t,"Só Texto",17,true));
  col.addView(textPreview(h,sample));
  Ui.groupHeader(c,t,col,"Tamanho dos ícones",19); // 2.08 grupo nomeado
  col.addView(Ui.sub(c,t,t.textOnly()
   ?"Mesmo controle de Menu e tamanhos: vale para os "
   +"quatorze pacotes e suas prévias. No Só Texto não "
   +"há ícone para dimensionar; mandam tamanho de "
   +"botões e de textos."
   :"Mesmo controle de Menu e "
   +"tamanhos: vale para os quatorze pacotes, menu do +, "
   +"páginas, janelas e o botão + flutuante."));
  final TextView tv=Ui.text(c,t,
   "Tamanho dos ícones: "+t.iconScale+"%",17,true);
  col.addView(tv);
  SeekBar sb=Ui.seek(c,t);sb.setMax(90); // 70% a 160%
  sb.setProgress(Theme.clampScale(t.iconScale)-70);
  sb.setContentDescription("Tamanho dos ícones");
  sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean u){
    if(!u)return;
    tv.setText("Tamanho dos ícones: "
     +Theme.clampScale(p+70)+"%");}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){
    // 1.91: grava sem reconstruir/pular; volta atualizada.
    h.store().putIQuiet("iconScale",
     Theme.clampScale(s.getProgress()+70));
    h.sliderSaved();h.rebuild();}});
  col.addView(sb);
  col.addView(Ui.sub(c,t,"Esquerda: menor • Direita: maior"));
  h.setPlusOptions(PlusOption.page("Temas","✎",
   ()->h.go("Temas")).dup()); // voltar basta
  return Ui.scroll(c,col);}
 static View packTile(Host h,String pack,String name,
   String glyph,String sampleLabel,boolean active,int idx){
  Context c=h.activity();Theme t=h.theme();
  View.OnClickListener choose=v->{
   if(active)return;
   h.store().putS(IconPack.KEY,pack);
   h.toast("Ícones: "+name);h.rebuild();};
  if(t.textOnly()){
   // 2.07: escolher pacote no So Texto e lista de textos
   // a esquerda (previa dos pacotes fica abaixo).
   return Icons.textRow(c,t,(active?"✓ ":"")+name,idx,choose);}
  if(IconPack.SO_TEXTO.equals(pack)){
   // 2.07: a opcao Só Texto se apresenta so em texto.
   LinearLayout l=new LinearLayout(c);
   l.setOrientation(LinearLayout.VERTICAL);
   l.setGravity(Gravity.CENTER_VERTICAL);
   int pad=t.scaled(14,t.buttonScale);
   l.setPadding(t.scaled(10,t.buttonScale),pad,
    t.scaled(10,t.buttonScale),pad);
   l.setBackgroundColor(android.graphics.Color.TRANSPARENT);
   l.setContentDescription(name+(active?" (em uso)":""));
   l.setMinimumHeight(t.scaled(t.a11y?180:120,t.buttonScale));
   TextView tv=Ui.text(c,t,(active?"✓ ":"")+name,17,true);
   tv.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
   l.addView(tv);
   TextView sample=Ui.sub(c,t,
    "Início · Pastas · Cores · Livros");
   sample.setGravity(Gravity.START);
   sample.setSingleLine(false);sample.setEllipsize(null);
   l.addView(sample);
   l.setOnClickListener(choose);
   return l;}
  LinearLayout l=new LinearLayout(c);
  l.setOrientation(LinearLayout.VERTICAL);
  l.setGravity(Gravity.CENTER);
  int pad=t.scaled(14,t.buttonScale);
  l.setPadding(t.scaled(10,t.buttonScale),pad,
   t.scaled(10,t.buttonScale),pad);
  l.setBackgroundColor(android.graphics.Color.TRANSPARENT);
  l.setContentDescription(name+(active?" (em uso)":""));
  l.setMinimumHeight(t.scaled(t.a11y?180:120,t.buttonScale));
  ImageView iv=new ImageView(c);
  iv.setImageDrawable(Icons.iconForced(pack,sampleLabel,
   glyph,idx,t));
  int icon=t.scaled(110,t.iconScale);
  l.addView(iv,new LinearLayout.LayoutParams(icon,icon));
  TextView tv=Ui.text(c,t,(active?"✓ ":"")+name,14,true);
  tv.setGravity(Gravity.CENTER);l.addView(tv);
  l.setOnClickListener(choose);
  return l;}
 /** Previa do So Texto (2.07): nomes das funcoes como
  *  lista de textos a esquerda, sem desenho nenhum. */
 static View textPreview(Host h,String[][] sample){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=new LinearLayout(c);
  col.setOrientation(LinearLayout.VERTICAL);
  for(String[] s:sample){
   TextView tv=Ui.text(c,t,s[1],17,true);
   tv.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
   tv.setSingleLine(false);tv.setEllipsize(null);
   tv.setPadding(0,t.scaled(18,t.buttonScale),
    t.scaled(16,t.buttonScale),t.scaled(18,t.buttonScale));
   tv.setMinHeight(t.scaled(t.a11y?140:112,t.buttonScale));
   col.addView(tv);}
  return col;}
 static View previewRow(Host h,String[][] sample,String pack){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout row=Ui.row(c);
  for(int i=0;i<sample.length;i++){
   ImageView iv=new ImageView(c);
   iv.setImageDrawable(Icons.iconForced(pack,sample[i][1],
    sample[i][0],i,t));
   iv.setContentDescription(sample[i][1]);
   int icon=t.scaled(92,t.iconScale);
   LinearLayout.LayoutParams lp=
    new LinearLayout.LayoutParams(icon,icon);
   lp.setMargins(6,6,6,6);row.addView(iv,lp);}
  // Linha rolavel na horizontal: previa inteira sem apertar.
  HorizontalScrollView hs=new HorizontalScrollView(c);
  hs.setHorizontalScrollBarEnabled(false);hs.addView(row);
  return hs;}
}
