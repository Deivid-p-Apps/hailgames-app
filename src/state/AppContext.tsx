import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { Platform } from 'react-native';
import { Catalog, loadCatalog, seedCatalog } from '../data/repository';
import { SeasonPref } from '../lib/format';
import { parsePrefs } from '../lib/prefs';

interface AppState {
  catalog: Catalog;
  loading: boolean;
  refreshing: boolean;
  /** Flag de UI (§7): refresh() terminou sem chegar a 'rede'. Cold start offline não liga. */
  refreshFailed: boolean;
  refresh: () => Promise<void>;
  favorites: Set<string>;
  toggleFavorite: (slug: string) => void;
  seasonPref: SeasonPref;
  setSeasonPref: (p: SeasonPref) => void;
  particles: boolean;
  setParticles: (v: boolean) => void;
}

const Ctx = createContext<AppState | null>(null);
const PREF_KEY = 'hailgames.prefs.v2';

// Só preview web (screenshots/inspeção): no Android de produção é inerte.
function queryParam(name: string): string | null {
  if (Platform.OS !== 'web' || typeof window === 'undefined') return null;
  return new URLSearchParams(window.location.search).get(name);
}

export function AppProvider({ children }: { children: React.ReactNode }) {
  const [catalog, setCatalog] = useState<Catalog>(() => seedCatalog());
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [refreshFailed, setRefreshFailed] = useState(false);
  const [favorites, setFavorites] = useState<Set<string>>(new Set());
  const [seasonPref, setSeasonPrefState] = useState<SeasonPref>(() => {
    const q = queryParam('season');
    return q === 'verao' || q === 'outono' || q === 'inverno' || q === 'primavera' || q === 'off'
      ? q
      : 'auto';
  });
  const [particles, setParticlesState] = useState(true);

  const stateRef = useRef({ favorites, seasonPref, particles });
  stateRef.current = { favorites, seasonPref, particles };
  const persist = useCallback(() => {
    const cur = stateRef.current;
    AsyncStorage.setItem(
      PREF_KEY,
      JSON.stringify({
        favorites: [...cur.favorites],
        seasonPref: cur.seasonPref,
        particles: cur.particles,
      }),
    ).catch(() => undefined);
  }, []);

  useEffect(() => {
    let alive = true;
    (async () => {
      try {
        const raw = await AsyncStorage.getItem(PREF_KEY);
        if (raw && alive) {
          const p = parsePrefs(JSON.parse(raw));
          setFavorites(new Set(p.favorites));
          if (!queryParam('season')) setSeasonPrefState(p.seasonPref);
          setParticlesState(p.particles);
        }
      } catch {
        /* preferências são opcionais */
      }
      const fresh = await loadCatalog();
      if (alive) {
        setCatalog(fresh);
        setLoading(false);
      }
    })();
    return () => {
      alive = false;
    };
  }, []);

  const refresh = useCallback(async () => {
    setRefreshing(true);
    try {
      const fresh = await loadCatalog(true);
      setCatalog(fresh);
      // loadCatalog nunca rejeita (cai para cache/seed em repository.ts):
      // a falha só é observável pela fonte do resultado.
      setRefreshFailed(fresh.source !== 'rede');
    } finally {
      setRefreshing(false);
    }
  }, []);

  const toggleFavorite = useCallback(
    (slug: string) => {
      const next = new Set(stateRef.current.favorites);
      if (next.has(slug)) next.delete(slug);
      else next.add(slug);
      stateRef.current = { ...stateRef.current, favorites: next };
      setFavorites(next);
      persist();
    },
    [persist],
  );

  const setSeasonPref = useCallback(
    (p: SeasonPref) => {
      stateRef.current = { ...stateRef.current, seasonPref: p };
      setSeasonPrefState(p);
      persist();
    },
    [persist],
  );

  const setParticles = useCallback(
    (v: boolean) => {
      stateRef.current = { ...stateRef.current, particles: v };
      setParticlesState(v);
      persist();
    },
    [persist],
  );

  const value = useMemo<AppState>(
    () => ({
      catalog,
      loading,
      refreshing,
      refreshFailed,
      refresh,
      favorites,
      toggleFavorite,
      seasonPref,
      setSeasonPref,
      particles,
      setParticles,
    }),
    [catalog, loading, refreshing, refreshFailed, refresh, favorites, toggleFavorite, seasonPref, setSeasonPref, particles, setParticles],
  );
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useApp(): AppState {
  const ctx = useContext(Ctx);
  if (!ctx) throw new Error('useApp fora do AppProvider');
  return ctx;
}

export { queryParam };
