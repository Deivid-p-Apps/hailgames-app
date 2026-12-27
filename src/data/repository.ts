import AsyncStorage from '@react-native-async-storage/async-storage';
import { SUPABASE_PUBLISHABLE_KEY, SUPABASE_URL } from './config';
import seedJson from './seed.json';

export interface DownloadInfo {
  label: string;
  url: string;
  sourceLabel?: string;
  sourceUrl?: string;
  version?: string;
  note?: string;
}

export type BodyBlock =
  | { t: 'h2' | 'p'; text: string }
  | { t: 'ul' | 'ol'; items: string[] }
  | { t: 'links'; items: { label: string; url: string; desc?: string }[] };

export interface Post {
  slug: string;
  title: string;
  summary: string;
  lead: string;
  date: string;
  categories: string[];
  tags: string[];
  featured: boolean;
  videoId: string | null;
  coverPath: string | null;
  download: DownloadInfo | null;
  body: BodyBlock[];
  faq: { q: string; a: string }[];
  readingTime: number;
}

export interface Game {
  title: string;
  videoTitle: string;
  videoId: string;
  views: number;
  methodKey: string;
  methodLabel: string;
  chipRef: string;
  platformOriginal: string;
  desc: string;
  tags: string[];
}

export interface Catalog {
  posts: Post[];
  games: Game[];
  source: 'rede' | 'cache' | 'seed';
  fetchedAt: number | null;
}

// ---------- parsing defensivo (seed e PostgREST têm formatos irmãos) ----------

const str = (v: unknown): string => (typeof v === 'string' ? v : '');
const strOrNull = (v: unknown): string | null => (typeof v === 'string' && v ? v : null);
const num = (v: unknown): number => (typeof v === 'number' && Number.isFinite(v) ? v : 0);
const strArr = (v: unknown): string[] =>
  Array.isArray(v) ? v.filter((x): x is string => typeof x === 'string') : [];
const rec = (v: unknown): Record<string, unknown> =>
  v && typeof v === 'object' && !Array.isArray(v) ? (v as Record<string, unknown>) : {};

const httpsOrUndef = (v: unknown): string | undefined =>
  typeof v === 'string' && /^https:\/\//.test(v) ? v : undefined;
export const isVideoId = (v: unknown): v is string =>
  typeof v === 'string' && /^[\w-]{11}$/.test(v);
export const isSlug = (v: unknown): v is string =>
  typeof v === 'string' && /^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(v);

function parseDownload(v: unknown): DownloadInfo | null {
  const d = rec(v);
  if (!httpsOrUndef(d.url)) return null;
  return {
    label: str(d.label) || 'Baixar',
    url: str(d.url),
    sourceLabel: strOrNull(d.sourceLabel) ?? undefined,
    sourceUrl: httpsOrUndef(d.sourceUrl),
    version: strOrNull(d.version) ?? undefined,
    note: strOrNull(d.note) ?? undefined,
  };
}

function parseBody(v: unknown): BodyBlock[] {
  if (!Array.isArray(v)) return [];
  const out: BodyBlock[] = [];
  for (const raw of v) {
    const b = rec(raw);
    if ((b.t === 'h2' || b.t === 'p') && str(b.text)) out.push({ t: b.t, text: str(b.text) });
    else if ((b.t === 'ul' || b.t === 'ol') && Array.isArray(b.items))
      out.push({ t: b.t, items: strArr(b.items) });
    else if (b.t === 'links' && Array.isArray(b.items)) {
      const items = b.items
        .map((i) => rec(i))
        .filter((i) => str(i.label) && httpsOrUndef(i.url))
        .map((i) => ({ label: str(i.label), url: str(i.url), desc: strOrNull(i.desc) ?? undefined }));
      if (items.length) out.push({ t: 'links', items });
    }
  }
  return out;
}

/** Aceita linha do seed (camelCase) ou do PostgREST (snake_case). */
export function parsePost(raw: unknown): Post | null {
  const p = rec(raw);
  const slug = str(p.slug);
  const title = str(p.title);
  if (!isSlug(slug) || !title) return null;
  const faqRaw = Array.isArray(p.faq) ? p.faq : [];
  return {
    slug,
    title,
    summary: str(p.summary),
    lead: str(p.lead),
    date: str(p.date) || str(p.post_date),
    categories: strArr(p.categories),
    tags: strArr(p.tags),
    featured: p.featured === true,
    videoId: isVideoId(p.videoId) ? p.videoId : isVideoId(p.video_id) ? p.video_id : null,
    coverPath: strOrNull(p.cover) ?? strOrNull(p.cover_path),
    download: parseDownload(p.download),
    body: parseBody(p.body),
    faq: faqRaw
      .map((f) => rec(f))
      .filter((f) => str(f.q) && str(f.a))
      .map((f) => ({ q: str(f.q), a: str(f.a) })),
    readingTime: num(p.readingTime) || num(p.reading_time),
  };
}

export function parseGame(raw: unknown): Game | null {
  const g = rec(raw);
  const title = str(g.title);
  const videoId = str(g.videoId) || str(g.video_id);
  if (!title || !isVideoId(videoId)) return null;
  return {
    title,
    videoTitle: str(g.videoTitle) || str(g.video_title),
    videoId,
    views: num(g.views),
    methodKey: str(g.methodKey) || str(g.method_key),
    methodLabel: str(g.methodLabel) || str(g.method_label),
    chipRef: str(g.chipRef) || str(g.chip_ref),
    platformOriginal: str(g.platformOriginal) || str(g.platform_original),
    desc: str(g.desc) || str(g.description),
    tags: strArr(g.tags),
  };
}

export function parseCatalog(postsRaw: unknown, gamesRaw: unknown): { posts: Post[]; games: Game[] } {
  const posts = (Array.isArray(postsRaw) ? postsRaw : [])
    .map(parsePost)
    .filter((p): p is Post => p !== null);
  const games = (Array.isArray(gamesRaw) ? gamesRaw : [])
    .map(parseGame)
    .filter((g): g is Game => g !== null);
  return { posts, games };
}

export function seedCatalog(): Catalog {
  const seed = rec(seedJson as unknown);
  const { posts, games } = parseCatalog(seed.posts, seed.games);
  return { posts, games, source: 'seed', fetchedAt: null };
}

// ---------- rede + cache ----------

const CACHE_KEY = 'hailgames.catalog.v2';
export const CACHE_TTL_MS = 6 * 60 * 60 * 1000;

async function fetchJson(path: string): Promise<unknown> {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), 12000);
  try {
    const res = await fetch(`${SUPABASE_URL}/rest/v1/${path}`, {
      headers: { apikey: SUPABASE_PUBLISHABLE_KEY, Accept: 'application/json' },
      signal: ctrl.signal,
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return await res.json();
  } finally {
    clearTimeout(timer);
  }
}

export async function fetchRemoteCatalog(): Promise<Catalog> {
  const [postsRaw, gamesRaw] = await Promise.all([
    fetchJson('posts?select=*&status=eq.published&order=published_at.desc,sort_order.asc'),
    fetchJson('catalog_games?select=*&order=sort_order.asc'),
  ]);
  const { posts, games } = parseCatalog(postsRaw, gamesRaw);
  if (!posts.length && !games.length) throw new Error('resposta vazia');
  const catalog: Catalog = { posts, games, source: 'rede', fetchedAt: Date.now() };
  AsyncStorage.setItem(CACHE_KEY, JSON.stringify(catalog)).catch(() => undefined);
  return catalog;
}

export async function readCache(): Promise<Catalog | null> {
  try {
    const raw = await AsyncStorage.getItem(CACHE_KEY);
    if (!raw) return null;
    const parsed = rec(JSON.parse(raw));
    const { posts, games } = parseCatalog(parsed.posts, parsed.games);
    if (!posts.length && !games.length) return null;
    return { posts, games, source: 'cache', fetchedAt: num(parsed.fetchedAt) || null };
  } catch {
    return null;
  }
}

export async function clearCache(): Promise<void> {
  await AsyncStorage.removeItem(CACHE_KEY);
}

/** Seed imediato -> cache -> rede (quem chama decide o refresh). */
export async function loadCatalog(forceNetwork = false): Promise<Catalog> {
  if (!forceNetwork) {
    const cached = await readCache();
    if (cached?.fetchedAt && Date.now() - cached.fetchedAt < CACHE_TTL_MS) return cached;
  }
  try {
    return await fetchRemoteCatalog();
  } catch {
    const cached = await readCache();
    return cached ?? seedCatalog();
  }
}

export const CATEGORY_LABEL: Record<string, string> = {
  'port-nativo': 'Port nativo',
  machlator: 'Machlator',
  'lemon-native': 'Lemon Native',
  bachata: 'Bachata',
  hakux: 'hakuX',
  '3decker-nx': '3decker-NX',
  classicos: 'Clássicos',
  guias: 'Guias',
  noticias: 'Notícias',
  navegador: 'Navegador',
  'nao-informado': 'Método não informado',
};

export const categoryLabel = (key: string): string => CATEGORY_LABEL[key] ?? key;
