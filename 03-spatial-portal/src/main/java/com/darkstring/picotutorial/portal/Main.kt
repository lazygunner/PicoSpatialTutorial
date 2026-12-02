package com.darkstring.picotutorial.portal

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

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialPortalScreen() }
    }
}

@Composable
private fun SpatialPortalScreen() {
    var clippingEnabled by remember { mutableStateOf(true) }
    var portalAperture by remember { mutableStateOf<Entity?>(null) }
    var portalWorld by remember { mutableStateOf<Entity?>(null) }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("portal-controls") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("S03 · Spatial Portal Window")
                        Text("Inner buildings live inside PortalWorldComponent and are clipped to the portal aperture.")
                        Button(onClick = {
                            clippingEnabled = !clippingEnabled
                            val w = portalWorld ?: return@Button
                            portalAperture?.components?.set(
                                PortalComponent(w, allowClipping = clippingEnabled, allowEntityCrossing = true)
                            )
                        }) {
                            Text(if (clippingEnabled) "Clipping: ON (Click to Toggle)" else "Clipping: OFF (Click to Toggle)")
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            // 1. Isolated inner world (hidden outside the portal frame)
            val world = Entity().apply {
                setName("IsolatedMiniatureWorld")
                components.set(PortalWorldComponent())
            }
            content.addEntity(world)

            val towerMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.82f, 0.65f, 0.45f, 1f))
            }
            val mintMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.65f, 0.95f, 0.82f, 1f))
            }

            // Place miniature geometry strictly behind portal aperture (z < -1.35)
            listOf(
                Vector3(-0.18f, -0.05f, -1.65f) to Vector3(0.12f, 0.34f, 0.12f),
                Vector3(0.02f, 0.04f, -1.80f) to Vector3(0.16f, 0.52f, 0.16f),
                Vector3(0.22f, -0.08f, -1.62f) to Vector3(0.10f, 0.28f, 0.10f),
            ).forEachIndexed { idx, (pos, size) ->
                val tower = ModelEntity(MeshResource.createBox(size), if (idx == 1) mintMat else towerMat).apply {
                    setName("MiniatureTower_$idx")
                    components[TransformComponent::class.java]?.setPosition(pos)
                    components.set(PortalCrossableComponent())
                }
                world.addChild(tower)
            }

            // 2. Portal aperture frame pointing into the isolated world
            val aperture = ModelEntity(
                MeshResource.createBox(Vector3(0.68f, 0.48f, 0.004f)),
                UnlitMaterial.create(BlendingMode.OPAQUE),
            ).apply {
                setName("PortalAperture")
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0f, -1.30f))
                components.set(PortalComponent(world, allowClipping = true, allowEntityCrossing = true))
            }
            content.addEntity(aperture)

            portalWorld = world
            portalAperture = aperture

            attachments.entity("portal-controls")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.46f, -1.25f))
            }
        },
    )
}
