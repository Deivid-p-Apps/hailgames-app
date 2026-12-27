#!/usr/bin/env python3
"""Gera app/src/main/assets/seed.json a partir dos dados reais do site.

Fontes (somente leitura; o repo do site nao e tocado):
  ~/workspace/hail-games-blog-github/data/posts.json   (11 posts)
  ~/workspace/hail-games-blog-github/js/catalog-data.js (28 jogos)

O catalogo e um literal JS (chaves sem aspas); ele e analisado por um
parser proprio abaixo -- nada do arquivo e executado.
Uso: python3 tools/gerar-seed.py [caminho-do-repo-do-site]
"""
import json
import pathlib
import sys

SITE = pathlib.Path(sys.argv[1] if len(sys.argv) > 1
                    else pathlib.Path.home() / "workspace/hail-games-blog-github")
OUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/seed.json"


class JsLiteral:
    """Parser minimo de literal JS: objetos (chave sem aspas), arrays,
    strings com escapes, numeros, true/false/null. Nao executa nada."""

    def __init__(self, text):
        self.s, self.i = text, 0

    def ws(self):
        while self.i < len(self.s):
            if self.s[self.i] in " \t\r\n":
                self.i += 1
            elif self.s.startswith("//", self.i):
                self.i = self.s.find("\n", self.i)
            elif self.s.startswith("/*", self.i):
                self.i = self.s.find("*/", self.i) + 2
            else:
                return

    def parse(self):
        self.ws()
        ch = self.s[self.i]
        if ch == "{":
            return self.obj()
        if ch == "[":
            return self.arr()
        if ch == '"':
            return self.string()
        for word, val in (("true", True), ("false", False), ("null", None)):
            if self.s.startswith(word, self.i):
                self.i += len(word)
                return val
        j = self.i
        while j < len(self.s) and self.s[j] in "-+0123456789.eE":
            j += 1
        num = self.s[self.i:j]
        self.i = j
        return float(num) if any(c in num for c in ".eE") else int(num)

    def obj(self):
        out, self.i = {}, self.i + 1
        while True:
            self.ws()
            if self.s[self.i] == "}":
                self.i += 1
                return out
            if self.s[self.i] == '"':
                key = self.string()
            else:
                j = self.i
                while self.s[j].isalnum() or self.s[j] in "_$":
                    j += 1
                key, self.i = self.s[self.i:j], j
            self.ws()
            assert self.s[self.i] == ":", f"esperava ':' em {self.i}"
            self.i += 1
            out[key] = self.parse()
            self.ws()
            if self.s[self.i] == ",":
                self.i += 1

    def arr(self):
        out, self.i = [], self.i + 1
        while True:
            self.ws()
            if self.s[self.i] == "]":
                self.i += 1
                return out
            out.append(self.parse())
            self.ws()
            if self.s[self.i] == ",":
                self.i += 1

    def string(self):
        assert self.s[self.i] == '"'
        j = self.i + 1
        while True:
            if self.s[j] == "\\":
                j += 2
            elif self.s[j] == '"':
                raw = self.s[self.i:j + 1]
                self.i = j + 1
                return json.loads(raw)
            else:
                j += 1


def main():
    posts_doc = json.loads((SITE / "data/posts.json").read_text(encoding="utf-8"))
    posts = [p for p in posts_doc["posts"] if p.get("status") == "published"]

    catalog_js = (SITE / "js/catalog-data.js").read_text(encoding="utf-8")
    start = catalog_js.index("[")
    games = JsLiteral(catalog_js[start:]).parse()

    seed = {
        "version": 1,
        "generatedFrom": "hail-games-blog-github data/posts.json + js/catalog-data.js",
        "posts": posts,
        "games": games,
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(seed, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"seed.json: {len(posts)} posts, {len(games)} jogos, {OUT.stat().st_size} bytes")


if __name__ == "__main__":
    main()
