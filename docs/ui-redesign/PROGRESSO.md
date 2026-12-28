# UI Redesign — Progresso

Redesign completo da UI do Hailgames (React Native) na branch `feat/ui-redesign`,
coordenado por um orquestrador com dois papéis em contextos separados:
**Criador** (implementa) e **Crítico** (avalia com nota 1–10 por critério;
aprovação só com **10 em todos os critérios** — média não vale).

## Método de evidência

- **Screenshots**: preview web (`npx expo export --platform web` + servidor
  estático + Playwright/Chromium headless), método já usado neste projeto
  ("preview web prova layout, não performance" — README/AGENTS.md).
  Não há emulador Android neste ambiente; **limitação registrada**: os
  screenshots provam layout/estados, não desempenho em aparelho. A prova
  final de performance continua sendo o aparelho do dono.
- **Build local**: `npm run typecheck` + `npm test` + `npm run lint`.
- **CI**: workflow `android-rn.yml` (tem `workflow_dispatch`; disparado com
  `--ref feat/ui-redesign`, sem alterar o `.yml`).

### Baseline (antes de qualquer mudança)

Branch base `feat/react-native` @ `45de21e`:

| Checagem     | Resultado |
| ------------ | --------- |
| `npm ci`     | OK        |
| `typecheck`  | OK        |
| `test`       | 3 suítes, **23 testes passando** |
| `lint`       | OK        |

Nada falhava antes das mudanças. Os screenshots "antes" (27 PNGs: 16 celular
390×844@2x + 11 tablet 800×1280@2x) estão em
`download/ui-redesign/screenshots/antes/` (fora do repo, para não inflar o PR).

## Inventário de telas e estados

Legenda de estados: **C**arregando · **V**azio · **E**rro/sem conexão ·
**D**esabilitado · **S**ucesso · **R**efresh.

### Telas (11)

| # | Tela | Arquivo | Estados atuais | Lacuna encontrada |
| - | ---- | ------- | -------------- | ----------------- |
| 1 | Início (tab) | `src/screens/HomeScreen.tsx` | C (2 skeletons) · V (filtro sem itens/favoritos) · S (hero + lista) · R (pull) | E silencioso: falha de rede cai p/ seed/cache sem aviso |
| 2 | Catálogo (tab) | `src/screens/CatalogSearchScreens.tsx` | C (skeletons) · V (método sem jogos) · S (GameCards ordenados por views) · R | E silencioso (idem) |
| 3 | Busca (tab) | `src/screens/CatalogSearchScreens.tsx` | S inicial (Surpreenda-me + em alta) · S resultados (jogos + artigos) · V ("Nada encontrado") | Sem estado de erro de rede; input sem botão de limpar destacado (só aparece com texto) |
| 4 | Ajustes (tab) | `src/screens/SettingsScreens.tsx` | S (grupos) · dados dinâmicos da fonte | — |
| 5 | Detalhe do artigo | `src/screens/DetailScreens.tsx` | S (hero, CTAs, corpo, tags, FAQ, relacionados) · V ("Artigo não encontrado") | Download ausente → só CTA de vídeo; ok, mas hierarquia a revisar |
| 6 | Detalhe do jogo | `src/screens/DetailScreens.tsx` | S (hero, CTA vídeo, ficha do teste) · V ("Jogo não encontrado") | — |
| 7 | Ajustes › Estações | `src/screens/SettingsScreens.tsx` | S (prévia ao vivo da camada) · V/off ("Camada desativada") · seleção rádio · switch partículas | — |
| 8 | Ajustes › Aparência | `src/screens/SettingsScreens.tsx` | S estático (tema escuro fixo) | Página "placeholder": pouco conteúdo real |
| 9 | Ajustes › Dados e cache | `src/screens/SettingsScreens.tsx` | S (fonte/data/artigos/jogos) · D (Atualizar durante refresh) · feedback de cache limpo | Falha de refresh sem feedback de erro |
| 10 | Ajustes › Sobre | `src/screens/SettingsScreens.tsx` | S estático + links | — |
| 11 | Tab bar + camada sazonal | `App.tsx` + `src/components/SeasonalLayer.tsx` | S (4 estações + off) · partículas on/off · reduced-motion respeitado | — |

**Modais/pop-ups**: não há modais customizados; `Share.sheet` e `Linking`
(openURL) usam UI do sistema (fora do escopo visual do app). Feedback de
sucesso/erro usa apenas mudança de texto (ex.: "Cache limpo…").

### Componentes compartilhados

| Componente | Arquivo | Estados |
| ---------- | ------- | ------- |
| `CoverImage` | `src/components/ui.tsx` | local → maxres → sd → hq → placeholder da marca (falha) |
| `IconButton` | `src/components/ui.tsx` | normal · pressionado · ativo (amarelo) · 44 dp + hitSlop 4 |
| `Chips` (filtro) | `src/components/ui.tsx` | inativo · ativo (claro) · pressionado · ≥48 dp altura |
| `SectionTitle` | `src/components/ui.tsx` | título + dica |
| `EmptyState` | `src/components/ui.tsx` | ícone + título + subtítulo |
| `SkeletonCard` | `src/components/ui.tsx` | pulso animado (não respeita reduced-motion — corrigir) |
| `FadeIn` | `src/components/ui.tsx` | entrada fade+subida com stagger (não respeita reduced-motion — corrigir) |
| `PostCard` | `src/components/cards.tsx` | card imagem-inteira + favorito on/off |
| `GameCard` | `src/components/cards.tsx` | card imagem-inteira com meta (views/chip) |
| `GameRow` | `src/components/cards.tsx` | linha compacta (busca/relacionados) |
| `HeroShell` / `Cta` / `InfoRow` / `Faq` / `Body` | `src/screens/DetailScreens.tsx` | primário/secundário · FAQ aberto/fechado |
| `Row` / `Group` / `SubHeader` | `src/screens/SettingsScreens.tsx` | linha com/sem ação · divisores |
| `SeasonalLayer` (`Particle`, `Pile`) | `src/components/SeasonalLayer.tsx` | 4 estações · pausa em background · reduced-motion |

### Problemas transversais detectados (inventário)

1. **Tokens soltos**: cores/valores hard-coded fora de `theme.ts`
   (`#121214`, `#2c2c30`, `#f5f5f0`, `#111`, `#2a2a12`, vários `rgba(…)`
   duplicados em 4 arquivos).
2. **Reduced-motion**: `FadeIn` e `SkeletonCard` animam mesmo com
   "remover animações" ativo (o `SeasonalLayer` já respeita).
3. **Erro/offline invisível**: `loadCatalog` cai para cache/seed sem
   sinalizar; o usuário nunca sabe que está offline.
4. **Alvos de toque**: `IconButton` 44 dp (mínimo pedidos é 48 dp);
   botão de limpar busca pequeno (19 px, hitSlop 8).
5. **Contraste**: auditado por script (WCAG) — todos os pares atuais
   passam AA; o mais baixo é `faint #8e8e94` sobre `surface` (5,55:1).
   A paleta nova precisa manter esse piso.
6. **Responsividade**: hero com altura fixa 470 (e 420 no detalhe) não
   se adapta a telas pequenas/grandes; sem largura máxima em tablets
   (cards esticam na tela de 800 px — ver `01-inicio-tablet.png`).
7. **Splash/ícone**: `app.json` usa `backgroundColor "#0014fa"` (azul,
   herda da versão Kotlin) — foge da identidade preto + amarelo neon.
   Plugin `expo-build-properties` duplicado no `app.json`.

## Registro de rodadas (Criador × Crítico)

Formato: **[lote] rodada N — notas por critério; problemas → correções; resultado.**
Esta seção só recebe registros de rodadas **realmente executadas** — nunca
pré-preenchida. Regra: 3 rodadas sem a nota subir → o Criador troca de
abordagem; 6 rodadas sem 10 → registrar bloqueio e seguir; **nunca declarar
10 sem ter atingido**.

| Lote | Rodada | Notas (9 critérios) | Problemas → correções | Resultado |
| ---- | ------ | -------------------- | --------------------- | --------- |
| 0 — DESIGN.md | 1 | 1:9 · 2:10 · 3:10 · 4:9 · 5:9 · 6:9 · 7:9 · 8:9 · 9:9 | 7 problemas (sinal de UI-state p/ OfflineBanner ausente; hero em telas pequenas sem mapa; rgba/hex soltos sem token-alvo; carve-out WCAG de texto grande falso; risco `numColumns` do grid sem mitigação; wordmark fora da escala tipográfica; contagem de screenshots errada) | **DEVOLVIDO** — Criador corrige na rodada 2 |
| 0 — DESIGN.md | 2 | 1:9 · 2:10 · 3:9 · 4:8 · 5:10 · 6:9 · 7:9 · 8:9 · 9:10 | Os 7 da r1 RESOLVIDOS; surgiram 7 residuais: (1) cor do banner contraditória (info no §2 × warning no §7); (2) clamp 0,72 do hero só na branch ≤360dp — janela larga-baixa (split-screen) fica sem teto; (3) `borderStrong` 1,6:1 como foco de input, abaixo do piso não-texto 3:1 do próprio doc; (4) inventário de `fontSize` incompleto (faltam 12,5 e 17,5) e varredura final sem tipografia; (5) aritmética do stagger ambígua (indexação 0-based vs "6º junto com o 7º"); (6) frase do menor contraste errada (4,66 do kicker é o mínimo, não 5,05); (7) DoD do lote 1 depende de prévia que só existe no lote 4 | **DEVOLVIDO** — Criador corrige na rodada 3 |
| 0 — DESIGN.md | 3 | **10 · 10 · 10 · 10 · 10 · 10 · 10 · 10 · 10** | Os 7 da r2 RESOLVIDOS (contrast recalculado pelo Crítico: `borderStrong #6b6b73` 3,42/3,11; clamp universal conferido; stagger 0-based explícito; varredura de fontSize; banner só warning; DoD lote 1 independente; contagem 27/27). Observação não-bloqueante: lista ilustrativa de fontSize não exaustiva (garantia normativa fica na varredura da §11) | ✅ **APROVADO — direção de design fechada** |
| 1 — tema + base | 1 | 10·10·10·10·10·10·10·**9**·**9** | P1: OfflineBanner sem a animação translateY+fade da §6 (Toast animava, banner não); P2: Input sem os defaults `returnKeyType="search"`/`autoCorrect={false}` da §7 (drift deixado p/ consumidor) | **DEVOLVIDO** — rodada 2 |
| 1 — tema + base | 2 | **10 em todos os 9** | P1 e P2 RESOLVIDOS (hooks antes do early return, native driver, reduced-motion só fade; defaults antes do `...rest`, sobreponíveis); checagens rodadas pelo Crítico: tsc/23 testes/lint verdes, 0 hex novo fora do theme, fonte 90988 bytes verificada, telas intocadas | ✅ **APROVADO** |
| 2 — Início/Catálogo/Busca | 1 | _implementado, avaliação pendente_ | Implementado pelo Criador (hero responsivo §9 com clamp universal, grid 2 colunas ≥744dp via `chunkRows`+`key={numColumns}`, `contentMax` 640, OfflineBanner ligado a `refreshFailed`, Busca no `Input` do base, cards tokenizados, stagger `staggerDelay`, EmptyState com ações, ToastProvider montado). Checagens do Criador: tsc/23 testes/lint verdes, zero hex/rgba/fontSize solto nos 3 arquivos. **Avaliação do Crítico ainda não executada** | ⏳ em andamento |
| 2 — Início/Catálogo/Busca | — | _a registrar_ | — | — |
| 3 — Detalhes | — | _a registrar_ | — | — |
| 4 — Ajustes + tab bar | — | _a registrar_ | — | — |
| final — consistência | — | _a registrar_ | — | — |

## Verificação e CI

| Etapa | Resultado |
| ----- | --------- |
| `typecheck` + `test` + `lint` local | ✅ baseline verde (23 testes); re-checado a cada lote |
| Screenshots "antes" | ✅ 27 PNGs (16 celular + 11 tablet) |
| Push `feat/ui-redesign` | ✅ feito (lote 0 + lote 1) |
| CI `android-rn.yml` (run 52192366426) | ❌ **BLOQUEIO EXTERNO — billing da conta GitHub**: o job nem iniciou ("The job not started because recent account payments have failed or your spending limit needs to be increased"). NÃO é falha de código (a checagem local integral — tsc/testes/lint — está verde). Requer ação do dono da conta (Billing & plans) e re-disparo: `gh workflow run android-rn.yml --ref feat/ui-redesign` |
| Screenshots "depois" | ⏳ após conclusão dos lotes |
| PR para `feat/react-native` | ⏳ ao final |
