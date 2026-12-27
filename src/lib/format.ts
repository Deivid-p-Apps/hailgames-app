export type Season = 'verao' | 'outono' | 'inverno' | 'primavera';
export type SeasonPref = 'auto' | Season | 'off';

/** Estação do hemisfério sul para uma data (mês 0-11). */
export function seasonForDate(date: Date): Season {
  const m = date.getMonth();
  if (m === 11 || m <= 1) return 'verao'; // dez–fev (até mar)
  if (m <= 4) return 'outono'; // mar–mai (até jun)
  if (m <= 7) return 'inverno'; // jun–ago (até set)
  return 'primavera'; // set–nov (até dez)
}

export function resolveSeason(pref: SeasonPref, date = new Date()): Season | null {
  if (pref === 'off') return null;
  if (pref === 'auto') return seasonForDate(date);
  return pref;
}

export const SEASON_LABEL: Record<Season, string> = {
  verao: 'Verão',
  outono: 'Outono',
  inverno: 'Inverno',
  primavera: 'Primavera',
};

/** Remove acentos e baixa a caixa para busca tolerante. */
export function normalize(text: string): string {
  return text
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .toLowerCase()
    .trim();
}

export function matchesQuery(haystacks: (string | null | undefined)[], query: string): boolean {
  const q = normalize(query);
  if (!q) return true;
  const joined = normalize(haystacks.filter(Boolean).join(' '));
  return q.split(/\s+/).every((word) => joined.includes(word));
}

const MONTHS = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];

/** '2026-12-27' -> '27 de dez de 2026'. Inválido -> ''. */
export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '';
  const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(iso);
  if (!m) return '';
  const month = MONTHS[Number(m[2]) - 1];
  if (!month) return '';
  return `${Number(m[3])} de ${month} de ${m[1]}`;
}

/** 4877 -> '4,9 mil'; 1200000 -> '1,2 mi'. */
export function formatViews(views: number | null | undefined): string {
  if (views == null || !Number.isFinite(views) || views < 0) return '';
  if (views < 1000) return String(Math.round(views));
  if (views < 1_000_000) return `${(views / 1000).toFixed(1).replace('.', ',').replace(',0', '')} mil`;
  return `${(views / 1_000_000).toFixed(1).replace('.', ',').replace(',0', '')} mi`;
}

export function readingLabel(minutes: number | null | undefined): string {
  if (!minutes || minutes <= 0) return '';
  return `${minutes} min de leitura`;
}

export function youtubeThumb(videoId: string | null | undefined, quality: 'maxres' | 'sd' | 'hq' = 'maxres'): string | null {
  if (!videoId || !/^[\w-]{11}$/.test(videoId)) return null;
  return `https://i.ytimg.com/vi/${videoId}/${quality}default.jpg`;
}

export function youtubeUrl(videoId: string | null | undefined): string | null {
  if (!videoId || !/^[\w-]{11}$/.test(videoId)) return null;
  return `https://www.youtube.com/watch?v=${videoId}`;
}
