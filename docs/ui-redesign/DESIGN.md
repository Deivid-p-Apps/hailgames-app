# DESIGN.md — Direção de design do redesign de UI (Hailgames)

Branch `feat/ui-redesign`. Este documento define a direção visual, os tokens e
os componentes base do redesign. Nada aqui altera contratos de dados, regras
de negócio ou a camada sazonal (que só recebe refinamento). Fonte da verdade
de implementação: `src/theme.ts` passa a exportar TUDO que está aqui; nenhum
valor visual pode ficar solto fora dele.

Base de evidência: screenshots "antes" em `download/ui-redesign/screenshots/antes/`
(27 PNGs: 16 celular + 11 tablet), inventário em
`docs/ui-redesign/PROGRESSO.md` e medição de contraste
WCAG 2.1 (script; todos os valores abaixo conferidos por cálculo, não a olho).

---

## 1. Princípios

1. **Preto é o palco, amarelo é a jogada.** O fundo profundo (`#0a0a0b`) e as
   superfícies neutras fazem as capas dos jogos brilharem; o amarelo neon
   `#ffe600` é escasso de propósito: marca, CTA primário e estado ativo. Um
   app de testes de jogos vive das capas — se o acento compete com a arte,
   o produto perde. Hoje o acento vaza para detalhes decorativos (bullets,
   chip de hardware); a regra passa a ser: amarelo só onde há ação ou marca.
2. **A estação é a assinatura, intocável no conceito.** O acúmulo + partículas
   sobre a tab bar é a única coisa que nenhum clone do app tem (neve/areia/
   folhas/pétalas, hemisfério sul). O redesign não a redesenha: refina cor,
   densidade e integração com os novos tokens, e a protege de mudanças
   (reduced-motion, pausa em background) já corretas hoje.
3. **Imagem manda na capa, texto mora no scrim.** Card é imagem-inteira com
   gradiente padronizado (um único par colors/locations para cards, um para
   hero). Os 3 gradientes duplicados atuais viram 2 tokens + 1 placeholder.
   Título sobre imagem sempre com `numberOfLines` fixo e scrim garantido:
   legibilidade não depende de a capa ser escura.
4. **Honestidade de estado.** O canal ganha confiança testando na frente do
   espectador; o app precisa fazer o mesmo. Erro de rede, cache velho e
   refresh falhado deixam de ser silenciosos (falha atual cai para
   cache/seed sem avisar). Offline é tratado como estado civilizado — banner,
   fonte dos dados visível, retry à mão — não como defeito escondido.
5. **Feito para a mão que joga.** Alvo mínimo 48dp em tudo (incluindo o
   `IconButton` de 44dp atual e o botão de limpar busca de 19px), corpo de
   texto na fonte do sistema com escala livre, rótulos fixos com teto de
   escala. Quem joga deitado com uma mão não pode errar toque nem ler título
   cortado quando a fonte do aparelho está grande.

---

## 2. Paleta em tokens

Neutros (mantidos — auditados e aprovados; mudar o que passou no teste de
contraste seria risco sem ganho):

| Token | Hex | Uso | Contraste mínimo medido |
| --- | --- | --- | --- |
| `bg` | `#0a0a0b` | fundo das telas | texto 18,1:1 |
| `surface` | `#161618` | cards, grupos, inputs, banners | faint 5,55:1 |
| `surface2` | `#1f1f22` | pill ativa, trilhas, linhas de skeleton | muted 7,87:1 |
| `surfaceBar` | `#121214` | tab bar (hoje hard-coded no `App.tsx`) | faint 5,74:1 |
| `border` | `#2b2b2f` | borda hairline de cards/grupos | — (não-texto) |
| `borderStrong` | `#6b6b73` | **novo**: foco de input, chip pressionado | 3,42 sobre surface / 3,11 sobre surface2 — piso não-texto 3:1 (WCAG 1.4.11); o `#3a3a41` anterior media 1,6:1 e ficava abaixo do piso |
| `text` | `#f5f5f0` | título e corpo | 16,5:1 sobre surface |
| `muted` | `#b3b3b8` | subtítulo, meta | 8,65:1 sobre surface |
| `faint` | `#8e8e94` | placeholder, hint, ícone inativo | 5,05:1 sobre surface2 |

Acento e estados (novos):

| Token | Hex | Uso |
| --- | --- | --- |
| `accent` | `#ffe600` | CTA primário, item ativo, foco de input (anel 1px no estado focado, §7), marca (14,3:1 sobre surface) |
| `accentPressed` | `#f2da00` | fundo do primário pressionado (13,1:1 com onAccent) |
| `accentActive` | `#e6cf00` | borda/trilha do acento quando não pode brilhar |
| `onAccent` | `#141400` | texto/ícone sobre acento (14,7:1) |
| `accentSoft` | `#26260a` | fundo "chamada da marca" (ícone shuffle, aviso da marca); texto accent sobre ele 12,2:1 |

Semânticos (**novos**; texto/ícone sobre `surface` e `surface2`, piso AA 4,5):

| Token | Hex | Contraste surface / surface2 | Uso |
| --- | --- | --- | --- |
| `success` | `#4ade80` | 10,37 / 9,43 | refresh concluído, cache limpo, "fonte: rede" |
| `warning` | `#fb923c` | 7,98 / 7,26 | fonte de dados não é a rede, refresh falhou com conteúdo local, versão de download desatualizada |
| `danger` | `#ff6b5e` (mantido) | 6,47 / 5,88 | erro de refresh sem conteúdo, falha ao abrir link |
| `info` | `#7cc0ff` | 9,33 / 8,49 | ícone de estado offline no campo de busca (§7 Input), dica explicativa |

Escolha de `warning` laranja (não âmbar): o âmbar `#fbbf24` (10,8:1) colide
visualmente com o acento `#ffe600` — aviso não pode parecer marca.

Overlay e gradientes (substituem as 3 variantes duplicadas):

| Token | Definição | Uso |
| --- | --- | --- |
| `scrim` | `rgba(0,0,0,0.6)` | base de overlay (toast, futuras modais) |
| `gradientHero` | `['rgba(5,5,6,0.5)','transparent','rgba(5,5,6,0.55)','rgba(10,10,11,0.97)']`, locations `[0, 0.3, 0.58, 1]` | hero de Início e detalhes (hoje 2 cópias divergentes) |
| `gradientCard` | `['transparent','rgba(5,5,6,0.62)','rgba(5,5,6,0.96)']`, locations `[0.28, 0.62, 1]` | Post/GameCard |
| `gradientPlaceholder` | `['#2a2a12','#141414','#0a0a0b']` | capa faltando (fallback da marca) |

Controles sobre imagem e prévias (**novos**; extraídos dos valores hoje
soltos no código — cada um tem "casa" garantida no `theme.ts`):

| Token | Valor | Uso / contraste |
| --- | --- | --- |
| `controlOnImage` | `rgba(10,10,11,0.55)` | fundo de controle sobre imagem (IconButton do hero, favorito do card). Ícone branco sobre ele: pior caso (capa branca) 4,41:1; sobre capa escura ~19,8:1 — ícone não é texto de leitura, piso não-texto 3:1 (WCAG 1.4.11) folgado |
| `controlBorderOnImage` | `rgba(255,255,255,0.18)` | borda hairline desses controles sobre imagem (unifica os 0.18/0.2 atuais) — decorativa, não-texto |
| `kickerScrim` | `rgba(5,5,6,0.62)` | pill do kicker sobre a capa (GameCard). Kicker accent sobre ele: 4,66:1 no pior caso (capa branca) — passa o piso 4,5 de texto |
| `textShadowStrong` | `rgba(0,0,0,0.85)` | textShadow de título/resumo sobre imagem no hero (offset `{width: 0, height: 1}`, radius 6); unifica os 0.85/0.9 atuais (HomeScreen/DetailScreens) — auxiliar de leitura, o scrim `gradientHero` é a garantia real |
| `previewBg` | `#101012` | fundo da mini-prévia de Aparência (lote 4); `text` 17,38:1, `muted` 9,1:1 |
| `previewBarBg` | `#131315` | barra da tab da mini-prévia; `faint` 5,7:1, `muted` 8,89:1 |

Estes seis tokens cobrem TODOS os `rgba(`/hex de controles, scrims de
kicker, textShadows e prévias hoje espalhados em `ui.tsx`, `cards.tsx`,
`HomeScreen.tsx`, `DetailScreens.tsx` e `SettingsScreens.tsx` — a varredura
final da §11 cobra cada um deles dentro do `theme.ts`.

Regra de borda: `StyleSheet.hairlineWidth` com `border` em todo card/grupo
(Android sem sombra visível em tema escuro — a borda é a elevação real);
`elevation` só onde flutua (ver §4).

---

## 3. Tipografia

**Display: Archivo Black** (única família bundlada; corpo segue a fonte do
sistema/`Roboto`).

- Arquivo: `assets/fonts/ArchivoBlack-Regular.ttf` — **91 KB** (conferido;
  limite 300 KB folgado), peso único 400.
- Fonte: `https://raw.githubusercontent.com/google/fonts/main/ofl/archivoblack/ArchivoBlack-Regular.ttf`
- Licença: `https://raw.githubusercontent.com/google/fonts/main/ofl/archivoblack/OFL.txt`
  (SIL OFL 1.1, copiar como `assets/fonts/OFL.txt`).
- Por quê: grotesca preta feita para manchete (Omnibus-Type), herança direta
  da estética de pôster/esports do canal; tem caixa alta e baixa reais e
  cobertura pt-BR completa verificada por inspeção do cmap (á à â ã ç é ê í
  ó ô õ ú — zero glifo faltando), o que descarta alternativas mais curtas
  tipo Bebas Neue (sem minúsculas úteis para títulos longos pt-BR). Anton
  (171 KB, também OFL) foi medida e descartada como display principal:
  condensada demais para títulos de artigos de duas linhas; pode entrar
  depois só para o wordmark, se o dono quiser.
- Registro no `app.json` via plugin `expo-font` (já é dependência/plugin).
- Regra dura: display NUNCA em corpo de texto, parágrafo, meta ou rótulo de
  sistema; quem lê muito lê na fonte do aparelho.

Escala (peso de `text` = sistema; display sempre `fontWeight: '400'` com a
família Archivo Black):

| Nível | Fonte | Tamanho | lineHeight | letterSpacing | Uso / maxFontSizeMultiplier |
| --- | --- | --- | --- | --- | --- |
| `display` | Archivo Black | 30 | 36 | -0.5 | título de tela (Catálogo/Busca/Ajustes), título do hero/detalhe usa `title` · teto **1.3** |
| `title` | Archivo Black | 24 | 30 | -0.4 | título de sub-tela (Estações…), título de hero · teto **1.3** |
| `cardTitle` | Archivo Black | 18 | 23 | -0.3 | título de card · teto **1.3** + `numberOfLines` obrigatório |
| `section` | Archivo Black | 20 | 26 | -0.3 | SectionTitle · teto **1.3** |
| `body` | sistema | 16 | 24 | 0 | parágrafo de artigo, resposta de FAQ · **sem teto** (segue o aparelho) |
| `bodyStrong` | sistema | 17 | 26 | 0 | lead do artigo · sem teto |
| `label` | sistema 700 | 15 | 20 | 0 | linha de ajuste, CTA secundário · sem teto |
| `meta` | sistema 600 | 13 | 18 | 0 | data, views, subtítulo de card · sem teto |
| `micro` | sistema 800 | 11.5 | 14 | +1.2 | kicker uppercase (categoria/plataforma) · teto **1.4** |
| `tabLabel` | sistema 600 | 11.5 | 14 | 0 | rótulo da tab bar — **fixo: `maxFontSizeMultiplier` 1.2 + `numberOfLines` 1** (rótulo de navegação não pode requebrar a barra) |
| `chipLabel` | sistema 600 | 13.5 | 18 | 0 | chips — teto **1.2**, `numberOfLines` 1 |
| `wordmark` | sistema 900 | 15 | 20 | +2.2 | wordmark `HAILGAMES` do hero de Início — **exceção declarada** (ver abaixo) · teto **1.2** + `numberOfLines` 1 |

Normalização: os tamanhos hoje espalhados (12.5, 13.5, 14.5, 15.5,
16.5, 17.5, 21, 30 — o 12.5 do infoLabel e o 17.5 do lead estão em
`DetailScreens.tsx`) convergem para a escala acima; nenhum texto fora dela.
**Exceção declarada — o `wordmark`**: o `HAILGAMES` do hero é marca
desenhada, não texto de leitura, e entra na escala como nível próprio
(família do sistema, peso 900, 15/20, tracking **+2.2**, uppercase, teto
1.2). É o único tracking positivo além do `micro` (+1.2) de propósito: os
níveis display usam tracking negativo porque são manchete corrida; o
wordmark é logotipo e vive do espaçamento entre letras. Os três valores
(família, peso, tracking) ficam tokenizados em `theme.ts` — nada solto no
`HomeScreen` — e podem migrar para Anton (com tracking próprio) se o dono
quiser, conforme decidido acima.
`allowFontScaling` sempre `true` (padrão) — nada de desligar escala.

---

## 4. Espaçamento, raios, elevação, alvos de toque

- **Espaçamento** (base 4, reescalado do atual 6/10/16/22/32):
  `space = { 2xs: 4, xs: 8, sm: 12, md: 16, lg: 24, xl: 32, 2xl: 40 }`.
  Margem lateral de tela: sempre `md`. Gap entre cards: `md`. Respiro de
  seção: `lg`.
- **Raios**: `radius = { sm: 12, md: 16, lg: 22, pill: 999 }`. `sm` para
  thumbs de linha e mini-blocos, `md` para inputs e botões, `lg` para
  cards/grupos/hero arredondado em contexto de coluna, `pill` para chips e
  badges. Cards de imagem-inteira: `lg` (mantido do atual, funciona).
- **Elevação** (Android): `elevation = { flat: 0, raised: 4, overlay: 8 }`.
  Cards/grupos são `flat` + borda hairline (tema escuro não mostra sombra —
  borda faz o papel). `raised`: toast. `overlay`: OfflineBanner e qualquer
  elemento sobre o hero. Nada mais flutua.
- **Alvos de toque**: token `touch = { min: 48, gap: 8 }`. Todo `Pressable`
  precisa de ≥48dp de área efetiva (largura ou altura + `hitSlop` calculado
  para completar). `IconButton` fixo em **48dp** (era 44); botão de limpar
  busca ganha área de 48dp; ícone desenhado continua 20–24dp por dentro.
  Entre dois alvos vizinhos (chips, ações do hero, CTA duplo) gap mínimo
  `touch.gap` = 8dp.

---

## 5. Ícones

Um único set: Ionicons (`@expo/vector-icons`). Nada de mixar sets.

- **Outline por padrão** (surface/meta); **filled somente para estado
  ativo/selecionado**: tab ativa, favorito marcado, check de seleção. Hoje
  há inversão em pontos (`settings` filled na prévia) — vira regra.
- Tamanhos: **16** inline de meta (views/chip), **20** dentro de botões,
  chips e linhas, **24** tab bar e EmptyState (44 mantém no vazio grande).
- Cor do ícone segue o texto adjacente (muted/faint/text/accent) — ícone
  nunca tem cor própria fora dos casos semânticos (banner/toast).
- Ícone decorativo não recebe `accessibilityLabel` próprio; o alvo inteiro
  tem um label.

---

## 6. Movimento

Só `Animated` do RN com `useNativeDriver: true` (decisão de projeto — sem
Reanimated/Lottie). Durações: **fast 150ms** (feedback de toque, chevron),
**base 260ms** (entrada de card, toast), **slow 420ms** (hero, transições de
camada). Curva padrão: `Easing.out(Easing.cubic)` na entrada,
`Easing.in(Easing.cubic)` na saída.

O que anima: entrada de cards/seções (fade + subida 12dp), toque pressionado
(scale 0.98 + opacidade), toast/banner (translateY + fade), refresh spinner
(nativo). O que **não** anima: troca de conteúdo de lista por filtro (troca
seca), FAQ abrindo (altura não anima com native driver — abre na hora, o
chevron gira), mudança de tema (fixo), resize de hero.

**Reduced-motion — regra única**: um hook `useReducedMotion()` em
`src/lib` (AccessibilityInfo + `reduceMotionChanged`), consumido por todos.
- `FadeIn`: sem animação → opacity 1, translateY 0, render imediato.
- `SkeletonCard`: pulso desligado → opacity fixa 0.5, sem loop.
- `Faq`: sem animação (já é o caso; chevron troca seca).
- Tab indicator/pill: troca de cor seca.
- `SeasonalLayer`: partículas desligadas (já correto); acúmulo é estático
  e permanece — reduced-motion não pode apagar a assinatura, só o movimento.

**Stagger de listas**: fórmula com **índice 0-based explícito** —
`delay = min(i * 40, 240)`. O 1º item (i=0) entra sem atraso, o 2º (i=1)
com 40ms, o 6º (i=5) com 200ms; do 7º (i=6) em diante todos entram com o
teto de 240ms. Hoje é 60ms/5 itens com entrada de 420ms;
o novo é mais rápido e com teto explícito.

---

## 7. Componentes base

Todos consomem os tokens; nenhum hex fora de `theme.ts`. Estados marcados
com * são obrigatórios na implementação.

- **Button** (unifica `Cta` e `Surpreenda-me`): altura mín 52dp, radius `md`,
  ícone 20 + label. `primary`: accent/onAccent, pressionado `accentPressed`
  + scale 0.98; `secondary`: surface + borda hairline + `label` text;
  `ghost`: transparente, label accent (ações dentro de tela). `disabled*`:
  opacity 0.4, sem feedback de toque, `accessibilityState.disabled`.
- **Card (Post/Game)**: imagem-inteira, radius `lg`, altura 196dp (210dp em
  grid de tablet), `gradientCard` obrigatório, título `cardTitle` 2 linhas
  (Post) / 1 linha (Game) com scrim garantido, kicker do GameCard sobre
  `kickerScrim`, favorito com alvo 48dp sobre `controlOnImage` +
  `controlBorderOnImage`.
  Pressed: scale 0.99 + scrim 8% mais escuro. `GameRow`: altura mín 64dp,
  thumb radius `sm`, chevron faint.
- **Input/Busca**: altura 52dp, surface, borda hairline, radius `md`;
  com foco: `borderStrong` (3,42 sobre surface — piso não-texto) **+ anel
  interno de 1px `accent` como segunda pista de foco** (o estado não depende
  só da cor da borda) + label acessível; **botão de limpar com alvo
  48dp** (ícone 20 dentro); `returnKeyType="search"`, `autoCorrect={false}`;
  placeholder `faint`. Estado de erro (offline) recebe ícone `info` no
  canto — busca segue funcionando em cache.
- **Chips**: altura mín 48dp (mantido), pill, surface + hairline; ativo:
  `surface2` **+ texto accent + ícone accent + borda `accentActive`** (o
  chip claro `#f5f5f0` atual não é da marca — o ativo passa a carregar o
  amarelo); pressed: scale 0.98. `accessibilityState.selected` (já existe,
  mantém), role `button`, teto de escala 1.2.
- **SectionTitle**: `section` em Archivo Black + hint `meta` faint; sem
  margem mágica — usa `lg/sm` dos tokens.
- **SubHeader (header de sub-tela)**: voltar 48dp (era 44), título `title`
  em Archivo Black, elevação `flat`, borda inferior hairline quando rola
  (opcional). Padroniza as 4 sub-telas de Ajustes.
- **TabBar**: altura 64 + safe area (mantida); ativo: ícone **filled
  accent** + rótulo `text` + pill `surface2`; inativo: outline `faint`
  (5,74:1 sobre a barra). Alvo inteiro 48dp min (flex:1 já garante).
  `role="tab"`, `selected` (mantidos). A camada sazonal continua por cima,
  toque atravessa — refinamento visual só.
- **EmptyState**: ícone faint 44, título `cardTitle`, sub `meta` **+ botão
  `secondary` de ação** (novo): "Voltar" nos detalhes, "Limpar filtros" na
  busca, "Recarregar" quando a causa é rede.
- **Skeleton**: mesmo layout do card real (mesma altura/radius), linhas
  `surface2`, pulso 700ms respeitando reduced-motion.
- **Badge/Tag**: pill, surface + hairline, `meta`; tag de método destacado
  usa `accentSoft` + accent (hoje só no card); nunca cores semânticas em
  tag decorativa.
- **OfflineBanner** (novo): o gatilho é a flag de UI **`refreshFailed`** no
  `AppContext` (estado de UI, não entra no tipo `Catalog` — contrato de dados
  intacto). Definição: `refreshFailed: boolean` vira `true` quando um
  `refresh()` termina sem chegar a `'rede'` — `loadCatalog` nunca rejeita
  (o catch cai para cache/seed, `repository.ts`), então a falha não é
  observável pelo chamador sem essa flag; volta a `false` assim que um
  refresh chega à `'rede'`. Valor inicial `false`: cold start offline com
  cache/seed fresco **não** liga o banner (não houve refresh; a fonte local
  fica visível em Ajustes › Dados). O banner aparece nas 3 tabs de conteúdo
  quando `refreshFailed === true` (nunca durante o carregamento inicial —
  abrir offline com seed é o normal e fica no Ajustes › Dados). Barra fina sob o topo da tela, `surface` + borda
  hairline `warning`, elevation `overlay`, ícone `cloud-offline-outline`
  `warning`, texto `meta` `muted`: "Sem conexão agora — você está vendo o
  conteúdo salvo (cache/seed)." + ação "Tentar de novo" (ghost). Não
  bloqueia rolagem, dispensável (X 48dp), `accessibilityRole="alert"`,
  `accessibilityLiveRegion="polite"` — some sozinho quando um refresh novo
  chega à `'rede'` (é o momento em que `refreshFailed` volta a `false`).
- **Toast/Snackbar leve** (novo): confirmações curtas — "Cache limpo",
  "Favoritos atualizados", "Falha ao atualizar — usando dados salvos".
  Um por vez, fundo `surface2` + borda hairline, ícone semântico
  (success/warning/danger), 2400ms, animated translateY+fade com reduced
  motion → só fade, `accessibilityLiveRegion="polite"`. Substitui os
  feedbacks de hoje que são só mudança de texto em subtitle de Row.
- **CTA de detalhe**: Button primary para download/assistir; **sempre um
  primary por tela** (hoje o detalhe pode ficar sem nenhum ou com dois
  "primary" lógicos); nota de versão vira Badge + `meta` abaixo.
- **FAQ**: card grupo, cabeçalho 54dp min (mantido), chevron gira; resposta
  `body` muted; `accessibilityState.expanded` no cabeçalho (já existe).

---

## 8. Matriz de estados

| Tela/componente | Carregando | Vazio | Erro/offline | Sucesso | Desabilitado |
| --- | --- | --- | --- | --- | --- |
| Início | 2 skeletons no lugar dos cards (layout igual ao real) | EmptyState por filtro com ação "Limpar filtro" | **OfflineBanner** quando `refreshFailed` (§7) + conteúdo cacheado continua tocável; pull-to-refresh continua | hero + lista com stagger | favoritar não desabilita (toggle) |
| Catálogo | skeletons | "Nenhum jogo neste método" + ação "Ver todos" | OfflineBanner quando `refreshFailed` (§7) + retry; lista do cache | lista ordenada | — |
| Busca | instantâneo (local), sem skeleton falso | "Nada encontrado" + "Limpar filtros" | banner (mesma regra: `refreshFailed`, §7); busca roda no cache | resultados com contagem nos hints | limpar busca some sem texto (é condicional, não desabilitado) |
| Detalhe (post/jogo) | não há (dados locais); entrada com fade slow | "não encontrado" + **botão Voltar** (novo) | CTA de download/vídeo segue (abre YouTube/site); se `Linking` falhar → toast danger | CTAs, FAQ, relacionados | — |
| Ajustes | estático | — | grupo Dados mostra fonte real com cor semântica (`rede`→success, `cache`/`seed`→warning) | — | Row em refresh: opacidade 0.4 + "Atualizando…" |
| Dados e cache | Row desabilitada durante refresh | — | refresh falho → **toast warning** + fonte muda de cor; sucesso → toast success | contagem real | Limpar cache nunca desabilita |
| Estações | — | "Camada desativada" (já existe) | — | prévia ao vivo | — |
| Aparência/Sobre | — | — | — | conteúdo novo (ver §11 lote 4) | — |
| TabBar | — | — | — | — | nunca (4 rotas fixas) |

Regra geral: **erro nunca é só texto que muda** — ou tem cor semântica +
ícone (banner/toast) ou tem ação (retry/voltar). Sucesso idem (toast
success em vez de subtitle reescrito).

---

## 9. Responsividade

- **320–800+dp**: margem `md` (16) fixa; cards nunca esticam além de
  **`contentMax = 640dp`** (coluna centralizada com `alignSelf: 'center'` e
  `width: '100%'` até 640). É o problema visível em `01-inicio-tablet.png`
  (cards de 800dp com texto esticado e fallback de capa gigante no meio).
- **Hero**: celular mantém 470dp (é a identidade da Início, provada no
  screenshot). O teto vale em **TODAS as branches, qualquer largura de
  janela**: `heroHeight = min(base, round(0.72 × windowHeight))` — base
  470dp no hero de Início e 420dp no hero do detalhe — para o hero nunca
  comer mais de ~72% da altura útil. Os dois casos que motivam a regra:
  em largura ≤360dp (classe de aparelho 320–360dp) o hero fixo de 470dp
  começaria a cobrir ~80% da tela útil; e em janela larga-baixa (≥744dp
  de largura × <~695dp de altura, multi-window/split-screen) o hero fixo
  de 500dp cobriria ~81% — o mesmo `min(base, round(0.72 × windowHeight))`
  segura ambos (a regra devolve uma faixa de lista visível sem sumir com
  a identidade). O valor é recalculado por `useWindowDimensions`, sem
  animação (ver §6: resize de hero não anima). **≥744dp**: hero vira
  coluna de 720dp centralizada com radius `lg`, altura `min(500,
  round(0.72 × windowHeight))`, e a lista em **grid de 2 colunas** (gap
  `sm`, card 210dp). FlatList/ScrollView com
  `contentContainerStyle` centralizado; nada de largura percentual pura
  acima de 640/720.
- **Grid 2 colunas e mudança de largura em runtime**: RN não suporta mudar
  `numColumns` com a FlatList montada — e multi-window/split-screen no
  Android muda a largura da janela com o app aberto. Ao cruzar o
  breakpoint 744dp em qualquer direção, o grid remonta de forma limpa via
  `key={numColumns}` na FlatList (remount controlado: RN descarta a lista
  antiga e monta a nova com o `numColumns` atual; sem isso, o RN reclama
  e o layout quebra). O mesmo vale para o `contentMax` de 640dp nas 1
  coluna — largura muda, `numColumns` não.
- **Detalhes**: corpo do artigo em coluna de **560dp** centralizada no
  tablet (medida de leitura); hero do detalhe segue a mesma regra do hero
  de Início com o teto universal de 0,72 (celular: base 420dp; ≥744dp:
  720dp, altura `min(460, round(0.72 × windowHeight))`).
- **Safe areas**: topo via `useSafeAreaInsets()` (padrão atual mantido);
  tab bar com `Math.max(insets.bottom, 8)` mantido; hero sempre respeita
  `insets.top` para brand/ações.
- **Teclado na Busca**: `keyboardShouldPersistTaps="handled"` (mantido),
  adicionar `keyboardDismissMode="on-drag"`; resultado não fica sob o
  teclado (ScrollView rola, sem `autoFocus` — abrir a tab não deve estourar
  o teclado na cara).

---

## 10. Acessibilidade

- **Alvos**: 48dp mínimo em todo Pressable (token `touch.min`), gap 8 entre
  alvos; `hitSlop` só para completar, nunca para encostar dois alvos.
- **Papéis/estados**: `tab`+`selected` (tabs), `button`+`selected` (chips),
  `switch` nativo (partículas), `button`+`expanded` (FAQ), `alert` +
  `accessibilityLiveRegion="polite"` (OfflineBanner e Toast), `search` no
  campo de busca (role), `header` nos SectionTitle/títulos de tela para
  navegação por títulos do TalkBack. Imagens de capa: `accessibilityLabel`
  com o título do item (já feito no CoverImage) — nada de "imagem".
- **Contraste piso AA**: piso **≥4,5 para TODO texto, sem exceção** — não
  há carve-out de texto grande: WCAG large-scale é ≥18pt (24px) ou ≥14**pt**
  bold (≈18,66px), e o menor nível da escala, `micro`, tem 11,5px com teto
  de escala 1.4 (≈16,1px) — não é texto grande, e nenhum par da §2 depende
  de carve-out. Todos os pares listados na §2 medidos e ≥4,5 — menor par
  sólido: `faint` 5,05 sobre surface2; menor absoluto: kicker accent
  sobre `kickerScrim` 4,66 no pior caso; ambos ≥4,5 (accent 14,3; warning
  7,98).
  Bordas não-texto: hairline é decorativa; separadores reais usam `border`.
- **Fonte ampliada**: corpo/label/meta sem teto de escala; display/título
  teto 1.3 com `numberOfLines` garantido; `tabLabel`/`chipLabel` teto 1.2.
  Alturas de card/componente são mínimas (`minHeight`), nunca fixas onde
  há texto que cresce — exceção: cards de imagem-inteira, que cortam título
  por design (scrim garante leitura do corte).
- **Reduced motion**: regra única da §6 — um hook, todos os animadores
  consultam; `SeasonalLayer` já exemplifica o padrão (listener + flag).
- **Camada sazonal**: `accessibilityElementsHidden` +
  `importantForAccessibility="no-hide-descendants"` mantidos (decoração
  pura não existe para o leitor de tela).

---

## 11. Plano de implementação em lotes

**Lote 1 — tema + base** (`src/theme.ts`, `src/lib/motion.ts` com hook +
durações/curva, `ui.tsx`, `app.json`): todos os tokens da §2–§5 exportados;
`Button`, `Chips`, `Input`, `Skeleton`, `FadeIn`, `EmptyState` com ação,
`OfflineBanner`, `Toast` como componentes novos em `src/components/`;
reduced-motion em FadeIn/Skeleton; **fonte Archivo Black registrada**
(`assets/fonts/ArchivoBlack-Regular.ttf` + `OFL.txt`, plugin `expo-font`
já presente); `app.json`: splash/adaptiveIcon `#0014fa` → `#0a0a0b` e
remoção do plugin `expo-build-properties` duplicado.
*Pronto quando*: zero hex/valor solto fora de `theme.ts` nos arquivos de
base; typecheck+test+lint verdes; screenshots dos componentes isolados numa
**página de dev temporária** (rota/flag dev-only, removida no lote 4) ou
direto das telas existentes já vestindo os componentes novos — a prévia
rica de Aparência é DoD do lote 4, não deste lote.

**Lote 2 — Início/Catálogo/Busca** (`HomeScreen`, `CatalogSearchScreens`,
`cards.tsx`): hero responsivo (incl. regra de janelas ≤360dp da §9),
gradientes e controles sobre imagem tokenizados (`controlOnImage`,
`controlBorderOnImage`, `kickerScrim` — §2), chips com ativo da marca,
grid 2 colunas no tablet **com `key={numColumns}` na FlatList** (RN não
aceita `numColumns` em runtime; multi-window/split-screen muda a largura
com o app aberto — ver §9), `contentMax` 640, OfflineBanner ligado ao
`refreshFailed` (§7), IconButton 48dp, limpar busca 48dp, EmptyState com
ações.
*Pronto quando*: estados C/V/E/offline da matriz §8 demonstrados em
screenshot (incl. tablet 800dp sem esticamento).

**Lote 3 — Detalhes** (`DetailScreens.tsx`): SubHeader/HeroShell com
`gradientHero` + `textShadowStrong` tokenizados, Button unificado (1
primary/tela), coluna de leitura 560dp, EmptyState com Voltar, Badge de
versão, toast danger quando `Linking` falha.
*Pronto quando*: post e jogo com e sem download seguem a spec; tablet com
coluna de leitura centralizada.

**Lote 4 — Ajustes + tab bar** (`SettingsScreens.tsx`, `App.tsx`): tab ativa
accent+pill (sem mudar a camada sazonal), SubHeader padrão, fonte dos dados
com cor semântica, feedbacks por toast (cache/refresh), **Aparência deixa de
ser placeholder**: vira mini-prévia viva dos componentes da marca (Button,
chip, card em escala real; fundo `previewBg`, barra `previewBarBg` — §2) +
explicação real (tema fixo: OLED + marca; fonte
do sistema; estado atual de reduced-motion do aparelho); **Sobre** ganha o
bloco "sem anúncios, sem login, sem WebView, downloads oficiais" como
badges + links existentes.
*Pronto quando*: Ajustes inteiro na matriz §8; tab bar com as 4 estações
screenshotadas de novo (comparação antes/depois).

Consistência final: varredura por regex de hex `#[0-9a-fA-F]{3,8}` fora de
`theme.ts`, de `rgba(` soltos **e de `fontSize`** (todo `fontSize:` em
arquivo de tela precisa ser um nível da escala da §3) — cada valor listado na §2 (incl.
`controlOnImage`, `controlBorderOnImage`, `kickerScrim`,
`textShadowStrong`, `previewBg`, `previewBarBg`) precisa ter casa no
`theme.ts`; 27 screenshots "depois" espelhando os 27 "antes" (**16
celular**: 11 rotas + busca-resultados + busca-vazio + aparencia + dados +
sobre; **11 tablet**: as 11 rotas); CI verde com APK.

---

## 12. O que NÃO muda

- Contratos de dados/API (`src/data/`), schema/seed, TTL de cache, chave
  publishable no único lugar permitido.
- Navegação: mesmas 4 tabs e mesma pilha; nenhum gestual novo.
- A camada sazonal: conceito, 4 estações + off, hemisfério sul, acúmulo
  sobre a barra, partículas com native driver, pausa em background,
  reduced-motion e toque atravessando — só refinamento de cor/densidade.
- Zero WebView, sem anúncios, sem login, sem analytics.
- Conteúdo real: nada de nota/jogadores inventados; feedbacks dizem o que
  aconteceu de verdade ("cache", "seed", "rede").
- Corpo de texto continua na fonte do sistema; display é só Archivo Black,
  91 KB, OFL, pt-BR completo.
- Sem dependência nova pesada: continua só `Animated` (sem Reanimated/
  Lottie) e Ionicons como único set de ícones.
