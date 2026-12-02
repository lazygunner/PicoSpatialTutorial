package com.darkstring.picotutorial.containers

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.dsl.*
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.pico.spatial.ui.platform.resize.VolumeBasePanelType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val VOLUME_ID = "VolumeShowcase"
private const val STAGE_ID = "FullRoomStage"

/**
 * Shared process-wide store across separate PICO Activities (Window / Volume / Stage).
 * Uses owner election so opening 2 containers never ticks the simulation at 2x speed!
 */
object SharedWorldClock {
    private val _ticks = MutableStateFlow(0)
    val ticks = _ticks.asStateFlow()

    private val _owner = MutableStateFlow<String?>(null)
    val owner = _owner.asStateFlow()

    fun claimOwner(containerId: String): Boolean {
        if (_owner.value == null || _owner.value == containerId) {
            _owner.value = containerId
            return true
        }
        return false
    }

    fun releaseOwner(containerId: String) {
        if (_owner.value == containerId) _owner.value = null
    }

    fun stepIfOwner(containerId: String) {
        if (_owner.value == containerId) _ticks.value += 1
    }
}

fun mainApp(scope: SpatialAppScope) = with(scope) {
    // 1. 2D Planar Window
    DefaultWindowContainer {
        PicoTheme { ContainerControlPanel("HomeWindow") }
    }
    // 2. 3D Volumetric Box
    WindowContainer(
        id = VOLUME_ID,
        form = Form.Volumetric,
        defaultSize = WindowContainerSize(800.dp, 640.dp, 560.dp),
        resizeType = ContainerResizeType.ContentSize,
        volumeAlignment = VolumeAlignment.Tilted,
        defaultVolumeBasePanelType = VolumeBasePanelType.Default,
        enableMaterialBackground = false,
    ) {
        PicoTheme { VolumeBoxScreen() }
    }
    // 3. Full-Room Mixed Stage
    Stage(id = STAGE_ID, immersion = Immersion(default = 0)) {
        PicoTheme { FullRoomStageScreen() }
    }
}

@Composable
private fun ClockOwnerEffect(containerId: String) {
    LaunchedEffect(containerId) {
        try {
            while (true) {
                SharedWorldClock.claimOwner(containerId)
                SharedWorldClock.stepIfOwner(containerId)
                delay(1000L)
            }
        } finally {
            SharedWorldClock.releaseOwner(containerId)
        }
    }
}

@Composable
private fun ContainerControlPanel(containerId: String) {
    ClockOwnerEffect(containerId)
    val nav = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()
    val ticks by SharedWorldClock.ticks.collectAsState()
    val clockOwner by SharedWorldClock.owner.collectAsState()

    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("S01 · Tri-Container & Single 1x Clock")
        Text("Shared World Tick: $ticks | Clock Owner: ${clockOwner ?: "none"}")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { nav.openWindowContainer(VOLUME_ID, tag = "demo-volume") }) {
                Text("Open 3D Volume")
            }
            Button(onClick = { scope.launch { nav.openStage(STAGE_ID, style = StageStyle.Mixed) } }) {
                Text("Enter Full Stage")
            }
        }
    }
}

@Composable
private fun VolumeBoxScreen() {
    ClockOwnerEffect(VOLUME_ID)
    val nav = LocalSpatialNavigator.current
    val ticks by SharedWorldClock.ticks.collectAsState()
    val owner by SharedWorldClock.owner.collectAsState()
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("3D Volumetric Window")
        Text("Observing same StateFlow tick=$ticks (owner=$owner) — never 2x!")
        Button(onClick = { nav.closeWindowContainer() }) { Text("Close Volume") }
    }
}

@Composable
private fun FullRoomStageScreen() {
    ClockOwnerEffect(STAGE_ID)
    val nav = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()
    val ticks by SharedWorldClock.ticks.collectAsState()
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Full-Room Mixed Stage (Immersion = 0)")
        Text("Synced tick=$ticks")
        Button(onClick = { scope.launch { nav.closeStage() } }) { Text("Close Stage") }
    }
}
