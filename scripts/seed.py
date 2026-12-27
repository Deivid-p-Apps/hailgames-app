#!/usr/bin/env python3
"""Gera supabase/seed.sql a partir dos dados reais do site Hail Games.

Fontes (somente leitura, site intacto):
  <site>/data/posts.json        -> tabela public.posts
  <site>/js/catalog-data.js     -> tabela public.catalog_games
                                   (window.HAIL_GAMES; lido via node)

Uso:
  python3 scripts/seed.py [--site ~/workspace/hail-games-blog-github]

O SQL gerado é idempotente (upsert por slug / video_id) e não contém
nenhum token ou senha. Aplique com o helper do conector Supabase:
  python3 ~/workspace/custom-connectors/custom.supabase/bin/supabase.py \
      sql <ref> --file supabase/seed.sql
"""
import argparse
import json
import subprocess
import sys
from pathlib import Path

APP_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SITE = Path.home() / "workspace" / "hail-games-blog-github"


def load_catalog(site: Path):
    catalog_js = site / "js" / "catalog-data.js"
    node_code = (
        "global.window={};"
        f"require({json.dumps(str(catalog_js))});"
        "process.stdout.write(JSON.stringify(window.HAIL_GAMES));"
    )
    out = subprocess.run(
        ["node", "-e", node_code], capture_output=True, text=True, check=True
    )
    return json.loads(out.stdout)


def q(value):
    """Literal SQL seguro (aspas simples duplicadas)."""
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "true" if value else "false"
    if isinstance(value, (int, float)):
        return str(value)
    return "'" + str(value).replace("'", "''") + "'"


def q_json(value):
    if value is None:
        return "NULL"
    return q(json.dumps(value, ensure_ascii=False)) + "::jsonb"


def q_array(values):
    if not values:
        return "'{}'::text[]"
    return "ARRAY[" + ", ".join(q(v) for v in values) + "]::text[]"


POST_COLUMNS = [
    "source_id", "slug", "title", "summary", "lead", "post_date",
    "categories", "tags", "featured", "seed", "status", "video_id",
    "cover_path", "download", "body", "faq", "reading_time",
    "published_at", "source_created_at", "source_updated_at", "sort_order",
]

CATALOG_COLUMNS = [
    "title", "video_title", "video_id", "views", "method_key",
    "method_label", "chip_ref", "platform_original", "description",
    "tags", "sort_order",
]


def post_values(post, index):
    return [
        q(post["id"]),
        q(post["slug"]),
        q(post["title"]),
        q(post.get("summary", "")),
        q(post.get("lead", "")),
        q(post.get("date")),
        q_array(post.get("categories", [])),
        q_array(post.get("tags", [])),
        q(bool(post.get("featured", False))),
        q(bool(post.get("seed", False))),
        q(post.get("status", "draft")),
        q(post.get("videoId")),
        q(post.get("cover")),
        q_json(post.get("download")),
        q_json(post.get("body", [])),
        q_json(post.get("faq", [])),
        q(post.get("readingTime")),
        q(post.get("publishedAt")),
        q(post.get("createdAt")),
        q(post.get("updatedAt")),
        q(index),
    ]


def catalog_values(game, index):
    return [
        q(game["title"]),
        q(game.get("videoTitle", "")),
        q(game["videoId"]),
        q(game.get("views", 0)),
        q(game.get("methodKey", "nao-informado")),
        q(game.get("methodLabel", "")),
        q(game.get("chipRef", "")),
        q(game.get("platformOriginal", "")),
        q(game.get("desc", "")),
        q_array(game.get("tags", [])),
        q(index),
    ]


def upsert(table, columns, rows, conflict_key):
    updates = ",\n    ".join(
        f"{c} = excluded.{c}" for c in columns if c != conflict_key
    )
    values = ",\n  ".join("(" + ", ".join(row) + ")" for row in rows)
    return (
        f"insert into public.{table} ({', '.join(columns)})\nvalues\n  {values}\n"
        f"on conflict ({conflict_key}) do update set\n    {updates};\n"
    )


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--site", default=str(DEFAULT_SITE))
    parser.add_argument(
        "--out", default=str(APP_ROOT / "supabase" / "seed.sql")
    )
    args = parser.parse_args()
    site = Path(args.site).expanduser()

    posts = json.loads((site / "data" / "posts.json").read_text("utf-8"))["posts"]
    games = load_catalog(site)

    slugs = [p["slug"] for p in posts]
    video_ids = [g["videoId"] for g in games]
    if len(set(slugs)) != len(slugs):
        sys.exit("slugs duplicados em posts.json; abortando")
    if len(set(video_ids)) != len(video_ids):
        sys.exit("videoIds duplicados no catálogo; abortando")
    if not posts or not games:
        sys.exit("fonte vazia; abortando")

    sql = (
        "-- Seed gerado por scripts/seed.py a partir do site Hail Games\n"
        "-- (data/posts.json + js/catalog-data.js). Idempotente: upsert\n"
        "-- por slug (posts) e video_id (catalog_games). Sem tokens.\n"
        f"-- posts: {len(posts)} | catalog_games: {len(games)}\n\n"
        "begin;\n\n"
        + upsert("posts", POST_COLUMNS,
                 [post_values(p, i) for i, p in enumerate(posts)], "slug")
        + "\n"
        + upsert("catalog_games", CATALOG_COLUMNS,
                 [catalog_values(g, i) for i, g in enumerate(games)], "video_id")
        + "\ncommit;\n"
    )
    out = Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(sql, encoding="utf-8")
    print(f"seed.sql gerado: {len(posts)} posts, {len(games)} jogos, "
          f"{len(sql.encode('utf-8'))} bytes -> {out}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
