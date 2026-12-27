# AGENTS.md — Hailgames (React Native)

- App: Hailgames / `com.deividapps.hailgames`, RN + TypeScript estrito +
  Expo managed (prebuild no CI, sem EAS). Zero WebView, sem
  anúncios/analytics/login.
- Visual: escuro premium preto + amarelo neon da marca, avatar HG;
  navigation bar inferior (Início, Catálogo, Busca, Ajustes) com camada
  sazonal por cima (acúmulo + partículas, hemisfério sul, forçável/off
  em Ajustes > Estações, toque atravessa, pausa em background).
- Dados: Supabase PostgREST (chave publishable pública em
  `src/data/config.ts`, único lugar; service_role nunca) + cache
  AsyncStorage + seed/capas embutidos. `supabase/` preservado.
- Honestidade: pronto só com tsc/testes/lint verdes, screenshots reais
  (preview web prova layout, não performance) e CI verde com APK;
  aparelho do dono é a prova final. Meta real dos dados, nada inventado
  (sem nota/jogadores fictícios).
- `main` Kotlin preservada até o dono aprovar a troca; trabalho na
  branch `feat/react-native`.
