package com.darkstring.picotutorial.attachments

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
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialAttachmentsScreen() }
    }
}

private const val SCREEN_WIDTH_M = 0.64f
private const val SCREEN_HEIGHT_M = 0.36f

@Composable
private fun SpatialAttachmentsScreen() {
    val converter = LocalPhysicalLengthConverter.current
    var clicks by remember { mutableIntStateOf(0) }
    val panelWidthDp = 640.dp
    val panelHeightDp = 360.dp

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            // Never nest another SpatialView inside AttachmentPanel!
            AttachmentPanel("terminal-screen") {
                PicoTheme {
                    Column(
                        Modifier.size(panelWidthDp, panelHeightDp).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("S07 · Native Compose Welded Into 3D Chassis")
                        Text("Rim has 4 hollow grab colliders; center stays clear so buttons work.")
                        Button(onClick = { clicks += 1 }) {
                            Text("Native Screen Button Clicks: $clicks")
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            val host = Entity().apply {
                setName("RetroTerminalChassis")
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0f, -1.25f))
            }
            content.addEntity(host)

            // 4 perimeter bezel rim bars (hollow center -> never blocks clicks on native UI!)
            val bezelMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.82f, 0.65f, 0.45f, 1f))
            }
            listOf(
                Vector3(0f, 0.21f, 0f) to Vector3(0.74f, 0.05f, 0.06f),
                Vector3(0f, -0.21f, 0f) to Vector3(0.74f, 0.05f, 0.06f),
                Vector3(-0.35f, 0f, 0f) to Vector3(0.05f, 0.37f, 0.06f),
                Vector3(0.35f, 0f, 0f) to Vector3(0.05f, 0.37f, 0.06f),
            ).forEachIndexed { idx, (pos, size) ->
                val rim = ModelEntity(MeshResource.createBox(size), bezelMat).apply {
                    setName("RimGrip_$idx")
                    components[TransformComponent::class.java]?.setPosition(pos)
                    components.set(CollisionComponent(listOf(ShapeResource.createBox(size)), PhysicsMaterialResource()))
                    components.set(InteractableComponent())
                    components.set(HoverEffectComponent())
                }
                host.addChild(rim)
            }

            // Anti-blank-screen rule on PICO 6.1.9: content.addEntity(panel) BEFORE host.addChild(panel)!
            attachments.entity("terminal-screen")?.let { panel ->
                content.addEntity(panel)
                host.addChild(panel)
                val panelW = converter.dpToLength(panelWidthDp, LengthUnit.Meters).coerceAtLeast(0.01f)
                val panelH = converter.dpToLength(panelHeightDp, LengthUnit.Meters).coerceAtLeast(0.01f)
                val uniformFit = minOf(SCREEN_WIDTH_M / panelW, SCREEN_HEIGHT_M / panelH)
                panel.components[TransformComponent::class.java]?.apply {
                    setPosition(Vector3(0f, 0f, 0.032f))
                    setScaleVector(Vector3(uniformFit))
                }
            }
        },
    )
}
