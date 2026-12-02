package com.darkstring.picotutorial.spatialml

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.foundation.dsl.*

fun mainApp(scope: SpatialAppScope) = with(scope) {
    DefaultWindowContainer {
        PicoTheme { SpatialMlPrivacyScreen() }
    }
}

enum class PrivacyMode {
    UNDECIDED,
    SECURE_MR_SELECTED,
    RELAX_MR_SELECTED,
    SECURE_MR_CONFIRMED,
    RELAX_MR_CONFIRMED,
}

/**
 * Explicit data-boundary guard matching DarkString's PICO SpatialML verification notes:
 * - Never constructs any camera pipeline before CONFIRMED state.
 * - Strictly blocks app pixel readback in SecureMR mode.
 * - Gracefully degrades on emulator or missing VQA backend key.
 */
object SpatialMlGuard {
    fun isLikelyEmulator(): Boolean =
        Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
            Build.MODEL.contains("Emulator", ignoreCase = true)

    fun canStartPipeline(mode: PrivacyMode, hasCameraPerm: Boolean): Boolean = when (mode) {
        PrivacyMode.SECURE_MR_CONFIRMED -> true
        PrivacyMode.RELAX_MR_CONFIRMED -> hasCameraPerm
        else -> false
    }

    fun canReadbackForVqa(mode: PrivacyMode, hasBackendVqaKey: Boolean): Boolean =
        mode == PrivacyMode.RELAX_MR_CONFIRMED && hasBackendVqaKey
}

@Composable
private fun SpatialMlPrivacyScreen() {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(PrivacyMode.UNDECIDED) }
    val hasCameraPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val isEmulator = remember { SpatialMlGuard.isLikelyEmulator() }
    val hasBackendVqaKey = false // Never hardcode vendor keys in APK; configure via backend proxy.

    val pipelineAllowed = SpatialMlGuard.canStartPipeline(mode, hasCameraPerm)
    val vqaAllowed = SpatialMlGuard.canReadbackForVqa(mode, hasBackendVqaKey)

    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("S08 · Spatial Visual AI — SecureMR vs RelaxMR Boundary")
        Text("Current State: $mode | Camera Perm: $hasCameraPerm | Emulator: $isEmulator")
        if (isEmulator) {
            Text("Honest Boundary Notice: PICO Emulator opens this selector UI, but official SpatialML NPU inference requires PICO OS 6 hardware.")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { mode = PrivacyMode.SECURE_MR_SELECTED }) {
                Text("1a. Select SecureMR (Zero Readback)")
            }
            Button(onClick = { mode = PrivacyMode.RELAX_MR_SELECTED }) {
                Text("1b. Select RelaxMR (Readback + VQA)")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = mode == PrivacyMode.SECURE_MR_SELECTED || mode == PrivacyMode.RELAX_MR_SELECTED,
                onClick = {
                    mode = if (mode == PrivacyMode.SECURE_MR_SELECTED) {
                        PrivacyMode.SECURE_MR_CONFIRMED
                    } else {
                        PrivacyMode.RELAX_MR_CONFIRMED
                    }
                },
            ) {
                Text("2. Confirm Privacy Mode")
            }

            Button(enabled = vqaAllowed, onClick = { /* Trigger single-frame cropped VQA via backend proxy */ }) {
                Text(if (vqaAllowed) "Ask AI (VQA)" else "Ask AI (Disabled: requires RelaxMR + Backend Key)")
            }
        }

        Text(
            when {
                !pipelineAllowed && mode == PrivacyMode.RELAX_MR_CONFIRMED ->
                    "Blocked: RelaxMR requires runtime CAMERA permission before constructing SrAlgorithmImpl."
                pipelineAllowed && mode == PrivacyMode.SECURE_MR_CONFIRMED ->
                    "SecureMR Confirmed: Pipeline may bind isolated Scene Graph only — dynamicTexture readback strictly forbidden."
                pipelineAllowed && mode == PrivacyMode.RELAX_MR_CONFIRMED ->
                    "RelaxMR Confirmed: Hardware pipeline may read back Texture/Tensor when explicitly requested."
                else ->
                    "Idle: Pipeline is NOT constructed until user explicitly confirms a privacy mode."
            }
        )
    }
}
