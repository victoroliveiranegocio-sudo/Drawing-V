#!/bin/bash
set -e
cd "$(dirname "$0")/.."
# Icones launcher sao binarios: no repositorio viajam em base64
# (tools/icones-launcher.tar.gz.b64) e o build-ci.sh restaura antes
# de compilar. A trava roda ANTES do build no CI, entao ela mesma
# restaura os faltantes logo no inicio (idempotente), senao um
# checkout limpo reprova com "falta icone mdpi" mesmo com o pacote
# de icones presente no repo. Nao remova: trava anti-retorno no fim.
for d in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
 if [ ! -f "app/src/main/res/mipmap-$d/ic_launcher.png" ] || [ ! -f "app/src/main/res/mipmap-$d/ic_launcher_foreground.png" ]; then
  if [ -f tools/icones-launcher.tar.gz.b64 ]; then
   base64 -d tools/icones-launcher.tar.gz.b64 | tar xzf - -C .
  fi
  break
 fi
done
for p in core home profile backup folders board sites colors books themes; do
 test -d "app/src/main/java/com/victor/drawingv/$p" || { echo "falta pacote $p"; exit 1; }
done
grep -q "importVictorCria" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "MAX_ITEMS=800" app/src/main/java/com/victor/drawingv/board/BoardView.java
grep -q "originals" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "imageId" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "boardcam" app/src/main/java/com/victor/drawingv/board/BoardView.java
grep -q "boardconn" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "FADE_MS" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "crossFade" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "activityFade" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES" app/src/main/java/com/victor/drawingv/core/Fullscreen.java
grep -q 'maxAspectRatio="2.4"' app/src/main/AndroidManifest.xml
grep -q 'android:icon="@mipmap/ic_launcher"' app/src/main/AndroidManifest.xml
grep -q 'android:roundIcon="@mipmap/ic_launcher_round"' app/src/main/AndroidManifest.xml
test -f app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
test -f app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
for d in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
 test -f "app/src/main/res/mipmap-$d/ic_launcher.png" || { echo "falta icone $d"; exit 1; }
 test -f "app/src/main/res/mipmap-$d/ic_launcher_foreground.png" || { echo "falta foreground $d"; exit 1; }
done
grep -q "FOLDER_GRID_COLS=3" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "folderThumbs" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "folderStyle" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "addThumbs(h,col,folder,imgs)" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java # 1.46: organizacao configuravel, padrao Pinterest
grep -q "harmonyOffsets" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "drawHarmonyMarkers" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "wheel.invalidate()" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q '"Complementar":return new float\[\]{0,180}' app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q '"Tríade":return new float\[\]{0,120,240}' app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "PaletteExtractor" app/src/main/java/com/victor/drawingv/colors/PaletteExtractor.java
grep -q "Extrair paleta de imagem" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "pickImage(35)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java # 1.88: seletor na pagina nova da paleta
grep -q "code==35" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Paleta da imagem" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
# 1.6: tag String nunca pode virar rota (bug abrir pasta -> inicial)
! grep -rq "wireTiles" app/src/main/java || { echo "wireTiles voltou"; exit 1; }
! grep -rq "setTag(path)" app/src/main/java/com/victor/drawingv/folders || { echo "setTag(path) voltou"; exit 1; }
grep -q "void go(String name)" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "default:return null;" app/src/main/java/com/victor/drawingv/MainActivity.java
# 1.7: imagem pela galeria; PDF pelo ZArchiver/gestor com raiz guardada
grep -q "ACTION_PICK" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "MediaStore.Images.Media.EXTERNAL_CONTENT_URI" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ru.zdevs.zarchiver" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "EXTRA_INITIAL_URI" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "collectPdfs" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
# 1.39: rede de acao detalhada (funcoes comunicando, memoria/bateria)
test -f app/src/main/java/com/victor/drawingv/core/ActionNet.java
test -f app/src/main/java/com/victor/drawingv/core/ImageLoader.java
grep -q "ActionNet.init(this)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ActionNet.subscribe" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ActionNet.setForeground" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "onTrimMemory" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "static void changed" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "ImageLoader.into" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "ImageLoader.loadHiResFor" app/src/main/java/com/victor/drawingv/board/BoardView.java # 1.73: prancheta em alta resolucao no carregador central
grep -q "registerCache" app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java # 1.61: capa PDF segmentada
grep -q "canPrefetch" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java
grep -q "canAnimate" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "onPagePresented" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q 'ActionNet.heavy("backup:process"' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'ActionNet.heavy("download:batch"' app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "bitmapBudgetBytes" app/src/main/java/com/victor/drawingv/core/ImageLoader.java
# nada de pool/thread propria fora da rede (era a fonte de duplicacao/crash)
if grep -RInE "Executors\.new|new Thread\(" app/src/main/java --exclude=ActionNet.java | grep -v "core/ActionNet.java"; then
 echo "pool/thread fora da rede de acao"; exit 1; fi
# 1.40: velocidade das animacoes (geracao IA e icones fora, a pedido dele)
test -f app/src/main/java/com/victor/drawingv/themes/AnimSpeed.java
grep -q "SPEED_KEYS" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_PAGES" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_WINDOWS" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_MEDIA" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "Motion.configure(store)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Animações e transições" app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "SPEED_KEYS" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "fadeAnim.start()" app/src/main/java/com/victor/drawingv/board/BoardView.java
# (1.42: geracao IA voltou so p/ imagem inferior, via Muse; sem AiBackgrounds generico)
! grep -Rq "AiBackgrounds" app/src/main/java || { echo "AiBackgrounds generico voltou"; exit 1; }
! grep -q "vcicones" app/src/main/java/com/victor/drawingv/themes/*.java || { echo "icones instalaveis nao era para trazer"; exit 1; }
# 1.41/1.85: janela flutuante com desfoque real do sistema;
# captura virou so reserva alinhada (ver secao 1.85 no fim)
test -f app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "PopupBackdrop.applyFallback(d,t)" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "BACKDROP_TINT_DARK=0x590E1B20" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "BACKDROP_TINT_LIGHT=0x80E8EEF5" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "behind.draw(sc)" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "boxBlur(shot,r)" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "glass(t,Math.round(POPUP_RADIUS_DP" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
! grep -q "0x40FFFFFF" app/src/main/java/com/victor/drawingv/core/GlassPopup.java || { echo "celula cinza sobre fundo nitido voltou"; exit 1; }
echo "verificar ok"
# 1.8: sites sem piscar, retorno exato, leitura X/play
! grep -q "Motion.fadeIn(v)" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "fade no site voltou (piscar)"; exit 1; }
grep -q "canGoBack" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "setBackInterceptor" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "showNoFade" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Ler imagens da tela" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Retomar" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Retornar ao app" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java

# 1.9: pilha deterministica, permanencia, retorno em todas as janelas
grep -q "popTo" app/src/main/java/com/victor/drawingv/core/Nav.java
grep -q "class Entry" app/src/main/java/com/victor/drawingv/core/Nav.java
! grep -q "recreate()" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "recreate voltou (volta a inicial)"; exit 1; }
grep -q "rebuildEntry" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "nav.popTo(key)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "permanece na pasta/prancheta aberta" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Supplier<View> factory" app/src/main/java/com/victor/drawingv/core/Host.java

# 1.10: respiro entre botoes de harmonia em Cores
grep -q "HARMONY_BUTTON_GAP=32" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "lp.setMargins(HARMONY_BUTTON_GAP/2,8,HARMONY_BUTTON_GAP/2,8)" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java

# 1.11: capa PDF + rodape recolhe + casinha + gesto de borda
grep -q "renderFirstPage" app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java
grep -q "PdfRenderer" app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java
grep -q "updateChrome" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "dispatchTouchEvent" app/src/main/java/com/victor/drawingv/MainActivity.java

# 1.12: extincao de bordas (paginas, cartoes e miniaturas)
! grep -rq "setStroke(" app/src/main/java/com/victor/drawingv/core/Ui.java || { echo "stroke/borda voltou no vidro"; exit 1; }
! grep -rq "clipRound" app/src/main/java || { echo "recorte de miniatura voltou"; exit 1; }
! grep -q "setBackground(Ui.glass" app/src/main/java/com/victor/drawingv/core/Icons.java || { echo "cartao atras do tile voltou"; exit 1; }
! grep -q "setBackground(Ui.glass" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java || { echo "cartao de pasta voltou"; exit 1; }
! grep -q "setBackground(Ui.glass" app/src/main/java/com/victor/drawingv/books/BooksScreen.java || { echo "cartao de livro voltou"; exit 1; }

# 1.13: salvar paleta extraida em Paletas do usuário
grep -q "Salvar em Paletas do usuário" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q "PaletteSaver.save" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q 'FOLDER="Paletas do usuário"' app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java
grep -q 'folders.contains(FOLDER)' app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java
grep -q '"imgs:"+FOLDER' app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java
grep -q "renderCard" app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java

# 1.14: giro da roda suave/sincronizado (sem reconstruir por evento)
grep -q "postOnAnimation" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "requestDisallowInterceptTouchEvent(true)" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "static void updateColors(State" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "new Wheel(c,st,()->updateColors(st))" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
! grep -q "render(h,results));wheelRef" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java || { echo "giro reconstruindo pagina voltou"; exit 1; }

# 1.15: aba Paletas do usuário no + de Cores
 grep -q "setPlusOptions" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
 grep -q "h.go(PaletteSaver.FOLDER)" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
 grep -q "case PaletteSaver.FOLDER" app/src/main/java/com/victor/drawingv/MainActivity.java
 grep -q "FoldersScreen.detail(this,PaletteSaver.FOLDER)" app/src/main/java/com/victor/drawingv/MainActivity.java

# 1.16: segurar imagem abre menu em todo lugar
IA=app/src/main/java/com/victor/drawingv/core/ImageActions.java
test -f "$IA"
for o in "Renomear" "Girar" "Deletar para a lixeira" "Deletar definitivamente" "Adicionar à prancheta" "Enviar para a galeria do aparelho"; do
 grep -q "$o" "$IA" || { echo "falta opcao $o"; exit 1; }
done
grep -q "ImageActions.attach(h,iv,imgs.get(idx)" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "CoverMosaic.build" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "ImageActions.show(host,imgs.get(idx)" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java
grep -q "ImageActions.show(h,path,\"board:\"+name" app/src/main/java/com/victor/drawingv/board/BoardScreen.java
! grep -q "coverZone\|lowerZone" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "1.96 zona/menu de arquivo na capa/inferior da inicial voltou"; exit 1; }
grep -q 'ImageActions.attach(h,prof' app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q '"paletteImage"' app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q "ImageActions.showTrash(h)" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q "Pictures/DRAWING V" "$IA"
grep -q "referencedElsewhere" "$IA"
grep -q "removeBoardIndex" "$IA"

# 1.17: + em todas as paginas, opcoes da pagina + Inicio, sem rodape
test -f app/src/main/java/com/victor/drawingv/core/PlusOption.java
grep -q "void setPlus(String label,Runnable r)" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "setPlusOptions(PlusOption... options)" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "List<PlusOption> plusOptions" app/src/main/java/com/victor/drawingv/core/Nav.java
grep -q "void openPlusMenu()" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'new PlusOption("Início","⌂",()->go("Início"))' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "plusFab.setVisibility(View.VISIBLE)" app/src/main/java/com/victor/drawingv/MainActivity.java
! grep -q "footerBar\|homeFab\|View footer()" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "rodape/casinha voltou"; exit 1; }
for o in "Nova pasta" "Importar imagens da galeria" "Opções da imagem" "Nova prancheta" "Salvar site" "Funções do site" "Trocar pasta de PDFs (ZArchiver)" "Exportar backup total" "Editar perfil"; do
 grep -rq "setPlus(\"$o\"\|PlusOption(\"$o\"" app/src/main/java || { echo "falta opcao do +: $o"; exit 1; }
done
grep -q 'PlusOption.page("Extrair paleta de imagem"' app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q 'PlusOption.page("Paletas do usuário"' app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java

# 1.18: nitidez do fundo com blur real, nunca opacidade/transparencia
test -f app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java
test -f app/src/main/java/com/victor/drawingv/core/BackgroundBlur31.java
grep -q "createBlurEffect" app/src/main/java/com/victor/drawingv/core/BackgroundBlur31.java
grep -q "boxBlur" app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java
grep -q "view.setAlpha(1f)" app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java
grep -q '"Nitidez do fundo"' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q 'Esquerda: desfoque máximo • Direita: nítido' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "h.previewBackground(p)" app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "void previewBackground(int sharpness)" app/src/main/java/com/victor/drawingv/core/Host.java
# 1.90: fundo pelo plano distante (Depth); depth=0 delega ao anterior
grep -q "Depth.applyBackground(bgView,bgBitmap,theme" app/src/main/java/com/victor/drawingv/MainActivity.java
! grep -rq "bgOpacity\|Opacidade do fundo\|desfocado/transparente" app/src/main/java || { echo "opacidade/transparencia do fundo voltou"; exit 1; }

# 1.19: funcoes VC adaptadas, + abre nova tela, retorno por gesto
grep -q "nova tela de Funcoes\|NOVA TELA" app/src/main/java/com/victor/drawingv/MainActivity.java || grep -q "Funções" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'show(Ui.scroll(this,col),"Funções")' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "handleShare" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "android.intent.action.SEND" app/src/main/AndroidManifest.xml
grep -q "pauseAll" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "mediaMap" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "exportToCache" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
test -f app/src/main/java/com/victor/drawingv/core/ShareProvider.java
grep -q "typeface(boolean bold)" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "studyTimer" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
! grep -q "DRAWING V 1.18" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "versao hardcoded voltou"; exit 1; }

# 1.20: inicial limpa sem tiles; + da inicial = funcoes do app; Inicio volta sem funcoes
! grep -q "Icons.tile" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "tiles de funcoes voltaram a inicial"; exit 1; }
grep -q "appFunctions()" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'boolean home="Início".equals(currentTitle)' app/src/main/java/com/victor/drawingv/MainActivity.java
for o in Pastas Pranchetas Sites Cores Livros Temas Backup Perfil; do
 grep -q "\"$o\"" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "falta funcao do app no +: $o"; exit 1; }
done

# 1.21: retorno site sempre exato/suave, sem congelamento de uma vez so
grep -q "BrowserState" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "h.setBackInterceptor(bs.back)" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "scheduleRestore" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "expectReturn" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
! grep -q "pendingRestore\|postDelayed(restore" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "restauracao de uma vez/saltos voltou"; exit 1; }

# 1.22: capa maior proporcional + ondas gradiente transparente animadas sem reinicio
test -f app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "COVER_SCREEN_FRACTION=0.54f" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "setWaveColors" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
! grep -q "760" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "capa fixa 760 voltou"; exit 1; }
grep -q "WAVE_PERIOD_MS=14000" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "Choreographer.FrameCallback" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "phase-=2\*Math.PI" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "LinearGradient" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "Math.sin(Math.PI\*Math.pow(x,0.82))" app/src/main/java/com/victor/drawingv/home/CoverWaves.java # alfa 0 nas pontas do sino
! grep -q "ValueAnimator\|ObjectAnimator\|setRepeat" app/src/main/java/com/victor/drawingv/home/CoverWaves.java || { echo "animacao com reinicio voltou nas ondas"; exit 1; }
grep -q "onDetachedFromWindow" app/src/main/java/com/victor/drawingv/home/CoverWaves.java

# 1.23: retorno site suave sem travada, todos os sites (logica unica)
grep -q "RESTORE_CHECK_MS=90" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "RESTORE_TOLERANCE_PX=24" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "RESTORE_STABLE_CHECKS=2" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q 'covering\[0\]?50:RESTORE_CHECK_MS' app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "putScrollState" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "st.putScrollState(rootUrl,curUrl\[0\],lastY\[0\])" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
! grep -q "restoreHoldUntil" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "correcao por quadro no retorno voltou (travada)"; exit 1; }
! grep -q "Math.abs(y-target2)>2" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "micro-correcao de rolagem voltou"; exit 1; }

# 1.24: nome do app no topo + capa/ondas sem corte seco (transparencia real)
test -f app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
grep -q 'Ui.text(c,t,"DRAWING V",17,true)' app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "Gravity.TOP|Gravity.START" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "CoverFadeView.FADE_START" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 capa dissolvendo assada na composta
grep -q "PorterDuff.Mode.DST_IN" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
grep -q "FADE_START=0.34f" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
! grep -q "t.bg()}" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "faixa opaca da capa voltou (corte seco)"; exit 1; }
grep -q "int\[\] alpha={95,120,145}" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
! grep -q "alpha={120,150,255}" app/src/main/java/com/victor/drawingv/home/CoverWaves.java || { echo "onda terminando opaca voltou (corte seco)"; exit 1; }

# 1.66 substitui 1.28/1.29: texto FIXO pela cor do modo (sem
# adaptatividade trocando preto/branco) + sombra difusa 50% abaixo
test ! -f app/src/main/java/com/victor/drawingv/core/ReadableTextView.java
test ! -f app/src/main/java/com/victor/drawingv/core/AdaptiveTextView.java
test ! -f app/src/main/java/com/victor/drawingv/core/Backdrop.java
! grep -rq "ReadableTextView\|setHaloColor\|AdaptiveTextView\|Backdrop\.register\|Backdrop\.luminanceBehind" app/src/main/java || { echo "texto adaptativo/halo voltou"; exit 1; }
grep -q "TEXT_SHADOW_ALPHA=128" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "readableShadow(v,t)" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "ThemeIdentity.TEXT_DARK:ThemeIdentity.TEXT_LIGHT" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "ThemeIdentity.SUB_DARK:ThemeIdentity.SUB_LIGHT" app/src/main/java/com/victor/drawingv/core/Theme.java
! grep -q "setTextColor(0xFFFFFFFF)" app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "texto da inicial fora da cor do modo voltou"; exit 1; }

# 1.26: ondas com cores do papel de fundo (bgphoto), nao acentos fixos
test -f app/src/main/java/com/victor/drawingv/home/WallpaperPalette.java
grep -q "WallpaperPalette.waveColors(waveSrc" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 cores das ondas na montagem
grep -q 'st.s("bgphoto","")' app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 foto do usuario na spec da composta
grep -q "WAVE_COLOR_COUNT=3" app/src/main/java/com/victor/drawingv/home/WallpaperPalette.java
grep -q "MIN_WAVE_DISTANCE=56" app/src/main/java/com/victor/drawingv/home/WallpaperPalette.java
grep -q "int\[\] cols=waveColors" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
! grep -q "int\[\] cols={t.accent,t.accent2,t.bg()}" app/src/main/java/com/victor/drawingv/home/CoverWaves.java || { echo "ondas com acentos fixos voltaram"; exit 1; }

# 1.27: textos da inicial de volta (comentario nao pode engolir setText)
grep -q "v.setText(s);v.setTextSize(t.scaledText(sp));v.setTextColor(t.text());" app/src/main/java/com/victor/drawingv/core/Ui.java
! grep -q "fundov.setText\|capaappName" app/src/main/java/com/victor/drawingv/core/Ui.java app/src/main/java/com/victor/drawingv/home/HomeScreen.java || { echo "comentario engolindo codigo voltou"; exit 1; }
grep -q "Gravity.TOP|Gravity.END" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "Ui.text(c,t,version(c),15,true)" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "userName=Ui.text" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "ProfilePhotoView.widthFor" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "info.addView(dateView);" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q '"Objetivo: "+st.s("goal"' app/src/main/java/com/victor/drawingv/home/HomeScreen.java

# 1.30: fontes externas (memoria/site/Google Fonts), previa na propria fonte, backup
test -f app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "Da memória interna" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "Instalar do site" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "fonts.googleapis.com/css2" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "isFontMagic" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "MAX_FONT_BYTES" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "tv.setTypeface(tf)" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q "AaBbGg" app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q '"ext:"+file' app/src/main/java/com/victor/drawingv/themes/Fonts.java
grep -q 'font.startsWith("ext:")' app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "FONT_CACHE" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "void pickFiles(int code,String mime)" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "code==36" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Fonts.installFromUri" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'Fonts.build(h),"Fontes"' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q 'root.put("fonts"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "Fonts.installed(st)" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
! grep -q "setItems(f" app/src/main/java/com/victor/drawingv/themes/*.java || { echo "dialogo antigo de fontes voltou"; exit 1; }

grep -q 'PlusOption.page("Tema do usuário"' app/src/main/java/com/victor/drawingv/themes/*.java # 1.93: foto virou Tema do usuario, lugar unico
# 1.30b: fonte aplicada em tudo (paginas, menus, dialogos, progresso)
grep -q "applyFont" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "fontDialog(d)" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "showProgress" app/src/main/java/com/victor/drawingv/core/Motion.java
! grep -rq "pd.show()" app/src/main/java || { echo "progresso sem fonte do app voltou"; exit 1; }
! grep -q "Typeface.MONOSPACE" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java || { echo "hex fora da fonte do app voltou"; exit 1; }
grep -q "theme.typeface(true)" app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java

# 1.31: estilos de organizacao do menu + tamanhos botoes/icones/textos
test -f app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
for st in grade2 grade3 grade4 lista icones texto; do grep -q "\"$st\"" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java || { echo "falta estilo menu $st"; exit 1; }; done
for k in buttonScale iconScale textScale menuStyle; do grep -rq "$k" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "falta controle $k"; exit 1; }; done
grep -q "Tamanho dos botões" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
grep -q "Tamanho dos ícones" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
grep -q "Tamanho dos textos" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
grep -q "Prévia do menu" app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
grep -q "menuTile" app/src/main/java/com/victor/drawingv/core/Icons.java
grep -q "menuGrid" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "PinterestMenu.section(this,theme,col" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Menu e tamanhos" app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "scaledText" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q 'root.put("menuStyle"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "FOLDER_GRID_COLS=3" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java

# 1.32: PDF direto no leitor Xiaomi, nunca Xodo/padrao generico
test -f app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "cn.wps.xiaomi.abroad.lite" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "com.android.fileexplorer" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "com.mi.android.globalFileexplorer" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "isXodo" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "PdfOpener.open(h,doc)" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "grantUriPermission" app/src/main/java/com/victor/drawingv/books/PdfOpener.java
grep -q "cn.wps.xiaomi.abroad.lite" app/src/main/AndroidManifest.xml
! grep -q "ACTION_VIEW" app/src/main/java/com/victor/drawingv/books/BooksScreen.java || { echo "PDF generico (Xodo) voltou"; exit 1; }

# 1.33: linha do gradiente difusa/imperceptivel (capa+ondas+fundo)
grep -q "smootherstep" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
grep -q "int n=25" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
grep -q "bell\*bell" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
test -f app/src/main/java/com/victor/drawingv/home/WavesBlur31.java
grep -q "WAVE_BLUR_RADIUS=58f" app/src/main/java/com/victor/drawingv/home/WavesBlur31.java
grep -q "WavesBlur31.apply(this)" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "wavesH\*1.45f" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
! grep -q "0xB3000000" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java || { echo "quina de gradiente da capa voltou"; exit 1; }

# 1.34: janelas popup 3x3 vidro transparente com blur atras (todas)
test -f app/src/main/java/com/victor/drawingv/core/GlassPopup.java
test -f app/src/main/java/com/victor/drawingv/core/GlassPopup31.java
grep -q "POPUP_GRID_COLS=3" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "POPUP_GRID_ROWS=3" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "POPUP_BLUR_RADIUS=140" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "a.height=WindowManager.LayoutParams.WRAP_CONTENT" app/src/main/java/com/victor/drawingv/core/GlassPopup.java # 1.60: altura do conteudo, sem quadrado vazio
grep -q "a.dimAmount=0f" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "setBackgroundBlurRadius" app/src/main/java/com/victor/drawingv/core/GlassPopup31.java
grep -q "GlassPopup.apply(d,t)" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "showDialog(AlertDialog.Builder b)" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "showProgress(ProgressDialog d){present(d);}" app/src/main/java/com/victor/drawingv/core/Motion.java
if grep -rn "new AlertDialog.Builder" app/src/main/java | grep -v "Motion.showDialog(new AlertDialog.Builder" | grep -v "AlertDialog.Builder b=new AlertDialog.Builder" | grep -q .; then echo "dialogo fora do popup 3x3 voltou"; exit 1; fi
if grep -rn '\.show()' app/src/main/java --include=*.java | grep -v "core/Motion.java" | grep -v "Toast.makeText" | grep -q .; then echo "show direto de dialogo voltou"; exit 1; fi

# 1.35: layout Pinterest (lista/secoes) + desfoque de fundo agressivo
test -f app/src/main/java/com/victor/drawingv/core/PinterestMenu.java
grep -q 'STYLE="pinterest"' app/src/main/java/com/victor/drawingv/core/PinterestMenu.java
grep -q "PinterestMenu.row" app/src/main/java/com/victor/drawingv/core/Icons.java
grep -q "PinterestMenu.active(t)" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q 'menuStyle="pinterest"' app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "menuStyleV135" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q '"pinterest","☰","Pinterest (lista)"' app/src/main/java/com/victor/drawingv/themes/MenuLayout.java
grep -q 'PinterestMenu.section(this,theme,col,"Estudar"' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'PinterestMenu.section(this,theme,col,"Conta e ajustes"' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'PinterestMenu.section(c,t,col,"Aparência"' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q 'PinterestMenu.section(c,t,inner,"Conta"' app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q 'PinterestMenu.section(c,t,col,"Exportar"' app/src/main/java/com/victor/drawingv/backup/BackupScreen.java
grep -q "MAX_BLUR_RADIUS=160f" app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java
grep -q "reduced(bitmap,sharpness,r)" app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java
grep -q "Esquerda: desfoque máximo" app/src/main/java/com/victor/drawingv/themes/*.java
! grep -q "56.0" app/src/main/java/com/victor/drawingv/core/BackgroundBlur.java || { echo "blur fraco antigo voltou"; exit 1; }

# 1.36: crash do + nos sites / coletor limitado / selecionar imagens
test -f app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
test -f app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "MAX_PER_READ=800" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "MAX_READ_TOTAL=1200" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "data-original" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "JSON.stringify(out)" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "pollBusy" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "readingStops" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Baixar em lote as imagens lidas" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Selecionar imagens lidas manualmente" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Selecionar todas" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "Baixar selecionadas" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "ActionNet.io" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
! grep -q "querySelectorAll('\*')" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "coletor varrendo pagina inteira voltou"; exit 1; }
! grep -q "getComputedStyle" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "getComputedStyle no coletor voltou"; exit 1; }
! grep -q "v.postDelayed(o.action" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "acao do + em tile desanexado voltou"; exit 1; }
grep -q "Handler(android.os.Looper.getMainLooper())" app/src/main/java/com/victor/drawingv/MainActivity.java

# 1.37: pranchetas com comportamento/opcoes do VICTOR CRIA adaptados
BV=app/src/main/java/com/victor/drawingv/board/BoardView.java
BS=app/src/main/java/com/victor/drawingv/board/BoardScreen.java
test -f "$BV"; test -f app/src/main/java/com/victor/drawingv/board/BoardImport.java
grep -q "pinchSpan" "$BV"          # pinca 1:1 no foco, conta unica
grep -q "dragMode=2" "$BV"         # um dedo no vazio passeia
grep -q "hitHandle" "$BV"          # alca redimensiona so a imagem
grep -q "VelocityTracker" "$BV"    # inercia suave
grep -q "handleConnectTap" "$BV"   # conectar / arvore de ideias
grep -q "moveLayer" "$BV"          # camadas frente/tras
grep -q "removeItem" "$BV"         # tirar da prancheta
grep -q "fitAll" "$BV"; grep -q "resetView" "$BV"
grep -q "LruCache" "$BV"           # miniaturas fora da UI com cache
for o in "Adicionar das pastas" "Adicionar da galeria" "Notas da selecionada" "Conectar imagens" "Tirar selecionada" "Enquadrar tudo" "Zoom normal" "Girar tela" "Como usar (gestos)" "Renomear prancheta" "Excluir prancheta" "Trazer para a frente" "Jogar para trás"; do
 grep -q "$o" "$BS" || { echo "falta opcao da prancheta: $o"; exit 1; }
done
grep -q "ImageActions.notes" "$BS"
grep -q '"notes"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "Selecionar todas" app/src/main/java/com/victor/drawingv/board/BoardImport.java
! grep -q "Ui.load(imgs.get(i),500)" "$BS" || { echo "decode sincrono na prancheta voltou"; exit 1; }

# 1.37b: popup legivel (blur forte + vidro com contraste do tema)
grep -q "0xF2162E36" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "tv.setTypeface(t.typeface(true))" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
# 1.37c: pastas com opcoes do VICTOR CRIA + notas em todo lugar
test -f app/src/main/java/com/victor/drawingv/folders/FolderSelect.java
for o in "Selecionar imagens" "Renomear pasta" "Excluir pasta"; do
 grep -q "$o" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java || { echo "falta opcao de pasta: $o"; exit 1; }
done
for o in "Enviar para prancheta" "Mover para pasta" "Selecionar todas"; do
 grep -q "$o" app/src/main/java/com/victor/drawingv/folders/FolderSelect.java || { echo "falta selecao: $o"; exit 1; }
done
grep -q '"Notas"' app/src/main/java/com/victor/drawingv/core/ImageActions.java
grep -q "Trocar de prancheta" app/src/main/java/com/victor/drawingv/board/BoardScreen.java
grep -q "Tempo de estudo" app/src/main/java/com/victor/drawingv/board/BoardScreen.java

grep -q "Compartilhar" app/src/main/java/com/victor/drawingv/core/ImageActions.java
grep -q "Editar em outro app" app/src/main/java/com/victor/drawingv/core/ImageActions.java
grep -q "Recarregar página" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Editar endereço" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Remover capa" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q "Remover foto" app/src/main/java/com/victor/drawingv/themes/UserThemeSettings.java
grep -q "getParcelableArrayListExtra" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Ordenar A-Z" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "miniPlayer" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java

# 1.38: funcoes do VICTOR CRIA adaptadas + varredura
for o in "Aulas" "Inspiração" "Ajuda"; do
 grep -q "\"$o\"" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "falta pagina $o"; exit 1; }
done
! grep -q 'case "Imagens"' app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "pagina Imagens nao era para trazer"; exit 1; }
! grep -q 'case "Histórico"' app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "historico de links nao era para trazer"; exit 1; }
grep -q "instanceof Uri" app/src/main/java/com/victor/drawingv/MainActivity.java # SEND_MULTIPLE sem crash
grep -q "transformList" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "AdBlock" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "destroyBrowser" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "PdfReaderScreen" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "PalettesScreen" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "BackupCrypto" app/src/main/java/com/victor/drawingv/backup/BackupScreen.java
grep -q "folderStyle" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "zip-bomb" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
# 1.39: rede de acao detalhada (funcoes comunicando, memoria/bateria)
test -f app/src/main/java/com/victor/drawingv/core/ActionNet.java
test -f app/src/main/java/com/victor/drawingv/core/ImageLoader.java
grep -q "ActionNet.init(this)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ActionNet.subscribe" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ActionNet.setForeground" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "onTrimMemory" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "static void changed" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "ImageLoader.into" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "ImageLoader.loadHiResFor" app/src/main/java/com/victor/drawingv/board/BoardView.java # 1.73: prancheta em alta resolucao no carregador central
grep -q "registerCache" app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java # 1.61: capa PDF segmentada
grep -q "canPrefetch" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java
grep -q "canAnimate" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
grep -q "onPagePresented" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q 'ActionNet.heavy("backup:process"' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'ActionNet.heavy("download:batch"' app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "bitmapBudgetBytes" app/src/main/java/com/victor/drawingv/core/ImageLoader.java
# nada de pool/thread propria fora da rede (era a fonte de duplicacao/crash)
if grep -RInE "Executors\.new|new Thread\(" app/src/main/java --exclude=ActionNet.java | grep -v "core/ActionNet.java"; then
 echo "pool/thread fora da rede de acao"; exit 1; fi
# 1.40: velocidade das animacoes (geracao IA e icones fora, a pedido dele)
test -f app/src/main/java/com/victor/drawingv/themes/AnimSpeed.java
grep -q "SPEED_KEYS" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_PAGES" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_WINDOWS" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "CAT_MEDIA" app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "Motion.configure(store)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Animações e transições" app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "SPEED_KEYS" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "fadeAnim.start()" app/src/main/java/com/victor/drawingv/board/BoardView.java
# (1.42: geracao IA voltou so p/ imagem inferior, via Muse; sem AiBackgrounds generico)
! grep -Rq "AiBackgrounds" app/src/main/java || { echo "AiBackgrounds generico voltou"; exit 1; }
! grep -q "vcicones" app/src/main/java/com/victor/drawingv/themes/*.java || { echo "icones instalaveis nao era para trazer"; exit 1; }
echo "verificar ok"

# 1.42: imagem inferior de inicio (Temas: galeria/pastas/sites/IA Muse, blur na conexao)
test -f app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java
test -f app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java
grep -q "SHARP_TOP_FULL" app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java
grep -q "WavesBlur31.apply(blurred," app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java
grep -q "WavesBlur31.apply(ambient," app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java
grep -q 'st.s("homeLower","")' app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 inferior na spec da composta
grep -q '"Imagem inferior de início"' app/src/main/java/com/victor/drawingv/themes/*.java
for o in "Galeria do aparelho" "Pastas do app" "Buscar nos sites salvos" "Gerar com IA no Muse" "Enviar pedido ao Muse"; do
 grep -q "$o" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java || { echo "falta fonte inferior: $o"; exit 1; }
done
grep -q "h.pickImage(37)" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java
grep -q "code==37" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "PENDING_AI" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "showHomeLower" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "downloadHomeLower" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q '"homeLower"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q '"homeLower"' app/src/main/java/com/victor/drawingv/core/ImageActions.java

# 1.43: pastas abrem no clique, vazias removidas, miniaturas fundidas
test -f app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
test -f app/src/main/java/com/victor/drawingv/folders/ThumbBlur31.java
FS=app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "pruneEmptyFolders" "$FS"
grep -q "folderKeep:" "$FS"
grep -q "downloaded.isEmpty())return" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java # 1.66: pasta so nasce com download
grep -q "keepEmpty" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q "v.setOnClickListener(z->open.run())" app/src/main/java/com/victor/drawingv/folders/CoverMosaic.java # toque na miniatura abre
grep -q "CoverMosaic" "$FS"
grep -q "CONNECT_FRACTION" app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
grep -q "ThumbBlur31.apply(blurred)" app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
! grep -q "gapLp" "$FS" || { echo "brecha no mosaico voltou (miniaturas desconectadas)"; exit 1; }

# 1.44: estilos na mostra de pranchetas + perfil POCO M6 Pro 4G
BS=app/src/main/java/com/victor/drawingv/board/BoardScreen.java
grep -q "boardStyle" "$BS"
grep -q '"Estilo das pranchetas"' "$BS"
grep -q "CoverMosaic" "$BS"
grep -q '"board:"+board' "$BS"
grep -q "boardStyle" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "boardStyle" app/src/main/java/com/victor/drawingv/core/Store.java
test -f app/src/main/java/com/victor/drawingv/core/DeviceProfile.java
DP=app/src/main/java/com/victor/drawingv/core/DeviceProfile.java
grep -q "pocoM6Pro4g" "$DP"
grep -q "preferredDisplayModeId" "$DP"
grep -q "targetRefresh" "$DP"
grep -q "laneSizes" "$DP"
grep -q "DeviceProfile.applyDisplay" app/src/main/java/com/victor/drawingv/core/Fullscreen.java
grep -q "DeviceProfile.init" app/src/main/java/com/victor/drawingv/core/ActionNet.java
grep -q "hardwareAccelerated" app/src/main/AndroidManifest.xml
echo "verificar: OK"

# 1.45: ambientacao padrao da inferior como a capa, p/ toda troca futura
LH=app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java
grep -q "PADRAO DE AMBIENTACAO" "$LH"
grep -q "alphaFor" "$LH"
grep -q "heroH+infoH-220" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 sobreposicao da inferior na geometria
grep -q "ambientação padrão" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java
! grep -q "0.92f\*(1f-s)" "$LH" || { echo "topo opaco da inferior voltou"; exit 1; }
echo "verificar: OK 1.45"

# 1.46: panoramica/conexoes igual VICTOR CRIA, tamanho em Temas,
# organizacao dentro da pasta com padrao Pinterest
CM=app/src/main/java/com/victor/drawingv/folders/CoverMosaic.java
FL=app/src/main/java/com/victor/drawingv/themes/FolderLayout.java
test -f "$CM"; test -f "$FL"
grep -q "FADE_DP=18" "$CM"
grep -q "PANORAMA_RATIO=0.36f" "$CM"
grep -q "x-=fade;cw+=fade" "$CM"
grep -q "y-=fade;ch+=fade" "$CM"
grep -q "new ThumbBlendView(c,edges,fade,expansiveGradient)" "$CM"
grep -q "countLabel" "$CM"
grep -q "rampPx" app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
grep -q 'cols=("panoramica".equals(style)||"detalhada".equals(style))?1' "$FS"
grep -q 'cols=("panoramica".equals(style)||"detalhada".equals(style))?1' "$BS"
grep -q "CoverMosaic.coverScale" "$FS"
grep -q "CoverMosaic.coverScale" "$BS"
grep -q '"Pastas e miniaturas"' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q '"Tamanho das capas (pastas e pranchetas)"' "$FL"
grep -q '"coverScale"' "$FL"
grep -q '"thumbScale"' "$FL"
grep -q 'st.s("thumbLayout","pinterest")' "$FS"
for o in pinterest grade3 grade2 grade4 lista panoramica; do
 grep -q "\"$o\"" "$FS" || { echo "falta organizacao miniaturas: $o"; exit 1; }
done
grep -q "aspectRatio" "$FS"
grep -q '"Organização das miniaturas"' "$FS"
for k in coverScale thumbLayout thumbScale; do
 grep -q "\"$k\"" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "backup sem $k"; exit 1; }
 grep -q "\"$k\"" app/src/main/java/com/victor/drawingv/core/Store.java || { echo "rede sem $k"; exit 1; }
done
! grep -q 'previewH=previewW\*9/16' "$FS" || { echo "panoramica antiga 2 colunas voltou"; exit 1; }
echo "verificar: OK 1.46"

# 1.47: desfoque de fundo invadindo mais a inferior, bordas invisiveis
grep -q "SHARP_TOP_FULL=0.78f" "$LH"
! grep -q "SIDE_FEATHER" "$LH" || { echo "pena retangular antiga voltou (borda visivel)"; exit 1; }
echo "verificar: OK 1.47"

# 1.48: gradiente expansivo de transparencia real so nas pastas
grep -q "EXPANSIVE_FRACTION=0.60f" "$CM"
grep -q "EXPANSIVE_MAX_FRACTION=0.68f" "$CM"
grep -q "open,null,true" "$FS"
grep -q "open,null,true" "$FL"
grep -q "a\*(1f-a)\*0.90f" app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
! grep -q "open,null,true" "$BS" || { echo "gradiente expansivo vazou p/ pranchetas"; exit 1; }
echo "verificar: OK 1.48"

# 1.50: inferior SEM contorno oval/vinheta — alfa so depende
# de y, foto sangra ate as laterais, dissolucao so topo/base
grep -q "SHARP_TOP_FULL=0.78f" "$LH"
grep -q "alphaFor(int layer,float y)" "$LH"
grep -q "PorterDuff.Mode.DST_IN" "$LH"
! grep -q "EXPONENT" "$LH" || { echo "superelipse/oval da inferior voltou"; exit 1; }
! grep -q "setScaleX" "$LH" || { echo "escala lateral da inferior voltou"; exit 1; }
! grep -q "sideMask" "$LH" || { echo "mascara lateral da inferior voltou"; exit 1; }
echo "verificar: OK 1.50"

# 1.51: configuracao do gradiente da inferior (formato/intensidade/
# quatro lados, grafico, previa) com transparencia real no alfa
LG=app/src/main/java/com/victor/drawingv/home/LowerGradientConfig.java
LGS=app/src/main/java/com/victor/drawingv/themes/LowerGradientSettings.java
test -f "$LG";test -f "$LGS"
grep -q "DEF_TOP=78" "$LG";grep -q "DEF_BOTTOM=0" "$LG"
grep -q "DEF_LEFT=0" "$LG";grep -q "DEF_RIGHT=0" "$LG"
grep -q "clampIntensity" "$LG";grep -q "clampSide" "$LG"
for f in suave linear expansivo concentrado; do
 grep -q "\"$f\"" "$LG" || { echo "falta formato gradiente $f"; exit 1; }
done
grep -q "setGradientConfig" "$LH"
grep -q "config.alpha(layer,x,y)" "$LH"
grep -q "LowerGradientConfig.fromStore(st)" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 gradiente na chave/montagem
grep -q "Regular gradiente" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java
grep -q "GradientGraphView" "$LGS"
grep -q "Intensidade geral" "$LGS"
for o in Topo Base Esquerda Direita; do
 grep -q "\"$o\"" "$LGS" || { echo "falta lado gradiente $o"; exit 1; }
done
grep -q "homeLowerGrad" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "K_INTENSITY" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q 'title.equals("Gradiente da imagem inferior")' app/src/main/java/com/victor/drawingv/MainActivity.java
echo "verificar: OK 1.51"

# 1.52: graficos mandam na TRANSPARENCIA REAL das bordas — blur/
# ambiente sem alcance proprio invadindo os cantos (so faixa de
# transicao a*(1-a), ambiente minimo); sem botoes duplicados embaixo
grep -q "4f\*a\*(1f-a)" "$LG"
grep -q "layer==1?0.30f:0.06f" "$LG"
! grep -q "otherF" "$LG" || { echo "blur/ambiente com alcance proprio voltou (invade cantos)"; exit 1; }
! grep -q "topF" "$LG" || { echo "blur/ambiente dissolvendo antes da nitida voltou"; exit 1; }
grep -q "WavesBlur31.apply(blurred,18f)" "$LH"
grep -q "WavesBlur31.apply(ambient,28f)" "$LH"
! grep -q '"Predefinições"' "$LGS" || { echo "botoes duplicados embaixo voltaram"; exit 1; }
! grep -q "prow" "$LGS" || { echo "fileira de botoes duplicados voltou"; exit 1; }
echo "verificar: OK 1.52"

# 1.53: inferior ENCAIXADA embaixo/laterais como a capa em cima
# (base/laterais 0, foto ancorada na base, sem respiro final) e
# progressao do gradiente mais agressiva na transparencia
grep -q "DEF_INTENSITY=110" "$LG"
grep -q "K_FITTED" "$LG"
grep -q "c.bottom=0;c.left=0;c.right=0" "$LG"
grep -q "a\*a\*(3f-2f\*a)" "$LG"
grep -q "fitMatrix" "$LH"
grep -q "h-bh\*scale" "$LH"
grep -q "ScaleType.MATRIX" "$LH"
! grep -q "setScaleY" "$LH" || { echo "ampliacao blur/ambiente deslocando inferior das bordas voltou"; exit 1; }
grep -q "screenH\*0.50f" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 altura da inferior na geometria
grep -q "heroH+infoH+160" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 respiro sem inferior na geometria
echo "verificar: OK 1.53"

# 1.54: roda de cores sem auto-reset (Cores nao se reconstroi pela
# propria gravacao; matiz grava so ao soltar) + cores dos botoes
# padrao do app inteiro (fundo/tema/neutro, config em Temas)
BC=app/src/main/java/com/victor/drawingv/core/ButtonColors.java
BCS=app/src/main/java/com/victor/drawingv/themes/ButtonColorSettings.java
test -f "$BC";test -f "$BCS"
grep -q 'title.equals("Cores")' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "return ActionNet.T_THEME.equals(topic)||ActionNet.T_DATA.equals(topic);" app/src/main/java/com/victor/drawingv/MainActivity.java
! grep -q "saveHue(false)" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java || { echo "matiz gravando durante o giro voltou (auto-reset)"; exit 1; }
grep -q "st.saveHue(true); // matiz atual" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "Ui.restylePill" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q 'FUNDO="fundo"' "$BC";grep -q 'TEMA="tema"' "$BC";grep -q 'NEUTRO="neutro"' "$BC"
grep -q 'st.s("bgphoto"' "$BC";grep -q "onColor" "$BC"
grep -q "buttonPalette=ButtonColors.palette" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "t.buttonColor(idx)" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "t.buttonPalette" app/src/main/java/com/victor/drawingv/core/Icons.java
grep -q "Icons.iconFor(label,glyph,idx,t)" app/src/main/java/com/victor/drawingv/core/PinterestMenu.java # 1.98 caminho unico com pacote
grep -q "Icons.icon(glyph,idx,theme)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "t.buttonColor(0)" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q '"Cores dos botões"' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q "ButtonColors.KEY" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "ButtonColors.KEY" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
! grep -q "g.setColor(t.dark?0xFFFFFFFF:0xFF111827)" app/src/main/java/com/victor/drawingv/core/Ui.java || { echo "botao preto/branco fixo voltou"; exit 1; }
echo "verificar: OK 1.54"

# 1.55: inferior desce ate cobrir o rodape da tela (folga medida
# no layout real vira altura da vista; laterais/gradiente intactos)
grep -q "totalH=Math.max(viewportH,lowerTop+baseH)" app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.96 inferior ate a base real da janela
echo "verificar: OK 1.55"

# 1.56: crash em Sites/qualquer pagina salva — interceptador do
# bloqueador roda FORA da UI e nao pode tocar na WebView (getUrl
# fora da thread da tela derrubava o processo em qualquer site)
SS=app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "AtomicReference<String> pageHost" "$SS"
grep -q "pageHost.set(hostOf(u))" "$SS"
grep -q "AtomicBoolean adBlock" "$SS"
grep -q "String ph=pageHost.get()" "$SS"
! grep -Eq '(^|[^A-Za-z])v\.getUrl\(\)' "$SS" || { echo "WebView tocada fora da UI no interceptador voltou (crash em sites)"; exit 1; }
grep -q "renderFails\[0\]>2" "$SS"
grep -q "reopenDestroyed" "$SS"
grep -q "SitesScreen.reopenDestroyed" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "SitesScreen.onPagePresented(nav.top" app/src/main/java/com/victor/drawingv/MainActivity.java
! grep -q "SitesScreen.pauseAll(false)" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "WebView escondida retomando voltou"; exit 1; }
grep -q "browserFallback" "$SS"
grep -q '"fav:"+host' "$SS"
echo "verificar: OK 1.56"

# 1.57: pinca diminuindo nao pode empurrar a foto para fora da tela
# (zoom ancorado no foco + clampPan + assentamento ao soltar)
VS=app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java
grep -q "void clampPan()" "$VS"
grep -q "void settleZoom()" "$VS"
grep -q "tx=focusX-cx-ns\*(lastFocusX-cx-tx)/scale" "$VS"
grep -q "scale=ns;clampPan()" "$VS"
grep -q "tx+=mx;ty+=my;clampPan()" "$VS"
grep -q "lastDist=0;settleZoom()" "$VS"
! grep -q "scale=Math.max(1,Math.min(6,scale\*d/lastDist))" "$VS" || { echo "escala solta sem ancora/clamp voltou (foto some ao diminuir o zoom)"; exit 1; }
echo "verificar: OK 1.57"

# 1.58: retorno de site sem travadas duras fora de sincronismo —
# tela congelada no ato do toque cobre o retorno, restauracao
# escondida embaixo, revelacao so com o ponto estavel
grep -q "PixelCopy.request" "$SS"
grep -q "freezeForce\[0\]=true;freezePage.run()" "$SS"
grep -q "cover.setImageBitmap(frozen\[0\])" "$SS"
grep -q "covering\[0\]=true" "$SS"
grep -q "revealCover.run()" "$SS"
grep -q "history.scrollRestoration='manual'" "$SS"
grep -q "dest.equals(frozenUrl\[0\])" "$SS"
! grep -q "postDelayed(revealCover,2800)" "$SS" && { echo "capa de retorno sem teto (pode prender a tela)"; exit 1; } || true
grep -q "uiHandler.postDelayed(revealCover,2800)" "$SS"
echo "verificar: OK 1.58"

# 1.59: tocar na imagem inferior da inicial NAO abre as
# configuracoes dela — acesso so pelo + > Temas (tile e opcao
# do + de Temas); segurar segue o menu geral da imagem
HS=app/src/main/java/com/victor/drawingv/home/HomeScreen.java
! grep -q "lowerZone.setOnClickListener" "$HS" || { echo "clique na imagem inferior abrindo configuracoes voltou"; exit 1; }
! grep -q "HomeLowerImage.build" "$HS" || { echo "inicial abrindo configuracoes da inferior voltou"; exit 1; }
grep -q '"Imagem inferior de início",0' app/src/main/java/com/victor/drawingv/themes/*.java
grep -q '"Imagem inferior de início",0' app/src/main/java/com/victor/drawingv/themes/*.java
echo "verificar: OK 1.59"

# 1.60: prioridade por BOTAO de nivel (Sem/Baixa/Media/Alta, sem
# digitar sufixo) + janela flutuante que abraca o conteudo e cabe
# na tela (fundo sem altura minima, teto pos-layout, teclado)
SN=app/src/main/java/com/victor/drawingv/board/StudyingNow.java
grep -q "LEVEL_LABEL={\"Sem\",\"Baixa\",\"Média\",\"Alta\"}" "$SN"
grep -q "studyForm(h,\"Adicionar estudo\"" "$SN"
grep -q "studyItem(txt,lv)" "$SN"
grep -q "\"Sem prioridade\"" "$SN"
! grep -q "Ex.: mãos — alta" "$SN" || { echo "prioridade digitada no nome voltou"; exit 1; }
GP=app/src/main/java/com/victor/drawingv/core/GlassPopup.java
PB=app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "POPUP_FORM_MAX_DP=560" "$GP"
grep -q "POPUP_MAX_HEIGHT_PCT=72" "$GP"
grep -q "SOFT_INPUT_ADJUST_RESIZE" "$GP"
grep -q "wrapCustomIfNeeded(d,dm);refit(d,t,fside)" "$GP"
grep -q "styleActionButton" "$GP"
! grep -q "a.height=grid?side" "$GP" || { echo "quadrado vazio da janela voltou"; exit 1; }
grep -q "class StretchDrawable" "$PB"
grep -q "getIntrinsicHeight(){return -1;}" "$PB"
! grep -q "new BitmapDrawable" "$PB" || { echo "fundo com altura minima (vazio gigante) voltou"; exit 1; }
echo "verificar: OK 1.60"

# 1.61: carregamento de todas as paginas/funcoes (fila por
# visibilidade + cache disco + crossfade) e pagina escolhida no
# menu voltando ao MENU, nao a inicial
IL=app/src/main/java/com/victor/drawingv/core/ImageLoader.java
grep -q "loadFor" "$IL"
grep -q "eligible(Request r)" "$IL"
grep -q "thumb-cache" "$IL"
grep -q "deliverBatched" "$IL"
grep -q "MAX_ACTIVE=3" "$IL" # 1.91: capa+perfil+inferior juntas na abertura
! grep -q "WeakReference<Consumer" "$IL" || { echo "callback fraco de imagem voltou (imagem pode nunca chegar)"; exit 1; }
grep -q "ImageLoader.loadFor" app/src/main/java/com/victor/drawingv/folders/ThumbBlendView.java
grep -q "ImageLoader.loadHiResFor" app/src/main/java/com/victor/drawingv/board/BoardView.java # 1.73: prancheta em alta resolucao no carregador central
grep -q "Lane.INTERACTIVE" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java
grep -q "Lane.INTERACTIVE" app/src/main/java/com/victor/drawingv/books/PdfReaderScreen.java
grep -q "FAV_MEM" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "buttonPaletteCache" app/src/main/java/com/victor/drawingv/core/ButtonColors.java
BS=app/src/main/java/com/victor/drawingv/books/BooksScreen.java
PC=app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java
test -f "$PC"
grep -q "booksIndex" "$BS"
grep -q "TILE_BATCH" "$BS"
grep -q "refreshWhenIdle" "$BS"
grep -q "pdf-covers" "$PC"
grep -q "eligible(Request r)" "$PC"
! grep -q "POOL.execute" "$BS" || { echo "capa PDF FIFO voltou"; exit 1; }
grep -q "startsWith(\"booksIndex\")" app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "opensPage" app/src/main/java/com/victor/drawingv/core/PlusOption.java
grep -q "PlusOption.page(name" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "o.opensPage" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "ImageLoader.wake" app/src/main/java/com/victor/drawingv/MainActivity.java
echo "verificar: OK 1.61"

# 1.62: pontos fracos da auditoria resolvidos sem quebrar o
# existente — backup em streaming (nada do zip inteiro em
# memoria), grades grandes virtualizadas com reciclagem e
# relatorio de falha proprio
BU=app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "static Staged readZip" "$BU"
grep -q "backup-import-" "$BU"
grep -q "staged.cleanup()" "$BU"
grep -q "copyFile(data,tmp)" "$BU"
! grep -q "Map<String,byte\[\]>" "$BU" || { echo "backup lendo zip inteiro em memoria voltou"; exit 1; }
VG=app/src/main/java/com/victor/drawingv/core/VirtualGrid.java
test -f "$VG"
grep -q "OVERSCAN_PX" "$VG"
grep -q "pool.pollFirst()" "$VG"
grep -q "indexOf=new IdentityHashMap" "$VG"
! grep -q "v.setTag(i)" "$VG" || { echo "indice na tag da vista (conflita com token do ImageLoader)"; exit 1; }
grep -q "addOnScrollChangedListener" "$VG"
! grep -q "scroller.setOnScrollChangeListener" "$VG" || { echo "grade virtual roubando ouvinte da pagina"; exit 1; }
FS=app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "VIRTUAL_MIN=60" "$FS"
grep -q "addThumbsVirtual" "$FS"
grep -q "imgs.size()>VIRTUAL_MIN" "$FS"
grep -q "FoldersScreen.VIRTUAL_MIN" app/src/main/java/com/victor/drawingv/folders/FolderSelect.java
CR=app/src/main/java/com/victor/drawingv/core/CrashReport.java
test -f "$CR"
grep -q "setDefaultUncaughtExceptionHandler" "$CR"
grep -q "prev.uncaughtException" "$CR"
grep -q "CrashReport.install(this)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "CrashReport.offerIfAny(this)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Relatório de falha" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
echo "verificar: OK 1.62"

# 1.63: tela de funcao abre inteira e REABRE ao voltar ao menu —
# sem trava permanente no tile do menu retido (1.61) e animacao
# padrao de entrada/saida sincronizada sem sobrescrever
MO=app/src/main/java/com/victor/drawingv/core/Motion.java
MA=app/src/main/java/com/victor/drawingv/MainActivity.java
! grep -q "setTag(Boolean.TRUE)" "$MA" || { echo "trava permanente no tile do menu voltou (pagina nao reabre)"; exit 1; }
grep -q "crossFadeGen" "$MO"
grep -q "pageTransitionRemainingMs" "$MO"
grep -q "cancelPageTransition" "$MO"
grep -q "Motion.cancelPageTransition(content)" "$MA"
grep -q "if(!stale(top))return;" "$MA"
grep -q "Motion.pageTransitionRemainingMs()" "$MA"
grep -q "scheduleNetRebuild" "$MA"
echo "verificar: OK 1.63"

# 1.64: transicao de pagina sem fantasma (video dele: Cores/Inspiracao
# sobre o menu Funcoes) — relogio UNICO sequencial: antiga sai na
# primeira metade, nova entra na segunda, nunca as duas visiveis;
# navegar no meio assenta a anterior; escudo segura toque no fade
grep -q "pageAnimator" "$MO"
grep -q "t<0.5f" "$MO"
grep -q "applyExit(gone,style,dir,slide" "$MO"
grep -q "next.setAlpha(0f)" "$MO"
grep -q "shield.setClickable(true)" "$MO"
grep -q "previewPageTransition" "$MO"
! grep -q "gone.animate().alpha(1f)" "$MO" || { echo "antiga solida sob a nova voltou (fantasma)"; exit 1; }
echo "verificar: OK 1.64"

# 1.65: pacote de mascote de pausas REMOVIDO a pedido dele (tela,
# emocoes instalaveis e opcoes no + do Perfil/Pranchetas/Estatisticas);
# fica SO a janela flutuante de aviso de pausa (profile/PauseNotice,
# chamada pelo tempo de estudo, com +5 min).
test ! -f app/src/main/java/com/victor/drawingv/profile/PauseMascot.java || { echo "PauseMascot voltou"; exit 1; }
test -f app/src/main/java/com/victor/drawingv/profile/PauseNotice.java
grep -q "PauseNotice.show" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
grep -q 'setTitle("Pausa")' app/src/main/java/com/victor/drawingv/profile/PauseNotice.java
grep -q '"+5 min"' app/src/main/java/com/victor/drawingv/profile/PauseNotice.java
! grep -Rq "PauseMascot\|pauseMascots\|Mascote de pausas" app/src/main/java || { echo "mascote de pausas voltou ao codigo"; exit 1; }
echo "verificar: OK 1.65"

# 1.66: itens invisiveis removidos e sem gerar de novo; GIF mascote
# removido; janela flutuante de vidro fosco elegante SEM tiles
PI=app/src/main/java/com/victor/drawingv/core/PhantomItems.java
test -f "$PI"
grep -q "validImage(String path,boolean deep)" "$PI"
grep -q "cleanFolderImages" "$PI"
grep -q "cleanBoardImages" "$PI"
grep -q "boardKeep:" "$PI"
grep -q "PhantomItems.cleanAll(store,false)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q 'ActionNet.io("phantom:clean"' app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "PhantomItems.cleanAll(st,true)" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
! grep -q 'boards.add("Prancheta 1");st.list("boards",boards)' app/src/main/java/com/victor/drawingv/board/BoardScreen.java || { echo "prancheta vazia automatica voltou"; exit 1; }
! grep -q 'folders.add("Referências");st.list("folders",folders)' app/src/main/java/com/victor/drawingv/board/BoardImport.java || { echo "pasta vazia automatica voltou"; exit 1; }
! grep -Rq '"GIF mascote"\|"Remover mascote"\|pickFile(34\|code==34\|st.s("mascot"' app/src/main/java || { echo "GIF mascote voltou"; exit 1; }
grep -q 'st.p.contains("mascot")' "$PI" # migracao apaga a chave antiga
GP=app/src/main/java/com/victor/drawingv/core/GlassPopup.java
! grep -q "cellGlass" "$GP" || { echo "tile dentro da janela flutuante voltou"; exit 1; }
grep -q "e.setBackgroundColor(Color.TRANSPARENT); // campo sem tile" "$GP"
grep -q "b.setBackgroundColor(Color.TRANSPARENT);" "$GP"
grep -q "Ui.readableShadow(b,t)" "$GP"
grep -q "PILL_POPUP_TAG" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "LinearGradient(0,0,0,fh" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
echo "verificar: OK 1.66"

# 1.67: texto adaptativo fora de vez; velocidade condizente com o
# valor selecionado no app inteiro (um relogio so: core/Motion)
test ! -f app/src/main/java/com/victor/drawingv/core/AdaptiveTextView.java
test ! -f app/src/main/java/com/victor/drawingv/core/Backdrop.java
! grep -Rq "AdaptiveTextView\|Backdrop\.register\|Backdrop\.luminanceBehind\|luminanceBehind" app/src/main/java || { echo "texto adaptativo voltou"; exit 1; }
MO=app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "public static double factor(int cat)" "$MO"
grep -q "Math.max(16,Math.min(8000,d))" "$MO"
! grep -q "Math.max(60,Math.min(1600" "$MO" || { echo "piso/teto distorcendo velocidade voltou"; exit 1; }
grep -q "windowStyleRes(d.getContext())" "$MO"
grep -q "animRes(a,CAT_PAGES,true)" "$MO"
! grep -q "android.R.style.Animation_Dialog" "$MO" || { echo "animacao de janela fixa do sistema voltou"; exit 1; }
for ms in 80 107 142 160 213 284 320 427 569 640 853 1280; do
  test -f "app/src/main/res/anim/fade_in_$ms.xml" || { echo "fade_in_$ms sumiu"; exit 1; }
  test -f "app/src/main/res/anim/fade_out_$ms.xml" || { echo "fade_out_$ms sumiu"; exit 1; }
  grep -q "WindowAnim_$ms" app/src/main/res/values/styles.xml || { echo "WindowAnim_$ms sumiu"; exit 1; }
done
grep -q "inertia.setDuration(Motion.duration(Motion.CAT_MEDIA,650))" app/src/main/java/com/victor/drawingv/board/BoardView.java
! grep -q "inertia.setDuration(650)" app/src/main/java/com/victor/drawingv/board/BoardView.java || { echo "inercia fixa voltou"; exit 1; }
grep -q "Motion.generalFactor()" app/src/main/java/com/victor/drawingv/home/CoverWaves.java
! grep -Rq "Motion.fadeIn(tile)" app/src/main/java || { echo "fade proprio de tile dessincronizado voltou"; exit 1; }
! grep -q "Math.max(60,Motion.duration" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "piso de 60ms na revelacao do site voltou"; exit 1; }
# nenhuma duracao de animacao fixa fora do relogio unico
! grep -Rn "setDuration([0-9]" app/src/main/java --include="*.java" | grep -v "core/Motion.java" | grep -q . || { echo "duracao fixa fora de core/Motion"; grep -Rn "setDuration([0-9]" app/src/main/java --include="*.java" | grep -v "core/Motion.java"; exit 1; }
echo "verificar: OK 1.67"

# 1.68: lote direto no + do site (app/galeria/aparelho), miniaturas
# selecionadas sempre visiveis, mesmo lote nas pastas baixadas,
# capas PDF pre-aquecidas/sincronas e fontes FONTES/nova/instalar
SS=app/src/main/java/com/victor/drawingv/sites/SitesScreen.java
grep -q "Baixar em lote as imagens lidas" "$SS"
grep -q "Selecionar imagens lidas manualmente" "$SS"
grep -q "Baixar pasta do Pinterest" "$SS"
grep -q "updatePlusForView" "$SS"
grep -q "Galeria do celular · Pictures/DRAWING V" "$SS"
grep -q "Escolher pasta do aparelho" "$SS"
grep -q "Dest.gallery" "$SS"
grep -q "Salvar site de fontes" "$SS"
grep -q "FONTES na memória interna" "$SS"
grep -q "Criar nova pasta na memória interna" "$SS"
grep -q "Instalar fonte no app" "$SS"
grep -q "collectFontLinks" "$SS"
test -f app/src/main/java/com/victor/drawingv/core/DeviceFolders.java
grep -q "pickFolderTree" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "og:image" app/src/main/java/com/victor/drawingv/sites/ImageCollector.java
grep -q "Selecionadas para baixar:" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "THUMB_WAITERS" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java
grep -q "Baixar/exportar selecionadas em lote" app/src/main/java/com/victor/drawingv/folders/FolderSelect.java
grep -q "exportToGalleryFolder" app/src/main/java/com/victor/drawingv/core/ImageActions.java
grep -q "public static void prewarm" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "BooksScreen.prewarm(this)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "step\[0\].doFrame(0)" app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "static void prewarm" app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java
grep -q "fontSites" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
echo "verificar: OK 1.68"

# 1.69: "Retornar ao app" sai direto sem andar no historico do
# site (Instagram nao executava, Google Imagens retrocedia) e
# capas de PDF sem atraso: promocao do prewarm, lane interativa
# p/ capa na tela, longe da tela nao renderiza, scan atrasado
grep -q "void leavePage(View v)" app/src/main/java/com/victor/drawingv/core/Host.java
grep -q "public void leavePage(View v)" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "Runnable returnToApp" "$SS"
grep -q "h.leavePage(f)" "$SS"
! grep "h\.back();" "$SS" | grep -v "public void back(){h.back();}" | grep -q . || { echo "retornar ao app voltou a andar no historico do site"; exit 1; }
PC=app/src/main/java/com/victor/drawingv/books/PdfCoverCache.java
grep -q "r.prewarm=false; // vista na tela promove" "$PC"
grep -q "ACTIVE.get(key)" "$PC"
grep -q "ActionNet.interactive(null" "$PC"
grep -q "MAX_ACTIVE=4" "$PC"
grep -q "waiterState" "$PC"
grep -q "prewarmCap" "$PC"
! grep -q "500000+r.seq" "$PC" || { echo "prewarm depriorizado voltou"; exit 1; }
BS=app/src/main/java/com/victor/drawingv/books/BooksScreen.java
grep -q "ActionNet.uiDelayed(col,1200" "$BS"
grep -q "col.post(PdfCoverCache::wake)" "$BS"
echo "verificar: OK 1.69"

# 1.70 planilha: transicoes sincronizadas c/ opcoes, claro gelo/
# escuro prata, icones/botoes sem tile/borda so forma + sombra 50%,
# ZArchiver internos + nativo so backup, sites conteudo Pinterest,
# ordem das misturas, livros organizacoes, temas por pagina +
# paleta gerada inteligente, foto perfil formato/tamanho/borda
MO=app/src/main/java/com/victor/drawingv/core/Motion.java
grep -q "animTransitionStyle" "$MO"
grep -q "crossFade(ViewGroup parent,View next,boolean forward)" "$MO"
for st in sequencial deslize zoom desvanecer; do grep -q "$st" app/src/main/java/com/victor/drawingv/themes/AnimSpeed.java || { echo "transicao $st sumiu"; exit 1; }; done
test -f app/src/main/res/anim/slide_in_320.xml
test -f app/src/main/res/anim/zoom_in_320.xml
grep -q "WindowAnimSlide_320" app/src/main/res/values/styles.xml
grep -q "ThemeIdentity.bg(dark)" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "BG_DARK=0xFF0E1B20" app/src/main/java/com/victor/drawingv/core/ThemeIdentity.java
! grep -q "drawRoundRect" app/src/main/java/com/victor/drawingv/core/Icons.java || { echo "tile de icone voltou"; exit 1; }
grep -q "TEXT_SHADOW_ALPHA" app/src/main/java/com/victor/drawingv/core/Ui.java
grep -q "ru.zdevs.zarchiver" app/src/main/java/com/victor/drawingv/core/InternalFiles.java
grep -q "ZArchiver não encontrado" app/src/main/java/com/victor/drawingv/MainActivity.java
grep -q "sitesLayout" "$SS"
grep -q "site-snaps" "$SS"
grep -q "Organização dos sites" "$SS"
grep -q "Ordem das cores" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "booksLayout" "$BS"
for lo in grade2 grade3 grade4 grade6 lista pinterest; do grep -q "$lo" "$BS" || { echo "livros $lo sumiu"; exit 1; }; done
test -f app/src/main/java/com/victor/drawingv/themes/ThemeSections.java
test -f app/src/main/java/com/victor/drawingv/themes/AppPaletteSettings.java
grep -q "themePalette" app/src/main/java/com/victor/drawingv/colors/PalettesScreen.java
test -f app/src/main/java/com/victor/drawingv/core/ProfilePhotoView.java
test -f app/src/main/java/com/victor/drawingv/themes/ProfilePhotoSettings.java
grep -q "profileBorderHue" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "animTransitionStyle" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
echo "verificar: OK 1.70"

# 1.71 foto de perfil na frente e nitida: sombra com pincel
# proprio, foto sempre opaca, bringToFront inicial/perfil
PP=app/src/main/java/com/victor/drawingv/core/ProfilePhotoView.java
grep -q "shadowPaint" "$PP"
grep -q "paint.setAlpha(255)" "$PP"
grep -q "c.drawPath(path,shadowPaint)" "$PP"
! grep -q "c.drawPath(path,paint)" "$PP" || { echo "sombra voltou ao pincel da foto (alfa vaza)"; exit 1; }
grep -q "prof.bringToFront()" app/src/main/java/com/victor/drawingv/home/HomeScreen.java
grep -q "prof.bringToFront()" app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
echo "verificar: OK 1.71"

# 1.72 Sites salvos: Conteudo Pinterest padrao + miniatura de
# conteudo gerada sozinha p/ site sem snapshot (print: so icone)
grep -q "sitesLayout172" "$SS"
grep -q 'st.s("sitesLayout","conteudo")' "$SS"
grep -q "Conteúdo · Pinterest (padrão)" "$SS"
! grep -q 'st.s("sitesLayout","logo")' "$SS" || { echo "Sites voltou p/ Logo como padrao"; exit 1; }
grep -q "ensureContentThumb" "$SS"
grep -q "contentImageCandidates" "$SS"
grep -q "og:image" "$SS"
grep -q "sitesnaptry:" "$SS"
grep -q "snapshotKey" "$SS"
grep -q "getLocationInWindow" "$SS"
! grep -q "wv.getLocationOnScreen" "$SS" || { echo "PixelCopy voltou p/ coordenada da tela"; exit 1; }
grep -q "isBlankFrame" "$SS"
grep -q "drawFallback" "$SS"
grep -q "postDelayed(freezePage,2200)" "$SS"
grep -q "sitesLayout172" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
echo "verificar: OK 1.72"

# 1.73 prancheta em alta resolucao: sem teto de miniatura (384px
# no POCO pixelava no zoom), sem disco recomprimido, decode pelo
# tamanho na tela (item x zoom, faixas ate 3200)
BV=app/src/main/java/com/victor/drawingv/board/BoardView.java
IL=app/src/main/java/com/victor/drawingv/core/ImageLoader.java
grep -q "loadHiResFor" "$BV"
grep -q "cachedHiRes" "$BV"
grep -q "BUCKETS={512,1024,1536,2048,2560,3200}" "$BV"
! grep -q "ImageLoader.loadFor(this,path,bucket" "$BV" || { echo "prancheta voltou p/ decode de miniatura (pixelado no zoom)"; exit 1; }
! grep -q "need<=360?360:need<=720?720:1080" "$BV" || { echo "teto 1080 da prancheta voltou"; exit 1; }
grep -q "loadHiResFor" "$IL"
grep -q "hiWanted" "$IL"
grep -q "if(!job.hi){bmp=readDisk" "$IL"
grep -q "!job.hi&&job.wanted<=900" "$IL"
grep -q "createScaledBitmap" app/src/main/java/com/victor/drawingv/core/Ui.java
echo "verificar: OK 1.73"

# 1.74 prancheta sem piscar no zoom: bitmap mostrado em referencia
# forte, upgrade so com gesto assentado, troca atomica p/ maior
grep -q "LinkedHashMap<String,Bitmap> shown" "$BV"
grep -q "void upgradeVisible()" "$BV"
grep -q "postDelayed(settleRun,220)" "$BV"
grep -q "scheduleUpgrade();}}" "$BV"
grep -q "carried.addAll(o.waiters)" "$IL"
# 1.82: admissao virou teto por tipo (miniatura /3; hi-res de
# exibicao ate 20MB e 2/3 do cache) - gigante da prancheta
# continua fora do LRU, referencia forte dela intacta.
grep -q "bmp.getByteCount()<=admit" "$IL"
grep -q ":CACHE.maxSize()/3;" "$IL"
echo "verificar: OK 1.74"

# 1.75 desfoque real regulavel das janelas flutuantes + sombra 50%:
# regulador em Temas > App inteiro > Janelas flutuantes, chave no
# backup com clamp, intensidade manda no PopupBackdrop e no raio
# do sistema; sombra desfocada a 50% atras de cada janela.
grep -q "popupBlur" app/src/main/java/com/victor/drawingv/core/Theme.java
grep -q "clampPopupBlur" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "POPUP_SHADOW_ALPHA=0x80" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "setOutlineAmbientShadowColor" app/src/main/java/com/victor/drawingv/core/GlassPopup.java
grep -q "Janelas flutuantes" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java
grep -q "popupBlur" app/src/main/java/com/victor/drawingv/themes/PopupBlurSettings.java
grep -q '"popupBlur"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
echo "verificar: OK 1.75"

# 1.76 Aulas no app escolhido (Morphe): escolha unica guardada,
# abertura direta na mesma pilha (voltar retorna), fallback seletor,
# estado da pagina guardado, queries minimos sem permissao nova.
LL=app/src/main/java/com/victor/drawingv/extras/LessonLauncher.java
grep -q "lessonsAppPkg" "$LL"
grep -q "queryIntentActivities" "$LL"
grep -q "createChooser" "$LL"
grep -q "Limpar padrão" "$LL"
! grep -q "addFlags(Intent.FLAG_ACTIVITY_NEW_TASK" "$LL" || { echo "Aulas com NEW_TASK: voltar nao retorna a pagina"; exit 1; }
grep -q "LessonLauncher.open" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
grep -q "lessonsQuery" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
grep -q "lessonsScroll" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
grep -q '"lessonsAppPkg"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q "validPkg" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q 'android:host="www.youtube.com"' app/src/main/AndroidManifest.xml
! grep -q "QUERY_ALL_PACKAGES" app/src/main/AndroidManifest.xml || { echo "QUERY_ALL_PACKAGES proibido"; exit 1; }
echo "verificar: OK 1.76"

# 1.77 organizacao profissional sem mudar comportamento: mapa de
# arquitetura presente e cobrindo os pacotes, consistencia de versao
# (versao.txt = README = LEIA-ME = eco final desta trava) e imports
# mortos removidos nao voltam.
test -f ARQUITETURA.md || { echo "falta ARQUITETURA.md"; exit 1; }
for p in core home folders board sites colors books themes profile backup extras; do
 grep -q "\`$p/\`" ARQUITETURA.md || { echo "ARQUITETURA.md sem pacote $p"; exit 1; }
done
read -r VC VN < tools/versao.txt
grep -q "^# DRAWING V $VN" README.md || { echo "README fora da versao $VN"; exit 1; }
grep -q "Snapshot completo do app em \*\*$VN / versionCode $VC\*\*" LEIA-ME-PARA-OUTRA-IA.md || { echo "LEIA-ME fora da versao $VN/$VC"; exit 1; }
! grep -q "import java.io.File;" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "import morto voltou (ExtraScreens)"; exit 1; }
! grep -q "import android.graphics.Bitmap;" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java || { echo "import morto voltou (HomeLowerImage)"; exit 1; }
! grep -q "import java.util.Collections;" app/src/main/java/com/victor/drawingv/sites/AdBlock.java || { echo "import morto voltou (AdBlock)"; exit 1; }
! grep -q "import android.graphics.Typeface;" app/src/main/java/com/victor/drawingv/core/Motion.java || { echo "import morto voltou (Motion)"; exit 1; }
grep -q 'read -r DEF_CODE DEF_NAME < "$ROOT/tools/versao.txt"' tools/build-apk.sh || { echo "build-apk com versao fixa defasada"; exit 1; }
echo "verificar: OK 1.77"

# Correcao de CI (sem versao nova, app 1.77 intacto): a trava roda
# antes do build no GitHub Actions e os PNGs do icone nao sao
# arquivos do repo (viajam em tools/icones-launcher.tar.gz.b64).
# A trava restaura os faltantes no inicio, como o build-ci.sh;
# sem isso checkout limpo reprova "falta icone mdpi".
grep -q "icones-launcher.tar.gz.b64" tools/verificar.sh || { echo "trava sem restaurar icones do pacote b64"; exit 1; }
grep -q "icones-launcher.tar.gz.b64" tools/build-ci.sh || { echo "build-ci sem restaurar icones do pacote b64"; exit 1; }
echo "verificar: OK icones CI"

# 1.78 mesclas de Cores como cartoes de receita (referencia dele):
# nome da receita, pontinhos numerados na ordem, formula com hex e
# pesos, resultado = media ponderada exata da formula; grade 2
# colunas, no maximo 6 receitas, sem voltar a grade antiga de pares
# soltos (1+2) nem a reconstruir a pagina no giro.
CS=app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "Mesclas desta combinação" "$CS"
grep -q "Todas · partes iguais" "$CS"
grep -q "Primeira dobrada" "$CS"
grep -q "Última dobrada" "$CS"
grep -q "Primeira + última" "$CS"
grep -q "static List<Recipe> recipes(int n)" "$CS"
grep -q "static int weightedMix(int\[\] cols,Recipe r)" "$CS"
grep -q "static String recipeFormula(int\[\] cols,Recipe r)" "$CS"
grep -q "Ui.grid(c,out,mx,2)" "$CS"
grep -q "for(MixCard card:st.mixCards)card.set(cols)" "$CS"
! grep -q "Mesclas (até 6)" "$CS" || { echo "grade antiga de mesclas voltou"; exit 1; }
! grep -q "mixSwatches" "$CS" || { echo "mescla antiga sem receita voltou"; exit 1; }
grep -q "cartões de receita" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
grep -q "Cores — feito" PEDIDOS.md
echo "verificar: OK 1.78"

# 1.79 paleta da imagem: espacos de coleta so com cores
# reais detectadas (teto antigo de 8 deixava cor distinta de
# fora) + cartoes de mistura da paleta no mesmo MixCard da roda.
PE=app/src/main/java/com/victor/drawingv/colors/PaletteExtractor.java
grep -q "public static final int MAX_COLORS=20" "$PE"
! grep -q "MAX_COLORS=8" "$PE" || { echo "teto antigo de 8 cores voltou"; exit 1; }
grep -q "static final int MIN_DISTANCE=42" "$PE"
grep -q "static final int FILL_DISTANCE=24" "$PE"
grep -q "pick(sorted,out,MIN_DISTANCE)" "$PE"
grep -q "pick(sorted,out,FILL_DISTANCE)" "$PE"
grep -q "decode(c,uri,256)" "$PE"
grep -q "Misturas da paleta da imagem" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q "static List<Recipe> paletteRecipes(int n)" "$CS"
grep -q "Principais · partes iguais" "$CS"
grep -q "ColorsScreen.paletteRecipes(arr.length)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q "ColorsScreen.MixCard card=new ColorsScreen.MixCard(c,t,r)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
grep -q "até 20 cores coletadas" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
grep -q "Cores — feito (1.88)" PEDIDOS.md
echo "verificar: OK 1.79"

# 1.80 janelas flutuantes na proporcao da referencia dele:
# 88% largura, canto 36dp, opcoes que nao cabem miram 64% da
# altura com rolagem interna da grade; blur SO dentro da
# janela (atras/fora nitido, sem veu/dim); conteudo pequeno
# abraca o que tem.
GP=app/src/main/java/com/victor/drawingv/core/GlassPopup.java
PB=app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
grep -q "POPUP_WIDTH_PCT=88" "$GP"
grep -q "POPUP_RADIUS_DP=36" "$GP"
grep -q "POPUP_OPTIONS_HEIGHT_PCT=64" "$GP"
grep -q "dm.widthPixels\*POPUP_WIDTH_PCT/100" "$GP"
grep -q "screenH\*POPUP_OPTIONS_HEIGHT_PCT/100" "$GP"
grep -q "lp.height=Math.min(contentH,gridCap)" "$GP"
grep -q "grid.setSmoothScrollbarEnabled(true)" "$GP"
grep -q "OVER_SCROLL_IF_CONTENT_SCROLLS" "$GP"
grep -q "wrapCustomIfNeeded" "$GP"
grep -q "a.dimAmount=0f" "$GP"
grep -q "a.flags&=~WindowManager.LayoutParams.FLAG_DIM_BEHIND" "$GP"
! grep -q "flags|=.*FLAG_DIM_BEHIND" "$GP" || { echo "veu/dim atras da janela voltou"; exit 1; }
grep -q "GlassPopup.POPUP_RADIUS_DP" "$PB"
grep -q "App inteiro — feito (1.98)" PEDIDOS.md
echo "verificar: OK 1.80"

# 1.81 CORRECAO TOTAL das janelas (relato dele: na 1.80 nenhuma
# janela de nenhuma pagina mudou). Causa: largura 94%->88% e
# altura igual nas opcoes comuns, e o blur nao mudou - veu
# 60%/80% sobre captura borrada ate virar cor chapada + vidro
# 95% opaco atras do decor escondiam o desfoque. Agora veu leve
# (35%/50%), captura 1/4 e fundo da janela transparente: o
# desfoque aparece dentro de TODA janela, atras/fora nitido.
# REGRA PERMANENTE: atualizacao de janela e TOTAL ou nao e -
# nenhuma janela fora do caminho unico Motion->GlassPopup.
grep -q "BACKDROP_TINT_DARK=0x590E1B20" "$PB" || { echo "veu escuro pesado voltou (esconde o blur)"; exit 1; }
grep -q "BACKDROP_TINT_LIGHT=0x80E8EEF5" "$PB" || { echo "veu claro pesado voltou (esconde o blur)"; exit 1; }
! grep -q "0x990E1B20\|0xCCE8EEF5" "$PB" || { echo "veu antigo da 1.80 voltou"; exit 1; }
! grep -q "SCALE=0.25f" "$PB" || { echo "captura reduzida simulada voltou (1.85)"; exit 1; }
grep -q "PopupBackdrop.veil(t," "$GP" || { echo "veu leve arredondado da janela sumiu (1.85)"; exit 1; }
# Nenhuma janela fora do caminho unico, em pagina nenhuma:
if grep -rn --include='*.java' -E "new (Dialog|PopupWindow|BottomSheetDialog|DatePickerDialog|TimePickerDialog)\\(" app/src/main/java | grep -q .; then echo "janela fora do caminho unico (Dialog/PopupWindow proprio)"; exit 1; fi
if grep -rn --include='*.java' "\\.show()" app/src/main/java | grep -v "core/Motion.java" | grep -v "Toast" | grep -q .; then echo "janela aberta fora do Motion.showDialog/showProgress"; exit 1; fi
if grep -rn "new AlertDialog.Builder" app/src/main/java | grep -v "Motion.showDialog(new AlertDialog.Builder" | grep -v "AlertDialog.Builder b=new AlertDialog.Builder" | grep -q .; then echo "AlertDialog fora do caminho unico"; exit 1; fi
if grep -rn "new ProgressDialog" app/src/main/java | grep -vq .; then :; fi
for f in $(grep -rl "new ProgressDialog" app/src/main/java); do grep -q "Motion.showProgress" "$f" || { echo "progresso fora do caminho unico: $f"; exit 1; }; done
grep -q "atualizacao de" "$GP" && grep -q "TOTAL ou nao e" "$GP" || { echo "regra permanente da janela total sumiu do GlassPopup"; exit 1; }
grep -q "TOTAL ou nao e" ARQUITETURA.md || { echo "regra permanente da janela total sumiu da ARQUITETURA"; exit 1; }
grep -q "TOTAL ou nao e" LEIA-ME-PARA-OUTRA-IA.md || { echo "regra permanente da janela total sumiu do LEIA-ME"; exit 1; }
echo "verificar: OK 1.81"

# 1.82 capa do Perfil ate a linha magenta (fim de "Estudando
# agora", ~62% da tela) com alfa REAL + qualidade hi-res
# TOTAL. Causa da qualidade: capa Perfil/Inicial e imagem
# inferior pediam 1200-1600px pelo carregador de miniaturas,
# cortado p/ 384px no POCO (thumbCap) e servido do cache em
# disco JPEG 82/RGB_565. Agora hi-res em todos os lugares
# onde capa/inferior/foto aparecem, sem veu nem corte seco.
PR=app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
HS=app/src/main/java/com/victor/drawingv/home/HomeScreen.java
IL=app/src/main/java/com/victor/drawingv/core/ImageLoader.java
CF=app/src/main/java/com/victor/drawingv/home/CoverFadeView.java
grep -q "COVER_END_SCREEN_FRACTION=0.62f" "$PR" || { echo "capa do Perfil sem o limite de 62% da linha magenta"; exit 1; }
grep -q "COVER_FADE_START=0.48f" "$PR" || { echo "capa do Perfil sem esmaecimento gradativo ate o limite"; exit 1; }
grep -q "new CoverFadeView(c)" "$PR" || { echo "capa do Perfil fora da vista de alfa real"; exit 1; }
grep -q "cover.setFadeStart(COVER_FADE_START)" "$PR" || { echo "capa do Perfil sem fade configurado"; exit 1; }
grep -q "studyAnchorTile.addOnLayoutChangeListener" "$PR" || { echo "limite da capa nao mede o fim real de Tempo de estudo (1.84)"; exit 1; }
grep -q "stack.addView(col" "$PR" || { echo "conteudo do Perfil nao esta na frente da capa"; exit 1; }
grep -q "return Ui.scroll(c,stack)" "$PR" || { echo "capa do Perfil fora da rolagem (fixa atras)"; exit 1; }
! grep -q "GradientDrawable" "$PR" || { echo "veu de cor sobre a capa do Perfil voltou"; exit 1; }
! grep -q "ImageLoader.into" "$PR" || { echo "capa do Perfil voltou p/ miniatura"; exit 1; }
grep -q "public void setFadeStart(float f)" "$CF" || { echo "CoverFadeView sem fadeStart configuravel"; exit 1; }
grep -q "h\*fadeStart" "$CF" || { echo "mascara da capa nao usa fadeStart"; exit 1; }
grep -q "PorterDuff.Mode.DST_IN" "$CF" || { echo "alfa real DST_IN da capa sumiu"; exit 1; }
grep -q "public static final int DISPLAY_MAX=2560" "$IL" || { echo "DISPLAY_MAX hi-res sumiu/mudou"; exit 1; }
grep -q "public static final int PROFILE_MAX=768" "$IL" || { echo "PROFILE_MAX hi-res sumiu/mudou"; exit 1; }
grep -q "Math.min(20\*1024\*1024,CACHE.maxSize()\*2/3)" "$IL" || { echo "hi-res de exibicao fora do cache (pisca/redecodifica)"; exit 1; }
# TOTAL: cada lugar onde capa/inferior/foto aparece, hi-res.
for f in "$PR" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java app/src/main/java/com/victor/drawingv/themes/LowerGradientSettings.java; do # 1.95: capa/inferior da inicial na composta, nao em camada
 grep -q "ImageLoader.DISPLAY_MAX" "$f" || { echo "imagem grande fora do hi-res TOTAL: $f"; exit 1; }
 grep -q "loadDisplayFor" "$f" || { echo "imagem grande sem loadDisplayFor (hi-res de exibicao 1.94): $f"; exit 1; }
done
for f in "$PR" "$HS" app/src/main/java/com/victor/drawingv/themes/ProfilePhotoSettings.java; do
 grep -q "ImageLoader.PROFILE_MAX" "$f" || { echo "foto de perfil fora do hi-res TOTAL: $f"; exit 1; }
done
# (amostra de 256px p/ cor das ondas nao e exibicao: fica)
! grep -q 'loadAsync(st.s("cover",""),1600' "$HS" || { echo "capa da Inicial voltou p/ miniatura"; exit 1; }
! grep -q "loadAsync(lower," "$HS" || { echo "imagem inferior voltou p/ miniatura"; exit 1; }
! grep -q 'loadAsync(st.s("profile"' "$HS" || { echo "foto da Inicial voltou p/ miniatura"; exit 1; }
! grep -q "ImageLoader.load(cur,1200" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java || { echo "previa da inferior voltou p/ miniatura"; exit 1; }
! grep -q "ImageLoader.load(path,1200" app/src/main/java/com/victor/drawingv/themes/LowerGradientSettings.java || { echo "previa do gradiente voltou p/ miniatura"; exit 1; }
! grep -q 'ImageLoader.load(st.s("profile",""),500' app/src/main/java/com/victor/drawingv/themes/ProfilePhotoSettings.java || { echo "previa da foto voltou p/ miniatura"; exit 1; }
grep -q "Pedido executado na 1.82" PEDIDOS.md || { echo "PEDIDOS sem historico Perfil 1.82"; exit 1; }
grep -q "Inicio — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem Inicio feito 1.82 (TOTAL)"; exit 1; }
echo "verificar: OK 1.82"

# 1.83 identidades claro/escuro das imagens dele, TOTAL:
# claro branco/rosa e azul pastel textos PRETOS, escuro roxo
# profundo textos BRANCOS; imagens embutidas sao o fundo
# predominante sem foto propria; foto propria predomina e
# manda no grading; grading geral da imagem de fundo.
TI=app/src/main/java/com/victor/drawingv/core/ThemeIdentity.java
test -f "$TI" || { echo "ThemeIdentity sumiu"; exit 1; }
test -s app/src/main/assets/fundo-claro.jpg.b64 || { echo "fundo claro embutido sumiu"; exit 1; }
test -s app/src/main/assets/fundo-escuro.jpg.b64 || { echo "fundo escuro embutido sumiu"; exit 1; }
grep -q "TEXT_LIGHT=0xFF000000" "$TI" || { echo "texto claro deixou de ser preto"; exit 1; }
grep -q "TEXT_DARK=0xFFFFFFFF" "$TI" || { echo "texto escuro deixou de ser branco"; exit 1; }
grep -q "BG_LIGHT=0xFFE8EEF5" "$TI" || { echo "base clara azul palido sumiu"; exit 1; }
grep -q "BG_DARK=0xFF0E1B20" "$TI" || { echo "base escura teal sumiu"; exit 1; }
grep -q "PALETTE_LIGHT" "$TI" && grep -q "PALETTE_DARK" "$TI" || { echo "paletas da identidade sumiram"; exit 1; }
grep -q "ThemeIdentity.loadPrepared" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "fundo do tema nao entra sem foto propria"; exit 1; } # 1.98 preparado
# 1.90: nitidez do tema/foto vive no Depth (depth=0 exato; >0 teto leve)
grep -q 'identity?100:t.bgSharpness' app/src/main/java/com/victor/drawingv/core/Depth.java || { echo "fundo do tema perdeu a nitidez/foto propria perdeu o desfoque"; exit 1; }
grep -q "if(path.isEmpty())return ThemeIdentity.palette(dark);" app/src/main/java/com/victor/drawingv/core/ButtonColors.java || { echo "grading sem foto propria fora da identidade"; exit 1; }
! grep -q 'if(path.isEmpty())path=st.s("cover","");' app/src/main/java/com/victor/drawingv/core/ButtonColors.java || { echo "grading voltou p/ capa sem foto propria"; exit 1; }
# TOTAL: nenhuma cor da identidade antiga (azul gelo/prata) no app
if grep -rn --include='*.java' -E "0xFF2F7FC4|0xFF7FB6DE|0xFFF2F7FC|0xFF050607|0xFFD6DADE|0xCC17191C|0xB317191C|azul gelo|preto/prata|preto/cinza" app/src/main/java | grep -q .; then echo "cor da identidade antiga voltou (tema nao foi TOTAL)"; exit 1; fi
grep -q "Claro (azul pálido)" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "rotulo claro azul palido sumiu"; exit 1; }
grep -q "Escuro (teal escuro)" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "rotulo escuro teal sumiu"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.83"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito (TOTAL)"; exit 1; }
echo "verificar: OK 1.83"

# 1.84 Estudando agora em Pranchetas ACIMA das miniaturas
# (print dele, sem molduras/tiles: so nome + cor da prioridade
# vermelho alta/amarelo media/verde baixa), ate 6, setas,
# contadores, ordenar por prioridade, toque edita/exclui.
# Remocao TOTAL do Perfil/ESTUDO e das Estatisticas; mesma
# chave studying (migracao/backup sem perda, >6 preservados).
SN=app/src/main/java/com/victor/drawingv/board/StudyingNow.java
BS=app/src/main/java/com/victor/drawingv/board/BoardScreen.java
PR=app/src/main/java/com/victor/drawingv/profile/ProfileScreen.java
SS2=app/src/main/java/com/victor/drawingv/profile/StudyStatsScreen.java
test -f "$SN" || { echo "StudyingNow sumiu"; exit 1; }
grep -q "col.addView(StudyingNow.build(h))" "$BS" || { echo "Estudando agora fora de Pranchetas"; exit 1; }
awk '/StudyingNow.build/{a=NR} /Ui.grid\(c,col,tiles/{b=NR} END{exit !(a&&b&&a<b)}' "$BS" || { echo "Estudando agora nao esta ACIMA das miniaturas"; exit 1; }
grep -q "MAX_STUDIES=6" "$SN" || { echo "limite de 6 estudos sumiu"; exit 1; }
grep -q "COLOR_ALTA=0xFFE53935" "$SN" || { echo "vermelho da prioridade alta sumiu"; exit 1; }
grep -q "COLOR_MEDIA_DARK=0xFFFFC400" "$SN" || { echo "amarelo da prioridade media sumiu"; exit 1; }
grep -q "COLOR_BAIXA_DARK=0xFF35D07F" "$SN" || { echo "verde da prioridade baixa sumiu"; exit 1; }
grep -q '"↑"' "$SN" && grep -q '"↓"' "$SN" || { echo "setas de reordenar sumiram"; exit 1; }
grep -q "Ordenar por prioridade" "$SN" || { echo "ordenar por prioridade sumiu"; exit 1; }
grep -q "＋ Adicionar" "$SN" || { echo "Adicionar sumiu"; exit 1; }
grep -q "Excluir estudo?" "$SN" || { echo "excluir estudo sumiu"; exit 1; }
grep -q 'st.list("studying")' "$SN" || { echo "chave studying mudou (migracao/backup quebram)"; exit 1; }
grep -q 'root.put("studying"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "backup novo sem studying"; exit 1; }
grep -q '"studying","palette"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "backup antigo sem restaurar studying"; exit 1; }
# sem moldura/tile/fundo atras do estudo ou dos botoes dele
if grep -q -E "GradientDrawable|setBackgroundResource|menuTile|Ui\.glass|Ui\.pill" "$SN"; then echo "tile/moldura voltou no Estudando agora"; exit 1; fi
# remocao TOTAL do lugar antigo, sem residuo
if grep -q -E '"Estudando agora"|studying\(h\)|studyForm|list\("studying"\)' "$PR"; then echo "Estudando agora voltou ao Perfil"; exit 1; fi
if grep -q -E '"Estudando agora"|list\("studying"\)' "$SS2"; then echo "Estudando agora voltou as Estatisticas"; exit 1; fi
grep -q "Acima das miniaturas fica Estudando agora" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "Ajuda de Pranchetas sem Estudando agora"; exit 1; }
grep -q "Pranchetas — feito (1.84)" PEDIDOS.md || { echo "PEDIDOS sem Pranchetas feito 1.84"; exit 1; }
grep -q "Perfil — feito (1.84)" PEDIDOS.md || { echo "PEDIDOS sem Perfil feito 1.84 (remocao TOTAL)"; exit 1; }
echo "verificar: OK 1.84"

# 1.85 desfoque REAL nas janelas flutuantes, TOTAL (print dele:
# fundo dentro nao batia com o de fora; era SIMULADO - captura
# 1/4 esmagada opaca, e o blur do sistema nunca aparecia sem
# tema translucido). Caminho principal: blur do sistema so
# dentro da janela; captura so reserva alinhada sem ele.
GP=app/src/main/java/com/victor/drawingv/core/GlassPopup.java
PB=app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
G31=app/src/main/java/com/victor/drawingv/core/GlassPopup31.java
grep -q "setBackgroundBlurRadius" "$G31" || { echo "blur real do sistema sumiu"; exit 1; }
grep -q "isCrossWindowBlurEnabled" "$G31" || { echo "checagem de suporte ao blur sumiu"; exit 1; }
grep -q "a.flags&=~WindowManager.LayoutParams.FLAG_BLUR_BEHIND" "$G31" || { echo "limpeza do FLAG_BLUR_BEHIND sumiu"; exit 1; }
if grep -rn --include='*.java' -E "flags\|=.*FLAG_BLUR_BEHIND|\.blurBehindRadius|setBlurBehindRadius\(" app/src/main/java | grep -q .; then echo "blur da tela inteira (fora incluido) voltou"; exit 1; fi
grep -q "windowIsTranslucent" app/src/main/res/values/styles.xml || { echo "janela translucida sumiu (blur real nao aparece)"; exit 1; }
grep -q "windowIsFloating" app/src/main/res/values/styles.xml || { echo "janela flutuante sumiu"; exit 1; }
grep -q 'android:theme="@style/Theme.DrawingV"' app/src/main/AndroidManifest.xml || { echo "tema com dialogo translucido fora do manifesto"; exit 1; }
grep -q "a.format=PixelFormat.TRANSLUCENT" "$GP" || { echo "formato translucido da janela sumiu"; exit 1; }
grep -q "GlassPopup31.apply(w,blurRadiusPx)" "$GP" || { echo "blur real nao liga no caminho unico"; exit 1; }
grep -q "POPUP_BLUR_RADIUS\*blur/70f" "$GP" || { echo "regulador deixou de mandar no raio (0/70/100)"; exit 1; }
grep -q "systemBlur||blur<=0" "$GP" || { echo "0%/blur real deixou de ser veu sobre fundo de verdade"; exit 1; }
grep -q "paintBackdrop(d,t,systemBlur,blur,dens)" "$GP" || { echo "decisao real/reserva sumiu do GlassPopup"; exit 1; }
# reserva alinhada, nunca caminho principal nem mancha generica
grep -q "applyFallback" "$PB" || { echo "reserva alinhada sumiu"; exit 1; }
grep -q "FALLBACK_SCALE=0.5f" "$PB" || { echo "reserva voltou a esmagar as formas"; exit 1; }
! grep -q "createScaledBitmap" "$PB" || { echo "esmagamento da captura simulada voltou"; exit 1; }
grep -q "rx=Math.max(0,left-radiusPx)" "$PB" || { echo "reserva sem margem de continuidade da borda"; exit 1; }
grep -q 'key="fb"+left' "$PB" || { echo "reserva sem chave de posicao (desalinhada)"; exit 1; }
grep -q "decor.getLocationOnScreen" "$PB" || { echo "reserva sem posicao real da janela"; exit 1; }
# nenhuma janela fora do caminho unico (TOTAL, todas as paginas)
if grep -rn --include='*.java' -E "new (Dialog|PopupWindow|BottomSheetDialog|DatePickerDialog|TimePickerDialog)\\(|PopupMenu|Snackbar" app/src/main/java | grep -q .; then echo "janela fora do caminho unico voltou (1.85)"; exit 1; fi
if grep -rn --include='*.java' "\\.show()" app/src/main/java | grep -v "core/Motion.java" | grep -v "Toast" | grep -q .; then echo "janela aberta fora do Motion (1.85)"; exit 1; fi
grep -q "era SIMULADO" README.md || { echo "README sem admitir o simulado (1.85)"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito 1.86"; exit 1; }
echo "verificar: OK 1.85"

# 1.86 esporas pontudas nos cantos das janelas, TOTAL (print
# dele: blur real funcionando, pontas quadradas claras fora
# dos 4 cantos). Causa: a regiao do blur do sistema imita o
# OUTLINE do fundo da janela e o Drawable.getOutline padrao
# e o retangulo QUADRADO; VeilDrawable/StretchDrawable
# desenhavam arredondado sem declarar outline. Agora toda
# camada (blur/veu/reserva/vidro/sombra/conteudo/rolagem)
# recortada pelo mesmo canto 36dp; camada quadrada fora do
# outline reprova. Sem prejudicar desfoque real, regulador,
# rolagem, funcoes/ferramentas, fluidez, dados/backup.
GP=app/src/main/java/com/victor/drawingv/core/GlassPopup.java
PB=app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java
[ "$(grep -c 'public void getOutline(Outline outline)' "$PB")" = "2" ] || { echo "veu/reserva sem getOutline arredondado (esporas nos cantos)"; exit 1; }
[ "$(grep -c 'outline.setRoundRect(b.left,b.top,b.right,b.bottom,radius)' "$PB")" = "2" ] || { echo "outline do fundo da janela nao e o canto arredondado"; exit 1; }
! grep -q "outline.setRect" "$PB" "$GP" || { echo "outline quadrado de janela voltou (esporas)"; exit 1; }
[ "$(grep -c 'canvas.clipPath(clip)' "$PB")" = "2" ] || { echo "desenho do veu/reserva sem recorte no canto"; exit 1; }
grep -q "StretchDrawable(Bitmap b,float radiusPx,int edge)" "$PB" || { echo "reserva sem raio do canto"; exit 1; }
grep -q "new StretchDrawable(out," "$PB" || { echo "reserva criada sem raio (1.86)"; exit 1; }
grep -q "decor.setClipToOutline(true)" "$GP" || { echo "conteudo/rolagem sem recorte do decor"; exit 1; }
grep -q "decor.invalidateOutline()" "$GP" || { echo "outline do decor sem invalidar (sombra/recorte)"; exit 1; }
grep -q "setClipChildren(true)" "$GP" || { echo "filhos da janela sem recorte"; exit 1; }
grep -q "o.setRoundRect(0,0,v.getWidth(),v.getHeight(),radiusPx)" "$GP" || { echo "outline arredondado do decor sumiu"; exit 1; }
grep -q "g.setCornerRadius(radius)" "$GP" || { echo "vidro reserva sem canto arredondado"; exit 1; }
# nenhum Drawable proprio fora do PopupBackdrop (fundo de
# janela novo sem outline arredondado nao entra escondido)
if grep -rn --include='*.java' "extends Drawable" app/src/main/java | grep -v "core/PopupBackdrop.java" | grep -q .; then echo "Drawable fora do caminho unico das janelas (sem outline conferido)"; exit 1; fi
# fundo de janela so no caminho unico
if grep -rn --include='*.java' "setBackgroundDrawable" app/src/main/java | grep -v "core/GlassPopup.java" | grep -v "core/PopupBackdrop.java" | grep -q .; then echo "fundo de janela fora do caminho unico"; exit 1; fi
# nenhuma janela fora do caminho unico (TOTAL, todas as paginas)
if grep -rn --include='*.java' -E "new (Dialog|PopupWindow|BottomSheetDialog|DatePickerDialog|TimePickerDialog)\(|PopupMenu|Snackbar" app/src/main/java | grep -q .; then echo "janela fora do caminho unico voltou (1.86)"; exit 1; fi
if grep -rn --include='*.java' "\.show()" app/src/main/java | grep -v "core/Motion.java" | grep -v "Toast" | grep -q .; then echo "janela aberta fora do Motion (1.86)"; exit 1; fi
grep -q "esporas pontudas" README.md || { echo "README sem a correcao das esporas (1.86)"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito 1.86"; exit 1; }
echo "verificar: OK 1.86"

# 1.87 paleta da imagem: mais 6 espacos, de 14 p/ ate 20 cores
# unicas (print dele com a grade de 14 cheia). Teto novo na
# coleta, criterio/ordem os mesmos (frequencia, 42 principal,
# 24 preenchimento so com balde real distinto): primeiras
# cores estaveis, imagem pobre devolve menos, sem duplicar/
# quase igual p/ encher. Consumidores (mistura, salvar,
# paletas, temas, backup) aceitam 20 sem mudar formato.
PE=app/src/main/java/com/victor/drawingv/colors/PaletteExtractor.java
CS=app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
grep -q "public static final int MAX_COLORS=20" "$PE" || { echo "teto de 20 cores da paleta sumiu"; exit 1; }
! grep -q "MAX_COLORS=14" "$PE" || { echo "teto antigo de 14 cores voltou"; exit 1; }
! grep -q "MAX_COLORS=8" "$PE" || { echo "teto antigo de 8 cores voltou"; exit 1; }
grep -q "static final int MIN_DISTANCE=42" "$PE" || { echo "distancia principal 42 mudou (primeiras cores instaveis)"; exit 1; }
grep -q "static final int FILL_DISTANCE=24" "$PE" || { echo "distancia de preenchimento 24 mudou (quase igual p/ encher)"; exit 1; }
grep -q "pick(sorted,out,MIN_DISTANCE)" "$PE" || { echo "escolha principal da paleta sumiu"; exit 1; }
grep -q "pick(sorted,out,FILL_DISTANCE)" "$PE" || { echo "preenchimento distinto da paleta sumiu"; exit 1; }
grep -q "if(out.size()<MAX_COLORS)pick(sorted,out,FILL_DISTANCE)" "$PE" || { echo "preenchimento sem respeitar o teto de 20"; exit 1; }
grep -q "if(out.size()>=MAX_COLORS)break" "$PE" || { echo "pick sem teto de 20 cores"; exit 1; }
# unicidade: pick so entra longe de TODAS as escolhidas e o
# minimo monocromatico nunca repete cor ja presente
grep -q "for(int o:out)if(distance(col,o)<minDist){far=false;break;}" "$PE" || { echo "unicidade/distancia do pick sumiu (duplicada/quase igual)"; exit 1; }
grep -q "if(!out.contains(col))out.add(col)" "$PE" || { echo "minimo monocromatico sem checar duplicada"; exit 1; }
grep -q "decode(c,uri,256)" "$PE" || { echo "decode da coleta mudou (primeiras cores instaveis)"; exit 1; }
# grade/toque/mistura/salvar com a lista inteira (20)
grep -q "Ui.grid(c,col,sw,4)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java || { echo "grade 4 colunas da paleta sumiu"; exit 1; }
grep -q "cm.setPrimaryClip(ClipData.newPlainText(\"cor\",hx))" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java || { echo "toque copia hex da paleta sumiu"; exit 1; }
grep -q "Color.colorToHSV(color,hsv)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java || { echo "toque usa na roda sumiu"; exit 1; }
grep -q "ColorsScreen.paletteRecipes(arr.length)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java || { echo "cartoes de mistura fora da lista inteira"; exit 1; }
grep -q "PaletteSaver.save(h,hexes)" app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java || { echo "salvar em Paletas do usuario sumiu"; exit 1; }
grep -q "int rows=(hexes.size()+cols-1)/cols" app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java || { echo "cartao salvo sem linhas pela contagem (20 nao cabe)"; exit 1; }
# tetos dos consumidores >= 20 (paletas salvas/temas/material)
grep -q "MAX_PALETTES=100,MAX_COLORS=24" app/src/main/java/com/victor/drawingv/colors/PalettesScreen.java || { echo "teto de paletas salvas abaixo de 20"; exit 1; }
grep -q "MAX_MATERIALS=100,MAX_COLORS=24" app/src/main/java/com/victor/drawingv/colors/MaterialScreen.java || { echo "teto de material abaixo de 20"; exit 1; }
# backup novo guarda e antigo restaura a chave palette inteira
grep -q 'root.put("palette",new JSONArray(st.list("palette")))' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "backup novo sem guardar a paleta"; exit 1; }
grep -q '"studying","palette"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "backup antigo sem restaurar a paleta"; exit 1; }
grep -q "até 20 cores coletadas" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "Ajuda sem as 20 cores"; exit 1; }
grep -q "Cores — feito (1.88)" PEDIDOS.md || { echo "PEDIDOS sem Cores feito 1.88"; exit 1; }
grep -q "ate 20 cores unicas" PEDIDOS.md || { echo "PEDIDOS sem o pedido das 20 cores"; exit 1; }
echo "verificar: OK 1.87"

# 1.88 lote aprovado 2026-12-27: (A) mesclas da roda 8 opcoes
# nas harmonias de 3/4 cores e 7 proporcoes na Complementar;
# (B) ate 20 cartoes de mistura da paleta coletada; (C) pagina
# nova e independente p/ coleta a partir de foto; (D) salvar
# paleta exatamente como estava; (E) segurar imagem -> gerar
# paleta, TOTAL onde o gesto aparece, sem remover opcao.
CS=app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java
IPS=app/src/main/java/com/victor/drawingv/colors/ImagePaletteScreen.java
PE=app/src/main/java/com/victor/drawingv/colors/PaletteExtractor.java
IA=app/src/main/java/com/victor/drawingv/core/ImageActions.java
MA=app/src/main/java/com/victor/drawingv/MainActivity.java
# A) 8/7 com as receitas novas nomeadas e pesos exatos
grep -q '"Segunda dobrada",all,new int\[\]{1,2,1}' "$CS" || { echo "A: Segunda dobrada 3 cores sumiu"; exit 1; }
grep -q '"Extremas dobradas",all,new int\[\]{2,1,2}' "$CS" || { echo "A: Extremas dobradas sumiu"; exit 1; }
grep -q '"Meio dobrado",all,new int\[\]{1,2,2,1}' "$CS" || { echo "A: Meio dobrado sumiu"; exit 1; }
grep -q '"Par 2 + 3",new int\[\]{1,2}' "$CS" || { echo "A: Par 2+3 sumiu"; exit 1; }
for prop in 'Partes iguais · 1:1' 'Primeira dobrada · 2:1' 'Segunda dobrada · 1:2' 'Primeira triplicada · 3:1' 'Segunda triplicada · 1:3' 'Primeira reforçada · 3:2' 'Segunda reforçada · 2:3'; do
 grep -q "$prop" "$CS" || { echo "A: Complementar sem $prop"; exit 1; }
done
# conta verdadeira/formula/pontinhos/grade 2 colunas/giro mesmo quadro
grep -q "static int weightedMix(int\[\] cols,Recipe r)" "$CS" || { echo "A: media ponderada sumiu"; exit 1; }
grep -q "recipeFormula(cols,recipe)" "$CS" || { echo "A: formula do cartao sumiu"; exit 1; }
grep -q "for(MixCard card:st.mixCards)card.set(cols)" "$CS" || { echo "A: cartao nao atualiza no giro"; exit 1; }
grep -q "Ui.grid(c,out,mx,2)" "$CS" || { echo "A: grade 2 colunas das mesclas sumiu"; exit 1; }
# B) ate 20 misturas da paleta, sem duplicar, menor gera menos
grep -q "MAX_PALETTE_MIXES=20" "$CS" || { echo "B: teto 20 misturas sumiu"; exit 1; }
grep -q "while(out.size()>MAX_PALETTE_MIXES)out.remove(out.size()-1)" "$CS" || { echo "B: corte p/ 20 sumiu"; exit 1; }
grep -q "static void addRecipe(List<Recipe> out,Recipe r)" "$CS" || { echo "B: anti-duplicada sumiu"; exit 1; }
grep -q "Arrays.equals(o.idx,r.idx)" "$CS" || { echo "B: anti-duplicada sem idx"; exit 1; }
grep -q "Principais · partes iguais" "$CS" || { echo "B: principais iguais sumiu"; exit 1; }
grep -q "Par do meio" "$CS" || { echo "B: par do meio sumiu"; exit 1; }
grep -q "public static final int MAX_COLORS=20" "$PE" || { echo "B: coleta ate 20 cores sumiu"; exit 1; }
# C) pagina nova independente, entrada de Cores, Cores sem paleta
test -f "$IPS" || { echo "C: pagina nova da paleta sumiu"; exit 1; }
grep -q "ImagePaletteScreen.open(h)" "$CS" || { echo "C: entrada de Cores p/ pagina nova sumiu"; exit 1; }
! grep -q "renderPalette" "$CS" || { echo "C: paleta voltou espremida em Cores"; exit 1; }
! grep -q '"Paleta da imagem"' "$CS" || { echo "C: secao da paleta voltou p/ Cores"; exit 1; }
grep -q "h.show(build(h),TITLE,()->build(h))" "$IPS" || { echo "C: pagina nova fora da pilha/fabrica"; exit 1; }
grep -q "pickImage(35)" "$IPS" || { echo "C: escolher foto na pagina nova sumiu"; exit 1; }
grep -q "FIT_CENTER" "$IPS" || { echo "C: foto inteira p/ analisar sumiu"; exit 1; }
grep -q "Ui.grid(c,col,mx,2)" "$IPS" || { echo "C: grade 2 colunas das misturas sumiu"; exit 1; }
grep -q "ImagePaletteScreen.TITLE" "$MA" || { echo "C: retorno do seletor fora da pagina nova"; exit 1; }
! grep -q 'go("Cores")' "$MA" || { echo "C: seletor voltou p/ pagina Cores"; exit 1; }
# D) salvar exatamente como estava (PaletteSaver intacto) e backup
grep -q "PaletteSaver.save(h,hexes)" "$IPS" || { echo "D: salvar em Paletas do usuario sumiu"; exit 1; }
grep -q "public static String save(Host h,List<String> hexes)" app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java || { echo "D: PaletteSaver mudou"; exit 1; }
grep -q "renderCard(imagePath,hexes,h.theme())" app/src/main/java/com/victor/drawingv/colors/PaletteSaver.java || { echo "D: imagem gerada da paleta mudou"; exit 1; }
grep -q 'root.put("palette",new JSONArray(st.list("palette")))' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "D: backup novo sem paleta"; exit 1; }
grep -q '"studying","palette"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "D: backup antigo sem restaurar paleta"; exit 1; }
# E) segurar imagem -> gerar paleta TOTAL, sem remover opcoes
grep -q '"Gerar paleta da imagem"' "$IA" || { echo "E: opcao gerar paleta sumiu do menu unico"; exit 1; }
grep -q "h.openImagePalette(path)" "$IA" || { echo "E: menu unico nao gera paleta"; exit 1; }
for opt in Notas Renomear Girar 'Deletar para a lixeira' 'Deletar definitivamente' 'Adicionar à prancheta' 'Enviar para a galeria do aparelho' Compartilhar 'Editar em outro app'; do
 grep -q "$opt" "$IA" || { echo "E: opcao existente removida: $opt"; exit 1; }
done
grep -q "void openImagePalette(String path)" app/src/main/java/com/victor/drawingv/core/Host.java || { echo "E: Host sem openImagePalette"; exit 1; }
grep -q "PaletteExtractor.extractFile(path)" "$MA" || { echo "E: coleta do arquivo da pasta sumiu"; exit 1; }
grep -q "public static List<Integer> extractFile(String path)" "$PE" || { echo "E: extractFile sumiu"; exit 1; }
grep -q '"Gerar paleta da imagem"' app/src/main/java/com/victor/drawingv/board/BoardScreen.java || { echo "E: segurar na prancheta sem gerar paleta"; exit 1; }
grep -q "ImageActions.attach(h,iv,imgs.get(idx)" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java || { echo "E: segurar na pasta fora do menu unico"; exit 1; }
grep -q "ImageActions.show(host,imgs.get(idx)" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java || { echo "E: segurar no visualizador fora do menu unico"; exit 1; }
grep -q "8 mesclas" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "Ajuda sem mesclas 8/7"; exit 1; }
grep -q "até 20 cartões de mistura" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "Ajuda sem ate 20 misturas"; exit 1; }
grep -q "Cores — feito (1.88)" PEDIDOS.md || { echo "PEDIDOS sem Cores feito 1.88"; exit 1; }
echo "verificar: OK 1.88"

# 1.89 lote profissional enxuto (aprovado 2026-12-27 22:01;
# excluidos: outro aparelho, acessibilidade, loja).
# 1) Backup ponta a ponta: entrada unica, lixeira, marcas,
# tempos, adblock, pdfpage, nota por caminho, reimport sem
# duplicar, antigo pelo nome-base.
BU=app/src/main/java/com/victor/drawingv/backup/BackupUtil.java
grep -q 'root.put("mediaEntries",mediaEntries)' "$BU" || { echo "1.89 backup sem mediaEntries (nome-base duplicado derruba exportacao)"; exit 1; }
grep -q "saveByOriginalPath" "$BU" || { echo "1.89 backup sem importar pelo caminho original"; exit 1; }
grep -q 'root.put("folderKeep",folderKeep)' "$BU" || { echo "1.89 backup sem folderKeep"; exit 1; }
grep -q 'root.put("boardKeep",boardKeep)' "$BU" || { echo "1.89 backup sem boardKeep"; exit 1; }
grep -q 'root.put("adblock",adblock)' "$BU" || { echo "1.89 backup sem adblock por site"; exit 1; }
grep -q 'root.put("pdfPages",pdfPages)' "$BU" || { echo "1.89 backup sem pagina do PDF"; exit 1; }
grep -q 'm.put("times",times)' "$BU" || { echo "1.89 backup sem tempo de estudo da prancheta"; exit 1; }
grep -q 'm.put("orient"' "$BU" || { echo "1.89 backup sem orientacao da prancheta"; exit 1; }
grep -q 'st.list("trash",trashM)' "$BU" || { echo "1.89 lixeira nao volta na importacao"; exit 1; }
grep -q "imp\"+sha256(key,data)" "$BU" || { echo "1.89 reimport duplicando imagem (nome nao deterministico)"; exit 1; }
! grep -q "imp\"+System.nanoTime()" "$BU" || { echo "1.89 nome aleatorio de midia importada voltou"; exit 1; }
grep -q "notes.put(e.getKey().substring(5),e.getValue())" "$BU" || { echo "1.89 nota voltou a colidir por nome-base"; exit 1; }
grep -q "K_FITTED" "$BU" || { echo "1.89 backup sem flag do gradiente"; exit 1; }
# 2) Biblioteca grande: virtualizacao, miniatura por celula,
# proporcao em cache persistido/pre-aquecida, dedupe O(n),
# visualizador hi-res so atual+vizinha fora da UI.
FS=app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java
grep -q "VIRTUAL_MIN=60" "$FS" || { echo "1.89 grade virtual sumiu"; exit 1; }
grep -q "new VirtualGrid" "$FS" || { echo "1.89 VirtualGrid fora da pasta aberta"; exit 1; }
grep -q "thumbWantedFor" "$FS" || { echo "1.89 miniatura sem tamanho da celula"; exit 1; }
! grep -q "ImageLoader.into(iv,imgs.get(i),320)" "$FS" || { echo "1.89 miniatura fixa 320 voltou"; exit 1; }
grep -q "RATIO_CAP=4096" "$FS" || { echo "1.89 teto de proporcoes voltou a 512"; exit 1; }
grep -q "ratio-cache.txt" "$FS" || { echo "1.89 cache persistido de proporcoes sumiu"; exit 1; }
grep -q "prewarmRatios" "$FS" || { echo "1.89 pre-aquecimento de proporcoes sumiu"; exit 1; }
grep -q 'path+"@"+f.lastModified()' "$FS" || { echo "1.89 proporcao sem invalidar ao girar/editar"; exit 1; }
grep -q "seen.add(p)" app/src/main/java/com/victor/drawingv/core/PhantomItems.java || { echo "1.89 dedupe O(n^2) voltou"; exit 1; }
grep -q "Ui.load(path,1600)" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java || { echo "1.89 visualizador sem hi-res"; exit 1; }
grep -q "canPrefetch" app/src/main/java/com/victor/drawingv/folders/ViewerScreen.java || { echo "1.89 visualizador sem pre-carga sensata"; exit 1; }
grep -q "MAX_POOL=64" app/src/main/java/com/victor/drawingv/core/VirtualGrid.java || { echo "1.89 reciclagem da grade sumiu"; exit 1; }
grep -q "DISK_CAP_BYTES" app/src/main/java/com/victor/drawingv/core/ImageLoader.java || { echo "1.89 cache em disco de miniatura sumiu"; exit 1; }
# 3) Erro em linguagem simples, sem notificacao/fundo/envio.
CR=app/src/main/java/com/victor/drawingv/core/CrashReport.java
grep -q "O que aconteceu, em palavras simples" "$CR" || { echo "1.89 falha sem linguagem simples"; exit 1; }
grep -q "plainReason" "$CR" || { echo "1.89 falha sem motivo simples"; exit 1; }
grep -q "summary(h.activity())" "$CR" || { echo "1.89 proxima abertura sem resumo simples"; exit 1; }
grep -q "Nada é enviado" "$CR" || { echo "1.89 falha sem aviso de nao enviar sozinho"; exit 1; }
if grep -qi "NotificationManager\|startService\|WorkManager" "$CR"; then echo "1.89 falha com notificacao/fundo voltou"; exit 1; fi
# 4) Ajuda por pagina + Sobre com versao/mudancas.
ES=app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java
for pg in "Início" "Janelas flutuantes" "Pastas" "Pasta aberta" "Selecionar imagens" "Visualizador de imagem" "Pranchetas" "Prancheta aberta" "Sites salvos" "Site aberto" "Cores" "Paleta da imagem" "Livros" "Aulas" "Inspiração" "Temas" "Backup" "Perfil" "Estatísticas de estudo" "Se o app fechar sozinho" "Sobre e mudanças" "Offline"; do
 grep -q "{\"$pg\"" "$ES" || { echo "1.89 Ajuda sem pagina $pg"; exit 1; }
done
grep -q "public static View about(Host h)" "$ES" || { echo "1.89 pagina Sobre sumiu"; exit 1; }
grep -q "O que mudou, versão por versão" "$ES" || { echo "1.89 Sobre sem registro de mudancas"; exit 1; }
grep -q 'case "Sobre":return ExtraScreens.about(this)' app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.89 rota Sobre sumiu"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito 1.90"; exit 1; }
grep -q "Backup — feito (1.89)" PEDIDOS.md || { echo "PEDIDOS sem Backup feito 1.89"; exit 1; }
echo "verificar: OK 1.89"

# 1.90 profundidade de campo TOTAL (aprovado 2026-12-28 21:37):
# tres planos de foto onde ha fundo/card/janela, regulador em
# Temas, 0 = visual anterior exato, sem quebrar raiz/usabilidade.
DP=app/src/main/java/com/victor/drawingv/core/Depth.java
test -f "$DP" || { echo "1.90 falta core/Depth"; exit 1; }
grep -q 'KEY="depth"' "$DP" || { echo "1.90 chave depth sumiu"; exit 1; }
grep -q "DEFAULT=55" "$DP" || { echo "1.90 padrao moderado 55 sumiu"; exit 1; }
grep -q "public static int clamp" "$DP" || { echo "1.90 clamp sumiu"; exit 1; }
# Fundo distante pre-calculado uma vez por troca, vinheta, sem
# RenderEffect por quadro; 0 delega ao caminho anterior exato.
grep -q "RadialGradient" "$DP" || { echo "1.90 vinheta sumiu"; exit 1; }
grep -q "PopupBackdrop.boxBlur" "$DP" || { echo "1.90 fundo pre-calculado sumiu"; exit 1; }
grep -q "ActionNet.interactive(null,Depth::renderLoop)" "$DP" || { echo "1.90/1.91 fundo fora da UI sumiu"; exit 1; }
grep -q "BackgroundBlur.apply(view,src,identity?100:t.bgSharpness)" "$DP" || { echo "1.90 depth=0 nao delega ao visual anterior"; exit 1; }
grep -q "Depth.applyPrepared(bgView,stamp,theme,identity)" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.90/1.98 fundo nao passa pelo Depth preparado"; exit 1; }
grep -q "public void previewDepth" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.90 previa ao vivo sumiu"; exit 1; }
grep -q "previewDepth" app/src/main/java/com/victor/drawingv/core/Host.java || { echo "1.90 Host sem previewDepth"; exit 1; }
# Meio: elevacao coerente nos cards que ja existem, total.
grep -q "setElevation(dens\*(4f+14f\*s))" "$DP" || { echo "1.90 elevacao do card sumiu"; exit 1; }
grep -q "Depth.card(box,t,radius,round)" app/src/main/java/com/victor/drawingv/folders/CoverMosaic.java || { echo "1.90 capa pasta/prancheta sem profundidade"; exit 1; }
grep -q "Depth.card(iv,h.theme(),radiusPx)" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java || { echo "1.90 miniatura comum sem profundidade"; exit 1; }
grep -q "Depth.card(iv,t,rad)" app/src/main/java/com/victor/drawingv/folders/FoldersScreen.java || { echo "1.90 miniatura virtual sem profundidade"; exit 1; }
grep -q "Depth.card(box,t,0f)" app/src/main/java/com/victor/drawingv/books/BooksScreen.java || { echo "1.90 livro sem profundidade"; exit 1; }
grep -q "Depth.card(f,t,0f)" app/src/main/java/com/victor/drawingv/sites/SitesScreen.java || { echo "1.90 site sem profundidade"; exit 1; }
grep -q "Depth.card(root,t,44f)" app/src/main/java/com/victor/drawingv/colors/ColorsScreen.java || { echo "1.90 cartao de mistura sem profundidade"; exit 1; }
grep -q "Depth.card(box,t,0f)" app/src/main/java/com/victor/drawingv/folders/FolderSelect.java || { echo "1.90 selecionar sem profundidade"; exit 1; }
grep -q "Depth.card(cellView,t,0f)" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java || { echo "1.90 seletor de imagens sem profundidade"; exit 1; }
# Primeiro plano: janela com sombra de proximidade + borda
# luminosa dentro do canto, blur real mantido (travas 1.85/1.86).
grep -q "Depth.windowElevationDp(t.depth)" app/src/main/java/com/victor/drawingv/core/GlassPopup.java || { echo "1.90 janela sem sombra de proximidade"; exit 1; }
grep -q "Depth.windowEdgeColor" app/src/main/java/com/victor/drawingv/core/PopupBackdrop.java || { echo "1.90 janela sem borda luminosa"; exit 1; }
grep -q "windowEdgeColor(int depth,boolean dark)" "$DP" || { echo "1.90 borda luminosa sumiu"; exit 1; }
# Parallax leve pelo caminho unico de rolagem + grades.
grep -q "Depth.parallax(s)" app/src/main/java/com/victor/drawingv/core/Ui.java || { echo "1.90 parallax do Ui.scroll sumiu"; exit 1; }
grep -q "Depth.syncTo(e.view)" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.90 parallax nao acompanha a pagina"; exit 1; }
grep -q "Depth.parallaxGrid" app/src/main/java/com/victor/drawingv/sites/ImagePickerScreen.java || { echo "1.90 parallax da grade sumiu"; exit 1; }
grep -q "0.045f\*s" "$DP" || { echo "1.90 parallax sutil sumiu"; exit 1; }
# Regulador visivel em Temas, chave no tema/backup, antigo mantem.
test -f app/src/main/java/com/victor/drawingv/themes/DepthSettings.java || { echo "1.90 falta pagina do regulador"; exit 1; }
grep -q "Profundidade de campo" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "1.90 regulador fora de App inteiro"; exit 1; }
grep -q "Profundidade de campo" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "1.90 regulador fora de Temas"; exit 1; }
grep -q "depth=Depth.value(st)" app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "1.90 tema sem depth"; exit 1; }
grep -q "k.equals(Depth.KEY)" app/src/main/java/com/victor/drawingv/core/Store.java || { echo "1.90 depth fora do topico tema"; exit 1; }
grep -q "root.put(Depth.KEY,Depth.value(st))" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.90 depth fora do backup (exportar)"; exit 1; }
grep -q "if(r.has(Depth.KEY))st.putI(Depth.KEY,Depth.clamp" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.90 depth fora do backup (importar/clamp)"; exit 1; }
grep -q "Profundidade de campo" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.90 Ajuda/Sobre sem profundidade"; exit 1; }
echo "verificar: OK 1.90"

# 1.91 fluidez (videos dele 2026-12-28 na 1.90): abertura sem
# inferior atrasada, rolagem sem engasgo, regulador em tempo
# real sem pular de pagina. Profundidade 1.90 preservada.
IL=app/src/main/java/com/victor/drawingv/core/ImageLoader.java
grep -q "MAX_ACTIVE=3" "$IL" || { echo "1.91 decodes da abertura voltaram a 2"; exit 1; }
grep -q "best-20000" "$IL" || { echo "1.91 prioridade hi-res de exibicao sumiu"; exit 1; }
HS=app/src/main/java/com/victor/drawingv/home/HomeScreen.java
if grep -q "Motion.fadeIn" "$HS"; then echo "1.91 fade proprio voltou p/ inicial"; exit 1; fi
grep -q "ActionNet.io(null" app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java || { echo "1.91 copia de ambiente voltou p/ UI"; exit 1; }
grep -q "LAYER_TYPE_HARDWARE" app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java || { echo "1.91 inferior sem camada de hardware"; exit 1; }
grep -q "LAYER_TYPE_HARDWARE" app/src/main/java/com/victor/drawingv/home/CoverFadeView.java || { echo "1.91 capa sem camada de hardware"; exit 1; }
if grep -q "setClipChildren(false)" "$DP"; then echo "1.91 card desligando recorte do pai (engasgo)"; exit 1; fi
grep -q "lastShiftPx" "$DP" || { echo "1.91 parallax sem quantizar pixel"; exit 1; }
grep -q "lastViewTop" app/src/main/java/com/victor/drawingv/core/VirtualGrid.java || { echo "1.91 grade virtual revarrendo por quadro"; exit 1; }
grep -q "48000000L" app/src/main/java/com/victor/drawingv/home/CoverWaves.java || { echo "1.91 ondas voltaram a 30fps"; exit 1; }
# Regulador: arrastar so previa, soltar grava quieto sem rebuild.
ST=app/src/main/java/com/victor/drawingv/core/Store.java
grep -q "putIQuiet" "$ST" || { echo "1.91 gravacao quieta sumiu"; exit 1; }
grep -q "changedQuiet" "$ST" || { echo "1.91 geracao sem publicar sumiu"; exit 1; }
grep -q "sliderSaved" app/src/main/java/com/victor/drawingv/core/Host.java || { echo "1.91 Host sem sliderSaved"; exit 1; }
grep -q "public void sliderSaved" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.91 MainActivity sem sliderSaved"; exit 1; }
grep -q "addOnLayoutChangeListener" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.91 rolagem restaurada so no post (pulo)"; exit 1; }
TS=app/src/main/java/com/victor/drawingv/themes/UserThemeSettings.java
grep -q 'putIQuiet("bgsharp"' "$TS" || { echo "1.91/1.93 nitidez gravando no gesto"; exit 1; }
if grep -q "lastSave" "$TS"; then echo "1.91 nitidez salvando durante arrasto"; exit 1; fi
for f in DepthSettings PopupBlurSettings FolderLayout MenuLayout ProfilePhotoSettings; do
 grep -q "putIQuiet" "app/src/main/java/com/victor/drawingv/themes/$f.java" || { echo "1.91 regulador $f sem gravacao quieta"; exit 1; }
 grep -q "sliderSaved" "app/src/main/java/com/victor/drawingv/themes/$f.java" || { echo "1.91 regulador $f sem sliderSaved"; exit 1; }
done
grep -q "putIQuiet" app/src/main/java/com/victor/drawingv/home/LowerGradientConfig.java || { echo "1.91 gradiente publicando tema por evento"; exit 1; }
# Previa do fundo: valor exato, interativo, ultimo vence, base cache.
grep -q "renderLoop" "$DP" || { echo "1.91 previa do fundo sem ultimo-vence"; exit 1; }
grep -q "ActionNet.interactive(null,Depth::renderLoop)" "$DP" || { echo "1.91 previa do fundo fora da lane interativa"; exit 1; }
grep -q "baseFor" "$DP" || { echo "1.91 base reduzida do fundo sumiu"; exit 1; }
if grep -q "sharpBucket\|depthBucket" "$DP"; then echo "1.91 faixa de 5 voltou p/ previa"; exit 1; fi
grep -q "1.91" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.91 Sobre sem a versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.92 (historico)"; exit 1; }
echo "verificar: OK 1.91"
# 1.92 tema Renascimento + Museu de Bolso
RN=app/src/main/java/com/victor/drawingv/core/Renaissance.java
MS=app/src/main/java/com/victor/drawingv/extras/MuseumScreen.java
MD=app/src/main/java/com/victor/drawingv/extras/MuseumData.java
test -f "$RN" || { echo "1.92 sem core/Renaissance"; exit 1; }
test -f "$MS" || { echo "1.92 sem Museu de Bolso"; exit 1; }
test -f "$MD" || { echo "1.92 sem acervo do museu"; exit 1; }
for a in inicio-criacao-de-adao perfil-homem-vitruviano pastas-escola-de-atenas pranchetas-estudo-anatomico-leonardo cores-capela-sistina livros-sao-jeronimo-durer sites-torre-de-babel aulas-nascimento-de-venus inspiracao-a-tempestade temas-a-primavera backup-o-diluvio ajuda-sobre-autorretrato-durer; do
 test -f "app/src/main/assets/renascimento-$a.webp.b64" || { echo "1.92 falta fundo $a"; exit 1; }
 grep -q "$a" "$RN" || { echo "1.92 mapa sem $a"; exit 1; }
 grep -q "$a" "$MD" || { echo "1.92 museu sem imagem $a"; exit 1; }
done
grep -q "artFor" "$RN" || { echo "1.92 sem heranca de fundo"; exit 1; }
grep -q "paletteFor" "$RN" || { echo "1.92 sem grading da obra"; exit 1; }
grep -q "ThemeModes.resolve" app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "1.92/1.93 Theme sem themeMode"; exit 1; }
grep -q "themeMode" app/src/main/java/com/victor/drawingv/core/Store.java || { echo "1.92 Store sem topico themeMode"; exit 1; }
grep -q 'root.put("themeMode"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.92 backup sem themeMode"; exit 1; }
grep -q 'optString("themeMode"' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.92/1.93 import sem themeMode"; exit 1; }
grep -q "Renascimento" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "1.92 Temas sem Renascimento"; exit 1; }
grep -q "Museu de Bolso" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.92 sem rota/entrada do museu"; exit 1; }
grep -q "MuseumScreen.build" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.92 rota do museu quebrada"; exit 1; }
for sec in MOVIMENTO LINHA ARTISTAS OBRAS ESTUDAR; do
 grep -q "String\[\]\[\] $sec" "$MD" || { echo "1.92 acervo sem $sec"; exit 1; }
done
grep -q "Buscar no acervo" "$MS" || { echo "1.92 museu sem busca"; exit 1; }
if grep -q "http" "$MS"; then echo "1.92 museu dependente de internet"; exit 1; fi
grep -q "1.92" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.92 Sobre sem a versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.92"; exit 1; }
echo "verificar: OK 1.92"

# 1.93 Tema do usuario: quatro temas exclusivos, um caminho so.
# Diagnostico dele: foto predominava sempre, outros temas
# mudavam por baixo sem aparecer.
TM=app/src/main/java/com/victor/drawingv/core/ThemeModes.java
UT=app/src/main/java/com/victor/drawingv/themes/UserThemeSettings.java
test -f "$TM" || { echo "1.93 sem core/ThemeModes"; exit 1; }
test -f "$UT" || { echo "1.93 sem pagina do Tema do usuario"; exit 1; }
for m in CLARO ESCURO RENASCIMENTO USUARIO; do
 grep -q "String $m=" "$TM" || { echo "1.93 tema $m sumiu"; exit 1; }
done
grep -q 'USUARIO="usuario"' "$TM" || { echo "1.93 valor usuario sumiu"; exit 1; }
grep -q "themeV193" "$TM" || { echo "1.93 migracao sumiu"; exit 1; }
grep -q "hasPhoto" "$TM" || { echo "1.93 migracao com foto sumiu"; exit 1; }
grep -q "K_USER_SHARP" "$TM" || { echo "1.93 nitidez guardada sumiu"; exit 1; }
grep -q "K_USER_DARK" "$TM" || { echo "1.93 textos guardados sumiram"; exit 1; }
grep -q "mode=ThemeModes.resolve" app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "1.93 Theme fora da fonte unica"; exit 1; }
# Fundo so do tema ativo: foto so no Tema do usuario.
grep -q "boolean userPhoto=theme.userTheme" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.93 fundo fora do tema ativo"; exit 1; }
if grep -q 'boolean identity=path.isEmpty()' app/src/main/java/com/victor/drawingv/MainActivity.java; then echo "1.93 foto predominando sempre voltou"; exit 1; fi
if grep -q 'renaissance&&store.s("bgphoto"' app/src/main/java/com/victor/drawingv/MainActivity.java; then echo "1.93 Renascimento escondido pela foto voltou"; exit 1; fi
# Grading so do tema ativo.
grep -q "if(!ThemeModes.isUser(st))" app/src/main/java/com/victor/drawingv/core/ButtonColors.java && grep -q "ThemeIdentity.paletteForMode" app/src/main/java/com/victor/drawingv/core/ButtonColors.java || { echo "1.93 grading da foto vazando p/ outro tema"; exit 1; }
grep -q "userPalette" app/src/main/java/com/victor/drawingv/core/ButtonColors.java || { echo "1.93 previa de cores do usuario sumiu"; exit 1; }
grep -q 'boolean userPhoto=t.userTheme' app/src/main/java/com/victor/drawingv/home/HomeComposite.java # 1.95 || { echo "1.93 ondas da foto fora do tema do usuario"; exit 1; }
# Quatro temas em Temas - Aparencia, configuracao num lugar so.
for lbl in Claro Escuro Renascimento "Tema do usuário" "Configurar Tema do usuário"; do
 grep -q "$lbl" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "1.93 Temas sem $lbl"; exit 1; }
done
grep -q "ThemeModes.apply" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "1.93 Temas fora do ThemeModes"; exit 1; }
grep -q "ThemeModes.apply" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "1.93 secoes mudando so dark por baixo"; exit 1; }
if grep -rn 'putB("dark"' app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java app/src/main/java/com/victor/drawingv/themes/ThemeSections.java; then echo "1.93 tema mudando so dark voltou"; exit 1; fi
# Ajuste do usuario espalhado reprova: pickImage(33) so na pagina dele.
for f in ThemesScreen ThemeSections ButtonColorSettings; do
 if grep -q "pickImage(33)" "app/src/main/java/com/victor/drawingv/themes/$f.java"; then echo "1.93 foto do usuario espalhada em $f"; exit 1; fi
done
grep -q "pickImage(33)" "$UT" || { echo "1.93 galeria fora da pagina do usuario"; exit 1; }
grep -q "Pastas do app" "$UT" || { echo "1.93 foto das pastas sumiu"; exit 1; }
grep -q "Remover foto" "$UT" || { echo "1.93 remover foto sumiu"; exit 1; }
grep -q "Nitidez do fundo" "$UT" || { echo "1.93 nitidez fora da pagina do usuario"; exit 1; }
grep -q "previewBackground" "$UT" || { echo "1.93 previa em tempo real sumiu"; exit 1; }
grep -q "Cores nascidas da foto" "$UT" || { echo "1.93 cores da foto sumiram"; exit 1; }
grep -q "Nenhuma foto escolhida" "$UT" || { echo "1.93 convite sem foto sumiu"; exit 1; }
if grep -q "Nitidez do fundo" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java; then echo "1.93 nitidez espalhada em Temas voltou"; exit 1; fi
# Escolher foto ativa o tema dele.
grep -q "ThemeModes.apply(store,ThemeModes.USUARIO)" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.93 escolher foto nao ativa tema do usuario"; exit 1; }
# Backup novo tema+ajustes; antigo com foto = usuario.
grep -q 'root.put("themeV193",true)' app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.93 backup novo sem marca"; exit 1; }
grep -q "K_USER_SHARP" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.93 backup sem ajustes do usuario"; exit 1; }
grep -q "backupPhoto" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.93 backup antigo com foto sem migracao"; exit 1; }
grep -q "restoredBg" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.93 foto restaurada nao conferida"; exit 1; }
grep -q "1.93" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.93 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.93"; exit 1; }
echo "verificar: OK 1.93"

# 1.94 inferior pronta na abertura (relato dele na 1.93: ainda
# atrasava apos a 1.91). Raiz: lane IO=2 no POCO (3o decode so
# enfileirava), inferior pedida por ultimo/elegivel so apos
# apresentar, sem cache persistente hi-res (original cheio a
# cada abertura fria). Nao volte a "mais decodes simultaneos"
# como correcao: pre-carga + lane prioritaria + cache sem perda.
grep -q "preloadDisplay" "$IL" || { echo "1.94 sem pre-carga de exibicao"; exit 1; }
grep -q "loadDisplayFor" "$IL" || { echo "1.94 sem caminho de exibicao"; exit 1; }
grep -q "WEBP_LOSSLESS" "$IL" || { echo "1.94 cache de exibicao com perda voltou"; exit 1; }
grep -q "display-cache" "$IL" || { echo "1.94 sem cache persistente de exibicao"; exit 1; }
grep -q "job.display&&job.wanted>=1024" "$IL" || { echo "1.94 exibicao grande voltou p/ fila IO"; exit 1; }
grep -q "if(r.display)return true" "$IL" || { echo "1.94 exibicao elegivel so apos apresentar voltou"; exit 1; }
grep -q "softFor" "$IL" || { echo "1.94 ambiente da inferior fora do job"; exit 1; }
grep -q "HomeScreen.preload(store)" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.94 sem pre-carga no inicio do processo"; exit 1; }
# Pre-carga ANTES de montar fundo/pagina no onCreate.
python3 - <<'PYEOF' || { echo "1.94 pre-carga depois do fundo/pagina"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/MainActivity.java').read()
assert s.index('HomeScreen.preload(store)') < s.index('applyBackground();root.addView')
assert s.index('HomeScreen.preload(store)') < s.index('go("Início")')
PYEOF
grep -q "uiDelayed(this,2000" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.94 limpeza profunda competindo na abertura voltou"; exit 1; }
grep -q "uiDelayed(this,2500,()->BooksScreen.prewarm" app/src/main/java/com/victor/drawingv/MainActivity.java || { echo "1.94 pre-aquecimento de Livros competindo voltou"; exit 1; }
grep -q "HomeComposite.preload" "$HS" || { echo "1.95 composta fora da pre-carga"; exit 1; }
python3 - <<'PYEOF' || { echo "1.95 ordem de surgimento trocou (composta antes do perfil)"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/home/HomeScreen.java').read()
seg=s[s.index('public static void preload'):]
assert seg.index('HomeComposite.preload') < seg.index('preloadDisplaySync')
PYEOF
if grep -q "composite.post\|prof.post" "$HS"; then echo "1.94 post de um quadro voltou p/ inicial"; exit 1; fi
grep -q "setImageBitmap(Bitmap bmp,Bitmap softReady)" app/src/main/java/com/victor/drawingv/home/LowerHomeImageView.java || { echo "1.94 camadas da inferior nao entram juntas"; exit 1; }
# Exibicao TOTAL: capa/inferior/perfil/previas pelo caminho novo;
# prancheta continua hi-res de zoom (nao polui cache de exibicao).
for f in profile/ProfileScreen themes/HomeLowerImage themes/LowerGradientSettings themes/ProfilePhotoSettings themes/UserThemeSettings; do
 grep -q "loadDisplayFor" "app/src/main/java/com/victor/drawingv/$f.java" || { echo "1.94 exibicao fora do caminho novo em $f"; exit 1; }
 if grep -q "loadHiResFor" "app/src/main/java/com/victor/drawingv/$f.java"; then echo "1.94 exibicao voltou ao hi-res sem cache em $f"; exit 1; fi
done
grep -q "loadHiResFor" app/src/main/java/com/victor/drawingv/board/BoardView.java || { echo "1.94 prancheta saiu do hi-res de zoom"; exit 1; }
grep -q "1.94" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.94 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Inicio — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem Inicio feito 1.94"; exit 1; }
echo "verificar: OK 1.94"

# 1.95 composta unica da inicial + ordem de surgimento (ideia
# dele: capa/inferior mesma cena partida em dois; videos
# 1.93/1.94: fundo dourado + perfil roxo, depois se arruma).
# Nao volte a capa/inferior como camadas que chegam depois,
# fundo intermediario/de tema nao ativo na primeira tela,
# crossfade frio sobre o fundo nem perfil placeholder.
HC=app/src/main/java/com/victor/drawingv/home/HomeComposite.java
MA=app/src/main/java/com/victor/drawingv/MainActivity.java
test -f "$HC" || { echo "1.95 HomeComposite sumiu"; exit 1; }
grep -q "home-composite" "$HC" || { echo "1.95 sem cache persistente da composta"; exit 1; }
grep -q "WEBP_LOSSLESS" "$HC" || { echo "1.95 composta com perda voltou"; exit 1; }
grep -q "ensureSync" "$HC" || { echo "1.95 composta pronta antes do primeiro quadro sumiu"; exit 1; }
grep -q "HomeComposite.ensureSync(c,spec)" "$HS" || { echo "1.95 inicial sem composta pronta na construcao"; exit 1; }
grep -q "stage.setBackgroundColor(t.bg())" "$HS" || { echo "1.95 espera neutra do tema ativo sumiu"; exit 1; }
grep -q "prof.setVisibility(View.INVISIBLE)" "$HS" || { echo "1.95 perfil placeholder roxo voltou"; exit 1; }
grep -q "preloadDisplaySync" "$HS" || { echo "1.95 perfil pronto antes do primeiro quadro sumiu"; exit 1; }
grep -q "coldStart" "$MA" || { echo "1.95 crossfade frio sobre o fundo voltou"; exit 1; }
grep -q "getDecorView().setBackgroundColor(theme.bg())" "$MA" || { echo "1.95 janela fora do neutro do tema ativo"; exit 1; }
grep -q "android:windowBackground" app/src/main/res/values/styles.xml || { echo "1.95 splash sem neutro coerente"; exit 1; }
python3 - <<'PYEOF' || { echo "1.95 ordem de surgimento trocou no onCreate"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/MainActivity.java').read()
assert s.index('setBackgroundColor(theme.bg())') < s.index('HomeScreen.preload(store)')
assert s.index('HomeScreen.preload(store)') < s.index('applyBackground();root.addView')
assert s.index('HomeScreen.preload(store)') < s.index('go("Início")')
PYEOF
# Cena fundida de verdade: fundo do tema ativo + capa
# dissolvendo + inferior ambiente/blur/nitida na montagem.
grep -q "Renaissance.decodeHomeBackground" "$HC" || { echo "1.95 fundo Renascimento fora da composta"; exit 1; }
grep -q "ThemeIdentity.decodeForModeSync" "$HC" || { echo "1.95 fundo claro/escuro fora da composta"; exit 1; }
grep -q "Depth.renderDistant" "$HC" || { echo "1.95 profundidade fora da composta"; exit 1; }
grep -q "drawCover" "$HC" || { echo "1.95 capa fora da composta"; exit 1; }
grep -q "drawLowerLayer(cv,s,ambient,2" "$HC" || { echo "1.95 ambiente da inferior fora da composta"; exit 1; }
grep -q "drawLowerLayer(cv,s,lowerSrc,0" "$HC" || { echo "1.95 inferior nitida fora da composta"; exit 1; }
grep -q "gradient.alpha(layerKind" "$HC" || { echo "1.95 gradiente regulavel fora da composta"; exit 1; }
grep -q "decodeForCrop" "$HC" || { echo "1.95 decode p/ recorte da tela sumiu"; exit 1; }
# Chave por conteudo/ajustes + remontagem invisivel total:
# tema/capa/inferior/foto/gradiente/nitidez/profundidade.
for k in '"|mode="' '"|cover="' '"|inferior="' '"|foto="' '"|grad="' '"|depth="' '"|sharp="'; do
 grep -q "$k" "$HC" || { echo "1.95 chave da composta sem $k"; exit 1; }
done
grep -q "HomeComposite.refreshAsync(this,store,theme)" "$MA" || { echo "1.95 remontagem por tema/perfil/backup sumiu"; exit 1; }
grep -q "HomeComposite.refreshAsync(c,st,t)" app/src/main/java/com/victor/drawingv/themes/LowerGradientSettings.java || { echo "1.95 remontagem pelo gradiente sumiu"; exit 1; }
grep -q "ultimo valor vence" "$HC" || { echo "1.95 remontagem sem ultimo-vence"; exit 1; }
# Anti-retorno: inicial nao carrega capa/inferior em camada.
if grep -q "new CoverFadeView(c)\|new LowerHomeImageView(c)" "$HS"; then echo "1.95 camada capa/inferior voltou a inicial"; exit 1; fi
if grep -q 'loadDisplayFor(cover\|loadDisplayFor(lower\|loadHiAsync(cover\|loadHiAsync(lower' "$HS"; then echo "1.95 decode de capa/inferior voltou a inicial"; exit 1; fi
# Backup nao guarda a composta (derivado; restaurar remonta).
if grep -q "home-composite" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java; then echo "1.95 composta entrou no backup"; exit 1; fi
grep -q "1.95" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.95 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Inicio — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem Inicio feito 1.95"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito 1.95"; exit 1; }
# 1.96 correcao completa da composta (video dele na 1.95):
# sem vazamento (recorte exato por camada), geometria da
# janela real, nascimento pronto sem cache, sem menu de
# arquivo no segurar da inicial, capa completa em Temas.
grep -q "RENDERER_V=3" "$HC" || { echo "1.97 cache vazado da 1.96 nao invalidado"; exit 1; }
grep -q "cv.clipRect(0,0,s.width,s.heroH)" "$HC" || { echo "1.96 capa sem recorte exato (vaza por baixo)"; exit 1; }
grep -q "cv.clipRect(0,top,s.width,top+h)" "$HC" || { echo "1.96 inferior sem recorte exato (vaza por cima da capa)"; exit 1; }
grep -q "getCurrentWindowMetrics" "$HC" || { echo "1.96 geometria sem a janela real"; exit 1; }
grep -q "viewportChanged" "$HC" || { echo "1.96 layout medido fora da geometria"; exit 1; }
grep -q "HomeComposite.viewportChanged(c,st,t,w,hh)" "$HS" || { echo "1.96 inicial nao mede a janela real"; exit 1; }
grep -q "SEGURA o primeiro quadro" "$HC" || { echo "1.96 sem segurar o primeiro quadro (inferior atrasada)"; exit 1; }
grep -q "built=build(s)" "$HC" || { echo "1.96 cena sem cache nao monta antes de apresentar"; exit 1; }
if grep -q "coverZone\|lowerZone" "$HS"; then echo "1.96 menu de arquivo no segurar da inicial voltou"; exit 1; fi
if grep -q 'ImageActions.attach(h,prof,profilePath' "$HS"; then :; else echo "1.96 segurar da foto de perfil sumiu sem pedido"; exit 1; fi
test -f app/src/main/java/com/victor/drawingv/themes/HomeCoverSettings.java || { echo "1.96 pagina da capa em Temas sumiu"; exit 1; }
grep -q '"Capa da inicial",3' app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "1.96 capa fora de Temas > Inicio"; exit 1; }
grep -q "Remover capa" app/src/main/java/com/victor/drawingv/themes/HomeCoverSettings.java || { echo "1.96 capa sem remover em Temas"; exit 1; }
grep -q "h.pickImage(31)" app/src/main/java/com/victor/drawingv/themes/HomeCoverSettings.java || { echo "1.96 capa sem trocar em Temas"; exit 1; }
grep -q "Remover imagem inferior" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java || { echo "1.96 inferior sem remover em Temas"; exit 1; }
grep -q "Regular gradiente" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java || { echo "1.96 gradiente fora de Temas"; exit 1; }
grep -q "Nitidez do fundo" app/src/main/java/com/victor/drawingv/themes/UserThemeSettings.java || { echo "1.96 nitidez fora de Temas"; exit 1; }
if grep -q "segure na imagem da inicial" app/src/main/java/com/victor/drawingv/themes/HomeLowerImage.java; then echo "1.96 texto mandando segurar na inicial voltou"; exit 1; fi
grep -q "1.96" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.96 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Inicio — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem Inicio feito 1.96"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.96"; exit 1; }
# 1.97 vazamento lateral da composta (print dele na 1.96):
# clip antes do saveLayer nao recorta a camada no aparelho;
# nenhuma camada desenha fora do retangulo dela.
grep -q "drawExact(cv,bmp,0,top,s.width,h,scale,dl,dt,paint)" "$HC" || { echo "1.97 inferior sem destino exato (vaza na lateral)"; exit 1; }
grep -q "drawExact(cv,bmp,left,top,w,h,scale,dl,dt,paint)" "$HC" || { echo "1.97 capa/fundo sem destino exato"; exit 1; }
if grep -q "drawBitmap(bmp,null,new RectF(dl,dt" "$HC"; then echo "1.97 foto desenhada maior que o retangulo da camada voltou"; exit 1; fi
python3 - "$HC" <<'PYEOF'
import sys
s=open(sys.argv[1]).read()
# clip tem que vir DEPOIS do saveLayer nas duas camadas
for layer,clip in [("saveLayer(0,0,s.width,s.heroH","clipRect(0,0,s.width,s.heroH)"),
                   ("saveLayer(0,top,s.width,top+h","clipRect(0,top,s.width,top+h)")]:
    assert layer in s and clip in s and s.index(layer) < s.index(clip), (layer,clip)
PYEOF
grep -q "1.97" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.97 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Inicio — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem Inicio feito 1.97"; exit 1; }
echo "verificar: OK 1.97"

# 1.98 lote aprovado 2026-12-30: icones Vidro Pastel como
# pacote A MAIS na Loja (padrao preservado, total, sem
# vazamento) + fundo Renascimento pronto antes da pagina
# (preparado memoria+disco, pre-carga, mesmo quadro).
IP=app/src/main/java/com/victor/drawingv/core/IconPack.java
IC=app/src/main/java/com/victor/drawingv/core/Icons.java
IPS=app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java
DP=app/src/main/java/com/victor/drawingv/core/Depth.java
RN=app/src/main/java/com/victor/drawingv/core/Renaissance.java
MA=app/src/main/java/com/victor/drawingv/MainActivity.java
test -f "$IP" || { echo "1.98 sem core/IconPack"; exit 1; }
test -f "$IPS" || { echo "1.98 sem Temas > Icones"; exit 1; }
test -f app/src/main/assets/icones-vidro-pastel.webp.b64 || { echo "1.98 folha Vidro Pastel sumiu"; exit 1; }
python3 - <<'PYEOF' || { echo "1.98 folha/mapa de icones divergiu dos 55 aprovados"; exit 1; }
import base64,re
s=open('app/src/main/java/com/victor/drawingv/core/IconPack.java').read()
keys=re.findall(r'"([a-z][a-z-]+)"',s[s.index('static final String[] KEYS'):s.index('static final int COLS')])
esperado="inicio pastas pranchetas cores livros aulas inspiracao sites museu ajuda temas backup perfil adicionar buscar ordenar selecionar limpar-selecao importar importar-pastas excluir lixeira conectar enquadrar zoom-normal girar-recarregar avancar retornar copiar-link abrir-externo voltar-padrao tirar favorito fonte senha drive mini-player acessibilidade limpar-cache tempo-estudo animacoes menu-tamanhos janelas profundidade mesclar paletas galeria imagem-inferior claro escuro grade configuracoes quadrada arredondada sobre".split()
assert keys==esperado,(len(keys),keys)
data=base64.b64decode(open('app/src/main/assets/icones-vidro-pastel.webp.b64','rb').read())
assert data[:4]==b'RIFF' and b'WEBP' in data[:16]
assert len(data)<400000,len(data)  # leve: APK nao explode
PYEOF
# Padrao preservado e continua o atual; pacote a mais.
grep -q 'PADRAO="padrao"' "$IP" || { echo "1.98 pacote padrao sumiu"; exit 1; }
grep -q 'VIDRO_PASTEL="vidro-pastel"' "$IP" || { echo "1.98 Vidro Pastel sumiu"; exit 1; }
grep -q "foscoPack(v)?v:PADRAO" "$IP" || { echo "1.98 padrao deixou de ser o atual/reserva"; exit 1; }
grep -q "glyphIcon" "$IC" || { echo "1.98 glifo padrao apagado/homogeneizado"; exit 1; }
grep -q "SHADOW_ALPHA=128" "$IC" || { echo "1.98 sombra do padrao mudou"; exit 1; }
# Caminho unico total: tile/menu/Pinterest/+/capa vazia.
grep -q "Icons.iconFor(label,glyph,idx,t)" app/src/main/java/com/victor/drawingv/core/PinterestMenu.java || { echo "1.98 Pinterest fora do pacote"; exit 1; }
grep -q "iconFor(label,glyph,idx,t)" "$IC" || { echo "1.98 tile fora do pacote"; exit 1; }
grep -q "IconPack.artCurrent" "$IC" || { echo "1.98 capa vazia/placeholder fora do pacote"; exit 1; }
grep -q 'fab("＋"' "$MA" || { echo "1.98 + flutuante sumiu"; exit 1; }
grep -q "keyForGlyph" "$IP" || { echo "1.98 reserva por glifo sumiu"; exit 1; }
grep -q "displayLabel" "$IP" || { echo "1.98 glifo solto vazando no rotulo"; exit 1; }
if grep -rn "Icons\.icon(\|new ImageView" app/src/main/java/com/victor/drawingv/core/GlassPopup.java >/dev/null 2>&1; then echo "1.98 icone fora do caminho unico na janela"; exit 1; fi
# Loja: entrada em Temas e App inteiro, previa, tamanho de sempre.
grep -q '"Ícones",7' app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "1.98 Icones fora da Loja"; exit 1; }
grep -q '"Ícones",12' app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "1.98 Icones fora de App inteiro"; exit 1; }
grep -q "iconForced" "$IPS" || { echo "1.98 previa dos dois pacotes sumiu"; exit 1; }
grep -q '"iconScale"' "$IPS" || { echo "1.98 tamanho fora do controle de sempre"; exit 1; }
grep -q "putS(IconPack.KEY,pack)" "$IPS" || { echo "1.98 trocar pacote quebrou"; exit 1; }
# Backup da escolha; antigo mantem.
grep -q "root.put(IconPack.KEY" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.98 backup sem pacote"; exit 1; }
grep -q "if(r.has(IconPack.KEY))" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.98 backup antigo quebrando pacote"; exit 1; }
grep -q "IconPack.KEY" app/src/main/java/com/victor/drawingv/core/Store.java || { echo "1.98 Store sem topico do pacote"; exit 1; }
# Fundo pronto: preparado memoria+disco, pre-carga total,
# mesmo quadro, neutro sem obra anterior, lane prioritaria.
grep -q "PREPARED_MAX_BYTES" "$DP" || { echo "1.98 cache preparado sem teto"; exit 1; }
grep -q "bg-prepared" "$DP" || { echo "1.98 sem cache persistente do fundo"; exit 1; }
grep -q "WEBP_LOSSLESS" "$DP" || { echo "1.98 fundo preparado com perda voltou"; exit 1; }
grep -q "applyPrepared" "$DP" || { echo "1.98 sem aplicar fundo pronto"; exit 1; }
grep -q "prepareSync" "$DP" || { echo "1.98 sem preparar fundo fora da UI"; exit 1; }
grep -q "preloadAll" "$RN" || { echo "1.98 sem pre-carga das obras"; exit 1; }
grep -q "allArts" "$RN" || { echo "1.98 pre-carga nao cobre todas as obras"; exit 1; }
grep -q "loadPrepared" "$RN" || { echo "1.98 pagina nao preparada sem lane prioritaria"; exit 1; }
grep -q "preloadBoth" app/src/main/java/com/victor/drawingv/core/ThemeIdentity.java || { echo "1.98 claro/escuro sem pre-carga"; exit 1; }
grep -q "preloadBackgrounds" "$MA" || { echo "1.98 MainActivity sem pre-carga de fundos"; exit 1; }
grep -q "Depth.applyPrepared(bgView,stamp,theme,identity)" "$MA" || { echo "1.98 fundo fora do preparado no apresentar"; exit 1; }
python3 - <<'PYEOF' || { echo "1.98 fundo aplicado depois da pagina aparecer"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/MainActivity.java').read()
seg=s[s.index('void present('):s.index('void rebuildEntry')]
assert seg.index('applyBackground();') < seg.index('Motion.crossFade'), seg
PYEOF
if grep -q 'ActionNet.io("renaissance:' "$RN"; then echo "1.98 decode de fundo voltou p/ fila IO"; exit 1; fi
if grep -q "fundo antigo fica ate o novo chegar" "$RN"; then echo "1.98 obra anterior por baixo voltou"; exit 1; fi
grep -q "1.98" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.98 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "App inteiro — feito (1.98)" PEDIDOS.md || { echo "PEDIDOS sem App inteiro feito 1.98"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.98"; exit 1; }
grep -q "temas-a-primavera\";" "$RN" || { echo "1.98 subpagina de Temas fora da Primavera"; exit 1; }
grep -q "title.startsWith(\"Temas\")" "$RN" || { echo "1.98 secao de Temas sem heranca"; exit 1; }
echo "verificar: OK 1.98"

# 1.99 aprovado 2026-12-30: icones Renascimento SEM
# BORDAS, terceiro pacote a mais, nao atrelado ao tema,
# padrao+Vidro Pastel preservados, total, backup.
test -f app/src/main/assets/icones-renascimento.webp.b64 || { echo "1.99 folha Renascimento sumiu"; exit 1; }
python3 - <<'PYEOF' || { echo "1.99 folha Renascimento divergiu"; exit 1; }
import base64
data=base64.b64decode(open('app/src/main/assets/icones-renascimento.webp.b64','rb').read())
assert data[:4]==b'RIFF' and b'WEBP' in data[:16]
assert len(data)<400000,len(data)
PYEOF
grep -q 'RENASCIMENTO="renascimento"' "$IP" || { echo "1.99 pacote Renascimento sumiu"; exit 1; }
grep -q 'icones-renascimento.webp.b64' "$IP" || { echo "1.99 folha fora do IconPack"; exit 1; }
grep -q "IconPack.art(t)" "$IC" || { echo "1.99 caminho unico sem pacote de arte"; exit 1; }
grep -q "IconPack.artCurrent" "$IC" || { echo "1.99 capa vazia fora do Renascimento"; exit 1; }
grep -q "IconPack.RENASCIMENTO" "$IPS" || { echo "1.99 Renascimento fora da Loja"; exit 1; }
grep -q "sem bordas" "$IPS" || { echo "1.99 Loja sem dizer sem bordas/nao atrelado"; exit 1; }
grep -q "não é atrelado" "$IPS" || { echo "1.99 pacote atrelado ao tema voltou"; exit 1; }
# Nenhuma borda/moldura desenhada em volta do icone:
if grep -q "setStroke\|drawRect.*icon\|GradientDrawable" "$IPS"; then echo "1.99 borda em volta do icone na Loja"; exit 1; fi
grep -q 'VIDRO_PASTEL="vidro-pastel"' "$IP" || { echo "1.99 Vidro Pastel apagado"; exit 1; }
grep -q "root.put(IconPack.KEY" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "1.99 backup sem pacote"; exit 1; }
grep -q "1.99" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "1.99 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 1.99"; exit 1; }
echo "verificar: OK 1.99"

# 2.00 aprovado 2026-12-30 09:59 "Aprovado translucido,
# pode colocar no app": icones AMOLED Neon translucidos,
# quarto pacote a mais, nao atrelado a tema, SEM borda,
# fundo real da pagina desfocado 55% fixo atras da placa
# (pre-render em cache alinhado, sem blur por quadro),
# padrao+Vidro Pastel+Renascimento preservados, backup.
IB=app/src/main/java/com/victor/drawingv/core/IconBackdrop.java
test -f "$IB" || { echo "2.00 sem core/IconBackdrop"; exit 1; }
test -f app/src/main/assets/icones-amoled-neon.webp.b64 || { echo "2.00 folha AMOLED Neon sumiu"; exit 1; }
python3 - <<'PYEOF' || { echo "2.00 folha Neon divergiu dos 55 aprovados/translucido"; exit 1; }
import base64,struct
data=base64.b64decode(open('app/src/main/assets/icones-amoled-neon.webp.b64','rb').read())
assert data[:4]==b'RIFF' and b'WEBP' in data[:16]
assert len(data)<400000,len(data)  # leve: APK nao explode
# VP8X: canvas 2048x1792 (grade 8x7 celula 256) + alfa
assert data[12:16]==b'VP8X'
w=1+int.from_bytes(data[24:27],'little'); h=1+int.from_bytes(data[27:30],'little')
assert (w,h)==(2048,1792),(w,h)
assert data[20]&0x10, "folha sem canal alfa (translucido perdido)"
PYEOF
grep -q 'AMOLED_NEON="amoled-neon"' "$IP" || { echo "2.00 pacote AMOLED Neon sumiu"; exit 1; }
grep -q 'icones-amoled-neon.webp.b64' "$IP" || { echo "2.00 folha fora do IconPack"; exit 1; }
grep -q "IconPack.neon" "$IB" || { echo "2.00 backdrop sem gate do pacote"; exit 1; }
grep -q "IconBackdrop.draw(c,b,this)" "$IP" || { echo "2.00 icone neon sem backdrop atras da placa"; exit 1; }
# Blur real 55% fixo, fundo da pagina, cache fora da UI:
grep -q "BLUR_PCT=55" "$IB" || { echo "2.00 blur deixou de ser 55 fixo"; exit 1; }
grep -q "PopupBackdrop.boxBlur" "$IB" || { echo "2.00 sem gaussiano aproximado do caminho das janelas"; exit 1; }
grep -q "ActionNet.interactive" "$IB" || { echo "2.00 blur fora da lane interativa (UI travando)"; exit 1; }
grep -q "CACHE_MAX_BYTES" "$IB" || { echo "2.00 cache do fundo desfocado sem teto"; exit 1; }
grep -q "getLocationOnScreen" "$IB" || { echo "2.00 recorte nao alinhado a posicao real"; exit 1; }
grep -q "PLATE_INSET" "$IB" || { echo "2.00 recorte fora do squircle da placa"; exit 1; }
grep -q "IconBackdrop.sync(bgView,theme,stamp,identity)" "$MA" || { echo "2.00 fundo da pagina nao sincroniza o backdrop"; exit 1; }
grep -q "IconBackdrop.sync(bgView,theme,bgPath" "$MA" || { echo "2.00 previa de regulador sem backdrop"; exit 1; }
# Sem blur/decode por quadro ou rolagem no caminho do icone:
if grep -q "boxBlur\|createScaledBitmap" "$IP"; then echo "2.00 blur pesado no desenho do icone"; exit 1; fi
# Sem borda desenhada em volta (ele odeia bordas):
if grep -q "setStroke\|Stroke" "$IB"; then echo "2.00 borda desenhada no backdrop"; exit 1; fi
if grep -q "setStroke\|GradientDrawable" "$IPS"; then echo "2.00 borda em volta do icone na Loja"; exit 1; fi
# Preservados exatamente, nada apagado/homogeneizado:
grep -q 'PADRAO="padrao"' "$IP" || { echo "2.00 padrao apagado"; exit 1; }
grep -q 'VIDRO_PASTEL="vidro-pastel"' "$IP" || { echo "2.00 Vidro Pastel apagado"; exit 1; }
grep -q 'RENASCIMENTO="renascimento"' "$IP" || { echo "2.00 Renascimento apagado"; exit 1; }
grep -q "glyphIcon" "$IC" || { echo "2.00 glifo padrao homogeneizado"; exit 1; }
grep -q "IconPack.AMOLED_NEON" "$IPS" || { echo "2.00 Neon fora da Loja"; exit 1; }
grep -q "translúcido" "$IPS" || { echo "2.00 Loja sem dizer translucido"; exit 1; }
grep -q "não é atrelado" "$IPS" || { echo "2.00 pacote atrelado ao tema voltou"; exit 1; }
grep -q "previewRow(h,sample,IconPack.AMOLED_NEON)" "$IPS" || { echo "2.00 sem previa do Neon"; exit 1; }
grep -q '"iconScale"' "$IPS" || { echo "2.00 tamanho fora do controle de sempre"; exit 1; }
# Backup mesma chave validada; antigo mantem:
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.00 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.00 backup antigo quebrando pacote"; exit 1; }
grep -q "2.00" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.00 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "AMOLED Neon" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.00 Ajuda sem o pacote"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 2.00"; exit 1; }
grep -q "executado na 2.00" PEDIDOS.md || { echo "PEDIDOS sem registro 2.00"; exit 1; }
echo "verificar: OK 2.00"

# 2.01 aprovado 2026-12-30 15:10 "Dois pacotes
# separados": icones NEUMORFICOS Branco e Preto Azulado
# como DOIS pacotes independentes a mais (manuais, nunca
# adaptativos/atrelados a tema), 55 icones aprovados em
# cada um, brilho difuso 50% + sombra difusa 50%
# definindo a forma, SEM borda/contorno, sem particulas;
# Padrao/Vidro Pastel/Renascimento/AMOLED Neon
# preservados, total pelo caminho unico, backup.
test -f app/src/main/assets/icones-neumorfico-branco.webp.b64 || { echo "2.01 folha Neumorfico Branco sumiu"; exit 1; }
test -f app/src/main/assets/icones-neumorfico-preto-azulado.webp.b64 || { echo "2.01 folha Neumorfico Preto Azulado sumiu"; exit 1; }
python3 - <<'PYEOF' || { echo "2.01 folhas neumorficas divergiram dos 55+55 aprovados"; exit 1; }
import base64
for name in ('icones-neumorfico-branco','icones-neumorfico-preto-azulado'):
 data=base64.b64decode(open('app/src/main/assets/%s.webp.b64'%name,'rb').read())
 assert data[:4]==b'RIFF' and b'WEBP' in data[:16],name
 assert len(data)<600000,(name,len(data))  # leve: APK nao explode
 assert data[12:16]==b'VP8X',name
 w=1+int.from_bytes(data[24:27],'little'); h=1+int.from_bytes(data[27:30],'little')
 assert (w,h)==(2048,1792),(name,w,h)  # grade 8x7 celula 256 = 55 icones
 assert data[20]&0x10,(name,"sem canal alfa")
PYEOF
grep -q 'NEUMORFICO_BRANCO=' "$IP" || { echo "2.01 pacote Neumorfico Branco sumiu"; exit 1; }
grep -q '"neumorfico-branco"' "$IP" || { echo "2.01 valor neumorfico-branco sumiu"; exit 1; }
grep -q 'NEUMORFICO_PRETO_AZULADO=' "$IP" || { echo "2.01 pacote Neumorfico Preto Azulado sumiu"; exit 1; }
grep -q '"neumorfico-preto-azulado"' "$IP" || { echo "2.01 valor neumorfico-preto-azulado sumiu"; exit 1; }
grep -q 'icones-neumorfico-branco.webp.b64' "$IP" || { echo "2.01 folha Branco fora do IconPack"; exit 1; }
grep -q 'icones-neumorfico-preto-azulado.webp.b64' "$IP" || { echo "2.01 folha Preto Azulado fora do IconPack"; exit 1; }
grep -q "sheet(NEUMORFICO_BRANCO)" "$IP" || { echo "2.01 Branco sem preload"; exit 1; }
grep -q "sheet(NEUMORFICO_PRETO_AZULADO)" "$IP" || { echo "2.01 Preto Azulado sem preload"; exit 1; }
# Dois pacotes separados manuais, nunca adaptativo/atrelado:
grep -q "Dois pacotes separados" "$IP" || { echo "2.01 registro da aprovacao sumiu"; exit 1; }
grep -q "pacotes separados" "$IPS" || { echo "2.01 Loja sem dizer pacotes separados"; exit 1; }
grep -q "não trocam sozinhos" "$IPS" || { echo "2.01 Loja sem dizer que nao troca sozinho"; exit 1; }
grep -q "IconPack.NEUMORFICO_BRANCO" "$IPS" || { echo "2.01 Branco fora da Loja"; exit 1; }
grep -q "IconPack.NEUMORFICO_PRETO_AZULADO" "$IPS" || { echo "2.01 Preto Azulado fora da Loja"; exit 1; }
grep -q "Neumórfico Branco" "$IPS" || { echo "2.01 nome Branco fora da Loja"; exit 1; }
grep -q "Neumórfico Preto Azulado" "$IPS" || { echo "2.01 nome Preto Azulado fora da Loja"; exit 1; }
# Previa de todos os seis pacotes + tamanho de sempre:
grep -q "previewRow(h,sample,IconPack.PADRAO)" "$IPS" || { echo "2.01 sem previa do Padrao"; exit 1; }
grep -q "previewRow(h,sample,IconPack.VIDRO_PASTEL)" "$IPS" || { echo "2.01 sem previa do Vidro Pastel"; exit 1; }
grep -q "previewRow(h,sample,IconPack.RENASCIMENTO)" "$IPS" || { echo "2.01 sem previa do Renascimento"; exit 1; }
grep -q "previewRow(h,sample,IconPack.AMOLED_NEON)" "$IPS" || { echo "2.01 sem previa do Neon"; exit 1; }
python3 - <<'PYEOF' || { echo "2.01 previa dos neumorficos sumiu"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java').read()
assert 'previewRow(h,sample,\n   IconPack.NEUMORFICO_BRANCO)' in s
assert 'previewRow(h,sample,\n   IconPack.NEUMORFICO_PRETO_AZULADO)' in s
PYEOF
grep -q '"iconScale"' "$IPS" || { echo "2.01 tamanho fora do controle de sempre"; exit 1; }
# Sem borda/contorno desenhado em volta (ele odeia bordas):
if grep -q "setStroke\|GradientDrawable" "$IPS"; then echo "2.01 borda em volta do icone na Loja"; exit 1; fi
grep -q "sem borda" "$IPS" || { echo "2.01 Loja sem dizer sem borda"; exit 1; }
# Preservados exatamente, nada apagado/homogeneizado:
grep -q 'PADRAO="padrao"' "$IP" || { echo "2.01 padrao apagado"; exit 1; }
grep -q 'VIDRO_PASTEL="vidro-pastel"' "$IP" || { echo "2.01 Vidro Pastel apagado"; exit 1; }
grep -q 'RENASCIMENTO="renascimento"' "$IP" || { echo "2.01 Renascimento apagado"; exit 1; }
grep -q 'AMOLED_NEON="amoled-neon"' "$IP" || { echo "2.01 AMOLED Neon apagado"; exit 1; }
grep -q "glyphIcon" "$IC" || { echo "2.01 glifo padrao homogeneizado"; exit 1; }
test -f app/src/main/assets/icones-vidro-pastel.webp.b64 || { echo "2.01 folha Vidro Pastel apagada"; exit 1; }
test -f app/src/main/assets/icones-renascimento.webp.b64 || { echo "2.01 folha Renascimento apagada"; exit 1; }
test -f app/src/main/assets/icones-amoled-neon.webp.b64 || { echo "2.01 folha Neon apagada"; exit 1; }
# Total pelo caminho unico (menu/+/capa vazia/placeholder):
grep -q "IconPack.art(t)" "$IC" || { echo "2.01 caminho unico sem pacote de arte"; exit 1; }
grep -q "IconPack.artCurrent" "$IC" || { echo "2.01 capa vazia/placeholder fora dos neumorficos"; exit 1; }
grep -q "Icons.iconFor(label,glyph,idx,t)" app/src/main/java/com/victor/drawingv/core/PinterestMenu.java || { echo "2.01 Pinterest fora dos neumorficos"; exit 1; }
# Backup mesma chave validada (dois valores novos aceitos
# via IconPack.valid); antigo mantem; desconhecido cai
# no Padrao sem quebrar:
grep -q "NEUMORFICO_BRANCO.equals(v)?NEUMORFICO_BRANCO" "$IP" || { echo "2.01 valid sem neumorfico-branco"; exit 1; }
grep -q "NEUMORFICO_PRETO_AZULADO" "$IP" || { echo "2.01 valid sem neumorfico-preto-azulado"; exit 1; }
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.01 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.01 backup antigo quebrando pacote"; exit 1; }
grep -q "2.01" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.01 Ajuda/Sobre sem a versao"; exit 1; }
grep -q "Neumórfico Branco" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.01 Ajuda sem Neumorfico Branco"; exit 1; }
grep -q "Neumórfico Preto Azulado" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.01 Ajuda sem Neumorfico Preto Azulado"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 2.01"; exit 1; }
grep -q "executado na 2.01" PEDIDOS.md || { echo "PEDIDOS sem registro 2.01"; exit 1; }
echo "verificar: OK 2.01"

# 2.02 aprovado 2026-12-31 08:55 "Aprovado, pode
# colocar no app": icones XIAOMI DESENHADOS um a um
# como imagem, setimo pacote a mais independente,
# squircle degrade vivo objeto 3D glossy, SEM borda,
# sem particulas; seis anteriores preservados, total
# pelo caminho unico, backup.
test -f app/src/main/assets/icones-xiaomi-desenhados.webp.b64 || { echo "2.02 folha Xiaomi Desenhados sumiu"; exit 1; }
python3 - <<'PYEOF' || { echo "2.02 folha Xiaomi divergiu dos 55 aprovados"; exit 1; }
import base64
data=base64.b64decode(open('app/src/main/assets/icones-xiaomi-desenhados.webp.b64','rb').read())
assert data[:4]==b'RIFF' and b'WEBP' in data[:16]
assert len(data)<800000,len(data)
assert data[12:16]==b'VP8X'
w=1+int.from_bytes(data[24:27],'little'); h=1+int.from_bytes(data[27:30],'little')
assert (w,h)==(2048,1792),(w,h)
assert data[20]&0x10,"sem canal alfa"
PYEOF
grep -q 'XIAOMI_DESENHADOS=' "$IP" || { echo "2.02 pacote Xiaomi sumiu"; exit 1; }
grep -q '"xiaomi-desenhados"' "$IP" || { echo "2.02 valor xiaomi-desenhados sumiu"; exit 1; }
grep -q 'icones-xiaomi-desenhados.webp.b64' "$IP" || { echo "2.02 folha fora do IconPack"; exit 1; }
grep -q "sheet(XIAOMI_DESENHADOS)" "$IP" || { echo "2.02 Xiaomi sem preload"; exit 1; }
grep -q "XIAOMI_DESENHADOS" "$IP" || { echo "2.02 valid sem xiaomi-desenhados"; exit 1; }
grep -q "IconPack.XIAOMI_DESENHADOS" "$IPS" || { echo "2.02 Xiaomi fora da Loja"; exit 1; }
grep -q "Xiaomi Desenhados" "$IPS" || { echo "2.02 nome Xiaomi fora da Loja"; exit 1; }
grep -q "quatorze pacotes" "$IPS" || { echo "2.02 Loja sem pacotes"; exit 1; }
python3 - <<'PYEOF' || { echo "2.02 previa do Xiaomi sumiu"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java').read()
assert 'previewRow(h,sample,\n   IconPack.XIAOMI_DESENHADOS)' in s
for pack in ('PADRAO','VIDRO_PASTEL','RENASCIMENTO','AMOLED_NEON','NEUMORFICO_BRANCO','NEUMORFICO_PRETO_AZULADO'):
 assert 'IconPack.'+pack in s,pack
PYEOF
grep -q '"iconScale"' "$IPS" || { echo "2.02 tamanho fora do controle de sempre"; exit 1; }
if grep -q "setStroke\|GradientDrawable" "$IPS"; then echo "2.02 borda em volta do icone na Loja"; exit 1; fi
for f in icones-vidro-pastel icones-renascimento icones-amoled-neon icones-neumorfico-branco icones-neumorfico-preto-azulado; do test -f "app/src/main/assets/$f.webp.b64" || { echo "2.02 folha anterior apagada: $f"; exit 1; }; done
grep -q 'PADRAO="padrao"' "$IP" || { echo "2.02 padrao apagado"; exit 1; }
grep -q "glyphIcon" "$IC" || { echo "2.02 glifo padrao homogeneizado"; exit 1; }
grep -q "IconPack.art(t)" "$IC" || { echo "2.02 caminho unico sem pacote de arte"; exit 1; }
grep -q "IconPack.artCurrent" "$IC" || { echo "2.02 capa vazia/placeholder fora do Xiaomi"; exit 1; }
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.02 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.02 backup antigo quebrando pacote"; exit 1; }
grep -q '"2.02"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.02 Sobre sem a versao"; exit 1; }
grep -q "Xiaomi Desenhados" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.02 Ajuda sem Xiaomi"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 2.02"; exit 1; }
grep -q "executado na 2.02" PEDIDOS.md || { echo "PEDIDOS sem registro 2.02"; exit 1; }
echo "verificar: OK 2.02"

# 2.03 aprovado 2026-12-31 (amostra tecido/peso "isso
# exatamente isso", simbolo chapado simples, cava
# perceptivel no escuro): CORINGA TECIDO oitavo pacote
# adaptativo, troca com o tema ativo, sem placa/borda,
# sete anteriores preservados, backup.
for t in claro escuro renascimento usuario; do test -f "app/src/main/assets/icones-coringa-tecido-$t.webp.b64" || { echo "2.03 folha Coringa $t sumiu"; exit 1; }; done
python3 - <<'PYEOF' || { echo "2.03 folhas Coringa divergiram"; exit 1; }
import base64
for t in ('claro','escuro','renascimento','usuario'):
 data=base64.b64decode(open(f'app/src/main/assets/icones-coringa-tecido-{t}.webp.b64','rb').read())
 assert data[:4]==b'RIFF' and b'WEBP' in data[:16],t
 assert len(data)<800000,(t,len(data))
 assert data[12:16]==b'VP8X',t
 w=1+int.from_bytes(data[24:27],'little'); h=1+int.from_bytes(data[27:30],'little')
 assert (w,h)==(2048,1792),(t,w,h)
 assert data[20]&0x10,(t,"sem alfa")
PYEOF
grep -q 'CORINGA_TECIDO=' "$IP" || { echo "2.03 pacote Coringa sumiu"; exit 1; }
grep -q '"coringa-tecido"' "$IP" || { echo "2.03 valor coringa-tecido sumiu"; exit 1; }
grep -q 'CORINGA_TECIDO.equals(v)?CORINGA_TECIDO:foscoPack(v)?v:PADRAO' "$IP" || { echo "2.03 valid sem coringa"; exit 1; }
grep -q 'sheetKey' "$IP" || { echo "2.03 Coringa sem troca por tema"; exit 1; }
grep -q 'setMode' "$IP" || { echo "2.03 Coringa sem modo ativo"; exit 1; }
grep -q 'IconPack.setMode(mode)' app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "2.03 Theme nao informa o modo"; exit 1; }
grep -q 'sheet(CORINGA_TECIDO+"-"+ThemeModes.ESCURO)' "$IP" || { echo "2.03 Coringa escuro sem preload"; exit 1; }
grep -q "IconPack.CORINGA_TECIDO" "$IPS" || { echo "2.03 Coringa fora da Loja"; exit 1; }
grep -q "Coringa Tecido" "$IPS" || { echo "2.03 nome Coringa fora da Loja"; exit 1; }
grep -q "quatorze pacotes" "$IPS" || { echo "2.04 Loja sem quatorze pacotes"; exit 1; }
python3 - <<'PYEOF' || { echo "2.03 previa do Coringa sumiu"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java').read()
assert 'previewRow(h,sample,\n   IconPack.CORINGA_TECIDO)' in s
for pack in ('PADRAO','VIDRO_PASTEL','RENASCIMENTO','AMOLED_NEON','NEUMORFICO_BRANCO','NEUMORFICO_PRETO_AZULADO','XIAOMI_DESENHADOS'):
 assert 'IconPack.'+pack in s,pack
PYEOF
grep -q '"iconScale"' "$IPS" || { echo "2.03 tamanho fora do controle"; exit 1; }
if grep -q "setStroke\|GradientDrawable" "$IPS"; then echo "2.03 borda em volta do icone na Loja"; exit 1; fi
for f in icones-vidro-pastel icones-renascimento icones-amoled-neon icones-neumorfico-branco icones-neumorfico-preto-azulado icones-xiaomi-desenhados; do test -f "app/src/main/assets/$f.webp.b64" || { echo "2.03 folha anterior apagada: $f"; exit 1; }; done
grep -q 'PADRAO="padrao"' "$IP" || { echo "2.03 padrao apagado"; exit 1; }
grep -q "glyphIcon" "$IC" || { echo "2.03 glifo padrao homogeneizado"; exit 1; }
grep -q "IconPack.art(t)" "$IC" || { echo "2.03 caminho unico sem pacote"; exit 1; }
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.03 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.03 backup antigo quebrando"; exit 1; }
grep -q '"2.03"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.03 Sobre sem versao"; exit 1; }
grep -q "Coringa Tecido" app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.03 Ajuda sem Coringa"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "PEDIDOS sem Temas feito 2.03"; exit 1; }
grep -q "executado na 2.03" PEDIDOS.md || { echo "PEDIDOS sem registro 2.03"; exit 1; }
echo "verificar: OK 2.03"

# 2.04 Tecido Fosco: temas Claro/Escuro Fosco + 4 estilos x55 x2
for f in fundo-claro-fosco fundo-escuro-fosco; do test -f "app/src/main/assets/$f.webp.b64" || { echo "2.04 fundo fosco sumiu $f"; exit 1; }; done
for p in relevo-fosco estilo1-fosco estilo3-fosco coringa-fosco; do for t in claro escuro; do test -f "app/src/main/assets/icones-$p-$t.webp.b64" || { echo "2.04 folha $p $t sumiu"; exit 1; }; done; done
grep -q 'CLARO_FOSCO="claro-fosco"' app/src/main/java/com/victor/drawingv/core/ThemeModes.java || { echo "2.04 tema claro fosco sumiu"; exit 1; }
grep -q 'ESCURO_FOSCO="escuro-fosco"' app/src/main/java/com/victor/drawingv/core/ThemeModes.java || { echo "2.04 tema escuro fosco sumiu"; exit 1; }
grep -q 'Claro Fosco' app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.04 Claro Fosco fora Temas"; exit 1; }
grep -q 'Escuro Fosco' app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.04 Escuro Fosco fora Temas"; exit 1; }
grep -q 'RELEVO_FOSCO' "$IP" || { echo "2.04 relevo sumiu"; exit 1; }
grep -q '"2.04"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.04 Sobre sem versao"; exit 1; }
grep -q "executado na 2.04" PEDIDOS.md || { echo "PEDIDOS sem registro historico 2.04"; exit 1; }
echo "verificar: OK 2.04"

# 2.05 lote Tecido Fosco refeito na amostra aprovada por ele
# em 2026-12-31 (a 2.04 saiu enxuta: icone glossy por cima do
# tecido, Estilo 3 violeta, Coringa com placa, Escuro Fosco
# preto neutro, roxo vazando, entrada parcial, preload/Ajuda
# desatualizados): icone POR BAIXO do tecido 55x4 claro/escuro,
# grading fosco total sem roxo (branco frio / azul profundo,
# janelas/cartoes/acentos/textos no tecido), entrada estampa
# mesclada completa, preload fosco. Seis temas, doze pacotes.
# Versao 107 2.06 em todos os lugares do padrao do projeto:
grep -qx "109 2.08" tools/versao.txt || { echo "2.07 versao.txt fora de 108 2.07"; exit 1; }
grep -q "^# DRAWING V 2.08" README.md || { echo "2.07 README fora da versao"; exit 1; }
grep -q "Snapshot completo do app em \*\*2.08 / versionCode 109\*\*" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.07 LEIA-ME fora da versao"; exit 1; }
grep -q "base 2.08/109" PEDIDOS.md || { echo "2.07 PEDIDOS fora da base"; exit 1; }
grep -q '"2.05"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.05 Sobre sem versao"; exit 1; }
grep -q "Temas Fosco — feito (2.05)" PEDIDOS.md || { echo "2.05 PEDIDOS sem Temas Fosco feito"; exit 1; }
grep -q "executado na 2.05" PEDIDOS.md || { echo "2.05 PEDIDOS sem registro executado"; exit 1; }
grep -qi "por baixo do tecido" README.md || { echo "2.05 README sem o conceito aprovado"; exit 1; }
grep -qi "por baixo do tecido" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.05 LEIA-ME sem o conceito aprovado"; exit 1; }
if grep -q "gerados individualmente" README.md; then echo "2.05 README afirmando metodo nao confirmado"; exit 1; fi
# Ajuda: seis temas e doze pacotes, conceito aprovado, sem o
# texto velho de quatro temas/oito pacotes (so na Ajuda; o
# Sobre guarda o historico das versoes antigas como estava):
python3 - <<'PYEOF' || { echo "2.05 Ajuda fora de seis temas/quatorze pacotes fosco"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java',encoding='utf-8').read()
ajuda=s[s.index('public static View help'):s.index('public static View about')]
assert 'Quatro temas' not in ajuda and 'quatro temas' not in ajuda
for nome in ('Seis temas','quatorze pacotes','Claro Fosco','Escuro Fosco',
 'Relevo Fosco','Estilo 1 Fosco','Estilo 3 Fosco','Coringa Fosco',
 'por baixo do tecido','azul profundo','branco frio','estampa'):
 assert nome in ajuda,nome
PYEOF
# Temas/Loja: descricoes fosco coerentes com a arte nova,
# nada de Estilo 3 violeta:
grep -q "branco frio" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.05 Temas sem Claro Fosco branco frio"; exit 1; }
grep -q "azul profundo" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.05 Temas sem Escuro Fosco azul profundo"; exit 1; }
grep -q "por baixo do tecido" "$IPS" || { echo "2.05 Loja sem icone por baixo do tecido"; exit 1; }
grep -q "azul profundo" "$IPS" || { echo "2.05 Loja sem azul profundo"; exit 1; }
if grep -qi "violeta" "$IPS"; then echo "2.05 Loja com violeta (Estilo 3 velho)"; exit 1; fi
# Grading fosco total: paletas fosco referenciadas FORA da
# definicao (ThemeModes/ButtonColors/ThemeIdentity), e o
# caminho de cores dos botoes conhece o fosco (sem cair na
# paleta roxa do escuro comum):
python3 - <<'PYEOF' || { echo "2.05 paletas fosco definidas mas nao usadas no grading"; exit 1; }
base='app/src/main/java/com/victor/drawingv/core/'
txt=''.join(open(base+f,encoding='utf-8').read()
 for f in ('ThemeModes.java','ButtonColors.java','ThemeIdentity.java'))
assert txt.count('PALETTE_LIGHT_FOSCO')>=2,'PALETTE_LIGHT_FOSCO so na definicao'
assert txt.count('PALETTE_DARK_FOSCO')>=2,'PALETTE_DARK_FOSCO so na definicao'
PYEOF
grep -qi "fosco" app/src/main/java/com/victor/drawingv/core/ButtonColors.java || { echo "2.05 ButtonColors sem caminho fosco (roxo vaza)"; exit 1; }
# Preload fosco: claro-fosco E escuro-fosco preparados antes,
# junto do preload dos outros temas:
python3 - <<'PYEOF' || { echo "2.05 preload sem claro-fosco/escuro-fosco"; exit 1; }
ti=open('app/src/main/java/com/victor/drawingv/core/ThemeIdentity.java',encoding='utf-8').read()
ma=open('app/src/main/java/com/victor/drawingv/MainActivity.java',encoding='utf-8').read()
regiao=ti[ti.index('preloadBoth'):]
i=ma.find('void preloadBackgrounds')
if i>=0: regiao+=ma[i:i+2500]
assert ('CLARO_FOSCO' in regiao or 'claro-fosco' in regiao),'preload sem claro-fosco'
assert ('ESCURO_FOSCO' in regiao or 'escuro-fosco' in regiao),'preload sem escuro-fosco'
PYEOF
# Superficies no tecido: janela/cartao fosco tem ramo proprio
# em Ui/GlassPopup/PopupBackdrop (nao herda o roxo do escuro):
for f in Ui GlassPopup PopupBackdrop; do grep -q "t\.fosco\|_FOSCO\|foscoMode" "app/src/main/java/com/victor/drawingv/core/$f.java" || { echo "2.05 $f sem superficie fosco (janela/cartao roxo)"; exit 1; }; done
echo "verificar: OK 2.05"

# 2.06 lote aprovado por ele em 2026-12-31 (amostras
# conferidas sobre os dois fundos): Claro azul palido +
# Escuro teal escuro SEM tema novo (mesmos modos, seis
# temas, so fundo+grading), Gotas de Tinta adaptativo
# claro/escuro + Gradiente Pastel folha unica (4
# combinacoes com os fundos novos), migracao unica do
# pacote padrao. Quatorze pacotes.
# Versao 107 2.06 nos seis lugares do padrao do projeto:
grep -qx "109 2.08" tools/versao.txt || { echo "2.07 versao.txt fora de 108 2.07"; exit 1; }
grep -q "^# DRAWING V 2.08" README.md || { echo "2.07 README fora da versao"; exit 1; }
grep -q "Snapshot completo do app em \*\*2.08 / versionCode 109\*\*" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.07 LEIA-ME fora da versao"; exit 1; }
grep -q "base 2.08/109" PEDIDOS.md || { echo "2.07 PEDIDOS fora da base"; exit 1; }
grep -q '"2.06"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.06 Sobre sem versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "2.06 PEDIDOS sem Temas feito"; exit 1; }
grep -q "Temas Fosco — feito (2.05)" PEDIDOS.md || { echo "2.06 PEDIDOS perdeu Temas Fosco feito 2.05"; exit 1; }
grep -q "executado na 2.06" PEDIDOS.md || { echo "2.06 PEDIDOS sem registro executado"; exit 1; }
# Sem tema novo: claro/escuro seguem os mesmos modos.
grep -q 'CLARO="claro"' app/src/main/java/com/victor/drawingv/core/ThemeModes.java || { echo "2.06 modo claro mudou"; exit 1; }
grep -q 'ESCURO="escuro"' app/src/main/java/com/victor/drawingv/core/ThemeModes.java || { echo "2.06 modo escuro mudou"; exit 1; }
if grep -q "azul-palido\|teal-escuro" app/src/main/java/com/victor/drawingv/core/ThemeModes.java; then echo "2.06 tema novo criado (era so fundo+grading)"; exit 1; fi
# Fundos novos decodificam JPEG (claro 756x1344, escuro
# 697x1472), nos mesmos assets de sempre:
python3 - <<'PYEOF' || { echo "2.06 fundos claro/escuro nao decodificam JPEG"; exit 1; }
import base64
def jpeg_size(d):
 assert d[:2]==b'\xff\xd8' and d[-2:]==b'\xff\xd9','nao e JPEG'
 i=2
 while i<len(d)-9:
  assert d[i]==0xFF,'marcador JPEG quebrado'
  m=d[i+1]
  if m in (0xC0,0xC1,0xC2):
   h=int.from_bytes(d[i+5:i+7],'big'); w=int.from_bytes(d[i+7:i+9],'big')
   return w,h
  i+=2+int.from_bytes(d[i+2:i+4],'big')
 raise AssertionError('sem SOF')
for nome,esperado in (('fundo-claro',(756,1344)),('fundo-escuro',(697,1472))):
 d=base64.b64decode(open(f'app/src/main/assets/{nome}.jpg.b64','rb').read())
 assert 10000<len(d)<200000,(nome,len(d))
 assert jpeg_size(d)==esperado,(nome,jpeg_size(d))
PYEOF
# Grading novo presente nas constantes/superficies:
for hex in BG_LIGHT=0xFFE8EEF5 BG_DARK=0xFF0E1B20 SUB_LIGHT=0xFF33475E SUB_DARK=0xFFC7D8DC CARD_LIGHT=0xCCF4F8FB GLASS_LIGHT=0xB3EFF5FA CARD_DARK=0xCC162E36 GLASS_DARK=0xB3162E36 0xFF1D6FA5 0xFFC24F7C 0xFF0E7C6B 0xFF45C4B0 0xFF6FB7E8 0xFF9AD1C8; do grep -q "$hex" "$TI" || { echo "2.06 grading novo sem $hex"; exit 1; }; done
grep -q "TEXT_LIGHT=0xFF000000" "$TI" || { echo "2.06 texto claro deixou de ser preto"; exit 1; }
grep -q "TEXT_DARK=0xFFFFFFFF" "$TI" || { echo "2.06 texto escuro deixou de ser branco"; exit 1; }
for hex in 0xD9142E36 0xB30E1B20 0xB3DCE7F1; do grep -q "$hex" app/src/main/java/com/victor/drawingv/core/Ui.java || { echo "2.06 Ui sem $hex"; exit 1; }; done
for hex in 0xF2162E36 0xED0E1B20 0xF2E2EBF4; do grep -q "$hex" "$GP" || { echo "2.06 GlassPopup sem $hex"; exit 1; }; done
grep -q "BACKDROP_TINT_DARK=0x590E1B20" "$PB" || { echo "2.06 veu escuro teal sumiu"; exit 1; }
grep -q "BACKDROP_TINT_LIGHT=0x80E8EEF5" "$PB" || { echo "2.06 veu claro azul palido sumiu"; exit 1; }
grep -q "0x1D3A4A" app/src/main/java/com/victor/drawingv/core/Depth.java || { echo "2.06 Depth sem azul-ardosia"; exit 1; }
# Hex antigos ausentes das superficies/identidade (a
# lista de migracao do Theme.java e a unica excecao):
python3 - <<'PYEOF' || { echo "2.06 hex antigo vazando nas superficies"; exit 1; }
base='app/src/main/java/com/victor/drawingv/'
arquivos=('core/ThemeIdentity.java','core/Ui.java','core/GlassPopup.java',
 'core/PopupBackdrop.java','core/Depth.java','core/ButtonColors.java',
 'core/IconBackdrop.java','home/HomeComposite.java',
 'themes/ThemesScreen.java','themes/ThemeSections.java')
antigos=('FBF7FF','0D0218','3A2E4F','E4D8F5','FFFBFF','1D0A38','FDF4FF',
 '5B54D6','C24FA6','7C4DE0','B07CFF','C86BFF','7C8CFF','EFE6FF','2A1450')
for a in arquivos:
 s=open(base+a,encoding='utf-8').read().upper()
 for h in antigos: assert h not in s,(a,h)
# A lista antiga mora SO na migracao do Theme:
th=open(base+'core/Theme.java',encoding='utf-8').read()
for h in ('5B54D6','C24FA6','7C4DE0','B07CFF','C86BFF','7C8CFF'):
 assert h in th,h
PYEOF
# Cache do fundo antigo invalidado (stamp + composta),
# fosco preservado:
grep -q "tema:claro|g206" "$TI" || { echo "2.06 stamp claro sem |g206 (fundo antigo em disco)"; exit 1; }
grep -q "tema:escuro|g206" "$TI" || { echo "2.06 stamp escuro sem |g206 (fundo antigo em disco)"; exit 1; }
grep -q "|fundo=206" app/src/main/java/com/victor/drawingv/home/HomeComposite.java || { echo "2.06 composta sem |fundo=206"; exit 1; }
grep -q "|g205" "$TI" || { echo "2.06 stamp fosco |g205 sumiu"; exit 1; }
grep -q "|estampa=205" app/src/main/java/com/victor/drawingv/home/HomeComposite.java || { echo "2.06 estampa fosco sumiu da composta"; exit 1; }
grep -q "PopupBackdrop.tintFor(t)" app/src/main/java/com/victor/drawingv/core/IconBackdrop.java || { echo "2.06 IconBackdrop sem veu do tema ativo"; exit 1; }
# Acento antigo substituido so no Theme (sem tocar Store):
python3 - <<'PYEOF' || { echo "2.06 migracao de acento fora do lugar"; exit 1; }
th=open('app/src/main/java/com/victor/drawingv/core/Theme.java',encoding='utf-8').read()
assert 'oldAccent206(accent)' in th and 'oldAccent206(accent2)' in th
assert 'ThemeModes.CLARO.equals(mode)' in th and 'ThemeModes.ESCURO.equals(mode)' in th
PYEOF
# Folhas novas: WebP 2048x1792 com alfa, teto sao
# (gotas ~817KB cada, gradiente ~390KB):
for f in icones-gotas-tinta-claro icones-gotas-tinta-escuro icones-gradiente-pastel; do test -f "app/src/main/assets/$f.webp.b64" || { echo "2.06 folha $f sumiu"; exit 1; }; done
python3 - <<'PYEOF' || { echo "2.06 folhas gotas/gradiente divergiram"; exit 1; }
import base64
for nome,teto in (('icones-gotas-tinta-claro',900000),
 ('icones-gotas-tinta-escuro',900000),('icones-gradiente-pastel',500000)):
 data=base64.b64decode(open(f'app/src/main/assets/{nome}.webp.b64','rb').read())
 assert data[:4]==b'RIFF' and b'WEBP' in data[:16],nome
 assert 100000<len(data)<teto,(nome,len(data))
 assert data[12:16]==b'VP8X',nome
 w=1+int.from_bytes(data[24:27],'little'); h=1+int.from_bytes(data[27:30],'little')
 assert (w,h)==(2048,1792),(nome,w,h)
 assert data[20]&0x10,(nome,"sem alfa")
PYEOF
# Pacotes novos: valores, valid, sheetKey/assetFor/preload:
grep -q 'GOTAS_TINTA="gotas-tinta"' "$IP" || { echo "2.06 valor gotas-tinta sumiu"; exit 1; }
grep -q '"gradiente-pastel"' "$IP" || { echo "2.06 valor gradiente-pastel sumiu"; exit 1; }
grep -q 'GOTAS_TINTA.equals(v)?GOTAS_TINTA' "$IP" || { echo "2.06 valid sem gotas-tinta"; exit 1; }
grep -q 'GRADIENTE_PASTEL.equals(v)?GRADIENTE_PASTEL' "$IP" || { echo "2.06 valid sem gradiente-pastel"; exit 1; }
grep -q 'CORINGA_TECIDO.equals(v)?CORINGA_TECIDO:foscoPack(v)?v:PADRAO' "$IP" || { echo "2.06 cauda do valid 2.03 quebrada"; exit 1; }
grep -q 'setDarkTheme' "$IP" || { echo "2.06 IconPack sem setDarkTheme"; exit 1; }
grep -q 'IconPack.setDarkTheme(dark)' app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "2.06 Theme nao informa a claridade"; exit 1; }
grep -q 'IconPack.setMode(mode)' app/src/main/java/com/victor/drawingv/core/Theme.java || { echo "2.06 setMode removido (Coringa quebra)"; exit 1; }
python3 - <<'PYEOF' || { echo "2.06 sheetKey/assetFor/preload fora do combinado"; exit 1; }
ip=open('app/src/main/java/com/victor/drawingv/core/IconPack.java',encoding='utf-8').read()
sk=ip[ip.index('static String sheetKey'):ip.index('public static boolean pastelCurrent')]
for trecho in ('GOTAS_TINTA.equals(pack)','ThemeModes.ESCURO.equals(currentMode)',
 'ThemeModes.ESCURO_FOSCO.equals(currentMode)','ThemeModes.RENASCIMENTO.equals(currentMode)',
 'ThemeModes.USUARIO.equals(currentMode)&&currentDark','GOTAS_TINTA+"-"'):
 assert trecho in sk,trecho
assert 'GRADIENTE_PASTEL' not in sk,'gradiente ganhou variante no sheetKey'
for trecho in ('pack.startsWith(GOTAS_TINTA+"-")','GRADIENTE_PASTEL.equals(pack)',
 'sheetAsset(pack)','"icones-"+pack+".webp.b64"',
 'sheet(GOTAS_TINTA+"-claro")','sheet(GOTAS_TINTA+"-escuro")','sheet(GRADIENTE_PASTEL)'):
 assert trecho in ip,trecho
PYEOF
# Loja: tiles 12/13, previa, nomes, quatorze pacotes:
python3 - <<'PYEOF' || { echo "2.06 Loja sem gotas/gradiente/quatorze"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java',encoding='utf-8').read()
for trecho in ('IconPack.GOTAS_TINTA.equals(active),12','IconPack.GRADIENTE_PASTEL.equals(active),13',
 'previewRow(h,sample,IconPack.GOTAS_TINTA)','previewRow(h,sample,IconPack.GRADIENTE_PASTEL)',
 '"Gotas de Tinta"','"Gradiente Pastel"','quatorze pacotes','4 ','combina'):
 assert trecho in s,trecho
assert 'doze pacotes' not in s
PYEOF
# Textos: Temas/secoes/profundidade/Ajuda nas descricoes novas:
grep -q "azul pálido" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.06 Temas sem Claro azul palido"; exit 1; }
grep -q "teal escuro" app/src/main/java/com/victor/drawingv/themes/ThemesScreen.java || { echo "2.06 Temas sem Escuro teal"; exit 1; }
grep -q "Claro (azul pálido)" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "2.06 rotulo claro sumiu"; exit 1; }
grep -q "Escuro (teal escuro)" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "2.06 rotulo escuro sumiu"; exit 1; }
grep -q "Seis temas" app/src/main/java/com/victor/drawingv/themes/ThemeSections.java || { echo "2.06 subtitulo sem seis temas"; exit 1; }
grep -q "nos seis temas" app/src/main/java/com/victor/drawingv/themes/DepthSettings.java || { echo "2.06 profundidade sem seis temas"; exit 1; }
python3 - <<'PYEOF' || { echo "2.06 Ajuda fora das descricoes novas"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java',encoding='utf-8').read()
ajuda=s[s.index('public static View help'):s.index('public static View about')]
for nome in ('Seis temas','quatorze pacotes','azul pálido','teal escuro',
 'Gotas de Tinta','Gradiente Pastel','4 combinações','adaptativo'):
 assert nome in ajuda,nome
for velho in ('doze pacotes','roxo profundo sobre preto','rosa e azul-violeta'):
 assert velho not in ajuda,velho
PYEOF
# Migracao unica do pacote padrao (quem nunca escolheu
# ganha gotas; quem escolheu, inclusive Padrao, fica):
python3 - <<'PYEOF' || { echo "2.06 migracao iconPackV206 quebrada"; exit 1; }
th=open('app/src/main/java/com/victor/drawingv/core/Theme.java',encoding='utf-8').read()
i=th.index('iconPackV206')
regiao=th[max(0,i-400):i+400]
assert '!st.p.contains(IconPack.KEY)' in regiao,'migracao sem contains'
assert 'st.putS(IconPack.KEY,IconPack.GOTAS_TINTA)' in regiao,'migracao sem gravar gotas'
assert 'st.putB("iconPackV206",true)' in regiao,'migracao sem flag'
assert th.index('iconPackV206')<th.index('iconPack=IconPack.valid'),'migracao depois da leitura do pacote'
PYEOF
# Backup sem mudanca de codigo: mesma chave validada ja
# cobre os valores novos via IconPack.valid:
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.06 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.06 backup antigo quebrando"; exit 1; }
# Docs registram o lote e o "nao volte":
grep -qi "gotas de tinta" README.md || { echo "2.06 README sem Gotas"; exit 1; }
grep -qi "gradiente pastel" README.md || { echo "2.06 README sem Gradiente"; exit 1; }
grep -q "Não volte" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.06 LEIA-ME sem nao volte"; exit 1; }
grep -q "quatorze pacotes" ARQUITETURA.md || { echo "2.06 ARQUITETURA sem quatorze pacotes"; exit 1; }
grep -q "azul pálido" ARQUITETURA.md || { echo "2.06 ARQUITETURA sem Claro azul palido"; exit 1; }
echo "verificar: OK 2.06"

# 2.07 SO TEXTO (aprovado por ele): 15a opcao em Temas >
# Icones desativa os icones e redesenha o app inteiro so
# com textos a esquerda; flutuante mapeado pagina a
# pagina; sem folha decodificada neste modo.
grep -qx "109 2.08" tools/versao.txt || { echo "2.07 versao.txt fora de 108 2.07"; exit 1; }
grep -q "^# DRAWING V 2.08" README.md || { echo "2.07 README fora da versao"; exit 1; }
grep -q "Snapshot completo do app em \*\*2.08 / versionCode 109\*\*" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.07 LEIA-ME fora da versao"; exit 1; }
grep -q "base 2.08/109" PEDIDOS.md || { echo "2.07 PEDIDOS fora da base"; exit 1; }
grep -q '"2.07"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.07 Sobre sem versao"; exit 1; }
grep -q "Temas — feito (2.08)" PEDIDOS.md || { echo "2.07 PEDIDOS sem Temas feito"; exit 1; }
grep -q "executado na 2.07" PEDIDOS.md || { echo "2.07 PEDIDOS sem registro executado"; exit 1; }
# Valor novo validado na mesma chave; desconhecido cai
# no Padrao (cauda do valid intacta); art exclui:
grep -q 'SO_TEXTO="so-texto"' "$IP" || { echo "2.07 valor so-texto sumiu"; exit 1; }
grep -q 'SO_TEXTO.equals(v)?SO_TEXTO' "$IP" || { echo "2.07 valid sem so-texto"; exit 1; }
grep -q 'CORINGA_TECIDO.equals(v)?CORINGA_TECIDO:foscoPack(v)?v:PADRAO' "$IP" || { echo "2.07 cauda do valid quebrada (desconhecido nao cai no Padrao)"; exit 1; }
python3 - <<'PYEOF' || { echo "2.07 art/folha fora do combinado"; exit 1; }
ip=open('app/src/main/java/com/victor/drawingv/core/IconPack.java',encoding='utf-8').read()
assert '!SO_TEXTO.equals(valid(t.iconPack))' in ip,'art nao exclui So Texto'
assert '!SO_TEXTO.equals(current)' in ip,'artCurrent nao exclui So Texto'
assert 'if(PADRAO.equals(p)||SO_TEXTO.equals(p))return null;' in ip,'sheet decodifica no So Texto'
assert 'if(SO_TEXTO.equals(valid(pack)))return null;' in ip,'drawable sem guarda So Texto'
assert '!SO_TEXTO.equals(active)' in ip,'preload decodifica folha do So Texto'
assert 'public static boolean textOnly(Theme t)' in ip,'sem textOnly(Theme)'
assert 'public static boolean textOnlyCurrent()' in ip,'sem textOnlyCurrent'
# Nenhuma folha/asset novo p/ o So Texto:
import os
assert not [f for f in os.listdir('app/src/main/assets') if 'so-texto' in f],'asset so-texto criado'
ma=open('app/src/main/java/com/victor/drawingv/MainActivity.java',encoding='utf-8').read()
assert 'if(IconPack.art(theme))IconPack.preload(this);' in ma,'preload da abertura sem trava art()'
PYEOF
# Caminho unico de texto: tile/menuTile, pill, grades,
# janela de opcoes (segurar) em lista de textos:
python3 - <<'PYEOF' || { echo "2.07 caminho de texto quebrado"; exit 1; }
ic=open('app/src/main/java/com/victor/drawingv/core/Icons.java',encoding='utf-8').read()
assert 'public static LinearLayout textRow' in ic,'sem Icons.textRow'
assert 'if(IconPack.textOnly(t))return textRow(ctx,t,label,idx,cb);' in ic,'tile/menuTile nao viram texto'
assert 'TEXT_ONLY_TAG' in ic,'sem marca da linha de texto'
assert 'if(IconPack.textOnly(t))return null;' in ic,'iconFor nao devolve null no So Texto'
assert 'PinterestMenu.row' in ic,'caminho Pinterest dos pacotes sumiu'
pm=open('app/src/main/java/com/victor/drawingv/core/PinterestMenu.java',encoding='utf-8').read()
assert 'Icons.iconFor(label,glyph,idx,t)' in pm,'PinterestMenu sem iconFor'
assert 'Icons.textRow(ctx,t,label,idx,cb)' in pm,'PinterestMenu sem linha de texto'
ui=open('app/src/main/java/com/victor/drawingv/core/Ui.java',encoding='utf-8').read()
assert 'Gravity.START|Gravity.CENTER_VERTICAL' in ui,'pill nao vai p/ esquerda'
assert 'v.getTag(Icons.TEXT_ONLY_TAG)' in ui,'grid nao colapsa so linhas de texto'
gp=open('app/src/main/java/com/victor/drawingv/core/GlassPopup.java',encoding='utf-8').read()
assert 'POPUP_GRID_COLS=3' in gp and 'POPUP_GRID_ROWS=3' in gp,'grade 3x3 dos pacotes sumiu'
assert 'final int cols=textOnly?1:POPUP_GRID_COLS;' in gp,'janela nao vira 1 coluna no So Texto'
assert 'IconPack.displayLabel(items[i],t)' in gp,'janela nao limpa glifo no So Texto'
th=open('app/src/main/java/com/victor/drawingv/core/Theme.java',encoding='utf-8').read()
assert 'public boolean textOnly()' in th,'Theme sem textOnly()'
assert 'menuCols(){if(textOnly())return 1;' in th,'menuCols nao e 1 no So Texto'
assert 'iconPackV206' in th,'migracao iconPackV206 sumiu'
PYEOF
# Flutuante mapeado: Funcoes/Extras, some onde outro
# caminho basta, Extras sem duplicados:
python3 - <<'PYEOF' || { echo "2.07 flutuante fora do mapeamento"; exit 1; }
ma=open('app/src/main/java/com/victor/drawingv/MainActivity.java',encoding='utf-8').read()
assert 'fabLabel.setText(home?"Funções":"Extras")' in ma,'flutuante nao vira Funcoes/Extras'
assert 'if(home||essential)plusFab.setVisibility(View.VISIBLE);' in ma,'flutuante nao respeita acesso unico'
assert 'plusFab.setVisibility(View.GONE);' in ma,'flutuante nao some onde outro caminho basta'
assert 'if(!theme.textOnly()||!o.dupTextOnly)opts.add(o);' in ma,'Extras repete duplicado'
assert 'fab("＋"' in ma,'botao + dos pacotes sumiu'
assert 'Icons.icon(glyph,idx,theme)' in ma,'icone do + dos pacotes sumiu'
po=open('app/src/main/java/com/victor/drawingv/core/PlusOption.java',encoding='utf-8').read()
assert 'public PlusOption dup()' in po,'sem marcador dup()'
# Paginas onde o flutuante sai (todas as extras dup):
for arq in ('backup/BackupScreen.java','folders/ViewerScreen.java',
 'extras/MuseumScreen.java','profile/StudyStatsScreen.java',
 'themes/ThemesScreen.java','themes/IconPackSettings.java',
 'themes/MenuLayout.java','themes/AnimSpeed.java',
 'themes/DepthSettings.java','themes/PopupBlurSettings.java',
 'themes/AppPaletteSettings.java','themes/ButtonColorSettings.java',
 'themes/FolderLayout.java','themes/Fonts.java',
 'themes/HomeCoverSettings.java','themes/HomeLowerImage.java',
 'themes/ProfilePhotoSettings.java','themes/UserThemeSettings.java',
 'themes/ThemeSections.java'):
 s=open('app/src/main/java/com/victor/drawingv/'+arq,encoding='utf-8').read()
 assert '.dup()' in s,arq+' sem dup()'
# Acesso unico continua sem dup (amostra representativa):
for arq,trecho in (
 ('folders/FoldersScreen.java','new PlusOption("Nova pasta"'),
 ('board/BoardScreen.java','new PlusOption("Nova prancheta"'),
 ('books/BooksScreen.java','new PlusOption("Trocar pasta de PDFs'),
 ('colors/ColorsScreen.java','PlusOption.page("Paletas salvas"'),
 ('sites/SitesScreen.java','new PlusOption("Salvar site"'),
 ('profile/ProfileScreen.java','PlusOption.page("Estatísticas de estudo"')):
 s=open('app/src/main/java/com/victor/drawingv/'+arq,encoding='utf-8').read()
 i=s.index(trecho)
 assert '.dup()' not in s[i:s.index('),\n',i)],arq+' acesso unico marcado dup'
PYEOF
# Capas/placeholder sem icone, foto intacta:
python3 - <<'PYEOF' || { echo "2.07 capa/placeholder fora do combinado"; exit 1; }
cm=open('app/src/main/java/com/victor/drawingv/folders/CoverMosaic.java',encoding='utf-8').read()
assert 'imgs.isEmpty()&&t.textOnly()' in cm,'capa vazia sem ramo So Texto'
assert 'Depth.card(box,t,radius,round)' in cm,'mosaico com foto quebrado'
bk=open('app/src/main/java/com/victor/drawingv/books/BooksScreen.java',encoding='utf-8').read()
assert 'if(t.textOnly()){' in bk and 'placeholder de icone' in bk,'livro sem nome no lugar do placeholder'
ss=open('app/src/main/java/com/victor/drawingv/sites/SitesScreen.java',encoding='utf-8').read()
assert 'else if(t.textOnly()){' in ss,'site sem snapshot sem ramo So Texto'
assert 'ensureContentThumb(h,u,bg,ph)' in ss,'snapshot nao cobre o texto'
PYEOF
# Loja: 15a opcao + previa de texto, quatorze previas:
python3 - <<'PYEOF' || { echo "2.07 Loja sem 15a opcao/previa texto"; exit 1; }
ips=open('app/src/main/java/com/victor/drawingv/themes/IconPackSettings.java',encoding='utf-8').read()
assert 'packTile(h,IconPack.SO_TEXTO,"Só Texto"' in ips,'sem tile So Texto'
assert ',14))' in ips,'So Texto nao e a 15a opcao (idx 14)'
assert 'textPreview(h,sample)' in ips,'sem previa de texto'
assert 'quatorze pacotes' in ips,'Loja perdeu quatorze pacotes'
assert ips.count('previewRow(h,sample')>=14,'previa de pacote sumiu'
assert 'setStroke' not in ips and 'GradientDrawable' not in ips,'borda/tile na Loja'
PYEOF
# Backup/migracao/Ajuda/docs:
grep -q "root.put(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.07 backup sem pacote validado"; exit 1; }
grep -q "if(r.has(IconPack.KEY))st.putS(IconPack.KEY,IconPack.valid" app/src/main/java/com/victor/drawingv/backup/BackupUtil.java || { echo "2.07 backup antigo quebrando"; exit 1; }
python3 - <<'PYEOF' || { echo "2.07 Ajuda fora do So Texto"; exit 1; }
s=open('app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java',encoding='utf-8').read()
ajuda=s[s.index('public static View help'):s.index('public static View about')]
for nome in ('Seis temas','quatorze pacotes','Só Texto','Extras',
 '15ª opção','azul pálido','teal escuro','Gotas de Tinta',
 'Gradiente Pastel','4 combinações'):
 assert nome in ajuda,nome
assert 'doze pacotes' not in ajuda,'doze pacotes voltou'
PYEOF
grep -qi "so texto" README.md || { echo "2.07 README sem So Texto"; exit 1; }
grep -q "Só Texto" LEIA-ME-PARA-OUTRA-IA.md || { echo "2.07 LEIA-ME sem So Texto"; exit 1; }
grep -q "Só Texto" ARQUITETURA.md || { echo "2.07 ARQUITETURA sem So Texto"; exit 1; }
grep -q "quatorze pacotes" ARQUITETURA.md || { echo "2.07 ARQUITETURA sem quatorze pacotes"; exit 1; }
# 2.08 SO TEXTO grupos nomeados + fio 1px (aprovado 2027-01-02):
grep -qx "109 2.08" tools/versao.txt || { echo "2.08 versao.txt fora"; exit 1; }
grep -q '"2.08"' app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java || { echo "2.08 Sobre sem versao"; exit 1; }
grep -q "executado na 2.08" PEDIDOS.md || { echo "2.08 PEDIDOS sem registro"; exit 1; }
python3 - <<'PYEOF' || { echo "2.08 grupos/fio fora do combinado"; exit 1; }
ui=open('app/src/main/java/com/victor/drawingv/core/Ui.java',encoding='utf-8').read()
assert 'groupLine' in ui and 'groupHeader' in ui,'sem caminho unico de grupo'
assert 'MATCH_PARENT,1); // 1px' in ui,'fio nao e 1px'
assert 'IconPack.textOnly(t)' in ui.split('groupHeader')[1][:400],'fio fora do So Texto'
pm=open('app/src/main/java/com/victor/drawingv/core/PinterestMenu.java',encoding='utf-8').read()
assert 'Ui.groupHeader' in pm,'section sem grupo nomeado/fio'
ic=open('app/src/main/java/com/victor/drawingv/core/Icons.java',encoding='utf-8').read()
assert 'a11y?140:104' in ic,'linha de texto nao juntinha'
gp=open('app/src/main/java/com/victor/drawingv/core/GlassPopup.java',encoding='utf-8').read()
assert 'a11y?140:104' in gp,'celula de janela nao juntinha'
import glob
n=sum(open(f,encoding='utf-8').read().count('Ui.groupHeader')
 for f in glob.glob('app/src/main/java/com/victor/drawingv/**/*.java',recursive=True))
assert n>=20,'cabecalhos de grupo nao total: %d'%n
aj=open('app/src/main/java/com/victor/drawingv/extras/ExtraScreens.java',encoding='utf-8').read()
assert 'fio difuso de 1px' in aj,'Ajuda sem fio de grupo'
PYEOF
echo "verificar: OK 2.08"
