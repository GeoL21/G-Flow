package com.metrolist.shared.ui.navigation

import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import com.metrolist.shared.ui.motion.ESPERA_ARMADO_MS
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.motion.trasArmar
import kotlin.test.Test
import kotlin.test.assertEquals

class TrasArmarTest {
    private val base = Motion.pushPop<Float>()
    private val ms = 1_000_000L

    private fun animacion(espera: Boolean, velocidad: Float) =
        TargetBasedAnimation(if (espera) base.trasArmar() else base, Float.VectorConverter, 0f, 1000f, velocidad)

    @Test
    fun staysStillWhileThePageIsBuiltAndThenFollowsTheSameSpring() {
        val con = animacion(true, 0f)
        val sin = animacion(false, 0f)
        for (t in 0..ESPERA_ARMADO_MS) assertEquals(0f, con.getValueFromNanos(t * ms))
        for (t in 0L..400L step 16) {
            assertEquals(sin.getValueFromNanos(t * ms), con.getValueFromNanos((t + ESPERA_ARMADO_MS) * ms), 0.01f)
        }
        assertEquals(sin.durationNanos + ESPERA_ARMADO_MS * ms, con.durationNanos)
        assertEquals(1000f, con.getValueFromNanos(con.durationNanos))
    }

    @Test
    fun anInterruptedMovementDoesNotWait() {
        val con = animacion(true, 800f)
        val sin = animacion(false, 800f)
        for (t in 0L..400L step 16) assertEquals(sin.getValueFromNanos(t * ms), con.getValueFromNanos(t * ms))
    }
}
