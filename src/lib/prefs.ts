import { SeasonPref } from './format';

export interface Prefs {
  favorites: string[];
  seasonPref: SeasonPref;
  particles: boolean;
}

const SEASON_PREFS: SeasonPref[] = ['auto', 'verao', 'outono', 'inverno', 'primavera', 'off'];

/** Valida preferências lidas do armazenamento; qualquer lixo vira padrão. */
export function parsePrefs(raw: unknown): Prefs {
  const p =
    raw && typeof raw === 'object' && !Array.isArray(raw)
      ? (raw as Record<string, unknown>)
      : {};
  return {
    favorites: Array.isArray(p.favorites)
      ? p.favorites.filter((f): f is string => typeof f === 'string')
      : [],
    seasonPref: SEASON_PREFS.includes(p.seasonPref as SeasonPref)
      ? (p.seasonPref as SeasonPref)
      : 'auto',
    particles: typeof p.particles === 'boolean' ? p.particles : true,
  };
}
