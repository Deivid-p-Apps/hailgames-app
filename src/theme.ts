import { Easing, TextStyle } from 'react-native';

/**
 * Fonte da verdade visual do redesign (docs/ui-redesign/DESIGN.md §2–§6).
 * Nenhum hex/rgba/valor visual pode ficar solto fora deste arquivo nos
 * arquivos de base; telas migram para os tokens nos lotes 2–4.
 */

// ---------------------------------------------------------------------------
// §2 — Paleta
// ---------------------------------------------------------------------------

export const colors = {
  // Neutros (mantidos; auditados)
  bg: '#0a0a0b',
  surface: '#161618',
  surface2: '#1f1f22',
  surfaceBar: '#121214',
  border: '#2b2b2f',
  borderStrong: '#6b6b73',
  text: '#f5f5f0',
  muted: '#b3b3b8',
  faint: '#8e8e94',
  // Acento e estados
  accent: '#ffe600',
  accentPressed: '#f2da00',
  accentActive: '#e6cf00',
  onAccent: '#141400',
  accentSoft: '#26260a',
  // Semânticos
  success: '#4ade80',
  warning: '#fb923c',
  danger: '#ff6b5e',
  info: '#7cc0ff',
  // Overlay e controles sobre imagem / prévias
  scrim: 'rgba(0,0,0,0.6)',
  controlOnImage: 'rgba(10,10,11,0.55)',
  controlBorderOnImage: 'rgba(255,255,255,0.18)',
  kickerScrim: 'rgba(5,5,6,0.62)',
  textShadowStrong: 'rgba(0,0,0,0.85)',
  previewBg: '#101012',
  previewBarBg: '#131315',
} as const;

// ---------------------------------------------------------------------------
// §2 — Gradientes (substituem as 3 variantes duplicadas)
// ---------------------------------------------------------------------------

/** Hero de Início e detalhes. */
export const gradientHero = {
  colors: ['rgba(5,5,6,0.5)', 'transparent', 'rgba(5,5,6,0.55)', 'rgba(10,10,11,0.97)'],
  locations: [0, 0.3, 0.58, 1],
} as const;

/** Card imagem-inteira (Post/GameCard). */
export const gradientCard = {
  colors: ['transparent', 'rgba(5,5,6,0.62)', 'rgba(5,5,6,0.96)'],
  locations: [0.28, 0.62, 1],
} as const;

/** Capa faltando (fallback da marca). */
export const gradientPlaceholder = ['#2a2a12', '#141414', '#0a0a0b'] as const;

// ---------------------------------------------------------------------------
// §3 — Tipografia
// ---------------------------------------------------------------------------

/** Família display bundlada (registrada no App.tsx via expo-font). Corpo segue a fonte do sistema. */
export const fonts = {
  display: 'ArchivoBlack',
  system: undefined, // explicita que corpo/label/meta usam a fonte do sistema
} as const;

export interface TypeLevel {
  /** Presente só nos níveis display (Archivo Black). Ausente = fonte do sistema. */
  fontFamily?: typeof fonts.display;
  fontSize: number;
  lineHeight: number;
  letterSpacing: number;
  fontWeight?: TextStyle['fontWeight'];
  /** Teto de escala de fonte; ausente = segue o aparelho sem teto. */
  maxFontSizeMultiplier?: number;
  /** Só no wordmark (logotipo, uppercase por estilo). */
  textTransform?: TextStyle['textTransform'];
}

export const type = {
  /** Título de tela (Catálogo/Busca/Ajustes). */
  display: {
    fontFamily: fonts.display,
    fontSize: 30,
    lineHeight: 36,
    letterSpacing: -0.5,
    fontWeight: '400',
    maxFontSizeMultiplier: 1.3,
  },
  /** Título de sub-tela, título de hero. */
  title: {
    fontFamily: fonts.display,
    fontSize: 24,
    lineHeight: 30,
    letterSpacing: -0.4,
    fontWeight: '400',
    maxFontSizeMultiplier: 1.3,
  },
  /** Título de card — usar sempre com numberOfLines. */
  cardTitle: {
    fontFamily: fonts.display,
    fontSize: 18,
    lineHeight: 23,
    letterSpacing: -0.3,
    fontWeight: '400',
    maxFontSizeMultiplier: 1.3,
  },
  /** SectionTitle. */
  section: {
    fontFamily: fonts.display,
    fontSize: 20,
    lineHeight: 26,
    letterSpacing: -0.3,
    fontWeight: '400',
    maxFontSizeMultiplier: 1.3,
  },
  /** Parágrafo de artigo, resposta de FAQ — sem teto. */
  body: { fontSize: 16, lineHeight: 24, letterSpacing: 0 },
  /** Lead do artigo — sem teto. */
  bodyStrong: { fontSize: 17, lineHeight: 26, letterSpacing: 0 },
  /** Linha de ajuste, CTA secundário — sem teto. */
  label: { fontSize: 15, lineHeight: 20, letterSpacing: 0, fontWeight: '700' },
  /** Data, views, subtítulo de card — sem teto. */
  meta: { fontSize: 13, lineHeight: 18, letterSpacing: 0, fontWeight: '600' },
  /** Kicker uppercase (categoria/plataforma). */
  micro: {
    fontSize: 11.5,
    lineHeight: 14,
    letterSpacing: 1.2,
    fontWeight: '800',
    maxFontSizeMultiplier: 1.4,
  },
  /** Rótulo da tab bar — fixo (não pode requebrar a barra). */
  tabLabel: {
    fontSize: 11.5,
    lineHeight: 14,
    letterSpacing: 0,
    fontWeight: '600',
    maxFontSizeMultiplier: 1.2,
  },
  /** Chips — uma linha. */
  chipLabel: {
    fontSize: 13.5,
    lineHeight: 18,
    letterSpacing: 0,
    fontWeight: '600',
    maxFontSizeMultiplier: 1.2,
  },
  /** Wordmark HAILGAMES do hero — exceção declarada (marca desenhada). */
  wordmark: {
    fontSize: 15,
    lineHeight: 20,
    letterSpacing: 2.2,
    fontWeight: '900',
    maxFontSizeMultiplier: 1.2,
    textTransform: 'uppercase',
  },
} satisfies Record<string, TypeLevel>;

// ---------------------------------------------------------------------------
// §4 — Espaço, raios, elevação, alvos de toque
// ---------------------------------------------------------------------------

/** Base 4, reescalado (era 6/10/16/22/32). Chaves antigas mantidas para as telas. */
export const space = { '2xs': 4, xs: 8, sm: 12, md: 16, lg: 24, xl: 32, '2xl': 40 } as const;

export const radius = { sm: 12, md: 16, lg: 22, pill: 999 } as const;

/** Android: cards/grupos são flat + borda hairline; raised = toast; overlay = banner/hero. */
export const elevation = { flat: 0, raised: 4, overlay: 8 } as const;

/** Alvo mínimo de toque e gap mínimo entre alvos vizinhos. */
export const touch = { min: 48, gap: 8 } as const;

/** Teto de largura de conteúdo (cards) e do hero em janelas largas. */
export const contentMax = 640;
export const heroMax = 720;

// ---------------------------------------------------------------------------
// §6 — Movimento (única fonte de verdade; reexportado em src/lib/motion.ts)
// ---------------------------------------------------------------------------

export const motion = {
  /** Durações em ms: fast (toque/chevron), base (card/toast), slow (hero/camada). */
  duration: { fast: 150, base: 260, slow: 420 },
  /** Entrada out-cubic, saída in-cubic. */
  easing: {
    enter: Easing.out(Easing.cubic),
    exit: Easing.in(Easing.cubic),
  },
  /** Stagger de listas (índice 0-based): delay = min(i * step, max). */
  stagger: { step: 40, max: 240 },
  /** Duração do pulso do skeleton. */
  skeletonPulse: 700,
} as const;
