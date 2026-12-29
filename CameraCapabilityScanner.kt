package com.pixelcinema.app

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.MediaCodecList
import android.util.Range
import android.util.Size
import android.hardware.camera2.params.StreamConfigurationMap

class CameraCapabilityScanner(private val context: Context) {
    fun scan(): String {
        val output = StringBuilder()
        output.appendLine("PIXEL CINEMA — CAMERA CAPABILITY REPORT")
        output.appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
        output.appendLine("Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
        output.appendLine("")
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        for (id in manager.cameraIdList) {
            val c = manager.getCameraCharacteristics(id)
            val map = c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            output.appendLine("CAMERA ID: $id")
            output.appendLine("  Facing: ${facing(c.get(CameraCharacteristics.LENS_FACING))}")
            output.appendLine("  Hardware level: ${hardware(c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL))}")
            output.appendLine("  Focal lengths: ${c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.joinToString() ?: "Not reported"} mm")
            output.appendLine("  Apertures: ${c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)?.joinToString() ?: "Not reported"}")
            output.appendLine("  Sensor size: ${c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)?.let { "${it.width} x ${it.height} mm" } ?: "Not reported"}")
            output.appendLine("  ISO range: ${c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE) ?: "Not reported"}")
            output.appendLine("  Exposure time ns: ${c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE) ?: "Not reported"}")
            output.appendLine("  Manual sensor: ${c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR) == true}")
            output.appendLine("  AF modes: ${c.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)?.joinToString() ?: "Not reported"}")
            output.appendLine("  AE modes: ${c.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_MODES)?.joinToString() ?: "Not reported"}")
            output.appendLine("  Stabilization modes: ${c.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES)?.joinToString() ?: "Not reported"}")
            output.appendLine("  PRIVATE preview/output sizes:")
            val sizes: Array<Size> = map?.getOutputSizes(android.graphics.SurfaceTexture::class.java) ?: emptyArray()
            sizes.sortedByDescending { it.width.toLong() * it.height }.forEach { output.appendLine("    ${it.width}x${it.height}") }
            output.appendLine("  High-speed FPS ranges:")
            val ranges: Array<Range<Int>> = map?.highSpeedVideoFpsRanges ?: emptyArray()
            ranges.distinct().forEach { output.appendLine("    $it") }
            output.appendLine("")
        }
        output.appendLine("VIDEO ENCODERS")
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }.forEach { codec ->
            codec.supportedTypes.filter { it.startsWith("video/", true) }.forEach { type ->
                val caps = runCatching { codec.getCapabilitiesForType(type) }.getOrNull()
                output.appendLine("  ${codec.name} — $type")
                caps?.videoCapabilities?.let { vc ->
                    output.appendLine("    Width range: ${vc.supportedWidths}")
                    output.appendLine("    Height range: ${vc.supportedHeights}")
                    output.appendLine("    FPS range: ${vc.supportedFrameRates}")
                }
            }
        }
        output.appendLine("NOTE: Encoder ranges do not guarantee a camera+encoder stream combination.")
        return output.toString()
    }
    private fun facing(value: Int?): String = when (value) {
        CameraCharacteristics.LENS_FACING_BACK -> "Back"
        CameraCharacteristics.LENS_FACING_FRONT -> "Front"
        CameraCharacteristics.LENS_FACING_EXTERNAL -> "External"
        else -> "Unknown"
    }
    private fun hardware(value: Int?): String = when (value) {
        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "Legacy"
        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "Limited"
        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "Full"
        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "Level 3"
        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "External"
        else -> "Unknown"
    }
}
