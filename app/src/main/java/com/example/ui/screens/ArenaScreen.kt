package com.example.ui.screens

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import com.example.ui.components.MenuLazyColumn
import com.example.ui.components.ScrollbarColumnContainer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettings
import com.example.data.local.ArenaRenderMode
import com.example.data.local.CameraPerspective
import com.example.data.local.CollectionResolutionMode
import com.example.data.local.ColorBlindMode
import com.example.data.local.GraphicsQuality
import com.example.data.local.LocalGameStrings
import com.example.data.local.MultiCameraPreset
import com.example.data.local.ParticleDensity
import com.example.data.local.resolveArenaPalette
import com.example.data.model.ArmoryItem
import com.example.data.model.MatchProgressionReport
import com.example.data.model.OperatorProfile
import com.example.data.model.OperatorProgressionState
import com.example.data.model.ProgressionCatalog
import com.example.data.model.RigAsset
import com.example.data.model.UniverseCatalog
import com.example.ui.rig.RigEvaluator
import com.example.ui.rig.drawArenaHostile
import com.example.ui.rig.drawRigCharacter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import com.example.data.model.ChatChannel
import com.example.data.model.SocialCatalog
import com.example.data.model.DogCompanionCatalog
import com.example.data.model.EquipmentSlotType
import com.example.data.model.HealingCatCatalog
import com.example.data.model.MultiverseSystemsCatalog
import com.example.data.model.StuffedAnimalCatalog
import com.example.ui.components.AbilityGlyphIcon
import com.example.ui.components.WeaponGlyphIcon
import com.example.ui.components.DogCompanionVectorPortrait
import com.example.ui.components.ElementalPrismGlyphIcon
import com.example.ui.components.EquipmentGlyphIcon
import com.example.ui.components.HealingCatVectorPortrait
import com.example.ui.components.PackAPunchGlyphIcon
import com.example.ui.components.PerkGlyphIcon
import com.example.ui.components.StuffedAnimalVectorIcon
import com.example.ui.theme.AppIcons
import com.example.util.GamepadInputBridge
import com.example.util.VoiceActingAudioManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

import com.example.data.model.MultiverseArsenalCatalog

@Composable
fun ArenaScreen(
  profile: OperatorProfile,
  armory: List<ArmoryItem>,
  rigs: List<RigAsset>,
  settings: AppSettings = AppSettings(),
  progression: OperatorProgressionState = OperatorProgressionState(),
  isPausedForSettings: Boolean = false,
  onOpenSettings: () -> Unit = {},
  onRecordProgression: (MatchProgressionReport) -> Unit = {},
  onSendChatMessage: (ChatChannel, String, String?, Boolean) -> Unit = { _, _, _, _ -> },
  onSelectArea: ((String) -> Unit)? = null,
  onSelectMode: ((String) -> Unit)? = null,
  onUpdateCollectionCustomMode: (((com.example.data.model.CollectionCustomModeConfig) -> com.example.data.model.CollectionCustomModeConfig) -> Unit)? = null,
  onDeployCollectionCustomMode: (() -> Unit)? = null,
  onUpdateSettings: (((AppSettings) -> AppSettings) -> Unit)? = null,
  externalSimProvider: ((String, () -> ArenaSimState) -> ArenaSimState)? = null,
  onSaveMatchAndExit: (score: Long, wave: Long, eliminations: Long, extracted: Boolean, durationSec: Long) -> Unit,
) {
  val world = remember(profile.activeUniverseId) { UniverseCatalog.worldById(profile.activeUniverseId) }
  val mode = remember(profile.activeMode) { UniverseCatalog.modeById(profile.activeMode) }
  val console = remember(profile.consolePreset) { UniverseCatalog.consoleById(profile.consolePreset) }
  val activeRig = remember(rigs, profile.activeRigId) {
    rigs.firstOrNull { it.id == profile.activeRigId } ?: rigs.firstOrNull()
  }
  val activeOutfit = remember(progression.equippedOutfitId) { progression.activeOutfitSpec() }
  val activeAreaSpec = remember(progression.activeAreaId, progression.customGameMaps) { progression.activeAreaSpec() }
  val activeAreaState = remember(progression.activeAreaId, progression.areaStates) { progression.areaState() }

  val loadout = remember(armory, activeAreaSpec.accentHex, progression, profile.totalEssence, mode.id) {
    ArenaLoadoutStats.fromArmory(
      armory = armory,
      fallbackAccent = Color(activeAreaSpec.accentHex),
      progression = progression,
      blueEssence = profile.totalEssence,
      activeModeId = mode.id,
    )
  }
  val hasConsumable = remember(armory) { armory.any { it.equipped && it.category == "consumable" } }

  val cm = progression.collectionCustomMode
  val customKeySuffix = if (cm.isActiveForArea(progression.activeAreaId, progression.customGameMaps)) {
    "cm_${cm.scope.id}_${cm.safeCollectionGuard}_${cm.negativeImpactPercent}_${cm.enemyArmorFlood}_${cm.collectionAmbushSurge}"
  } else {
    "cm_off"
  }
  val collectionConsoleKey = progression.preferredConsoleForWorld(world.id, profile.consolePreset)
  val collectionFileKey = progression.importedGameFiles[world.id]?.checksumHex ?: "gcol_builtin"
  val simSessionKey = "${world.id}|${mode.id}|${progression.activeAreaId}|${progression.joinedMatch?.id ?: ""}|$customKeySuffix|$collectionConsoleKey|$collectionFileKey"
  val sim = remember(simSessionKey) {
    val factory = {
      ArenaSimState(
        world = world,
        modeId = mode.id,
        loadout = loadout,
        hasConsumableEquipped = hasConsumable,
        initialSettings = settings,
        progression = progression,
        armoryItems = armory,
        initialBlueEssence = profile.totalEssence,
        consolePresetId = profile.consolePreset,
      )
    }
    externalSimProvider?.invoke(simSessionKey, factory) ?: factory()
  }

  LaunchedEffect(loadout, mode.id) {
    val curWeaponId = sim.equippedWeaponIds.getOrElse(sim.activeWeaponIndex) { loadout.weaponSpec.id }
    sim.loadout = if (curWeaponId == loadout.weaponSpec.id) {
      loadout
    } else {
      ArenaLoadoutStats.fromArmory(armory, Color(activeAreaSpec.accentHex), progression, profile.totalEssence, curWeaponId, activeModeId = mode.id)
    }
    sim.hudActiveWeaponName = sim.loadout.weaponSpec.name
  }

  LaunchedEffect(sim, sim.hudRunEnded) {
    if (sim.hudRunEnded && sim.markProgressionReported()) {
      onRecordProgression(sim.buildProgressionReport())
    }
  }

  DisposableEffect(sim) {
    onDispose {
      if ((sim.hudElims > 0 || sim.hudScore > 0 || sim.buildingsExploredCount > 0 || sim.elapsedTicks > 180L) &&
        sim.markProgressionReported()
      ) {
        onRecordProgression(sim.buildProgressionReport())
      }
    }
  }

  LaunchedEffect(settings) {
    sim.liveSettings = settings
  }
  LaunchedEffect(settings.autoFireEnabled) {
    sim.hudAutoFire = settings.autoFireEnabled
  }
  LaunchedEffect(settings.cameraPerspective) {
    if (sim.hudCameraPerspective != settings.cameraPerspective) {
      sim.setCameraPerspective(settings.cameraPerspective)
    }
  }
  LaunchedEffect(settings.multiCamPreset) {
    if (sim.hudMultiCamPreset != settings.multiCamPreset) {
      sim.selectMultiCameraPreset(settings.multiCamPreset)
    }
  }
  LaunchedEffect(settings.multiCamPipEnabled) {
    sim.hudMultiCamPipEnabled = settings.multiCamPipEnabled || sim.hudMultiCamPreset == MultiCameraPreset.PIP_DUAL
  }
  LaunchedEffect(settings.cameraLockToAim) {
    sim.hudCameraLockToAim = settings.cameraLockToAim
  }

  val palette = remember(activeAreaSpec.accentHex, activeAreaSpec.secondaryHex, settings.colorBlindMode, settings.highContrastMode, settings.themeMode) {
    resolveArenaPalette(Color(activeAreaSpec.accentHex), Color(activeAreaSpec.secondaryHex), settings)
  }

  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val triggerHaptic: () -> Unit = {
    if (settings.hapticFeedbackEnabled) {
      runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }
  }

  LaunchedEffect(sim.lastVoiceCueTrigger) {
    val trig = sim.lastVoiceCueTrigger ?: return@LaunchedEffect
    val parts = trig.second.split("|")
    val primary = parts.getOrNull(0).orEmpty()
    val fallback = parts.getOrNull(1)?.takeIf { it.isNotBlank() }
    if (primary.isNotBlank()) {
      VoiceActingAudioManager.playVoiceCue(
        context = context,
        bindings = progression.voiceActingBindings,
        primarySlotId = primary,
        fallbackSlotId = fallback,
      )
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      VoiceActingAudioManager.stopCurrent()
    }
  }

  val backdropCache = remember { ArenaBackdropCache() }
  val capePathScratch = remember { Path() }
  val torsoPathScratch = remember { Path() }
  val radarPolyPath = remember { Path() }
  val focusRequester = remember { FocusRequester() }
  val heldKeys = remember { mutableSetOf<Int>() }
  var thumbNormX by remember { mutableFloatStateOf(0f) }
  var thumbNormY by remember { mutableFloatStateOf(0f) }
  var hudFps by remember { mutableIntStateOf(60) }
  var showTacticalLiveChatDialog by remember { mutableStateOf(false) }
  var showMapSwitcherDialog by remember { mutableStateOf(false) }
  var showCustomModeDialog by remember { mutableStateOf(false) }
  var showQuickControllerDialog by remember { mutableStateOf(false) }
  var showFieldUpgradesDialog by remember { mutableStateOf(false) }
  var showScoreboardDialog by remember { mutableStateOf(false) }
  var showSemiMap by remember { mutableStateOf(false) }
  var semiMapZoomed by remember { mutableStateOf(false) }
  var semiMapWaypoint by remember { mutableStateOf<Offset?>(null) }
  var touchStickActive by remember { mutableStateOf(false) }
  var touchAimStickActive by remember { mutableStateOf(false) }
  var gamepadLeftActive by remember { mutableStateOf(false) }
  var gamepadRightActive by remember { mutableStateOf(false) }
  val gamepad by GamepadInputBridge.state.collectAsStateWithLifecycle()

  BackHandler(enabled = showSemiMap) { showSemiMap = false }

  fun executeControllerAction(actionId: String) {
    when (actionId) {
      "fire" -> sim.fireVolley(forceManual = true)
      "jump" -> sim.triggerJump()
      "fly" -> sim.toggleFly()
      "fly_up" -> sim.ascendFlight()
      "fly_down" -> sim.descendFlight()
      "land" -> sim.landFromFlight()
      "glide" -> sim.toggleGlide()
      "spirit_form" -> sim.triggerSpiritForm()
      "spirit_strike" -> sim.triggerSpiritStrike()
      "spirit_phase" -> sim.triggerSpiritPhaseDash()
      "melee" -> sim.triggerMeleeStrike()
      "power" -> sim.triggerPower()
      "magic" -> sim.triggerMagicSpell()
      "spirit_heal" -> sim.triggerSpiritThoughtHeal()
      "aegis_ward" -> sim.triggerAegisBarrier()
      "dash" -> sim.triggerDash()
      "interact" -> sim.interactNearestWorldObject()
      "surge" -> sim.triggerConsumable()
      "lethal" -> sim.triggerLethal()
      "tactical" -> sim.triggerTactical()
      "wonder" -> sim.activateEquippedWonderSlot()
      "traps" -> sim.triggerAllTraps()
      "swap_wpn" -> sim.cycleActiveWeapon()
      "pack" -> sim.upgradePackAPunch()
      "base_raid" -> sim.triggerBaseDefenseRaid()
      "spell_cycle" -> sim.cycleMagicSpell()
      else -> sim.fireVolley(forceManual = true)
    }
  }

  fun syncKeyboardAxes() {
    var dx = 0f
    var dy = 0f
    if (heldKeys.contains(KeyEvent.KEYCODE_A) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_LEFT)) dx -= 1f
    if (heldKeys.contains(KeyEvent.KEYCODE_D) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_RIGHT)) dx += 1f
    if (heldKeys.contains(KeyEvent.KEYCODE_W) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_UP)) dy -= 1f
    if (heldKeys.contains(KeyEvent.KEYCODE_S) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_DOWN)) dy += 1f
    val magSq = dx * dx + dy * dy
    if (magSq > 1f) {
      val mag = sqrt(magSq)
      dx /= mag
      dy /= mag
    }
    sim.joyDx = dx
    sim.joyDy = dy
    thumbNormX = dx
    thumbNormY = dy
  }

  LaunchedEffect(gamepad.connected, gamepad.leftX, gamepad.leftY, isPausedForSettings, sim.hudRunEnded) {
    if (!gamepad.connected || isPausedForSettings || sim.hudRunEnded) return@LaunchedEffect
    var lx = gamepad.leftX
    var ly = gamepad.leftY
    val lMagSq = lx * lx + ly * ly
    if (lMagSq > 0.001f) {
      if (lMagSq > 1f) {
        val lMag = sqrt(lMagSq)
        lx /= lMag
        ly /= lMag
      }
      gamepadLeftActive = true
      sim.joyDx = lx
      sim.joyDy = ly
      thumbNormX = lx
      thumbNormY = ly
    } else if (gamepadLeftActive) {
      gamepadLeftActive = false
      if (!touchStickActive) {
        syncKeyboardAxes()
      }
    }
  }

  LaunchedEffect(gamepad.connected, gamepad.rightX, gamepad.rightY, isPausedForSettings, sim.hudRunEnded) {
    if (!gamepad.connected || isPausedForSettings || sim.hudRunEnded) return@LaunchedEffect
    val rx = gamepad.rightX
    val ry = gamepad.rightY
    val rMagSq = rx * rx + ry * ry
    if (rMagSq > 0.04f) {
      gamepadRightActive = true
      if (sim.hudCameraPerspective != CameraPerspective.TOP_DOWN) {
        sim.rightLookX = rx
        sim.rightLookY = ry
      } else {
        sim.rightLookX = 0f
        sim.rightLookY = 0f
        val len = sqrt(rMagSq).coerceAtLeast(0.01f)
        sim.aimX = rx / len
        sim.aimY = ry / len
        sim.fireVolley()
      }
    } else if (gamepadRightActive) {
      gamepadRightActive = false
      if (!touchAimStickActive) {
        sim.rightLookX = 0f
        sim.rightLookY = 0f
      }
    }
  }

  LaunchedEffect(gamepad.connected, gamepad.r2Trigger, isPausedForSettings, sim.hudRunEnded) {
    if (!gamepad.connected || isPausedForSettings || sim.hudRunEnded) return@LaunchedEffect
    if (gamepad.r2Trigger > 0.35f) {
      executeControllerAction(settings.controllerActionR2)
    }
  }

  LaunchedEffect(gamepad.connected, gamepad.l2Trigger, isPausedForSettings, sim.hudRunEnded) {
    if (!gamepad.connected || isPausedForSettings || sim.hudRunEnded) return@LaunchedEffect
    if (gamepad.l2Trigger > 0.40f) {
      executeControllerAction(settings.controllerActionL2)
    }
  }

  LaunchedEffect(gamepad.actionSeq) {
    if (gamepad.actionSeq <= 0L || isPausedForSettings || sim.hudRunEnded) return@LaunchedEffect
    when (gamepad.lastActionButtonCode) {
      KeyEvent.KEYCODE_BUTTON_A -> executeControllerAction(settings.controllerActionA)
      KeyEvent.KEYCODE_BUTTON_X -> executeControllerAction(settings.controllerActionX)
      KeyEvent.KEYCODE_BUTTON_Y -> executeControllerAction(settings.controllerActionY)
      KeyEvent.KEYCODE_BUTTON_B -> executeControllerAction(settings.controllerActionB)
      KeyEvent.KEYCODE_BUTTON_L1 -> executeControllerAction(settings.controllerActionL1)
      KeyEvent.KEYCODE_BUTTON_R1 -> executeControllerAction(settings.controllerActionR1)
      KeyEvent.KEYCODE_BUTTON_THUMBR -> sim.triggerMeleeStrike()
    }
  }

  val anyOverlayOpen = isPausedForSettings ||
    showMapSwitcherDialog ||
    showFieldUpgradesDialog ||
    sim.hudShowXpSelectionMenu ||
    showScoreboardDialog ||
    showCustomModeDialog ||
    showQuickControllerDialog ||
    showTacticalLiveChatDialog ||
    sim.hudOpenComputerTerminal

  LaunchedEffect(anyOverlayOpen) {
    if (anyOverlayOpen) {
      sim.joyDx = 0f
      sim.joyDy = 0f
      sim.rightLookX = 0f
      sim.rightLookY = 0f
      sim.setTouchAim(0f, 0f, active = false)
      thumbNormX = 0f
      thumbNormY = 0f
      heldKeys.clear()
    } else {
      withFrameNanos { }
      runCatching { focusRequester.requestFocus() }
    }
  }

  LaunchedEffect(sim, isPausedForSettings, showMapSwitcherDialog, settings.targetFpsCap, settings.showFpsCounter) {
    withFrameNanos { }
    runCatching { focusRequester.requestFocus() }
    if (isPausedForSettings || showMapSwitcherDialog) return@LaunchedEffect

    var lastNanos = withFrameNanos { it }
    var accumNanos = 0L
    var fpsAccumNanos = 0L
    var fpsFrames = 0
    val minStepNanos = when {
      settings.targetFpsCap <= 30 -> 30_000_000L
      settings.targetFpsCap >= 120 -> 4_000_000L
      else -> 14_000_000L
    }

    while (!sim.hudRunEnded && !isPausedForSettings) {
      val frameNanos = withFrameNanos { it }
      val rawDeltaNanos = (frameNanos - lastNanos).coerceIn(1_000_000L, 100_000_000L)
      lastNanos = frameNanos
      accumNanos += rawDeltaNanos
      if (settings.showFpsCounter) {
        fpsAccumNanos += rawDeltaNanos
      }

      if (accumNanos >= minStepNanos) {
        val dtSec = (accumNanos / 1_000_000_000f).coerceIn(0.001f, 0.06f)
        accumNanos = 0L
        try {
          sim.stepFrame(dtSec)
        } catch (e: Throwable) {
          android.util.Log.e("ArenaScreen", "Suppressed simulation step error", e)
        }
        if (settings.showFpsCounter) {
          fpsFrames++
          if (fpsAccumNanos >= 500_000_000L) {
            hudFps = ((fpsFrames * 1_000_000_000.0) / fpsAccumNanos.coerceAtLeast(1L)).roundToInt()
            fpsAccumNanos = 0L
            fpsFrames = 0
          }
        }
      }
    }
  }

  val outerMargin = settings.screenMarginDp.dp
  val hudSurfaceBg = if (settings.effectiveHighContrast) {
    Color.Black.copy(alpha = settings.hudOpacity.coerceAtLeast(0.92f))
  } else {
    Color(0xFF0A101E).copy(alpha = settings.hudOpacity)
  }

  var localRenderModeOverride by remember { mutableStateOf<ArenaRenderMode?>(null) }
  val currentRenderMode = localRenderModeOverride ?: settings.arenaRenderMode
  activeArenaRenderMode = currentRenderMode
  activeCameraPerspective = sim.hudCameraPerspective
  activeCameraPreset = sim.hudMultiCamPreset
  activeCameraYawRad = sim.cameraYawRad
  activeCameraPitchBias = sim.cameraPitchBias
  activeCameraZoomMult = sim.hudCameraZoomMult

  val resMode = settings.collectionResolutionMode
  activeArenaZoomScale = resMode.arenaZoomScale
  activeArenaResolutionScale = when (resMode) {
    CollectionResolutionMode.SD_480P -> 0.86f
    CollectionResolutionMode.QHD_540P -> 0.90f
    CollectionResolutionMode.HD_720 -> 0.94f
    CollectionResolutionMode.WXGA_800 -> 0.96f
    CollectionResolutionMode.HD_PLUS_900 -> 0.98f
    CollectionResolutionMode.AUTO, CollectionResolutionMode.FHD_1080 -> 1.00f
    CollectionResolutionMode.FHD_PLUS_20_9 -> 1.02f
    CollectionResolutionMode.TABLET_WUXGA_1200 -> 1.06f
    CollectionResolutionMode.QHD_1440 -> 1.12f
    CollectionResolutionMode.WQXGA_1600 -> 1.14f
    CollectionResolutionMode.ULTRAWIDE_1440 -> 1.16f
    CollectionResolutionMode.UHD_4K -> 1.20f
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(if (settings.effectiveHighContrast) Color.Black else Color(0xFF060911)),
  ) {
    val rightActionMaxWidth = (maxWidth * 0.58f).coerceAtLeast(180.dp)
    val isCompactHeight = maxHeight < 580.dp
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(outerMargin)
      .focusRequester(focusRequester)
      .focusable()
      .onPreviewKeyEvent { keyEvent ->
        val code = keyEvent.nativeKeyEvent.keyCode
        if (keyEvent.type == KeyEventType.KeyDown) {
          when (code) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W,
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A,
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
              heldKeys.add(code)
              syncKeyboardAxes()
              true
            }
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_J -> {
              if (sim.isFlying) {
                heldKeys.add(code)
                sim.setFlightVerticalAxis(1f)
              } else {
                sim.triggerJump()
              }
              true
            }
            KeyEvent.KEYCODE_PAGE_UP -> {
              if (sim.isFlying) {
                heldKeys.add(code)
                sim.setFlightVerticalAxis(1f)
              } else {
                sim.ascendFlight()
              }
              true
            }
            KeyEvent.KEYCODE_F -> { sim.toggleFly(); true }
            KeyEvent.KEYCODE_G -> { sim.toggleGlide(); true }
            KeyEvent.KEYCODE_K -> { sim.triggerSpiritForm(); true }
            KeyEvent.KEYCODE_Y -> { sim.triggerSpiritStrike(); true }
            KeyEvent.KEYCODE_BUTTON_A -> { executeControllerAction(settings.controllerActionA); true }
            KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_BUTTON_X -> { sim.interactNearestWorldObject(); true }
            KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_BUTTON_Y -> { executeControllerAction(settings.controllerActionY); true }
            KeyEvent.KEYCODE_BUTTON_L1 -> { executeControllerAction(settings.controllerActionL1); true }
            KeyEvent.KEYCODE_BUTTON_R1 -> { executeControllerAction(settings.controllerActionR1); true }
            KeyEvent.KEYCODE_R -> { sim.cycleActiveWeapon(); true }
            KeyEvent.KEYCODE_T -> { sim.triggerAllTraps(); true }
            KeyEvent.KEYCODE_Z -> { sim.activateEquippedWonderSlot(); true }
            KeyEvent.KEYCODE_C -> { sim.triggerLethal(); true }
            KeyEvent.KEYCODE_V -> { sim.triggerTactical(); true }
            KeyEvent.KEYCODE_BUTTON_THUMBR -> { sim.triggerMeleeStrike(); true }
            KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT -> {
              if (sim.isFlying) {
                heldKeys.add(code)
                sim.setFlightVerticalAxis(-1f)
              } else {
                sim.toggleStance()
              }
              true
            }
            KeyEvent.KEYCODE_PAGE_DOWN -> {
              if (sim.isFlying) {
                heldKeys.add(code)
                sim.setFlightVerticalAxis(-1f)
                true
              } else false
            }
            KeyEvent.KEYCODE_L -> { sim.toggleLockOn(); true }
            KeyEvent.KEYCODE_P -> { sim.upgradePackAPunch(); true }
            KeyEvent.KEYCODE_M -> { sim.triggerMagicSpell(); true }
            KeyEvent.KEYCODE_H -> { sim.triggerSpiritThoughtHeal(); true }
            KeyEvent.KEYCODE_U -> {
              if (!showFieldUpgradesDialog) sim.openInGameXpMenu()
              showFieldUpgradesDialog = !showFieldUpgradesDialog
              true
            }
            KeyEvent.KEYCODE_B -> { sim.triggerBaseDefenseRaid(); true }
            KeyEvent.KEYCODE_X -> { sim.toggleOrCallVehicle(); true }
            KeyEvent.KEYCODE_F1 -> {
              sim.setCameraPerspective(CameraPerspective.FIRST_PERSON)
              onUpdateSettings?.invoke { it.copy(cameraPerspective = CameraPerspective.FIRST_PERSON) }
              true
            }
            KeyEvent.KEYCODE_F2 -> {
              sim.setCameraPerspective(CameraPerspective.THIRD_PERSON)
              onUpdateSettings?.invoke { it.copy(cameraPerspective = CameraPerspective.THIRD_PERSON) }
              true
            }
            KeyEvent.KEYCODE_F3 -> {
              sim.setCameraPerspective(CameraPerspective.TOP_DOWN)
              onUpdateSettings?.invoke { it.copy(cameraPerspective = CameraPerspective.TOP_DOWN) }
              true
            }
            KeyEvent.KEYCODE_LEFT_BRACKET -> { sim.adjustCameraLook(-0.22f); true }
            KeyEvent.KEYCODE_RIGHT_BRACKET -> { sim.adjustCameraLook(0.22f); true }
            KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_BUTTON_B -> { sim.triggerDash(); true }
            KeyEvent.KEYCODE_N -> { showSemiMap = !showSemiMap; true }
            KeyEvent.KEYCODE_TAB -> { showScoreboardDialog = !showScoreboardDialog; true }
            else -> false
          }
        } else if (keyEvent.type == KeyEventType.KeyUp) {
          if (heldKeys.remove(code)) {
            syncKeyboardAxes()
            if (code == KeyEvent.KEYCODE_SPACE || code == KeyEvent.KEYCODE_J || code == KeyEvent.KEYCODE_PAGE_UP ||
              code == KeyEvent.KEYCODE_CTRL_LEFT || code == KeyEvent.KEYCODE_CTRL_RIGHT || code == KeyEvent.KEYCODE_PAGE_DOWN
            ) {
              val upHeld = heldKeys.contains(KeyEvent.KEYCODE_SPACE) || heldKeys.contains(KeyEvent.KEYCODE_J) || heldKeys.contains(KeyEvent.KEYCODE_PAGE_UP)
              val downHeld = heldKeys.contains(KeyEvent.KEYCODE_CTRL_LEFT) || heldKeys.contains(KeyEvent.KEYCODE_CTRL_RIGHT) || heldKeys.contains(KeyEvent.KEYCODE_PAGE_DOWN)
              sim.setFlightVerticalAxis(
                when {
                  upHeld && !downHeld -> 1f
                  downHeld && !upHeld -> -1f
                  else -> 0f
                }
              )
            }
            true
          } else false
        } else false
      }
  ) {
    // Low-Frequency Tactical HUD Top Bar
    Surface(
      color = hudSurfaceBg,
      modifier = Modifier.fillMaxWidth().border(1.dp, palette.playerAccent.copy(alpha = 0.6f)),
    ) {
      Column(
        modifier = Modifier
          .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
          .padding(horizontal = 10.dp, vertical = if (isCompactHeight) 4.dp else 6.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 3.dp else 4.dp),
      ) {
        var showPlacesBar by remember { mutableStateOf(false) }
        var showMultiCamBar by remember { mutableStateOf(true) }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = palette.hostile.copy(alpha = 0.22f),
              modifier = Modifier.border(1.5.dp, palette.hostile, RoundedCornerShape(8.dp)),
            ) {
              Text(
                text = "Round ${sim.hudWave}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.hostile,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
            Column {
              val isMpMode = mode.id == "multiplayer" || mode.id.startsWith("mp_")
              val elimTarget = if (isMpMode) "${sim.hudElims}/${sim.hudMpTargetScore}" else "${sim.hudElims}"
              val densStr = String.format(Locale.US, "%.2fx", progression.levelCustom.enemyDensityMultiplier)
              val wpnRarityTag = sim.hudActiveWeaponRarity.label.uppercase()
              val wonderTag = sim.hudActiveWonder?.let { " • ★${it.shortTag}[${sim.hudActiveWonderRarity.label.uppercase()}]" }.orEmpty()
              val travTag = when {
                sim.hudOnZipline -> " • ⚡ZIP"
                sim.hudInWater -> " • 💧WATER"
                else -> ""
              }
              Text(
                text = "${activeAreaSpec.name.substringBefore(" (")} • ${mode.shortTag} • Pack ${sim.hudPackTier} • COL-${sim.collectionDifficulty.shortTag} • ${sim.ngPlusSpec.shortTag} $densStr",
                style = MaterialTheme.typography.titleSmall,
                color = palette.playerAccent,
                maxLines = 1,
              )
              Text(
                text = "SEC: ${sim.hudCurrentSectionName} • SCORE ${sim.hudScore} • ELIMS $elimTarget • SHD ${sim.hudShield}/${sim.effectiveMaxShield()} • MP ${sim.hudMana.toInt()}/${sim.hudManaMax.toInt()}$travTag",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
              )
              if (mode.id.startsWith("mp_")) {
                val mpDetails = when (mode.id) {
                  "mp_one_in_chamber" -> "OITC • AMMO ${sim.hudMpOitcAmmo} • LIVES ${sim.hudMpLivesLeft} • TARGET ${sim.hudMpTargetScore}"
                  "mp_attack_undead" -> "UNDEAD SURVIVAL • ${sim.hudMpInfectSecLeft}s LEFT • KILLS ${sim.hudMpScoreAlly}"
                  "mp_gun_game" -> "GUN GAME • TIER ${sim.hudMpGunGameTier}/${sim.hudMpTargetScore}"
                  "mp_domination", "mp_hardpoint" -> "ALLY ${sim.hudMpScoreAlly} - ${sim.hudMpScoreEnemy} ENEMY (${sim.hudMpTargetScore}) ${sim.hudMpZoneSummary?.let { "• $it" }.orEmpty()}"
                  else -> "ALLY ${sim.hudMpScoreAlly} - ${sim.hudMpScoreEnemy} ENEMY • TARGET ${sim.hudMpTargetScore}"
                }
                Text(
                  text = mpDetails,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E5FF),
                  maxLines = 1,
                  modifier = Modifier.testTag("arena_mp_hud_badge"),
                )
              }
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F).copy(alpha = 0.22f) else Color.Transparent,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable {
                    sim.openInGameXpMenu()
                    showFieldUpgradesDialog = true
                  }
                  .testTag("arena_survival_protection_hud"),
              ) {
                Text(
                  text = "DOA x${String.format(Locale.US, "%.1f", sim.hudDoaMultiplier)} • ${sim.hudEpoch.shortTag} • LV ${sim.hudMatchLevel} • PLATES ${sim.hudArmorPlates}/${sim.hudMaxArmorPlates}${if (sim.hudPendingDraftCount > 0) " • ⭐ UPGRADE READY (${sim.hudPendingDraftCount})" else ""}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = if (sim.hudPendingDraftCount > 0) FontWeight.Bold else FontWeight.Normal,
                  color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else Color(sim.hudEpoch.accentHex),
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                  maxLines = 1,
                )
              }
              val vehHudLabel = sim.activeVehicleSpec?.let { v -> "${v.name}[${if (sim.hudInVehicle) "DRIVING" else "PARKED"}]" } ?: "On Foot"
              Text(
                text = "${activeOutfit.nameWithVersion} • 🚗 $vehHudLabel • ${sim.hudActiveWeaponName} [$wpnRarityTag]$wonderTag • G:${sim.goldEarned} D:${sim.availableDiamondsInMatch()} $:${sim.availableTuuCashInMatch()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(sim.loadout.activePassVersion.accentHex),
                modifier = Modifier.testTag("arena_level_weapon_hud"),
                maxLines = 1,
              )
              val fileTag = if (sim.hudCollectionIsUserFile) "USER FILE" else "COLLECTION FILE"
              Text(
                text = "${sim.hudCollectionConsoleLabel} • $fileTag • ${sim.hudCollectionMechanicTag}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(sim.collectionLaunch.consoleProfile.accentHex),
                modifier = Modifier.testTag("arena_collection_console_badge"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Spacer(Modifier.width(6.dp))
          Row(
            modifier = Modifier.widthIn(max = rightActionMaxWidth).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (progression.joinedMatch?.isPrivate == true || progression.privateMatchRules.isPrivate) {
              val pCode = progression.joinedMatch?.roomCode ?: progression.privateMatchRules.roomCode
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFFF9100).copy(alpha = 0.22f),
                modifier = Modifier.border(1.dp, Color(0xFFFF9100), RoundedCornerShape(6.dp)).testTag("private_match_hud_badge"),
              ) {
                Text(
                  text = "🔒 $pCode",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFF9100),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                )
              }
            }
            val customActiveHere = progression.collectionCustomMode.isActiveForArea(progression.activeAreaId, progression.customGameMaps)
            if (customActiveHere || onUpdateCollectionCustomMode != null) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (customActiveHere) Color(0xFFFF9100).copy(alpha = 0.22f) else Color(0xFF00E5FF).copy(alpha = 0.16f),
                modifier = Modifier
                  .border(
                    1.dp,
                    if (customActiveHere) Color(0xFFFF9100) else Color(0xFF00E5FF).copy(alpha = 0.7f),
                    RoundedCornerShape(8.dp),
                  )
                  .clip(RoundedCornerShape(8.dp))
                  .let { mod ->
                    if (onUpdateCollectionCustomMode != null) {
                      mod.clickable {
                        onUpdateCollectionCustomMode { cfg -> cfg.copy(enabled = !cfg.enabled) }
                      }
                    } else mod
                  }
                  .testTag(if (customActiveHere) "arena_custom_mode_badge" else "arena_normal_mode_badge"),
              ) {
                Text(
                  text = if (customActiveHere) {
                    "CUSTOM -${progression.collectionCustomMode.negativeImpactPercent}%"
                  } else if (progression.collectionCustomMode.enabled) {
                    "NORMAL (SCOPE)"
                  } else {
                    "NORMAL"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (customActiveHere) Color(0xFFFF9100) else Color(0xFF00E5FF),
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                )
              }
            }
            if (settings.showFpsCounter) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF102033),
                modifier = Modifier.border(1.dp, Color(0xFF00E676).copy(alpha = 0.6f), RoundedCornerShape(6.dp)).testTag("fps_counter_badge"),
              ) {
                Text(
                  text = "$hudFps FPS",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF00E676),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                )
              }
            }
            OutlinedButton(
              onClick = { showScoreboardDialog = true },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_scoreboard_btn"),
            ) {
              Icon(AppIcons.TrophyCup, contentDescription = "Scoreboard", tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("SCORE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = {
                val modes = ArenaRenderMode.entries
                val nextMode = modes[(currentRenderMode.ordinal + 1) % modes.size]
                localRenderModeOverride = nextMode
                activeArenaRenderMode = nextMode
                onUpdateSettings?.invoke { it.copy(arenaRenderMode = nextMode) }
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_3d_mode_chip"),
            ) {
              Icon(AppIcons.Visibility, contentDescription = "3D Camera Mode", tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(currentRenderMode.shortTag, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
            }
            OutlinedButton(
              onClick = {
                triggerHaptic()
                showMultiCamBar = !showMultiCamBar
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_toggle_btn"),
            ) {
              Icon(
                AppIcons.Visibility,
                contentDescription = "Multi-Camera Perspective Controls",
                tint = if (showMultiCamBar) Color(0xFFFFD54F) else Color(0xFF38BDF8),
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                "${sim.hudCameraPerspective.shortTag}•${sim.hudMultiCamPreset.shortTag}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (showMultiCamBar) Color(0xFFFFD54F) else Color(0xFF38BDF8),
              )
            }
            if (onSelectArea != null) {
              OutlinedButton(
                onClick = { showMapSwitcherDialog = true },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(48.dp).testTag("arena_map_switcher_btn"),
              ) {
                Icon(AppIcons.Public, contentDescription = "Maps", tint = palette.playerAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Maps", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
              }
            }
            OutlinedButton(
              onClick = {
                sim.openInGameXpMenu()
                showFieldUpgradesDialog = true
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_field_upgrades_btn"),
            ) {
              Icon(
                AppIcons.AutoAwesome,
                contentDescription = "XP & Upgrades",
                tint = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = if (sim.hudPendingDraftCount > 0) "LEVEL UP (${sim.hudPendingDraftCount})" else "XP & UPGRADES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else MaterialTheme.colorScheme.primary,
              )
            }
            OutlinedButton(
              onClick = { showPlacesBar = !showPlacesBar },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_places_toggle_btn"),
            ) {
              Icon(AppIcons.CompassOps, contentDescription = "Places", tint = Color(0xFF69F0AE), modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (showPlacesBar) "Hide Places" else "Places", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = {
                triggerHaptic()
                showSemiMap = !showSemiMap
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_semi_map_btn"),
            ) {
              Icon(
                AppIcons.CompassOps,
                contentDescription = "Semi Map",
                tint = if (showSemiMap) Color(0xFFFFD54F) else Color(0xFF00E5FF),
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                if (showSemiMap) "Hide Map" else "Semi Map",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (showSemiMap) Color(0xFFFFD54F) else Color(0xFF00E5FF),
              )
            }
            OutlinedButton(
              onClick = { sim.hudOpenComputerTerminal = true },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_computer_terminal_btn"),
            ) {
              Icon(AppIcons.DesktopWindows, contentDescription = "Computer Terminal", tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("COMP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
            }
            IconButton(
              onClick = { showTacticalLiveChatDialog = true },
              modifier = Modifier.size(48.dp).testTag("live_chat_arena_btn"),
            ) {
              Icon(
                imageVector = AppIcons.Chat,
                contentDescription = "Live Combat Tactical Comms",
                tint = Color(0xFF00E5FF),
              )
            }
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier.size(48.dp).testTag("settings_arena_btn"),
            ) {
              Icon(
                imageVector = AppIcons.Settings,
                contentDescription = "Arena Settings & Accessibility",
                tint = palette.playerAccent,
              )
            }
            OutlinedButton(
              onClick = {
                sim.hudRunEnded = true
                onRecordProgression(sim.buildProgressionReport())
                onSaveMatchAndExit(
                  sim.hudScore,
                  sim.hudWave,
                  sim.hudElims,
                  sim.hudExtractedSuccess || mode.id == "sandbox",
                  sim.elapsedTicks / 60L,
                )
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(48.dp).testTag("extract_exit_arena_btn"),
            ) {
              Icon(AppIcons.Logout, contentDescription = "Exfil", modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Exfil")
            }
          }
        }

        if (showPlacesBar) {
          val places = remember(sim) { sim.placeDestinations() }
          @OptIn(ExperimentalFoundationApi::class)
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("arena_places_strip"),
          ) {
            items(places.distinctBy { it.id }, key = { it.id }) { dest ->
              val isHere = sim.hudCurrentPlaceName == dest.label
              val destIcon = when {
                dest.kind.contains("COMPUTER", ignoreCase = true) -> AppIcons.DesktopWindows
                dest.kind.contains("CITADEL", ignoreCase = true) || dest.kind.contains("BASE", ignoreCase = true) -> AppIcons.CitadelKeep
                dest.kind.contains("BANK", ignoreCase = true) || dest.kind.contains("VAULT", ignoreCase = true) -> AppIcons.BankVault
                dest.kind.contains("PERK", ignoreCase = true) || dest.kind.contains("CAMP", ignoreCase = true) -> AppIcons.MedicalServices
                else -> AppIcons.CompassOps
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isHere) dest.accent.copy(alpha = 0.25f) else Color(0xFF10192D),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .combinedClickable(
                    onClick = { triggerHaptic(); sim.travelToPlace(dest.id) },
                    onLongClick = { triggerHaptic(); sim.travelToPlace(dest.id) },
                  )
                  .border(
                    width = if (isHere) 1.5.dp else 1.dp,
                    color = if (isHere) dest.accent else dest.accent.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                  )
                  .testTag("arena_place_${dest.id}"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                  Icon(destIcon, contentDescription = dest.label, tint = dest.accent, modifier = Modifier.size(16.dp))
                  Text(
                    text = "${dest.kind}: ${dest.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isHere) dest.accent else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Active Isolated Arena Dynamic Event Banner (Player-Only / Enemy-Only / World Utility)
        run {
          val ev = sim.hudActiveEventKind
          val evColor = ev?.let { Color(it.accentHex) } ?: MaterialTheme.colorScheme.secondary
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = evColor.copy(alpha = if (ev != null) 0.18f else 0.10f),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 36.dp)
              .border(1.dp, evColor.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                triggerHaptic()
                sim.cycleDynamicEvent()
              }
              .testTag("arena_dynamic_event_badge"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (ev != null) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = evColor.copy(alpha = 0.28f),
                  ) {
                    Text(
                      text = ev.scope.badgeLabel,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = evColor,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                  Text(
                    text = "${ev.title}: ${ev.summary}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                }
                Text(
                  text = "${sim.hudActiveEventSecLeft}s • TAP CYCLE",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = evColor,
                )
              } else {
                Text(
                  text = "ARENA EVENTS READY (PLAYER-ONLY • ENEMY-ONLY • WORLD) — AUTO-ROLLING OR TAP TO TRIGGER",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = evColor,
                  maxLines = 1,
                )
              }
            }
          }
        }

        // Multi-Camera Control Bar (1st-Person / 3rd-Person / Top-Down + CAM Presets + PiP + Orbit/Zoom)
        if (showMultiCamBar) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("arena_multicam_control_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(
              Triple(CameraPerspective.FIRST_PERSON, "1P", "arena_cam_1st_btn"),
              Triple(CameraPerspective.THIRD_PERSON, "3P", "arena_cam_3rd_btn"),
              Triple(CameraPerspective.TOP_DOWN, "TOP", "arena_cam_top_btn"),
            ).forEach { (persp, label, tag) ->
              val selected = sim.hudCameraPerspective == persp
              FilterChip(
                selected = selected,
                onClick = {
                  triggerHaptic()
                  sim.setCameraPerspective(persp)
                  onUpdateSettings?.invoke { it.copy(cameraPerspective = persp) }
                  runCatching { focusRequester.requestFocus() }
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                modifier = Modifier.height(48.dp).testTag(tag),
              )
            }
            OutlinedButton(
              onClick = {
                triggerHaptic()
                sim.cycleMultiCameraPreset()
                onUpdateSettings?.invoke { it.copy(multiCamPreset = sim.hudMultiCamPreset) }
                runCatching { focusRequester.requestFocus() }
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_multicam_preset_btn"),
            ) {
              Text(sim.hudMultiCamPreset.shortTag, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
            }
            FilterChip(
              selected = sim.hudMultiCamPipEnabled,
              onClick = {
                triggerHaptic()
                sim.toggleMultiCamPip()
                onUpdateSettings?.invoke { it.copy(multiCamPipEnabled = sim.hudMultiCamPipEnabled) }
                runCatching { focusRequester.requestFocus() }
              },
              label = { Text("PiP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
              modifier = Modifier.height(48.dp).testTag("arena_multicam_pip_btn"),
            )
            OutlinedButton(
              onClick = {
                triggerHaptic()
                val wasTopDown = sim.hudCameraPerspective == CameraPerspective.TOP_DOWN
                sim.adjustCameraLook(-0.28f)
                if (wasTopDown && sim.hudCameraPerspective == CameraPerspective.THIRD_PERSON) {
                  onUpdateSettings?.invoke { it.copy(cameraPerspective = CameraPerspective.THIRD_PERSON) }
                }
                runCatching { focusRequester.requestFocus() }
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_yaw_left_btn"),
            ) {
              Text("⟲", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = {
                triggerHaptic()
                val wasTopDown = sim.hudCameraPerspective == CameraPerspective.TOP_DOWN
                sim.adjustCameraLook(0.28f)
                if (wasTopDown && sim.hudCameraPerspective == CameraPerspective.THIRD_PERSON) {
                  onUpdateSettings?.invoke { it.copy(cameraPerspective = CameraPerspective.THIRD_PERSON) }
                }
                runCatching { focusRequester.requestFocus() }
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_yaw_right_btn"),
            ) {
              Text("⟳", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { triggerHaptic(); sim.adjustCameraZoom(0.12f); runCatching { focusRequester.requestFocus() } },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_zoom_in_btn"),
            ) {
              Text("＋", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { triggerHaptic(); sim.adjustCameraZoom(-0.12f); runCatching { focusRequester.requestFocus() } },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_zoom_out_btn"),
            ) {
              Text("－", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            FilterChip(
              selected = sim.hudCameraLockToAim,
              onClick = {
                triggerHaptic()
                sim.toggleCameraLockToAim()
                onUpdateSettings?.invoke { it.copy(cameraLockToAim = sim.hudCameraLockToAim) }
                runCatching { focusRequester.requestFocus() }
              },
              label = { Text("LOCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
              modifier = Modifier.height(48.dp).testTag("arena_cam_lock_btn"),
            )
            OutlinedButton(
              onClick = { triggerHaptic(); sim.resetCameraRig(); runCatching { focusRequester.requestFocus() } },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(48.dp).testTag("arena_cam_reset_btn"),
            ) {
              Text("⌖", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
            }
          }
        }

        // Segmented Shield Bar + Survival XP Bar + Building / Wonder / Resonance / Multi-Essence Strip
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(if (settings.effectiveHighContrast) 10.dp else 7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF1C2742))
            ) {
              val pct = (sim.hudShield.toFloat() / sim.effectiveMaxShield().coerceAtLeast(1)).let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
              Box(
                modifier = Modifier
                  .fillMaxWidth(pct)
                  .height(if (settings.effectiveHighContrast) 10.dp else 7.dp)
                  .background(if (sim.hudAegisDomeActive) Color(0xFF38BDF8) else if (sim.hudOverdriveActive) palette.dropBuff else palette.playerAccent)
              )
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0E1B24))
                .border(
                  width = if (sim.hudPendingDraftCount > 0) 1.dp else 0.5.dp,
                  color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else Color(0xFF69F0AE).copy(alpha = 0.45f),
                  shape = RoundedCornerShape(4.dp),
                )
                .clickable {
                  sim.openInGameXpMenu()
                  showFieldUpgradesDialog = true
                }
                .testTag("arena_xp_progress_bar"),
            ) {
              val xpPct = (sim.hudMatchXp.toFloat() / sim.hudMatchXpNext.coerceAtLeast(1L)).let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
              Box(
                modifier = Modifier
                  .fillMaxWidth(xpPct)
                  .height(10.dp)
                  .background(if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else Color(0xFF69F0AE))
              )
            }
          }
          val activeWonder = sim.hudActiveWonder
          val dropText = sim.hudActiveDropText
          val bld = sim.hudActiveBuildingName
          when {
            sim.hudBaseRaidActive -> {
              Text(
                text = "CITADEL SIEGE: ${sim.hudBaseHp}/${sim.hudBaseMaxHp} HP (${sim.hudBaseRaidSecLeft}s)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF3D71),
              )
            }
            sim.hudInRestCamp -> {
              Text(
                text = "CAMP SAFE ZONE: x3 SHIELD REGEN",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676),
              )
            }
            sim.hudActiveHazardLabel != null -> {
              Text(
                text = "HAZARD: ${sim.hudActiveHazardLabel} (HIGH LOOT)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFAB40),
              )
            }
            sim.hudInOuterFrontier -> {
              Text(
                text = "PERIMETER BORDER • GATEWAYS ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE040FB),
              )
            }
            activeWonder != null -> {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(activeWonder.accentHex).copy(alpha = 0.22f),
                modifier = Modifier.border(1.dp, Color(activeWonder.accentHex), RoundedCornerShape(6.dp)).testTag("arena_wonder_badge"),
              ) {
                val boostSuffix = if (sim.hudWonderMapBoosted) " ⚡MAP x1.65" else ""
                Text(
                  text = "WONDER: ${activeWonder.shortTag} (${sim.hudWonderSecLeft}s)$boostSuffix",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(activeWonder.accentHex),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            bld != null -> {
              Text(
                text = "INSIDE: $bld",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676),
              )
            }
            dropText != null -> {
              Text(
                text = dropText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.dropBuff,
              )
            }
            !settings.simplifiedHud -> {
              val altText = if (sim.hudFlying || sim.hudGliding || sim.hudJumping || sim.hudPlayerAltitude > 0.05f) {
                " • ALT ${(sim.hudPlayerAltitude * 10f).toInt()}m"
              } else ""
              Text(
                text = "VAC ${sim.hudVacuumChargePct}% • SHARDS:${progression.blastShards + sim.blastShardsEarned}$altText",
                style = MaterialTheme.typography.labelSmall,
                color = palette.safeExfil,
                modifier = Modifier.testTag("arena_altitude_badge"),
              )
            }
          }
        }

        // Always-Visible In-Game HUD Icons Strip: Active Perks, Lethal/Tactical Gear, Weapon, Wonder, Prism, Plates, Vehicle & Squad Companions
        val activePerksHud = sim.activeHudPerks()
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("arena_hud_icons_strip"),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // 1. Active Perk Cans & Bottles
          activePerksHud.forEach { perk ->
            Surface(
              onClick = {
                triggerHaptic()
                sim.postCallout("${perk.name.uppercase()} Lv.${perk.rank}: ${perk.summary}")
              },
              shape = RoundedCornerShape(8.dp),
              color = perk.color.copy(alpha = 0.20f),
              border = androidx.compose.foundation.BorderStroke(1.dp, perk.color.copy(alpha = 0.85f)),
              modifier = Modifier.heightIn(min = 48.dp).testTag("hud_perk_icon_${perk.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                PerkGlyphIcon(
                  perkId = perk.id,
                  isBottle = perk.isBottle,
                  accentColor = perk.color,
                  modifier = Modifier.size(24.dp),
                )
                Text(
                  text = "${perk.shortTag} ${perk.rank}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                )
              }
            }
          }

          // 2. Lethal Equipment Glyph
          val lethalSpec = sim.equippedLethalItem
          val lethalColor = Color(lethalSpec.defaultColorHex)
          Surface(
            onClick = { triggerHaptic(); sim.triggerLethal() },
            shape = RoundedCornerShape(8.dp),
            color = lethalColor.copy(alpha = if (sim.hudLethalCdSec == 0) 0.22f else 0.08f),
            border = androidx.compose.foundation.BorderStroke(1.dp, lethalColor.copy(alpha = 0.85f)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_lethal_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              EquipmentGlyphIcon(
                equipmentId = lethalSpec.id,
                slotType = EquipmentSlotType.LETHAL,
                accentColor = lethalColor,
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = if (sim.hudLethalCdSec == 0) sim.hudLethalName.take(6) else "${sim.hudLethalCdSec}s",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (sim.hudLethalCdSec == 0) Color.White else Color(0xFF94A3B8),
                maxLines = 1,
              )
            }
          }

          // 3. Tactical Equipment Glyph
          val tacticalSpec = sim.equippedTacticalItem
          val tacticalColor = Color(tacticalSpec.defaultColorHex)
          Surface(
            onClick = { triggerHaptic(); sim.triggerTactical() },
            shape = RoundedCornerShape(8.dp),
            color = tacticalColor.copy(alpha = if (sim.hudTacticalCdSec == 0) 0.22f else 0.08f),
            border = androidx.compose.foundation.BorderStroke(1.dp, tacticalColor.copy(alpha = 0.85f)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_tactical_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              EquipmentGlyphIcon(
                equipmentId = tacticalSpec.id,
                slotType = EquipmentSlotType.TACTICAL,
                accentColor = tacticalColor,
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = if (sim.hudTacticalCdSec == 0) sim.hudTacticalName.take(6) else "${sim.hudTacticalCdSec}s",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (sim.hudTacticalCdSec == 0) Color.White else Color(0xFF94A3B8),
                maxLines = 1,
              )
            }
          }

          // 4. Weapon + Pack-a-Punch + Wonder Weapon Glyphs
          Surface(
            onClick = { triggerHaptic(); sim.cycleActiveWeapon() },
            shape = RoundedCornerShape(8.dp),
            color = sim.loadout.tracerColor.copy(alpha = 0.18f),
            border = androidx.compose.foundation.BorderStroke(1.dp, sim.loadout.tracerColor.copy(alpha = 0.8f)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_weapon_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              WeaponGlyphIcon(
                weaponId = sim.loadout.weaponSpec.id,
                accentColor = sim.loadout.tracerColor,
                modifier = Modifier.size(22.dp),
                isWonder = sim.hudActiveWonder != null,
              )
              PackAPunchGlyphIcon(
                accentColor = if (sim.hudPackTier >= com.example.data.model.PowerTier.MAX_TIER) Color(0xFF00E5FF) else Color(0xFFE040FB),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "T${sim.hudPackTier}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
          }

          val wonderBadgeSpec = sim.hudActiveWonder ?: sim.equippedWonderIds.firstOrNull()?.let { wId ->
            com.example.data.model.WonderWeaponKind.entries.firstOrNull { it.id == wId }
          }
          if (wonderBadgeSpec != null) {
            val wCol = Color(wonderBadgeSpec.accentHex)
            Surface(
              onClick = { triggerHaptic(); sim.activateEquippedWonderSlot() },
              shape = RoundedCornerShape(8.dp),
              color = wCol.copy(alpha = if (sim.hudActiveWonder != null) 0.28f else 0.14f),
              border = androidx.compose.foundation.BorderStroke(1.dp, wCol),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_wonder_chip"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                WeaponGlyphIcon(
                  weaponId = wonderBadgeSpec.id,
                  accentColor = wCol,
                  modifier = Modifier.size(20.dp),
                  isWonder = true,
                )
                Text(
                  text = if (sim.hudActiveWonder != null) "${sim.hudWonderSecLeft}s" else wonderBadgeSpec.shortTag,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = wCol,
                )
              }
            }
          }

          // 5. Elemental Prism + Armor Plates + Vehicle Icons
          Surface(
            onClick = { triggerHaptic(); sim.cycleElementalPrism() },
            shape = RoundedCornerShape(8.dp),
            color = sim.hudActiveDamageType.color.copy(alpha = 0.18f),
            border = androidx.compose.foundation.BorderStroke(1.dp, sim.hudActiveDamageType.color.copy(alpha = 0.8f)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_prism_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ElementalPrismGlyphIcon(
                accentColor = sim.hudActiveDamageType.color,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = sim.hudActiveDamageType.shortTag,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = sim.hudActiveDamageType.color,
              )
            }
          }

          Surface(
            onClick = { triggerHaptic(); sim.buyFieldUpgrade("plate_refill") },
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF38BDF8).copy(alpha = 0.16f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.75f)),
            modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_plates_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(AppIcons.Shield, contentDescription = "Armor Plates", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
              Text(
                text = "${sim.hudArmorPlates}/${sim.hudMaxArmorPlates}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
          }

          val curHudVehicle = sim.activeVehicleSpec
          if (curHudVehicle != null) {
            val vehCol = Color(curHudVehicle.accentHex)
            Surface(
              onClick = { triggerHaptic(); sim.toggleOrCallVehicle() },
              shape = RoundedCornerShape(8.dp),
              color = vehCol.copy(alpha = if (sim.hudInVehicle) 0.30f else 0.14f),
              border = androidx.compose.foundation.BorderStroke(1.dp, vehCol),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_vehicle_chip"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(AppIcons.VehicleFleet, contentDescription = "Vehicle", tint = vehCol, modifier = Modifier.size(16.dp))
                Text(
                  text = if (sim.hudInVehicle) "DRV" else "VEH",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
            }
          }

          // 6. Active Dogs (Rocxie & Trixie), Healing Cats (Tom, Felix, Jeffery) & Plushies
          val stripDogs = DogCompanionCatalog.dogs.filter { spec ->
            sim.activeDogCompanions.any { it.spec.id == spec.id }
          }
          stripDogs.forEach { dog ->
            Surface(
              onClick = { triggerHaptic(); sim.hudOpenComputerTerminal = true },
              shape = RoundedCornerShape(8.dp),
              color = Color(dog.accentHex).copy(alpha = 0.18f),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(dog.accentHex).copy(alpha = 0.8f)),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_dog_${dog.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                DogCompanionVectorPortrait(spec = dog, modifier = Modifier.size(24.dp))
                Text(dog.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }

          val stripCats = HealingCatCatalog.cats.filter { spec ->
            sim.activeHealingCats.any { it.spec.id == spec.id }
          }
          stripCats.forEach { cat ->
            Surface(
              onClick = { triggerHaptic(); sim.hudOpenComputerTerminal = true },
              shape = RoundedCornerShape(8.dp),
              color = Color(cat.accentHex).copy(alpha = 0.18f),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(cat.accentHex).copy(alpha = 0.8f)),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_cat_${cat.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                HealingCatVectorPortrait(spec = cat, modifier = Modifier.size(24.dp))
                Text(cat.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }

          StuffedAnimalCatalog.plushies.filter { (progression.stuffedAnimalsCollected[it.id] ?: 0) > 0 }.take(3).forEach { plush ->
            Surface(
              onClick = { triggerHaptic(); sim.postCallout("${plush.name.uppercase()}: ${plush.bonusDescription}") },
              shape = RoundedCornerShape(8.dp),
              color = Color(plush.accentHex).copy(alpha = 0.16f),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(plush.accentHex).copy(alpha = 0.7f)),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_hud_plush_${plush.id}"),
            ) {
              Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                StuffedAnimalVectorIcon(spec = plush, modifier = Modifier.size(22.dp))
              }
            }
          }
        }
      }
    }

    // Playable 2.2x2.2 Scrolling Multiverse Arena Canvas + Touch-to-Aim
    val canvasDensity = LocalDensity.current
    val canvasDragSlopPx = with(canvasDensity) { 12.dp.toPx() }
    val canvasSlideThreshPx = with(canvasDensity) { 28.dp.toPx() }
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(sim, settings.touchCanvasAimEnabled, canvasDragSlopPx, canvasSlideThreshPx) {
            val dragSlopSq = canvasDragSlopPx * canvasDragSlopPx
            val slideThreshSq = canvasSlideThreshPx * canvasSlideThreshPx
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              runCatching { focusRequester.requestFocus() }
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              val downPos = down.position
              val downMs = System.currentTimeMillis()
              var maxDistSq = 0f
              var lastDx = 0f
              var lastDy = 0f
              var prevDragX = downPos.x
              var prevDragY = downPos.y
              var aimStarted = false
              var pinchUsed = false
              try {
                while (true) {
                  val event = awaitPointerEvent()
                  val pressedChanges = event.changes.filter { it.pressed }
                  if (pressedChanges.size >= 2) {
                    val zoomFactor = event.calculateZoom()
                    if (zoomFactor.isFinite() && kotlin.math.abs(zoomFactor - 1f) > 0.004f) {
                      sim.adjustCameraZoom((zoomFactor - 1f) * 1.15f)
                      pinchUsed = true
                    }
                    val track = event.changes.firstOrNull { it.id == down.id && it.pressed }
                    if (track != null) {
                      prevDragX = track.position.x
                      prevDragY = track.position.y
                    }
                    event.changes.forEach { it.consume() }
                    continue
                  }
                  val change = event.changes.firstOrNull { it.id == down.id }
                  if (change == null || !change.pressed) {
                    val elapsed = System.currentTimeMillis() - downMs
                    val isTopDown = sim.hudCameraPerspective == CameraPerspective.TOP_DOWN
                    if (!pinchUsed && isTopDown && maxDistSq >= slideThreshSq && elapsed <= 320L) {
                      triggerHaptic()
                      sim.triggerSlide(lastDx, lastDy)
                    } else if (!pinchUsed && !aimStarted && maxDistSq < dragSlopSq && elapsed <= 450L) {
                      triggerHaptic()
                      val camOx = sim.cameraOriginX()
                      val camOy = sim.cameraOriginY()
                      val (wx0, wy0) = screenToWorldCoords(downPos.x, downPos.y, camOx, camOy, w, h)
                      val screenHit = findScreenTappedInteractiveTarget(downPos.x, downPos.y, sim, camOx, camOy, w, h)
                      if (screenHit != null) {
                        sim.handleScreenTapObject(screenHit.kind, screenHit.id, wx0, wy0)
                      } else {
                        sim.handleWorldTap(wx0, wy0)
                      }
                    }
                    break
                  }
                  val dx = change.position.x - downPos.x
                  val dy = change.position.y - downPos.y
                  lastDx = dx
                  lastDy = dy
                  val dSq = dx * dx + dy * dy
                  if (dSq > maxDistSq) maxDistSq = dSq
                  if (!pinchUsed && maxDistSq > dragSlopSq) {
                    val stepDx = change.position.x - prevDragX
                    val stepDy = change.position.y - prevDragY
                    if (sim.hudCameraPerspective != CameraPerspective.TOP_DOWN) {
                      sim.adjustCameraLook(stepDx * 0.0052f, -stepDy * 0.0028f)
                      aimStarted = true
                    } else if (settings.touchCanvasAimEnabled) {
                      val cx = sim.cameraOriginX()
                      val cy = sim.cameraOriginY()
                      val (wx, wy) = screenToWorldCoords(change.position.x, change.position.y, cx, cy, w, h)
                      sim.setTouchAim(wx, wy, active = true)
                      if (!aimStarted) {
                        sim.fireVolley(forceManual = true)
                      }
                      aimStarted = true
                    } else {
                      sim.adjustCameraLook(stepDx * 0.0045f, -stepDy * 0.002f)
                      aimStarted = true
                    }
                  }
                  prevDragX = change.position.x
                  prevDragY = change.position.y
                  change.consume()
                }
              } finally {
                if (settings.touchCanvasAimEnabled) {
                  sim.setTouchAim(0f, 0f, active = false)
                }
              }
            }
          }
      ) {
        @Suppress("UNUSED_VARIABLE")
        val tick = sim.renderNonce
        val w = size.width
        val h = size.height
        if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return@Canvas
        val camX = sim.cameraOriginX()
        val camY = sim.cameraOriginY()
        if (!camX.isFinite() || !camY.isFinite()) return@Canvas
        activeCameraPerspective = sim.hudCameraPerspective
        activeCameraPreset = sim.hudMultiCamPreset
        activeCameraYawRad = sim.cameraYawRad
        activeCameraPitchBias = sim.cameraPitchBias
        activeCameraZoomMult = sim.hudCameraZoomMult
        val layerBaseZ = when {
          sim.isUnderground -> -0.65f
          sim.isOnSkyPlatform -> 0.95f
          else -> 0f
        }
        activeCameraBaseZ = layerBaseZ
        activeFirstPersonEyeLiftZ = if (sim.hudCameraPerspective == CameraPerspective.FIRST_PERSON) {
          (sim.playerZ - layerBaseZ).coerceAtLeast(-0.10f)
        } else {
          0f
        }
        val resScale = canvasDensityScale(w, h)
        val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
        val glowOn = settings.dynamicGlowEffects &&
          settings.graphicsQuality != GraphicsQuality.LOW &&
          settings.ramGraphicsMode != com.example.data.local.RamGraphicsMode.LOW_RAM_BOOST
        val highContrast = settings.effectiveHighContrast
        val pulse = if (settings.reduceMotion || settings.reduceFlashes) 0.3f else (sin(sim.animRad(0.12f)) + 1f) * 0.5f

        try {
        drawWorldArenaBackdrop(
          worldId = world.id,
          accentColor = palette.playerAccent,
          secondaryColor = palette.playerSecondary,
          elapsedTicks = sim.elapsedTicks,
          chevronsLocked = sim.hudChevronsLocked,
          overdriveActive = sim.hudOverdriveActive,
          backdropCache = backdropCache,
          stationReady = sim.hudInteractCdSec == 0,
          showTacticalGrid = settings.showTacticalGrid,
          reduceMotion = settings.reduceMotion,
          reduceFlashes = settings.reduceFlashes,
          highContrast = highContrast,
          lowGraphics = settings.graphicsQuality == GraphicsQuality.LOW,
          skyThemeId = progression.levelCustom.skyThemeId,
          gridStyleId = progression.levelCustom.gridStyleId,
          floorAccentOverride = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) {
            Color(progression.levelCustom.floorAccentHex)
          } else null,
          camX = camX,
          camY = camY,
          areaAgeEra = activeAreaState.currentEra,
          areaId = activeAreaSpec.id,
          ramGraphicsMode = settings.ramGraphicsMode,
          ramGraphicsBudgetMb = settings.ramGraphicsBudgetMb,
          ramShaderCacheEnabled = settings.ramShaderCacheEnabled,
          animTimeTicks = sim.simTimeTicks,
          isUnderground = sim.isUnderground,
          consoleId = sim.collectionLaunch.consoleProfile.id,
        )

        drawSectionBiomesAndBorders(
          sim = sim,
          camX = camX,
          camY = camY,
          highContrast = highContrast,
          lowGraphics = settings.graphicsQuality == GraphicsQuality.LOW,
          glowOn = glowOn,
          pulse = pulse,
        )

        drawBuildingsAndTraps(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        drawSkyPlatforms(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        if (mode.id == "br") {
          val brR = sim.brRingRadius
          if (brR.isFinite() && brR > 0f) {
            val brSegments = 36
            val strokeW = (if (highContrast) 6f else 4f) * resScale
            for (seg in 0 until brSegments) {
              val a0 = (seg / brSegments.toFloat()) * (2f * PI.toFloat())
              val a1 = ((seg + 1) / brSegments.toFloat()) * (2f * PI.toFloat())
              val x0 = ARENA_CENTER + cos(a0) * brR
              val y0 = ARENA_CENTER + sin(a0) * brR
              val x1 = ARENA_CENTER + cos(a1) * brR
              val y1 = ARENA_CENTER + sin(a1) * brR
              clipSegmentToNearPlane(x0, y0, x1, y1, camX, camY)?.let { (ca, cb) ->
                drawLine(
                  color = palette.dropHazard,
                  start = worldToPerspectiveScreen(ca.x, ca.y, camX, camY, w, h),
                  end = worldToPerspectiveScreen(cb.x, cb.y, camX, camY, w, h),
                  strokeWidth = strokeW,
                  cap = StrokeCap.Round,
                )
              }
            }
          }
        }

        if (mode.id == "dmz") {
          val exfilReady = sim.hudIntelCollected >= 3
          val exfilY = ARENA_CENTER - 2.4f
          if (!isBehindFirstPersonCamera(ARENA_CENTER, exfilY, camX, camY, margin = -0.15f)) {
            val exfilCenter = worldToPerspectiveScreen(ARENA_CENTER, exfilY, camX, camY, w, h)
            val exScale = perspectiveScaleForWorld(ARENA_CENTER, exfilY, camX, camY, w, h)
            drawCircle(
              color = if (exfilReady) palette.safeExfil else palette.dropBuff.copy(alpha = 0.65f),
              radius = 32f * exScale,
              center = exfilCenter,
              style = Stroke(width = (if (highContrast) 6f else 4f) * exScale),
            )
            if (sim.hudExfilRatio > 0f) {
              val arcR = 40f * exScale
              drawArc(
                color = palette.playerAccent,
                startAngle = -90f,
                sweepAngle = sim.hudExfilRatio * 360f,
                useCenter = false,
                topLeft = Offset(exfilCenter.x - arcR, exfilCenter.y - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 5f * exScale, cap = StrokeCap.Round),
              )
            }
          }
          for (i in 0 until sim.intels.size) {
            val intel = sim.intels.getOrNull(i) ?: continue
            if (!intel.collected && !isBehindFirstPersonCamera(intel.x, intel.y, camX, camY)) {
              val ip = worldToPerspectiveScreen(intel.x, intel.y, camX, camY, w, h)
              val iScale = perspectiveScaleForWorld(intel.x, intel.y, camX, camY, w, h)
              if (glowOn) drawCircle(palette.dropBuff.copy(alpha = 0.25f), radius = 20f * iScale, center = ip)
              drawCircle(palette.dropBuff, radius = 11f * iScale, center = ip)
            }
          }
        }

        drawVacuumAndCollectibles(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        // Power-up Field Drops
        for (i in 0 until sim.drops.size) {
          val d = sim.drops.getOrNull(i) ?: continue
          if (isBehindFirstPersonCamera(d.x, d.y, camX, camY)) continue
          val pos = world3dToScreen(d.x, d.y, d.elevationZ, camX, camY, w, h)
          val dScale = perspectiveScaleForWorld(d.x, d.y, camX, camY, w, h)
          if (pos.x < -30f * resScale || pos.x > w + 30f * resScale || pos.y < -30f * resScale || pos.y > h + 30f * resScale) continue
          val dCol = when (d.kind) {
            ArenaDropKind.NUKE -> palette.playerAccent
            ArenaDropKind.INSTA_KILL -> palette.dropHazard
            ArenaDropKind.MAX_ARMOR -> palette.safeExfil
            ArenaDropKind.DOUBLE_ESSENCE -> palette.dropBuff
            ArenaDropKind.AEGIS_RING -> Color(0xFF38BDF8)
            ArenaDropKind.FATE_BLESSING -> Color(0xFFFFAB40)
            ArenaDropKind.EPOCH_SURGE -> Color(0xFF69F0AE)
          }
          if (glowOn) drawCircle(dCol.copy(alpha = 0.24f + pulse * 0.18f), radius = 18f * dScale, center = pos)
          drawCircle(dCol, radius = (if (highContrast) 12f else 10f) * dScale, center = pos, style = Stroke(width = 3f * resScale))
          drawCircle(Color.White, radius = 4f * dScale, center = pos)
        }

        // Random Mystery Wonder Weapon Pickups (scaled by Rarity)
        for (i in 0 until sim.wonderPickups.size) {
          val wp = sim.wonderPickups.getOrNull(i) ?: continue
          if (isBehindFirstPersonCamera(wp.x, wp.y, camX, camY)) continue
          val pos = worldToPerspectiveScreen(wp.x, wp.y, camX, camY, w, h)
          val wpScale = perspectiveScaleForWorld(wp.x, wp.y, camX, camY, w, h)
          if (pos.x < -30f * resScale || pos.x > w + 30f * resScale || pos.y < -30f * resScale || pos.y > h + 30f * resScale) continue
          val rCol = Color(wp.rarity.colorHex)
          val wCol = Color(wp.kind.accentHex)
          val boxHalf = 11f * wpScale
          if (glowOn) drawCircle(rCol.copy(alpha = 0.28f + pulse * 0.22f), radius = 22f * wpScale, center = pos)
          drawRect(color = Color(0xFF0A1222), topLeft = Offset(pos.x - boxHalf, pos.y - boxHalf), size = Size(boxHalf * 2f, boxHalf * 2f))
          drawRect(color = rCol, topLeft = Offset(pos.x - boxHalf, pos.y - boxHalf), size = Size(boxHalf * 2f, boxHalf * 2f), style = Stroke(width = 3f * resScale))
          drawCircle(wCol, radius = 4.5f * wpScale, center = pos)
        }

        // Random Non-Wonder Weapon Pickups (scaled by Rarity)
        for (i in 0 until sim.weaponPickups.size) {
          val wpnPk = sim.weaponPickups.getOrNull(i) ?: continue
          if (isBehindFirstPersonCamera(wpnPk.x, wpnPk.y, camX, camY)) continue
          val pos = worldToPerspectiveScreen(wpnPk.x, wpnPk.y, camX, camY, w, h)
          val wpScale = perspectiveScaleForWorld(wpnPk.x, wpnPk.y, camX, camY, w, h)
          if (pos.x < -30f * resScale || pos.x > w + 30f * resScale || pos.y < -30f * resScale || pos.y > h + 30f * resScale) continue
          val rCol = Color(wpnPk.rarity.colorHex)
          val boxHalf = 10f * wpScale
          if (glowOn) drawCircle(rCol.copy(alpha = 0.28f + pulse * 0.22f), radius = 20f * wpScale, center = pos)
          drawRect(color = Color(0xFF0F172A), topLeft = Offset(pos.x - boxHalf, pos.y - boxHalf), size = Size(boxHalf * 2f, boxHalf * 2f))
          drawRect(color = rCol, topLeft = Offset(pos.x - boxHalf, pos.y - boxHalf), size = Size(boxHalf * 2f, boxHalf * 2f), style = Stroke(width = 2.6f * resScale))
          drawCircle(Color.White, radius = 3.5f * wpScale, center = pos)
        }

        if (sim.pulseRingRadius > 0f && !settings.reduceFlashes && sim.hudCameraPerspective != CameraPerspective.FIRST_PERSON) {
          val pCenter = world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)
          val pR = sim.pulseRingRadius * worldAxis * perspectiveScaleForWorld(sim.playerX, sim.playerY, camX, camY)
          if (pR.isFinite() && pR > 0f && pCenter.x.isFinite() && pCenter.y.isFinite()) {
            drawOval(
              color = palette.playerAccent.copy(alpha = 0.65f),
              topLeft = Offset(pCenter.x - pR, pCenter.y - pR * 0.78f),
              size = Size(pR * 2f, pR * 1.56f),
              style = Stroke(width = 7f * resScale),
            )
          }
        }

        // Arcs (near-plane clipped!)
        for (i in 0 until sim.arcs.size) {
          val arc = sim.arcs.getOrNull(i) ?: continue
          val a = (arc.life / 18f).coerceIn(0f, 1f)
          val clipped = clipSegmentToNearPlane(arc.x1, arc.y1, arc.x2, arc.y2, camX, camY) ?: continue
          val p1 = worldToPerspectiveScreen(clipped.first.x, clipped.first.y, camX, camY, w, h)
          val p2 = worldToPerspectiveScreen(clipped.second.x, clipped.second.y, camX, camY, w, h)
          if (glowOn) {
            drawLine(color = arc.color.copy(alpha = a * 0.78f), start = p1, end = p2, strokeWidth = 6f * a * resScale, cap = StrokeCap.Round)
          }
          drawLine(color = Color.White.copy(alpha = a), start = p1, end = p2, strokeWidth = 2.5f * resScale, cap = StrokeCap.Round)
        }

        // Projectiles
        for (i in 0 until sim.bolts.size) {
          val b = sim.bolts.getOrNull(i) ?: continue
          val bScale = perspectiveScaleForWorld(b.x, b.y, camX, camY, w, h)
          if (b.isEnemyShot) {
            if (isBehindFirstPersonCamera(b.x, b.y, camX, camY)) continue
            val head = world3dToScreen(b.x, b.y, b.elevationZ, camX, camY, w, h)
            if (head.x < -30f * resScale || head.x > w + 30f * resScale || head.y < -30f * resScale || head.y > h + 30f * resScale) continue
            val eShotCol = if (b.isMirroredElemental) b.damageType.color else palette.enemyShot
            if (glowOn) drawCircle(eShotCol.copy(alpha = 0.50f), radius = 11.5f * bScale, center = head)
            drawCircle(eShotCol, radius = (if (highContrast) 7.5f else 5.5f) * bScale, center = head)
            if (b.isMirroredElemental) {
              drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.4f * bScale, center = head)
            }
          } else {
            val seg = clipSegmentToNearPlane(b.x - b.vx * 2.2f, b.y - b.vy * 2.2f, b.x, b.y, camX, camY) ?: continue
            val tail = world3dToScreen(seg.first.x, seg.first.y, b.elevationZ, camX, camY, w, h)
            val head = world3dToScreen(seg.second.x, seg.second.y, b.elevationZ, camX, camY, w, h)
            if (head.x < -40f * resScale || head.x > w + 40f * resScale || head.y < -40f * resScale || head.y > h + 40f * resScale) continue
            val boltCol = if (settings.colorBlindMode == ColorBlindMode.NONE) b.color else palette.playerAccent
            if (glowOn) {
              drawLine(boltCol.copy(alpha = 0.58f), tail, head, strokeWidth = (if (b.isSupercharged) 10f else 6.5f) * bScale, cap = StrokeCap.Round)
            }
            drawLine(Color.White, tail, head, strokeWidth = 3f * bScale, cap = StrokeCap.Round)
          }
        }

        // Impact Sparks
        if (settings.particleDensity != ParticleDensity.OFF) {
          for (i in 0 until sim.sparks.size) {
            val sp = sim.sparks.getOrNull(i) ?: continue
            if (isBehindFirstPersonCamera(sp.x, sp.y, camX, camY)) continue
            val spPos = worldToPerspectiveScreen(sp.x, sp.y, camX, camY, w, h)
            val spScale = perspectiveScaleForWorld(sp.x, sp.y, camX, camY, w, h)
            val r = (sp.maxLife - sp.life).coerceAtLeast(3f) * 1.8f * spScale
            if (!r.isFinite() || r <= 0f || !spPos.x.isFinite() || !spPos.y.isFinite()) continue
            drawCircle(
              color = sp.color.copy(alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)),
              radius = r,
              center = spPos,
              style = Stroke(width = 2.5f * resScale),
            )
          }
        }

        // Animated Lore & Original Hostiles & Bosses with 2.5D depth scaling
        val overrideEnemyCol = if (settings.colorBlindMode != ColorBlindMode.NONE || highContrast) palette.hostile else null
        for (i in 0 until sim.hostiles.size) {
          val e = sim.hostiles.getOrNull(i) ?: continue
          if (isBehindFirstPersonCamera(e.x, e.y, camX, camY)) continue
          val ePos = world3dToScreen(e.x, e.y, e.elevationZ, camX, camY, w, h)
          if (ePos.x < -130f * resScale || ePos.x > w + 130f * resScale || ePos.y < -130f * resScale || ePos.y > h + 130f * resScale) continue
          val eScale = perspectiveScaleForWorld(e.x, e.y, camX, camY, w, h)
          drawArenaHostile(
            center = ePos,
            worldId = world.id,
            isElite = e.isElite,
            stasisActive = sim.stasisTicks > 0f,
            hp = e.hp,
            maxHp = e.maxHp,
            animPhase = sim.animRad(0.14f, i.toFloat()),
            archetype = e.archetype,
            isBoss = e.isBoss,
            reduceMotion = settings.reduceMotion,
            highContrast = highContrast,
            dynamicGlow = glowOn,
            overrideColor = if (e.isBoss && overrideEnemyCol != null) palette.boss else overrideEnemyCol,
            scale = eScale,
            armor = e.armor,
            maxArmor = e.maxArmor,
            immuneColors = e.immuneTypes.map { it.color },
          )
        }

        // AI Lobby Bot Combatants
        for (i in 0 until sim.arenaBots.size) {
          val bot = sim.arenaBots.getOrNull(i) ?: continue
          if (bot.hp <= 0) continue
          if (isBehindFirstPersonCamera(bot.x, bot.y, camX, camY)) continue
          val botOrigin = world3dToScreen(bot.x, bot.y, bot.elevationZ, camX, camY, w, h)
          if (botOrigin.x < -50f * resScale || botOrigin.x > w + 50f * resScale || botOrigin.y < -50f * resScale || botOrigin.y > h + 50f * resScale) continue
          val botScale = perspectiveScaleForWorld(bot.x, bot.y, camX, camY, w, h)
          val botRingCol = if (bot.isAllied) palette.safeExfil else palette.dropBuff
          drawOval(
            color = botRingCol.copy(alpha = 0.72f),
            topLeft = Offset(botOrigin.x - 20f * botScale, botOrigin.y - 12f * botScale),
            size = Size(40f * botScale, 24f * botScale),
            style = Stroke(width = 2.4f * resScale),
          )
          val botSkel = RigEvaluator.evaluate(
            origin = botOrigin,
            scalePx = 68f * botScale,
            poseAngles = UniverseCatalog.defaultPoseMap(),
            clip = if (settings.reduceMotion) "idle" else "sprint",
            frame = if (settings.reduceMotion) 0f else (sim.botAnimFrame + i * 11f),
            ikEnabled = true,
            animationSpeedMultiplier = 1.0f,
          )
          drawRigCharacter(
            skeleton = botSkel,
            archetype = bot.archetype,
            primaryColor = bot.color,
            secondaryColor = botRingCol,
            showBonesOverlay = false,
            capePathScratch = capePathScratch,
            torsoPathScratch = torsoPathScratch,
            packTier = 1,
            isDashing = false,
            dynamicGlow = glowOn,
            highContrast = highContrast,
            cloakOverride = false,
          )
        }

        // Aim Reticle
        val opticCol = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) {
          sim.loadout.tracerColor
        } else palette.playerAccent
        if (sim.hudCameraPerspective == CameraPerspective.FIRST_PERSON && !sim.touchAimActive) {
          val ch = Offset(w * 0.5f, h * activeHorizonRatio())
          val gap = 5f * resScale
          val tickLen = 8f * resScale
          drawLine(opticCol.copy(alpha = 0.90f), Offset(ch.x - gap - tickLen, ch.y), Offset(ch.x - gap, ch.y), strokeWidth = 2.2f * resScale, cap = StrokeCap.Round)
          drawLine(opticCol.copy(alpha = 0.90f), Offset(ch.x + gap, ch.y), Offset(ch.x + gap + tickLen, ch.y), strokeWidth = 2.2f * resScale, cap = StrokeCap.Round)
          drawLine(opticCol.copy(alpha = 0.90f), Offset(ch.x, ch.y - gap - tickLen), Offset(ch.x, ch.y - gap), strokeWidth = 2.2f * resScale, cap = StrokeCap.Round)
          drawLine(opticCol.copy(alpha = 0.90f), Offset(ch.x, ch.y + gap), Offset(ch.x, ch.y + gap + tickLen), strokeWidth = 2.2f * resScale, cap = StrokeCap.Round)
          drawCircle(Color.White.copy(alpha = 0.95f), radius = 2.2f * resScale, center = ch)
        } else {
          val retWx = if (sim.touchAimActive) sim.touchAimX else sim.playerX + sim.aimX * 0.28f
          val retWy = if (sim.touchAimActive) sim.touchAimY else sim.playerY + sim.aimY * 0.28f
          if (!isBehindFirstPersonCamera(retWx, retWy, camX, camY)) {
            val retPos = worldToPerspectiveScreen(retWx, retWy, camX, camY, w, h)
            drawCircle(opticCol.copy(alpha = 0.85f), radius = 10f * resScale, center = retPos, style = Stroke(width = 2.4f * resScale))
            drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.5f * resScale, center = retPos)
          }
        }

        // Draw deployed 2.5D vehicle independently at its own world coordinates (or under pilot when driving)
        drawDeployedWorldVehicle(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        // Draw protection aura, orbitals, and autonomous wingman/companions
        drawPlayerProtectionAndCompanions(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        // Draw Tom, Felix, and Jeffery Healing Cat Companions
        drawActiveHealingCats(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        // Draw Rocxie and Trixie Guardian Dog Companions
        drawActiveDogCompanions(
          sim = sim,
          camX = camX,
          camY = camY,
          glowOn = glowOn,
          pulse = pulse,
        )

        // Player Character with Active Outfit & Rig
        val isMoving = (sim.joyDx * sim.joyDx + sim.joyDy * sim.joyDy) > 0.0064f ||
          (sim.playerVelX * sim.playerVelX + sim.playerVelY * sim.playerVelY) > 0.00008f
        val playerClip = when {
          settings.reduceMotion -> "idle"
          sim.hudInVehicle -> "idle"
          sim.isClimbing || sim.climbAnimTicks > 0f -> "climb"
          sim.meleeCd > 22f || sim.hudSliding -> "lunge"
          sim.isFlying -> "fly"
          sim.isGliding -> "glide"
          !sim.isGrounded -> "jump"
          sim.dashInvulnTicks > 12f -> "vault"
          sim.pulseRingRadius in 0.001f..0.22f || sim.magicWaveRadius in 0.001f..0.30f -> "slam"
          sim.hudSprinting -> "sprint"
          isMoving -> "run"
          else -> activeRig?.activeClip?.takeIf { it !in setOf("sprint", "run", "climb", "fly", "glide", "jump") } ?: "idle"
        }
        val rawPlayerScreen = world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)
        val playerPerspScale = perspectiveScaleForWorld(sim.playerX, sim.playerY, camX, camY, w, h)
        val playerScreen = when {
          sim.hudInVehicle -> Offset(rawPlayerScreen.x, rawPlayerScreen.y - 10f * playerPerspScale)
          sim.hudSliding -> Offset(rawPlayerScreen.x, rawPlayerScreen.y + 8f * playerPerspScale)
          else -> rawPlayerScreen
        }
        if (sim.hudSliding && !sim.hudInVehicle) {
          for (si in -1..1) {
            val sx = playerScreen.x + si * 10f * playerPerspScale
            val sy = playerScreen.y + 6f * playerPerspScale
            drawLine(
              color = Color(0xFF00E5FF).copy(alpha = 0.65f),
              start = Offset(sx, sy),
              end = Offset(sx - sim.aimX * 34f * playerPerspScale, sy - sim.aimY * 22f * playerPerspScale),
              strokeWidth = 3f * resScale,
              cap = StrokeCap.Round,
            )
          }
        }
        val skel = RigEvaluator.evaluate(
          origin = playerScreen,
          scalePx = (if (sim.hudInVehicle) 66f else if (sim.hudSliding) 70f else 88f) * (activeRig?.rigScale?.toFloat() ?: 1f) * playerPerspScale,
          poseAngles = activeRig?.poseAngles ?: UniverseCatalog.defaultPoseMap(),
          clip = playerClip,
          frame = if (settings.reduceMotion) 0f else sim.frameTick,
          ikEnabled = activeRig?.ikEnabled ?: true,
          animationSpeedMultiplier = 1.0f,
        )
        val visorHex = ProgressionCatalog.visorStyles
          .firstOrNull { it.first == progression.characterCustom.visorStyleId }
          ?.second ?: activeOutfit.visorHex
        val customPrimary = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) {
          Color(activeOutfit.primaryHex)
        } else palette.playerAccent
        val customSecondary = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) {
          Color(activeOutfit.secondaryHex)
        } else palette.playerSecondary
        val activeSpecialEd = listOf(
          sim.loadout.weaponSpecialEdition,
          sim.loadout.meleeSpecialEdition,
          sim.loadout.outfitSpecialEdition,
        ).firstOrNull { it.id != "standard" }
        val specialEdAccentColor = activeSpecialEd?.let { Color(it.accentHex) }
        val meleeSlashUiColor = Color(sim.loadout.meleeCustom.slashColorHex)
        val meleeSwingActive = sim.meleeCd > (sim.loadout.meleeSpec.swingCadenceTicks * 0.45f)
        if (sim.hudCameraPerspective == CameraPerspective.FIRST_PERSON) {
          drawFirstPersonViewmodel(
            sim = sim,
            primaryColor = customPrimary,
            secondaryColor = customSecondary,
            visorColor = Color(visorHex),
            tracerColor = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) sim.loadout.tracerColor else palette.playerAccent,
            pulse = pulse,
            glowOn = glowOn,
            activeWeaponId = sim.equippedWeaponIds.getOrNull(sim.activeWeaponIndex) ?: progression.weaponCustom.equippedWeaponId,
            activeWonder = sim.activeWonderWeapon,
            outfitId = activeOutfit.id,
            camoId = progression.weaponCustom.camoId,
            opticId = progression.weaponCustom.opticId,
            muzzleId = progression.weaponCustom.muzzleId,
            activeMeleeSpec = sim.loadout.meleeSpec,
            meleeSlashColor = meleeSlashUiColor,
            specialEditionAccent = specialEdAccentColor,
          )
        } else {
          drawRigCharacter(
            skeleton = skel,
            archetype = activeOutfit.rigArchetype.ifBlank { activeRig?.archetype ?: "operator" },
            primaryColor = customPrimary,
            secondaryColor = customSecondary,
            showBonesOverlay = false,
            capePathScratch = capePathScratch,
            torsoPathScratch = torsoPathScratch,
            packTier = sim.hudPackTier,
            isDashing = sim.dashInvulnTicks > 0f,
            dynamicGlow = glowOn,
            highContrast = highContrast,
            cloakOverride = activeOutfit.cloakEnabled,
            visorColorOverride = if (settings.colorBlindMode == ColorBlindMode.NONE && !highContrast) Color(visorHex) else null,
            auraTrailId = activeOutfit.auraId,
            outfitId = activeOutfit.id,
            weaponId = sim.equippedWeaponIds.getOrNull(sim.activeWeaponIndex) ?: progression.weaponCustom.equippedWeaponId,
            wonderKind = sim.activeWonderWeapon,
            specialEditionAccent = specialEdAccentColor,
            meleeArchetypeTag = sim.loadout.meleeSpec.archetypeTag,
            meleeSlashColor = meleeSlashUiColor,
            meleeSwingActive = meleeSwingActive,
          )
        }

        // Secondary Live Multi-Camera PiP Viewport (CAM 2 Drone or Chase Angle)
        if (sim.hudMultiCamPipEnabled && !settings.simplifiedHud) {
          drawMultiCamPipViewport(
            sim = sim,
            primaryCamX = camX,
            primaryCamY = camY,
            accentColor = palette.playerAccent,
            hostileColor = palette.hostile,
            allyColor = palette.safeExfil,
            glowOn = glowOn,
            pulse = pulse,
          )
        }

        // Player-Centered 24x24 Bordered Multi-Section Mini-Radar (Camera-rotated in 1P/3P, North-up with look cone in Top-Down)
        if (settings.showMiniRadar && !settings.simplifiedHud) {
          val radarR = (44f * resScale).coerceIn(34f, 88f)
          val radarCenter = Offset(w - radarR - 12f * resScale, radarR + 12f * resScale)
          val radarScope = 8.5f
          val rotateRadar = sim.hudCameraPerspective != CameraPerspective.TOP_DOWN
          val radarYaw = sim.effectiveCameraYawRad()
          val cosRY = cos(radarYaw)
          val sinRY = sin(radarYaw)

          drawCircle(Color(0xD2080D1A), radius = radarR, center = radarCenter)
          drawCircle(
            color = (if (sim.hudInOuterFrontier) Color(0xFFE040FB) else palette.playerAccent).copy(alpha = 0.85f),
            radius = radarR,
            center = radarCenter,
            style = Stroke(width = 2.2f * resScale),
          )
          fun plotRadarUnbounded(wx: Float, wy: Float): Offset {
            val dx = (wx - sim.playerX) / radarScope
            val dy = (wy - sim.playerY) / radarScope
            return if (rotateRadar) {
              val right = -dx * sinRY + dy * cosRY
              val fwd = dx * cosRY + dy * sinRY
              Offset(radarCenter.x + right * radarR, radarCenter.y - fwd * radarR)
            } else {
              Offset(radarCenter.x + dx * radarR, radarCenter.y + dy * radarR)
            }
          }
          fun plotRadar(wx: Float, wy: Float): Offset? {
            val dx = (wx - sim.playerX) / radarScope
            val dy = (wy - sim.playerY) / radarScope
            if (dx * dx + dy * dy > 0.92f) return null
            return if (rotateRadar) {
              val right = -dx * sinRY + dy * cosRY
              val fwd = dx * cosRY + dy * sinRY
              Offset(radarCenter.x + right * radarR, radarCenter.y - fwd * radarR)
            } else {
              Offset(radarCenter.x + dx * radarR, radarCenter.y + dy * radarR)
            }
          }

          val radarClip = Path().apply {
            addOval(Rect(radarCenter.x - radarR * 0.96f, radarCenter.y - radarR * 0.96f, radarCenter.x + radarR * 0.96f, radarCenter.y + radarR * 0.96f))
          }
          val rScale = radarR / 44f
          clipPath(radarClip) {
            // Forward FOV Look Cone (pointing UP in 1P/3P, or along camera yaw in Top-Down)
            val coneAng = if (rotateRadar) -PI.toFloat() * 0.5f else radarYaw
            val coneLen = radarR * 0.72f
            val conePath = Path().apply {
              moveTo(radarCenter.x, radarCenter.y)
              lineTo(radarCenter.x + cos(coneAng - 0.44f) * coneLen, radarCenter.y + sin(coneAng - 0.44f) * coneLen)
              lineTo(radarCenter.x + cos(coneAng + 0.44f) * coneLen, radarCenter.y + sin(coneAng + 0.44f) * coneLen)
              close()
            }
            drawPath(conePath, color = palette.playerAccent.copy(alpha = 0.22f))

            // Draw section borders on radar (properly rotated in 1P/3P!)
            for (div in floatArrayOf(0f, 8.0f, 16.0f, ARENA_WORLD_SIZE)) {
              val isOuter = div == 0f || div == ARENA_WORLD_SIZE
              val lineCol = if (isOuter) Color(0xFFE040FB).copy(alpha = 0.72f) else Color(0xFF40C4FF).copy(alpha = 0.45f)
              val lineW = (if (isOuter) 1.8f else 1f) * resScale
              drawLine(lineCol, plotRadarUnbounded(div, 0f), plotRadarUnbounded(div, ARENA_WORLD_SIZE), strokeWidth = lineW)
              drawLine(lineCol, plotRadarUnbounded(0f, div), plotRadarUnbounded(ARENA_WORLD_SIZE, div), strokeWidth = lineW)
            }

            drawMiniRadarStructureBackground(
              sim = sim,
              radarCenter = radarCenter,
              radarR = radarR,
              radarScope = radarScope,
              rScale = rScale,
              radarPolyPath = radarPolyPath,
              semiMapWaypoint = semiMapWaypoint,
              plotUnbounded = ::plotRadarUnbounded,
              plotBounded = ::plotRadar,
            )
            val curActiveVehSpec = sim.activeVehicleSpec
            if (curActiveVehSpec != null && !sim.hudInVehicle) {
              plotRadar(sim.vehicleX, sim.vehicleY)?.let { vPt ->
                val vCol = Color(curActiveVehSpec.accentHex)
                drawCircle(vCol, radius = 3.2f * rScale, center = vPt)
                drawCircle(Color.White, radius = 3.2f * rScale, center = vPt, style = Stroke(width = 1.2f * rScale))
              }
            }
            for (pvi in 0 until sim.worldParkedVehicles.size) {
              val pv = sim.worldParkedVehicles.getOrNull(pvi) ?: continue
              plotRadar(pv.x, pv.y)?.let { pvPt ->
                drawRect(Color(pv.spec.accentHex), topLeft = Offset(pvPt.x - 2f * rScale, pvPt.y - 2f * rScale), size = Size(4f * rScale, 4f * rScale))
              }
            }
            for (tui in 0 until sim.transitUnits.size) {
              val tu = sim.transitUnits.getOrNull(tui) ?: continue
              plotRadar(tu.currentX(), tu.currentY())?.let { tPt ->
                drawCircle(tu.accentColor, radius = 3.0f * rScale, center = tPt)
              }
            }
            for (ti in 0 until sim.defenseTurrets.size) {
              val t = sim.defenseTurrets.getOrNull(ti) ?: continue
              plotRadar(t.x, t.y)?.let { tPt ->
                drawCircle(t.accentColor, radius = 1.9f * rScale, center = tPt)
              }
            }
            for (ci in 0 until sim.restCamps.size) {
              val camp = sim.restCamps.getOrNull(ci) ?: continue
              plotRadar(camp.x, camp.y)?.let { pt ->
                drawCircle(Color(0xFF00E676), radius = 3f * rScale, center = pt, style = Stroke(width = 1.6f * rScale))
              }
            }
            for (si in 0 until sim.worldStations.size) {
              val st = sim.worldStations.getOrNull(si) ?: continue
              plotRadar(st.x, st.y)?.let { pt ->
                val rad = if (st.kind == ArenaStationKind.MYSTERY_BOX) 3.0f * rScale else 2.3f * rScale
                drawCircle(st.kind.color, radius = rad, center = pt)
              }
            }
            for (ci in 0 until sim.controlZones.size) {
              val cz = sim.controlZones.getOrNull(ci) ?: continue
              if (mode.id == "mp_hardpoint" && !cz.isActiveHardpoint) continue
              plotRadar(cz.x, cz.y)?.let { pt ->
                val zCol = when {
                  cz.ownerTeam > 0 -> Color(0xFF00E5FF)
                  cz.ownerTeam < 0 -> Color(0xFFFF3D71)
                  else -> Color(0xFFFFD54F)
                }
                drawCircle(zCol, radius = 3.4f * rScale, center = pt, style = Stroke(width = 1.6f * rScale))
              }
            }
            for (ti in 0 until sim.teleporters.size) {
              val tp = sim.teleporters.getOrNull(ti) ?: continue
              plotRadar(tp.x, tp.y)?.let { pt ->
                drawCircle(tp.accentColor, radius = 2.2f * rScale, center = pt)
              }
            }
            for (pi in 0 until sim.portals.size) {
              val pr = sim.portals.getOrNull(pi) ?: continue
              plotRadar(pr.x, pr.y)?.let { pt ->
                drawCircle(Color(0xFFE040FB), radius = 2.6f * rScale, center = pt, style = Stroke(width = 1.4f * rScale))
              }
            }
            for (li in 0 until sim.lootCrates.size) {
              val cr = sim.lootCrates.getOrNull(li) ?: continue
              if (!cr.opened) {
                plotRadar(cr.x, cr.y)?.let { pt ->
                  drawCircle(Color(cr.rarity.colorHex), radius = 2.2f * rScale, center = pt)
                }
              }
            }
            for (ei in 0 until sim.catEasterEggs.size) {
              val cat = sim.catEasterEggs.getOrNull(ei) ?: continue
              if (!cat.found) {
                plotRadar(cat.x, cat.y)?.let { pt ->
                  drawCircle(Color(0xFFFFD54F), radius = 2.4f * rScale, center = pt)
                }
              }
            }
            for (di in 0 until sim.dogEasterEggs.size) {
              val dog = sim.dogEasterEggs.getOrNull(di) ?: continue
              if (!dog.found) {
                plotRadar(dog.x, dog.y)?.let { pt ->
                  drawCircle(Color(0xFFFFAB40), radius = 2.4f * rScale, center = pt)
                }
              }
            }
            for (ri in 0 until sim.drawingEasterEggs.size) {
              val dr = sim.drawingEasterEggs.getOrNull(ri) ?: continue
              if (!dr.found) {
                plotRadar(dr.x, dr.y)?.let { pt ->
                  drawCircle(dr.accentColor, radius = 2.6f * rScale, center = pt)
                }
              }
            }
            for (i in 0 until sim.hostiles.size) {
              val e = sim.hostiles.getOrNull(i) ?: continue
              plotRadar(e.x, e.y)?.let { pt ->
                drawCircle(
                  color = if (e.isBoss) palette.boss else palette.hostile,
                  radius = (if (e.isBoss) 3.8f else 2.2f) * rScale,
                  center = pt,
                )
              }
            }
            drawCircle(palette.radarPlayer, radius = 3.8f * rScale, center = radarCenter)
          }
          // North compass marker pip along the Mini-Radar perimeter
          val northDir = if (rotateRadar) (-PI.toFloat() * 0.5f - radarYaw - PI.toFloat() * 0.5f) else -PI.toFloat() * 0.5f
          val northPip = Offset(radarCenter.x + cos(northDir) * radarR, radarCenter.y + sin(northDir) * radarR)
          drawCircle(Color(0xFFFFD54F), radius = 3.0f * rScale, center = northPip)
        }

        if (sim.damageFlashTicks > 0f && !settings.reduceFlashes) {
          drawRect(color = palette.enemyShot.copy(alpha = 0.35f), topLeft = Offset.Zero, size = Size(w, h), style = Stroke(width = 22f * resScale))
        }
        } catch (t: Throwable) {
          android.util.Log.e("ArenaCanvas", "draw error", t)
        }
      }

      // Active In-Game Squad & Loadout Icons HUD Overlay (Always visible during gameplay)
      Surface(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .testTag("active_squad_loadout_icons_hud"),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xCC070D1A),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WeaponGlyphIcon(
            weaponId = sim.loadout.weaponSpec.id,
            accentColor = sim.loadout.tracerColor,
            modifier = Modifier.size(24.dp),
            isWonder = sim.hudActiveWonder != null,
          )
          PackAPunchGlyphIcon(
            accentColor = if (sim.hudPackTier >= com.example.data.model.PowerTier.MAX_TIER) Color(0xFF00E5FF) else Color(0xFFE040FB),
            modifier = Modifier.size(20.dp),
          )
          val activeSpell = MultiverseSystemsCatalog.spellById(sim.hudActiveSpellId)
          AbilityGlyphIcon(
            abilityId = activeSpell.id,
            accentColor = Color(activeSpell.colorHex),
            modifier = Modifier.size(22.dp),
          )
          ElementalPrismGlyphIcon(
            accentColor = sim.hudActiveDamageType.color,
            modifier = Modifier.size(18.dp),
          )
          val canvasLethal = sim.equippedLethalItem
          EquipmentGlyphIcon(
            equipmentId = canvasLethal.id,
            slotType = EquipmentSlotType.LETHAL,
            accentColor = Color(canvasLethal.defaultColorHex),
            modifier = Modifier.size(20.dp),
          )
          val canvasTactical = sim.equippedTacticalItem
          EquipmentGlyphIcon(
            equipmentId = canvasTactical.id,
            slotType = EquipmentSlotType.TACTICAL,
            accentColor = Color(canvasTactical.defaultColorHex),
            modifier = Modifier.size(20.dp),
          )
          sim.activeHudPerks().take(6).forEach { perk ->
            PerkGlyphIcon(
              perkId = perk.id,
              isBottle = perk.isBottle,
              accentColor = perk.color,
              modifier = Modifier.size(22.dp),
            )
          }
          val activeDogs = DogCompanionCatalog.dogs.filter { spec -> sim.activeDogCompanions.any { it.spec.id == spec.id } }
          activeDogs.forEach { dog ->
            DogCompanionVectorPortrait(
              spec = dog,
              modifier = Modifier.size(24.dp),
            )
          }
          val activeCats = HealingCatCatalog.cats.filter { spec -> sim.activeHealingCats.any { it.spec.id == spec.id } }
          activeCats.forEach { cat ->
            HealingCatVectorPortrait(
              spec = cat,
              modifier = Modifier.size(24.dp),
            )
          }
        }
      }

      // Boss Health Banner & Action Callouts
      Column(
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val bossName = sim.hudBossName
        if (bossName != null) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xE81A0812),
            modifier = Modifier.border(1.5.dp, palette.hostile, RoundedCornerShape(10.dp)).testTag("arena_boss_banner"),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(bossName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.hostile)
                sim.hudBossImmuneSummary?.let { imm ->
                  Text(
                    text = "IMMUNE:$imm",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD54F),
                    modifier = Modifier.testTag("arena_boss_immune_badge"),
                  )
                }
              }
              val bossArmor = if (sim.hudBossArmorRatio.isFinite()) sim.hudBossArmorRatio.coerceIn(0f, 1f) else 0f
              val bossHp = if (sim.hudBossHpRatio.isFinite()) sim.hudBossHpRatio.coerceIn(0f, 1f) else 0f
              if (bossArmor > 0f) {
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                  progress = { bossArmor },
                  color = Color(0xFFB0BEC5),
                  trackColor = Color(0xFF1A2538),
                  modifier = Modifier.width(190.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                )
              }
              Spacer(Modifier.height(3.dp))
              LinearProgressIndicator(
                progress = { bossHp },
                color = palette.hostile,
                trackColor = Color(0xFF2B121B),
                modifier = Modifier.width(190.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
              )
            }
          }
        }

        if (settings.alwaysShowActionCues && (sim.hudCallout != null || mode.id == "dmz" || sim.hudShield < sim.loadout.maxShield / 3)) {
          val captionText = sim.hudCallout ?: when {
            sim.hudShield < sim.loadout.maxShield / 3 -> "LOW SHIELD — TAP SURGE / TACTICAL / DASH!"
            mode.id == "dmz" && sim.hudIntelCollected >= 3 -> "EXFIL READY — Reach Northern Beacon!"
            mode.id == "dmz" -> "DMZ Intel Cores: ${sim.hudIntelCollected} / 3"
            else -> ""
          }
          if (captionText.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = hudSurfaceBg,
              modifier = Modifier.border(1.dp, palette.playerAccent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
            ) {
              Text(
                text = captionText,
                style = MaterialTheme.typography.labelMedium,
                color = if (sim.hudOverdriveActive || sim.hudIntelCollected >= 3) palette.safeExfil else palette.playerAccent,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // Tap Mini-Radar in top-right corner to toggle the Translucent Semi Map
      if (settings.showMiniRadar && !settings.simplifiedHud && !sim.hudRunEnded) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(4.dp)
            .size(92.dp)
            .clip(CircleShape)
            .clickable {
              triggerHaptic()
              showSemiMap = !showSemiMap
            }
            .testTag("arena_radar_tap_target"),
        )
      }

      if (showSemiMap && !sim.hudRunEnded) {
        ArenaSemiMapOverlay(
          sim = sim,
          accentColor = palette.playerAccent,
          hostileColor = palette.hostile,
          bossColor = palette.boss,
          safeExfilColor = palette.safeExfil,
          semiMapZoomed = semiMapZoomed,
          waypoint = semiMapWaypoint,
          onToggleZoom = {
            triggerHaptic()
            semiMapZoomed = !semiMapZoomed
          },
          onSetWaypoint = { wp ->
            triggerHaptic()
            semiMapWaypoint = wp
          },
          onClose = { showSemiMap = false },
          modifier = Modifier.align(Alignment.Center),
        )
      }

      val nearbyPrompt = sim.hudNearbyPrompt
      if (nearbyPrompt != null && !sim.hudRunEnded) {
        Surface(
          onClick = {
            triggerHaptic()
            sim.interactNearestWorldObject()
          },
          shape = RoundedCornerShape(14.dp),
          color = Color(0xE6FFD54F),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = if (mode.id == "sandbox") 64.dp else 10.dp)
            .heightIn(min = 48.dp)
            .border(1.5.dp, Color.Black.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .testTag("arena_context_interact_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(AppIcons.Bolt, contentDescription = "Interact", tint = Color.Black, modifier = Modifier.size(18.dp))
            Text(
              text = "TAP: $nearbyPrompt",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = Color.Black,
              maxLines = 1,
            )
          }
        }
      }

      if (mode.id == "sandbox" && !sim.hudRunEnded && !settings.simplifiedHud) {
        Row(
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(shape = RoundedCornerShape(10.dp), color = hudSurfaceBg) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedButton(
                onClick = { sim.spawnBossForWorld(sim.hudWave + 1L) },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(8.dp),
              ) { Text("+Boss", style = MaterialTheme.typography.labelSmall) }
              OutlinedButton(
                onClick = {
                  sim.hudPackTier = com.example.data.model.PowerTier.MAX_TIER
                  sim.maxPackTierReached = com.example.data.model.PowerTier.MAX_TIER
                  sim.manaCurrent = sim.manaMax
                  sim.hudMana = sim.manaMax
                  sim.postCallout("SANDBOX PACK TIER ${com.example.data.model.PowerTier.MAX_TIER} & FULL MANA!")
                },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(8.dp),
              ) { Text("Tier 60", style = MaterialTheme.typography.labelSmall) }
              OutlinedButton(
                onClick = { sim.triggerBaseDefenseRaid() },
                modifier = Modifier.height(48.dp).testTag("sandbox_base_raid_btn"),
                shape = RoundedCornerShape(8.dp),
              ) { Text("+Base Raid", style = MaterialTheme.typography.labelSmall) }
              OutlinedButton(
                onClick = { sim.spawnRandomWonderWeapon() },
                modifier = Modifier.height(48.dp).testTag("sandbox_spawn_wonder_btn"),
                shape = RoundedCornerShape(8.dp),
              ) { Text("+Wonder", style = MaterialTheme.typography.labelSmall) }
              OutlinedButton(
                onClick = {
                  sim.hudPendingDraftCount++
                  sim.rollInGameUpgradeDraft()
                  sim.postCallout("SANDBOX IN-GAME DRAFT TRIGGERED!")
                },
                modifier = Modifier.height(48.dp).testTag("sandbox_draft_btn"),
                shape = RoundedCornerShape(8.dp),
              ) { Text("+Draft", style = MaterialTheme.typography.labelSmall) }
              OutlinedButton(
                onClick = {
                  sim.powerCd = 0f
                  sim.interactCd = 0f
                  sim.consumableCd = 0f
                  sim.lethalCd = 0f
                  sim.tacticalCd = 0f
                  sim.magicCd = 0f
                  sim.spiritHealCd = 0f
                  sim.manaCurrent = sim.manaMax
                  sim.hudMana = sim.manaMax
                  sim.overdriveTicks = 300f
                  sim.postCallout("ALL COOLDOWNS & MANA RESET!")
                },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(8.dp),
              ) { Text("Reset CD", style = MaterialTheme.typography.labelSmall) }
            }
          }
        }
      }

      if ((sim.hudPendingDraftChoices.isNotEmpty() || sim.hudPendingDraftCount > 0) && !sim.hudRunEnded) {
        if (sim.hudPendingDraftChoices.isEmpty()) {
          sim.rollInGameUpgradeDraft()
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xEC08101E),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 10.dp, vertical = if (mode.id == "sandbox") 64.dp else 8.dp)
            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
            .testTag("arena_upgrade_draft_panel"),
        ) {
          Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "SURVIVAL LV.${sim.hudMatchLevel} DRAFT — PICK 1 BUFF (${sim.hudPendingDraftCount} READY)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD54F),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                  onClick = { sim.rerollInGameUpgradeDraft(costScore = if (sim.hudScore >= 50L) 50L else 0L) },
                  contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                  modifier = Modifier.height(32.dp),
                ) {
                  Text("🎲 Reroll", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F))
                }
                TextButton(
                  onClick = { sim.toggleAutoOpenXpModal() },
                  contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                  modifier = Modifier.height(32.dp).testTag("toggle_auto_modal_btn"),
                ) {
                  Text(if (sim.autoOpenXpModalOnLevelUp) "Auto: ON" else "Auto: OFF", style = MaterialTheme.typography.labelSmall, color = if (sim.autoOpenXpModalOnLevelUp) Color(0xFFFFD54F) else Color(0xFF90CAF9))
                }
                TextButton(
                  onClick = {
                    sim.openInGameXpMenu()
                    showFieldUpgradesDialog = true
                  },
                  contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                  modifier = Modifier.height(32.dp),
                ) {
                  Text("Open Menu", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF))
                }
              }
            }
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              sim.hudPendingDraftChoices.forEachIndexed { idx, spec ->
                val curRank = sim.inGameUpgradeRanks[spec.id] ?: 0
                val accent = Color(spec.accentHex)
                Surface(
                  onClick = {
                    triggerHaptic()
                    sim.selectInGameUpgrade(spec.id)
                  },
                  shape = RoundedCornerShape(10.dp),
                  color = accent.copy(alpha = 0.16f),
                  modifier = Modifier
                    .widthIn(min = 148.dp, max = 185.dp)
                    .heightIn(min = 48.dp)
                    .border(1.2.dp, accent, RoundedCornerShape(10.dp))
                    .testTag("arena_draft_pick_$idx"),
                ) {
                  Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${spec.category} • R${curRank + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
                    Text(spec.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    Text(spec.summary, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD0DCF0), maxLines = 2)
                  }
                }
              }
            }
          }
        }
      }

      if (sim.hudRunEnded) {
        Surface(
          color = Color(0xE6070A12),
          modifier = Modifier.fillMaxSize(),
        ) {
          ScrollbarColumnContainer(
            scrollState = rememberScrollState(),
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
          ) { scrollState ->
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = if (sim.hudExtractedSuccess) "EXFILTRATION COMPLETE" else "DEPLOYMENT ENDED",
                style = MaterialTheme.typography.displaySmall,
                color = if (sim.hudExtractedSuccess) palette.safeExfil else palette.playerAccent,
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = "Score: ${sim.hudScore} • Round ${sim.hudWave} • ${sim.hudElims} Elims • ${sim.buildingsExploredCount}/${sim.buildings.size} Buildings • +${sim.blastShardsEarned} Shards",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
              Spacer(Modifier.height(10.dp))
              PostMatchScoreboardSummaryCard(
                sim = sim,
                onOpenFullScoreboard = { showScoreboardDialog = true },
              )
              Spacer(Modifier.height(14.dp))
              Button(
                onClick = {
                  if (sim.markProgressionReported()) {
                    onRecordProgression(sim.buildProgressionReport())
                  }
                  onSaveMatchAndExit(
                    sim.hudScore,
                    sim.hudWave,
                    sim.hudElims,
                    sim.hudExtractedSuccess,
                    sim.elapsedTicks / 60L,
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp).testTag("save_match_result_btn"),
              ) {
                Text("Claim Essence & Save Run", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }

    // Bottom Compact Console/PC Multi-Action Controller Bar
    val controllerDeckBg = hudSurfaceBg.copy(
      alpha = (settings.hudOpacity * settings.controllerOpacity * 0.78f).coerceIn(0.24f, 0.88f)
    )
    Surface(
      color = controllerDeckBg,
      modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
      val cScale = settings.controllerScale.coerceIn(0.65f, 1.35f)
      val stickDiameter = (66f * settings.joystickScale * cScale).coerceIn(58f, 104f).dp
      val aimStickDiameter = (60f * settings.joystickScale * cScale).coerceIn(54f, 96f).dp
      val puckDiameter = (24f * settings.joystickScale * cScale).coerceIn(20f, 36f).dp
      val btnHeight = (48f * settings.buttonScale * cScale).coerceIn(44f, 84f).dp
      val btnMinWidth = (56f * settings.buttonScale * cScale).coerceIn(48f, 96f).dp
      val btnSpacing = settings.controllerSpacingDp.coerceIn(2, 10).dp
      val actionShape = when (settings.controllerButtonShape) {
        "gamepad_circle" -> CircleShape
        "tactical_hex" -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(10.dp)
      }
      var aimNormX by remember { mutableFloatStateOf(0f) }
      var aimNormY by remember { mutableFloatStateOf(0f) }
      val joyDensity = LocalDensity.current
      val aimPuckDiameter = puckDiameter * 0.9f
      val moveMaxTravelPx = with(joyDensity) { ((stickDiameter - puckDiameter) * 0.48f).coerceAtLeast(10.dp).toPx() }
      val aimMaxTravelPx = with(joyDensity) { ((aimStickDiameter - aimPuckDiameter) * 0.48f).coerceAtLeast(8.dp).toPx() }

      val stickWidget: @Composable () -> Unit = {
        Box(
          modifier = Modifier
            .size(stickDiameter)
            .clip(CircleShape)
            .background(Color(0xFF141E36).copy(alpha = settings.controllerOpacity.coerceIn(0.35f, 0.95f)))
            .border(
              width = if (sim.hudSprinting) 2.dp else 1.4.dp,
              color = if (sim.hudSprinting) Color(0xFF00E676) else palette.playerAccent.copy(alpha = 0.75f),
              shape = CircleShape,
            )
            .testTag("arena_joystick")
            .pointerInput(sim, settings.joystickScale, cScale) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                runCatching { focusRequester.requestFocus() }
                fun updateStick(posX: Float, posY: Float) {
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  var nx = (posX - cx) / cx.coerceAtLeast(1f)
                  var ny = (posY - cy) / cy.coerceAtLeast(1f)
                  val mag = sqrt(nx * nx + ny * ny)
                  if (mag < 0.05f) {
                    nx = 0f
                    ny = 0f
                  } else if (mag > 1f) {
                    nx /= mag
                    ny /= mag
                  } else {
                    val rescaled = ((mag - 0.05f) / 0.95f).coerceIn(0f, 1f)
                    nx = (nx / mag) * rescaled
                    ny = (ny / mag) * rescaled
                  }
                  sim.joyDx = nx
                  sim.joyDy = ny
                  thumbNormX = nx
                  thumbNormY = ny
                }
                touchStickActive = true
                try {
                  down.consume()
                  updateStick(down.position.x, down.position.y)
                  while (true) {
                    val event = awaitPointerEvent()
                    val ch = event.changes.firstOrNull { it.id == down.id }
                    if (ch == null || !ch.pressed) {
                      break
                    }
                    ch.consume()
                    updateStick(ch.position.x, ch.position.y)
                  }
                } finally {
                  touchStickActive = false
                  syncKeyboardAxes()
                }
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .offset { IntOffset((thumbNormX * moveMaxTravelPx).roundToInt(), (thumbNormY * moveMaxTravelPx).roundToInt()) }
              .size(puckDiameter)
              .clip(CircleShape)
              .background(if (sim.hudSprinting) Color(0xFF00E676) else palette.playerAccent)
          )
        }
      }

      val aimStickWidget: @Composable () -> Unit = {
        Box(
          modifier = Modifier
            .size(aimStickDiameter)
            .clip(CircleShape)
            .background(Color(0xFF1A1228).copy(alpha = settings.controllerOpacity.coerceIn(0.35f, 0.95f)))
            .border(1.4.dp, Color(0xFFFF3D71).copy(alpha = 0.85f), CircleShape)
            .testTag("arena_aim_joystick")
            .pointerInput(sim, settings.joystickScale, cScale) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                runCatching { focusRequester.requestFocus() }
                fun updateAim(posX: Float, posY: Float) {
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  var nx = (posX - cx) / cx.coerceAtLeast(1f)
                  var ny = (posY - cy) / cy.coerceAtLeast(1f)
                  val magSq = nx * nx + ny * ny
                  if (magSq > 1f) {
                    val mag = sqrt(magSq)
                    nx /= mag
                    ny /= mag
                  }
                  val clampedMagSq = nx * nx + ny * ny
                  if (sim.hudCameraPerspective != CameraPerspective.TOP_DOWN) {
                    if (clampedMagSq > 0.04f) {
                      sim.rightLookX = nx
                      sim.rightLookY = ny
                    } else {
                      sim.rightLookX = 0f
                      sim.rightLookY = 0f
                    }
                  } else {
                    sim.rightLookX = 0f
                    sim.rightLookY = 0f
                    if (clampedMagSq > 0.04f) {
                      val len = sqrt(clampedMagSq).coerceAtLeast(0.01f)
                      sim.setTouchAim(sim.playerX + (nx / len) * 0.45f, sim.playerY + (ny / len) * 0.45f, active = true)
                    }
                  }
                  aimNormX = nx
                  aimNormY = ny
                }
                touchAimStickActive = true
                try {
                  down.consume()
                  updateAim(down.position.x, down.position.y)
                  if (sim.hudCameraPerspective == CameraPerspective.TOP_DOWN) {
                    sim.fireVolley(forceManual = true)
                  }
                  while (true) {
                    val event = awaitPointerEvent()
                    val ch = event.changes.firstOrNull { it.id == down.id }
                    if (ch == null || !ch.pressed) {
                      break
                    }
                    ch.consume()
                    updateAim(ch.position.x, ch.position.y)
                  }
                } finally {
                  touchAimStickActive = false
                  sim.rightLookX = 0f
                  sim.rightLookY = 0f
                  sim.setTouchAim(0f, 0f, active = false)
                  aimNormX = 0f
                  aimNormY = 0f
                }
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .offset { IntOffset((aimNormX * aimMaxTravelPx).roundToInt(), (aimNormY * aimMaxTravelPx).roundToInt()) }
              .size(aimPuckDiameter)
              .clip(CircleShape)
              .background(Color(0xFFFF3D71))
          )
        }
      }

      val dpadWidget: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedButton(
            onClick = { triggerHaptic(); sim.cycleElementalPrism() },
            shape = actionShape,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("arena_dpad_left"),
          ) { Text("◀", style = MaterialTheme.typography.labelSmall) }
          OutlinedButton(
            onClick = { triggerHaptic(); sim.cycleMagicSpell() },
            shape = actionShape,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("arena_dpad_up"),
          ) { Text("▲", style = MaterialTheme.typography.labelSmall) }
          OutlinedButton(
            onClick = { triggerHaptic(); sim.toggleStance() },
            shape = actionShape,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("arena_dpad_down"),
          ) { Text("▼", style = MaterialTheme.typography.labelSmall) }
          OutlinedButton(
            onClick = { triggerHaptic(); sim.cycleActiveWeapon() },
            shape = actionShape,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("arena_dpad_right"),
          ) { Text("▶", style = MaterialTheme.typography.labelSmall) }
        }
      }

      val isConsolePad = settings.controllerStyle == "console_gamepad"
      val actionsWidget: @Composable () -> Unit = {
        val activeSpellSpec = com.example.data.model.MultiverseSystemsCatalog.spellById(sim.hudActiveSpellId)
        @OptIn(ExperimentalFoundationApi::class)
        @Composable
        fun ConsoleMultiButton(
          primary: String,
          secondary: String,
          bgColor: Color,
          fgColor: Color = Color.Black,
          enabled: Boolean = true,
          tag: String,
          leadingIcon: (@Composable () -> Unit)? = null,
          onTap: () -> Unit,
          onHold: () -> Unit,
        ) {
          Surface(
            shape = actionShape,
            color = if (enabled) bgColor else bgColor.copy(alpha = 0.35f),
            modifier = Modifier
              .height(btnHeight.coerceAtLeast(48.dp))
              .widthIn(min = btnMinWidth.coerceAtLeast(48.dp))
              .clip(actionShape)
              .border(1.dp, fgColor.copy(alpha = 0.28f), actionShape)
              .combinedClickable(
                enabled = enabled,
                onClick = { triggerHaptic(); onTap() },
                onLongClick = { triggerHaptic(); onHold() },
              )
              .testTag(tag),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              leadingIcon?.invoke()
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = fgColor, maxLines = 1)
                Text(secondary, style = MaterialTheme.typography.labelSmall, color = fgColor.copy(alpha = 0.72f), maxLines = 1)
              }
            }
          }
        }

        // Streamlined Clean Row of 4 Core Action Buttons honoring user settings (A, B, X, Y)
        fun actionLabel(action: String): Pair<String, String> = when (action) {
          "fire" -> "ATK" to "FIRE"
          "jump" -> "JUMP" to (if (sim.isGliding) "GLIDE" else if (!sim.isGrounded) "AIR" else "LEAP")
          "fly" -> "FLY" to (if (sim.isFlying) "HOVER" else "WINGS")
          "glide" -> "GLIDE" to (if (sim.isGliding) "FLOAT" else "WING")
          "spirit_form" -> "SPIRIT" to (if (sim.isSpiritForm) "ACTIVE" else "FORM")
          "spirit_strike" -> "ASTRAL" to "STRIKE"
          "spirit_phase" -> "PHASE" to "BLINK"
          "melee" -> "MELEE" to "STRIKE"
          "power" -> "PWR" to "SPECIAL"
          "magic" -> "SPELL" to activeSpellSpec.shortTag.take(4)
          "spirit_heal" -> "HEAL" to "RESTORE"
          "dash" -> "DASH" to "SLIDE"
          "interact" -> (sim.hudNearbyPrompt?.take(7) ?: "USE") to "WPN"
          "surge" -> "SURGE" to "BOOST"
          "lethal" -> "LETHAL" to "EXPLODE"
          "tactical" -> "TACT" to "SUPPORT"
          "swap_wpn" -> "SWAP" to "WEAPON"
          "pack" -> "PACK" to "PUNCH"
          "aegis_ward" -> "AEGIS" to "BARRIER"
          else -> action.take(5).uppercase() to "ACTION"
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Button A (Default: Fire)
          val (pA, sA) = actionLabel(settings.controllerActionA)
          ConsoleMultiButton(
            primary = if (isConsolePad) "A:$pA" else pA,
            secondary = sA,
            bgColor = palette.playerAccent,
            fgColor = Color.Black,
            tag = "arena_fire_btn",
            leadingIcon = {
              WeaponGlyphIcon(
                weaponId = sim.loadout.weaponSpec.id,
                accentColor = Color.Black,
                modifier = Modifier.size(18.dp),
                isWonder = sim.hudActiveWonder != null,
              )
            },
            onTap = { executeControllerAction(settings.controllerActionA) },
            onHold = { sim.triggerMeleeStrike() },
          )

          // Button B (Default: Melee / Magic)
          val (pB, sB) = actionLabel(settings.controllerActionB)
          ConsoleMultiButton(
            primary = if (isConsolePad) "B:$pB" else pB,
            secondary = sB,
            bgColor = Color(activeSpellSpec.colorHex),
            fgColor = Color.Black,
            tag = "arena_magic_btn",
            leadingIcon = {
              AbilityGlyphIcon(
                abilityId = activeSpellSpec.id,
                accentColor = Color.Black,
                modifier = Modifier.size(18.dp),
              )
            },
            onTap = { executeControllerAction(settings.controllerActionB) },
            onHold = {
              if (sim.hudCanSpiritHeal && sim.hudShield < sim.effectiveMaxShield() * 0.75f && sim.hudSpiritHealCdSec == 0) {
                sim.triggerSpiritThoughtHeal()
              } else {
                sim.cycleMagicSpell()
              }
            },
          )

          // Button X (Default: Interact / Power)
          val (pX, sX) = actionLabel(settings.controllerActionX)
          ConsoleMultiButton(
            primary = if (isConsolePad) "X:$pX" else pX,
            secondary = sX,
            bgColor = Color(0xFF7C4DFF),
            fgColor = Color.White,
            tag = "arena_power_btn",
            leadingIcon = {
              AbilityGlyphIcon(
                abilityId = "power_nova",
                accentColor = Color.White,
                modifier = Modifier.size(18.dp),
              )
            },
            onTap = { executeControllerAction(settings.controllerActionX) },
            onHold = { sim.triggerDash() },
          )

          // Button Y (Context Interact when near object, otherwise configured Y action)
          val (pY, sY) = actionLabel(settings.controllerActionY)
          val nearbyLabelY = sim.hudNearbyPrompt
          ConsoleMultiButton(
            primary = if (nearbyLabelY != null) {
              if (isConsolePad) "Y:${nearbyLabelY.take(7)}" else nearbyLabelY.take(9)
            } else {
              if (isConsolePad) "Y:$pY" else pY
            },
            secondary = if (nearbyLabelY != null) "INTERACT" else sY,
            bgColor = if (nearbyLabelY != null) Color(0xFFFFD54F) else Color(0xFF00E5FF),
            fgColor = Color.Black,
            tag = "arena_interact_btn",
            leadingIcon = {
              if (nearbyLabelY != null) {
                Icon(AppIcons.Bolt, contentDescription = "Use", tint = Color.Black, modifier = Modifier.size(16.dp))
              } else {
                PackAPunchGlyphIcon(accentColor = Color.Black, modifier = Modifier.size(16.dp))
              }
            },
            onTap = {
              if (sim.hudNearbyPrompt != null || settings.controllerActionY == "interact") {
                sim.interactNearestWorldObject()
              } else {
                executeControllerAction(settings.controllerActionY)
              }
            },
            onHold = {
              sim.cycleActiveWeapon()
              sim.triggerSlide()
            },
          )
        }
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        // Dedicated Quick Mobility & Spiritual Deck (Normal Jump, Free Flight, Glider, Spirit Form & Phase Blink)
        @OptIn(ExperimentalFoundationApi::class)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag("arena_mobility_deck"),
          horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // 1. Normal Jump Button
          val jumpBg = if (!sim.isGrounded || sim.jumpOffsetZ > 0.05f) Color(0xFF00E5FF) else Color(0xFF263859)
          val jumpText = when {
            sim.isGliding -> "GLIDING"
            sim.isFlying -> "ASC+"
            !sim.isGrounded -> "DOUBLE"
            else -> "JUMP"
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = jumpBg.copy(alpha = if (!sim.isGrounded) 0.92f else 0.78f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (!sim.isGrounded) Color.White else Color(0xFF4FC3F7)),
            modifier = Modifier
              .height(48.dp)
              .widthIn(min = 58.dp)
              .clip(RoundedCornerShape(8.dp))
              .combinedClickable(
                onClick = {
                  triggerHaptic()
                  sim.triggerJump()
                },
                onLongClick = {
                  triggerHaptic()
                  sim.toggleGlide()
                },
              )
              .testTag("arena_jump_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("⬆", style = MaterialTheme.typography.titleSmall, color = if (!sim.isGrounded) Color.Black else Color.White)
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(jumpText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (!sim.isGrounded) Color.Black else Color.White)
                Text(if (sim.isGliding) "FLOAT" else "LEAP", style = MaterialTheme.typography.labelSmall, color = if (!sim.isGrounded) Color.Black.copy(alpha = 0.7f) else Color(0xFFB0BEC5))
              }
            }
          }

          // 2. Free Flight Toggle Button (shows live Altitude; long-press lands)
          val flyActive = sim.isFlying
          val altMeters = (sim.hudPlayerAltitude * 10f).toInt()
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (flyActive) Color(0xFFFFD54F) else Color(0xFF1E283E).copy(alpha = 0.78f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (flyActive) Color.White else Color(0xFFFFB74D)),
            modifier = Modifier
              .height(48.dp)
              .widthIn(min = 58.dp)
              .clip(RoundedCornerShape(8.dp))
              .combinedClickable(
                onClick = {
                  triggerHaptic()
                  sim.toggleFly()
                },
                onLongClick = {
                  triggerHaptic()
                  if (sim.isFlying) sim.landFromFlight() else sim.toggleFly()
                },
              )
              .testTag("arena_fly_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("🦅", style = MaterialTheme.typography.titleSmall)
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (flyActive) "HOVER" else "FLY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (flyActive) Color.Black else Color.White)
                Text(if (flyActive) "${altMeters}m" else "OFF", style = MaterialTheme.typography.labelSmall, color = if (flyActive) Color.Black.copy(alpha = 0.75f) else Color(0xFFFFB74D))
              }
            }
          }

          // 2b. Hold-to-Ascend & Hold-to-Descend Flight Altitude Thrusters (visible during Free Flight)
          if (flyActive) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (sim.flyVerticalInput > 0.1f) Color(0xFF00E5FF) else Color(0xFF1A3A52).copy(alpha = 0.88f),
              border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF00E5FF)),
              modifier = Modifier
                .height(48.dp)
                .widthIn(min = 54.dp)
                .clip(RoundedCornerShape(8.dp))
                .pointerInput(sim) {
                  detectTapGestures(
                    onPress = {
                      triggerHaptic()
                      sim.setFlightVerticalAxis(1f)
                      try {
                        tryAwaitRelease()
                      } finally {
                        sim.setFlightVerticalAxis(0f)
                      }
                    },
                  )
                }
                .testTag("arena_fly_ascend_btn"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text("UP ↑", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (sim.flyVerticalInput > 0.1f) Color.Black else Color(0xFF80D8FF))
                Text("RISE", style = MaterialTheme.typography.labelSmall, color = if (sim.flyVerticalInput > 0.1f) Color.Black.copy(alpha = 0.75f) else Color.White)
              }
            }

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (sim.flyVerticalInput < -0.1f) Color(0xFFFFAB40) else Color(0xFF2B2438).copy(alpha = 0.88f),
              border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFFAB40)),
              modifier = Modifier
                .height(48.dp)
                .widthIn(min = 54.dp)
                .clip(RoundedCornerShape(8.dp))
                .pointerInput(sim) {
                  detectTapGestures(
                    onPress = {
                      triggerHaptic()
                      sim.setFlightVerticalAxis(-1f)
                      try {
                        tryAwaitRelease()
                      } finally {
                        sim.setFlightVerticalAxis(0f)
                      }
                    },
                  )
                }
                .testTag("arena_fly_descend_btn"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text("DN ↓", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (sim.flyVerticalInput < -0.1f) Color.Black else Color(0xFFFFD54F))
                Text("LAND", style = MaterialTheme.typography.labelSmall, color = if (sim.flyVerticalInput < -0.1f) Color.Black.copy(alpha = 0.75f) else Color.White)
              }
            }
          }

          // 3. Glider Deploy / Stow Button
          val glideActive = sim.isGliding
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (glideActive) Color(0xFF80D8FF) else Color(0xFF1B2B38).copy(alpha = 0.78f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (glideActive) Color.White else Color(0xFF80DEEA)),
            modifier = Modifier
              .height(48.dp)
              .widthIn(min = 58.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                triggerHaptic()
                sim.toggleGlide()
              }
              .testTag("arena_glide_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("🪂", style = MaterialTheme.typography.titleSmall)
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("GLIDE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (glideActive) Color.Black else Color.White)
                Text(if (glideActive) "ACTIVE" else "FLOAT", style = MaterialTheme.typography.labelSmall, color = if (glideActive) Color.Black.copy(alpha = 0.7f) else Color(0xFF80DEEA))
              }
            }
          }

          // 4. Spiritual Form Toggle / Long Click for Astral Strike
          val spiritActive = sim.isSpiritForm
          val spiritCdSec = (sim.spiritFormCd / 60f).toInt()
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (spiritActive) Color(0xFFE040FB) else Color(0xFF2C1E3C).copy(alpha = 0.78f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (spiritActive) Color.White else Color(0xFFCE93D8)),
            modifier = Modifier
              .height(48.dp)
              .widthIn(min = 60.dp)
              .clip(RoundedCornerShape(8.dp))
              .combinedClickable(
                onClick = {
                  triggerHaptic()
                  sim.triggerSpiritForm()
                },
                onLongClick = {
                  triggerHaptic()
                  sim.triggerSpiritStrike()
                },
              )
              .testTag("arena_spirit_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("✨", style = MaterialTheme.typography.titleSmall)
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (spiritActive) "SPIRIT" else "ASTRAL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (spiritActive) Color.Black else Color.White)
                Text(if (spiritActive) "ACTIVE" else if (spiritCdSec > 0) "${spiritCdSec}s" else "FORM", style = MaterialTheme.typography.labelSmall, color = if (spiritActive) Color.Black.copy(alpha = 0.7f) else Color(0xFFCE93D8))
              }
            }
          }

          // 5. Spirit Phase Blink Dash Button
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF1A237E).copy(alpha = 0.78f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF536DFE)),
            modifier = Modifier
              .height(48.dp)
              .widthIn(min = 58.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                triggerHaptic()
                sim.triggerSpiritPhaseDash()
              }
              .testTag("arena_spirit_phase_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("⚡", style = MaterialTheme.typography.titleSmall, color = Color(0xFF00E5FF))
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PHASE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Text("BLINK", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8C9EFF))
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp).testTag("arena_controls_deck"),
          horizontalArrangement = Arrangement.spacedBy(btnSpacing),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (settings.leftHandedDeck) {
            aimStickWidget()
            Box(modifier = Modifier.weight(1f)) { actionsWidget() }
            if (settings.controllerShowDpad) dpadWidget()
            stickWidget()
          } else {
            stickWidget()
            if (settings.controllerShowDpad) dpadWidget()
            Box(modifier = Modifier.weight(1f)) { actionsWidget() }
            aimStickWidget()
          }
        }
      }
    }

    if (showQuickControllerDialog && onUpdateSettings != null) {
      val styleChoices = listOf("console_gamepad" to "Console Gamepad", "codm_tactical" to "CoDM Tactical", "floating_classic" to "Floating Classic")
      val shapeChoices = listOf("gamepad_circle" to "Circle", "tactical_hex" to "Hex", "pill" to "Pill")
      val actionChoices = listOf(
        "fire", "jump", "fly", "glide", "spirit_form", "spirit_strike", "spirit_phase",
        "melee", "power", "aegis_ward", "magic", "spirit_heal", "dash", "interact",
        "surge", "lethal", "tactical", "wonder", "traps", "swap_wpn", "pack", "base_raid"
      )
      AlertDialog(
        onDismissRequest = { showQuickControllerDialog = false },
        title = { Text("CUSTOMIZE CONTROLLER DECK", fontWeight = FontWeight.Bold) },
        text = {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val dialogMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.90f).coerceIn(140.dp, 460.dp) else 440.dp
            ScrollbarColumnContainer(
              scrollState = rememberScrollState(),
              modifier = Modifier.fillMaxWidth().heightIn(max = dialogMaxH),
            ) { scrollState ->
              Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
            Text("CONTROLLER LAYOUT STYLE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              styleChoices.forEach { (id, label) ->
                FilterChip(
                  selected = settings.controllerStyle == id,
                  onClick = { onUpdateSettings { s -> s.copy(controllerStyle = id) } },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
            Text("BUTTON SHAPE & D-PAD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              shapeChoices.forEach { (id, label) ->
                FilterChip(
                  selected = settings.controllerButtonShape == id,
                  onClick = { onUpdateSettings { s -> s.copy(controllerButtonShape = id) } },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
              FilterChip(
                selected = settings.controllerShowDpad,
                onClick = { onUpdateSettings { s -> s.copy(controllerShowDpad = !s.controllerShowDpad) } },
                label = { Text("Show D-Pad", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
            Text("SCALE (${String.format(Locale.US, "%.2fx", settings.controllerScale)}) & OPACITY (${(settings.controllerOpacity * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerScale = (s.controllerScale - 0.1f).coerceIn(0.65f, 1.35f)) } }, modifier = Modifier.height(48.dp)) { Text("-Scale") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerScale = (s.controllerScale + 0.1f).coerceIn(0.65f, 1.35f)) } }, modifier = Modifier.height(48.dp)) { Text("+Scale") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerOpacity = (s.controllerOpacity - 0.15f).coerceIn(0.30f, 1.0f)) } }, modifier = Modifier.height(48.dp)) { Text("-Opac") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerOpacity = (s.controllerOpacity + 0.15f).coerceIn(0.30f, 1.0f)) } }, modifier = Modifier.height(48.dp)) { Text("+Opac") }
            }
            Text("TAP BUTTON TO CYCLE BINDING (A/B/X/Y/L1/R1)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              val cycle: (String) -> String = { cur -> actionChoices[(actionChoices.indexOf(cur) + 1) % actionChoices.size] }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionA = cycle(s.controllerActionA)) } }, modifier = Modifier.height(48.dp)) { Text("A:${settings.controllerActionA.take(5)}") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionB = cycle(s.controllerActionB)) } }, modifier = Modifier.height(48.dp)) { Text("B:${settings.controllerActionB.take(5)}") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionX = cycle(s.controllerActionX)) } }, modifier = Modifier.height(48.dp)) { Text("X:${settings.controllerActionX.take(5)}") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionY = cycle(s.controllerActionY)) } }, modifier = Modifier.height(48.dp)) { Text("Y:${settings.controllerActionY.take(5)}") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionL1 = cycle(s.controllerActionL1)) } }, modifier = Modifier.height(48.dp)) { Text("L1:${settings.controllerActionL1.take(5)}") }
              OutlinedButton(onClick = { onUpdateSettings { s -> s.copy(controllerActionR1 = cycle(s.controllerActionR1)) } }, modifier = Modifier.height(48.dp)) { Text("R1:${settings.controllerActionR1.take(5)}") }
            }
              }
            }
          }
        },
        confirmButton = { TextButton(onClick = { showQuickControllerDialog = false }) { Text("Done") } },
      )
    }

    if (showTacticalLiveChatDialog) {
      var activeArenaChannel by remember { mutableStateOf(ChatChannel.LIVE_MATCH) }
      val channelMessages = progression.chatMessages.filter { it.channel == activeArenaChannel }
      var liveInput by remember { mutableStateOf("") }
      AlertDialog(
        onDismissRequest = { showTacticalLiveChatDialog = false },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(AppIcons.Chat, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
            Text("LIVE COMBAT & CLAN COMMS", fontWeight = FontWeight.Bold)
          }
        },
        text = {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val chatMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.90f).coerceIn(150.dp, 420.dp) else 380.dp
            Column(modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = chatMaxH), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(ChatChannel.LIVE_MATCH, ChatChannel.CLAN, ChatChannel.GENERAL).forEach { ch ->
                FilterChip(
                  selected = activeArenaChannel == ch,
                  onClick = { activeArenaChannel = ch },
                  label = {
                    Text(
                      when (ch) {
                        ChatChannel.LIVE_MATCH -> "LIVE TACTICAL"
                        ChatChannel.CLAN -> "CLAN [${progression.clan.tag}]"
                        else -> "GENERAL"
                      },
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  modifier = Modifier.testTag("arena_chat_channel_${ch.id}"),
                )
              }
            }
            if (activeArenaChannel == ChatChannel.LIVE_MATCH) {
              Text("1-TAP QUICK CALLOUTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                SocialCatalog.quickTacticalCallouts.forEach { callout ->
                  Button(
                    onClick = {
                      onSendChatMessage(ChatChannel.LIVE_MATCH, callout, null, true)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("arena_callout_${callout.take(8).trim()}"),
                  ) {
                    Text(callout, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }

            MenuLazyColumn(
              modifier = Modifier.weight(1f).fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(channelMessages.takeLast(25).distinctBy { it.id }, key = { it.id }) { msg ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(
                    text = "${msg.senderClanTag?.let { "[$it] " } ?: ""}${msg.senderCallsign}: ${msg.content}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (msg.isTacticalQuickChat) Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (msg.isTacticalQuickChat || msg.isSystemMessage) FontWeight.Bold else FontWeight.Normal,
                  )
                }
              }
            }

            OutlinedTextField(
              value = liveInput,
              onValueChange = { liveInput = it },
              placeholder = { Text("Message ${activeArenaChannel.title}...") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("arena_live_chat_input"),
            )
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              if (liveInput.isNotBlank()) {
                onSendChatMessage(activeArenaChannel, liveInput, null, false)
                liveInput = ""
              }
            },
            modifier = Modifier.testTag("arena_send_live_chat_btn"),
          ) {
            Text("Send")
          }
        },
        dismissButton = {
          TextButton(onClick = { showTacticalLiveChatDialog = false }) {
            Text("Close")
          }
        },
      )
    }

    if (showMapSwitcherDialog && onSelectArea != null) {
      val allAreas = remember(progression.customGameMaps) { progression.allPlayableAreas() }
      var mapCategoryFilter by remember { mutableStateOf("all") }
      val visibleAreas = remember(allAreas, mapCategoryFilter) {
        when (mapCategoryFilter) {
          "bank_vault" -> allAreas.filter { it.id.contains("bank", true) || it.id.contains("vault", true) || it.name.contains("bank", true) || it.name.contains("vault", true) }
          "bo3" -> allAreas.filter { it.id.startsWith("area_bo3_") || it.id == "area_zombies_der_riese" }
          "collections" -> allAreas.filter { it.id.startsWith("area_col_custom_") || it.storyEraNote.contains("Custom Map", ignoreCase = true) }
          else -> allAreas
        }
      }
      AlertDialog(
        onDismissRequest = { showMapSwitcherDialog = false },
        title = {
          Text("SWITCH ARENA MAP & MODE (${allAreas.size} MAPS)", fontWeight = FontWeight.Bold)
        },
        text = {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val mapMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.90f).coerceIn(150.dp, 480.dp) else 440.dp
            Column(modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = mapMaxH), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onSelectMode != null) {
              Text("DEPLOYMENT MODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                UniverseCatalog.modes.distinctBy { it.id }.forEach { m ->
                  val mTier = progression.modeTier(m.id)
                  val mStar = progression.modeStar(m.id)
                  FilterChip(
                    selected = mode.id == m.id,
                    onClick = { onSelectMode(m.id) },
                    label = { Text("${m.shortTag} • ${m.label} (T$mTier/$mStar★)", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("arena_quick_mode_${m.id}"),
                  )
                }
              }
            }
            if (onUpdateCollectionCustomMode != null) {
              Text("RULESET: NORMAL MODE vs CUSTOM MODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                FilterChip(
                  selected = !progression.collectionCustomMode.enabled,
                  onClick = { onUpdateCollectionCustomMode { cfg -> cfg.copy(enabled = false) } },
                  label = { Text("Normal Mode", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("arena_switch_normal_mode"),
                )
                FilterChip(
                  selected = progression.collectionCustomMode.enabled,
                  onClick = { onUpdateCollectionCustomMode { cfg -> cfg.copy(enabled = true) } },
                  label = { Text("Custom Mode", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("arena_switch_custom_mode"),
                )
                OutlinedButton(
                  onClick = {
                    showMapSwitcherDialog = false
                    showCustomModeDialog = true
                  },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("arena_open_custom_mode_btn"),
                ) {
                  Text("Setup", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
              }
            }
            Text("ALL MAPS & CUSTOM ARENAS (${visibleAreas.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("all" to "All Maps", "bank_vault" to "Bank & Vault", "bo3" to "BO3 Custom", "collections" to "Collection Custom").forEach { (k, lbl) ->
                FilterChip(
                  selected = mapCategoryFilter == k,
                  onClick = { mapCategoryFilter = k },
                  label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.heightIn(min = 48.dp).testTag("arena_map_filter_$k"),
                )
              }
            }
            MenuLazyColumn(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(visibleAreas.distinctBy { it.id }, key = { it.id }) { area ->
                val selected = area.id == progression.activeAreaId
                val aSt = progression.areaState(area.id)
                val accent = Color(area.accentHex)
                Surface(
                  onClick = {
                    onSelectArea(area.id)
                    showMapSwitcherDialog = false
                  },
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .testTag("arena_quick_map_${area.id}"),
                ) {
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${area.name} • Grid T${aSt.powerGridTier}/${com.example.data.model.PowerTier.MAX_TIER} • ${aSt.starLevel}★", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                    Text("${area.storyEraNote} • ${area.buildingNames.take(3).joinToString(" / ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showMapSwitcherDialog = false }) {
            Text("Done")
          }
        },
      )
    }

    if (showCustomModeDialog && onUpdateCollectionCustomMode != null) {
      CollectionCustomModeDialog(
        initialConfig = progression.collectionCustomMode,
        onSave = onUpdateCollectionCustomMode,
        onDeploy = onDeployCollectionCustomMode ?: { showCustomModeDialog = false },
        onDismiss = { showCustomModeDialog = false },
        customGameMaps = progression.customGameMaps,
      )
    }

    val isXpMenuOpen = showFieldUpgradesDialog || sim.hudShowXpSelectionMenu
    if (isXpMenuOpen) {
      if (sim.hudPendingDraftChoices.isEmpty()) {
        sim.rollInGameUpgradeDraft()
      }
      val nextEpoch = sim.hudEpoch.next()
      val epochCost = 350L + (sim.hudEpoch.tier * 150L)
      AlertDialog(
        onDismissRequest = {
          showFieldUpgradesDialog = false
          sim.hudShowXpSelectionMenu = false
        },
        title = {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (sim.hudPendingDraftCount > 0) "⭐ LEVEL UP SELECTION (${sim.hudPendingDraftCount} PICKS READY)" else "IN-GAME XP & UPGRADE SELECTION MENU",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "SURVIVAL LV.${sim.hudMatchLevel} • MATCH XP: ${sim.hudMatchXp}/${sim.hudMatchXpNext} • SCORE: ${sim.hudScore}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF69F0AE),
            )
          }
        },
        text = {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val xpMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.90f).coerceIn(160.dp, 540.dp) else 500.dp
            ScrollbarColumnContainer(
              scrollState = rememberScrollState(),
              modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = xpMaxH),
            ) { scrollState ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .verticalScroll(scrollState)
                  .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
            // Auto-open modal toggle
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Auto-Popup Menu on Level Up",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = if (sim.autoOpenXpModalOnLevelUp) "ON • Modal dialog opens automatically" else "OFF • Unobtrusive bottom bar draft (no popup interruptions)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = sim.autoOpenXpModalOnLevelUp,
                  onCheckedChange = { sim.toggleAutoOpenXpModal() },
                  modifier = Modifier.testTag("auto_open_xp_modal_switch"),
                )
              }
            }

            // Stats summary card
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Diamonds: ${sim.availableDiamondsInMatch()} • TUUCash: ${sim.availableTuuCashInMatch()}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(sim.hudEpoch.accentHex),
                )
                Text(
                  text = "${sim.hudEpoch.label} • Plates: ${sim.hudArmorPlates}/${sim.hudMaxArmorPlates}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF80D8FF),
                )
              }
            }

            // PRIMARY SELECTION MENU (Drafted Choices)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (sim.hudPendingDraftCount > 0) "CHOOSE AN UPGRADE (FREE PICK)" else "CHOOSE AN UPGRADE (DRAFT)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD54F),
              )
              OutlinedButton(
                onClick = { sim.rerollInGameUpgradeDraft(costScore = if (sim.hudScore >= 50L) 50L else 0L) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(36.dp).testTag("field_upg_reroll_btn"),
              ) {
                Text("🎲 Reroll (50 Sc)", style = MaterialTheme.typography.labelSmall)
              }
            }

            sim.hudPendingDraftChoices.forEachIndexed { idx, spec ->
              val curRank = sim.inGameUpgradeRanks[spec.id] ?: 0
              val isMax = curRank >= spec.maxStacks
              val accent = Color(spec.accentHex)
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.5.dp, accent, RoundedCornerShape(12.dp))
                  .testTag("xp_selection_card_$idx"),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(4.dp),
                      color = accent.copy(alpha = 0.25f),
                    ) {
                      Text(
                        text = spec.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = if (isMax) "MAX (Lv.${spec.maxStacks})" else "Lv. $curRank ➔ Lv. ${curRank + 1} / ${spec.maxStacks}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (isMax) Color(0xFF00E676) else Color.White,
                    )
                  }
                  Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                  Text(
                    text = spec.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0),
                  )
                  Button(
                    onClick = {
                      triggerHaptic()
                      sim.selectInGameUpgrade(spec.id)
                    },
                    enabled = !isMax,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .testTag("xp_select_btn_${spec.id}"),
                  ) {
                    Text(
                      text = if (isMax) "ALREADY MAXED" else if (sim.hudPendingDraftCount > 0) "SELECT UPGRADE (FREE PICK)" else "SELECT UPGRADE (200 Score)",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.Black,
                    )
                  }
                }
              }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            // ALL MATCH UPGRADES CATALOG (Searchable/Directly Clickable)
            Text(
              text = "ALL MATCH UPGRADES (${InGameUpgradeCatalog.upgrades.size}) — TAP TO UPGRADE",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            InGameUpgradeCatalog.upgrades.forEach { spec ->
              val rank = sim.inGameUpgradeRanks[spec.id] ?: 0
              val isMax = rank >= spec.maxStacks
              val accent = Color(spec.accentHex)
              val directCost = 200L + (rank * 50L)
              Surface(
                onClick = {
                  if (!isMax) {
                    triggerHaptic()
                    sim.selectInGameUpgrade(spec.id)
                  }
                },
                shape = RoundedCornerShape(8.dp),
                color = if (rank > 0) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, if (rank > 0) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                  .testTag("catalog_upg_${spec.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp).fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(spec.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                      Text("(${spec.category})", style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                    Text(spec.summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Spacer(Modifier.width(8.dp))
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = "Lv.$rank/${spec.maxStacks}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (isMax) Color(0xFF00E676) else accent,
                    )
                    if (!isMax) {
                      Text(
                        text = if (sim.hudPendingDraftCount > 0) "Free Pick" else "${directCost} Sc",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sim.hudPendingDraftCount > 0) Color(0xFFFFD54F) else Color(0xFF80D8FF),
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

            // TACTICAL FIELD DEFENSES & SUPPLIES ROW
            Text(
              text = "TACTICAL FIELD DEFENSES & SUPPLIES",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Button(
                onClick = { sim.buyFieldUpgrade("plate_refill") },
                modifier = Modifier.height(48.dp).testTag("field_upg_plates_btn"),
              ) { Text("Plates (150 Sc)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("orbital_blade") },
                modifier = Modifier.height(48.dp).testTag("field_upg_blade_btn"),
              ) { Text("+Sentinel (300 Sc)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("draft_roll") },
                modifier = Modifier.height(48.dp).testTag("field_upg_draft_btn"),
              ) { Text("+Buff Draft (250 Sc)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("magic_surge") },
                modifier = Modifier.height(48.dp).testTag("field_upg_magic_btn"),
              ) { Text("Magic Surge (200 Sc)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("deploy_turret_cash") },
                modifier = Modifier.height(48.dp).testTag("field_upg_turret_cash_btn"),
              ) { Text("+Turret (1,200 $)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("tuu_airstrike_call") },
                modifier = Modifier.height(48.dp).testTag("field_upg_airstrike_cash_btn"),
              ) { Text("Gunship (1,800 $)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("diamond_overclock") },
                modifier = Modifier.height(48.dp).testTag("field_upg_diamond_overclock_btn"),
              ) { Text("Overclock (40 D)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("diamond_laser_overload") },
                modifier = Modifier.height(48.dp).testTag("field_upg_diamond_laser_btn"),
              ) { Text("Prism Beam (50 D)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("diamond_harvest") },
                modifier = Modifier.height(48.dp).testTag("field_upg_diamond_drop_btn"),
              ) { Text("+Diamonds (300 Sc)", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { sim.buyFieldUpgrade("tuu_bounty") },
                modifier = Modifier.height(48.dp).testTag("field_upg_cash_drop_btn"),
              ) { Text("+TUUCash (220 Sc)", style = MaterialTheme.typography.labelSmall) }
              if (nextEpoch != null) {
                Button(
                  onClick = { sim.buyFieldUpgrade("advance_epoch") },
                  modifier = Modifier.height(48.dp).testTag("field_upg_epoch_btn"),
                ) { Text("-> ${nextEpoch.shortTag} ($epochCost Sc)", style = MaterialTheme.typography.labelSmall) }
              }
            }
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = {
            showFieldUpgradesDialog = false
            sim.hudShowXpSelectionMenu = false
          }) {
            Text("Close")
          }
        },
      )
    }

    if (showScoreboardDialog) {
      ArenaScoreboardDialog(
        sim = sim,
        progression = progression,
        mode = mode,
        world = world,
        activeOutfit = activeOutfit,
        callsign = profile.callsign,
        onDismiss = { showScoreboardDialog = false },
      )
    }

    if (sim.hudOpenComputerTerminal) {
      GameplayComputerTerminalDialog(
        sim = sim,
        progression = progression,
        armory = armory,
        onToggleHealingCat = { id -> sim.toggleHealingCatInGame(id) },
        onToggleDogCompanion = { id -> sim.toggleDogCompanionInGame(id) },
        onOpenMapSwitcher = { showMapSwitcherDialog = true },
        onDismiss = { sim.hudOpenComputerTerminal = false },
      )
    }
  }
  }
}
