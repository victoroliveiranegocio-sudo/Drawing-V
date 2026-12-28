package com.victor.drawingv.extras;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.*;import android.view.*;import android.widget.*;
import com.victor.drawingv.core.*;import com.victor.drawingv.folders.*;import com.victor.drawingv.sites.*;
import java.net.URLEncoder;import java.util.*;
/** Telas trazidas do VICTOR CRIA (3.51.3) adaptadas: Aulas, Inspiração e Ajuda. Entram pelo botão + da
 *  inicial, tela nova, retorno por gesto; aparência atual intacta. */
public class ExtraScreens{
 static LinearLayout page(Host h,String title,String sub){
  LinearLayout col=Ui.col(h.activity());
  col.addView(Ui.text(h.activity(),h.theme(),title,28,true));
  if(sub!=null)col.addView(Ui.sub(h.activity(),h.theme(),sub));
  return col;}
 static EditText field(Host h,String hint,String value){
  EditText e=new EditText(h.activity());e.setHint(hint);e.setText(value);
  e.setTextColor(h.theme().text());e.setHintTextColor(h.theme().sub());Ui.readableShadow(e,h.theme());
  e.setBackgroundColor(Color.TRANSPARENT); // campo sem tile/borda, so texto + sombra difusa 50%
  e.setTypeface(h.theme().typeface(false));return e;}
 static void openSite(Host h,String url,String title){
  h.showNoFade(SitesScreen.browser(h,url),title);}

 /** Aulas: busca abre no app escolhido pelo dono (1.76, ex.: Morphe),
  *  favoritas e ideias. Busca/rolagem guardadas p/ voltar do app
  *  externo exatamente como estava. */
 public static View lessons(Host h){
  Context c=h.activity();Theme t=h.theme();Store st=h.store();
  LinearLayout col=page(h,"Aulas","Buscar aulas de desenho");
  EditText q=field(h,"Assunto (ex.: anatomia gestual)",st.s("lessonsQuery",""));
  q.setSelection(q.getText().length());col.addView(q);
  final ScrollView[] scroller={null};
  Runnable saveState=()->{st.putS("lessonsQuery",q.getText().toString());
   if(scroller[0]!=null)st.putI("lessonsScroll",scroller[0].getScrollY());};
  final boolean[] pt={st.b("lessonsPt",true)};
  LinearLayout row=Ui.row(c);
  row.addView(Ui.pill(c,t,"Buscar",v->{String s=q.getText().toString().trim();
   if(s.isEmpty()){h.toast("Digite um assunto primeiro");return;}
   try{LessonLauncher.open(h,"https://www.youtube.com/results?search_query="
    +URLEncoder.encode(s+(pt[0]?" aula desenho português":" drawing tutorial"),"UTF-8"),saveState);}
   catch(Exception e){h.toast("Erro: "+e.getMessage());}}));
  row.addView(Ui.pill(c,t,pt[0]?"Português: sim":"Português: não",v->{
   saveState.run();st.putB("lessonsPt",!pt[0]);h.rebuild();}));
  col.addView(row);
  String appLabel=LessonLauncher.savedLabel(h);
  LinearLayout appRow=Ui.row(c);
  appRow.addView(Ui.pill(c,t,appLabel.isEmpty()
   ?"App das aulas: escolher":"App das aulas: "+appLabel,
   v->{saveState.run();LessonLauncher.choose(h,null,saveState);}));
  col.addView(appRow);
  col.addView(Ui.sub(c,t,appLabel.isEmpty()
   ?"Na primeira aula você escolhe o app (ex.: YouTube Morphe) e ele vira o padrão."
   :"As aulas abrem direto em "+appLabel+". Para voltar, gesto/botão de voltar ou apps recentes: você cai aqui, como deixou."));
  List<View> ideas=new ArrayList<>();int i=0;
  for(String s:new String[]{"gestual e movimento","anatomia humana","perspectiva","luz e sombra","mãos e pés","rosto e expressão","roupas e dobras","desenho de imaginação"}){
   final String topic=s;
   ideas.add(Icons.menuTile(c,t,"▶",topic,i++,v->{q.setText(topic);
    q.setSelection(q.getText().length());saveState.run();}));}
  PinterestMenu.section(c,t,col,"Ideias de pesquisa",ideas);
  List<String> favs=st.list("favLessons");
  if(!favs.isEmpty()){List<View> tiles=new ArrayList<>();int j=0;
   for(String f:favs){String[] parts=f.split("\t",2);final String url=parts.length>1?parts[1]:parts[0];
    tiles.add(Icons.menuTile(c,t,"★",parts[0],j++,v->{
     if(LessonLauncher.isYouTube(url))LessonLauncher.open(h,url,saveState);
     else openSite(h,url,"Aula");}));}
   PinterestMenu.section(c,t,col,"Favoritas",tiles);}
  h.setPlusOptions(new PlusOption("Salvar aula favorita","★",()->{
    EditText name=field(h,"Nome da aula","");EditText url=field(h,"Link do YouTube","");
    LinearLayout box=Ui.col(c);box.setPadding(28,8,28,4);box.addView(name);box.addView(url);
    Motion.showDialog(new AlertDialog.Builder(c).setTitle("Aula favorita").setView(box)
     .setPositiveButton("Salvar",(d,w)->{String u=url.getText().toString().trim();
      if(!u.startsWith("http")){h.toast("Link inválido");return;}
      List<String> f=st.list("favLessons");
      f.add((name.getText().toString().trim().isEmpty()?"Aula":name.getText().toString().trim())+"\t"+u);
      saveState.run();st.list("favLessons",f);h.rebuild();})
     .setNegativeButton("Cancelar",null));}),
   new PlusOption("Abrir YouTube","▶",()->
    LessonLauncher.open(h,"https://www.youtube.com",saveState)),
   new PlusOption("App das aulas","▶",()->
    {saveState.run();LessonLauncher.choose(h,null,saveState);}));
  ScrollView sv=Ui.scroll(c,col);scroller[0]=sv;
  int y=st.i("lessonsScroll",0);
  if(y>0)sv.post(()->sv.scrollTo(0,y));
  return sv;}

 /** Inspiração: tópico -> sugestões -> Google Imagens no app. */
 public static View inspiration(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Inspiração","Sugestões de busca para suas referências");
  EditText q=field(h,"Tópico (ex.: poses de luta)","");col.addView(q);
  col.addView(Ui.pill(c,t,"Gerar sugestões",v->{
   String topic=q.getText().toString().trim();
   if(topic.isEmpty()){h.toast("Digite um tópico primeiro");return;}
   h.show(inspirationResults(h,topic),"Inspiração");}));
  h.setPlus("Buscar no Google Imagens",()->openSite(h,"https://www.google.com/imghp","Google Imagens"));
  return Ui.scroll(c,col);}
 static View inspirationResults(Host h,String topic){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Inspiração","Sugestões para "+topic);
  String[] suffix={"referência desenho","pose referência","anatomia referência","character design","gestual","luz e sombra","roupa referência","expressão referência"};
  List<View> tiles=new ArrayList<>();int i=0;
  for(String s:suffix){final String query=topic+" "+s;
   tiles.add(Icons.menuTile(c,t,"⌕",query,i++,v->{
    try{openSite(h,"https://www.google.com/search?tbm=isch&q="+URLEncoder.encode(query,"UTF-8"),"Inspiração");}
    catch(Exception e){h.toast("Erro: "+e.getMessage());}}));}
  PinterestMenu.section(c,t,col,"Buscar imagens",tiles);
  h.setPlus("Nova inspiração",()->h.show(inspiration(h),"Inspiração"));
  return Ui.scroll(c,col);}

 /** Ajuda completa por seção (offline, dentro do app). */
 public static View help(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Ajuda","Como usar o DRAWING V — funciona offline");
  String[][] sections={
   {"Botão +","Extras de cada página ficam no +: abre tela nova de Funções e o retorno é arrastar da borda ou voltar. Na inicial limpa, o + mostra as funções do app; dentro das páginas, as opções da página e Início."},
   {"Pastas e imagens","Grade 3×3 com brecha. Toque abre a imagem (pinça e deslize); segurar abre gerar paleta da imagem (página própria com até 20 cores e até 20 misturas dela), renomear, girar, lixeira, prancheta, galeria, compartilhar e notas. Estilos de pasta pelo +. Em Selecionar imagens, as miniaturas selecionadas ficam sempre visíveis e o + baixa/exporta em lote para a galeria ou pasta do aparelho, ou copia para outra pasta do app. Importar imagem é pela galeria; pasta do aparelho, pelo ZArchiver."},
   {"Pranchetas","Acima das miniaturas fica Estudando agora: até 6 estudos, só o nome e a cor da prioridade (vermelho alta, amarelo média, verde baixa), setas ↑ ↓ para organizar a ordem, toque num item para editar/excluir, Adicionar e Ordenar por prioridade. A mostra expõe as miniaturas de cada prancheta nos mesmos estilos das pastas (quadrada, arredondada, redonda, panorâmica, detalhada) pelo +. Um dedo move a imagem, um dedo no vazio passeia, pinça dá zoom no foco. Toque seleciona e a alça redimensiona; segurar traz notas e camadas; conectar liga imagens em árvore de ideias. Até 800 por prancheta."},
   {"Sites","Navegação dentro do app sem filtro, retorno ao ponto exato. No + do site, direto: ler/parar imagens da tela, baixar em lote ou selecionar manualmente (miniaturas selecionadas sempre visíveis), escolhendo pasta do app, galeria do celular ou pasta do aparelho pelo ZArchiver, na maior qualidade que o site oferece — vale para Pinterest (baixar pasta), rede social, banco de imagens e qualquer site. Segurar numa imagem baixa direto. Site de fontes salvo em Sites: baixar fonte pergunta FONTES na memória interna, nova pasta, pasta do aparelho pelo ZArchiver ou instalar no app."},
   {"Aulas","Buscar e favoritas abrem direto no app que você escolher uma vez na página de Aulas (ex.: YouTube Morphe), sem perguntar de novo; trocar ou limpar o padrão fica no botão App das aulas. Para voltar ao DRAWING V, gesto/botão de voltar dentro do app ou apps recentes: a página de Aulas continua como você deixou, com a busca e a posição. Se o app escolhido sumir, abre o seletor normal do Android."},
   {"Cores","Roda com harmonias e mesclas ao vivo em cartões de receita (nome, pontinhos numerados na ordem e fórmula com hex e pesos de cada resultado; 8 mesclas nas harmonias de 3 e 4 cores, 7 proporções na Complementar). Extrair paleta de imagem abre página própria para analisar a foto, com até 20 cores coletadas e até 20 cartões de mistura da paleta, salvar em Paletas do usuário igual a antes; segurar numa imagem de pasta também gera a paleta dela nessa página. Paletas nomeadas, mesclar e meu material pelo +."},
   {"Livros","Pasta de PDFs do aparelho escolhida pelo ZArchiver, com capas pré-aquecidas antes de abrir, em sincronia com a página; abre no leitor padrão da Xiaomi. Leitor interno opcional pelo +."},
   {"Temas","Claro (branco com rosa e azul pastel, textos pretos) e escuro (roxo profundo, textos brancos), cada um com sua imagem de fundo e cores próprias no app inteiro; foto de fundo escolhida predomina sobre a do tema, com nitidez/desfoque, fonte externa instalada pelo ZArchiver, menu e tamanhos de botões, ícones e textos, desfoque das janelas flutuantes (Temas · App inteiro) com sombra desfocada a 50%, velocidade das animações valendo para o app inteiro (páginas, janelas, imagens, inércia e ondas) e imagem inferior de início (galeria, pastas, sites salvos ou IA no Muse) conectada à capa por blur. Texto é fixo pela cor do modo, com sombra difusa para ler sobre qualquer fundo — sem texto adaptativo trocando de cor."},
   {"Backup","Total leva mídias, dados e links; parcial leva conta e links. Importar mescla sem apagar. Backup do VICTOR CRIA também entra (pastas, pranchetas, sites). Só o backup usa o gestor nativo: exportar/importar escolhe a conta do Drive ou o local nele, e Enviar p/ Drive vai pelo compartilhar. Arquivos internos do aparelho (PDFs, fontes, pastas) são pelo ZArchiver e imagens, pela galeria."},
   {"Perfil","Capa descendo atrás de nome, conta e estudo, dissolvendo com transparência real até sumir nesse limite; foto, nome, foco, tempo de estudo, lixeira de 30 dias, acessibilidade e mini player. Estudando agora fica na página de Pranchetas, acima das miniaturas. Capa e imagem inferior de início em alta resolução, sem perda de qualidade."},
   {"Aparelho adaptativo","O app se ajusta ao aparelho: no POCO M6 Pro 4G usa a tela AMOLED a 120Hz em uso normal e desce para 60Hz em economia de bateria ou calor, dimensiona o trabalho de fundo pelos núcleos do Helio G99 Ultra deixando folga para a interface, e o cache de imagens pela RAM real — fluidez sem drenar a bateria."},
   {"Rede de ação","As funções se comunicam: mudar dados, tema, perfil ou cores numa página atualiza as outras sem você reabrir; trabalho de fundo é compartilhado e sem duplicar; caches são podados juntos sob pressão de memória; site coberto e animação escondida pausam para poupar bateria."},
   {"Offline","Pastas, pranchetas, cores, livros já no aparelho e ajuda funcionam sem internet. Sites, aulas e inspiração precisam de conexão."}};
  for(String[] s:sections){
   col.addView(Ui.text(c,t,s[0],19,true));
   col.addView(Ui.sub(c,t,s[1]));}
  col.addView(Ui.sub(c,t,"Diagnóstico da rede: "+ActionNet.stats()));
  // 1.62: relatorio de falha guardado no aparelho.
  col.addView(Ui.text(c,t,"Relatório de falha",19,true));
  if(CrashReport.has(c)){
   col.addView(Ui.sub(c,t,"Há um relatório da última falha guardado "
    +"(versão, aparelho e onde quebrou, sem seus dados)."));
   col.addView(Ui.pill(c,t,"Enviar relatório de falha",
    v->{CrashReport.share(h);CrashReport.clear(c);h.rebuild();}));
   col.addView(Ui.pill(c,t,"Copiar relatório",
    v->CrashReport.copy(h)));
   col.addView(Ui.pill(c,t,"Apagar relatório",
    v->{CrashReport.clear(c);h.toast("Relatório apagado");h.rebuild();}));
  }else col.addView(Ui.sub(c,t,
   "Nenhuma falha registrada. Se o app fechar por um erro, o "
   +"relatório fica guardado aqui para você enviar."));
  h.setPlus("Início",()->h.go("Início"));
  return Ui.scroll(c,col);}
}
