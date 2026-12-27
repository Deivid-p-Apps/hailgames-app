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
