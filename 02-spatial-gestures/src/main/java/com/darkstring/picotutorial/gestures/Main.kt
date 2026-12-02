package com.darkstring.picotutorial.gestures

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialGestureScreen() }
    }
}

/** Rollback-safe grab transaction with parent-space vector delta conversion. */
class GrabTransaction {
    var root: Entity? = null
    var target: Entity? = null
    private var startPos: Vector3? = null

    fun begin(entity: Entity) {
        if (entity != target || !entity.valid) return
        startPos = entity.components[TransformComponent::class.java]?.position
    }

    fun dragPixels(content: SpatialViewContent, dragDeltaPx: Vector3) {
        val parent = root?.takeIf { it.valid } ?: return
        val cube = target?.takeIf { it.valid } ?: return
        if (startPos == null) return
        // Convert view-local delta into parent entity metric coordinates (never add raw pixels!)
        val origin = content.convertPosition(Vector3.ZERO, ViewCoordinateSpace.Local, parent)
        val moved = content.convertPosition(dragDeltaPx, ViewCoordinateSpace.Local, parent)
        val deltaMeters = moved - origin
        val tr = cube.components[TransformComponent::class.java] ?: return
        val next = tr.position + deltaMeters
        tr.setPosition(Vector3(next.x.coerceIn(-1.2f, 1.2f), next.y.coerceIn(-0.6f, 0.8f), next.z.coerceIn(-2.0f, -0.5f)))
    }

    fun end(cancelled: Boolean) {
        if (cancelled) {
            val saved = startPos
            if (saved != null) target?.takeIf { it.valid }?.components?.get(TransformComponent::class.java)?.setPosition(saved)
        }
        startPos = null
    }
}

@Composable
private fun SpatialGestureScreen() {
    val context = LocalContext.current
    val tx = remember { GrabTransaction() }
    var spatialContent by remember { mutableStateOf<SpatialViewContent?>(null) }
    var status by remember { mutableStateOf("Pinch & drag the glowing mint cube") }

    SpatialView(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(tx, context) {
                try {
                    detectSpatialDragGesture(
                        context,
                        TargetEntity.any { it == tx.target },
                        onDragStart = { _, value ->
                            tx.target?.let { tx.begin(it) }
                            status = "Grabbing via ${value.interactionKind}"
                        },
                        onDragEnd = {
                            tx.end(cancelled = false)
                            status = "Committed new 3D pose"
                        },
                        onDragCancel = {
                            tx.end(cancelled = true)
                            status = "Drag cancelled — rolled back cleanly"
                        },
                    ) { value ->
                        val c = spatialContent ?: return@detectSpatialDragGesture
                        tx.dragPixels(c, Vector3(value.dragAmount.x, value.dragAmount.y, value.dragAmount.z))
                    }
                } finally {
                    tx.end(cancelled = true)
                }
            },
        attachments = {
            AttachmentPanel("status") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("S02 · Spatial Gestures Demo")
                        Text(status)
                    }
                }
            }
        },
        initial = { content, attachments ->
            spatialContent = content
            val root = Entity().apply { setName("GestureRoot") }
            val mesh = MeshResource.createBox(Vector3(0.22f, 0.22f, 0.22f))
            val mat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.65f, 0.95f, 0.82f, 1f))
            }
            val cube = ModelEntity(mesh, mat).apply {
                setName("GrabbableCube")
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0f, -1.1f))
                // Required hit prerequisites: Collision + Interactable (+ optional HoverEffect)
                components.set(CollisionComponent(listOf(ShapeResource.createBox(Vector3(0.24f, 0.24f, 0.24f))), PhysicsMaterialResource()))
                components.set(InteractableComponent())
                components.set(HoverEffectComponent())
            }
            root.addChild(cube)
            content.addEntity(root)
            tx.root = root
            tx.target = cube
            attachments.entity("status")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.42f, -1.1f))
            }
        },
    )
}
