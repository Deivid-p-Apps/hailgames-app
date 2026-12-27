# AGENTS.md — Hailgames (app Android)

> Regras do playbook Deivid-p-Apps (~/workspace/deivid-p-apps-playbook,
> fonte canônica github.com/Deivid-p-Apps/deivid-p-apps-playbook).
> Este arquivo resume o essencial deste app; o desenho completo mora lá.

## Este app

- Nome / pacote: Hailgames / `com.deividapps.hailgames`
- O que faz: site Hail Games em app nativo (artigos + catálogo de jogos
  testados), **zero WebView**, para o Edge 30 Fusion do dono (Android 14)
  e aparelhos modestos (minSdk 26).
- Stack: Kotlin + Jetpack Compose (Material 3), Room, DataStore,
  OkHttp + kotlinx.serialization, Coil. Sem motor Rust (nada pesado).
- Navegação: **NavigationBar inferior** (Início, Catálogo, Busca,
  Configurações) — exceção decidida pelo dono à regra do drawer.
- Identidade: papel/vermelho do site aprovado + amarelo/preto da marca;
  escuro é opção, nunca redesign forçado.
- Dados: Supabase PostgREST (chave publishable pública em
  `data/remote/SupabaseConfig.kt`, único lugar) + cache Room + seed
  embutido. Schema/seed em `supabase/` (ver `supabase/PROJECT.md`).
- Fora de escopo sem o dono pedir: anúncios, analytics, login, escrita
  no Supabase, link monetizado no botão Baixar (hoje: oficial direto).

## Regras permanentes (resumo do playbook)

- Criador + Crítico Rigoroso ≥ 9,5/10 por ciclo; nota exige evidência
  (teste/build/screenshot real). Sem evidência, declare o limite.
- Honestidade: nunca declare pronto o que não compilou/testou; separe
  construído / testado / pendente (aparelho do dono é a prova final).
- Toda tela com estados carregando/vazio/erro/conteúdo; toque ≥ 48dp;
  contraste de texto ≥ 4,5:1; configurações em subcategorias.
- Segredo nunca em código/log/UI: service_role e senha do banco jamais
  no app; só a chave publishable pública.
- CI é o gate: testes unitários + screenshot verify + lint + assemble +
  artefato conferido. Dependência nova só com necessidade e versão fixa.
- `versionCode` sempre crescente; keystore de release fora do repo;
  licença/visibilidade do repo são decisão do dono.
