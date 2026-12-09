# Changelog

Todas as mudanças relevantes deste projeto. Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); versionamento [SemVer](https://semver.org/lang/pt-BR/).

## [0.3.0] — 2026-12-09

### Adicionado

- **Leitura imersiva (paridade Shelfish 0.4.3)**: o leitor abre com o chrome
  visível por 5 s e depois entra em imersão; um toque no centro alterna
  topo/rodapé/dock. As barras agora são sobrepostas com scrim em degradê, então
  mostrar/esconder não repagina o texto.
- **Numeração de página do livro**: o rodapé mostra `X de Y` do livro inteiro
  (densidade da página × `totalChars`), não `1 / 3` do capítulo.
- `docs/shelfish-0.4.3-delta.md`: motor, schema do `state.json`, prefs,
  leitor, metas, importação e o que a 0.4.3 removeu (seletor de virada de
  página), com evidência estática + runtime.

### Corrigido

- O chrome do leitor não empurra mais o conteúdo: a área de leitura tem altura
  fixa, então virar página não desloca o texto ao esconder as barras.

## [0.2.1] — 2026-12-09

### Corrigido

- **Foleado segue o dedo**: o canto acompanha a posição real do toque em vez de uma trajetória fixa; a dobra ganha curvatura, sombra mais suave e brilho de papel.
- **Conteúdo do EPUB**: números de página (`epub:type="pagebreak"`, `pagenum`), navegação (`toc`/`landmarks`) e elementos `hidden`/`display:none` deixam de entrar no texto.
- **Formatação**: `<cite>` vira itálico; classes CSS `italic`/`bold`/`emphasis` e `style="font-style/font-weight"` viram estilos inline.
- Testes de parser para página escondida, TOC, `cite` e CSS inline; teste de dobra para alvo do dedo.

## [0.2.0] — 2026-12-09

### Adicionado

- **Leitor de EPUB fiel ao XHTML**: `XhtmlParser` preserva ordem de parágrafos, títulos, citações, listas e `<br>`; ignora `head/script/style/title/math`; respeita entidades HTML e o `encoding` declarado no arquivo.
- **Negrito e itálico inline** (`InlineStyle` + `AnnotatedString`) na medição e no desenho.
- **Imagens no fluxo**: extração para `filesDir/images/<bookId>/`, medição por proporção, teto de 92% da página e desenho com `ContentScale.Fit`.
- **TTS do sistema** com destaque da frase falada (`onRangeStart`), virada automática de página/capítulo e botão de fones no dock.
- **Foleado de papel** com dobra física (mediatriz entre canto original e canto arrastado), próxima página na área levantada, **verso espelhado** da página atual, sombra e brilho de borda.
- `CalmPulse` da identidade AI Era enquanto a leitura em voz alta está ativa.
- Testes JVM para a geometria do foleado e para o parser XHTML.

### Alterado

- Capítulos com menos de 600 caracteres passam a ser mesclados ao **próximo** capítulo, como no Shelfish.
- O dock do leitor tem cinco ações (anterior, aparência, próxima, ouvir, trecho) em botões de 52 dp.
- Versão do app para 0.2.0 (versionCode 8).

### Corrigido

- Texto de EPUB não mostra mais tags cruas, entidades `&nbsp;`/`&amp;` nem perde acentos por encoding errado.
- Espaços/quebras de linha do HTML não deformam mais a paginação; `<br/><br/>` preserva a estrofe e um `<` literal não engole o resto do parágrafo.
- Os estilos inline continuam alinhados depois do `trim` e das quebras de linha.
- Foleado: em paisagem/tablet o alcance do canto é limitado para a dobra não sair pela borda superior.
- Imagens pequenas não são mais esticadas para a largura inteira; a decodificação ocorre fora da thread principal com cache em memória.
- TTS divide páginas longas em blocos de até 3.500 caracteres, evitando o silêncio sem callback.
- Importação que falha remove capa e imagens extraídas, além do `.epub`.

## [0.1.6] — 2026-12-08

### Adicionado

- **Foleado no canto**: arraste o canto inferior direito; a próxima página é desenhada com fundo opaco na área revelada, o verso do papel cobre a dobra com sombra e a página atual continua no pager por baixo.
- **Numeração de página** no rodapé (`x / y`) com fio de energia.
- **Trecho da página**: o quarto botão do leitor guarda a página atual na aba Trechos.
- **“Abrir com” EPUB**: intent-filter `VIEW` + `content` + `application/epub+zip` e tratamento de `onNewIntent`.
- **Tag “N lidos”** acima da meta anual no Seu ritmo.
- **AI Era**: borda especular nos cartões, dock em cápsula flutuante, pulso calmo na busca, foco luminoso no campo e easings assimétricos.
- Documento **`docs/feature-comparison.md`** com a comparação completa Estante × Shelfish.

### Corrigido

- O flag `finished` não é mais desmarcado ao sair da última página; `finishedAt` é preservado.
- A virada antiga com texto duplicado no canto foi substituída por recorte real da página atual e da próxima.
- O gesto do canto também aceita toque para avançar, em vez de criar uma zona morta.

### Verificado

- Testes JVM de estatísticas por ano/mês e geometria do foleado.
- Prévia `ReaderCurlPreview` no Compose Preview.

## [0.1.5] — 2026-12-08

### Adicionado

- **Luminosidade do leitor** de 40% a 100% no menu Aa.
- **Objetos de sequência por tema**: lâmpada (Prisma), vela (Aurora), glowstick (Afterglow), bastão de luz (OLED), tocha (Pergaminho) e isqueiro (Revista).
- **Pergaminho mais vivo**: seis tipos de desgaste, rasgos, anéis de xícara, manchas de tinta e **ácaros raros** que atravessam a página em intervalos aleatórios.
- **Páginas lidas no ano** e **meta mensal/anual de livros** também no **Seu ritmo**.
- **Busca de domínio público** com fallback direto no gutenberg.org, priorização do idioma sem esconder resultados e download validado por ZIP.

### Alterado

- **Aurora** virou o modo noturno do leitor: filtro que reduz o azul e deixa a página mais confortável à noite. Prisma e Aurora agora são bem distintas.
- **Afterglow** sem faixa cruzando a página; as partículas somem e reaparecem com fade lento.
- **Prisma** sem brilhos piscando; só halos suaves à deriva.
- **OLED** sem scanlines e sem glitch; apenas o brilho orbital suave.
- **Aurora/Revista** sem raios ou faixas atravessando o texto; só uma wave discreta de fundo.
- **Pergaminho** sem poeira em loop; o papel fica estático e ganha movimento apenas nos ácaros aleatórios.

### Corrigido

- **Busca de domínio público**: a URL do Gutendex estava sem a barra final (`/books/`), o que provocava 503/timeout; agora há fallback direto no gutenberg.org.
- O filtro `languages=` escondia livros de outros idiomas; agora o idioma da interface é só prioridade na ordenação.
- O EPUB baixado era apagado antes da importação terminar; a exclusão agora acontece no `finally` do ViewModel, depois de ler o arquivo.
- Download valida se o arquivo é um ZIP/EPUB e tenta os três padrões de URL do Gutenberg.

## [0.1.4] — 2026-12-08

### Adicionado

- **Perfil** nos Ajustes: páginas lidas no ano, livros concluídos no período e sequência com tocha.
- **Meta mensal ou anual de livros** (escolha do usuário), com contador e progresso.
- **Páginas lidas por dia/ano**: o leitor registra cada virada de página no aparelho.
- **Experiência de leitura por tema**:
  - **Prisma** com halos pastel e brilhos à deriva.
  - **Aurora** com luz quente em movimento e feixes suaves.
  - **Afterglow** com horizonte neon, partículas e faixa de brilho.
  - **OLED** com halo orbital, anéis, scanlines e glitch de tela inteira.
  - **Pergaminho** com fibras, foxing, vincos, borda gasta, manchas por página e poeira suspensa.
  - **Revista** com retícula risograph, barras de cor e deslocamento de impressão.
- **Picker de temas fiel**: cada cartão mostra a atmosfera real do leitor, a fonte e a textura do tema.
- **Fonte própria por tema** na interface (Sans, Newsreader, Atkinson, Literata e Lora).
- **Tocha animada** no lugar do emoji de ofensiva.

### Corrigido

- **Virada de página** mais lenta e sem margem lateral: a página ocupa a tela toda e o texto mantém a margem interna.
- **Snap** de página/rolagem com animação calibrada em vez do fling brusco.
- Removida a varredura de energia que piscava na troca de página; o movimento agora é contínuo dentro da página.
- **Pergaminho** finalmente com textura de papel deteriorado no leitor, e não só no tema da app.

## [0.1.3] — 2026-12-08

### Adicionado

- **Tela cheia real**: barras de status/navegação transparentes e ocultas; o modo foco ocupa a tela inteira.
- **Barra superior do leitor** como o protótipo: capítulo centralizado, anel de porcentagem, timer com fogo, marcador, linha de progresso em gradiente e transparência após 4 s sem interação.
- **Menu Aa** como o protótipo: folha escura, segmento Página/Rolagem, foco, tamanho, tiles de fonte e de espaçamento, **sem estilos de leitura** (o leitor segue o tema da app).
- **Virada de página** com `HorizontalPager` (mola/escala) e **Rolagem com snap vertical** de página inteira.
- **Pergaminho** com grão áspero, manchas/vinco/deterioração em algumas páginas e tipografia serifada na app.
- **Energia AI Era**: orbs aleatórios animados, blobs com a cor/opacidade do tema, anel cônico e gradientes de canto no leitor.
- Gradiente do Continuar animado (hue), wobble do leque e halo.
- Fogo animado no topo, no timer do leitor e na Sequência; **removido do card de meta** na Home.
- Capturas do leitor, do menu Aa e dos temas finais.

### Corrigido

- Strings e encoding do leitor; cache de compilação/preview.
- Menu e barra do leitor sem estilos fixos; cores seguem o tema.

## [0.1.2] — 2026-12-08

### Adicionado

- **Tela cheia imersiva**: barras do sistema ocultas, com revelação por swipe.
- **Rolagem vertical com snap** no modo Rolagem (página inteira por gesto, estilo feed).
- **Energia AI Era no leitor**: gradientes de canto do tema da app, como no protótipo.
- **Energia global mais forte**: blobs com a cor e a opacidade do tema, deslocamento e anel cônico.
- **Animações**: _wobble_ do leque da Home, _flicker_ do fogo (topo, widget de minutos e Sequência) e halo do leque.
- **Temas especiais**: Pergaminho com grão de papel; Revista com sombras duras, cantos retos e ticker/fogo mais rápidos.
- Capturas de Ritmo, Aurora, Pergaminho e Revista no README.

### Corrigido

- Home: contagem `+N` correta, anel `18/20`, fogo no widget de minutos e capas sem autor duplicado.
- Ritmo: barras sem trilho, rótulos separados, estatísticas com fogo e legenda, heatmap quadrado e trecho da semana com compartilhar.
- Codificação do subtítulo e strings do Home.

## [0.1.1] — 2026-12-08

### Corrigido

- **Fundo do app agora pinta o tema**: temas escuros não mostram mais texto claro sobre branco.
- **Energia AI Era** reduzida a dois brilhos suaves + arco discreto no canto; não cruza mais o conteúdo.
- **Sombras** dos cartões suavizadas (2dp) no lugar dos blocos cinza.
- **Grade de temas** com prévia em gradiente, altura fixa e seleção por contorno.
- **Ajustes** sem a seção de leitura duplicada; os controles de leitura ficam no leitor (Aa).
- **Folha Aa** no tema do app, com segmento Página/Rolagem, chips de contorno e swatches de estilo.
- **Modo foco**: barras somem após 4s e voltam com toque no meio; não ficam presas escondidas.
- **Barra inferior do leitor** centralizada e barra de progresso no topo.
- **Estante "Na estante"** volta a usar capas, com alternância para lombadas 3D.
- **Ritmo**: barras com trilho e gradiente, chip do mês, estatísticas com legenda e heatmap com "hoje".
- **Trechos**: cabeçalho, abas, leque de cartões e ações de compartilhar/copiar.
- **FAB de importação** global em Home, Trechos, Ritmo e Ajustes.

### Adicionado

- Modo de leitura contínua (**Rolagem**) além de Página.
- Alternância **Capas / Lombadas** na estante.
- Previews Compose de Home e Ajustes (Prisma e Afterglow).

## [0.1.0] — 2026-12-08

Primeira versão Android nativa (Kotlin + Jetpack Compose). Substitui o plano anterior de Flutter/iOS.

### Adicionado

- **Projeto Android** com AGP 9.0.1, Kotlin 2.3.20, Compose BOM 2026.03.01, minSdk 26, target/compileSdk 36.
- **Temas**: Prisma, Aurora, Afterglow, OLED, Pergaminho e Revista, com tokens de cor, gradientes, sombras e raios portados do Estante.
- **Identidade Google AI Era**: aurora em camadas, anel cônico, hue-shift, springs, sweep na virada de página, Google Sans Flex.
- **Estante**: leque de capas, Continuar, ticker, anel de meta, streak e prateleira 3D de lombadas com espessura por páginas.
- **Importação de EPUB** via SAF e 5 livros-semente de domínio público.
- **Parser EPUB 2/3**: `container.xml` → OPF, manifesto, spine, TOC (nav EPUB3 e NCX), capa, metadados e HTML→blocos.
- **Detecção de DRM**: classifica LCP e Adobe ADEPT a partir de `META-INF/encryption.xml`, com mensagens claras.
- **Leitor paginado por linha**, com capítulo em página nova, controle de viúvas e títulos órfãos, progresso por capítulo+offset.
- **7 estilos de leitura**, **5 fontes**, **3 espaçamentos** e tamanho de **85–200%**.
- **Índice de capítulos**, **marcadores** e **trechos** com compartilhar/copiar.
- **Busca no Project Gutenberg** (Gutendex) com download e importação.
- **Ritmo**: segundos por dia, meta 5–120 min, streak, barras da semana e heatmap de 30 dias.
- **5 idiomas**: en, pt-BR, pt-PT, es, fr.
- **Ajustes** em tela única com seções Aparência, Leitura, Hábito, Idioma, Armazenamento e Sobre.
- **Privacidade**: `allowBackup=false`, estado local, sem conta/nuvem/ads.
- Documentação de engenharia reversa (`docs/reader-engine-spec.md`), UI (`docs/estante-ui-spec.md`) e design (`docs/2026-12-08-design.md`).

### Corrigido

- **Paginação com vãos de até 30%**: o Estante movia o parágrafo inteiro para a página seguinte. Agora as páginas são preenchidas linha a linha.
- **Ajustes confusos**: substituídos por uma tela com seções claras e controles diretos.
- **Navegação por capítulo**: ao voltar, abre a última página do capítulo anterior; ao avançar, a primeira do próximo.
- **Contraste do leitor**: cores dos controles derivadas do estilo ativo, não do tema do app.

### Alterado

- Escopo **Android-only** (iOS removido).
- Read aloud e recap por IA movidos para o roadmap.
- Stack trocada de Flutter para **Kotlin + Compose** a pedido do usuário.

### Conhecido

- LCP ainda não decifra; exige módulo Readium LCP e licença real.
- ADEPT/Kindle não suportados por ausência de API pública (sem quebra de DRM).
- Sem modo rolagem contínua, PDF ou seleção livre de texto.
- Metadados automáticos (Open Library/Google Books) ainda não integrados.
- APK de debug; assinatura de release pendente.
- Não testado em aparelho físico no ambiente de build.

## [Não lançado]

### Planejado

- Integração Readium LCP com arquivo de teste.
- Metadados automáticos com confirmação de match.
- Read aloud com destaque de frase (TTS da plataforma).
- Recap on-device (ML Kit GenAI) com fallback.
- Modo rolagem contínua e seleção de texto.
- Assinatura de release, testes instrumentados e CI.
