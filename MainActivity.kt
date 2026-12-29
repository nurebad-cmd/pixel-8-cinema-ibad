package com.pixelcinema.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var hasCameraPermission by mutableStateOf(false)
    private var report by mutableStateOf("Tap Scan to read camera capabilities.")
    private var scanning by mutableStateOf(false)
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) report = "Camera permission was denied."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFE53935), background = Color(0xFF0B0B0D), surface = Color(0xFF202024))) {
                var page by remember { mutableStateOf("CAMERA") }
                Column(Modifier.fillMaxSize().background(Color(0xFF0B0B0D))) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PIXEL CINEMA", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text("PHASE 2", color = Color(0xFFE57373), style = MaterialTheme.typography.labelLarge)
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                        listOf("CAMERA", "DIAGNOSTIC").forEach { item ->
                            TextButton(onClick = { page = item }) {
                                Text(item, color = if (page == item) Color(0xFFFF5555) else Color.LightGray)
                            }
                        }
                    }
                    if (!hasCameraPermission) {
                        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                            Text("Camera permission is required.", color = Color.White)
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Grant camera permission") }
                        }
                    } else if (page == "CAMERA") {
                        PixelCameraScreen(this@MainActivity)
                    } else {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("DEVICE DIAGNOSTIC", color = Color(0xFFE57373))
                            Button(onClick = {
                                scanning = true
                                lifecycleScope.launch {
                                    report = withContext(Dispatchers.IO) {
                                        runCatching { CameraCapabilityScanner(this@MainActivity).scan() }.getOrElse { "Scan failed: ${it.javaClass.simpleName}: ${it.message}" }
                                    }
                                    scanning = false
                                }
                            }, enabled = !scanning) { Text(if (scanning) "Scanning…" else "Scan Pixel 8 capabilities") }
                            Card(Modifier.fillMaxWidth()) {
                                Text(report, Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
}
