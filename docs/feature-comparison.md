# Estante × Shelfish 0.2.0 — comparação de engine e funcionalidades

Data: 08/12/2026
Base: `docs/reader-engine-spec.md` (engenharia reversa do APK `app.reference` 0.2.0), código da Estante em `estante-android/` e protótipo visual em `app/index.html`.
Status da Estante: **0.1.6**.

## Resumo executivo

A Estante já é **superior** em descoberta de livros (Project Gutenberg), detecção explícita de DRM, paginação por linha, amplitude de temas/leitura e metas com páginas do ano. O Shelfish ainda ganha em **metadados automáticos**, **TTS**, **recap on-device**, **seleção/highlights com repetição espaçada** e na arquitetura de persistência (texto do livro fora do `state.json`).

Nesta versão a Estante fecha lacunas de uso real:

- virada de página com **canto dobrado/foleado** e próxima página aparecendo atrás;
- **numeração de página** no rodapé;
- botão de **guardar trecho da página** (a aba Trechos deixa de ficar inacessível);
- **abrir EPUB por “abrir com”/share intent**;
- tag de **livros lidos** acima da meta anual no Seu ritmo;
- superfície AI Era mais coerente (borda especular, dock em cápsula, pulso calmo, easings assimétricos);
- correção do flag `finished` que podia ser desmarcado ao sair da última página.

## Matriz

| Capacidade | Shelfish 0.2.0 | Estante 0.1.6 | Leitura |
|---|---|---|---|
| Importar por SAF | Não (só `VIEW content://`) | Sim (`OpenDocument`) | Estante à frente |
| Abrir EPUB por “abrir com” | Sim | Sim (novo intent-filter) | Paridade |
| Parser EPUB 2/3 | OPF/spine/TOC nav/NCX | OPF/spine/TOC nav/NCX | Paridade; falta dividir capítulo por âncora |
| Heading/Quote/Image e inline | Sim | Parcial (Heading/Body; sem imagem/ênfase) | Shelfish à frente |
| Capa local | Fallback + JPEG 700 px | Fallback + JPEG 900 px | Estante à frente |
| DRM | Não detecta; falha genérica | Detecta LCP/ADEPT com mensagem | Estante à frente |
| Paginação | Medição por linha; capítulo atual primeiro; todos em paralelo | Medição por linha, viúvas/órfãos; só capítulo atual | Estante na qualidade; Shelfish no total |
| Progresso/retomada | Capítulo + offset de caractere | Capítulo + offset de caractere | Paridade |
| Livro concluído | Marca na última página e não desmarca | Marca na última página e mantém `finishedAt` | Paridade (corrigido) |
| Página x/y e restantes | “N pages left in chapter” | `x / y` no rodapé | Paridade funcional |
| Virada de página | Compose Pager (sem curl) | Pager + canto dobrado com próxima página atrás | **Estante à frente** |
| Prateleira 3D | Lombada desenhada por fórmula | Mesma fórmula + capas em leque | Estante à frente |
| Ordenação/Continue | `max(lastOpenedAt, addedAt)` | `lastId` + progresso | Pequena diferença |
| Busca de livros | Não existe | Gutendex + fallback Gutenberg | **Estante à frente** |
| Metadados automáticos | Open Library + Google Books, auto-match, capa, descrição | Ausente; “Encontrar” abre o navegador | **Shelfish à frente** |
| Seleção/highlights | Arrasto + sheet + SRS | Sem seleção; bookmark e trecho da página | Shelfish à frente |
| Trechos | Cards PNG, share, recall SRS | Lista, copiar, compartilhar texto; criação pela página | Parcial |
| TTS/read aloud | Vozes IA + sistema, destaque, shake | Ausente | Shelfish à frente |
| Recap IA | ML Kit GenAI + cache + fallback | Ausente | Shelfish à frente |
| Metas/streak | Minutos por dia, `goalByDay`, celebração | Minutos, páginas/ano, meta de livros, heatmap | Estante à frente em metas |
| Temas | 6 estilos de leitura | 6 temas de app/leitor + atmosfera + fonte | Estante à frente |
| Acessibilidade | `fontSp` até 30 | 85–200%, Atkinson, foco, brilho | Estante à frente; falta reduzir movimento |
| Persistência | Texto fora do estado; epub em `books/` | Texto dentro do `state.json` + epub duplicado | **Shelfish à frente** |
| Backup/transferência | Device-transfer inclui arquivos | `allowBackup=false` | Shelfish à frente (transferência) |

## Evidência do Shelfish sobre page curl

A busca em `C:\tmp\opencode\jadx_src` por `PageTurn`, `curl`, `fold`, `peel`, `pager`, `zm0` e `mn` encontrou apenas:

- `hh2.java:547`: limpeza de URL de capa do Google Books (`&edge=curl`), não é efeito de página;
- `xa1.java:1087`: `compose:pager:cache_window:keepAroundItems`, confirmando o Pager do Compose;
- `docs/reader-engine-spec.md`: “Reader … pager horizontal”.

O Shelfish **não tem** virada com papel/curl. O efeito da Estante é original. O texto “Pages that turn like paper…” não corresponde ao APK 0.2.0 analisado; o protótipo web usa slide + escala + fade (`pageInFwd`/`pageInBack`).

## Referência visual do APK 0.3 (WebView/protótipo)

O `dist/Estante-0.3.apk` é um wrapper WebView de `app/index.html`. A sensação mais “polida” vem do protótipo CSS, não de uma engine diferente:

- fundo com lavagem lavanda/rosa e app em cartão arredondado;
- capas com sombra forte e leque mais dramático;
- dock flutuante em cápsula com ícone selecionado em gradiente;
- tipografia Google Sans e ícones Material Symbols;
- transição de página `pageInFwd`/`pageInBack`: slide de 16%, escala 0.985 e fade em 0.5 s com mola;
- fogo em emoji no streak.

Nesta versão foram trazidos o **dock em cápsula**, as **sombras de capa**, a **borda especular**, o **pulso calmo** e os **easings assimétricos**. Mantivemos os **objetos de streak por tema** (pedido posterior) em vez do emoji, e trocamos o slide do protótipo pelo **foleado de canto** (o APK 0.3 não tem curl). O título “A sua biblioteca” ficou como “Sua biblioteca” porque o i18n existente traduz “Sua” em cinco idiomas; mudar a chave exigiria traduzir todas as línguas.

| Protótipo 0.3 · Home | Protótipo 0.3 · Leitor |
|---|---|
| ![Home do protótipo 0.3](screenshots/legacy_home.jpg) | ![Leitor do protótipo 0.3](screenshots/legacy_reader.jpg) |

## O que foi implementado agora

1. **Curl no canto**: arraste o canto inferior direito; a próxima página é desenhada com fundo opaco na área revelada, o verso do papel cobre a dobra e a sombra acompanha a curva. O progresso é lido na fase de desenho (sem recompor a página a cada frame) e a página atual continua no pager por baixo.
2. **Página base congelada**: a página usada no overlay é fixada no início do gesto; paginação/tamanho/tema que mudam durante o gesto resetam o estado.
3. **Rodapé**: “PÁGINA x DE y” com fio de energia.
4. **Trechos acessível**: o quarto botão do leitor guarda a página atual como trecho (o quarto botão antes era “sair”; a seta de voltar continua saindo).
5. **Share intent**: `VIEW` + `content` + `application/epub+zip`, `singleTop`, `onNewIntent`.
6. **Seu ritmo**: tag “N lidos” acima do contador e da meta anual.
7. **AI Era**: borda especular nos cartões, dock em cápsula, pulso calmo na busca, easings assimétricos, foco luminoso no campo de busca.
8. **Finished estável**: uma vez concluído, o livro não volta a “não concluído”.

## Próximos gaps (ordem recomendada)

1. **Persistência**: tirar o texto dos livros do `state.json`, gravar só metadados/progresso e reabrir o epub; save atômico sem janela de `delete()` e com debounce.
2. **Metadados + capa**: Open Library/Google Books com sheet de confirmação e auto-match; capa remota em `covers/`.
3. **Seleção/highlights**: seleção por arrasto, sheet de ação e SRS `box 0..6` (os campos já existem no modelo).
4. **TTS**: começar pelo `TextToSpeech` do sistema, destaque por sentença e troca de página; vozes IA depois.
5. **Recap on-device**: ML Kit GenAI, excerpt 6000→3000→1500, cache SHA-256.
6. **Backup/transferência**: `allowBackup` com exclusão de nuvem e inclusão de device-transfer.

## Verificação

- `compileDebugKotlin`, `testDebugUnitTest` (stats e geometria do curl) e `assembleDebug` devem passar.
- Prévia visual do curl em `ReaderPreviews.kt` (`ReaderCurlPreview`) e do leitor com rodapé.
- Sem aparelho/emulador neste ambiente; a animação e o gesto precisam de calibração em hardware.
