import { parsePrefs } from '../src/lib/prefs';

describe('parsePrefs', () => {
  it('aceita valores válidos', () => {
    expect(parsePrefs({ favorites: ['a', 'b'], seasonPref: 'inverno', particles: false })).toEqual({
      favorites: ['a', 'b'],
      seasonPref: 'inverno',
      particles: false,
    });
  });
  it('lixo vira padrão seguro', () => {
    expect(parsePrefs(null)).toEqual({ favorites: [], seasonPref: 'auto', particles: true });
    expect(parsePrefs({ favorites: [1, null], seasonPref: 'marte', particles: 'sim' })).toEqual({
      favorites: [],
      seasonPref: 'auto',
      particles: true,
    });
  });
});
