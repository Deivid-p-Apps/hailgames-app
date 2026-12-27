-- Hailgames (app Android) — schema inicial, projeto Supabase "hailgames".
-- Fonte dos dados: site Hail Games (data/posts.json + js/catalog-data.js),
-- migrados sem alteração de conteúdo pelo seed (scripts/seed.py).
--
-- Segurança:
--   * RLS ativado nas duas tabelas.
--   * anon/authenticated só podem SELECT: posts publicados e catálogo.
--   * Nenhuma policy de escrita para anon/authenticated e grants de
--     escrita explicitamente revogados (defesa em profundidade).
--   * service_role/secret key nunca vai para o app; escrita só via
--     Management API / SQL editor com a conta do dono.

create extension if not exists pgcrypto;

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

-- ---------------------------------------------------------------- posts
create table if not exists public.posts (
  id                bigint generated always as identity primary key,
  source_id         text not null,
  slug              text not null unique,
  title             text not null,
  summary           text not null default '',
  lead              text not null default '',
  post_date         date,
  categories        text[] not null default '{}',
  tags              text[] not null default '{}',
  featured          boolean not null default false,
  seed              boolean not null default false,
  status            text not null default 'draft'
                      check (status in ('published', 'draft')),
  video_id          text,
  cover_path        text,
  download          jsonb,
  body              jsonb not null default '[]'::jsonb,
  faq               jsonb not null default '[]'::jsonb,
  reading_time      integer,
  published_at      timestamptz,
  source_created_at timestamptz,
  source_updated_at timestamptz,
  sort_order        integer not null default 0,
  created_at        timestamptz not null default now(),
  updated_at        timestamptz not null default now()
);

create index if not exists posts_published_at_idx
  on public.posts (published_at desc);
create index if not exists posts_status_published_idx
  on public.posts (status, published_at desc);
create index if not exists posts_categories_idx
  on public.posts using gin (categories);
create index if not exists posts_tags_idx
  on public.posts using gin (tags);

drop trigger if exists posts_set_updated_at on public.posts;
create trigger posts_set_updated_at
  before update on public.posts
  for each row execute function public.set_updated_at();

-- ---------------------------------------------------------- catalog_games
create table if not exists public.catalog_games (
  id                bigint generated always as identity primary key,
  title             text not null,
  video_title       text not null default '',
  video_id          text not null unique,
  views             bigint not null default 0,
  method_key        text not null default 'nao-informado',
  method_label      text not null default '',
  chip_ref          text not null default '',
  platform_original text not null default '',
  description       text not null default '',
  tags              text[] not null default '{}',
  sort_order        integer not null default 0,
  created_at        timestamptz not null default now(),
  updated_at        timestamptz not null default now()
);

create index if not exists catalog_games_method_key_idx
  on public.catalog_games (method_key);
create index if not exists catalog_games_views_idx
  on public.catalog_games (views desc);
create index if not exists catalog_games_tags_idx
  on public.catalog_games using gin (tags);

drop trigger if exists catalog_games_set_updated_at on public.catalog_games;
create trigger catalog_games_set_updated_at
  before update on public.catalog_games
  for each row execute function public.set_updated_at();

-- ------------------------------------------------------------------- RLS
alter table public.posts enable row level security;
alter table public.catalog_games enable row level security;

drop policy if exists "posts public read published" on public.posts;
create policy "posts public read published"
  on public.posts
  for select
  to anon, authenticated
  using (status = 'published');

drop policy if exists "catalog public read" on public.catalog_games;
create policy "catalog public read"
  on public.catalog_games
  for select
  to anon, authenticated
  using (true);

-- Grants mínimos: só SELECT para os papéis públicos; escrita revogada.
revoke all on public.posts from public, anon, authenticated;
revoke all on public.catalog_games from public, anon, authenticated;
grant select on public.posts to anon, authenticated;
grant select on public.catalog_games to anon, authenticated;
