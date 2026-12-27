package com.deividapps.hailgames.ui

import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.VectorDrawable
import com.deividapps.hailgames.R
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Regressao do crash ao abrir no Edge do dono (27/12/2026):
 * painterResource(R.mipmap.ic_launcher) -- no aparelho o ic_launcher
 * resolve para o XML adaptativo (mipmap-anydpi-v26) e painterResource
 * lanca IllegalArgumentException ("Only VectorDrawables and
 * rasterized asset types are supported"). O screenshot test renderiza
 * a top bar, mas o Robolectric nao reproduziu o throw; esta assercao
 * de TIPO reproduz: todo drawable do app precisa ser bitmap ou vetor,
 * que sao os unicos tipos que painterResource aceita.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DrawableResourceTest {

    @Test
    fun avatarDaTopBarEhBitmapRasterizado() {
        val context = RuntimeEnvironment.getApplication()
        val drawable = context.getDrawable(R.drawable.hg_avatar)
        assertTrue(
            "hg_avatar precisa ser BitmapDrawable (painterResource), " +
                "veio ${drawable?.javaClass?.name}",
            drawable is BitmapDrawable,
        )
    }

    @Test
    fun nenhumDrawableDoAppEhAdaptativoOuLayer() {
        val context = RuntimeEnvironment.getApplication()
        val offenders = R.drawable::class.java.fields.mapNotNull { field ->
            val id = field.getInt(null)
            val drawable = context.getDrawable(id)
            if (drawable is BitmapDrawable || drawable is VectorDrawable) {
                null
            } else {
                "${field.name} -> ${drawable?.javaClass?.name}"
            }
        }
        assertTrue(
            "Drawable incompativel com painterResource: $offenders",
            offenders.isEmpty(),
        )
    }
}
