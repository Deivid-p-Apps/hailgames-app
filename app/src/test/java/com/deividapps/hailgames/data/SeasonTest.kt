package com.deividapps.hailgames.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Regra do hemisferio sul + preferencia (automatico/forcada/desligado). */
class SeasonTest {

    private fun season(month: Int, day: Int): Season =
        Seasons.seasonForDate(LocalDate.of(2026, month, day))

    @Test
    fun `fronteiras das quatro estacoes`() {
        // Verao: 21/dez a 19/mar
        assertEquals(Season.SUMMER, season(12, 21))
        assertEquals(Season.SUMMER, season(1, 15))
        assertEquals(Season.SUMMER, season(3, 19))
        // Outono: 20/mar a 20/jun
        assertEquals(Season.AUTUMN, season(3, 20))
        assertEquals(Season.AUTUMN, season(5, 1))
        assertEquals(Season.AUTUMN, season(6, 20))
        // Inverno: 21/jun a 22/set
        assertEquals(Season.WINTER, season(6, 21))
        assertEquals(Season.WINTER, season(8, 1))
        assertEquals(Season.WINTER, season(9, 22))
        // Primavera: 23/set a 20/dez
        assertEquals(Season.SPRING, season(9, 23))
        assertEquals(Season.SPRING, season(11, 1))
        assertEquals(Season.SPRING, season(12, 20))
    }

    @Test
    fun `automatico segue a data, forcada ignora, desligado some`() {
        val christmas = LocalDate.of(2026, 12, 25) // verao no Brasil
        assertEquals(Season.SUMMER, Seasons.resolve(SeasonPreference.AUTO, christmas))
        assertEquals(Season.WINTER, Seasons.resolve(SeasonPreference.WINTER, christmas))
        assertEquals(Season.SPRING, Seasons.resolve(SeasonPreference.SPRING, christmas))
        assertNull(Seasons.resolve(SeasonPreference.OFF, christmas))

        val july = LocalDate.of(2026, 7, 10) // inverno no Brasil
        assertEquals(Season.WINTER, Seasons.resolve(SeasonPreference.AUTO, july))
        assertEquals(Season.SUMMER, Seasons.resolve(SeasonPreference.SUMMER, july))
        assertEquals(Season.AUTUMN, Seasons.resolve(SeasonPreference.AUTUMN, july))
    }
}
