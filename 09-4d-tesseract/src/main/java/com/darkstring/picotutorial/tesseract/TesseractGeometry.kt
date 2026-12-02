package com.darkstring.picotutorial.tesseract

import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Two perpendicular 3-rail alpha-faded ribbons per edge + golden reference edge #0. */
object TesseractGeometry {
    fun buildMesh(time: Float, view: Int, threadMode: Boolean): MeshModel {
        val projected = TesseractProjection.vertices(time, view)
        val points = ArrayList<Vector3>(32 * 2 * 13 * 3)
        val colors = ArrayList<Color4>(32 * 2 * 13 * 3)
        val indices = ArrayList<Int>(32 * 2 * 12 * 2 * 6)

        TesseractProjection.edges.forEachIndexed { edge, (a, b) ->
            val start = points.size
            val from = projected[a]
            val to = projected[b]
            val dx = to.x - from.x; val dy = to.y - from.y; val dz = to.z - from.z
            val len = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(1e-4f)
            val horiz = sqrt(dx * dx + dy * dy)
            val ux = if (horiz > 1e-4f) -dy / horiz else 1f
            val uy = if (horiz > 1e-4f) dx / horiz else 0f
            val vx = -dz * uy / len; val vy = dz * ux / len; val vz = (dx * uy - dy * ux) / len

            val isGolden = edge == 0
            val r = if (isGolden) 0.94f else 0.40f
            val g = if (isGolden) 0.77f else 0.90f
            val bCol = if (isGolden) 0.47f else 0.86f

            for (strip in 0..1) {
                for (step in 0..12) {
                    val f = step / 12f
                    val px = from.x + dx * f; val py = from.y + dy * f; val pz = from.z + dz * f
                    val pulse = 0.5f + 0.5f * sin(f * 6.283185f - time * 0.9f + edge * 0.7f)
                    val width = if (threadMode) 0.004f else 0.015f + 0.008f * pulse
                    val centerAlpha = if (isGolden) 0.95f else (0.35f + 0.45f * pulse.pow(2))

                    for (rail in -1..1) {
                        val u = rail * width
                        points += Vector3(
                            px + u * (if (strip == 0) ux else vx),
                            py + u * (if (strip == 0) uy else vy),
                            pz + u * (if (strip == 0) 0f else vz),
                        )
                        colors += Color4(r, g, bCol, if (rail == 0) centerAlpha else 0f)
                    }
                    if (step < 12) {
                        for (rail in 0..1) {
                            val i = start + strip * 39 + step * 3 + rail
                            indices += listOf(i, i + 1, i + 3, i + 1, i + 4, i + 3)
                        }
                    }
                }
            }
        }
        return MeshModel(points, indices, colors = colors)
    }
}
