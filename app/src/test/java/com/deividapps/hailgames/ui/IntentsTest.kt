package com.deividapps.hailgames.ui

import com.deividapps.hailgames.ui.screens.resolveUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntentsTest {

    @Test
    fun `so https com host sai do app`() {
        assertTrue(isSafeHttpsUrl("https://github.com/lachateauquay/Sonic-Rush-Rescreened/releases"))
        assertTrue(isSafeHttpsUrl("https://www.youtube.com/watch?v=zvUGD0IX828"))
        assertTrue(isSafeHttpsUrl("  https://hailgames.pages.dev  "))
        assertFalse(isSafeHttpsUrl("http://github.com/x"))
        assertFalse(isSafeHttpsUrl("file:///etc/passwd"))
        assertFalse(isSafeHttpsUrl("intent://scan#Intent;scheme=zxing;end"))
        assertFalse(isSafeHttpsUrl("javascript:alert(1)"))
        assertFalse(isSafeHttpsUrl("https://"))
        assertFalse(isSafeHttpsUrl(""))
        assertFalse(isSafeHttpsUrl("nao e url"))
    }

    @Test
    fun `link do artigo normaliza http e resolve relativo`() {
        assertEquals(
            "https://github.com/x/releases",
            resolveUrl("http://github.com/x/releases"),
        )
        assertEquals(
            "https://github.com/x/releases",
            resolveUrl("https://github.com/x/releases"),
        )
        assertEquals(
            "https://hailgames.pages.dev/index.html#catalogo",
            resolveUrl("../index.html#catalogo"),
        )
        assertEquals(
            "https://hailgames.pages.dev/posts/x.html",
            resolveUrl("/posts/x.html"),
        )
    }
}
