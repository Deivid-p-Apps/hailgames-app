# Supabase — projeto "hailgames" (app Android Hailgames)

Criado e provado em 27/12/2026. Dados migrados do site Hail Games sem
alteração de conteúdo: `data/posts.json` (11 posts publicados) e
`js/catalog-data.js` (catálogo de 28 jogos). O site continua intacto;
este projeto é a fonte de dados do app.

## Projeto

- Nome: `hailgames`
- Ref: `osmyxjvtiaccsgnyxtrc`
- Região: `sa-east-1` (São Paulo)
- Status: `ACTIVE_HEALTHY` (HTTP 201 na criação, confirmado via GET)
- Plano: free, organização "Deivid" (`kcckmgqggenyrdcqaorp`)
- PostgREST: `https://osmyxjvtiaccsgnyxtrc.supabase.co/rest/v1`

## Chaves públicas (podem ir no app — são públicas por design)

Publishable (recomendada para cliente novo; enviar só no header `apikey`):

```text
sb_publishable_xFO81M4rzZxykXn9wXeEcQ_XufW6RcT
```

Anon JWT legada (headers `apikey` + `Authorization: Bearer <chave>`):

```text
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9zbXl4anZ0aWFjY3Nnbnl4dHJjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTgzOTE2ODIsImV4cCI6MjExMzk2NzY4Mn0.7NBY0DUgZYU9ie-CDJAltYyJU0cAcxM4Hw7wKnN6INE
```

As duas foram provadas em 27/12/2026: GET posts publicados = 11,
GET catálogo = 28, HTTP 200 nas duas.

**Nunca** colocar no app/repo: service_role, secret key ou senha do
banco. Escrita é só pela conta do dono (Management API / SQL editor);
anon tentando POST/PATCH/DELETE recebe HTTP 401 (permission denied).

## Endpoints (PostgREST)

```text
GET /rest/v1/posts?select=*&status=eq.published&order=published_at.desc,sort_order.asc
GET /rest/v1/posts?select=*&slug=eq.<slug>
GET /rest/v1/catalog_games?select=*&order=sort_order.asc
GET /rest/v1/catalog_games?select=*&method_key=eq.port-nativo&order=views.desc
```

Headers: `apikey: <chave pública>` (e, com a anon JWT, também
`Authorization: Bearer <chave>`). RLS garante que anon só enxerga
posts com `status='published'` (rascunho testado: invisível, count 0).

## Tabela `posts` (11 linhas, todas published)

| Coluna | Tipo | Origem/obs |
|---|---|---|
| id | bigint identity | PK interna |
| source_id | text | `id` do posts.json |
| slug | text unique | chave natural / upsert do seed |
| title | text | |
| summary | text | |
| lead | text | |
| post_date | date | `date` do posts.json |
| categories | text[] | ex.: `port-nativo`, `guias`, `3decker-nx` |
| tags | text[] | |
| featured | boolean | |
| seed | boolean | flag original do site |
| status | text | `published` ou `draft` (check) |
| video_id | text nullable | YouTube; 8 dos 11 têm |
| cover_path | text nullable | só Biomutant: `assets/covers/biomutant-android-3decker-nx.jpg` (caminho no repo do site) |
| download | jsonb nullable | `{label,url,sourceLabel,sourceUrl,version,note}`; 2 posts têm |
| body | jsonb | blocos `[{t:"h2"\|"p"\|"ul"\|"ol"\|"links", text?, items?}]` |
| faq | jsonb | `[{q, a}]` |
| reading_time | integer | minutos |
| published_at | timestamptz | |
| source_created_at / source_updated_at | timestamptz | `createdAt`/`updatedAt` do site |
| sort_order | integer | ordem no posts.json |
| created_at / updated_at | timestamptz | do banco (trigger atualiza) |

Capa: se `cover_path` for null e houver `video_id`, a thumbnail é a
mesma do site: `https://i.ytimg.com/vi/<video_id>/hqdefault.jpg`.
Os 3 posts sem vídeo e sem `cover_path` no posts.json
(`machlator-vs-lemon-vs-bachata`, `meu-snapdragon-roda`,
`android-ports-br-comunidade`) têm SVG em `assets/covers/` no repo do
site, mas o posts.json não referencia — o app decide o placeholder.

## Tabela `catalog_games` (28 linhas)

| Coluna | Tipo | Origem/obs |
|---|---|---|
| id | bigint identity | PK interna |
| title | text | nome do jogo |
| video_title | text | título do vídeo no canal |
| video_id | text unique | YouTube; chave natural / upsert |
| views | bigint | views na extração de 27/12/2026 (muda com o tempo) |
| method_key | text | `port-nativo`, `machlator`, `lemon-native`, `bachata`, `hakux`, `navegador`, `nao-informado` |
| method_label | text | rótulo exibido no site |
| chip_ref | text | ex.: `Snapdragon 888+` |
| platform_original | text | |
| description | text | `desc` do catalog-data.js |
| tags | text[] | |
| sort_order | integer | ordem no catálogo do site |
| created_at / updated_at | timestamptz | do banco |

Thumbnail do jogo: `https://i.ytimg.com/vi/<video_id>/hqdefault.jpg`;
vídeo: `https://www.youtube.com/watch?v=<video_id>`.

## Schema, seed e segurança

- Schema versionado: `supabase/migrations/0001_schema.sql`
  (RLS ativado nas duas tabelas; policy pública só de SELECT —
  posts publicados e catálogo; grants de escrita revogados de
  anon/authenticated; índices em published_at, categories/tags GIN,
  method_key, views).
- Seed reproduzível e idempotente: `python3 scripts/seed.py` gera
  `supabase/seed.sql` a partir do site (somente leitura); aplicar com
  o helper do conector:
  `python3 ~/workspace/custom-connectors/custom.supabase/bin/supabase.py sql osmyxjvtiaccsgnyxtrc --file supabase/seed.sql`
  Rodado 2x em 27/12/2026: contagens estáveis (11/28).
- Provas de 27/12/2026 (PostgREST, chave pública): GET posts
  published 200/11, GET catalog_games 200/28 (anon e publishable);
  POST/PATCH/DELETE anon = 401 permission denied, dados intactos;
  rascunho inserido via SQL invisível para anon e depois removido.
- Limite honesto do plano free: projeto pode pausar por inatividade
  prolongada (regra do Supabase free); o app deve tratar erro de rede
  e, idealmente, ter cache local/seed embutido.
