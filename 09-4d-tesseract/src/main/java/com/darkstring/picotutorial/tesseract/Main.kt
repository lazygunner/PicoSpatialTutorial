package com.darkstring.picotutorial.tesseract

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.event.SceneEvents
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { TesseractDemoScreen() }
    }
}

@Composable
private fun TesseractDemoScreen() {
    var threadMode by remember { mutableStateOf(false) }
    var viewIndex by remember { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("tesseract-hud") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("S09 · Live 4D Tesseract (16V / 32E · Edge #0 Gold)")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { threadMode = !threadMode }) {
                                Text(if (threadMode) "Mode: Fine Filament" else "Mode: Soft Ribbon")
                            }
                            Button(onClick = { viewIndex = (viewIndex + 1) % 4 }) {
                                Text("4D View #$viewIndex")
                            }
                            Button(onClick = { paused = !paused }) {
                                Text(if (paused) "Resume" else "Pause")
                            }
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            val bounds = BoundingBox(center = Vector3.ZERO, halfExtent = Vector3(1.5f))
            val mat = UnlitMaterial.create(BlendingMode.ADD).apply {
                setBaseColor(Color4.WHITE)
                setCullingMode(MaterialCullingMode.NONE)
                setDepthTest(true)
                setDepthWrite(false)
            }
            val initialMesh = MeshResource.createWithMeshModel(
                TesseractGeometry.buildMesh(0f, 0, false),
                bounds,
                "TesseractMesh",
            )
            val tesseractEntity = ModelEntity(initialMesh, mat).apply {
                setName("Tesseract4D")
                components[TransformComponent::class.java]?.apply {
                    setPosition(Vector3(0f, 0.05f, -1.65f))
                    setScaleVector(Vector3(0.45f))
                }
            }
            content.addEntity(tesseractEntity)

            var activeMesh = initialMesh
            var elapsed = 0f
            var accum = 0f
            content.subscribe(SceneEvents.Update::class.java) { evt ->
                if (paused || !tesseractEntity.valid) return@subscribe
                val dt = evt.deltaTime.coerceAtMost(0.05f)
                elapsed += dt
                accum += dt
                // Step dynamic procedural mesh updates cleanly at ~30Hz to avoid unbounded GC
                if (accum >= 0.033f) {
                    accum = 0f
                    val nextMesh = MeshResource.createWithMeshModel(
                        TesseractGeometry.buildMesh(elapsed, viewIndex, threadMode),
                        bounds,
                        "TesseractMesh",
                    )
                    tesseractEntity.components[ModelComponent::class.java]?.mesh = nextMesh
                    activeMesh = nextMesh
                }
            }

            attachments.entity("tesseract-hud")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.56f, -1.30f))
            }
        },
    )
}
