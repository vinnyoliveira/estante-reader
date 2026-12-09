# Shelfish 0.4.3 — delta do motor e o que foi adotado

Data: 09/12/2026. Complementa `docs/reader-engine-spec.md` (0.2.0) e
`docs/feature-comparison.md`. Aqui só entra o que mudou ou o que foi
**re-verificado no APK instalado** (`app.shelfish` 0.4.3, versionCode 8,
targetSdk 37, Android 16, MIUI/HyperOS).

## Método e evidências

- APK real do aparelho: `pm path app.shelfish` → 4 splits, `base.apk` 7,5 MB.
- Estático: JADX (`C:\tmp\opencode\shelfish43_src`), aapt2 `dump badging` /
  `dump resources`, extração de literais do dex.
- Runtime: `uiautomator dump` em cada tela + gravação de tela; gestos por
  `monkey -f` porque o MIUI bloqueia `adb shell input` (INJECT_EVENTS).
- Rótulos: **[observado]**, **[derivado]** (calculado do código),
  **[inferido]** (julgamento).

## 1. O que mudou em relação à 0.2.0

### 1.1 `state.json` — mesmo schema, uma chave nova

**[observado]** `ShelfishApp.onCreate` lê `filesDir/state.json` e o
`oj2.f(...)` grava exatamente as mesmas chaves documentadas na 0.2.0, com o
acréscimo de `textVersion` no livro:

```
books[]: id, title, author, coverPath, description, categories[],
         pageCount, publishedDate, totalChars, series, rating, ratingCount,
         chapterStarts[], chapter, offset, addedAt, lastOpenedAt,
         finished, textVersion
quotes[]: id, bookId, kind ("Highlight"|"Bookmark"), text, chapter,
          start, end, chapterTitle, createdAt, box, dueAt, reviews
habit:    dailyGoalMinutes, secondsByDay{epochDay:segundos},
          celebratedDay, goalByDay{epochDay:minutos}
fontSp:   Float (padrão 19.0)
readerTheme: "Original" (padrão)
```

**[derivado]** A gravação é atômica: `state.json.tmp` → `renameTo`.
**[observado]** Migração única `finishedRepaired` (bool em prefs) corrige
livros marcados como terminados com progresso < 90%.

### 1.2 Preferências (`SharedPreferences "shelfish"`)

| chave | tipo | escrita | leitura |
|---|---|---|---|
| `pageTurn` | String (`Curl`/`Slide`) | **nenhuma** | só no boot |
| `finishedRepaired` | Bool | sim | sim |

**[derivado] Achado importante:** em 0.4.3 **nada grava `pageTurn`** e o valor
lido vira um `StateFlow` (`oj2.o`) que **nenhuma outra classe consome**. O
seletor de virada de página que existia nas versões antigas foi removido.
"Page turn → Curl" não existe no app instalado; o valor `Curl` é só default
morto. O modo `Smooth` legado é convertido para `Slide`.

### 1.3 Leitor: imersão por padrão

**[observado]** Abrir um livro mostra só o texto + título do livro + número da
página; nenhum botão. Um toque revela um chrome mínimo:

- topo: `"N pages left in chapter"` e ícone `Close book`;
- rodapé: `"953 of 1057"` e ícone `Reading menu`.

**[observado]** O menu de leitura é uma folha inferior com:

1. `Read aloud`
2. `Chapters` → capítulo atual + `%`
3. `Page 953 of 1057`
4. `Appearance`
5. `Bookmark this page`

**[derivado]** A numeração `of 1057` é **do livro inteiro**, derivada de
`totalChars / charsPorPágina`; muda quando muda o corpo da fonte. Não é
paginação por capítulo.

### 1.4 Aparência: 6 temas, um slider

**[observado]** `Appearance` = `Themes & settings`, tamanho em `pt` ao vivo e
grade 3×2 de temas: **Original, Quiet, Paper, Bold, Calm, Focus**.

**[derivado]** Cada tema na `f02` é `(nome, fundo, tinta, realce, bool)`; os
fundos são ARGB fixos. Não há controle de espaçamento nem de fonte por
família na 0.4.3 — só tamanho (`fontSp`) e tema.

### 1.5 TTS: shake + auto-virada

**[observado]** `Read aloud` abre uma folha: "Reads from the top of this page
and turns pages as it goes", voz `Device voice` (TTS do sistema, sem
download), dica "Shake the phone while reading to start or pause. Stops when
you leave the book" e botão `Listen` → `Pause`. Durante a leitura o texto vira
"Playing now, turning pages as it goes."

**[derivado]** O TTS começa no topo da página atual, avança página e capítulo
e para ao sair do livro.

### 1.6 Biblioteca e detalhes

**[observado]** Estante: `3 BOOKS ON THE SHELF`, título `library`, botão
`Add a book`, selo circular no topo direito (minutos lidos hoje; abriu a folha
de metas), card `Continue` com capa/título/autor/`89%`, `Book details`, nav
inferior `Library` / `Quotes` / `Open a random book or quote`.

**[observado]** `Book details` (folha): capa, título, autor, ano, `388 pages`,
categorias, `89% read`, `Mark as finished`, `Continue`, `Find this book`,
`Delete` e `About this book` com a descrição completa.

### 1.7 Metas e streak

**[observado]** Folha `Reading goals`: "Read every day, watch your streak
grow", `Today's reading 9:15` / `of your 190-minute goal`, `Keep reading` +
livro atual, fileira de dias `S T Q Q S S D`, `Start a new streak`,
`Daily goal 190 minutes` com `Less`/`More`.

**[derivado]** Meta em minutos por dia; tempo real por dia em
`secondsByDay[epochDay]`; `goalByDay` guarda overrides por dia; o selo da
estante mostra os minutos de hoje.

### 1.8 Importação e catálogo

**[observado]** `Add a book`: `From this phone` → `Open an EPUB file from your
local storage`; `FREE CLASSICS` com busca e `Start here` (Pride and Prejudice,
Frankenstein, Dracula, The Picture of Dorian Gray), chips de categoria.

**[derivado]** Estados da importação (`pw`): `Connecting`, `Downloading`,
`Adding to shelf`, `Add to shelf`, `Try again`. Metadados: Open Library
(`User-Agent: Shelfish/0.1 (personal ebook metadata lookup)`) + mensagens de
erro específicas; `Best match`/`Unknown author`.

**[derivado]** Mensagem de arquivo sem texto:
`"This EPUB has no readable text"` (importação recusada).

### 1.9 Quotes

**[observado]** Aba `Quotes`: `0 SAVED`, título `quotes`, vazio
"No quotes yet / Long-press any line while reading to highlight it. It'll land
here."

**[derivado]** `Quote.kind` distingue `Highlight` e `Bookmark`; `box`,
`dueAt`, `reviews` são SRS (revisão espaçada). `dueAt` inicial =
`agora + intervalos[clamp(box,0,6)] * 1 dia`.

### 1.10 Deep links e widget

**[derivado]** `MainActivity` aceita `ACTION_VIEW` (URI) e a ação própria
`app.shelfish.OPEN_BOOK` com extra `bookId`. Widget `Peek`
(`PeekWidgetReceiver`) com descrição "Your book, with the shelfish peeking over
it and today's reading goal behind".

## 2. O que a 0.4.3 **não** tem

- Seletor de virada de página; nenhum curl em uso (§1.2).
- Espaçamento de linha configurável ou troca de família de fonte.
- Sincronização em nuvem, conta, backup.
- Texto do livro no `state.json`: o texto **não** é persistido, só
  `totalChars` + `chapterStarts`; o EPUB fica em `files/books/<id>.epub` e é
  repaginado ao abrir. Capas em `files/covers/<id>-<ts>.jpg`; prévias de
  página no cache (`page-previews`).

## 3. Comparação com o Estante nativo (0.2.1 → esta build)

| Capacidade | Shelfish 0.4.3 | Estante |
|---|---|---|
| Chrome do leitor | imersivo; some ao tocar, volta com toque | **adotado**: abre visível, some em 5 s, toque alterna |
| Numeração | página **do livro** (`953 of 1057`) | **adotado**: `X / Y` do livro (densidade da página) |
| Páginas restantes no capítulo | sim, no topo | não (o topo mostra capítulo + %) |
| Menu de leitura | folha com 5 ações | dock fixo de 5 ações (agora sobreposto, sem reflow) |
| Virada de página | sem curl em 0.4.3 | curl próprio com dobra/verso + toque nas bordas |
| Temas | 6, sem espaçamento | tema próprio (identidade Google AI Era) + 3 espaçamentos |
| Texto no estado | não (reparse do EPUB) | **sim** (state.json ~1–2 MB) — dívida |
| TTS | sistema + shake + auto-virada | sistema + destaque + auto-virada; falta o shake |
| Trechos | highlight/bookmark + SRS | quotes + marks; SRS só no modelo |
| Metas | minutos/dia + streak + selo | minutos/dia + streak (RhythmScreen) |
| Importação | SAF + Gutenberg + Open Library | SAF + parser próprio + seed |

### Dívida maior do Estante (não resolvida aqui)

`state.json` guarda todos os blocos de todos os livros. Isso cresce com a
biblioteca e faz cada gravação reescrever megabytes. O modelo do Shelfish
(metadados no estado, texto no `.epub`, posição = `chapter + offset`) é o
destino. É uma migração de armazenamento, não um ajuste de tela — fica para um
PR próprio.

Capturas desta build: `docs/screenshots/reader_immersive.jpg` (imersão),
`reader_chrome.jpg` (chrome com `1 / 3098`) e `reader_curl.png` (foleado).

## 4. Limitações desta análise

- 569 métodos não foram descompilados pelo JADX; o leitor (`j8`) está entre os
  arquivos com mais buracos. Comportamento do leitor foi confirmado por
  runtime, não por código.
- Não foi possível ler o sandbox do Shelfish (`run-as`: package not
  debuggable), então o `state.json` real do usuário não foi inspecionado; o
  schema vem do código de gravação/leitura.
- Sem root, o curl do Shelfish não pode ser comparado quadro a quadro; a
  ausência de curl foi confirmada por código (nenhum escritor/consumidor de
  `pageTurn`) e por gravação de tela.
