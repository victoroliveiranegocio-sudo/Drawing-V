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
    {saveState.run();LessonLauncher.choose(h,null,saveState);}).dup()); // pilula na pagina
  ScrollView sv=Ui.scroll(c,col);scroller[0]=sv;
  int y=st.i("lessonsScroll",0);
  if(y>0)sv.post(()->sv.scrollTo(0,y));
  return sv;}

 /** Inspiração: tópico -> sugestões -> Google Imagens no app. */
 public static View inspiration(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Inspiração","Sugestões de busca para suas referências");
  EditText q=field(h,"Tópico (ex.: poses de luta)","");col.addView(q);
  col.addView(Ui.pill(c,t,"🏛 Museu de Bolso — Renascimento",
   v->h.go("Museu de Bolso")));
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
  // 2.07 So Texto: voltar retorna a Inspiracao — sem flutuante.
  h.setPlusOptions(new PlusOption("Nova inspiração","✦",
   ()->h.show(inspiration(h),"Inspiração")).dup());
  return Ui.scroll(c,col);}

 /** Ajuda completa por seção (offline, dentro do app). */
 public static View help(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Ajuda","Como usar o DRAWING V — funciona offline");
  // 1.89: Ajuda cobre cada pagina atual do app, uma secao
  // por pagina (incl. pagina nova da paleta, Estudando agora
  // em Pranchetas, temas claro/escuro e janelas flutuantes).
  String[][] sections={
   {"Início","Tela limpa: capa, foto de perfil, nome, foco, versão e imagem inferior como uma cena única pré-montada (fundo do tema ativo + capa + inferior fundidos), pronta já na primeira tela ao abrir, nos seis temas — sem fundo intermediário nem imagem chegando depois. Nos temas Claro Fosco e Escuro Fosco, a capa e a imagem inferior entram como estampas mescladas ao tecido, com blur e difusão e sem corte duro, e foto, nome e foco ficam por cima com o mesmo volume fosco. Trocar capa, inferior, gradiente ou tema remonta a cena e ela troca de uma vez, já pronta. A configuração da capa, da imagem inferior e do gradiente fica em Temas > Início (nitidez no Tema do usuário): tocar ou segurar na capa/inferior da inicial não abre nada. As funções ficam no botão +. Voltar de qualquer página é arrastar da borda ou o voltar do aparelho, um nível por vez, e cada página retorna onde você deixou."},
   {"Botão + e Funções","Na inicial, o + abre Funções com todas as páginas (Estudar, Descobrir, Conta e ajustes). Dentro de uma página, o + mostra as opções daquela página e Início por último. Página escolhida empilha sobre Funções: sair dela volta ao menu. No Só Texto (Temas > Ícones), o flutuante vira palavra: Funções na inicial e Extras nas páginas com função de acesso único pelo + (Pastas, pasta aberta, Pranchetas, prancheta aberta, adicionar/selecionar imagens, Livros, leitor de PDF, Cores e suas páginas, Aulas, Inspiração, Sites salvos, site aberto, Perfil e gradiente da imagem inferior). Onde outro caminho basta — botão ou lista na própria página, segurar para opções ou voltar — o flutuante nem aparece: Funções, Compartilhado, visualizador de imagem (segurar abre as opções), Backup, selecionar imagens lidas para baixar, resultados da Inspiração, Ajuda, Sobre, Museu de Bolso, Estatísticas, Temas e suas subpáginas. Em Extras só ficam as funções de acesso único e Início; as repetidas saem da lista porque já estão na página ou no segurar."},
   {"Janelas flutuantes","Opções, campos, confirmações e progresso abrem em janela flutuante grande, com desfoque real só dentro dela e a tela atrás nítida. Se as funções não couberem, a janela rola por dentro até a última. A intensidade do desfoque (0–100%, padrão 70%) fica em Temas · App inteiro · Janelas flutuantes. No Só Texto, as opções da janela (inclusive segurar numa imagem, pasta, prancheta, livro ou site) viram lista de textos em uma coluna à esquerda, com toque generoso e sem corte, rolando dentro da janela. Com a profundidade de campo, a janela ganha sombra de proximidade e borda luminosa fina."},
   {"Pastas","Grade das pastas com mosaico das miniaturas contidas, nome e contagem. Pelo +: nova pasta, estilo das pastas (quadrada, arredondada, redonda, panorâmica, detalhada), buscar pasta e ordenar (nome, mais/menos imagens). Segurar numa pasta traz abrir, selecionar, renomear e excluir. Pasta vazia criada por você fica até você excluir."},
   {"Pasta aberta","Imagens da pasta na organização escolhida (Pinterest é o padrão; também grade 2/3/4, lista e panorâmica, pelo + ou em Temas). Pasta grande só monta as miniaturas visíveis e recicla ao rolar, então rola leve mesmo com mil imagens. Pelo +: importar da galeria, selecionar imagens, buscar imagem pelo nome, ordenar e renomear/excluir a pasta. Segurar numa imagem abre o menu dela: gerar paleta da imagem, notas, renomear, girar, lixeira, prancheta, galeria, compartilhar e editar em outro app."},
   {"Selecionar imagens","Toque para selecionar várias da pasta; as selecionadas ficam sempre visíveis na faixa de cima. Pelo +: baixar/exportar em lote para a galeria ou pasta do aparelho, copiar para outra pasta do app, selecionar todas e limpar. Vale igual no seletor de imagens lidas de um site."},
   {"Visualizador de imagem","Imagem em tela cheia em alta resolução: pinça dá zoom, arrastar passeia, deslizar troca para a anterior/próxima (já pré-carregada). Segurar abre as opções da imagem (nos pacotes de ícones, o + também; no Só Texto, é só segurar), incluindo gerar paleta dela. GIF e WebP animado animam de verdade."},
   {"Pranchetas","Acima das miniaturas fica Estudando agora: até 6 estudos, só o nome e a cor da prioridade (vermelho alta, amarelo média, verde baixa), Subir e Descer para organizar a ordem (setas nos pacotes de ícones), toque num item para editar/excluir, Adicionar e Ordenar por prioridade. Abaixo, as pranchetas nos mesmos estilos das pastas pelo +; nova prancheta e importar também pelo +. Pranchetas do VICTOR CRIA entram pelo Backup."},
   {"Prancheta aberta","Canvas de referências (até 800 imagens): um dedo move a imagem, um dedo no vazio passeia, pinça dá zoom no foco sem perder qualidade. Toque seleciona e a alça redimensiona; segurar traz notas, camadas e gerar paleta; conectar liga imagens em árvore de ideias. Pelo +: adicionar das pastas/galeria, enquadrar tudo, zoom normal, girar tela, tempo de estudo e como usar (gestos)."},
   {"Sites salvos","Seus sites em miniatura com o conteúdo da página onde você estava (Pinterest é o padrão; logo é opção no +), nome no canto da miniatura. Pelo +: salvar site, salvar site de fontes e organização. Login e cookies ficam memorizados no aparelho."},
   {"Site aberto","Navegador dentro do app, sem filtro de conteúdo, com retorno ao ponto exato (página e rolagem). No + do site: ler/parar imagens da tela, baixar em lote ou selecionar manualmente na maior qualidade (pasta do app, galeria ou pasta do aparelho pelo ZArchiver), bloquear anúncios do site, recarregar, avançar, copiar link, abrir no navegador e Retornar ao app sem perder o caminho. Segurar numa imagem baixa direto. Fonte baixada de site de fontes pergunta onde guardar (FONTES, nova pasta, aparelho ou instalar no app)."},
   {"Cores","Roda de cores com harmonias e mesclas ao vivo em cartões de receita (nome, pontinhos numerados na ordem e fórmula com hex e pesos de cada resultado; 8 mesclas nas harmonias de 3 e 4 cores, 7 proporções na Complementar). Girar a roda atualiza os cartões no mesmo quadro. Pelo +: extrair paleta de imagem, paletas salvas, Paletas do usuário, mesclar cores, meu material, salvar harmonia e usar a harmonia nos Temas."},
   {"Paleta da imagem","Página própria e independente para coletar cores de uma foto: foto grande para analisar, até 20 cores coletadas em grade (toque copia o hex e usa a cor na roda) e até 20 cartões de mistura da paleta, sem duplicar. Salvar em Paletas do usuário guarda o cartão como sempre. Chega por Cores · Extrair paleta de imagem ou segurando em qualquer imagem e tocando Gerar paleta da imagem — sem alterar a imagem nem a pasta. Voltar retorna onde você estava."},
   {"Paletas salvas, Paletas do usuário e Meu material","Paletas salvas guarda suas paletas nomeadas (aplicar, renomear, excluir); Paletas do usuário é a pasta com os cartões gerados das paletas de imagem; Meu material guarda seus materiais e cores (lápis, tinta, papel). Mesclar cores mistura em camadas com ordem e intensidade e mostra as possibilidades."},
   {"Livros","Pasta de PDFs do aparelho escolhida pelo ZArchiver, com capas prontas antes de abrir e organizações 2×2, 3×3, 4×4, 6×6, lista e Pinterest pelo +. Tocar abre no leitor padrão da Xiaomi, sem copiar o arquivo; leitor interno opcional pelo +, guardando a página onde parou em cada livro."},
   {"Aulas","Buscar e favoritas abrem direto no app que você escolher uma vez na página de Aulas (ex.: YouTube Morphe), sem perguntar de novo; trocar ou limpar o padrão fica no botão App das aulas. Para voltar ao DRAWING V, gesto/botão de voltar dentro do app ou apps recentes: a página de Aulas continua como você deixou, com a busca e a posição. Se o app escolhido sumir, abre o seletor normal do Android."},
   {"Museu de Bolso","Página dedicada ao Renascimento, offline: o movimento e por que foi a virada de chave da arte (perspectiva, anatomia, luz, humanismo, mecenato, imprensa), linha do tempo do Proto-Renascimento ao Maneirismo e ao Norte, fichas dos artistas de peso (vida, por que importam, técnica e obras com ano e onde estão hoje), obras do acervo com imagem e o que observar em cada uma com olhar de desenhista, e o que cada mestre ensina hoje, com atalho para a página do app. Busca no topo filtra o acervo inteiro. Entrada em Funções · Descobrir, Inspiração e Temas."},
   {"Inspiração","Digite um tópico e gere sugestões de busca de referência (pose, anatomia, roupa, expressão…); tocar numa sugestão abre o Google Imagens dentro do app, e as imagens baixam pelo caminho normal dos sites."},
   {"Temas","Seis temas, um ativo por vez, e o escolhido aparece no app inteiro com fundo e cores nascidos dele: Claro (azul pálido, textos pretos), Escuro (teal escuro, textos brancos), Renascimento (cada página com sua obra de fundo e cores nascendo da obra, com profundidade e parallax), Tema do usuário (sua foto predominando, cores nascendo dela), Claro Fosco (tecido fosco branco frio, textos mais foscos e definidos) e Escuro Fosco (tecido fosco preto/azul profundo, sem roxo mandando). Nos temas fosco não entra imagem nem foto de fundo: a textura do tecido dobrando, com volume fosco e suave e luz/sombra difusas, é o fundo, e janelas, cartões, acentos e textos seguem o tecido; a entrada vira estampa mesclada ao tecido, sem corte duro. Tudo do Tema do usuário fica num lugar só, em Temas · Configurar Tema do usuário: escolher/trocar/remover a foto da galeria ou das pastas, nitidez/desfoque com prévia ao vivo, textos brancos ou pretos, paleta e cores da foto e prévia do tema. Escolher outro tema não apaga sua foto nem seus ajustes: voltar ao Tema do usuário restaura tudo como estava. Sem foto escolhida, ele convida a escolher sem quebrar. Organizado por página: cores dos botões e paleta do app, foto de perfil, imagem inferior e gradiente dela, fontes, tamanhos, animações e transições, desfoque das janelas flutuantes, profundidade de campo (0–100%, padrão 55%; 0% volta ao visual anterior exato) e Ícones, com quatorze pacotes: Padrão (glifos em gradiente de sempre), Vidro Pastel (squircle de vidro pastel com glifo branco em relevo), Renascimento sem bordas (placa de afresco com símbolo marfim-dourado, acompanha o tema de mesmo nome mas funciona com qualquer tema), AMOLED Neon translúcido (vidro preto fosco sem borda, brilho neon vazando do canto e o fundo real da página desfocado atrás do ícone, com qualquer tema), Neumórfico Branco e Neumórfico Preto Azulado (dois pacotes separados, escolhidos por você e sem trocar sozinhos; brilho difuso de um lado e sombra difusa do outro definem a forma, sem borda nenhuma, com qualquer tema), Xiaomi Desenhados (cada ícone desenhado um a um, objeto 3D sobre degradê vivo, sem borda, com qualquer tema), Coringa Tecido (o adaptativo: fundo-tecido deformado pelo peso do botão, cava suave, símbolo simples em cor única chapada, sem placa nem borda, trocando junto com o tema ativo para ficar imerso em cada um) e os quatro Tecido Fosco — Relevo Fosco (relevo emergindo do tecido), Estilo 1 Fosco (Pastas), Estilo 3 Fosco (Livros) e Coringa Fosco (chapado) —, todos com o ícone por baixo do tecido: o tecido dobra com volume fosco e suave e a luz/sombra difusas desenham a forma, sem placa, sem borda e sem brilho duro, 55 ícones por estilo adaptando entre a folha clara e a escura conforme o tema (branco frio no Claro Fosco, azul profundo sem roxo no Escuro Fosco), Gotas de Tinta (adaptativo: folha clara ou escura conforme a claridade do tema ativo) e Gradiente Pastel (folha única legível sobre os dois fundos, sem variantes). Gotas de Tinta e Gradiente Pastel combinam com os fundos novos nas 4 combinações — Claro (azul pálido) ou Escuro (teal escuro) com qualquer um dos dois — e também funcionam nos outros temas. E a 15ª opção, Só Texto: desativa os ícones e deixa só textos alinhados à esquerda em todas as páginas, menus, janelas e extras, sem buraco onde havia ícone e sem texto cortado; as funções ficam em grupos nomeados (Estudar, Descobrir, Conta e ajustes em Funções; Nesta página e Navegação em Extras), juntinhas dentro de cada grupo e separadas por um fio difuso de 1px na cor do tema, sem caixa nem borda dura; capa vazia mostra só o nome e capas com foto ficam intactas, sem folha de ícones para decodificar. Quem nunca tinha escolhido pacote ganhou Gotas de Tinta; quem já tinha escolhido continua no seu. Valem em todas as páginas e funções, trocando e voltando em um toque, com tamanho pelo mesmo controle de Menu e tamanhos. No Renascimento, o fundo de cada página já fica preparado antes de você chegar nela, sem a obra surgir atrasada. Texto com sombra difusa para ler sobre qualquer fundo."},
   {"Backup","Total leva mídias, dados e links (pastas e imagens, pranchetas com posições/conexões/tempo, paletas, temas, estudos e prioridades, sites, livros, perfil, lixeira e notas); parcial leva conta e links. Importar mescla sem apagar o que já existe, e backup antigo continua restaurando; backup do VICTOR CRIA também entra (pastas, pranchetas, sites). Com senha, o arquivo só abre com ela. Só o backup usa o gestor nativo (conta do Drive ou local) e Enviar p/ Drive vai pelo compartilhar. Backup não leva login/cookies nem a posição dos sites. Imagem é pela galeria; arquivos internos, pelo ZArchiver."},
   {"Perfil","Capa dissolvendo com transparência real atrás de foto, nome, foco, conta e estudo; foto, nome e foco editáveis, tempo de estudo, lixeira de 30 dias (restaurar ou apagar de vez) e pausa. Estudando agora fica na página de Pranchetas, acima das miniaturas. Capa, foto e imagem inferior em alta resolução."},
   {"Estatísticas de estudo","Tempo de prancheta de hoje e total, últimos 7 dias e pausa — contando o tempo real em cada prancheta aberta. Fica em Extras do Perfil (no + nos pacotes de ícones)."},
   {"Se o app fechar sozinho","O motivo fica guardado no aparelho em palavras simples e aparece na próxima abertura, com enviar/copiar para você mandar e corrigir na raiz. Nada é enviado sozinho, sem notificação e sem rodar em segundo plano. O relatório também fica aqui na Ajuda, em Relatório de falha."},
   {"Sobre e mudanças","Versão instalada e o registro de mudanças por versão ficam na página Sobre, pelo botão abaixo nesta página."},
   {"Offline","Pastas, pranchetas, cores, livros já no aparelho, backup local e ajuda funcionam sem internet. Sites, aulas e inspiração precisam de conexão."}};
  for(String[] s:sections){
   Ui.groupHeader(c,t,col,s[0],19); // 2.08 grupo + fio 1px
   col.addView(Ui.sub(c,t,s[1]));}
  col.addView(Ui.sub(c,t,"Diagnóstico da rede: "+ActionNet.stats()));
  // 1.62: relatorio de falha guardado no aparelho.
  Ui.groupHeader(c,t,col,"Relatório de falha",19); // 2.08 grupo nomeado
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
  col.addView(Ui.pill(c,t,"Sobre o DRAWING V",
   v->h.show(about(h),"Sobre",()->about(h))));
  h.setPlusOptions(
   PlusOption.page("Sobre","◎",()->h.show(about(h),"Sobre",()->about(h))).dup(), // pilula na pagina
   new PlusOption("Início","⌂",()->h.go("Início")).dup()); // voltar
  return Ui.scroll(c,col);}

 /** Sobre (1.89): versao instalada + registro de mudancas por
  *  versao dentro do app (resumo; historico completo com a
  *  causa de cada correcao no README do repositorio). */
 public static View about(Host h){
  Context c=h.activity();Theme t=h.theme();
  LinearLayout col=page(h,"Sobre","DRAWING V — estudo de desenho");
  String version="?";
  try{version=c.getPackageManager()
   .getPackageInfo(c.getPackageName(),0).versionName;}
  catch(Exception ignored){}
  col.addView(Ui.text(c,t,"Versão "+version,22,true));
  col.addView(Ui.sub(c,t,"App pessoal de estudo, feito para o "
   +"seu POCO M6 Pro 4G. Código e histórico completo: "
   +"github.com/victoroliveiranegocio-sudo/Drawing-V "
   +"(README.md, versão por versão)."));
  String[][] changes={
   {"2.08","Só Texto organizado em grupos: cada grupo tem nome (Estudar, Descobrir e Conta e ajustes em Funções; Nesta página e Navegação em Extras, e os grupos de Temas, Perfil, Backup, Museu e Ajuda), as funções de cada grupo ficam mais juntinhas e um fio difuso de 1px na cor do tema separa um grupo do outro, sem caixa nem borda dura. Os quatorze pacotes e os seis temas continuam preservados; fora do Só Texto nada muda."},
   {"2.07","Só Texto em Temas > Ícones, como 15ª opção ao lado dos quatorze pacotes: desativa os ícones e redesenha o app inteiro só com textos alinhados à esquerda — páginas, menus, janelas flutuantes e extras, com espaçamento e toque generosos, sem buraco onde havia ícone e sem texto cortado. Segurar para opções vira lista de textos em uma coluna. O flutuante vira a palavra Funções na inicial e Extras nas páginas com função de acesso único; onde outro caminho basta (botão na página, segurar ou voltar), ele sai. Capa vazia de pasta/prancheta e livro sem capa mostram só o nome; capas com foto e suas imagens ficam intactas. Sem folha de ícones para decodificar neste modo; os quatorze pacotes, os seis temas, o backup e a sua escolha atual continuam preservados."},
   {"2.06","Claro e Escuro de cara nova, sem tema novo: o Claro virou azul pálido (textos pretos) e o Escuro virou teal escuro (textos brancos), com fundo e cores do app inteiro — janelas, cartões, acentos e botões — nascidos das imagens novas, sem o roxo antigo. Dois pacotes de ícones a mais em Temas > Ícones, 55 cada: Gotas de Tinta, adaptativo (folha clara ou escura conforme a claridade do tema), e Gradiente Pastel, folha única legível sobre os dois fundos. Os dois combinam com os fundos novos nas 4 combinações — Claro ou Escuro com Gotas de Tinta ou com Gradiente Pastel — e funcionam também nos outros temas. Quem nunca tinha escolhido pacote de ícones ganhou Gotas de Tinta; quem já tinha escolhido, inclusive o Padrão, continua exatamente no seu. São seis temas e quatorze pacotes de ícones; os anteriores continuam como eram."},
   {"2.05","Lote Tecido Fosco refeito na amostra que você aprovou em 31/12/2026: os ícones dos quatro estilos fosco (Relevo, Estilo 1 Pastas, Estilo 3 Livros e Coringa chapado, 55 cada) agora ficam por baixo do tecido, com o tecido dobrando em volume fosco e suave e a luz/sombra difusas desenhando a forma, sem placa, sem borda e sem brilho duro, adaptando claro/escuro. O grading fosco ficou total e sem roxo: Claro Fosco branco frio, Escuro Fosco preto/azul profundo, com janelas, cartões, acentos e textos no tecido e nenhuma foto de fundo nesses temas — a textura do tecido é o fundo. A entrada ficou completa em estampa mesclada (capa e imagem inferior com blur e difusão, sem corte duro, foto/nome/foco por cima com volume fosco) e os fundos fosco já ficam preparados antes, como os outros temas. São seis temas e doze pacotes de ícones; os anteriores continuam exatamente como eram."},
   {"2.04","Temas Claro Fosco e Escuro Fosco: app inteiro em tecido fosco com dobras, volumes sutis e luz/sombra difusas, textos foscos e definidos, sem imagem de fundo nesses temas. Entrada com capa e imagem inferior como estampas mescladas ao tecido com blur e difusão. Quatro estilos de ícones Tecido Fosco (Relevo, Estilo 1, Estilo 3 e Coringa), 55 cada, adaptando claro/escuro fosco."},
   {"2.03","Ícones Coringa Tecido na Loja de temas (Temas > Ícones): oitavo pacote a mais e o adaptativo — o fundo vira tecido deformado pelo peso do botão, com cava suave em baixo-relevo e símbolo simples em cor única chapada, sem placa nem borda. Ele troca junto com o tema ativo: Claro pastel, Escuro em tons da noite com a cava bem perceptível, Renascimento gasto e rascunhado e Tema do usuário na paleta da sua foto. Os sete pacotes anteriores continuam exatamente como eram; trocar e voltar é um toque, tamanho pelo mesmo controle de sempre, já com presença no padrão. Capas com foto e suas imagens não mudam."},
   {"2.02","Ícones Xiaomi Desenhados na Loja de temas (Temas > Ícones): sétimo pacote a mais, com os 55 ícones aprovados desenhados um a um como imagem, objeto 3D detalhado sobre squircle em degradê vivo, sem borda e sem partículas. Funciona com Claro, Escuro, Renascimento e Tema do usuário. Padrão, Vidro Pastel, Renascimento, AMOLED Neon, Neumórfico Branco e Neumórfico Preto Azulado continuam exatamente como eram; trocar e voltar é um toque, tamanho pelo mesmo controle de sempre, já com presença no padrão. Capas com foto e suas imagens não mudam."},
   {"2.01","Ícones Neumórficos na Loja de temas (Temas > Ícones): dois pacotes separados a mais, Neumórfico Branco e Neumórfico Preto Azulado, cada um com os 55 ícones aprovados, desenhos elaborados com degradê de cor única por ícone. Você escolhe qual usar — eles não trocam sozinhos — e funcionam com Claro, Escuro, Renascimento e Tema do usuário. O brilho difuso de um lado e a sombra difusa do outro definem a forma do botão, sem borda nem contorno nenhum. Padrão, Vidro Pastel, Renascimento e AMOLED Neon continuam exatamente como eram; trocar e voltar é um toque, tamanho pelo mesmo controle de sempre, já com presença no padrão. Capas com foto e suas imagens não mudam."},
   {"2.00","Ícones AMOLED Neon translúcidos na Loja de temas (Temas > Ícones): quarto pacote a mais, com os 55 ícones aprovados em vidro preto fosco translúcido, símbolo em relevo e brilho neon vazando do canto, sem borda nenhuma. Atrás de cada ícone aparece o fundo real da página desfocado através do vidro, em todas as páginas, funções e janelas. Não é atrelado a tema: funciona com Claro, Escuro, Renascimento e Tema do usuário. Padrão, Vidro Pastel e Renascimento continuam exatamente como eram; trocar e voltar é um toque, tamanho pelo mesmo controle de sempre, já com presença no padrão. Capas com foto e suas imagens não mudam."},
   {"1.99","Ícones Renascimento sem bordas na Loja de temas (Temas > Ícones): terceiro pacote a mais, com os 55 ícones aprovados em placa de afresco e símbolo marfim-dourado, sem moldura nem borda em volta, valendo para todas as páginas e funções. Acompanha o tema Renascimento mas não é atrelado a ele: funciona com Claro, Escuro, Renascimento e Tema do usuário. Padrão e Vidro Pastel continuam exatamente como eram; trocar e voltar é um toque, tamanho pelo mesmo controle de sempre, já com presença no padrão."},
   {"1.98","Ícones Vidro Pastel na Loja de temas (Temas > Ícones): pacote a mais aprovado por você, com squircle de vidro pastel e glifo branco em relevo valendo para todas as páginas e funções — menu do +, Temas, Perfil, Backup, botão + flutuante, capas vazias e ações. O pacote Padrão continua exatamente como era e continua sendo o atual até você trocar; voltar é um toque. Tamanho pelo mesmo controle de sempre (Menu e tamanhos), já com presença no padrão. E o fundo do tema Renascimento parou de surgir atrasado: o fundo de cada página agora fica preparado antes (todas as obras, guardado no aparelho) e a página já aparece com a obra certa, em todo o app e nos quatro temas. Na primeira vez após atualizar ou mudar a profundidade, a preparação leva alguns segundos em segundo plano; depois fica pronto."},
   {"1.97","Correção do vazamento lateral da composta da inicial (seu print na 1.96): o pedaço da imagem inferior que aparecia na lateral esquerda por cima da capa, fora da faixa de dissolução, foi fechado — agora cada parte da cena é desenhada só dentro do lugar dela, sem sobra para vazar, e a cópia guardada da cena anterior foi invalidada. Todo o resto da 1.96 continua exatamente igual."},
   {"1.96","Correção da composta da inicial (seu vídeo na 1.95): a imagem inferior não vaza mais por cima da capa nem aparece outra imagem embaixo — cada parte da cena é recortada exatamente no lugar dela, com a dissolução só na faixa de transição, e a inferior desce até a base real da tela. A cena também nasce pronta mesmo sem cópia guardada (a abertura segura o primeiro quadro até ela estar montada), sem a inferior surgindo atrasada. E segurar na capa ou na imagem inferior da inicial não abre mais menu de arquivo: trocar/remover capa e inferior e regular o gradiente ficam em Temas > Início (nitidez no Tema do usuário)."},
   {"1.95","Composta única da tela inicial (sua ideia: capa e inferior são a mesma cena partida em dois): fundo do tema ativo, capa e imagem inferior são pré-montados numa imagem só, guardada pronta no aparelho. Ao abrir, a primeira tela já nasce com a cena final — sem o fundo dourado intermediário, sem perfil roxo e sem a tela se arrumando de repente, em nenhuma abertura e nos quatro temas. Trocar capa, inferior, gradiente, tema, foto ou nitidez/profundidade remonta a cena fora da tela e troca de uma vez, sem salto."},
   {"1.94","Imagem inferior pronta junto com a primeira tela ao abrir (correção na raiz do atraso que restou na 1.93): capa, inferior e foto de perfil são pré-carregadas no início do processo, fora da fila que disputava com fundo e limpeza, com cópia guardada sem perda já no tamanho de exibição — qualidade e dissolução iguais, sem piscar nem deslocar nada. Vale nos quatro temas e no retorno à inicial."},
   {"1.93","Quatro temas, um ativo por vez: Claro, Escuro, Renascimento e Tema do usuário. Sua foto virou o Tema do usuário, com tudo dele num lugar só (foto da galeria ou das pastas, nitidez com prévia ao vivo, textos, cores e prévia); escolher outro tema mostra ele de verdade no app inteiro e não apaga sua foto nem seus ajustes — voltar restaura tudo como estava."},
   {"1.92","Tema Renascimento em Temas, ao lado de claro e escuro: cada página com sua obra de fundo aprovada (uma por página, subpágina herda a mais próxima), cores nascendo da obra, mesmas configurações de profundidade e parallax. E a página Museu de Bolso: acervo offline do Renascimento com o movimento, linha do tempo, fichas dos artistas de peso, obras com imagem e o que observar, e o que cada mestre ensina hoje, com busca no acervo."},
   {"1.91","Fluidez: imagem inferior pronta junto com a tela ao abrir; rolagem mais leve em todas as páginas e em Pastas, com a profundidade mantida; barra de nitidez do fundo e os outros reguladores atuam em tempo real, sincronizados com o dedo, sem a página pular nem perder a rolagem."},
   {"1.90","Profundidade de campo no app inteiro: fundo levemente fora de foco com vinheta suave (pré-calculado, sem travar), pastas/pranchetas/livros/sites e cartões flutuando com sombra macia, janela flutuante perto com sombra e borda luminosa fina (desfoque real dentro mantido) e fundo andando mais devagar ao rolar. Regulador em Temas (0–100%, padrão 55%; 0% é o visual anterior exato), com prévia ao vivo."},
   {"1.89","Lote profissional: backup testado de ponta a ponta e corrigido (lixeira, pasta/prancheta vazia, tempo de estudo, notas e imagens homônimas voltam na restauração; importar de novo não duplica); biblioteca grande mais leve (proporções em cache, miniatura dimensionada à célula); erro em linguagem simples ao reabrir; Ajuda cobrindo cada página e esta página Sobre."},
   {"1.88","Mesclas da roda com 8 opções (3 e 4 cores) e 7 proporções na Complementar; paleta da imagem com até 20 cartões de mistura; página nova e independente da paleta da imagem; segurar em qualquer imagem gera a paleta dela."},
   {"1.87","Paleta da imagem de 14 para até 20 cores únicas, só cor realmente detectada."},
   {"1.86","Cantos das janelas flutuantes sem pontas quadradas: todas as camadas recortadas pelo mesmo canto arredondado."},
   {"1.85","Desfoque real do sistema só dentro das janelas flutuantes, fora nítido, regulador 0–100%."},
   {"1.84","Estudando agora mudou do Perfil para Pranchetas, acima das miniaturas: até 6 estudos, cor da prioridade e setas."},
   {"1.83","Identidades claro pastel (textos pretos) e escuro roxo profundo (textos brancos), cores gerais nascendo da imagem de fundo."},
   {"1.82","Capa do Perfil dissolvendo até ~62% da tela e capa/inferior/foto em alta resolução, sem teto de miniatura."},
   {"1.81–1.80","Janelas flutuantes grandes (88% da largura, rolagem interna) valendo para todas as páginas, sem exceção."},
   {"1.79–1.78","Paleta da imagem com mais cores e cartões de mistura; mesclas da roda como cartões de receita com fórmula."},
   {"1.77","Organização profissional do código e mapa de arquitetura, sem mudar comportamento."},
   {"1.76","Aulas abrem no app escolhido por você (ex.: Morphe) e voltam para a página como estava."},
   {"1.75","Desfoque das janelas regulável em Temas, com sombra a 50%."},
   {"1.74–1.73","Prancheta sem piscar e sem perder qualidade no zoom (alta resolução de verdade)."},
   {"1.72–1.70","Sites salvos mostrando o conteúdo da página; foto de perfil nítida; transições, ícones sem tile e Temas por página."}};
  Ui.groupHeader(c,t,col,"O que mudou, versão por versão",19); // 2.08 grupo nomeado
  for(String[] ch:changes){
   col.addView(Ui.text(c,t,ch[0],17,true));
   col.addView(Ui.sub(c,t,ch[1]));}
  h.setPlusOptions(new PlusOption("Início","⌂",
   ()->h.go("Início")).dup()); // 2.07 voltar basta
  return Ui.scroll(c,col);}
}
