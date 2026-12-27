# Hailgames (React Native)

App nativo do site/canal Hail Games: artigos e catálogo de jogos de PC e
console testados rodando no Android. Zero WebView, sem anúncios, sem login.

## Stack e porquês

- **React Native + TypeScript estrito + Expo (managed, prebuild no CI)**:
  o dono pediu RN para o app ser testável/previewável neste ambiente
  (export web) e o GitHub Actions compila o APK, sem EAS nem conta nova.
- **React Navigation** (bottom tabs + native stack), **expo-image** (cache
  de capas), **expo-linear-gradient**, **@expo/vector-icons** e
  **AsyncStorage** (funciona no Android e no preview web).
- Animações com **Animated** do próprio RN (entrada de cards, partículas
  sazonais com native driver): dispensa Reanimated e renderiza igual no
  preview web usado para screenshots.

## Dados

Supabase `hailgames` (PostgREST, chave publishable pública, RLS leitura
pública) + cache local com TTL de 6h + seed embutido
(`src/data/seed.json`, 11 posts/28 jogos) e capas do seed em
`assets/covers/`. Schema/seed do banco em `supabase/` (preservado da
versão Kotlin). Download aponta para a release oficial do projeto.

## Rodar

```bash
npm ci
npm run typecheck && npm test && npm run lint
npx expo start --web        # preview (screenshots)
npx expo prebuild --platform android && cd android && ./gradlew assembleDebug
```

Preview web aceita `?tab=Catálogo`, `?post=<slug>`, `?game=<videoId>`,
`?settings=seasons` e `?season=inverno|verao|outono|primavera|off`
(só para inspeção/screenshot; no aparelho a navegação é normal).

## Branch

`feat/react-native`: RN na raiz da branch. A `main` Kotlin fica intacta
até o dono aprovar a troca.

## CI (evidência)

- Workflow: https://github.com/Deivid-p-Apps/hailgames-app/actions/workflows/android-rn.yml
- Run verde da v1 (debug universal): https://github.com/Deivid-p-Apps/hailgames-app/actions/runs/52170155206
- A `main` Kotlin segue em `d50c004d2655ece04eb9323a9b47fb1d293d0530`
  (conferível na API/branches do repo); o trabalho RN vive só nesta branch.
