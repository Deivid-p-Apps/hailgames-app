package com.deividapps.hailgames.data

import java.time.LocalDate
import java.time.MonthDay

/** Estacoes do ano (hemisferio sul, Brasil). */
enum class Season(val label: String) {
    SUMMER("Verão"),
    AUTUMN("Outono"),
    WINTER("Inverno"),
    SPRING("Primavera"),
}

/** Preferencia do usuario: automatico pela data, forcada, ou desligado. */
enum class SeasonPreference(val label: String) {
    AUTO("Automático"),
    SUMMER("Verão"),
    AUTUMN("Outono"),
    WINTER("Inverno"),
    SPRING("Primavera"),
    OFF("Desativado"),
}

/**
 * Regra de estacao no hemisferio sul (datas aproximadas dos solsticios/
 * equinocios, como pedido):
 *  - Verao:     21/dez a 19/mar
 *  - Outono:    20/mar a 20/jun
 *  - Inverno:   21/jun a 22/set
 *  - Primavera: 23/set a 20/dez
 */
object Seasons {
    private val summerStart = MonthDay.of(12, 21)
    private val autumnStart = MonthDay.of(3, 20)
    private val winterStart = MonthDay.of(6, 21)
    private val springStart = MonthDay.of(9, 23)

    fun seasonForDate(date: LocalDate): Season {
        val day = MonthDay.from(date)
        return when {
            day >= summerStart || day < autumnStart -> Season.SUMMER
            day < winterStart -> Season.AUTUMN
            day < springStart -> Season.WINTER
            else -> Season.SPRING
        }
    }

    /** Estacao efetiva a desenhar; null = camada desligada. */
    fun resolve(preference: SeasonPreference, date: LocalDate): Season? =
        when (preference) {
            SeasonPreference.AUTO -> seasonForDate(date)
            SeasonPreference.OFF -> null
            SeasonPreference.SUMMER -> Season.SUMMER
            SeasonPreference.AUTUMN -> Season.AUTUMN
            SeasonPreference.WINTER -> Season.WINTER
            SeasonPreference.SPRING -> Season.SPRING
        }
}
