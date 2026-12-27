package com.deividapps.hailgames.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatacao pura (testavel sem Android): datas, leitura, views, rotulos. */
object Formatting {
    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")
    private val dateFmt: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy", ptBr)

    /** "2026-12-27" -> "27 de dez. de 2026". Entrada invalida volta como veio. */
    fun formatDate(isoDate: String): String {
        if (isoDate.isBlank()) return ""
        return runCatching { LocalDate.parse(isoDate.take(10)).format(dateFmt) }
            .getOrDefault(isoDate)
    }

    fun readingTime(minutes: Int): String = when {
        minutes <= 0 -> ""
        minutes == 1 -> "1 min de leitura"
        else -> "$minutes min de leitura"
    }

    /** 4877 -> "4,9 mil"; 1234567 -> "1,2 mi". Views sao da extracao do
     *  catalogo (mudam com o tempo); a UI rotula como views do video. */
    fun compactViews(views: Long): String = when {
        views < 1_000 -> views.toString()
        views < 1_000_000 -> trimZero(views / 1_000.0) + " mil"
        else -> trimZero(views / 1_000_000.0) + " mi"
    }

    private fun trimZero(value: Double): String {
        val oneDecimal = String.format(ptBr, "%.1f", value)
        return oneDecimal.removeSuffix(",0")
    }

    /** Rotulo humano da categoria (slug do site -> texto da UI). */
    fun categoryLabel(slug: String): String = when (slug) {
        "port-nativo" -> "Port nativo"
        "classicos" -> "Clássicos"
        "guias" -> "Guias"
        "noticias" -> "Notícias"
        "machlator" -> "Machlator LD"
        "lemon-native" -> "Lemon Native"
        "bachata" -> "Bachata S4"
        "hakux" -> "hakuX"
        "3decker-nx" -> "3decker-NX"
        else -> slug.replace('-', ' ')
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }
    }

    /** Campo do catalogo com informacao de verdade? "Nao informado",
     *  "Nao informado no video" e vazio sao ausencia de dado: a UI
     *  esconde em vez de imprimir "Nao informado - Nao informado". */
    fun isInformed(value: String): Boolean =
        value.isNotBlank() && !value.contains("não informado", ignoreCase = true) &&
            !value.contains("nao informado", ignoreCase = true)

    /**
     * Texto do catalogo em linguagem de USUARIO. Os dados (seed/Supabase)
     * foram escritos como nota de extracao ("Maior hit verificado na
     * extracao...", "A descricao usa a hashtag...", "(na descricao)"):
     * isso e bastidor e nao pode vazar na tela. Esta e uma reescrita de
     * APRESENTACAO deterministica sobre os campos existentes -- remove
     * procedencia, troca "descricao/titulo" por "video" e preserva fato
     * e incerteza ("nao informado" continua nao informado). Nenhum dado
     * novo e inventado; o dado de origem nao muda. Validado contra as
     * 28 descricoes + rotulos do seed (testes em SearchFormattingTest).
     */
    fun userFacingText(raw: String): String {
        if (raw.isBlank()) return raw
        return raw.trim()
            .split(SENTENCE_SPLIT)
            .map { cleanSentence(it) }
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    private val SENTENCE_SPLIT = Regex("""(?<=[.!?])\s+(?=[A-ZÀ-Ú“])""")

    private fun cleanSentence(sentence: String): String {
        var s = sentence
        fun sub(pattern: String, replacement: String) {
            s = s.replace(Regex(pattern, RegexOption.IGNORE_CASE), replacement)
        }
        // Parenteticos de procedencia: (na descricao), (no titulo; ...).
        sub("""\s*\([^)]*(?:descriç[aã]o|t[ií]tulo)[^)]*\)""", "")
        sub("""^(?:Maior hit verificado na extraç[aã]o|Verificado na extraç[aã]o):\s*""", "")
        sub(
            """^A descriç[aã]o usa a hashtag #\w+, mas n[aã]o detalha m[eé]todo nem aparelho\.?$""",
            "Método e aparelho não foram detalhados no vídeo.",
        )
        sub("""^A descriç[aã]o (?:do v[ií]deo )?est[aá] vazia:\s*""", "")
        sub(
            """^A descriç[aã]o traz apenas o link do projeto (.+?) no GitHub —\s*""",
            "Projeto $1 no GitHub; ",
        )
        sub("""^A descriç[aã]o traz apenas [^—]*—\s*""", "")
        sub("""^A descriç[aã]o (cita|menciona) """, "O vídeo $1 ")
        sub("""^(?:A descriç[aã]o|Descriç[aã]o) informa:?\s*""", "")
        sub("""^Descriç[aã]o:\s*""", "")
        sub("""^A descriç[aã]o afirma(?: explicitamente)?:\s*""", "")
        sub("""^(?:O t[ií]tulo|T[ií]tulo) (?:anuncia|informa) """, "")
        sub(
            """;\s*a descriç[aã]o remete ao blog do canal para “([^”]+)”, sem nomear""",
            "; “$1” no blog do canal, sem nomear",
        )
        sub("""a descriç[aã]o menciona apenas""", "há apenas menção a")
        sub(""";\s*(?:a )?descriç[aã]o cita """, "; ")
        sub(""",? conforme (?:o )?t[ií]tulo e (?:a )?descriç[aã]o(?: do v[ií]deo)?""", "")
        sub(""", conforme a descriç[aã]o""", "")
        s = s.replace(Regex("""\bT[ií]tulo e descriç[aã]o (n[aã]o )?informam\b""")) {
            "O vídeo " + (it.groupValues[1]) + "informa"
        }
        s = s.replace(Regex("""\bt[ií]tulo e descriç[aã]o (n[aã]o )?informam\b""")) {
            "o vídeo " + (it.groupValues[1]) + "informa"
        }
        sub("""no t[ií]tulo nem na descriç[aã]o""", "no vídeo")
        sub("""\bRequisitos citados:""", "Requisitos:")
        sub("""\bN[aã]o assumimos\b""", "Não é confirmado")
        sub(""" e avisa que """, ". Aviso: ")
        sub("""\bna descriç[aã]o\b""", "no vídeo")
        sub("""\bda descriç[aã]o\b""", "do vídeo")
        s = s.replace(Regex("""\bA descriç[aã]o\b"""), "O vídeo")
        s = s.replace(Regex("""\ba descriç[aã]o\b"""), "o vídeo")
        sub("""\bdescriç[aã]o\b""", "vídeo")
        sub("""\bextraç[aã]o\b""", "catálogo")
        sub("""\s+([.,;:])""", "$1")
        s = s.replace(Regex("""\s{2,}"""), " ").trim()
        return capitalizeSentence(s)
    }

    /** Maiuscula inicial so em palavra toda minuscula (hakuX fica hakuX). */
    private fun capitalizeSentence(s: String): String {
        if (s.isEmpty()) return s
        if (s[0] == '“' && s.length > 1 && s[1].isLowerCase()) {
            return "“" + s[1].uppercase(ptBr) + s.substring(2)
        }
        val firstWord = s.takeWhile { it.isLetter() }
        return if (firstWord.isNotEmpty() && firstWord.all { it.isLowerCase() }) {
            s.replaceFirstChar { it.uppercase(ptBr) }
        } else {
            s
        }
    }

    /** Rotulo curto do metodo do catalogo (filtro). */
    fun methodLabel(methodKey: String): String = when (methodKey) {
        "port-nativo" -> "Port nativo"
        "machlator" -> "Machlator LD"
        "lemon-native" -> "Lemon Native"
        "bachata" -> "Bachata S4"
        "hakux" -> "hakuX"
        "navegador" -> "Navegador"
        "nao-informado" -> "Não informado"
        else -> categoryLabel(methodKey)
    }
}
