package com.volmapper.app.utils

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.core.content.ContextCompat

class FlashlightManager(context: Context) {

    private val cameraManager =
        ContextCompat.getSystemService(context, CameraManager::class.java)

    private var torchCameraId: String? = findTorchCamera()
    private var isOn = false

    val isAvailable: Boolean get() = torchCameraId != null

    val isFlashlightOn: Boolean get() = isOn

    fun toggle() {
        if (isOn) turnOff() else turnOn()
    }

    fun turnOn() = setTorch(true)

    fun turnOff() = setTorch(false)

    private fun setTorch(on: Boolean) {
        val id = torchCameraId ?: run {
            Logger.w(TAG, "No camera with flash available")
            return
        }
        try {
            cameraManager?.setTorchMode(id, on)
            isOn = on
        } catch (e: CameraAccessException) {
            Logger.e(TAG, "setTorchMode failed", e)
        }
    }

    private fun findTorchCamera(): String? {
        return try {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: CameraAccessException) {
            Logger.e(TAG, "findTorchCamera failed", e)
            null
        }
    }

    private companion object {
        const val TAG = "FlashlightManager"
    }
}
