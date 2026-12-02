package com.darkstring.picotutorial.planedetection

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.ecs.simulation.CollisionResponseMode
import com.pico.spatial.core.math.*
import com.pico.spatial.sense.base.AnchorUpdate
import com.pico.spatial.sense.base.TrackingState
import com.pico.spatial.sense.plane.PlaneAnchor
import com.pico.spatial.sense.plane.PlaneTrackingManager
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
import kotlinx.coroutines.launch

private const val PLANE_STAGE = "plane-stage"

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { PlaneLauncherScreen() }
    }
    Stage(id = PLANE_STAGE, immersion = Immersion(default = 0)) {
        PicoTheme { PlaneDetectionStageScreen() }
    }
}

@Composable
private fun PlaneLauncherScreen() {
    val nav = LocalSpatialNavigator.current
    val uiScope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("S00 · Plane Detection Minimal Demo")
        Text("Starts PlaneTrackingManager inside a Mixed Stage, locks the first FLOOR anchor, seats a 3D console flush at y=0, and stops scanning.")
        Button(onClick = { uiScope.launch { nav.openStage(PLANE_STAGE, style = StageStyle.Mixed) } }) {
            Text("Enter Mixed Stage & Detect Floor")
        }
    }
}

@Composable
private fun PlaneDetectionStageScreen() {
    val nav = LocalSpatialNavigator.current
    val uiScope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Waiting for PlaneTrackingManager…") }
    var planeCount by remember { mutableIntStateOf(0) }
    var floorLocked by remember { mutableStateOf(false) }

    val consoleRoot = remember { Entity().apply { setName("GroundedConsole"); enabled = false } }
    val floorCollider = remember { Entity().apply { setName("LockedFloorCollider") } }

    DisposableEffect(Unit) {
        val subscription = PlaneTrackingManager.subscribeAnchorUpdate { update ->
            if (floorLocked || PlaneTrackingManager.state != TrackingState.RUNNING) return@subscribeAnchorUpdate
            if (update.event == AnchorUpdate.Event.REMOVED) return@subscribeAnchorUpdate
            val anchor: PlaneAnchor = update.anchor
            planeCount += 1
            val isFloor = anchor.semantics.toString().contains("FLOOR", ignoreCase = true)
            status = "Detected #$planeCount semantics=${anchor.semantics}"
            if (isFloor) {
                floorLocked = true
                val y = anchor.transform.position.y
                consoleRoot.components[TransformComponent::class.java]?.setPosition(Vector3(0f, y, -1.6f))
                consoleRoot.enabled = true
                // Extrapolate solid floor support 10cm thick below detected y so rigid bodies never tunnel
                floorCollider.components[TransformComponent::class.java]?.setPosition(Vector3(0f, y, 0f))
                floorCollider.components.set(
                    CollisionComponent(
                        listOf(ShapeResource.createBox(Vector3(12f, 0.10f, 12f)).offsetByTranslation(Vector3(0f, -0.05f, 0f))),
                        PhysicsMaterialResource(restitution = 0.05f),
                        CollisionResponseMode.COLLIDER_FULL,
                    )
                )
                // One-shot lock strategy: stop continuous scanning once floor is seated
                runCatching { PlaneTrackingManager.stop() }
                status = "FLOOR locked at y=${"%.3f".format(y)}m — scanning stopped."
            }
        }
        runCatching { PlaneTrackingManager.start() }
            .onFailure { status = "PlaneTrackingManager.start failed: ${it.message}" }

        onDispose {
            subscription.cancel()
            runCatching { PlaneTrackingManager.stop() }
        }
    }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("hud") {
                PicoTheme {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("S00 · Plane Detection Diagnostics")
                        Text("State: $status")
                        Text("Updates received: $planeCount | Floor locked: $floorLocked")
                        Button(onClick = { uiScope.launch { nav.closeStage() } }) {
                            Text("Exit Stage")
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            val pedestalMesh = MeshResource.createBox(Vector3(0.60f, 0.80f, 0.40f))
            val pedestalMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.65f, 0.95f, 0.82f, 1f))
            }
            val pedestal = ModelEntity(pedestalMesh, pedestalMat).apply {
                // Seat bottom flush at local y = 0 (box height = 0.80 -> center at +0.40)
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.40f, 0f))
            }
            consoleRoot.addChild(pedestal)
            content.addEntity(consoleRoot)
            content.addEntity(floorCollider)
            attachments.entity("hud")?.let { panel ->
                content.addEntity(panel)
                panel.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 1.35f, -1.35f))
            }
        },
    )
}
