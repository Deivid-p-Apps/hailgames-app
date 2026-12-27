import {
  formatDate,
  formatViews,
  matchesQuery,
  normalize,
  resolveSeason,
  seasonForDate,
  youtubeThumb,
} from '../src/lib/format';

describe('estação (hemisfério sul)', () => {
  it.each([
    [0, 'verao'],
    [1, 'verao'],
    [2, 'outono'],
    [4, 'outono'],
    [5, 'inverno'],
    [7, 'inverno'],
    [8, 'primavera'],
    [10, 'primavera'],
    [11, 'verao'],
  ] as const)('mês %i -> %s', (month, expected) => {
    expect(seasonForDate(new Date(2026, month, 15))).toBe(expected);
  });

  it('resolve preferência', () => {
    const jan = new Date(2026, 0, 10);
    expect(resolveSeason('auto', jan)).toBe('verao');
    expect(resolveSeason('inverno', jan)).toBe('inverno');
    expect(resolveSeason('off', jan)).toBeNull();
  });
});

describe('busca sem acento', () => {
  it('normaliza', () => {
    expect(normalize('  Catálogo AÇÃO ')).toBe('catalogo acao');
  });
  it('casa palavras em qualquer campo', () => {
    expect(matchesQuery(['Ultimate Spider-Man', 'clássico'], 'classico spider')).toBe(true);
    expect(matchesQuery(['Sonic Rush'], 'mario')).toBe(false);
    expect(matchesQuery(['Sonic Rush'], '')).toBe(true);
  });
});

describe('formatação', () => {
  it('data', () => {
    expect(formatDate('2026-12-27')).toBe('27 de dez de 2026');
    expect(formatDate('lixo')).toBe('');
    expect(formatDate(null)).toBe('');
  });
  it('views', () => {
    expect(formatViews(86)).toBe('86');
    expect(formatViews(4877)).toBe('4,9 mil');
    expect(formatViews(2000)).toBe('2 mil');
    expect(formatViews(1_250_000)).toBe('1,3 mi');
    expect(formatViews(null)).toBe('');
  });
});

describe('capas em alta resolução', () => {
  it('pede maxres por padrão e desce a cadeia', () => {
    expect(youtubeThumb('LGqLyEXz7GA')).toContain('maxresdefault');
    expect(youtubeThumb('LGqLyEXz7GA', 'sd')).toContain('sddefault');
    expect(youtubeThumb('curto')).toBeNull();
  });
});
