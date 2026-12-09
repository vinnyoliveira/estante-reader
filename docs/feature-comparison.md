# Estante 0.2.0 × Shelfish 0.2.0 — engine e funcionalidades

Data: 09/12/2026. Base: `docs/reader-engine-spec.md` (engenharia reversa do APK
`app.shelfish` 0.2.0), o site oficial `shelfishbooks.com`, as capturas da loja
(`C:\tmp\opencode\screens\curl.jpg`) e o código em `estante-android/`.

## Resumo executivo

A Estante já era superior em descoberta (Project Gutenberg), DRM explícito,
paginação por linha, temas e metas. Nesta versão ela também passa a **ler o
EPUB como o Shelfish lê**:

- parágrafos, títulos, citações e listas preservados;
- **negrito e itálico** viram estilos inline de verdade, não tags no texto;
- **imagens** entram no fluxo e na paginação;
- entidades HTML, acentos e `encoding` do XHTML são respeitados;
- a virada de página ganha o **foleado de papel** com a dobra fisicamente
  correta e o **verso espelhado da página atual**;
- numeração de página no rodapé continua visível;
- **leitura em voz alta** com o TTS do sistema, destaque da frase e virada
  automática de página.

O Shelfish ainda ganha em metadados automáticos, recap on-device, seleção de
trechos com SRS e persistência fora do `state.json`. A Estante continua à
frente em biblioteca, busca, DRM, temas e metas.

## Matriz

| Capacidade | Shelfish 0.2.0 | Estante 0.2.0 | Leitura |
|---|---|---|---|
| Importar por SAF | Não | Sim (`OpenDocument`) | Estante à frente |
| Abrir EPUB por “abrir com” | Sim | Sim (`VIEW content://`) | Paridade |
| Parser EPUB 2/3 | OPF/spine/TOC nav/NCX | OPF/spine/TOC nav/NCX | Paridade |
| Encoding e entidades | Sim | Sim (declaração do XHTML + entidades) | Paridade |
| Heading/Quote/Lista | Sim | Sim | Paridade |
| Negrito/itálico inline | Sim (`dl0`) | Sim (`InlineStyle` + `AnnotatedString`) | Paridade |
| Imagens no fluxo | Sim | Sim (extraídas, medidas e paginadas) | Paridade |
| Capa local | Fallback + JPEG 700 px | Fallback + JPEG 900 px | Estante à frente |
| DRM | Não detecta | Detecta LCP/ADEPT com mensagem | Estante à frente |
| Paginação | Medição por linha; todos os capítulos em paralelo | Medição por linha, viúvas/órfãos, imagens | Estante na qualidade |
| Progresso/retomada | Capítulo + offset | Capítulo + offset | Paridade |
| Livro concluído | Marca e não desmarca | Marca e mantém `finishedAt` | Paridade |
| Página x/y | “N pages left” | `x / y` no rodapé | Paridade |
| Virada de página | **Page curl** de papel (site + captura) | **Page curl** com dobra/mediatriz, sombra e verso espelhado | **Estante à frente** |
| Prateleira 3D | Lombada por fórmula | Mesma fórmula + capas em leque | Estante à frente |
| Busca de livros | Não existe | Gutendex + fallback Gutenberg | Estante à frente |
| Metadados automáticos | Open Library + Google Books | Ausente; “Encontrar” abre o navegador | Shelfish à frente |
| Seleção/highlights | Arrasto + sheet + SRS | Sem seleção; marcador e trecho da página | Shelfish à frente |
| Trechos | Cards PNG, share, recall SRS | Lista, copiar, compartilhar texto | Parcial |
| TTS/read aloud | Vozes IA + sistema, destaque, shake | TTS do sistema, destaque por frase, auto-virada | Shelfish nas vozes; Estante no controle |
| Recap IA | ML Kit GenAI + cache | Ausente | Shelfish à frente |
| Metas/streak | Minutos/dia, `goalByDay` | Minutos, páginas/ano, meta de livros, heatmap | Estante à frente |
| Temas | 6 estilos de leitura | 6 temas de app/leitor + atmosfera + fonte | Estante à frente |
| Acessibilidade | `fontSp` até 30 | 85–200%, Atkinson, foco, brilho | Estante à frente |
| Persistência | Texto fora do estado; epub em `books/` | Texto dentro do `state.json` + epub duplicado | Shelfish à frente |
| Backup/transferência | Device-transfer inclui arquivos | `allowBackup=false` | Shelfish à frente |

## O foleado do Shelfish (o que foi clonado)

A captura da loja mostra a dobra real: a página é puxada pelo canto inferior
direito, a dobra é a **mediatriz entre o canto original e o canto arrastado**, a
parte levantada revela a próxima página e o verso aparece espelhado, com sombra
na dobra.

A busca no APK 0.2.0 não encontrou uma classe chamada `curl`; o leitor é um
`Pager` do Compose (`xa1`/`hh2`). O efeito da Estante é uma implementação
própria, agora com a mesma física visível da captura:

1. `curlFold(w, h, p)` calcula o canto arrastado e a mediatriz;
2. o triângulo entre a dobra e o canto original é coberto pela próxima página;
3. o triângulo entre a dobra e o canto arrastado recebe a página atual
   **refletida** (rotação + espelhamento em três camadas de `graphicsLayer`);
4. sombra gradiente na dobra, brilho de 1 px na borda do papel e leve sombra
   do verso na página de trás.

O progresso é lido na fase de desenho; a página atual continua no pager por
baixo, sem recompor a cada frame.

## O que mudou no EPUB

- `XhtmlParser` substitui o recorte por regex: mantém a ordem dos parágrafos,
  ignora `head/script/style/title/math`, preserva `<br>` e listas, e trata
  `h1..h6`/`blockquote` como tipos próprios.
- `InlineStyle` + `Block.annotated()` preservam negrito e itálico na medição e
  no desenho.
- `ImageData` extrai imagens para `filesDir/images/<bookId>/`; o paginador mede
  a altura, respeita o teto de 92% da página e o leitor desenha com `Fit`.
- `readText` lê o `encoding` declarado no XML (UTF-8, Windows-1252 etc.) e
  mantém o fallback ISO-8859-1.
- Capítulos com menos de 600 caracteres entram no **próximo**, como no Shelfish
  (antes entravam no anterior).

## TTS (novo)

- `TextToSpeech` do sistema, sem rede e sem conta.
- O leitor fala a página atual, destaca a frase via `onRangeStart` e vira a
  página/chapter ao terminar (`onDone`).
- Botão de fones no dock; `CalmPulse` AI Era enquanto lê.
- Se o idioma do livro não estiver instalado no motor, cai no idioma do sistema.

## Próximos gaps (ordem recomendada)

1. **Metadados + capa** (Open Library/Google Books com confirmação).
2. **Seleção de texto + highlights + SRS** (o modelo `Quote` já tem `box` e
   `dueAt`).
3. **Recap on-device** com ML Kit GenAI e cache SHA-256.
4. **Persistência**: texto fora do `state.json`; save atômico com debounce.
5. **Backup/transferência** com exclusão de nuvem e inclusão de device-transfer.
6. **Vozes neurais** no TTS (o sistema já funciona; vozes IA exigem motor
   externo/ML Kit GenAI TTS).

## Verificação

- `:app:testDebugUnitTest` cobre a geometria do foleado e o novo parser XHTML
  (parágrafos, estilos inline, entidades, `<br>`, listas e imagens).
- `:app:compileDebugKotlin` e `:app:assembleDebug` devem passar com JDK 17.
- Sem aparelho/emulador neste ambiente; a animação e o TTS precisam de
  calibração em hardware.
