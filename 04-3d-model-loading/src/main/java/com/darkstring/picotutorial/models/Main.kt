package com.darkstring.picotutorial.models

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*
import kotlinx.coroutines.launch

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { ModelGroundingScreen() }
    }
}

/**
 * Normalizes any loaded 3D entity to [targetMeters] max extent and seats its bottom flush at y = [tableTopY].
 */
fun normalizeAndSeatOnTable(parent: Entity, entity: Entity, targetMeters: Float, tableTopY: Float): String {
    val raw = entity.getVisualBounds(parent, enabledOnly = false)
    val maxExtent = maxOf(raw.size.x, raw.size.y, raw.size.z).coerceAtLeast(1e-4f)
    val uniformScale = targetMeters / maxExtent
    val tr = entity.components[TransformComponent::class.java] ?: return "Missing TransformComponent"
    tr.setScaleVector(Vector3(uniformScale))

    val scaled = entity.getVisualBounds(parent, enabledOnly = false)
    val yOffset = tableTopY - scaled.min.y
    tr.setPosition(Vector3(-scaled.center.x, tr.position.y + yOffset, -scaled.center.z))

    val finalBounds = entity.getVisualBounds(parent, enabledOnly = false)
    val gapMm = (finalBounds.min.y - tableTopY) * 1000f
    return "scale=${"%.3f".format(uniformScale)} · seated gap=${"%.2f".format(gapMm)}mm"
}

@Composable
private fun ModelGroundingScreen() {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Showing instant proxy pedestal — drop assets/models/vessel.glb to test GLB swap") }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("model-hud") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("S04 · 3D Model Loading & Zero-Gap Grounding")
                        Text(status)
                    }
                }
            }
        },
        initial = { content, attachments ->
            val desk = Entity().apply {
                setName("ExhibitionDesk")
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.20f, -1.25f))
            }
            content.addEntity(desk)

            // Tabletop slab with top surface at local y = 0.000
            val slab = ModelEntity(
                MeshResource.createBox(Vector3(0.85f, 0.03f, 0.55f)),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(Color4(0.14f, 0.17f, 0.18f, 1f)) },
            ).apply {
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.015f, 0f))
            }
            desk.addChild(slab)

            // Instant lightweight proxy seated cleanly at y = 0 while async GLB loads
            val proxy = ModelEntity(
                MeshResource.createBox(Vector3(0.18f, 0.28f, 0.18f)),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(Color4(0.82f, 0.65f, 0.45f, 1f)) },
            ).apply {
                setName("InstantProxy")
                // Deliberately mis-centered before running normalizeAndSeatOnTable to demonstrate auto-grounding
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.35f, 0f))
            }
            desk.addChild(proxy)
            val proxyReport = normalizeAndSeatOnTable(desk, proxy, targetMeters = 0.28f, tableTopY = 0f)
            status = "Proxy seated ($proxyReport) — trying async GLB…"

            scope.launch {
                val loaded = runCatching { Entity.loadSuspend("asset://models/vessel.glb") }
                    .onFailure { Log.i("S04ModelDemo", "Optional asset://models/vessel.glb not bundled; keeping seated proxy.") }
                    .getOrNull()
                if (loaded != null && desk.valid) {
                    desk.addChild(loaded)
                    val report = normalizeAndSeatOnTable(desk, loaded, targetMeters = 0.28f, tableTopY = 0f)
                    proxy.enabled = false
                    status = "Loaded vessel.glb asynchronously ($report)"
                } else {
                    status = "Proxy active ($proxyReport). Add app/src/main/assets/models/vessel.glb to test GLB swap."
                }
            }

            attachments.entity("model-hud")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.42f, -1.25f))
            }
        },
    )
}
