package com.darkstring.picotutorial.physics

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.event.CollisionEvents
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.ecs.simulation.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialPhysicsScreen() }
    }
}

/** Fixed-size projectile pool with complete velocity reset contract on free(). */
class BallPool(parent: Entity, capacity: Int = 8) {
    private val mesh = MeshResource.createBox(Vector3(0.09f, 0.09f, 0.09f))
    private val mat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
        setBaseColor(Color4(0.65f, 0.95f, 0.82f, 1f))
    }
    private val items: List<Entity> = List(capacity) { idx ->
        ModelEntity(mesh, mat).apply {
            setName("PooledProjectile_$idx")
            enabled = false
            components.set(
                CollisionComponent(
                    listOf(ShapeResource.createBox(Vector3(0.09f, 0.09f, 0.09f))),
                    PhysicsMaterialResource(restitution = 0.65f),
                    CollisionResponseMode.COLLIDER_FULL,
                )
            )
            components.set(
                RigidBodyComponent(MassProperties(mass = 0.25f), RigidBodyMode.DYNAMIC).apply {
                    isAffectedByGravity = true
                    collisionDetectionMode = CollisionDetectionMode.CONTINUOUS
                }
            )
            components.set(PhysicsVelocityComponent())
            parent.addChild(this)
        }
    }
    private var cursor = 0

    fun launch(origin: Vector3, linearVelocity: Vector3) {
        val idx = cursor % items.size
        cursor++
        free(idx)
        val ball = items[idx]
        ball.components[TransformComponent::class.java]?.setPosition(origin)
        ball.components.set(PhysicsVelocityComponent(linearVelocity, Vector3(1.5f, 2.5f, 0.5f)))
        ball.enabled = true
    }

    fun free(index: Int) {
        val ball = items[index]
        ball.enabled = false
        // Complete reset contract: zero linear & angular velocity so prior spin never leaks!
        ball.components.set(PhysicsVelocityComponent())
    }

    fun resetAll() = items.indices.forEach(::free)
}

@Composable
private fun SpatialPhysicsScreen() {
    var pool by remember { mutableStateOf<BallPool?>(null) }
    var bounces by remember { mutableIntStateOf(0) }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("physics-hud") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("S05 · Spatial Physics & Pool Reset")
                        Text("Floor impacts recorded: $bounces")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = {
                                pool?.launch(Vector3(0f, 0.55f, -1.25f), Vector3(0.15f, 0.35f, -0.20f))
                            }) { Text("Drop / Toss Cube") }
                            Button(onClick = {
                                pool?.resetAll()
                                bounces = 0
                            }) { Text("Reset Pool") }
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            val root = Entity().apply { setName("PhysicsStage") }
            content.addEntity(root)

            // Thick 10cm static floor slab prevents fast objects from tunnelling through
            val floor = ModelEntity(
                MeshResource.createBox(Vector3(2.4f, 0.10f, 2.4f)),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(Color4(0.11f, 0.15f, 0.16f, 1f)) },
            ).apply {
                setName("StaticFloorSlab")
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.35f, -1.35f))
                components.set(
                    CollisionComponent(
                        listOf(ShapeResource.createBox(Vector3(2.4f, 0.10f, 2.4f))),
                        PhysicsMaterialResource(restitution = 0.6f),
                        CollisionResponseMode.COLLIDER_FULL,
                    )
                )
            }
            root.addChild(floor)

            pool = BallPool(root)

            content.subscribe(CollisionEvents.Enter::class.java) { event ->
                if (event.entityA == floor || event.entityB == floor) {
                    bounces += 1
                }
            }

            attachments.entity("physics-hud")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.42f, -1.10f))
            }
        },
    )
}
