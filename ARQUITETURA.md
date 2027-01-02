# DRAWING V — mapa de arquitetura

Como a cadeia de códigos está organizada, onde cada função mora e como
uma mudança atravessa o app. Leia junto com `LEIA-ME-PARA-OUTRA-IA.md`
(regras que não podem regredir) e `README.md` (histórico versão a
versão com a causa de cada defeito). Versão atual: `tools/versao.txt`
é a fonte única do número — README, LEIA-ME e o eco final da trava
precisam bater com ela (a trava confere).

## Princípios

- Java puro, zero dependências, UI 100% programática, uma Activity.
- Segmentado por função/tela: cada pacote é uma área do app; função
  nova nasce em arquivo/pacote próprio, nunca dentro de outra tela.
- Um caminho único para cada preocupação transversal (rede de ação,
  dados, imagens, animação, janelas): tela nenhuma cria o seu.
- Organizar sem mudar comportamento: refatoração só com a trava verde
  antes e depois; parte arriscada sem ganho real não se mexe.

## Pacotes (`app/src/main/java/com/victor/drawingv/`)

| Pacote | Responsabilidade |
|---|---|
| (raiz) `MainActivity` | Hospeda navegação/chrome, seletores de arquivo/imagem, intents e o botão +. Não contém tela. |
| `core/` | Infraestrutura comum: `ActionNet` (eventos + lanes de trabalho + governador), `Store` (dados), `Nav`/`Host` (pilha de telas e contrato com as telas), `Motion` (relógio único de animação e janelas), `Theme`/`ThemeModes`/`ThemeIdentity`/`Ui`/`Icons`/`ButtonColors` (visual: seis temas exclusivos — Claro azul pálido e Escuro teal escuro (2.06, sem tema novo: só fundo+grading novos nos mesmos modos), Renascimento, usuário (1.93), Claro Fosco branco frio e Escuro Fosco azul profundo sem roxo (2.04/2.05) — um caminho só de fundo/grading; grading fosco total: paletas/janelas/cartões/acentos/textos no tecido, sem foto de fundo nos temas fosco, a textura do tecido é o fundo), `ImageLoader` (carregador único, incl. hi-res da prancheta), `GlassPopup`/`PopupBackdrop` (janelas flutuantes e blur), `Renaissance` (tema Renascimento 1.92: obra por página, grading da obra; 1.98: fundos finais preparados de todas as páginas em `Depth` memória+disco, pré-carregados fora da UI, aplicados no mesmo quadro ao apresentar), `IconPack` (1.98/1.99/2.00/2.01/2.02/2.03/2.04/2.05/2.06: quatorze pacotes de ícones Padrão/Vidro Pastel/Renascimento sem bordas/AMOLED Neon translúcido/Neumórfico Branco/Neumórfico Preto Azulado/Xiaomi Desenhados um a um/Coringa Tecido adaptativo/Relevo Fosco/Estilo 1 Fosco/Estilo 3 Fosco/Coringa Fosco (2.05: ícone por baixo do tecido, luz/sombra difusas desenham a forma, sem placa/borda, folha clara/escura adaptando ao Claro/Escuro Fosco)/Gotas de Tinta adaptativo claro/escuro pela claridade do tema (2.06)/Gradiente Pastel folha única (2.06) — os dois neumórficos são pacotes separados manuais; Coringa e Gotas trocam a folha com o tema ativo via `setMode`/`setDarkTheme`; migração única `iconPackV206` dá Gotas a quem nunca escolheu pacote — pelo caminho único de `Icons`, 55 ícones por pacote em folha WebP base64; 2.07: **Só Texto** como 15ª opção sem folha — `iconPack=so-texto` desativa os ícones e redesenha páginas/menus/janelas/extras só com textos à esquerda, sem decodificar folha; 2.08: grupos nomeados separados por fio difuso de 1px na cor do tema (`Ui.groupHeader/groupLine`, caminho único), funções juntinhas dentro do grupo e respiro entre grupos, total onde há grupo), `IconBackdrop` (2.00: fundo real da página pré-desfocado em gaussiano 55% fixo fora da UI, cache por página/tema/ajustes, recorte alinhado atrás da placa de vidro do Neon — scroll só drawBitmap, sem blur por quadro), `ThemeModes` (1.93: fonte única do tema ativo, migração e ajustes guardados do usuário), `Depth` (profundidade de campo 1.90: fundo distante pré-calculado+vinheta, sombra de elevação dos cards, borda luminosa da janela, parallax), `DeviceProfile` (POCO), `PhantomItems`, `VirtualGrid`, `CrashReport`, `Fullscreen`, arquivos/pastas do aparelho. |
| `home/` | Tela inicial limpa: **composta única** pré-montada (`HomeComposite`, 1.95/1.96/1.97: fundo do tema ativo + capa dissolvendo + inferior fundidos num bitmap dimensionado à janela real, recorte exato por camada sem vazamento, cache persistente sem perda, nascimento pronto segurando o primeiro quadro sem cache, remontagem invisível; nos temas fosco (2.05) capa/inferior entram como estampa mesclada ao tecido com blur/difusão, sem corte duro, foto/nome/foco por cima com volume fosco; segurar capa/inferior não abre menu de arquivo — configuração em Temas > Início, incl. `themes/HomeCoverSettings`), ondas, foto de perfil, gradiente regulável. A capa do Perfil reusa `CoverFadeView`. |
| `folders/` | Pastas, pasta aberta, visualizador, mosaicos de capa e conexões. 1.89: proporções Pinterest em cache persistido com pré-aquecimento fora da UI e miniatura dimensionada à célula (pasta de 1000 medida). |
| `board/` | Pranchetas: Estudando agora acima das miniaturas (`StudyingNow`, até 6, cor da prioridade, setas; saiu do Perfil na 1.84), canvas (`BoardView`, gestos e hi-res), tela e importação. |
| `sites/` | Navegador interno (`SitesScreen`), coletor de imagens, seletor de imagens e adblock por site. |
| `colors/` | Roda de cores/harmonias e mesclas (1.88: 8 opções nas harmonias de 3/4 cores, 7 proporções na Complementar), paletas, material e página própria de coleta a partir de foto (`ImagePaletteScreen`, 1.88: foto grande p/ analisar, até 20 cores únicas — `PaletteExtractor.MAX_COLORS=20`, frequência + distância 42/24 — e até 20 cartões de mistura sem duplicar; entrada de Cores e segurar imagem → "Gerar paleta da imagem" pelo menu único `core/ImageActions`/`Host.openImagePalette`, TOTAL onde o gesto aparece; salvar em Paletas do usuário é o `PaletteSaver` de sempre, intacto). |
| `books/` | Livros (PDF): lista, capas (`PdfCoverCache`), abertura no leitor e leitor interno. |
| `themes/` | Loja de Temas por página (`ThemeSections`): fontes, velocidades, cores de botões, foto de perfil, imagem inferior, blur das janelas (`PopupBlurSettings`), profundidade de campo (`DepthSettings`), pacotes de ícones (`IconPackSettings`, 1.98/1.99/2.00/2.01/2.02/2.03/2.04/2.05/2.06/2.07, quatorze pacotes e a opção Só Texto com prévia em lista de textos) e o Tema do usuário num lugar só (`UserThemeSettings`, 1.93) etc. |
| `profile/` | Perfil (capa estendida até ~62%, fim de Tempo de estudo, alfa 0 no limite), estatísticas e aviso de pausa. |
| `backup/` | Exportar/importar (`BackupUtil`, streaming, senha AES-GCM, lê VICTOR CRIA) e a página. 1.89: entrada de mídia única por arquivo (`mediaEntries`, antigo pelo nome-base), lixeira/marcas de vazia/tempo de estudo/adblock/página de PDF restauram, reimportar não duplica (nome determinístico). |
| `extras/` | Aulas (com `LessonLauncher`: app externo escolhido), Inspiração, Museu de Bolso (1.92: acervo offline do Renascimento, `MuseumScreen`+`MuseumData`), Ajuda (uma seção por página atual, 1.89) e Sobre (versão + registro de mudanças por versão, 1.89). |

Classes `*31` (`GlassPopup31`, `BackgroundBlur31`, `ThumbBlur31`,
`WavesBlur31`) isolam APIs do Android 12+ para o minSdk 26 não quebrar:
quem chama decide pela versão, a classe 31 nunca é tocada abaixo dela.

## Como uma mudança atravessa o app

1. **Tela** (`*Screen.build(Host)`): monta a vista com `Ui`/`Theme`,
   lê/grava pelo `Store`, pede navegação/seletores pelo `Host` e
   declara as opções do botão + da página.
2. **Dados**: chave nova no `Store` ⇒ entra no backup
   (`backup/BackupUtil` exportar/importar, com clamp/validação na
   importação; backup antigo mescla, nunca apaga) e, se visível, na
   Ajuda (`extras/ExtraScreens`).
3. **Trabalho pesado** (decode, rede, disco): sempre pela `ActionNet`
   (lanes interactive/io/heavy) e imagens pelo `ImageLoader`. Nada de
   `new Thread`/pool/decode solto — a trava reprova.
4. **Animação/janela**: durações via `Motion.duration(...)`; diálogo e
   progresso via `Motion.showDialog/showProgress` → `GlassPopup`.
   Nada de AlertDialog cru nem duração fixa fora do Motion.
   **REGRA PERMANENTE (1.81, ordem dele): atualização de janela é
   TOTAL ou nao e** — toda janela flutuante de toda página pelo
   caminho único, sem exceção nem caminho próprio; a trava
   (`tools/verificar.sh`) reprova Dialog/PopupWindow/bottom
   sheet/`.show()` fora de `Motion`. Desfoque REAL do sistema só
   dentro da janela (1.85: `GlassPopup31.setBackgroundBlurRadius`,
   Android 12+, tema translúcido/flutuante, véu leve 35%/50% como
   fundo da janela, regulador 0–100% padrão 70%, sombra 50%),
   atrás/fora nítido sem dim/`FLAG_BLUR_BEHIND`, 88% da largura,
   canto 36dp, rolagem interna quando não couber. Captura só
   como reserva alinhada à área exata da janela onde o sistema
   não borra entre janelas (`PopupBackdrop.applyFallback`);
   captura como caminho principal reprova na trava (era o
   simulado até a 1.84). Todas as camadas recortadas pelo
   mesmo canto 36dp (1.86): a região do blur imita o outline
   do fundo da janela, então véu/reserva declaram
   `getOutline` arredondado (o padrão quadrado vazava blur
   claro nos cantos — esporas) e recortam o desenho; decor
   com `clipToOutline` recorta conteúdo/rolagem e a sombra
   nasce do outline. Fundo de janela sem outline arredondado
   reprova na trava.
5. **Imagem grande de exibição (1.82)**: capa (Perfil/Inicial),
   imagem inferior, foto de perfil e prévias delas em Temas vão
   pelo caminho hi-res do `ImageLoader` (`loadHiResFor`,
   `DISPLAY_MAX=2560`/`PROFILE_MAX=768`), nunca pelo teto de
   miniatura (384px no POCO) nem pelo cache em disco
   recomprimido. Item repetido atualiza TOTAL em todas as
   páginas onde aparece; a trava reprova pedido grande fora
   do hi-res nesses lugares.
6. **Tema Renascimento e Museu (1.92)**: `core/Renaissance` é a
   fonte única do tema (obra por página com herança coerente,
   paleta/grading por obra, fundos em base64 com cache de 3 e
   decode fora da UI), chave `themeMode` no backup. Museu de Bolso é acervo offline em
   `extras/MuseumData` (movimento, linha do tempo, artistas,
   obras reusando os fundos, estudo) com busca; sem internet.
   **Tema/identidade (1.83; fundos/grading refeitos na
   2.06)**: Claro (azul pálido, textos pretos) e Escuro
   (teal escuro, textos brancos) nascem das imagens dele
   em `assets/fundo-claro.jpg.b64`/`fundo-escuro.jpg.b64`
   via `core/ThemeIdentity` — fundo predominante nítido e
   grading geral (botões/ícones/menus/janelas/cartões) da
   imagem do tema ativo, sem o roxo antigo; stamp
   `|g206` e `|fundo=206` na composta invalidam o cache
   do fundo antigo. Não são temas novos: mesmos modos. **Quatro temas exclusivos (1.93)**:
   `core/ThemeModes` é a fonte única do tema ativo; a foto
   própria (`bgphoto`) é o Tema do usuário e só predomina/
   manda no grading com ele ativo, com todas as configurações
   em `themes/UserThemeSettings`; trocar não apaga foto nem
   ajustes guardados, voltar restaura; migração com foto →
   usuário ativo idêntico, sem foto → tema atual; backup novo
   guarda tema+ajustes, antigo com foto = usuário. Cor/fundo
   fora do tema ativo reprova na trava. **Seis temas
   (2.04/2.05)**: Claro/Escuro Fosco entram no mesmo caminho
   único (`ThemeModes.CLARO_FOSCO`/`ESCURO_FOSCO`); grading
   fosco total sem roxo (branco frio no claro, azul profundo
   no escuro; paletas fosco de `ThemeIdentity` referenciadas
   em `ButtonColors`/`ThemeModes`, superfícies de janela/
   cartão no tecido em `Ui`/`GlassPopup`/`PopupBackdrop`),
   sem imagem/foto de fundo nesses temas (a textura do
   tecido é o fundo), entrada em estampa mesclada completa
   e preload fosco junto dos outros temas. **Identidade
   2.06**: Claro azul pálido/Escuro teal escuro nos mesmos
   modos (seis temas), grading total novo nas superfícies
   (`Ui`/`GlassPopup`/`PopupBackdrop`/`Depth`), acento
   salvo antigo substituído só no `Theme`, Tema do
   usuário acompanhando o neutro novo nas superfícies
   com foto/paleta intactas.
7. **Composta única e ordem de surgimento (1.95/1.96/1.97)**: a cena
   da inicial (fundo do tema ativo + capa + inferior) é
   pré-montada em `home/HomeComposite` num bitmap único
   dimensionado à tela, cache persistente sem perda
   `files/home-composite` com chave por conteúdo/ajustes.
   Abertura: um decode antes do primeiro quadro
   (`HomeScreen.preload` síncrono no onCreate, janela no
   neutro do tema ativo, sem crossfade frio) + perfil pronto
   do cache — nunca fundo de tema não ativo nem camada
   intermediária; sem cache, `ensureSync` segura o primeiro
   quadro e monta a cena antes de apresentar (1.96: nada
   entra depois). Geometria exata da cena aprovada: cada
   camada desenhada só dentro do retângulo dela (1.97:
   origem recortada + destino exato `drawExact`, clip
   depois do saveLayer — clip antes não recorta a camada
   no aparelho e vazava na lateral) — dissolução real só
   na faixa de transição, sem vazar por baixo nem por
   cima — e `totalH` da janela real (bounds +
   layout medido), inferior até a base real. Segurar/tocar
   na capa/inferior da inicial não abre nada; configuração
   completa em Temas > Início (capa/inferior/gradiente;
   nitidez no Tema do usuário). Troca que afeta a cena remonta
   fora da UI (último vence), antiga fica até a nova pronta,
   troca atômica. Imagem grande de exibição fora da inicial
   (Perfil, prévias) segue `ImageLoader.loadDisplayFor` com
   cache `files/display-cache` sem perda (1.94); prancheta
   continua `loadHiResFor`. Limpeza profunda (2s) e
   pré-aquecimento de Livros (2,5s) fora da abertura.
8. **Fluidez e reguladores (1.91)**: imagem grande de exibição
   decodifica com prioridade e em paralelo na abertura (3
   vagas, sem fade próprio na inicial); card de profundidade
   não desliga o recorte do pai, parallax só em pixel inteiro,
   grade virtual só revarre após 350px e capa/inferior usam
   camada de hardware — custo por quadro da rolagem mínimo,
   visual da profundidade intacto. Regulador visual: arrastar
   é só prévia ao vivo (valor exato, último vence); soltar
   grava `Store.putIQuiet` + `Host.sliderSaved()` sem
   reconstruir a página nem perder a rolagem (geração sobe p/
   retidas). Vale TOTAL p/ todo regulador irmão.
9. **Profundidade de campo (1.90)**: `core/Depth` é a fonte
   única dos três planos — fundo distante pré-calculado uma
   vez por troca (bitmap em cache fora da UI, vinheta suave,
   sem custo por quadro; identidade e foto própria), meio
   com `Depth.card` (elevação no canto existente, sem tile
   novo; amostras de cor planas, capas que dissolvem fora),
   primeiro plano na janela (blur real dentro mantido,
   sombra de proximidade, borda luminosa dentro do canto
   36dp) e parallax leve pelo `Ui.scroll` único com teto na
   margem do zoom. Regulador `depth` 0–100 padrão 55 em
   Temas (`DepthSettings`, prévia ao vivo, backup com clamp);
   0% delega ao visual anterior exato.
10. **Correção de defeito**: ganha regra nova em `tools/verificar.sh`
   impedindo o retorno, na seção da versão que a introduziu.
11. **Versão**: sobe `tools/versao.txt`, título/entrada do `README.md`,
   snapshot do `LEIA-ME-PARA-OUTRA-IA.md` e o eco final da trava —
   os quatro juntos (a trava confere a consistência).

## Fluxo de trabalho entre frentes

- Repositório `github.com/victoroliveiranegocio-sudo/Drawing-V` é a
  fonte da verdade. Sincronizar antes de editar; push ao fim de toda
  mudança; um editor por vez; divergência de outra frente = parar e
  reportar. Push sem `.github/workflows` (workflow entra pela web) e
  sem chave/segredos (assinatura só via variáveis de ambiente).
- Antes de entregar: `bash tools/verificar.sh` verde, compilação
  inteira assinada, pacote/versão/certificado conferidos no APK.
  Comportamento final quem confirma é o dono no POCO.

## Pontos sensíveis conhecidos (não fatiar sem necessidade)

- `sites/SitesScreen.java` é a maior classe (navegador, retorno exato,
  download em lote, miniaturas de conteúdo). Mexer nela exige o
  trecho do README da área e teste do dono; não dividir por estética.
- `board/BoardView.java` + hi-res do `ImageLoader`: regras 1.73/1.74
  (bitmap mostrado em referência forte, upgrade com gesto assentado).
- `backup/BackupUtil.java`: formatos antigos e do VICTOR CRIA precisam
  continuar legíveis; tetos anti zip-bomb/traversal são intencionais.

12. **Ícones e fundo pronto (1.98/1.99/2.00/2.01/2.02/2.03/2.04/2.05/2.06): ícone de função só nasce em
   `core/Icons` (`iconFor` rótulo+glifo; `PinterestMenu` idem):
   pacote Padrão = glifo em gradiente de sempre; Vidro Pastel,
   Renascimento sem bordas, AMOLED Neon translúcido e os
   dois Neumórficos separados (Branco e Preto Azulado,
   manuais, nunca adaptativos ao tema) =
   `core/IconPack` (55 ícones aprovados por pacote, folha WebP
   base64, chave `iconPack` no backup, tamanho pelo
   `iconScale` de sempre, nenhum atrelado a tema, nenhuma
   borda desenhada em volta); os quatro fosco (Relevo/Estilo 1
   Pastas/Estilo 3 Livros/Coringa chapado, 2.05) são o ícone
   por baixo do tecido — tecido dobrando com volume fosco,
   luz/sombra difusas desenhando a forma, sem placa/borda,
   55 por estilo em folha clara/escura conforme o tema;
   Gotas de Tinta (2.06) adapta a folha clara/escura
   pela claridade do tema ativo e Gradiente Pastel
   (2.06) é folha única legível sobre os dois fundos —
   4 combinações com Claro/Escuro novos e os outros
   temas; total: quatorze pacotes. **Só Texto (2.07)** é a
   15ª opção, sem folha: `Icons.tile/menuTile` viram
   `Icons.textRow` (texto à esquerda em largura cheia,
   sem buraco/chevron/corte), `Ui.pill` à esquerda,
   `Ui.menuGrid/grid` colapsam grade só de linhas de
   texto p/ 1 coluna (conteúdo intacto),
   `GlassPopup.transformList` vira lista de textos em
   1 coluna, `Theme.menuCols()=1`; flutuante vira
   Funções/Extras e some onde outro caminho basta
   (`PlusOption.dup()` marca o caminho alternativo;
   `MainActivity.updateChrome/openPlusMenu` decidem);
   capa vazia/livro sem capa/site sem snapshot mostram
   só nome/texto, capas com foto intactas; nenhuma
   folha é decodificada neste modo. Capa com foto/foto do usuário
   não é ícone. Atrás da placa de vidro do Neon vai o fundo
   real da página desfocado 55% fixo (`core/IconBackdrop`:
   pré-render fora da UI em cache por página/tema/ajustes,
   recorte alinhado à posição real do ícone, scroll sem
   custo de blur; blur do sistema é só entre janelas). Fundo de
   página só pelo caminho preparado: `MainActivity.applyBackground`
   aplica `Depth.applyPrepared` no mesmo quadro (antes do
   crossfade); `Renaissance.preloadAll`/`ThemeIdentity.preloadBoth`
   preparam todas as páginas fora da UI, incl. claro-fosco/
   escuro-fosco no preload (2.05; memória com teto em
   bytes + disco `files/bg-prepared`); não preparado nasce no
   neutro do tema ativo e prepara na lane prioritária — nunca
   obra da página anterior surgindo/trocando depois.
7. **Estudando agora (1.84)**: mora em Pranchetas acima das
   miniaturas (`board/StudyingNow`), até 6, sem moldura/tile,
   nome + cor da prioridade (vermelho/amarelo/verde), setas,
   ordenar por prioridade. Removido TOTAL do Perfil e das
   Estatísticas; mesma chave `studying` (migração/backup sem
   perda, >6 existentes preservados).
