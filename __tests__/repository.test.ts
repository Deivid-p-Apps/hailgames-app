import { parseCatalog, parseGame, parsePost, seedCatalog } from '../src/data/repository';

describe('seed embutido', () => {
  it('tem 11 posts e 28 jogos reais', () => {
    const seed = seedCatalog();
    expect(seed.posts).toHaveLength(11);
    expect(seed.games).toHaveLength(28);
    expect(seed.posts.every((p) => p.slug && p.title)).toBe(true);
    expect(seed.games.every((g) => g.videoId)).toBe(true);
  });
});

describe('parsing defensivo', () => {
  it('aceita linha snake_case do PostgREST', () => {
    const post = parsePost({
      slug: 'x',
      title: 'Título',
      post_date: '2026-12-27',
      video_id: 'abcDEF123_-',
      reading_time: 2,
      categories: ['guias', 42],
      body: [{ t: 'p', text: 'oi' }, { t: 'script', text: 'x' }, 'lixo'],
      faq: [{ q: 'a?', a: 'b' }, { q: '', a: 'c' }],
      download: { label: 'Baixar', url: 'https://github.com/x/y' },
    });
    expect(post?.date).toBe('2026-12-27');
    expect(post?.videoId).toBe('abcDEF123_-');
    expect(post?.categories).toEqual(['guias']);
    expect(post?.body).toHaveLength(1);
    expect(post?.faq).toHaveLength(1);
    expect(post?.download?.url).toContain('github.com');
  });

  it('rejeita lixo e download não-http', () => {
    expect(parsePost(null)).toBeNull();
    expect(parsePost({ slug: 'x' })).toBeNull();
    expect(parseGame({ title: 'Jogo' })).toBeNull();
    const post = parsePost({
      slug: 'x',
      title: 'T',
      download: { label: 'Baixar', url: 'javascript:alert(1)' },
    });
    expect(post?.download).toBeNull();
  });

  it('parseCatalog filtra inválidos', () => {
    const { posts, games } = parseCatalog([{ slug: 'a', title: 'A' }, null, 7], 'não-array');
    expect(posts).toHaveLength(1);
    expect(games).toHaveLength(0);
  });
});

describe('validação de formato (rodada 2)', () => {
  it('rejeita slug/videoId inválidos e links http', () => {
    expect(parsePost({ slug: 'Slug Inválido!', title: 'T' })).toBeNull();
    expect(parseGame({ title: 'J', videoId: 'curto' })).toBeNull();
    const post = parsePost({
      slug: 'ok-slug',
      title: 'T',
      videoId: 'invalido!!',
      download: { label: 'Baixar', url: 'http://exemplo.com/x.apk' },
      body: [
        {
          t: 'links',
          items: [
            { label: 'http', url: 'http://exemplo.com' },
            { label: 'https', url: 'https://exemplo.com' },
          ],
        },
      ],
    });
    expect(post?.videoId).toBeNull();
    expect(post?.download).toBeNull();
    expect(post?.body[0]).toEqual({
      t: 'links',
      items: [{ label: 'https', url: 'https://exemplo.com', desc: undefined }],
    });
  });

  it('catálogo vazio/erro de parsing não quebra', () => {
    expect(parseCatalog(null, undefined)).toEqual({ posts: [], games: [] });
    expect(parseCatalog('erro', 42)).toEqual({ posts: [], games: [] });
  });
});
