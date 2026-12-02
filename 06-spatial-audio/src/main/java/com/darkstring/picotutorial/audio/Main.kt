package com.darkstring.picotutorial.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.audio.AudioPlayerController
import com.pico.spatial.core.ecs.event.SceneEvents
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*
import kotlin.math.cos
import kotlin.math.sin

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialAudioScreen() }
    }
}

@Composable
private fun SpatialAudioScreen() {
    val context = LocalContext.current
    var focusState by remember { mutableStateOf("Idle (Focus not requested)") }
    var orbiting by remember { mutableStateOf(true) }
    var emitter by remember { mutableStateOf<Entity?>(null) }
    var player by remember { mutableStateOf<AudioPlayerController?>(null) }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val focusRequest = remember {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        focusState = "Ducked (25% volume — yielding to voice/system)"
                    }
                    AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                        player?.stop()
                        focusState = "Paused (Focus lost to another spatial app)"
                    }
                    AudioManager.AUDIOFOCUS_GAIN -> {
                        focusState = "Active (AudioFocus granted)"
                    }
                }
            }
            .build()
    }

    DisposableEffect(Unit) {
        onDispose {
            player?.stop()
            player?.close()
            audioManager.abandonAudioFocusRequest(focusRequest)
        }
    }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel("audio-hud") {
                PicoTheme {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("S06 · Spatial Audio (HRTF) & Focus Etiquette")
                        Text("Focus: $focusState")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = {
                                val granted = audioManager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
                                focusState = if (granted) "AudioFocus granted (add assets/audio/beacon_mono.wav to play)" else "AudioFocus denied"
                                if (granted) {
                                    runCatching {
                                        val clip = AudioResource.load("BeaconMono", "asset://audio/beacon_mono.wav")
                                        player = emitter?.prepareAudio(clip)?.also { it.play() }
                                    }
                                }
                            }) { Text("Request Focus & Play") }
                            Button(onClick = { orbiting = !orbiting }) {
                                Text(if (orbiting) "Pause Orbit" else "Resume Orbit")
                            }
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            // 3D orbiting sound beacon: always use a MONO audio file with ObjectAudioComponent!
            val beacon = ModelEntity(
                MeshResource.createBox(Vector3(0.12f, 0.12f, 0.12f)),
                UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(Color4(0.82f, 0.65f, 0.45f, 1f)) },
            ).apply {
                setName("OrbitingSoundBeacon")
                components.set(ObjectAudioComponent(volume = 0.85f, reverbVolume = 0.18f, soundRadiusLevel = 0.35f))
            }
            content.addEntity(beacon)
            emitter = beacon

            var angle = 0f
            content.subscribe(SceneEvents.Update::class.java) { evt ->
                if (!orbiting || !beacon.valid) return@subscribe
                angle += evt.deltaTime.coerceAtMost(0.05f) * 0.9f
                beacon.components[TransformComponent::class.java]?.setPosition(
                    Vector3(sin(angle) * 0.9f, 0f, -1.25f + cos(angle) * 0.45f)
                )
            }

            attachments.entity("audio-hud")?.let { p ->
                content.addEntity(p)
                p.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.42f, -1.15f))
            }
        },
    )
}
