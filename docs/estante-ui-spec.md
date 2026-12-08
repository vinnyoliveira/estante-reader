# Estante — Especificação de UI, aparência e personalização

**Versão:** 1.0 · 08/12/2026
**Alvo:** port fiel para app mobile nativo cross-platform (Android + iOS), **sem WebView**.
**Fonte de verdade:** `app/index.html` (2261 linhas), `app/i18n.js`, `app/library.js`, `app/fonts/fonts.css`, `docs/google-ai-era-visual-identity.md`, `prototypes/*.html` + PNGs, `app/README.md`, `android/src/app/estante/MainActivity.java`.

**Convenções**
- `px` = pixel CSS do WebView; no port, tratar 1 px ≈ 1 dp/pt na largura-base 390–430.
- Cores em hex quando opacas; `rgba()` quando translúcidas.
- "desconhecido" = não há valor no repositório.
- O app web é uma moldura de 430 px máx.; no celular é full-bleed com safe areas.
- Tokens declarados mas não usados: `--grain`, `--stain` (`index.html:27`); o grain é aplicado pela classe `.grain`.

---

## 1. Inventário de telas, layout e navegação

### 1.1 Mapa de telas

| # | Tela | `data-s` | Como entra | Estrutura principal | Overlays |
|---|------|----------|------------|---------------------|----------|
| 1 | Início / Estante | `home` | dock, voltar do leitor, voltar da busca | header + capas em leque + Continuar + ticker + anel do dia + estante horizontal | "Sobre este livro" (sheet + scrim) |
| 2 | Leitura | `read` | toque em livro/Continuar | topo do leitor + palco paginado + bolhas inferiores | Aparência, Índice/Marcadores, Cronômetro, scrim, eyecare |
| 3 | Buscar livros | `search` | ícone de busca no header da estante | header + campo + nota + resultados | — |
| 4 | Trechos | `quotes` | dock | header + abas + leque de cartões + ações + lista | — |
| 5 | Seu ritmo | `ritmo` | dock, pill de streak | header + número + barras + estatísticas + heatmap + trecho | — |
| 6 | Ajustes | `settings` | dock | tema (grade 2×), idioma, armazenamento, hábito, sobre | — |

**Dock global:** 4 bolhas circulares — Início (`auto_stories`), Trechos (`format_quote`), Seu ritmo (`insights`), Ajustes (`tune`) (`index.html:1071-1076`). Some no leitor (`app.reading`) e com sheet aberto (`app.sheetopen`) (`:317`, `:752`).
**FAB:** `+` (`add`) para importar EPUB, 54 px, acima do dock (`:655-660`, `:1078`); some no leitor e com sheet.
**Busca:** não está no dock; é o ícone `search` no cabeçalho "Na estante" (`:804`).
**Voltar Android:** fecha `bookScrim` → fecha `scrim` → vai para `home` → sai (`index.html:2215-2222`).

### 1.2 Shell global

```
.stage  height:100dvh; display:grid; place-items:center
.app    width:100%; max-width:430px; height:100dvh; max-height:900px;
        background:var(--bg); overflow:hidden; isolation:isolate
@media (min-width:520px) .app { border-radius:44px; height:calc(100dvh - 48px);
        box-shadow:0 40px 80px -30px rgba(0,0,0,.45), 0 0 0 1px rgba(255,255,255,.25) }
        body { background:radial-gradient(900px 600px at 50% 0%,var(--b2),var(--bg) 70%) }
```
(`index.html:147-156`)

Camadas z-index: fundo `0` → grain `1` → energia `2` → telas `5` → rtop `20` → rbar `30` → dock `40` → FAB `45` → rbub `50` → scrim `55` → sheet `60` → toast `80`.

Fundo animado: `.bg` com 4 bolhas radiais, blur 34 px, opacidade `--blob-op`, deriva 28/34/30/36 s (`:159-167`). Elemento energizante `.energy` em **todos** os temas: 2 bolhas + 1 anel cônico (`:179-195`); ver §2.5.

### 1.3 Estrutura por tela

**Início (home)** — `index.html:774-815`, CSS `:208-305`
Ordem vertical (tela rolável, padding `max(18px,safe-top) 20px 108px`):

| Zona | Conteúdo | Medidas |
|------|----------|---------|
| Header | "Sua / biblioteca" + sub "6 livros · 3 em andamento"; pill de streak à direita | h1 30/700/-.045em/1.02; sub 11/`ink3`; pill padding 8 12 8 9, raio 18; fogo 19 px |
| Leque | 3 capas tortas + bolha `+N` | container 216 px; capas 98×146, 106×156, 88×136; raios `6 14 14 6`; rotações −8°, +3°, −3°; wobble 8 s; bolha 50 px em `left:250 top:146` |
| Continuar | card gradiente 86 px com mini-capa, kicker, título, "% · autor", play | raio 28; padding `0 13 0 11`; gap 12; mini-capa 54×60 r14; play 44 |
| Ticker | faixa rolável de hábito (4 itens repetidos 2×) | 36 px, raio 12, `card2`, marquee 20 s, fade de 26 px nas pontas |
| Dia | card glass com anel 62 px e texto "Faltam N minutos / Meta batida" | raio 26, padding 14 16; anel cônico `-90deg`, interior `bg` inset 5 |
| Estante | "Na estante" + contagem + lupa; strip horizontal de capas | cabeçalho margin 18 2 10; cards 96 px; capa 134 px r `5 13 13 5`; nome 10, autor 9 |
| Sheets | "Sobre este livro" | scrim + sheet; fundo `bg` + gradiente `pop-soft` até 46% |

Estados vazios: sem livros → leque vazio, Continuar oculto (`hidden`), strip mostra nota "Nenhum livro na estante…" (`:1745-1750`). Ticker e anel continuam.

**Leitura (read)** — `:818-923`, CSS `:319-532`
```
rtop   (flex 0 0 auto, z20): [voltar]  [Capítulo · chip %]  [timer · marcador]
rstage (flex 1 1 auto, min-height:0, overflow:hidden, --page-h = clientHeight)
rbub   (flex 0 0 auto, z50): [prev] [Aa] [next] [descer]
```
- `rtop`: padding `max(14px,safe-top) 18px 10px`; gradiente `read-bg 62% → transparente`; título de capítulo 9 px, uppercase, letter-spacing .18em; chip 36 px cônico `rc1/rc2 46%, read-bg 72%`; timer pill 30 px; ícones 22 px.
- Barra de progresso `rbar` 3 px no rodapé do topo; preenchimento `38 + p*55` % (nunca 100%) (`:1670-1676`).
- `rstage` clicável: x < 28% → anterior; x > 72% → próxima; meio → mostra/esconde UI no modo foco (`:2122-2129`).
- `rbub`: 4 bolhas 58 px, gap 12, gradiente transparente→`read-bg 38%`; padding bottom `max(16px,safe-bottom)`.
- Página: padding `4px 26px 26px`; artigo `max-width:68ch`, `padding:6px 0 28px`.
- Sheets: Aparência, Índice, Tempo de leitura (detalhe em §6/§8); scrim `rgba(10,6,16,.32)`.
- Eyecare: pill flutuante acima das bolhas, aparece 1× aos 20 min e some em 12 s (`:661-667`, `:1309-1313`).

**Buscar** — `:926-938`, CSS `:696-715`
Header 30 px + botão voltar; searchbar 46 px (raio 23), input 13 px, botão circular 46 px; nota de idioma 10 px; resultados `.res` (padding 10, raio 16, capa 46×66, título 12.5, meta 10, botão "Adicionar" 32 px). Estados: busca automática ao abrir, "Buscando…", "Nenhum resultado", "Sem internet agora", botão desabilitado "Na estante ✓".

**Trechos** — `:941-964`, CSS `:534-572`
Header + contagem; 3 abas (Todos / Deste livro / Favoritos); leque de 3 cartões 236×286, raio 26, rotações −9°/−1.5°/+7° e escalas .95/1/.95; ações "Compartilhar cartão" (52 px, gradiente) e "Copiar texto" (44 px ghost); cabeçalho de lista; 3 itens de exemplo (barra 3×32, trecho 12.5 serif, clamp 2 linhas). Dados são simulados (`QUOTES`, `:1140-1146`); a lista estática não é filtrada.

**Ritmo** — `:967-1005`, CSS `:574-624`
Header 28 px + chip do mês; número 44 px com gradiente textual; 7 barras de 118 px (alturas 52/78/40/88/64/96(on)/22%); rótulos S T Q Q S S(on) D; 3 cards de estatística (Sequência/Média/Trechos); heatmap 30 células (grade 10×3, 4 níveis, "hoje" com outline); card "Trecho da semana" com gradiente suave e botão Compartilhar. Dados simulados.

**Ajustes** — `:1008-1068`, CSS `:669-694`, `:722-735`
6 cards de tema em grade 2× (preview 56 px + nome 11.5 + descrição 9 + check 18); chips de idioma; linha de armazenamento com botão Importar; stepper de meta (−/+ 5 min, 5–120); nota "Sobre". Tema ativo: `box-shadow:0 0 0 2px var(--ink) inset`.

### 1.4 Overlays

| Overlay | Tipo | z | Abre | Fecha | Conteúdo |
|---------|------|---|------|-------|----------|
| `#bookScrim` + `#bookSheet` | sheet 30/30/0/0 | 55/60 | toque longo 520 ms ou contextmenu | scrim, X, Android back | capa, título, autor, capítulos, %, selo, descrição, Abrir / Encontrar / Remover |
| `#scrim` + `#fontSheet` | sheet | 55/60 | botão Aa | scrim, X | modo de virada, foco, tamanho, fonte, estilo, espaçamento |
| `#tocSheet` | sheet | 60 | toque no capítulo/índice | scrim, X, escolha | abas Capítulos/Marcadores |
| `#timerSheet` | sheet | 60 | pill do timer | scrim, X | relógio, anel, meta, pausar/zerar |
| `#toast` | toast | 80 | ações | 1,6 s | mensagem curta |
| `#eyecare` | pill | 42 | 20 min de leitura | 12 s | lembrete 20-20-20 |

Sheet padrão: raio `30px 30px 0 0`, padding 18, `max-height:86%`, blur 24 saturate 160%, gradiente `180deg, var(--pop-soft), var(--card) 42%`, `transform:translateY(103%) → none`, `.34s var(--spring)` (`:446-452`).

### 1.5 Transições

- Troca de tela: `.screen.on` com `screenIn .42s var(--spring)` — opacidade 0→1, translateY 12→0, scale .985→1 (`:202-203`).
- Troca de página: `pageInFwd` / `pageInBack` .5 s spring, entrada de ±16% com scale .985 (`:339-342`); ver §7.
- Sheets: subida com spring; scrim fade .26 s.
- Modo foco: rtop/rbub fade+translate .26/.36 s; UI some após 4 s (`:349-353`, `:1689-1699`).
- Sem transição de "push/pop" nativa; navegação é troca de seção com animação de entrada. No port, recomenda-se push nativo mantendo a mesma duração/easing.

---

## 2. Sistema de temas

6 temas, selecionados em Ajustes, persistidos em `localStorage`. `data-theme` no `<html>`. Metadados usados para barras do sistema (`index.html:1131-1138`):

| Tema | Nome | `color` (system bar/meta) | Claro? | Linha |
|------|------|---------------------------|--------|-------|
| `prisma` | Prisma | `#FFF6EC` | sim | 1132 |
| `aurora` | Aurora | `#F7EDE4` | sim | 1133 |
| `afterglow` | Afterglow | `#0B0A1E` | não | 1134 |
| `oled` | OLED | `#000000` | não | 1135 |
| `pergaminho` | Pergaminho | `#E9DCC4` | sim | 1136 |
| `revista` | Revista | `#F6F1E4` | sim | 1137 |

No Android, `window.Android.bars(color, light)` pinta status/navigation bar e alterna ícones claros/escuros (`MainActivity.java:101-115`, `:223-225`). No iOS, equivalente: barStyle light/dark + cor de fundo = `--bg`.

### 2.1 Núcleo (fundo, texto, superfícies, bordas, sombra)

| Token | Prisma | Aurora | Afterglow | OLED | Pergaminho | Revista |
|-------|--------|--------|-----------|------|------------|---------|
| `--bg` | `#FFF6EC` | `#F7EDE4` | `#0B0A1E` | `#000000` | `#E9DCC4` | `#F6F1E4` |
| `--ink` | `#1D1730` | `#241A16` | `#EDEBF3` | `#F4F2F9` | `#3A2A18` | `#16130F` |
| `--ink2` | `#5C5470` | `#6E5B51` | `#A5A1B4` | `#9C98AC` | `#6B5334` | `#6E6357` |
| `--ink3` | `#8C83A0` | `#9B8678` | `#6F6B80` | `#615D70` | `#8F7654` | `#9A9083` |
| `--card` | `rgba(255,255,255,.72)` | `rgba(255,255,255,.68)` | `rgba(122,112,255,.09)` | `rgba(255,255,255,.045)` | `rgba(255,250,238,.55)` | `rgba(255,255,255,.78)` |
| `--card2` | `rgba(255,255,255,.55)` | `rgba(255,255,255,.50)` | `rgba(122,112,255,.05)` | `rgba(255,255,255,.03)` | `rgba(255,250,238,.38)` | `rgba(255,255,255,.55)` |
| `--glass-line` | `rgba(255,255,255,.90)` | `rgba(255,255,255,.82)` | `rgba(154,144,255,.22)` | `rgba(255,255,255,.12)` | `rgba(255,252,242,.65)` | `rgba(255,255,255,.95)` |
| `--line` | `rgba(80,60,110,.10)` | `rgba(120,80,60,.12)` | `rgba(154,144,255,.13)` | `rgba(255,255,255,.08)` | `rgba(90,66,35,.18)` | `rgba(22,19,15,.13)` |
| `--on-pop` | `#1A1226` | `#2A1710` | `#0A0A12` | `#000000` | `#FBF4E4` | `#16130F` |
| `--shadow` | `rgba(120,80,120,.35)` | `rgba(140,90,60,.40)` | `rgba(0,0,0,.70)` | `rgba(0,0,0,.90)` | `rgba(90,60,30,.45)` | `rgba(60,40,20,.32)` |
| `--blob-op` | `.85` | herdado `.85` | `.60` | `.18` | `.40` | `.50` |
| `--fire-glow` | `rgba(255,140,40,.55)` | `rgba(255,120,40,.50)` | `rgba(255,120,60,.60)` | `rgba(255,120,40,.70)` | `rgba(180,110,30,.55)` | `rgba(255,140,40,.50)` |
| `--read-bg` | `var(--bg)` | `var(--bg)` | `var(--bg)` | `var(--bg)` | `var(--bg)` | `var(--bg)` |
| `--read-ink` | `var(--ink)` | `var(--ink)` | `var(--ink)` | `var(--ink)` | `var(--ink)` | `var(--ink)` |
| `--read-ink2` | `var(--ink2)` | `var(--ink2)` | `var(--ink2)` | `var(--ink2)` | `var(--ink2)` | `var(--ink2)` |

### 2.2 Rampas de acento, anel e chip

| Token | Prisma | Aurora | Afterglow | OLED | Pergaminho | Revista |
|-------|--------|--------|-----------|------|------------|---------|
| `--b1` | `#CFF3E2` | `#FFB49A` | `#2F6BFF` | `#00D1FF` | `#D9C49A` | `#E5372B` |
| `--b2` | `#DED2FF` | `#D3BEFF` | `#8B5CF6` | `#7C5CFF` | `#C7AB78` | `#C6F24B` |
| `--b3` | `#FFD9C7` | `#A6D8FF` | `#EC4899` | `#FF2E88` | `#B98A55` | `#FFB43A` |
| `--b4` | `#FFC6E0` | `#FFD8A6` | `#FB923C` | `#FFA13B` | `#DCC9A6` | `#1F6FEB` |
| `--r1` (base) | `#5FE3B6` | herdado | herdado | herdado | herdado | herdado |
| `--r2` (base) | `#FF9EC4` | herdado | herdado | herdado | herdado | herdado |
| anel real (`.ring`) | `#5FE3B6 / #FF9EC4` | `#FF8F6B / #8FCEFF` | `#00D1FF / #FF2E88` | `#00D1FF / #FF2E88` | `#B0722A / #A8452A` | `#E5372B / #C6F24B` |
| `--rc1` | `#5FE3B6` | `#FF8F6B` | `#00D1FF` | `#00D1FF` | `#B0722A` | `#E5372B` |
| `--rc2` | `#A98CFF` | `#8FCEFF` | `#FF2E88` | `#FF2E88` | `#A8452A` | `#7EA300` |

O anel do dia e o anel do timer usam `conic-gradient(from -90deg, rc1, rc2 <pct>%, line/card2 0)`; o chip do leitor usa `conic-gradient(from -90deg, rc1, rc2 46%, read-bg 72%)` (`:278-289`, `:382-385`, `:466-469`).

### 2.3 Gradientes (valores literais)

| Token | Tema | Valor |
|-------|------|-------|
| `--pop` | Prisma | `linear-gradient(105deg,#5FE3B6 0%,#A98CFF 38%,#FF9EC4 70%,#FFC58A 100%)` |
| | Aurora | `linear-gradient(115deg,#FF8F6B 0%,#FFB88C 32%,#D9A7FF 66%,#8FCEFF 100%)` |
| | Afterglow | `linear-gradient(118deg,#3B82F6 0%,#8B5CF6 38%,#EC4899 72%,#FB923C 100%)` |
| | OLED | `linear-gradient(118deg,#00D1FF 0%,#7C5CFF 40%,#FF2E88 74%,#FFA13B 100%)` |
| | Pergaminho | `linear-gradient(108deg,#B0722A 0%,#C99A4E 36%,#9A6B3A 68%,#A8452A 100%)` |
| | Revista | `linear-gradient(104deg,#E5372B 0%,#FFB43A 38%,#C6F24B 74%,#1F6FEB 100%)` |
| `--pop-ink` | Prisma | `linear-gradient(102deg,#0E9068 0%,#6D3EE8 52%,#E03C7C 100%)` |
| | Aurora | `linear-gradient(102deg,#D9481F 0%,#A63C9B 52%,#3E63C9 100%)` |
| | Afterglow | `linear-gradient(102deg,#7FB0FF 0%,#C3A6FF 46%,#FF8FC4 100%)` |
| | OLED | `linear-gradient(102deg,#63D8FF 0%,#B09CFF 46%,#FF7FB0 100%)` |
| | Pergaminho | `linear-gradient(102deg,#7A4416 0%,#9A6B2A 50%,#A8452A 100%)` |
| | Revista | `linear-gradient(102deg,#B8231A 0%,#C97A00 46%,#4E7C00 100%)` |
| `--pop-soft` | Prisma | `linear-gradient(115deg,rgba(95,227,182,.24),rgba(169,140,255,.24) 38%,rgba(255,158,196,.24) 70%,rgba(255,197,138,.26) 100%)` |
| | Aurora | `linear-gradient(120deg,rgba(255,143,107,.22),rgba(255,184,140,.22) 32%,rgba(217,167,255,.22) 66%,rgba(143,206,255,.24) 100%)` |
| | Afterglow | `linear-gradient(118deg,rgba(59,130,246,.22),rgba(139,92,246,.22) 38%,rgba(236,72,153,.22) 72%,rgba(251,146,60,.22) 100%)` |
| | OLED | `linear-gradient(118deg,rgba(0,209,255,.20),rgba(124,92,255,.20) 40%,rgba(255,46,136,.20) 74%,rgba(255,161,59,.20) 100%)` |
| | Pergaminho | `linear-gradient(115deg,rgba(176,114,42,.20),rgba(201,154,78,.20) 36%,rgba(154,107,58,.20) 68%,rgba(168,69,42,.20) 100%)` |
| | Revista | `linear-gradient(112deg,rgba(229,55,43,.20),rgba(255,180,58,.20) 36%,rgba(198,242,75,.22) 70%,rgba(31,111,235,.20) 100%)` |
| `--hl` | Prisma | `linear-gradient(100deg,#5FE3B6,#A98CFF 45%,#FF9EC4)` |
| | Aurora | `linear-gradient(100deg,#FF8F6B,#D9A7FF 50%,#8FCEFF)` |
| | Afterglow | `linear-gradient(100deg,#00D1FF,#7C5CFF 45%,#FF2E88)` |
| | OLED | `linear-gradient(100deg,#00D1FF,#7C5CFF 45%,#FF2E88)` |
| | Pergaminho | `linear-gradient(100deg,#C99A4E,#B0722A 60%,#A8452A)` |
| | Revista | `linear-gradient(100deg,#E5372B,#FFB43A 55%,#7EA300)` |

### 2.4 Energia (`--en-*`) e varredura

| Token | Prisma | Aurora | Afterglow | OLED | Pergaminho | Revista |
|-------|--------|--------|-----------|------|------------|---------|
| `--en-c1` | `var(--b1)` = `#CFF3E2` | `#FF8F6B` | `#3B82F6` | `#00D1FF` | `#C99A4E` | `#E5372B` |
| `--en-c2` | `var(--b3)` = `#FFD9C7` | `#8FCEFF` | `#EC4899` | `#FF2E88` | `#8F7654` | `#C6F24B` |
| `--en-w` / `--en-h` | 280 / 280 px | 300 / 300 | 420 / 420 | 150 / 150 | 260 / 260 | 320 / 320 |
| `--en-op` | `.42` | `.32` | `.40` | `.50` | `.24` | `.32` |
| `--en-dur` | `18s` | `22s` | `20s` | `11s` | `30s` | `14s` |
| `--en-blur` | `40px` | `42px` | `56px` | `18px` | `48px` | `34px` |
| `--en-y` / `--en-x` | `-8%` / `62%` | `-10%` / `66%` | `-14%` / `54%` | `26%` / `50%` | `-10%` / `70%` | `-12%` / `60%` |
| `--en-ring` | `0` | `0` | `.22` | `.85` | `0` | `.40` |
| `--en-g1` | `rgba(95,227,182,.20)` | `rgba(255,143,107,.22)` | `rgba(59,130,246,.26)` | `rgba(0,209,255,.24)` | `rgba(176,114,42,.16)` | `rgba(229,55,43,.20)` |
| `--en-g2` | `rgba(169,140,255,.18)` | `rgba(143,206,255,.18)` | `rgba(236,72,153,.22)` | `rgba(255,46,136,.20)` | `rgba(120,84,40,.14)` | `rgba(198,242,75,.18)` |
| `--sweep-blend` | `normal` | `normal` (herdado) | `screen` | `screen` | `normal` (herdado) | `normal` (herdado) |

Geometria do elemento: bolha 1 em `left:calc(x-w/2); top:calc(y-h/2)`; bolha 2 a 72% do tamanho, `left:calc(x-w*.36)`, `top:calc(100% - h*.30)`, delay −7 s; anel cônico `from 0deg, transparent 0 58%, en-c1 76%, en-c2 92%, transparent 100%`, máscara radial `transparent 56%, #000 60%`, rotação `1.7×en-dur` (`:180-195`). `enFloat`: translate 24,−18 e scale 1.12.

### 2.5 O que muda no leitor por tema

- **Prisma:** leitor = `bg` creme, `ink` roxo-escuro; gradiente de energia nos cantos com `en-g1/en-g2` (`:323-325`).
- **Aurora:** leitor creme quente; mesma estrutura.
- **Afterglow:** leitor escuro; energia azul/magenta; varredura em `screen`.
- **OLED:** leitor preto puro; anel neon bem visível (`.85`) e núcleo pequeno.
- **Pergaminho:** grão multiply sobre a tela (`.28`), manchas no fundo, grão extra no leitor (`::after`, opacidade .20), envelhecimento por página (ver §7). Bordas/raios continuam os do sistema.
- **Revista:** alterações estruturais no leitor e na estante:
  - `.cont`: raio 8, sombra dura `6px 6px 0 var(--ink)`;
  - `.stk`: raio 2, sombra dura `6px 6px 0 rgba(0,0,0,.92)`, wobble 4.5 s;
  - `.bk .cv`: raio 3, sombra `5px 5px 0 var(--ink)`;
  - `.more-bubble`: raio 6;
  - ticker 12 s; fogo 1.1 s; play do Continuar pulsa `firePulse 2s` (`:367-375`).

### 2.6 Blocos CSS literais

**Prisma**
```css
:root{
  --rs:1; --serif:'Newsreader',serif;
  --r1:#5FE3B6; --r2:#FF9EC4;
  --b1:#CFF3E2; --b2:#DED2FF; --b3:#FFD9C7; --b4:#FFC6E0;
  --bg:#FFF6EC; --ink:#1D1730; --ink2:#5C5470; --ink3:#8C83A0;
  --card:rgba(255,255,255,.72); --card2:rgba(255,255,255,.55);
  --glass-line:rgba(255,255,255,.9); --line:rgba(80,60,110,.10);
  --pop:linear-gradient(105deg,#5FE3B6 0%,#A98CFF 38%,#FF9EC4 70%,#FFC58A 100%);
  --pop-ink:linear-gradient(102deg,#0E9068 0%,#6D3EE8 52%,#E03C7C 100%);
  --pop-soft:linear-gradient(115deg,rgba(95,227,182,.24),rgba(169,140,255,.24) 38%,rgba(255,158,196,.24) 70%,rgba(255,197,138,.26) 100%);
  --on-pop:#1A1226; --shadow:rgba(120,80,120,.35); --blob-op:.85;
  --read-bg:var(--bg); --read-ink:var(--ink); --read-ink2:var(--ink2);
  --fire-glow:rgba(255,140,40,.55); --grain:none; --stain:none;
  --en-c1:var(--b1); --en-c2:var(--b3); --en-w:280px; --en-h:280px; --en-op:.42;
  --en-dur:18s; --en-blur:40px; --en-y:-8%; --en-x:62%; --en-ring:0;
  --en-g1:rgba(95,227,182,.20); --en-g2:rgba(169,140,255,.18); --sweep-blend:normal;
  --spring:linear(0,.12 6%,1.18 18%,.9 28%,1.04 42%,1);
  --pop-spring:linear(0,.2 10%,1.25 24%,.92 36%,1.03 52%,1);
  --hl:linear-gradient(100deg,#5FE3B6,#A98CFF 45%,#FF9EC4);
  --rc1:#5FE3B6; --rc2:#A98CFF;
}
```

**Pergaminho**
```css
[data-theme="pergaminho"]{
  --b1:#D9C49A; --b2:#C7AB78; --b3:#B98A55; --b4:#DCC9A6;
  --bg:#E9DCC4; --ink:#3A2A18; --ink2:#6B5334; --ink3:#8F7654;
  --card:rgba(255,250,238,.55); --card2:rgba(255,250,238,.38);
  --glass-line:rgba(255,252,242,.65); --line:rgba(90,66,35,.18);
  --pop:linear-gradient(108deg,#B0722A 0%,#C99A4E 36%,#9A6B3A 68%,#A8452A 100%);
  --pop-ink:linear-gradient(102deg,#7A4416 0%,#9A6B2A 50%,#A8452A 100%);
  --pop-soft:linear-gradient(115deg,rgba(176,114,42,.20),rgba(201,154,78,.20) 36%,rgba(154,107,58,.20) 68%,rgba(168,69,42,.20) 100%);
  --on-pop:#FBF4E4; --shadow:rgba(90,60,30,.45); --blob-op:.4;
  --read-bg:var(--bg); --read-ink:var(--ink); --read-ink2:var(--ink2);
  --hl:linear-gradient(100deg,#C99A4E,#B0722A 60%,#A8452A);
  --rc1:#B0722A; --rc2:#A8452A; --fire-glow:rgba(180,110,30,.55);
  --en-c1:#C99A4E; --en-c2:#8F7654; --en-w:260px; --en-h:260px; --en-op:.24;
  --en-dur:30s; --en-blur:48px; --en-y:-10%; --en-x:70%; --en-ring:0;
  --en-g1:rgba(176,114,42,.16); --en-g2:rgba(120,84,40,.14);
}
[data-theme="pergaminho"] .grain{opacity:.28}
[data-theme="pergaminho"] .bg::after{
  background:
    radial-gradient(120px 90px at 18% 28%,rgba(140,100,50,.16),transparent 70%),
    radial-gradient(90px 70px at 82% 62%,rgba(150,110,60,.14),transparent 70%),
    radial-gradient(160px 120px at 50% 96%,rgba(120,84,40,.12),transparent 70%);
  mix-blend-mode:multiply;
}
[data-theme="pergaminho"] .screen.read::after{opacity:.20;mix-blend-mode:multiply}
[data-theme="pergaminho"] .page::after{
  background:
    radial-gradient(120% 80% at 18% 8%,rgba(120,84,40,calc(var(--age,0)*.55)),transparent 68%),
    radial-gradient(90% 70% at 86% 92%,rgba(90,60,30,calc(var(--age,0)*.45)),transparent 70%);
  opacity:calc(.25 + var(--age,0)); transition:opacity .9s ease;
}
```

Os blocos de Aurora/Afterglow/OLED/Revista podem ser reconstruídos integralmente pelas tabelas 2.1–2.4; valores literais em `index.html:38-127`.

---

## 3. Estilos de leitura (`data-rstyle`) e presets

### 3.1 Estilos

Há **7 chips**: "Tema do app" (`data-rstyle` vazio) + 6 estilos explícitos. "Tema do app" usa os tokens do tema atual. Os demais sobrescrevem o leitor (`index.html:396-419`).

| Estilo | id | `read-bg` | `read-ink` | `read-ink2` | `rc1` / `rc2` | realce `--hl` |
|--------|----|-----------|------------|-------------|---------------|----------------|
| Tema do app | `app` | tema | tema | tema | tema | tema |
| Original | `original` | `#0A0A0B` | `#E9E4DC` | `#9C968E` | `#E8202E` / `#8E1B26` | `linear-gradient(100deg,#E8202E,#B33A46 55%,#7E5AA6)` |
| Quiet | `quiet` | `#2C2C30` | `#B4B0B8` | `#8D8994` | `#E5737B` / `#9C4E58` | `linear-gradient(100deg,#E5737B,#C9A0C4 55%,#8E7BC0)` |
| Paper | `paper` | `#EDEDEB` | `#1C1B1D` | `#5A595E` | `#E8202E` / `#8E1B26` | `linear-gradient(100deg,#E8202E,#D96A3C 55%,#7E5AA6)` |
| Bold | `bold` | `#FFFFFF` | `#000000` | `#4A4A4A` | `#E8202E` / `#8E1B26` | `linear-gradient(100deg,#E8202E,#D96A3C 55%,#7E5AA6)` |
| Calm | `calm` | `#F0E3CC` | `#3D2F22` | `#6E5C49` | `#B23A2E` / `#7E5AA6` | `linear-gradient(100deg,#B23A2E,#C98A3A 55%,#7E5AA6)` |
| Focus | `focus` | `#FBF6E8` | `#29251F` | `#5E574C` | `#E8202E` / `#B23A2E` | `linear-gradient(100deg,#E8202E,#C98A3A 55%,#7E5AA6)` |

| Estilo | `--card` / `--card2` | `--glass-line` | `--line` | `--shadow` | Peso do texto |
|--------|-----------------------|----------------|----------|------------|----------------|
| original | `rgba(255,255,255,.09)` / `.055` | `rgba(255,255,255,.16)` | `rgba(255,255,255,.12)` | `rgba(0,0,0,.65)` | 400 |
| quiet | `.09` / `.055` | `.15` | `.10` | `rgba(0,0,0,.55)` | 400 |
| paper | `.66` / `.44` | `.90` | `rgba(60,50,40,.12)` | `rgba(60,50,40,.25)` | 400 |
| bold | `rgba(0,0,0,.05)` / `.035` | `.12` | `.14` | `rgba(0,0,0,.25)` | **700** (`--read-weight`) |
| calm | `rgba(255,250,238,.6)` / `.4` | `.75` | `rgba(90,66,35,.18)` | `rgba(90,60,30,.35)` | 400 |
| focus | `rgba(255,255,255,.7)` / `.46` | `.92` | `rgba(70,58,38,.12)` | `rgba(70,58,38,.22)` | 400 |

Swatches exibidos nos chips (`renderStyles`, `:1186-1197`): `app` = `var(--bg)`/`var(--ink)`; demais pares iguais aos acima. O chip mostra "Aa" no estilo e o nome traduzido.

### 3.2 Espaçamento (`data-rsp`)

**Correção da premissa:** existem **3 presets de espaçamento**, não 5 (os 5 são as fontes). (`index.html:421-423`, `1181-1185`)

| id | Nome pt | `--lh` | `--pgap` |
|----|---------|--------|----------|
| `compact` | Compacto | `1.55` | `.9em` |
| `comfortable` (default) | Confortável | `1.72` | `1.25em` |
| `relaxed` | Amplo | `1.85` | `1.55em` |

Os chips desenham 3 linhas de 46×2 px com espaçamentos 1/3/6 px (`:504-517`). A UI declara mínimo 1.5× (WCAG 2.2).

### 3.3 Tamanho do texto

- `--rs` default `1`; faixa `0.85`–`2` (85%–200%), passo 10% (`:1236-1243`).
- Multiplica: `h2` 30→`calc(30px*--rs)`, corpo 18→`calc(18px*--rs)`, capitular 50→`calc(50px*--rs)`.
- Não altera margens, padding, UI, título de capítulo do topo nem largura de linha (68ch), provocando repaginação.

### 3.4 Fonte de leitura

| id | Nome | `font-family` | Observação |
|----|------|---------------|------------|
| `literata` (default) | Literata | `'Literata',serif` | fonte do app de referência; variável 200–900 |
| `news` | Newsreader | `'Newsreader',serif` | serif editorial; variável 200–800 |
| `lora` | Lora | `'Lora',serif` | serif 400–700 |
| `sans` | Sans | `'Google Sans Flex',system-ui,sans-serif` | sans de UI |
| `atkinson` | Atkinson | `'Atkinson Hyperlegible',sans-serif` | baixa visão (Braille Institute), 400/700 |

`setFace` troca `--serif` e repagina (`:1246-1266`). O valor inicial de `--serif` é Newsreader, mas o boot chama `setFace('literata')`.

---

## 4. Tipografia

### 4.1 Famílias e pesos

| Família | Uso | Eixos/pesos | Arquivo |
|---------|-----|-------------|---------|
| Google Sans Flex | UI inteira | 100–1000; `wdth` 100%; `opsz` 6–144 (protótipos) | `f16.woff2`, `f17.woff2` |
| Newsreader | capas, citações, fallback do corpo | 200–800 normal + itálico | `f3/f4/f6/f7.woff2` |
| Literata | corpo (default) | 200–900 | `literata.ttf` |
| Lora | corpo alternativo | 400–700 normal + itálico | `lora1-4.woff2` |
| Atkinson Hyperlegible | corpo acessível | 400/700 | `atkinson1-4.woff2` |
| Material Symbols Rounded | ícones | `FILL 0–1`, `wght 100–700`, `GRAD`, `opsz 20–48` | `icons.woff2` (5,4 MB) |

Pesos de UI usados: 350, 400, 450, 500, 550, 600, 650, 700, 800. O título do sheet usa `font-variation-settings:'wght' 800,'wdth' 112,'opsz' 144` (`:454-455`).

### 4.2 Escala de tamanhos (px)

| Contexto | Tamanho / peso / line-height / tracking |
|----------|------------------------------------------|
| Relógio do timer | 46 / 700 / 1 / −.045em; ":" 26 |
| Número do ritmo | 44 / 700 / — / −.05em (texto com gradiente) |
| H1 Início, Ajustes, Buscar, Trechos | 30 / 700 / 1.02 / −.045em |
| H1 Ritmo | 28 / 700 / — / −.045em |
| Título de sheet | 20 / 800 / — / −.035em (wdth 112) |
| Corpo do leitor | 18×rs / 400 (Bold 700) / 1.72 / .002em |
| H2 do leitor | 30×rs / 600 / 1.1 / −.01em |
| Capitular | 50×rs / 500 / .78 |
| Título de capa (estante) | 11 / 500 Newsreader / 1.13 |
| Título de capa (leque) | 11.5 / 500 Newsreader / 1.12 |
| Citação do leque | 16.5 / 400 Newsreader / 1.36 / −.005em |
| Trecho da lista | 12.5 / 400 Newsreader / 1.34 |
| Título "Continuar" | 14.5 / 700 / — / −.02em |
| Texto de stats | 17 / 700 / — / −.025em |
| Título card ritmo | 15.5 / itálico / 1.5 |
| Label de seção | 9.5 / 650 / — / .18em, uppercase |
| Label uppercase pequena | 8–9 / 600–700 / — / .1–.2em |
| Microtexto | 7.5–10.5 / 450–700 |

### 4.3 Line-height e tracking

- UI compacta: 1.02–1.2; parágrafos de cartões 1.34–1.5; leitor 1.55/1.72/1.85.
- Tracking: títulos −.035 a −.05em; corpo do leitor +.002em; labels uppercase +.1 a +.2em.
- `text-wrap:balance` no H2 do leitor; `hyphens:auto` e `overflow-wrap:break-word` no corpo.

---

## 5. Espaçamento, grade e breakpoints

Não há grade 4/8 formal; a escala é ad hoc. Valores recorrentes: 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 16, 18, 20, 22, 24, 26, 28, 30, 34, 36, 38, 40, 44, 46, 48, 50, 52, 54, 56, 58, 60, 62, 64, 70, 74, 80, 86, 90, 96, 98, 106, 108, 118, 134, 136, 146, 156, 216, 236, 286, 330.

| Regra | Valor |
|-------|-------|
| Largura máx. do app | 430 px; altura máx. 900 px |
| Padding horizontal das telas | 20 px |
| Padding topo | `max(18px, env(safe-area-inset-top))` |
| Padding inferior das telas | 108 px (para o dock) |
| Largura de leitura | `max-width:68ch` |
| Sheet | `max-height:86%`, padding 18 |
| Lista do índice | `max-height:48vh` |
| Breakpoint desktop | `min-width:520px` (moldura com raio 44) |
| Media queries | `prefers-reduced-motion`, `hover:hover`, `@supports linear()` |
| Safe areas | topo, dock, rbub, sheet e FAB |
| Alvos mínimos | 30–62 px (ver §11) |

---

## 6. Componentes

### 6.1 Glass / superfície base
```css
background:var(--card);
backdrop-filter:blur(20px) saturate(150%);
box-shadow:0 1px 0 var(--glass-line) inset, 0 0 0 1px var(--glass-line),
           0 18px 34px -22px var(--shadow);
```
(`:205-206`). No port sem blur: usar superfície sólida equivalente + borda 1 px; manter a geometria e a sombra.

### 6.2 Cards de livro / capas
- **Estante (strip):** card 96 px; capa 134 px; raio `5 13 13 5`; gradiente `155deg, c1, c2`; brilho radial no canto superior direito; progresso 7.5 px no topo; título 11 px Newsreader embaixo; nome 10 px e autor 9 px fora da capa; sombra `0 18 26 -16`; espaçamento 11 px; scroll horizontal sem barra (`:295-305`).
- **Leque:** 3 capas absolutas com posições/rotações fixas; sombra e wobble; `--dl` 0/.6/1.2 s; capa central maior e z2 (`:243-260`).
- **Continuar:** mini-capa 54×60 r14; kicker 8 px uppercase .17em; título 14.5; progresso 9.5; play 44 px branco; gradiente animado `hue 9s` (`:228-241`).
- **Sobre este livro:** capa 64×92 r `5 12 12 5`; título 16/800; autor 11; meta 9; descrição 12; botões 46 px; perigo `#E5372B` (`:722-735`, `:1914-1929`).

### 6.3 Anel de progresso / streak
- Anel 62 px, cônico, `::before` inset 5 com `bg`; texto 13/700 + "/meta" 8/600 `ink3`; estado `.done`: ring inset 2 `r2` + animação `ringPop .7s pop-spring` (`:278-289`, `:648-649`).
- Streak: pill 18 px de raio, fogo 19 px com `drop-shadow(0 3px 8px fire-glow)` e `flicker 1.8s`; número e label "seguidos" 8 px (`:212-225`).

### 6.4 Ticker
36 px, raio 12, `card2`, máscara lateral 26 px; track gap 26, 10.5/600, marquee 20 s linear; ícones 13 px com gradiente textual; pausa por toque, hint `pause` à direita; Revista 12 s (`:262-274`, `:2191-2194`).

### 6.5 Botões
| Tipo | Altura | Raio | Fundo | Texto |
|------|--------|------|-------|-------|
| Primário | 52 | 26 | `--pop` animado 200% | `--on-pop` 14/700; ícone 19 |
| Ghost | 44 | 22 | `--card` + ring | `--ink2` 12/600; ícone 17 |
| Perigo | 46 | 23 | `--card2` | `#E5372B` 12 |
| Dock | 54×54 | 50% | `--card`; ativo `--pop` | ícone 22 |
| Leitor | 58×58 | 50% | `--card`; ativo `--pop` | ícone 23 |
| FAB | 54×54 | 50% | `--pop` animado | ícone 24, FILL 1 |
| Ícone pequeno | 30–40 | 12–50% | `--card`/`card2` | 16–18 |

Pressão: `scale .94` (botões), `.97` (capas), `tcard .97`; hover de ícone somente em `hover:hover`.

### 6.6 Ícones (Material Symbols Rounded) e onde aparecem

| Ícone | Onde |
|-------|------|
| `auto_stories` | dock Início |
| `format_quote` | dock Trechos, ticker, lista |
| `insights` | dock Ritmo |
| `tune` | dock Ajustes |
| `search` | lupa da estante, busca, campo |
| `add` | FAB importar |
| `play_arrow` | Continuar, timer, retomar |
| `pause` | timer, ticker |
| `schedule` | ticker |
| `local_fire_department` | ticker, stats |
| `menu_book` | ticker, "Abrir" |
| `close` | sheets |
| `arrow_back` | leitor, busca |
| `arrow_forward` | busca |
| `timer` | pill do cronômetro |
| `bookmark_border` / `bookmark` | marcador |
| `chevron_left` / `chevron_right` | páginas, lista |
| `keyboard_arrow_down` | sair do leitor |
| `text_fields` | Aparência |
| `crop_portrait` / `swipe_vertical` | modo Página/Rolagem |
| `check` | tema ativo |
| `upload_file` | importar |
| `delete` | remover livro/marcador |
| `travel_explore` | "Encontrar este livro" |
| `ios_share` | compartilhar |
| `content_copy` | copiar |
| `visibility` | eyecare |

Fonte: `FILL 0, wght 300, GRAD 0, opsz 24`; ativo `FILL 1, wght 500`; pressão `FILL 1, wght 520, GRAD 25`; hover `FILL .55, wght 420, GRAD 30` (`:137-143`, `:631-644`).

### 6.7 Barra do leitor e painel Aparência
- Barra superior já descrita em §1.3; barra de progresso 3 px.
- Painel Aparência: título 20/800; segmento Página/Rolagem com thumb deslizante 36 px; switch de foco 48×28; stepper A−/A+ 40 px; chips de fonte (padding 9 13, raio 16, "Aa" 15); chips de estilo (swatch 34×26 r7); chips de espaçamento (3 linhas 46×2).

### 6.8 Índice / marcadores
- Lista gap 6, `max-height:48vh`, sem scrollbar; linha padding 10 12 r14; título 12.5/650; página 10 tabular; ativa `--pop`; desabilitada opacity .45; marcador com botão deletar 30 px (`:736-749`).
- Marcador salva `gi` do primeiro bloco, capítulo, texto de até 180 caracteres e timestamp (`:1896-1901`).

### 6.9 Modal "Sobre este livro"
Sheet com `background-color:var(--bg)` + `background-image:linear-gradient(180deg,var(--pop-soft),transparent 46%)` (`:753`). Estrutura: capa/meta → descrição → Abrir/Encontrar → Remover. Remover exige 2 toques em 4 s: o botão vira "Confirmar?" e volta ao normal após 4,1 s (`:2086-2097`).

### 6.10 Toasts
`bottom:96px`, centralizado, fundo `--ink`, texto `--bg` 11.5/600, raio 20, padding 10 16, `nowrap`, fade .25 s + translate .45 spring; 1,6 s (`:755-759`, `:1380-1388`).

### 6.11 Outros
- **Skeleton:** 96×134 r `5 13 13 5`, shimmer 1,3 s (`:651-653`).
- **Eyecare:** pill 86% máx., fundo card, ícone `visibility` em `rc1` (`:661-667`).
- **Theme card:** preview 56 px r12 com "bolinha" 22 e "linha" 5 brancas; ativo ring 2 px ink + check 18 (`:671-683`).
- **Idioma:** chips com padding 10 14 r16; ativo `--pop` (`:717-721`).
- **Busca:** descrito em §1.3.
- **Heatmap:** 10 colunas, células quadradas r4, níveis de `ink` com opacidades .14/.34/.62; hoje outline 1.5 (`:608-624`).

---

## 7. Movimento

### 7.1 Curvas
```css
--spring:linear(0,.12 6%,1.18 18%,.9 28%,1.04 42%,1);
--pop-spring:linear(0,.2 10%,1.25 24%,.92 36%,1.03 52%,1);
```
Se `linear()` não for suportado: `ease-out` (`:141-143`, `:627-630`). No port, aproximar por mola física (damping ~0.7, resposta ~0.35–0.5 s).

### 7.2 Tabela de animações

| Nome | Onde / gatilho | Duração | Easing | Efeito |
|------|----------------|---------|--------|--------|
| `screenIn` | troca de tela | .42 s | spring | fade + 12 px + scale .985 |
| `pageInFwd` / `pageInBack` | virada de página | .5 s | spring | ±16% + scale .985 |
| `sweepGo` | toda virada | .66 s | ease-out | varredura ±28%, opacidade 0→.95→0 |
| `aging` | Pergaminho, por página | .9 s | ease | sepia .16 + brightness .97 |
| sheet | abrir/fechar | .34 s | spring | translateY 103%→0 |
| scrim | abrir/fechar | .26 s | linear | opacidade 0→1 |
| toast | mostrar | .25/.45 s | ease/spring | fade + 14 px |
| `seg` thumb | trocar modo | .38 s | spring | translate/width |
| switch | foco | .3 s | spring | knob 20 px |
| press | botão/capa | .3 s | spring | scale .94/.97 |
| ícone | pressão/hover | .32 s | ease/spring | eixos variáveis |
| `riseIn` | cards da estante | .5 s | spring | 14 px + scale .97, stagger 45 ms |
| `cardIn` | cartões de trecho | .5 s | pop-spring | 26 px + scale .9, stagger 70 ms |
| `cellIn` | heatmap | .4 s | spring | scale .35, stagger 11 ms |
| `grow` | barras do ritmo | 1.2 s | cubic-bezier(.2,.7,.2,1) | altura 6%→h, stagger 55 ms |
| `ringPop` | meta batida | .7 s | pop-spring | scale 1→1.14→1 |
| `flicker` | fogo | 1.8 s | ease-in-out | rotação/scale |
| `firePulse` | ícone live/Revista | 1.8–2 s | ease-in-out | scale 1↔1.16 |
| `hue` | gradientes | 9 s | ease-in-out | background-position 0↔100% |
| `drift` | bolhas de fundo | 28–36 s | ease-in-out alternate | 16,−18 + scale 1.1 |
| `enFloat` | energia | 11–30 s | ease-in-out alternate | 24,−18 + scale 1.12 |
| `enSpin` | anel de energia | 1.7×`en-dur` | linear | 360° |
| `wobble` | capas do leque | 8 s (4.5 Revista) | ease-in-out | ±2° + −6 px |
| `marquee` | ticker | 20 s (12 Revista) | linear | −50% |
| `shimmer` | skeleton | 1.3 s | linear | background-position |
| bump | borda no limite | 240 ms | ease-out | ±10 px e volta |

### 7.3 Virada de página (mola/energia)
1. Página nova entra de ±16% com spring e scale .985.
2. `.sweep` cruza a tela com gradiente `104deg` usando `en-g1/en-g2`; `mix-blend-mode` do tema (`normal` ou `screen`).
3. No Pergaminho, a página recebe `.aging` (sepia) e `--age` cresce por índice (`min(.45, i*.06)`); o `::after` escurece as bordas.
4. No limite (primeira/última), `bump` desloca o palco ±10 px.
5. **Não há curl 3D.** O README chama de "movimento AI Era".

### 7.4 `prefers-reduced-motion`
```css
@media (prefers-reduced-motion: reduce){
  *,*::before,*::after{animation:none!important;transition:none!important}
}
```
(`:761-763`). Pressões e entradas escalonadas só existem em `no-preference` (`:631-641`).

---

## 8. Leitor: paginação, modos e persistência

### 8.1 Modos
- **Página (`page`, default):** páginas absolutas de altura `--page-h` = altura do `rstage`; uma visível por vez (`.page.on`).
- **Rolagem (`scroll`):** páginas relativas, `scroll-snap-type:y mandatory`, `scroll-snap-align:start`; navegação por `scrollTo` suave e `scrollsnapchange` (fallback `IntersectionObserver` threshold .6) (`:327-334`, `:1579-1591`, `:2139-2145`).
- **Foco (`focus`):** esconde topo e bolhas; toque no meio alterna UI; auto-oculta em 4 s. Persistido (`:1678-1699`).

### 8.2 Algoritmo de paginação (`:1422-1560`)
1. **Medição:** um `.measure` invisível replica a página e o artigo com as mesmas métricas; mede `scrollHeight` e `over`.
2. **Átomos:** parágrafos são divididos em frases por regex `[^.!?…]*[.!?…]+["'”’)\]]*\s*|[^.!?…]+`; a capitular `.first` fica grudada na primeira palavra; elementos inline são mantidos.
3. **Split de bloco:** se o parágrafo cabe sozinho, mantém inteiro. Se não cabe (ou há título reservado), quebra por frases; se uma frase ainda não cabe, quebra por palavras **sem perder texto** (perde marcação inline — `shortcut` declarado em `:1482-1484`). Se resultar em menos de 2 partes, mantém o parágrafo inteiro e ele vai para a página seguinte.
4. **Montagem:** percorre blocos; **capítulo novo começa em página nova** (`b.ch !== prevCh`); ao encher, fecha a página; se o último bloco for título (`H2`/`.bk`), o título migra para a próxima página; se o próximo bloco não couber nem na página nova, fecha a página só com o título (`:1522-1538`).
5. **Rebalanceio:** da penúltima página para trás, move o último bloco da página A para o início da B somente se: não for título, não cruzar capítulo, couber em B, A não ficar abaixo de 45% da capacidade e o movimento reduzir o desvio da média (`:1539-1558`).
6. **Âncora:** `pager.anchor = gi` do primeiro bloco da página; ao repaginar (fonte/tamanho/rotação), encontra a primeira página cujo último `gi >= anchor` (`:1654-1668`).
7. **Progresso:** `(i+1)/pages.length`, salvo a cada `showPage` (`:1607`). Ao abrir, se progresso > 2%, vai para `round(pr*pages)-1` (`:1781-1783`).
8. **Repaginação:** `ResizeObserver` no `rstage` e `document.fonts.ready` (`:2245-2247`).

### 8.3 Navegação
- Bordas: <28% anterior, >72% próxima, meio alterna UI.
- Botões `chevron_left/right`.
- Teclado: setas esquerda/direita somente na tela de leitura (`:2132-2136`).
- Rolagem: swipe vertical com snap; `flash()` também dispara sweep/aging.
- Título do capítulo truncado em 25 caracteres + "…" (`:1605`).
- Índice: primeira página de cada capítulo; linha atual destacada; marcadores por `gi` (`:1833-1874`).

### 8.4 Cronômetro, meta e eyecare
- Inicia ao entrar no leitor; pausa ao sair (`go()` em `:1371-1372`).
- Tick de 1 s; delta limitado a 30 s; grava segundos por dia UTC (`toISOString().slice(0,10)`) (`:1299-1316`).
- Sessão não persiste; o total do dia persiste.
- Meta 5–120 min, passo 5; anel e "Hoje: N de M min".
- Aos 20 min do dia, mostra eyecare uma vez por execução, por 12 s (`:1309-1313`).
- Não há pausa automática por visibilidade de aba no código (apesar do README dizer "aba visível") — **limitação/desconhecido**.

### 8.5 Erros e estados
- EPUB sem capítulos: toast "Este EPUB não tem capítulos legíveis".
- Falha ao ler: toast.
- Busca sem rede: nota "Sem internet agora".
- Importação fora do Android: toast "A importação de EPUB só funciona no app Android".
- Livro sem capa: gradiente `c1/c2` (importado default `#2A2050/#5B3F8E`).
- Sem TTS, recap IA, PDF, DRM, sincronização (README).

---

## 9. i18n

### 9.1 Idiomas

| id | Nome | BCP-47 | Gutendex |
|----|------|--------|----------|
| `en` | English | `en` | `en` |
| `pt-BR` | Português (BR) | `pt-BR` | `pt` |
| `pt-PT` | Português (PT) | `pt-PT` | `pt` |
| `es` | Español | `es` | `es` |
| `fr` | Français | `fr` | `fr` |

(`i18n.js:4-10`)

### 9.2 Mecanismo
- **Chave = texto em pt-BR.** `t('chave', ...args)` busca `I18N.dict[lang][chave]`; se ausente, retorna a própria chave. Substitui `{0}`, `{1}` (`index.html:1107-1111`).
- Textos estáticos: `trNodes` percorre nós de texto, guarda o original em `__pt` e substitui pelo valor do dicionário; atributos (`aria-label`, `placeholder`, `title`) **não** são traduzidos por esse caminho (`:1113-1129`). Placeholders e alguns labels são definidos explicitamente no JS (`:1966-1967`, `:2032-2033`).
- `applyLang` ajusta `<html lang>`, traduz nós e re-renderiza home, dia, timer, leque, fontes, estilos, espaçamentos, idiomas, índice e marcador (`:2027-2040`).
- Detecção: `navigator.language`; `pt-pt` → pt-PT; qualquer `pt` → pt-BR; `es`, `fr`, senão `en` (`:1099-1105`).
- Dicionários: en 170 chaves, es 168, fr 168, pt-PT 100. **pt-PT é parcial** e cai no pt-BR nas chaves ausentes (`i18n.js:94-144`).

### 9.3 Convenção e grupos de chaves

Convenções:
- Frase completa em pt-BR, capitalização de interface, sem ponto final salvo frases.
- Placeholders `{0}`, `{1}`.
- Algumas chaves contêm HTML (`<b>` na nota de armazenamento) e não são traduzíveis por nó de texto — risco.
- Meses e dias são chaves próprias (`Janeiro`…`Dezembro`; `S D T Q Q S S`).
- Chaves de aria/role em markup estático permanecem em português (ver §11).

Grupos (lista representativa; mapa completo em `i18n.js`):

| Grupo | Exemplos de chave |
|-------|-------------------|
| Navegação/global | `Sua`, `biblioteca`, `Continuar`, `Na estante`, `Buscar livros`, `Trechos`, `Seu ritmo`, `Ajustes`, `Idioma`, `Sobre` |
| Home | `{0} livros`, `{0} livros · {1} em andamento`, `Faltam {0} minutos`, `Faltam {0} minuto`, `Meta batida`, `{0} esta semana`, `{0} dias seguidos`, `{0} trechos salvos`, `{0} livro concluído`, `Retomar leitura de {0}`, `Abrir {0}` |
| Leitor | `Capítulo {0}`, `Cronômetro de leitura`, `Salvar marcador`, `Marcador salvo`, `Marcador removido`, `Página anterior`, `Próxima página`, `Voltar para a estante`, `Ajustar aparência do texto`, `Páginas do livro` |
| Aparência | `Aparência`, `Virada de página`, `Página`, `Rolagem`, `Modo foco`, `Tela cheia · toque no meio para ver os menus`, `Tamanho do texto`, `Fonte`, `Estilo de leitura`, `Espaçamento`, `Página · toque nas bordas para virar`, `Rolagem · deslize para virar a página`, `Fonte {0}`, `Estilo {0}`, `Espaçamento {0}`, `Texto {0}%`, `Tema {0}` |
| Timer | `Tempo de leitura`, `Sessão de leitura`, `Hoje: {0} de {1} min`, `Contando agora`, `Pausado`, `Pausar`, `Continuar leitura`, `Zerar sessão`, `Sessão zerada · o tempo de hoje continua na meta` |
| Índice | `Índice`, `Capítulos`, `Marcadores`, `Nenhum marcador neste livro`, `Ir para` |
| Busca | `Título ou autor`, `Domínio público · Project Gutenberg`, `Priorizando {0}`, `Nenhum resultado`, `Buscando…`, `Adicionar`, `Na estante ✓`, `Sem internet agora`, `Baixando livro…` |
| Livro | `Sobre este livro`, `Abrir`, `Encontrar este livro`, `Remover da estante`, `Removido da estante`, `{0} capítulos`, `Domínio público`, `EPUB importado`, `Sem descrição.`, `Amostra` |
| Ritmo | `lidos nesta semana`, `Sequência`, `recorde: {0}`, `Média`, `por dia`, `salvos`, `Últimos 30 dias`, `{0} de {1} dias na meta`, `menos`, `mais`, `Trecho da semana` |
| Ajustes | `Cor, leitura e hábito`, `Tema do app`, `Pastel · claro`, `Quente · claro`, `Neon · escuro`, `Preto puro · energia`, `Papel envelhecido · tinta sépia`, `Risograph · cores vivas`, `Armazenamento`, `Livros no armazenamento`, `Importar`, `Hábito`, `Meta diária` |
| Toasts | `Texto copiado`, `Não foi possível copiar`, `Não foi possível compartilhar`, `Ticker pausado`, `Ticker rodando`, `Confirmar?`, `Removido da estante` |

### 9.4 Exemplos por idioma

| pt-BR (chave) | en | es | fr |
|---|---|---|---|
| `Sua` | Your | Tu | Votre |
| `biblioteca` | library | biblioteca | bibliothèque |
| `Continuar` | Continue | Continuar | Continuer |
| `Na estante` | On the shelf | En la estantería | Sur l'étagère |
| `Trechos` | Quotes | Citas | Citations |
| `Seu ritmo` | Your rhythm | Tu ritmo | Votre rythme |
| `Ajustes` | Settings | Ajustes | Réglages |
| `Aparência` | Appearance | Apariencia | Apparence |
| `Virada de página` | Page turn | Paso de página | Tourne-page |
| `Modo foco` | Focus mode | Modo concentración | Mode focus |
| `Tamanho do texto` | Text size | Tamaño del texto | Taille du texte |
| `Estilo de leitura` | Reading style | Estilo de lectura | Style de lecture |
| `Espaçamento` | Spacing | Interlineado | Interligne |
| `Índice` | Contents | Índice | Sommaire |
| `Marcadores` | Bookmarks | Marcadores | Signets |
| `Meta batida` | Goal reached | Objetivo cumplido | Objectif atteint |
| `Faltam {0} minutos` | {0} minutes to go | Faltan {0} minutos | Encore {0} minutes |
| `Sobre este livro` | About this book | Sobre este libro | À propos de ce livre |
| `Encontrar este livro` | Find this book | Encontrar este libro | Trouver ce livre |
| `Remover da estante` | Remove from shelf | Quitar de la estantería | Retirer de l'étagère |
| `Título ou autor` | Title or author | Título o autor | Titre ou auteur |

Mapa completo: `i18n.js:12-93` (en), `94-144` (pt-PT), `145-223` (es), `224-302` (fr).

---

## 10. Modelo de dados local

Chave prefixo `estante.`; valores JSON; leitura/escrita silenciosa com try/catch (`index.html:1090-1094`).

| Chave | Tipo | Default | Conteúdo |
|-------|------|---------|----------|
| `estante.theme` | string | `'prisma'` | `prisma\|aurora\|afterglow\|oled\|pergaminho\|revista`; migra `'velho'`→`'pergaminho'` |
| `estante.font` | number | `1` | 0.85–2, passo .1 |
| `estante.face` | string | `'literata'` | `literata\|news\|lora\|sans\|atkinson` |
| `estante.style` | string | `'app'` | `app\|original\|quiet\|paper\|bold\|calm\|focus` |
| `estante.spacing` | string | `'comfortable'` | `compact\|comfortable\|relaxed` |
| `estante.goal` | number | `20` | minutos/dia, 5–120 |
| `estante.today` | number | `18` | legado de demonstração (min); migra para `secs` |
| `estante.secs` | object | `{}` | `{ "YYYY-MM-DD": segundos }` (dia UTC) |
| `estante.books` | array | `[]` | livros (shape abaixo) |
| `estante.marks` | array | `[]` | marcadores |
| `estante.progress` | object | `{}` | `{ bookId: 0..1 }` |
| `estante.lastId` | string\|null | `null` | último livro aberto |
| `estante.seeded` | boolean | `false` | se os 5 livros-semente já foram inseridos |
| `estante.lang` | string | detectado | `en\|pt-BR\|pt-PT\|es\|fr` |
| `estante.mode` | string | `'page'` | `page\|scroll` |
| `estante.focus` | boolean | `false` | modo foco |

Shapes:
```js
Book = {
  id, title, author, desc, c1, c2, source: 'seed'|'epub'|'gutenberg',
  public: boolean, lang, chapters: Chapter[], added: timestamp
}
Chapter = { title, text: string[] }   // text: parágrafos; \n vira <br>
Mark = { id, bookId, ch, gi, text, ts }
Secs = { '2026-12-08': 1234 }
```
Importado: defaults `title:'Sem título'`, `author:''`, `c1:'#2A2050'`, `c2:'#5B3F8E'`, `source:'epub'`, `public:false`, `lang:state.lang` (`:1790-1794`). Gutenberg: `id:'gut-<id>'`, `source:'gutenberg'`, `public:true` (`MainActivity.java:251-263`). Sementes em `library.js:3-84`:

| id | Título | Autor | lang | c1 / c2 | Cap. |
|----|--------|-------|------|---------|------|
| `seed-casmurro` | Dom Casmurro | Machado de Assis | pt-BR | `#1F4A48` / `#37827A` | 2 |
| `seed-lusiadas` | Os Lusíadas | Luís de Camões | pt-PT | `#4A2A1E` / `#8A5A3A` | 2 |
| `seed-pride` | Pride and Prejudice | Jane Austen | en | `#3A2A50` / `#7A5A9E` | 2 |
| `seed-quijote` | Don Quijote de la Mancha | Miguel de Cervantes | es | `#4A3A1E` / `#A98A34` | 2 |
| `seed-miserables` | Les Misérables | Victor Hugo | fr | `#2A2A34` / `#5B5B6E` | 2 |

Regras: `pct = round(progress*100)`; "em andamento" = 0 < pct < 90; removido apaga `progress` e ajusta `lastId`. Android guarda `bg` e `light` em `SharedPreferences("estante")` para as barras (`MainActivity.java:46-51`, `:101-115`). Não há versão de schema, exportação nem backup (`allowBackup=false`).

---

## 11. Acessibilidade

### 11.1 Foco e teclado
```css
:focus-visible{outline:2px solid var(--ink);outline-offset:2px;border-radius:12px}
```
(`:145`). Setas ←/→ viram página no leitor. Não há handler de Escape nem focus trap nos sheets; o scrim fecha por toque e o back Android fecha (`:2158-2159`, `:2215-2222`). `rstage` tem `tabindex="0"`, `role="region"`, `aria-label="Páginas do livro"`.

### 11.2 ARIA e rótulos (inventário)

| Elemento | Atributos |
|----------|-----------|
| Telas | `aria-label` ("Início", "Leitura", "Buscar livros", "Trechos", "Seu ritmo", "Ajustes") |
| Dock | `nav aria-label="Navegação principal"`; botões com `aria-label` |
| Streak | `aria-label="12 dias seguidos de leitura"` |
| Botões só-ícone | `aria-label` em voltar, busca, importar, timer, marcador, Aa, páginas, fechar |
| Marcador | `aria-pressed` |
| Timer | `aria-expanded`; switch de foco `role="switch" aria-checked` |
| Abas | `role="tablist"`, `role="tab"`, `aria-selected` |
| Chips | `aria-pressed` |
| Leque | `aria-live="polite"` |
| Toast | `role="status" aria-live="polite"` |
| Ticker | `aria-hidden="true"`, mas clicável (sem rótulo — **lacuna**) |
| Eyecare | `role="status"` |
| Resultados | imagens decorativas `alt=""` |

**Lacunas:** `aria-label` estáticos não passam pelo i18n; o modo foco não tem atalho de teclado; o toque longo para "Sobre este livro" não tem equivalente acessível (só o clique abre o livro); heatmap não tem rótulos; páginas não são anunciadas por live region.

### 11.3 Contraste medido (WCAG)

Pares principais (calculado a partir dos tokens):

| Par | Razão | AA normal (4.5) | AA grande/UI (3.0) |
|-----|-------|-----------------|--------------------|
| Prisma `ink`/`bg` | 16,14 | ✅ | ✅ |
| Prisma `ink2`/`bg` | 6,64 | ✅ | ✅ |
| Prisma `ink3`/`bg` | 3,35 | ❌ | ✅ |
| Prisma `on-pop` pior stop (lilás) | 6,80 | ✅ | ✅ |
| Pergaminho `ink`/`bg` | 10,17 | ✅ | ✅ |
| Pergaminho `ink2`/`bg` | 5,32 | ✅ | ✅ |
| Pergaminho `ink3`/`bg` | 3,17 | ❌ | ✅ |
| Pergaminho `on-pop` pior stop (âmbar) | **2,33** | ❌ | ❌ |
| Aurora `ink`/`bg` | 14,74 | ✅ | ✅ |
| Aurora `ink3`/`bg` | 2,99 | ❌ | ❌ |
| Afterglow `ink`/`bg` | 16,52 | ✅ | ✅ |
| Afterglow `ink3`/`bg` | 3,80 | ❌ | ✅ |
| OLED `ink`/`bg` | 18,92 | ✅ | ✅ |
| OLED `ink3`/`bg` | 3,31 | ❌ | ✅ |
| Revista `ink`/`bg` | 16,42 | ✅ | ✅ |
| Revista `ink3`/`bg` | 2,78 | ❌ | ❌ |
| Revista `on-pop` pior stop (azul) | 4,00 | ❌ | ✅ |
| Original `ink`/`bg` | 15,64 | ✅ | ✅ |
| Quiet `ink`/`bg` | 6,52 | ✅ | ✅ |
| Paper `ink`/`bg` | 14,64 | ✅ | ✅ |
| Bold `ink`/`bg` | 21,00 | ✅ | ✅ |
| Calm `ink`/`bg` | 10,17 | ✅ | ✅ |
| Focus `ink`/`bg` | 14,11 | ✅ | ✅ |

O README declara "contraste conferido nos 6 temas" (`README.md:45`), mas não há relatório formal no repositório (**desconhecido**). Os valores acima mostram que `ink3` (legendas 8–11 px) fica abaixo de 4.5:1 em todos os temas, e o Pergaminho tem `on-pop` crítico no âmbar. No port, manter a fidelidade visual, mas considerar escurecer `ink3` e usar `on-pop` escuro nos stops claros.

### 11.4 Alvos, texto e movimento
- Alvos: dock 54, leitor 58, botões 46–52, chips 30–36, FAB 54; alguns ícones (lupa 30, fechar 34, deletar 30) abaixo de 44 — ampliar hit area no port.
- Texto 85–200% sem perda, com repaginação; `hyphens:auto`.
- Ticker pausável (WCAG 2.2.2); `prefers-reduced-motion` desliga tudo.
- Não há suporte RTL no web (`dir` não é definido; Material Symbols força `direction:ltr`).

---

## 12. Protótipos × app final

| Protótipo | Tese | Home | Leitor | Navegação | O que foi aproveitado |
|-----------|------|------|--------|-----------|-----------------------|
| **A · Aurora** (`a-aurora.html`, `a-aurora.png`) | luz quente, vidro, serif editorial | hero grande com capa + progresso + CTA; fileira de capas flutuantes; sem ticker/anel | trilho vertical de progresso; `mark`; rodapé com número de página; dock rotulado | 4 itens rotulados (Início, Buscar, Trechos, Ritmo) | paleta Aurora, tipografia editorial, ideia de vidro quente |
| **B · Afterglow** (`b-afterglow.html`, `b-afterglow.png`) | neon noturno, bento, halo | bento 2 col. (continuar, anel, sequência, trecho, estante, meta); grade 3×3 na biblioteca | halo azul/magenta nas bordas; rail vertical; dock | 4 ícones (grid, estante, trechos, ajustes) | tema Afterglow, halo de energia, pill de streak, anel neon |
| **C · Prisma** (`c-prisma.html`, `c-prisma.png`) — **direção escolhida** | pastel, bolhas, adesivos tortos, ticker | capas em leque + bolha `+3`; Continuar 86 px; ticker; card do dia com anel; dock de bolhas | topo com chip %, 4 bolhas sem rótulo, destaque por sublinhado | dock: estante, buscar, trechos, add | base direta do app: leque, Continuar, ticker, anel, dock, sheet |
| **app de referência × AI Era** (`ai-era.html`, `ai-era.png`) | aurora contínua + vidro + IA | trilho de capas, chips, anel 62, navbar rotulada | página escura com halo, card de IA, `rtools` | 4 itens rotulados (Estante, Quotes, Metas, Ajustes) | linguagem `--en-*`, vidro, gradientes de canto, anel, ideia de metas; **recursos de IA não portados** |

**Decisões do app final**
- Base visual do **C Prisma**: leque, Continuar pill, ticker, anel do dia, dock de bolhas.
- Energia AI Era do **app de referência AI Era** em todos os temas (`--en-*`, sweep, springs).
- 6 temas completos (os protótipos tinham 1 cada), incluindo dois novos: **Pergaminho** e **Revista**.
- **Não usados:** hero gigante de A, bento/grade de B, trilho vertical de progresso, página com número, navbar rotulada, card de IA, Catch me up, Read aloud, "AI Insights".
- **Adicionados no app:** telas Buscar e Ajustes, "Sobre este livro", índice/marcadores, cronômetro, eyecare, heatmap, 5 idiomas, importação EPUB, busca Gutenberg, paginação real, 6 estilos de leitura, 5 fontes, 3 espaçamentos.
- **Mudanças de detalhe C→final:** terceiro cartão de trecho virou vidro (`card2`), não tinta escura; dock trocou "buscar/add" por "ritmo/ajustes" (busca foi ao header, add virou FAB); chip do leitor 34→36; ticker ganhou máscara/pausa; leque ganhou tamanhos/posições finais e `more-bubble` 50 px.
- **Não há curl:** a virada é deslize com mola + sweep + envelhecimento, não dobra 3D.
- **PNGs** são renders dos protótipos, não do app final; não há screenshot do app final no repositório (**desconhecido** para diff pixel a pixel).

---

## Apêndice A — Mapa de arquivos

| Arquivo | Papel |
|---------|-------|
| `app/index.html` | UI, CSS, lógica, paginação, i18n de runtime |
| `app/i18n.js` | dicionários (chave = pt-BR) |
| `app/library.js` | 5 livros-semente |
| `app/fonts/fonts.css` + woff2/ttf | fontes e ícones |
| `app/README.md` | features, limitações, dicas de port |
| `prototypes/*.html/png` | exploração visual A/B/C/app de referência |
| `docs/google-ai-era-visual-identity.md` | princípios de energia/hue-shift |
| `docs/reader-engine-spec.md` | alvo original, dados e features |
| `android/src/.../MainActivity.java` | barras do sistema, SAF, rede, share/copy |
| `android/src/.../Epub.java` | parser EPUB (não é UI) |

## Apêndice B — Notas de port (sem WebView)

1. **Tokens:** mapear §2 para `ColorScheme`/`ExtendedColors` (Compose) ou `UIColor`/struct de tema (SwiftUI). Gradientes como `Brush.linearGradient` com os stops exatos.
2. **Vidro:** `--card` + blur 16–24 + borda 1 px + sombra. Android 12+/iOS têm blur nativo; fallback sólido com a mesma matiz.
3. **Fontes:** empacotar Literata, Newsreader, Lora, Google Sans Flex, Atkinson e um subset de Material Symbols (ou vetores). Licenças não constam no repo — **desconhecido**; verificar antes de distribuir.
4. **Paginação:** `TextMeasurer` (Compose) ou `NSAttributedString`/TextKit (iOS) com as mesmas métricas; manter o algoritmo de §8 (frases, capítulo, rebalanceio). Evitar WebView.
5. **Movimento:** molas nativas (`spring(dampingRatio, stiffness)` / `UISpringTimingParameters`), sweep como gradiente animado, aging como overlay sazonal; respeitar "Reduce Motion".
6. **Barras do sistema:** cor `--bg` e ícones claros/escuros conforme `THEMES[t].light`; no leitor, decidir se a barra segue o tema do app (como no Android atual) ou o `rstyle`.
7. **Dados:** se houver migração do app web, ler as chaves `estante.*`; senão, começar com o schema de §10.
8. **i18n:** migrar chaves pt-BR para recursos nativos; completar pt-PT; traduzir também `aria-label`/`contentDescription`, hoje estáticos em português.
9. **Acessibilidade:** ampliar alvos <44, corrigir `ink3`, dar rota acessível ao "Sobre este livro" e ao ticker, e anunciar mudança de página.
