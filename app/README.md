# Estante — app (direção C · Prisma)

App funcional em um único arquivo. Abra `index.html` no navegador (melhor em janela
estreita ou no celular). Não precisa de build, servidor ou dependência.

## O que já funciona

- **Telas**: Início (estante), Leitura, Buscar, Trechos, Seu ritmo e Ajustes.
- **5 idiomas**: English, Português (BR), Português (PT), Español e Français.
  A interface inteira é traduzida e a busca de livros prioriza o idioma escolhido
  (`i18n.js`, com o texto em pt-BR como chave).
- **Biblioteca**:
  - Estante, capas em leque e card "Continuar" alimentados pelos livros reais,
    com **progresso salvo por livro** (volta na página em que parou).
  - **5 livros de domínio público** já na estante (Machado, Camões, Austen,
    Cervantes, Hugo) com capítulos e trechos de abertura reais.
  - **Importar EPUB** pelo seletor do sistema (SAF).
  - **Buscar livros de domínio público** (Project Gutenberg/Gutendex): pesquisa
    por título/autor, prioriza o idioma, baixa e abre o EPUB no aparelho.
  - **Toque longo** num livro → "Sobre este livro": capa, autor, capítulos,
    progresso, descrição, **Encontrar este livro** (Open Library) e **Remover**.
- **Leitor paginado** (sem scroll):
  - Mede o texto e distribui em páginas exatas; **parágrafo que não cabe vai
    inteiro para a página seguinte** e frases nunca são cortadas no meio.
  - **Capítulos começam em página nova**; o título do capítulo aparece no topo.
  - **Índice** (toque no título do capítulo): lista de capítulos com a página
    onde começam + aba **Marcadores**.
  - **Marcador**: o botão da barra salva/remove o marcador da página atual e o
    índice permite voltar a ele; tudo fica persistido.
  - Rebalanceia o fim do texto para não sobrar uma margem larga na última página.
  - **Virada com movimento AI Era**: a página entra deslizando com mola, a
    varredura de energia do tema cruza a tela e o papel envelhece (Pergaminho).
  - **Modo rolagem** alternativo, **modo foco** (tela cheia, menus no meio),
    navegação por bordas, botões e teclado, repaginação automática.
- **6 temas de app** trocáveis em Ajustes, salvos entre sessões:
  `Prisma`, `Aurora`, `Afterglow`, `OLED`, `Pergaminho` e `Revista`.
  - **Elemento energizante em todos os temas** (`--en-*`: aurora, núcleo, anel).
  - **Pergaminho envelhece a cada página**; **Revista** tem cara de magazine
    (risograph, sombras duras, ritmo acelerado).
- **Ajustes de leitura só dentro do leitor** (painel "Aparência", visual AI Era):
  6 estilos de leitura + "Tema do app", 5 fontes (Literata, Newsreader, Lora,
  Sans, Atkinson), espaçamento e texto de 85% a 200% (sem perder texto).
- **Cronômetro de leitura**, meta diária, 20-20-20, ticker pausável.
- Acessível: foco visível, rótulos ARIA, `prefers-reduced-motion` respeitado,
  contraste conferido nos 6 temas.

## O que é simulado

Os trechos, o ritmo da semana e a sequência são dados de exemplo (o tempo de
leitura é real). Os 5 livros semeados são **trechos de abertura** de obras em
domínio público — para o livro completo, use "Buscar livros" (Gutendex/Gutenberg).
Ainda não há: TTS, recap por IA, capa extraída do EPUB (a capa usa gradiente),
DRM/PDF ou sincronização em nuvem. Gravados em `localStorage`: tema, idioma,
fonte, estilo, espaçamento, tamanho, meta, segundos por dia, modo de virada,
modo foco, progresso por livro, marcadores e os livros da estante.

## APK

`dist/Estante-0.3.apk` (minSdk 26) — leitor paginado, capítulos, índice,
marcadores, 5 idiomas, busca de domínio público (precisa de internet), toque
longo com "Sobre este livro", remover livros, temas Pergaminho/Revista,
timer e importação de EPUB. Instale com
`adb install -r "dist\Estante-0.3.apk"`.
É uma `WebView` (servida de `https://estante.local/` por interceptação) com
`index.html`, `i18n.js`, `library.js` e as fontes em `assets/`; o código Android
está em `android/src` (`MainActivity.java` + `Epub.java`, com ponte de rede
para busca/download e permissão de INTERNET).

Para gerar de novo: `powershell -File android\build.ps1` (aapt2 + javac + d8 +
apksigner, sem Gradle; precisa do SDK em `%LOCALAPPDATA%\Temp\opencode\sdk`).

## Portar para Android

Os tokens de cor estão todos no topo do `<style>` (`:root`, `[data-theme="..."]`,
`.screen.read[data-rstyle="..."]` e `[data-rsp="..."]`). Cada tema vira um
`ColorScheme`/`ExtendedColors` do Compose e cada tela vira um `@Composable`.
A paginação pode virar `TextMeasurer` + `LazyColumn` por página; no aparelho,
troque `backdrop-filter` e as bolhas animadas por um gradiente estático em
bitmap; deixe a animação só no anel, no fogo, nas barras e na virada de página.
