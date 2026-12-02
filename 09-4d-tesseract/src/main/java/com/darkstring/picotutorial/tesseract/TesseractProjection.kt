package com.darkstring.picotutorial.tesseract

import com.pico.spatial.core.math.Vector3
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact Flatnation 4D->3D perspective projection (preserving all 32 edge connections,
 * never a 3D hyperplane slice). All rotated vertices lie on radius 1.0, so pole w = 2.4
 * stays strictly outside and never triggers divide-by-zero blowups.
 */
object TesseractProjection {
    val edges: List<Pair<Int, Int>> = buildList {
        for (vertex in 0 until 16) for (axis in 0 until 4) {
            val other = vertex xor (1 shl axis)
            if (vertex < other) add(vertex to other)
        }
    }

    fun project(index: Int, time: Float, view: Int): Vector3 {
        val p = FloatArray(4) { if (index and (1 shl it) == 0) -0.5f else 0.5f }
        fun rotate(a: Int, b: Int, angle: Float) {
            val x = p[a]; val y = p[b]; val c = cos(angle); val s = sin(angle)
            p[a] = x * c - y * s; p[b] = x * s + y * c
        }
        rotate(0, 3, time * 0.23f + view * 0.6f) // XW plane
        rotate(1, 3, time * 0.13f + 0.35f)       // YW plane
        rotate(2, 3, time * 0.09f + view * 0.4f) // ZW plane
        rotate(0, 2, 0.4f)                       // XZ tilt
        val k = 2.4f / (2.4f - p[3])
        return Vector3(p[0] * k, p[1] * k, p[2] * k)
    }

    fun vertices(time: Float, view: Int): List<Vector3> = (0 until 16).map { project(it, time, view) }
}
