package androidx.compose.ui.util

import kotlin.math.cbrt

fun fastCbrt(n: Float): Float = cbrt(n)

fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}