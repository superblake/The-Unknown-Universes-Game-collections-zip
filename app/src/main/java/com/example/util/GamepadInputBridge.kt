package com.example.util

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

@Immutable
data class GamepadState(
  val connected: Boolean = false,
  val deviceName: String = "",
  val leftX: Float = 0f,
  val leftY: Float = 0f,
  val rightX: Float = 0f,
  val rightY: Float = 0f,
  val l2Trigger: Float = 0f,
  val r2Trigger: Float = 0f,
  val lastActionButtonCode: Int = 0,
  val actionSeq: Long = 0L,
)

/**
 * Hardware Dual-Stick + Trigger bridge matching classic console/twin-stick shooter ergonomics
 * (PlayStation DualSense, Xbox Controller, Switch Pro, Backbone / MFi).
 */
object GamepadInputBridge {
  private val _state = MutableStateFlow(GamepadState())
  val state: StateFlow<GamepadState> = _state.asStateFlow()

  private const val DEADZONE = 0.14f

  private fun applyDeadzone(v: Float): Float =
    if (abs(v) < DEADZONE) 0f else ((abs(v) - DEADZONE) / (1f - DEADZONE)) * if (v < 0f) -1f else 1f

  fun onGenericMotionEvent(event: MotionEvent): Boolean {
    val src = event.source
    val isPad = (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
      (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    if (!isPad || event.action != MotionEvent.ACTION_MOVE) return false

    val rz = event.getAxisValue(MotionEvent.AXIS_Z)
    val rrz = event.getAxisValue(MotionEvent.AXIS_RZ)
    val rrx = event.getAxisValue(MotionEvent.AXIS_RX)
    val rry = event.getAxisValue(MotionEvent.AXIS_RY)

    val rawRx = if (abs(rz) >= abs(rrx)) rz else rrx
    val rawRy = if (abs(rrz) >= abs(rry)) rrz else rry

    val l2 = maxOf(
      event.getAxisValue(MotionEvent.AXIS_LTRIGGER),
      event.getAxisValue(MotionEvent.AXIS_BRAKE),
    )
    val r2 = maxOf(
      event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
      event.getAxisValue(MotionEvent.AXIS_GAS),
    )

    return applyMotionAxes(
      rawLx = event.getAxisValue(MotionEvent.AXIS_X),
      rawLy = event.getAxisValue(MotionEvent.AXIS_Y),
      rawHatX = event.getAxisValue(MotionEvent.AXIS_HAT_X),
      rawHatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y),
      rawRx = rawRx,
      rawRy = rawRy,
      rawL2 = l2,
      rawR2 = r2,
      deviceName = event.device?.name,
    )
  }

  internal fun applyMotionAxes(
    rawLx: Float,
    rawLy: Float,
    rawHatX: Float = 0f,
    rawHatY: Float = 0f,
    rawRx: Float = 0f,
    rawRy: Float = 0f,
    rawL2: Float = 0f,
    rawR2: Float = 0f,
    deviceName: String? = null,
  ): Boolean {
    val lx = applyDeadzone(rawLx)
    val ly = applyDeadzone(rawLy)
    val hatX = applyDeadzone(rawHatX)
    val hatY = applyDeadzone(rawHatY)

    val effLx = (if (lx != 0f || ly != 0f) lx else hatX).coerceIn(-1f, 1f)
    val effLy = (if (lx != 0f || ly != 0f) ly else hatY).coerceIn(-1f, 1f)
    val rx = applyDeadzone(rawRx).coerceIn(-1f, 1f)
    val ry = applyDeadzone(rawRy).coerceIn(-1f, 1f)
    val l2 = rawL2.coerceIn(0f, 1f)
    val r2 = rawR2.coerceIn(0f, 1f)

    val hasActiveInput = effLx != 0f || effLy != 0f || rx != 0f || ry != 0f || l2 > 0.05f || r2 > 0.05f
    val cur = _state.value
    if (!cur.connected && !hasActiveInput) {
      return false
    }

    _state.value = cur.copy(
      connected = true,
      deviceName = deviceName ?: cur.deviceName.ifBlank { "Controller" },
      leftX = effLx,
      leftY = effLy,
      rightX = rx,
      rightY = ry,
      l2Trigger = l2,
      r2Trigger = r2,
    )
    return hasActiveInput || cur.connected
  }

  fun resetStateForTesting() {
    _state.value = GamepadState()
  }

  fun onKeyEvent(event: KeyEvent): Boolean {
    val src = event.source
    val isPad = (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
      (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    if (!isPad || event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
    val code = event.keyCode
    return when (code) {
      KeyEvent.KEYCODE_BUTTON_A,
      KeyEvent.KEYCODE_BUTTON_B,
      KeyEvent.KEYCODE_BUTTON_X,
      KeyEvent.KEYCODE_BUTTON_Y,
      KeyEvent.KEYCODE_BUTTON_L1,
      KeyEvent.KEYCODE_BUTTON_R1,
      KeyEvent.KEYCODE_BUTTON_L2,
      KeyEvent.KEYCODE_BUTTON_R2,
      KeyEvent.KEYCODE_BUTTON_THUMBR,
      -> {
        _state.value = _state.value.copy(
          connected = true,
          deviceName = event.device?.name ?: _state.value.deviceName.ifBlank { "Controller" },
          lastActionButtonCode = code,
          actionSeq = _state.value.actionSeq + 1L,
        )
        true
      }
      else -> false
    }
  }
}
