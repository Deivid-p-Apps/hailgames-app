# Hailgames (Android)

App Android nativo do site [Hail Games](https://hailgames.pages.dev):
artigos e catálogo de jogos testados no canal, **sem WebView**.

- Kotlin + Jetpack Compose + Material 3, navegação inferior
  (Início, Catálogo, Busca, Configurações) — sem drawer.
- Identidade: papel/vermelho do site aprovado + amarelo/preto da marca
  (ícone/avatar HG, botão Baixar). Tema claro/escuro/sistema.
- Dados: Supabase (PostgREST, chave publishable pública, RLS só leitura)
  com cache offline Room e seed embutido (11 posts + 28 jogos) — o app
  abre útil sem rede e atualiza por pull-to-refresh.
- Baixar abre o link oficial direto de cada projeto (sem intermediário).
- Sem anúncios, sem analytics, sem rastreamento.

## Estrutura

```
app/src/main/java/com/deividapps/hailgames/
  MainActivity.kt / HailgamesApp.kt   entrada fina + DI manual
  data/model/                         modelos + parser tolerante (seed/PostgREST)
  data/remote/                        SupabaseConfig (único lugar c/ ref/chave) + API
  data/local/                         cache Room
  data/                               repositórios, busca, formatação (puros)
  ui/                                 tema, telas, componentes, ViewModel
app/src/main/assets/seed.json         gerado por tools/gerar-seed.py
supabase/                             schema/seed/PROJECT.md (fonte de dados)
.github/workflows/android.yml         CI: testes, screenshots, lint, APK
```

## Build

Requer JDK 21 e Android SDK com plataforma 37.1 / build-tools 37.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:verifyRoborazziDebug   # screenshot tests
./gradlew :app:lintDebug
./gradlew :app:assembleDebug          # APK universal debug
```

Atualizar o seed a partir do repo do site (somente leitura):

```bash
python3 tools/gerar-seed.py
```

## Decisões registradas

- **HTTP**: OkHttp + kotlinx.serialization (dois GETs públicos; o Coil já
  traz OkHttp — um motor HTTP só, em vez de Ktor).
- **DI**: manual na `Application` (grafo pequeno; framework seria dívida).
- **Download direto**: no app o botão abre a fonte oficial; a
  monetização de link continua no site. Revisável pelo dono.
- **R8 desligado na v1** (declarado): ligar é ciclo próprio com teste
  do APK minificado no aparelho.
