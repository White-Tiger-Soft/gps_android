package com.whitetigersoft.gps_android

import android.app.Activity
import io.flutter.plugin.common.MethodChannel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions

class GpsAndroidPluginTest {
    private val requestCode = 1001

    @Test
    fun onActivityResult_enabled_completesPendingResultWithTrue() {
        val plugin = GpsAndroidPlugin()
        val result = mock(MethodChannel.Result::class.java)
        plugin.pendingResult = result

        val handled = plugin.onActivityResult(requestCode, Activity.RESULT_OK, null)

        assertTrue(handled)
        verify(result).success(true)
        assertNull(plugin.pendingResult)
    }

    @Test
    fun onActivityResult_canceled_completesPendingResultWithFalse() {
        val plugin = GpsAndroidPlugin()
        val result = mock(MethodChannel.Result::class.java)
        plugin.pendingResult = result

        val handled = plugin.onActivityResult(requestCode, Activity.RESULT_CANCELED, null)

        assertTrue(handled)
        verify(result).success(false)
        assertNull(plugin.pendingResult)
    }

    @Test
    fun onActivityResult_unknownRequest_doesNotTouchPendingResult() {
        val plugin = GpsAndroidPlugin()
        val result = mock(MethodChannel.Result::class.java)
        plugin.pendingResult = result

        val handled = plugin.onActivityResult(requestCode + 1, Activity.RESULT_OK, null)

        assertFalse(handled)
        verifyNoMoreInteractions(result)
        assertSame(result, plugin.pendingResult)
    }
}
