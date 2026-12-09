# Estante

Leitor de EPUB nativo para Android, em **Kotlin + Jetpack Compose**, com a **engine do app de referência 0.2.0** e a aparência/personalização do **Estante**, sob a identidade visual **Google AI Era**.

> Offline-first, sem conta, sem nuvem. Seus livros, progresso, trechos e hábito ficam no aparelho.
>
> Comparação técnica com o Shelfish 0.2.0 e com o protótipo 0.3: [`docs/feature-comparison.md`](docs/feature-comparison.md).

**Baixar:** [APK da versão 0.2.0](https://github.com/vinnyoliveira/estante-reader/releases/latest) (Android 8.0+)

[![Build APK](https://github.com/vinnyoliveira/estante-reader/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/vinnyoliveira/estante-reader/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/vinnyoliveira/estante-reader)](https://github.com/vinnyoliveira/estante-reader/releases/latest)

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)](#)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.03-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![AGP](https://img.shields.io/badge/AGP-9.0.1-34A853)](#)

## Capturas

Renderizadas do **Compose Preview** (os mesmos componentes do APK), nos temas Prisma, Afterglow, Pergaminho, OLED e Revista:

| Home · Prisma | Home · Afterglow |
|---|---|
| <img src="docs/screenshots/home_prisma.png" width="260" alt="Home no tema Prisma" /> | <img src="docs/screenshots/home_afterglow.png" width="260" alt="Home no tema Afterglow" /> |

| Ritmo · Prisma | Ritmo · Afterglow |
|---|---|
| <img src="docs/screenshots/rhythm_prisma.png" width="260" alt="Seu ritmo no tema Prisma" /> | <img src="docs/screenshots/rhythm_afterglow.png" width="260" alt="Seu ritmo no tema Afterglow" /> |

| Leitor · Afterglow | Leitor · Aparência |
|---|---|
| <img src="docs/screenshots/reader_page.png" width="260" alt="Leitor no tema Afterglow" /> | <img src="docs/screenshots/reader_menu.png" width="260" alt="Menu de aparência do leitor" /> |

| Leitor · Pergaminho | Leitor · Pergaminho manchado | Leitor · OLED |
|---|---|---|
| <img src="docs/screenshots/reader_pergaminho.png" width="170" alt="Leitor no tema Pergaminho com rasgo e papel envelhecido" /> | <img src="docs/screenshots/reader_pergaminho_mancha.png" width="170" alt="Leitor no tema Pergaminho com manchas" /> | <img src="docs/screenshots/reader_oled.png" width="170" alt="Leitor no tema OLED" /> |

| Leitor · Revista | Leitor · Aurora | Leitor · Prisma |
|---|---|---|
| <img src="docs/screenshots/reader_revista.png" width="180" alt="Leitor no tema Revista" /> | <img src="docs/screenshots/reader_aurora.png" width="180" alt="Leitor no tema Aurora com filtro noturno" /> | <img src="docs/screenshots/reader_prisma.png" width="180" alt="Leitor no tema Prisma" /> |

| Leitor · foleado no canto |
|---|
| <img src="docs/screenshots/reader_curl.png" width="260" alt="Virada de página com foleado no canto e próxima página atrás" /> |

| Perfil · Prisma | Perfil · Pergaminho |
|---|---|
| <img src="docs/screenshots/profile_prisma.png" width="240" alt="Perfil e metas no tema Prisma" /> | <img src="docs/screenshots/profile_pergaminho.png" width="240" alt="Perfil e metas no tema Pergaminho" /> |

| Aurora | Pergaminho | Revista |
|---|---|---|
| <img src="docs/screenshots/home_aurora.png" width="170" alt="Home no tema Aurora" /> | <img src="docs/screenshots/home_pergaminho.png" width="170" alt="Home no tema Pergaminho" /> | <img src="docs/screenshots/home_revista.png" width="170" alt="Home no tema Revista" /> |

---

## Funcionalidades

### Estante e biblioteca
- **Estante visual** com capas em leque, card **Continuar**, ticker de hábito e anel de meta diária.
- **Prateleira 3D de lombadas**: espessura calculada pelo número de páginas (`clamp(ln(páginas/40)*2.4+2.5, 3, 14)`), progresso na base e abertura por toque. A estante alterna entre **capas** e **lombadas**.
- **Importação de EPUB** pelo seletor do sistema (SAF) e por **“abrir com”/compartilhar** (`VIEW content://`), sem permissão ampla de armazenamento.
- **5 livros-semente** de domínio público em pt-BR, pt-PT, en, es e fr (Machado, Camões, Austen, Cervantes, Hugo).
- **Busca no Project Gutenberg**: Gutendex + fallback direto no gutenberg.org, priorização do idioma da interface (sem esconder outros idiomas), download com candidatos EPUB e validação ZIP.
- **Sobre este livro**: capa, autor, capítulos, progresso, descrição, "Encontrar este livro" (Open Library) e remover com confirmação.

### Leitor
- **Leitor de EPUB fiel ao XHTML**: parágrafos, títulos, citações, listas e `<br>` na ordem certa; entidades e `encoding` respeitados; **negrito/itálico** e **imagens** preservados.
- **Paginação por linha**, não por parágrafo inteiro: cada página é preenchida até a última linha que cabe. **Corrige os vãos de até 30%** do app anterior.
- Capítulo sempre começa em página nova; controle de **viúvas e títulos órfãos**.
- Progresso salvo por **capítulo + offset de caractere** (modelo do app de referência), retomada exata ao reabrir.
- **Leitor segue o tema**: sem estilos de leitura separados; as cores, a tipografia da app e a atmosfera vêm do tema escolhido.
- **5 fontes**: Literata (padrão), Newsreader, Lora, Sans (Google Sans Flex) e Atkinson Hyperlegible.
- **3 espaçamentos** (Compacto/Confortável/Amplo) e tamanho de **85% a 200%**.
- **Índice** de capítulos e **marcadores** por página.
- **Modos Página e Rolagem**, com rolagem vertical de página inteira (snap).
- **Tela cheia imersiva**, com barras do sistema reveladas por swipe.
- **Trechos**: salva a página atual como citação; compartilhar/copiar na tela de Trechos.
- Navegação por **bordas da tela**, swipe horizontal e botões; **modo foco** com toque no meio.
- **Transição de página** calibrada, de ponta a ponta (sem margem lateral), com snap mais lento; **foleado de papel** no canto inferior direito: a dobra é a mediatriz do canto arrastado, a próxima página aparece na área levantada e o **verso espelhado** da página atual cobre a dobra, com sombra e brilho de borda.
- **Numeração de página** no rodapé e **trecho da página** no quinto botão do leitor.
- **Leitura em voz alta** com o TTS do sistema: destaca a frase falada, vira a página sozinho e mostra um pulso de energia AI Era enquanto lê.

### Temas e personalização
- **6 temas**: Prisma, Aurora, Afterglow, OLED, Pergaminho e Revista, com tokens de cor, gradientes, sombras e raios fiéis ao Estante.
- **Cada tema tem sua experiência de leitura**: Prisma pastel, Aurora com filtro noturno, Afterglow neon, OLED com brilho suave de tela inteira, Pergaminho com papel envelhecido e Revista risograph.
- **Tipografia própria por tema**: Google Sans Flex, Newsreader, Lora, Literata e Atkinson.
- **Sequência com objeto temático**: lâmpada (Prisma), vela (Aurora), glowstick (Afterglow), bastão de luz (OLED), tocha (Pergaminho) e isqueiro (Revista).
- **Pergaminho**: fibras, foxing, vincos, borda gasta, rasgos, anéis de xícara, manchas e ácaros raros em intervalos aleatórios.
- **Luminosidade do leitor** de 40% a 100% no menu Aa.
- **Energia AI Era** em todos os temas: aurora em camadas, anel cônico e movimento com física; **borda especular** nos cartões, **dock em cápsula** flutuante e pulso calmo na busca.
- **Perfil/ajustes**: página do ano, meta mensal ou anual de livros, meta diária e idioma em uma tela.

### Hábito
- Cronômetro de leitura por sessão e **segundos por dia** (epoch day).
- **Páginas lidas no ano** e **meta mensal/anual de livros** com progresso, também no **Seu ritmo**.
- **Meta diária** de 5 a 120 minutos, anel de progresso e celebração.
- **Streak** (dias seguidos) com **objeto animado por tema**, barras da semana, média, heatmap de 30 dias e "Trecho da semana".

### Idiomas
- **English, Português (BR), Português (PT), Español e Français**.
- Chave = texto em pt-BR, como no Estante; fallback para inglês e depois para a chave.

### Privacidade
- Sem conta, sem anúncios, sem sincronização.
- `allowBackup=false`; estado em `filesDir/state.json`.
- Rede só para a busca no Gutenberg (e futura busca de metadados).

---

## DRM — o que é suportado de verdade

| DRM | Situação |
|---|---|
| **Sem DRM (EPUB 2/3)** | Totalmente suportado. |
| **LCP (Readium)** | Detectado e classificado. A decifragem exige o módulo LCP e uma licença/senha reais; **ainda não incluída** — é o próximo passo. |
| **Adobe ADEPT** | Detectado e recusado com mensagem clara. Não há API pública; não quebramos DRM. |
| **Kindle** | Não suportado. Não quebramos DRM. |

O app **detecta `META-INF/encryption.xml`** e diferencia LCP de ADEPT em vez de falhar silenciosamente. Se você tiver um EPUB LCP de teste com licença e senha, a integração pode ser feita em cima do Readium LCP.

---

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin 2.3.20 |
| UI | Jetpack Compose (BOM 2026.03.01), Material 3 |
| Build | AGP 9.0.1, Gradle 9.1, JDK 17 |
| SDK | minSdk 26 · target/compileSdk 36 |
| Persistência | JSON local (`state.json`) + `kotlinx.serialization` |
| Rede | `HttpURLConnection` + Gutendex (`gutendex.com`) |
| EPUB | parser próprio (`ZipFile` + OPF/spine/TOC/NCX + HTML→blocos) |

Sem WebView. Sem biblioteca de leitura de terceiros.

---

## Estrutura do repositório

```
estante-android/                         Projeto Android (Kotlin + Compose)
  app/src/main/kotlin/app/estante/reader/
    model/                        Book, Chapter, Block, Quote, Habit, Settings
    data/Store.kt                 persistência JSON atômica, seed, progresso
    epub/EpubParser.kt            EPUB 2/3, TOC, capa, DRM detection
    epub/Paginator.kt             paginação por linha (correção dos vãos)
    ui/theme/                     6 temas, gradientes, tipografia, estilos
    ui/screens/                   Home, Reader, Search, Quotes, Rhythm, Settings
    ui/components/                energia AI Era, glass, anel, capa, ticker
  app/src/main/assets/data/       i18n (5 idiomas) + livros-semente
  app/src/main/res/font/          Google Sans Flex, Literata, Newsreader, Lora, Atkinson

app/                              Estante web original (referência visual e i18n)
android/                          WebView antiga (histórico)
docs/                             specs de engenharia reversa, UI e design
prototypes/                       exploração visual A/B/C + AI Era
```

---

## Como compilar e instalar

Requisitos: **JDK 17** e Android SDK (platform 36).

```powershell
cd estante-android
$env:JAVA_HOME="C:\caminho\para\jdk-17"

.\gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk

adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Ou, com o Android CLI:

```powershell
android build
android run
```

O APK de cada versão fica nas **Releases** deste repositório.

---

## Changelog

Veja [`CHANGELOG.md`](CHANGELOG.md). Resumo da **0.2.0**:

- Parser XHTML fiel: estilos inline, imagens, entidades e encoding.
- Foleado de papel com dobra física e verso espelhado.
- Leitura em voz alta (TTS do sistema) com destaque e auto-virada.
- Numeração no rodapé e trecho da página.
- Comparação completa com o Shelfish em [`docs/feature-comparison.md`](docs/feature-comparison.md).

Da base 0.1.x:

- “Abrir com” para EPUBs, além do seletor SAF.
- 6 temas com experiência de leitura, fonte e textura próprias; Pergaminho com papel deteriorado, rasgos e ácaros.
- Perfil e Seu ritmo com páginas lidas no ano e meta mensal/anual de livros; tag de livros lidos.
- Luminosidade do leitor e Aurora como filtro noturno.
- Objetos de sequência por tema (lâmpada, vela, glowstick, bastão de luz, tocha e isqueiro).
- Energia AI Era: borda especular, dock em cápsula, pulso calmo e easings assimétricos.
- Busca Gutenberg com fallback direto e priorização de idioma.
- Detecção de DRM (LCP/ADEPT) com mensagens claras.

---

## Limitações conhecidas (0.2.0)

- **DMR LCP** ainda não decifra; ADEPT/Kindle não são suportados (por design).
- **Sem read aloud e recap por IA** nesta versão.
- **Sem modo rolagem contínua**, PDF ou seleção livre de texto.
- Busca de metadados automáticos (Open Library/Google Books) ainda não integrada.
- APK de **debug**; assinatura de release ainda não configurada.
- Não validado em aparelho físico nesta máquina (sem `adb`/dispositivo no ambiente de build).

## Roadmap

1. **LCP** via Readium LCP (com arquivo de teste real).
2. Metadados automáticos (Open Library + Google Books, match com confirmação).
3. Read aloud com destaque de frase + recap on-device (ML Kit GenAI).
4. Modo rolagem contínua e seleção de texto.
5. Assinatura de release e testes instrumentados.

---

## Créditos e legal

- **app de referência** (Dulaj Prabasha) — referência de engine; nenhum binário do app original é distribuído aqui.
- **Estante** — UI, temas e i18n deste repositório.
- **Google AI Era Visual Identity** — princípios de energia e hue-shift (`docs/google-ai-era-visual-identity.md`).
- **Fontes**: Google Sans Flex, Literata, Newsreader, Lora e Atkinson Hyperlegible (SIL Open Font License); Material Symbols/Icons (Apache 2.0). Ver [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
- EPUB de domínio público via **Project Gutenberg / Gutendex**.
- Este projeto não é afiliado ao Google, ao app de referência ou aos autores citados. Nenhuma licença de código é concedida além do que estiver explicitado no repositório.
