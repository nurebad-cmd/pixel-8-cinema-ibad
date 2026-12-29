package com.pixelcinema.app

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.Executor

@Composable
fun PixelCameraScreen(lifecycleOwner: LifecycleOwner) {
    val context = LocalContext.current
    val mainExecutor: Executor = remember { ContextCompat.getMainExecutor(context) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(1f) }
    var exposure by remember { mutableIntStateOf(0) }
    var exposureMin by remember { mutableIntStateOf(0) }
    var exposureMax by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Starting camera…") }
    var provider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            runCatching { provider = future.get() }.onFailure { status = "Camera initialization failed: ${it.message}" }
        }, mainExecutor)
        onDispose { provider?.unbindAll() }
    }

    LaunchedEffect(provider, lensFacing) {
        val cameraProvider = provider ?: return@LaunchedEffect
        runCatching {
            cameraProvider.unbindAll()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            val bound = cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            camera = bound
            minZoom = bound.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
            maxZoom = bound.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f
            zoom = bound.cameraInfo.zoomState.value?.zoomRatio ?: 1f
            val range = bound.cameraInfo.exposureState.exposureCompensationRange
            exposureMin = range.lower
            exposureMax = range.upper
            exposure = bound.cameraInfo.exposureState.exposureCompensationIndex
            status = if (lensFacing == CameraSelector.LENS_FACING_BACK) "BACK CAMERA" else "FRONT CAMERA"
        }.onFailure { status = "Unable to open this camera: ${it.message}" }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().weight(1f), update = { it.scaleType = PreviewView.ScaleType.FILL_CENTER })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(status, color = Color(0xFFE57373), style = MaterialTheme.typography.labelLarge)
            Text("LIVE PREVIEW", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
        }
        Column(Modifier.fillMaxWidth().background(Color(0xFF202024), RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ZOOM", color = Color.White)
                Text("${"%.1f".format(zoom)}×", color = Color(0xFFFF7777))
            }
            Slider(value = zoom.coerceIn(minZoom, maxZoom), onValueChange = { zoom = it; camera?.cameraControl?.setZoomRatio(it) }, valueRange = minZoom..maxZoom, enabled = maxZoom > minZoom)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("EXPOSURE COMPENSATION", color = Color.White)
                Text(exposure.toString(), color = Color(0xFFFF7777))
            }
            if (exposureMax > exposureMin) {
                Slider(value = exposure.toFloat(), onValueChange = { exposure = it.toInt(); camera?.cameraControl?.setExposureCompensationIndex(exposure) }, valueRange = exposureMin.toFloat()..exposureMax.toFloat(), steps = (exposureMax - exposureMin - 1).coerceAtLeast(0))
            } else Text("Exposure compensation unavailable", color = Color.LightGray)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            OutlinedButton(onClick = { lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK }) { Text("SWITCH LENS") }
            Button(onClick = { camera?.cameraControl?.setExposureCompensationIndex(0); exposure = 0; camera?.cameraControl?.setZoomRatio(1f); zoom = 1f }) { Text("RESET") }
        }
        Text("Phase 2 preview controls. Manual ISO, shutter, focus and video recording are not enabled yet.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}
