# Estante (Android) — engine app de referência, visual Estante

App Android nativa de leitura de EPUB, em **Kotlin + Jetpack Compose**. Engine inspirada no app de referência 0.2.0 e aparência/personalização do Estante, com identidade visual Google AI Era.

## Stack

- AGP 9.0.1 · Gradle 9.1 · Kotlin 2.3.20 · JDK 17
- Compose BOM 2026.03.01 · Material 3 · Navigation 3 (template)
- minSdk 26 · targetSdk 36 · compileSdk 36
- Persistência local em JSON (`filesDir/state.json`), offline-first

## O que já funciona

- 6 temas com atmosfera de leitor, fonte e textura próprias (Pergaminho com papel envelhecido, rasgos e ácaros).
- Estante: leque de capas, "Continuar", ticker, anel de meta/streak e prateleira 3D de lombadas.
- Importação de EPUB (SAF) e por “abrir com”/share intent; livros-semente de domínio público.
- Parser EPUB 2/3: OPF/spine, TOC (nav/NCX), capa, capítulos, HTML→blocos.
- Leitor paginado **por linha** (sem os vãos de 30% do Estante), capítulo em página nova, progresso por capítulo+offset.
- Virada com foleado no canto, numeração no rodapé e trecho da página.
- 5 fontes, 3 espaçamentos, 85–200%, modo foco, índice e marcadores.
- Brilho do leitor (40–100%) e Aurora como filtro noturno; objetos de sequência por tema.
- Trechos (citação da página) com compartilhar/copiar; ritmo com barras, streak e heatmap.
- Perfil e Seu ritmo com páginas lidas no ano e meta mensal/anual de livros.
- Busca no Project Gutenberg com fallback direto e importação validada.
- Ajustes em uma tela com seções claras.

## DRM — estado real

- O leitor **detecta** `META-INF/encryption.xml` e diferencia LCP de Adobe ADEPT.
- **LCP (Readium)** é o único DRM com implementação legítima possível; ainda não incluído nesta versão — falta o módulo LCP e um arquivo de teste com licença/senha reais.
- **Adobe ADEPT e Kindle não têm API pública**; quebrar esses DRMs não será implementado. O app informa isso com clareza em vez de falhar silenciosamente.

## Fora do escopo desta versão

Read aloud, recap por IA, PDF, sincronização em nuvem, modo rolagem contínua, seleção de texto livre.

## Build

```powershell
# JDK 17 (Microsoft OpenJDK em C:\Users\ptvin\AppData\Local\Temp\opencode\jdk17\jdk-17.0.21.1+2)
$env:JAVA_HOME="C:\Users\ptvin\AppData\Local\Temp\opencode\jdk17\jdk-17.0.21.1+2"
cd estante-android
.\gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Ou com o Android CLI: `android build` / `android run`.

## Referências

- `docs/reader-engine-spec.md` — comportamento do APK original.
- `docs/estante-ui-spec.md` — tokens, telas, tipografia e movimento do Estante.
- `docs/google-ai-era-visual-identity.md` — princípios de energia/hue-shift.
- `docs/2026-12-08-design.md` — decisões e escopo.
