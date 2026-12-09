package com.whitetigersoft.gps_android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import io.flutter.plugin.common.PluginRegistry.ActivityResultListener

/**
 * Плагин для показа системного диалога включения геолокации на Android.
 *
 * Метод `enableGPS` не завершает Dart-вызов при показе системного диалога:
 * результат сохраняется в [pendingResult] и завершается в [onActivityResult].
 */
class GpsAndroidPlugin :
    FlutterPlugin,
    MethodCallHandler,
    ActivityAware,
    ActivityResultListener {

    companion object {
        private const val CHANNEL_NAME = "gps_android"
        private const val METHOD_ENABLE_GPS = "enableGPS"
        private const val REQUEST_CHECK_SETTINGS = 1001
    }

    private var channel: MethodChannel? = null
    private var context: Context? = null
    private var activity: Activity? = null
    private var activityBinding: ActivityPluginBinding? = null

    /** Ожидающий результат Dart-вызова. Живёт до завершения системного диалога. */
    internal var pendingResult: Result? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        context = binding.applicationContext
        channel = MethodChannel(binding.binaryMessenger, CHANNEL_NAME).also {
            it.setMethodCallHandler(this)
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel?.setMethodCallHandler(null)
        channel = null
        context = null
        finishWithError(
            "ENGINE_DETACHED",
            "Plugin detached from the Flutter engine.",
            null,
        )
    }

    override fun onMethodCall(call: MethodCall, result: Result) {
        when (call.method) {
            METHOD_ENABLE_GPS -> enableGps(result)
            else -> result.notImplemented()
        }
    }

    private fun enableGps(result: Result) {
        val appContext = context
        if (appContext == null) {
            result.error(
                "NO_CONTEXT",
                "Plugin is not attached to a Flutter engine.",
                null,
            )
            return
        }

        if (pendingResult != null) {
            result.error(
                "ALREADY_RUNNING",
                "Another enableGPS request is already running.",
                null,
            )
            return
        }

        pendingResult = result

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L,
        ).build()
        val settingsRequest = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .build()

        LocationServices.getSettingsClient(appContext)
            .checkLocationSettings(settingsRequest)
            .addOnSuccessListener {
                // Настройки уже удовлетворяют запросу — GPS включён.
                finishWithSuccess(true)
            }
            .addOnFailureListener { exception ->
                if (exception is ResolvableApiException) {
                    startResolution(exception)
                } else {
                    finishWithError(
                        "GPS_UNAVAILABLE",
                        exception.message ?: "Unable to check location settings.",
                        exception,
                    )
                }
            }
    }

    private fun startResolution(exception: ResolvableApiException) {
        val currentActivity = activity
        if (currentActivity == null) {
            finishWithError("NO_ACTIVITY", "Activity is not available.", exception)
            return
        }

        try {
            exception.startResolutionForResult(currentActivity, REQUEST_CHECK_SETTINGS)
            // pendingResult остаётся, завершится в onActivityResult.
        } catch (sendException: IntentSender.SendIntentException) {
            finishWithError(
                "RESOLUTION_FAILED",
                "Unable to open the location settings dialog.",
                sendException,
            )
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ): Boolean {
        if (requestCode != REQUEST_CHECK_SETTINGS) return false

        finishWithSuccess(resultCode == Activity.RESULT_OK)
        return true
    }

    private fun finishWithSuccess(enabled: Boolean) {
        val result = pendingResult ?: return
        pendingResult = null
        result.success(enabled)
    }

    private fun finishWithError(code: String, message: String, cause: Throwable?) {
        val result = pendingResult ?: return
        pendingResult = null
        result.error(code, message, cause?.message)
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
        activityBinding = binding
        binding.addActivityResultListener(this)
    }

    override fun onDetachedFromActivityForConfigChanges() {
        detachActivity()
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activity = binding.activity
        activityBinding = binding
        binding.addActivityResultListener(this)
    }

    override fun onDetachedFromActivity() {
        detachActivity()
        finishWithError("NO_ACTIVITY", "Activity was detached.", null)
    }

    private fun detachActivity() {
        activityBinding?.removeActivityResultListener(this)
        activityBinding = null
        activity = null
    }
}
