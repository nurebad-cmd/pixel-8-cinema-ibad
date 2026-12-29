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
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) loadReport()
        }

    private var report by mutableStateOf("Camera permission is required to inspect device capabilities.")
    private var loading by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFE53935),
                    background = Color(0xFF101010),
                    surface = Color(0xFF1B1B1B)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("PIXEL CINEMA", style = MaterialTheme.typography.headlineMedium)
                        Text("DEVICE DIAGNOSTIC • PHASE 1", color = Color(0xFFE57373))
                        Text(
                            "This first build reads camera capabilities reported by Android. " +
                                "It does not assume that every manual control or recording mode is supported.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { requestOrLoad() },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (loading) "Scanning…" else "Scan Pixel 8 capabilities")
                        }
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                report,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            "Next milestone: validate reported camera IDs, stream sizes, FPS ranges, " +
                                "manual sensor support and encoder formats on the physical Pixel 8.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        requestOrLoad()
    }

    private fun requestOrLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            loadReport()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun loadReport() {
        loading = true
        lifecycleScope.launch {
            report = withContext(Dispatchers.IO) {
                runCatching { CameraCapabilityScanner(this@MainActivity).scan() }
                    .getOrElse { "Scan failed: ${it.javaClass.simpleName}: ${it.message}" }
            }
            loading = false
        }
    }
}
