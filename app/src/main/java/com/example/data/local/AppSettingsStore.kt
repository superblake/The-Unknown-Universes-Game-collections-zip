package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.core.content.edit
import com.example.data.model.RegionalServerCatalog
import com.example.data.model.RegionalServerSpec
import com.example.data.model.WorldRegion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ParticleDensity(val label: String) {
  OFF("Off"),
  REDUCED("Reduced"),
  HIGH("High"),
}

enum class GraphicsQuality(val label: String) {
  LOW("Low (Fast)"),
  MEDIUM("Medium"),
  ULTRA("Ultra"),
}

enum class ArenaRenderMode(
  val id: String,
  val label: String,
  val shortTag: String,
  val pitchTilt: Float,
  val yForeshorten: Float,
  val horizonRatio: Float,
  val extrudeScale: Float,
  val cameraFovZoom: Float,
  val summary: String,
) {
  PERSPECTIVE_3D(
    id = "perspective_3d",
    label = "3D Perspective",
    shortTag = "3D",
    pitchTilt = 0.44f,
    yForeshorten = 0.66f,
    horizonRatio = 0.19f,
    extrudeScale = 1.48f,
    cameraFovZoom = 0.96f,
    summary = "Full 3D extruded multi-face architecture, deep horizon frustum & volumetric lighting",
  ),
  ACTION_CAM_3D(
    id = "action_cam_3d",
    label = "3D Action Close",
    shortTag = "3D+",
    pitchTilt = 0.56f,
    yForeshorten = 0.58f,
    horizonRatio = 0.22f,
    extrudeScale = 1.72f,
    cameraFovZoom = 1.08f,
    summary = "Dramatic close-in 3D chase camera with towering 3D structures & strong depth scaling",
  ),
  TACTICAL_2_5D(
    id = "tactical_2_5d",
    label = "2.5D Tactical",
    shortTag = "2.5D",
    pitchTilt = 0.24f,
    yForeshorten = 0.78f,
    horizonRatio = 0.14f,
    extrudeScale = 1.0f,
    cameraFovZoom = 0.92f,
    summary = "Classic tactical overhead view for wide battlefield awareness",
  );

  companion object {
    fun fromId(id: String): ArenaRenderMode =
      entries.firstOrNull { it.id == id } ?: PERSPECTIVE_3D
  }
}

enum class CameraPerspective(
  val id: String,
  val label: String,
  val shortTag: String,
  val horizonRatio: Float,
  val pitchTilt: Float,
  val yForeshorten: Float,
  val extrudeScale: Float,
  val cameraFovZoom: Float,
  val summary: String,
) {
  FIRST_PERSON(
    id = "first_person",
    label = "1st Person",
    shortTag = "1P",
    horizonRatio = 0.34f,
    pitchTilt = 0.80f,
    yForeshorten = 0.44f,
    extrudeScale = 2.10f,
    cameraFovZoom = 1.15f,
    summary = "Eye-level first-person view with true forward perspective, dynamic look yaw & foreground weapon rig",
  ),
  THIRD_PERSON(
    id = "third_person",
    label = "3rd Person",
    shortTag = "3P",
    horizonRatio = 0.21f,
    pitchTilt = 0.48f,
    yForeshorten = 0.62f,
    extrudeScale = 1.54f,
    cameraFovZoom = 1.00f,
    summary = "Over-the-shoulder 3rd-person chase camera with directional yaw & sculpted 3D depth",
  ),
  TOP_DOWN(
    id = "top_down",
    label = "Top-Down",
    shortTag = "TOP",
    horizonRatio = 0.08f,
    pitchTilt = 0.12f,
    yForeshorten = 0.88f,
    extrudeScale = 0.88f,
    cameraFovZoom = 0.92f,
    summary = "North-up overhead tactical view for full 24x24 battlefield awareness",
  );

  companion object {
    fun fromId(id: String): CameraPerspective =
      entries.firstOrNull { it.id == id } ?: THIRD_PERSON
  }
}

enum class MultiCameraPreset(
  val id: String,
  val label: String,
  val shortTag: String,
  val zoomMult: Float,
  val yawDeltaDeg: Float,
  val pitchDelta: Float,
  val shoulderOffset: Float,
) {
  PRIMARY(
    id = "primary",
    label = "Primary Cam",
    shortTag = "CAM 1",
    zoomMult = 1.00f,
    yawDeltaDeg = 0f,
    pitchDelta = 0f,
    shoulderOffset = 0f,
  ),
  OVER_SHOULDER(
    id = "over_shoulder",
    label = "Close Shoulder",
    shortTag = "CAM 2",
    zoomMult = 1.24f,
    yawDeltaDeg = 8f,
    pitchDelta = 0.07f,
    shoulderOffset = 0.14f,
  ),
  TACTICAL_DRONE(
    id = "tactical_drone",
    label = "Tactical Drone",
    shortTag = "CAM 3",
    zoomMult = 0.78f,
    yawDeltaDeg = 0f,
    pitchDelta = -0.14f,
    shoulderOffset = 0f,
  ),
  CINEMATIC_ORBIT(
    id = "cinematic_orbit",
    label = "Cinematic Angle",
    shortTag = "CAM 4",
    zoomMult = 1.10f,
    yawDeltaDeg = -24f,
    pitchDelta = 0.14f,
    shoulderOffset = 0.09f,
  ),
  PIP_DUAL(
    id = "pip_dual",
    label = "Dual Multi-Cam",
    shortTag = "PiP+",
    zoomMult = 1.00f,
    yawDeltaDeg = 0f,
    pitchDelta = 0f,
    shoulderOffset = 0f,
  );

  companion object {
    fun fromId(id: String): MultiCameraPreset =
      entries.firstOrNull { it.id == id } ?: PRIMARY
  }
}

enum class RamGraphicsMode(
  val id: String,
  val label: String,
  val defaultBudgetMb: Int,
  val detailSummary: String,
) {
  LOW_RAM_BOOST(
    id = "low_ram_boost",
    label = "Low-RAM Boost (Max FPS)",
    defaultBudgetMb = 128,
    detailSummary = "128 MB cap • Minimal brush cache, particles & towers for max FPS",
  ),
  BALANCED(
    id = "balanced",
    label = "Balanced RAM",
    defaultBudgetMb = 256,
    detailSummary = "256 MB cap • Standard LRU brush cache & crisp visuals",
  ),
  HIGH_RAM_DETAIL(
    id = "high_ram_detail",
    label = "High-RAM Detail",
    defaultBudgetMb = 512,
    detailSummary = "512 MB cap • Expanded shader cache, 18-tower skyline & rich arcs",
  ),
  MAX_RAM_ULTRA(
    id = "max_ram_ultra",
    label = "Max-RAM Ultra",
    defaultBudgetMb = 1024,
    detailSummary = "1024 MB cap • Full 16-slot LRU shader cache, 22 towers & ultra bloom",
  );

  companion object {
    fun fromId(id: String): RamGraphicsMode =
      entries.firstOrNull { it.id == id } ?: BALANCED
  }
}

enum class ThemeVisualMode(val label: String) {
  DARK("Obsidian Dark"),
  HIGH_CONTRAST_DARK("High Contrast Dark"),
  HIGH_CONTRAST_LIGHT("High Contrast Light"),
}

enum class ColorBlindMode(val label: String) {
  NONE("Standard Colors"),
  DEUTERANOPIA("Deuteranopia (Red-Green)"),
  PROTANOPIA("Protanopia (Red-Weak)"),
  TRITANOPIA("Tritanopia (Blue-Yellow)"),
}

enum class CollectionResolutionMode(
  val id: String,
  val label: String,
  val shortTag: String,
  val targetWidthPx: Int,
  val targetHeightPx: Int,
  val cardAspectRatio: Float,
  val bitmapMaxDim: Int,
  val arenaZoomScale: Float,
  val summary: String,
) {
  AUTO(
    id = "auto",
    label = "Auto (Device Native)",
    shortTag = "AUTO",
    targetWidthPx = 0,
    targetHeightPx = 0,
    cardAspectRatio = 16f / 9.5f,
    bitmapMaxDim = 960,
    arenaZoomScale = 1.0f,
    summary = "Adapts automatically to phone, foldable, or tablet displays (including Galaxy Tab A9+)",
  ),
  SD_480P(
    id = "sd_480",
    label = "480p SD (854×480)",
    shortTag = "480P",
    targetWidthPx = 854,
    targetHeightPx = 480,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 480,
    arenaZoomScale = 0.88f,
    summary = "Compact 16:9 low-overhead preset for older devices & maximum battery life",
  ),
  QHD_540P(
    id = "qhd_540",
    label = "540p qHD (960×540)",
    shortTag = "540P",
    targetWidthPx = 960,
    targetHeightPx = 540,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 540,
    arenaZoomScale = 0.91f,
    summary = "Balanced handheld qHD layout for slim screens and smooth frame pacing",
  ),
  HD_720(
    id = "hd_720",
    label = "720p HD (1280×720)",
    shortTag = "720P",
    targetWidthPx = 1280,
    targetHeightPx = 720,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 640,
    arenaZoomScale = 0.94f,
    summary = "Crisp 16:9 HD layout for phones and smooth battery performance",
  ),
  WXGA_800(
    id = "wxga_800",
    label = "800p Tablet (1280×800)",
    shortTag = "800P 16:10",
    targetWidthPx = 1280,
    targetHeightPx = 800,
    cardAspectRatio = 16f / 10f,
    bitmapMaxDim = 800,
    arenaZoomScale = 0.96f,
    summary = "Lightweight 16:10 tablet aspect ratio for 8–11\" Android tablets",
  ),
  HD_PLUS_900(
    id = "hd_plus_900",
    label = "900p HD+ (1600×900)",
    shortTag = "900P",
    targetWidthPx = 1600,
    targetHeightPx = 900,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 900,
    arenaZoomScale = 0.98f,
    summary = "Widescreen HD+ density bridging mobile and desktop showcase views",
  ),
  FHD_1080(
    id = "fhd_1080",
    label = "1080p FHD (1920×1080)",
    shortTag = "1080P",
    targetWidthPx = 1920,
    targetHeightPx = 1080,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 960,
    arenaZoomScale = 1.0f,
    summary = "Standard sharp 16:9 widescreen collection showcase & Arena framing",
  ),
  FHD_PLUS_20_9(
    id = "fhd_plus_2400",
    label = "1080p+ Tall (2400×1080)",
    shortTag = "20:9 FHD+",
    targetWidthPx = 2400,
    targetHeightPx = 1080,
    cardAspectRatio = 20f / 10.5f,
    bitmapMaxDim = 1080,
    arenaZoomScale = 1.02f,
    summary = "Modern 20:9 OLED smartphone cinema framing for wide banners",
  ),
  TABLET_WUXGA_1200(
    id = "wuxga_1200",
    label = "Tab A9+ 1200p (1920×1200)",
    shortTag = "1200P 16:10",
    targetWidthPx = 1920,
    targetHeightPx = 1200,
    cardAspectRatio = 16f / 10f,
    bitmapMaxDim = 1200,
    arenaZoomScale = 1.04f,
    summary = "Native 16:10 widescreen tuned specifically for Samsung Galaxy Tab A9+",
  ),
  QHD_1440(
    id = "qhd_1440",
    label = "1440p QHD (2560×1440)",
    shortTag = "1440P",
    targetWidthPx = 2560,
    targetHeightPx = 1440,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 1440,
    arenaZoomScale = 1.08f,
    summary = "Quad-HD high-density artwork sampling and crisper Arena perspective detail",
  ),
  WQXGA_1600(
    id = "wqxga_1600",
    label = "1600p Pro Tablet (2560×1600)",
    shortTag = "1600P 16:10",
    targetWidthPx = 2560,
    targetHeightPx = 1600,
    cardAspectRatio = 16f / 10f,
    bitmapMaxDim = 1600,
    arenaZoomScale = 1.10f,
    summary = "High-DPI 16:10 tablet widescreen for flagship large-screen slabs",
  ),
  ULTRAWIDE_1440(
    id = "uwqhd_1440",
    label = "Ultrawide 21:9 (3440×1440)",
    shortTag = "21:9 UWQHD",
    targetWidthPx = 3440,
    targetHeightPx = 1440,
    cardAspectRatio = 21f / 9.5f,
    bitmapMaxDim = 1720,
    arenaZoomScale = 1.12f,
    summary = "Panoramic 21:9 collection cards for Dex, ChromeOS, foldables & external displays",
  ),
  UHD_4K(
    id = "uhd_2160",
    label = "4K UHD (3840×2160)",
    shortTag = "4K UHD",
    targetWidthPx = 3840,
    targetHeightPx = 2160,
    cardAspectRatio = 16f / 9f,
    bitmapMaxDim = 1920,
    arenaZoomScale = 1.14f,
    summary = "Ultra-HD collection artwork decoding & multi-column wide viewport showcase",
  );

  companion object {
    fun fromId(id: String): CollectionResolutionMode =
      entries.firstOrNull { it.id == id } ?: AUTO
  }
}

enum class FullscreenMode(
  val id: String,
  val label: String,
  val summary: String,
) {
  APP_WIDE(
    id = "app_wide",
    label = "App-Wide Immersive",
    summary = "Hides Android status bar, nav pill, and Galaxy Tab taskbar across menus & Arena",
  ),
  ARENA_ONLY(
    id = "arena_only",
    label = "Arena Only",
    summary = "Shows OS system bars in menus and hides them during active Arena combat",
  ),
  OFF(
    id = "off",
    label = "Standard Window",
    summary = "Keeps system bars visible at all times while remaining edge-to-edge safe",
  );

  companion object {
    fun fromId(id: String): FullscreenMode =
      entries.firstOrNull { it.id == id } ?: APP_WIDE
  }
}

@Immutable
data class AppSettings(
  // 1. Controls
  val autoAimEnabled: Boolean = true,
  val autoFireEnabled: Boolean = true,
  val touchCanvasAimEnabled: Boolean = true,
  val leftHandedDeck: Boolean = false,
  val joystickScale: Float = 1.0f,
  val buttonScale: Float = 1.0f,
  val moveSensitivity: Float = 1.0f,
  val hapticFeedbackEnabled: Boolean = true,

  // 2. Performance
  val targetFpsCap: Int = 60,
  val particleDensity: ParticleDensity = ParticleDensity.HIGH,
  val showTacticalGrid: Boolean = true,
  val showMiniRadar: Boolean = true,
  val showFpsCounter: Boolean = false,

  // 3. Graphics & Visual
  val arenaRenderMode: ArenaRenderMode = ArenaRenderMode.PERSPECTIVE_3D,
  val cameraPerspective: CameraPerspective = CameraPerspective.THIRD_PERSON,
  val multiCamPreset: MultiCameraPreset = MultiCameraPreset.PRIMARY,
  val multiCamPipEnabled: Boolean = false,
  val cameraLookSensitivity: Float = 1.0f,
  val cameraLockToAim: Boolean = false,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.ULTRA,
  val ramGraphicsMode: RamGraphicsMode = RamGraphicsMode.BALANCED,
  val ramGraphicsBudgetMb: Int = 256,
  val ramShaderCacheEnabled: Boolean = true,
  val themeMode: ThemeVisualMode = ThemeVisualMode.DARK,
  val dynamicGlowEffects: Boolean = true,
  val hudOpacity: Float = 0.92f,
  val screenMarginDp: Int = 0,

  // 4. Accessibility & Health Support
  val reduceFlashes: Boolean = false,
  val reduceMotion: Boolean = false,
  val colorBlindMode: ColorBlindMode = ColorBlindMode.NONE,
  val highContrastMode: Boolean = false,
  val textScale: Float = 1.0f,
  val gameSpeedMultiplier: Float = 1.0f,
  val simplifiedHud: Boolean = false,
  val alwaysShowActionCues: Boolean = true,
  val assistShieldBoost: Boolean = false,

  // 5. Free App Protection & Privacy
  val screenCaptureShield: Boolean = false,
  val chatSafetyFilter: Boolean = true,

  // 6. Audio, Soundtrack & Fullscreen Display
  val musicEnabled: Boolean = true,
  val musicVolume: Float = 0.22f,
  val selectedMusicTrack: Int = 0, // 0 = Auto Cycle, 1 = My Feelings of Music, 2 = Destiny Legendary Stories 1
  val immersiveFullscreen: Boolean = true,
  val fullscreenMode: FullscreenMode = FullscreenMode.APP_WIDE,
  val collectionResolutionMode: CollectionResolutionMode = CollectionResolutionMode.AUTO,
  val menuScale: Float = 1.0f,

  // 7. World Region, Multi-Server & Region Default Auto-Tuning
  val selectedRegionId: String = WorldRegion.NA_EAST.id,
  val selectedServerId: String = "srv_na_east_1",
  val useRegionDefaultSettings: Boolean = true,

  // 8. Language & Localization
  val selectedLanguageCode: String = AppLanguage.ENGLISH.code,

  // 9. Controller & Virtual Gamepad Customization
  val controllerStyle: String = "console_gamepad",
  val controllerOpacity: Float = 0.82f,
  val controllerScale: Float = 0.85f,
  val controllerShowDpad: Boolean = false,
  val controllerSpacingDp: Int = 4,
  val controllerButtonShape: String = "gamepad_circle", // "gamepad_circle", "tactical_hex", "pill"
  val controllerActionA: String = "fire",
  val controllerActionB: String = "melee",
  val controllerActionX: String = "power",
  val controllerActionY: String = "interact",
  val controllerActionL1: String = "dash",
  val controllerActionR1: String = "magic",
  val controllerActionL2: String = "tactical",
  val controllerActionR2: String = "lethal",

  // 10. UnknownOS Desktop & Free Browser Customization
  val osPreferredBrowser: String = "firefox",
  val osDesktopTheme: String = "tactical_noir",
  val osDockPosition: String = "bottom",
  val osWindowBlur: Boolean = true,
  val osClock24H: Boolean = true,
  val osSoundScheme: String = "tactical",
  val osDisplayScaling: Float = 1.0f,
) {
  fun shouldHideSystemBars(inArena: Boolean): Boolean =
    immersiveFullscreen && when (fullscreenMode) {
      FullscreenMode.APP_WIDE -> true
      FullscreenMode.ARENA_ONLY -> inArena
      FullscreenMode.OFF -> false
    }

  val activeLanguage: AppLanguage
    get() = AppLanguage.fromCode(selectedLanguageCode)

  val activeRegion: WorldRegion
    get() = WorldRegion.fromId(selectedRegionId)

  val activeServer: RegionalServerSpec
    get() = RegionalServerCatalog.serverById(selectedServerId).let { srv ->
      if (srv.region == activeRegion) srv else RegionalServerCatalog.defaultServerFor(activeRegion)
    }

  val effectiveDarkTheme: Boolean
    get() = themeMode != ThemeVisualMode.HIGH_CONTRAST_LIGHT

  val effectiveHighContrast: Boolean
    get() = highContrastMode ||
      themeMode == ThemeVisualMode.HIGH_CONTRAST_DARK ||
      themeMode == ThemeVisualMode.HIGH_CONTRAST_LIGHT
}

object AppSettingsPresets {
  fun photosensitiveSafe(current: AppSettings): AppSettings = current.copy(
    reduceFlashes = true,
    reduceMotion = true,
    dynamicGlowEffects = false,
    particleDensity = ParticleDensity.REDUCED,
    graphicsQuality = GraphicsQuality.MEDIUM,
    simplifiedHud = true,
  )

  fun motorAssist(current: AppSettings): AppSettings = current.copy(
    autoAimEnabled = true,
    autoFireEnabled = true,
    touchCanvasAimEnabled = true,
    joystickScale = 1.3f,
    buttonScale = 1.3f,
    moveSensitivity = 1.15f,
    gameSpeedMultiplier = 0.75f,
    assistShieldBoost = true,
  )

  fun lowVisionContrast(current: AppSettings): AppSettings = current.copy(
    highContrastMode = true,
    themeMode = ThemeVisualMode.HIGH_CONTRAST_DARK,
    textScale = 1.3f,
    buttonScale = 1.2f,
    joystickScale = 1.2f,
    alwaysShowActionCues = true,
    dynamicGlowEffects = false,
    showTacticalGrid = false,
  )

  fun maxBatteryPerformance(): AppSettings = AppSettings(
    targetFpsCap = 30,
    particleDensity = ParticleDensity.OFF,
    graphicsQuality = GraphicsQuality.LOW,
    ramGraphicsMode = RamGraphicsMode.LOW_RAM_BOOST,
    ramGraphicsBudgetMb = 128,
    ramShaderCacheEnabled = false,
    dynamicGlowEffects = false,
    showTacticalGrid = false,
    showMiniRadar = true,
    showFpsCounter = true,
  )

  fun forRegion(current: AppSettings, region: WorldRegion): AppSettings {
    val profile = region.defaultProfile
    val density = runCatching { ParticleDensity.valueOf(profile.particleDensityName) }
      .getOrDefault(current.particleDensity)
    return current.copy(
      targetFpsCap = profile.targetFpsCap,
      autoAimEnabled = profile.autoAimEnabled,
      particleDensity = density,
      showTacticalGrid = profile.showTacticalGrid,
      showMiniRadar = profile.showMiniRadar,
      gameSpeedMultiplier = profile.gameSpeedMultiplier,
      assistShieldBoost = profile.assistShieldBoost,
      reduceMotion = profile.reduceMotion,
    )
  }

  fun defaults(): AppSettings = AppSettings()
}

@Immutable
data class AccessibleArenaPalette(
  val playerAccent: Color,
  val playerSecondary: Color,
  val hostile: Color,
  val boss: Color,
  val dropBuff: Color,
  val dropHazard: Color,
  val enemyShot: Color,
  val safeExfil: Color,
  val radarPlayer: Color,
)

fun resolveArenaPalette(
  worldAccent: Color,
  worldSecondary: Color,
  settings: AppSettings,
): AccessibleArenaPalette {
  val palette = when (settings.colorBlindMode) {
    ColorBlindMode.NONE -> AccessibleArenaPalette(
      playerAccent = worldAccent,
      playerSecondary = worldSecondary,
      hostile = Color(0xFFFF3D71),
      boss = Color(0xFF00E5FF),
      dropBuff = Color(0xFFFFD54F),
      dropHazard = Color(0xFFFF3D71),
      enemyShot = Color(0xFFFF1744),
      safeExfil = Color(0xFF00E676),
      radarPlayer = Color(0xFF00E676),
    )
    ColorBlindMode.DEUTERANOPIA, ColorBlindMode.PROTANOPIA -> AccessibleArenaPalette(
      // Okabe-Ito inspired sky blue + orange-amber vs bright yellow/cyan contrast
      playerAccent = Color(0xFF56B4E9),
      playerSecondary = Color(0xFFF0E442),
      hostile = Color(0xFFE69F00),
      boss = Color(0xFFD55E00),
      dropBuff = Color(0xFFF0E442),
      dropHazard = Color(0xFFCC79A7),
      enemyShot = Color(0xFFD55E00),
      safeExfil = Color(0xFF56B4E9),
      radarPlayer = Color(0xFF56B4E9),
    )
    ColorBlindMode.TRITANOPIA -> AccessibleArenaPalette(
      // Crimson / Aqua / White contrast (avoids blue-yellow confusion)
      playerAccent = Color(0xFF00E5FF),
      playerSecondary = Color(0xFFFF4081),
      hostile = Color(0xFFFF3D71),
      boss = Color(0xFFFFFFFF),
      dropBuff = Color(0xFF00E5FF),
      dropHazard = Color(0xFFFF1744),
      enemyShot = Color(0xFFFF1744),
      safeExfil = Color(0xFF80D8FF),
      radarPlayer = Color(0xFF00E5FF),
    )
  }
  return if (settings.effectiveHighContrast) {
    palette.copy(
      playerAccent = if (settings.colorBlindMode == ColorBlindMode.NONE) Color(0xFF00F0FF) else palette.playerAccent,
      hostile = if (settings.colorBlindMode == ColorBlindMode.NONE) Color(0xFFFFCC00) else palette.hostile,
      enemyShot = Color(0xFFFFFFFF),
      safeExfil = Color(0xFF00FF88),
    )
  } else {
    palette
  }
}

class AppSettingsStore(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(loadFromPrefs())
  val settings: StateFlow<AppSettings> = _settings.asStateFlow()

  val current: AppSettings
    get() = _settings.value

  fun update(transform: (AppSettings) -> AppSettings) {
    val next = sanitize(transform(_settings.value))
    _settings.value = next
    saveToPrefs(next)
  }

  fun replace(nextSettings: AppSettings) {
    val clean = sanitize(nextSettings)
    _settings.value = clean
    saveToPrefs(clean)
  }

  fun resetDefaults() {
    replace(AppSettings())
  }

  fun selectRegion(regionId: String, serverId: String? = null) {
    val region = WorldRegion.fromId(regionId)
    val regionServers = RegionalServerCatalog.serversForRegion(region)
    val chosenServer = regionServers.firstOrNull { it.id == serverId } ?: regionServers.first()
    update { current ->
      val updatedBase = current.copy(
        selectedRegionId = region.id,
        selectedServerId = chosenServer.id,
      )
      if (updatedBase.useRegionDefaultSettings) {
        AppSettingsPresets.forRegion(updatedBase, region)
      } else {
        updatedBase
      }
    }
  }

  fun selectServer(serverId: String) {
    val srv = RegionalServerCatalog.serverById(serverId)
    selectRegion(srv.region.id, srv.id)
  }

  fun setUseRegionDefaultSettings(enabled: Boolean) {
    update { current ->
      val updated = current.copy(useRegionDefaultSettings = enabled)
      if (enabled) AppSettingsPresets.forRegion(updated, updated.activeRegion) else updated
    }
  }

  fun selectLanguage(code: String) {
    val resolved = AppLanguage.fromCode(code)
    update { current ->
      current.copy(selectedLanguageCode = resolved.code)
    }
  }

  private fun sanitizeFloat(value: Float, min: Float, max: Float, fallback: Float): Float =
    if (value.isFinite()) value.coerceIn(min, max) else fallback

  private fun sanitize(s: AppSettings): AppSettings {
    val normalizedFullscreenMode = if (!s.immersiveFullscreen) {
      FullscreenMode.OFF
    } else {
      s.fullscreenMode
    }
    return s.copy(
      joystickScale = sanitizeFloat(s.joystickScale, 0.8f, 1.4f, 1.0f),
      buttonScale = sanitizeFloat(s.buttonScale, 1.0f, 1.35f, 1.0f),
      moveSensitivity = sanitizeFloat(s.moveSensitivity, 0.6f, 1.6f, 1.0f),
      cameraLookSensitivity = sanitizeFloat(s.cameraLookSensitivity, 0.5f, 2.0f, 1.0f),
      targetFpsCap = when {
        s.targetFpsCap <= 30 -> 30
        s.targetFpsCap >= 120 -> 120
        else -> 60
      },
      ramGraphicsBudgetMb = s.ramGraphicsBudgetMb.coerceIn(64, 1024),
      hudOpacity = sanitizeFloat(s.hudOpacity, 0.6f, 1.0f, 0.92f),
      screenMarginDp = s.screenMarginDp.coerceIn(0, 16),
      textScale = sanitizeFloat(s.textScale, 1.0f, 1.4f, 1.0f),
      menuScale = sanitizeFloat(s.menuScale, 0.75f, 1.35f, 1.0f),
      gameSpeedMultiplier = sanitizeFloat(s.gameSpeedMultiplier, 0.55f, 1.3f, 1.0f),
      musicVolume = sanitizeFloat(s.musicVolume, 0.0f, 0.70f, 0.22f),
      selectedMusicTrack = s.selectedMusicTrack.coerceIn(0, 2),
      fullscreenMode = normalizedFullscreenMode,
      immersiveFullscreen = normalizedFullscreenMode != FullscreenMode.OFF,
      selectedLanguageCode = AppLanguage.fromCode(s.selectedLanguageCode).code,
      controllerStyle = s.controllerStyle.takeIf { it in setOf("console_gamepad", "codm_tactical", "floating_classic") } ?: "console_gamepad",
      controllerOpacity = sanitizeFloat(s.controllerOpacity, 0.30f, 1.0f, 0.85f),
      controllerScale = sanitizeFloat(s.controllerScale, 0.65f, 1.40f, 0.85f),
      controllerSpacingDp = s.controllerSpacingDp.coerceIn(2, 14),
      controllerButtonShape = s.controllerButtonShape.takeIf { it in setOf("gamepad_circle", "tactical_hex", "pill") } ?: "gamepad_circle",
      controllerActionA = s.controllerActionA.ifBlank { "fire" },
      controllerActionB = s.controllerActionB.ifBlank { "melee" },
      controllerActionX = s.controllerActionX.ifBlank { "power" },
      controllerActionY = s.controllerActionY.ifBlank { "interact" },
      controllerActionL1 = s.controllerActionL1.ifBlank { "dash" },
      controllerActionR1 = s.controllerActionR1.ifBlank { "magic" },
      controllerActionL2 = s.controllerActionL2.ifBlank { "tactical" },
      controllerActionR2 = s.controllerActionR2.ifBlank { "lethal" },
      osPreferredBrowser = s.osPreferredBrowser.ifBlank { "firefox" },
      osDesktopTheme = s.osDesktopTheme.ifBlank { "tactical_noir" },
      osDockPosition = s.osDockPosition.ifBlank { "bottom" },
      osWindowBlur = s.osWindowBlur,
      osClock24H = s.osClock24H,
      osSoundScheme = s.osSoundScheme.ifBlank { "tactical" },
      osDisplayScaling = sanitizeFloat(s.osDisplayScaling, 0.75f, 1.50f, 1.0f),
    )
  }

  private fun loadFromPrefs(): AppSettings {
    val d = AppSettings()
    return sanitize(
      AppSettings(
        autoAimEnabled = prefs.getBoolean("auto_aim", d.autoAimEnabled),
        autoFireEnabled = prefs.getBoolean("auto_fire", d.autoFireEnabled),
        touchCanvasAimEnabled = prefs.getBoolean("touch_aim", d.touchCanvasAimEnabled),
        leftHandedDeck = prefs.getBoolean("left_handed", d.leftHandedDeck),
        joystickScale = prefs.getFloat("joystick_scale", d.joystickScale),
        buttonScale = prefs.getFloat("button_scale", d.buttonScale),
        moveSensitivity = prefs.getFloat("move_sens", d.moveSensitivity),
        hapticFeedbackEnabled = prefs.getBoolean("haptics", d.hapticFeedbackEnabled),
        targetFpsCap = prefs.getInt("fps_cap", d.targetFpsCap),
        particleDensity = runCatching {
          ParticleDensity.valueOf(prefs.getString("particle_density", d.particleDensity.name) ?: d.particleDensity.name)
        }.getOrDefault(d.particleDensity),
        showTacticalGrid = prefs.getBoolean("tactical_grid", d.showTacticalGrid),
        showMiniRadar = prefs.getBoolean("mini_radar", d.showMiniRadar),
        showFpsCounter = prefs.getBoolean("fps_counter", d.showFpsCounter),
        arenaRenderMode = runCatching {
          ArenaRenderMode.fromId(prefs.getString("arena_render_mode", d.arenaRenderMode.id) ?: d.arenaRenderMode.id)
        }.getOrDefault(d.arenaRenderMode),
        cameraPerspective = runCatching {
          CameraPerspective.fromId(prefs.getString("camera_perspective", d.cameraPerspective.id) ?: d.cameraPerspective.id)
        }.getOrDefault(d.cameraPerspective),
        multiCamPreset = runCatching {
          MultiCameraPreset.fromId(prefs.getString("multi_cam_preset", d.multiCamPreset.id) ?: d.multiCamPreset.id)
        }.getOrDefault(d.multiCamPreset),
        multiCamPipEnabled = prefs.getBoolean("multi_cam_pip", d.multiCamPipEnabled),
        cameraLookSensitivity = prefs.getFloat("camera_look_sens", d.cameraLookSensitivity),
        cameraLockToAim = prefs.getBoolean("camera_lock_aim", d.cameraLockToAim),
        graphicsQuality = runCatching {
          GraphicsQuality.valueOf(prefs.getString("gfx_quality", d.graphicsQuality.name) ?: d.graphicsQuality.name)
        }.getOrDefault(d.graphicsQuality),
        ramGraphicsMode = runCatching {
          RamGraphicsMode.fromId(prefs.getString("ram_gfx_mode", d.ramGraphicsMode.id) ?: d.ramGraphicsMode.id)
        }.getOrDefault(d.ramGraphicsMode),
        ramGraphicsBudgetMb = prefs.getInt("ram_gfx_budget_mb", d.ramGraphicsBudgetMb),
        ramShaderCacheEnabled = prefs.getBoolean("ram_shader_cache", d.ramShaderCacheEnabled),
        themeMode = runCatching {
          ThemeVisualMode.valueOf(prefs.getString("theme_mode", d.themeMode.name) ?: d.themeMode.name)
        }.getOrDefault(d.themeMode),
        dynamicGlowEffects = prefs.getBoolean("dynamic_glow", d.dynamicGlowEffects),
        hudOpacity = prefs.getFloat("hud_opacity", d.hudOpacity),
        screenMarginDp = prefs.getInt("screen_margin", d.screenMarginDp),
        reduceFlashes = prefs.getBoolean("reduce_flashes", d.reduceFlashes),
        reduceMotion = prefs.getBoolean("reduce_motion", d.reduceMotion),
        colorBlindMode = runCatching {
          ColorBlindMode.valueOf(prefs.getString("color_blind", d.colorBlindMode.name) ?: d.colorBlindMode.name)
        }.getOrDefault(d.colorBlindMode),
        highContrastMode = prefs.getBoolean("high_contrast", d.highContrastMode),
        textScale = prefs.getFloat("text_scale", d.textScale),
        gameSpeedMultiplier = prefs.getFloat("game_speed", d.gameSpeedMultiplier),
        simplifiedHud = prefs.getBoolean("simplified_hud", d.simplifiedHud),
        alwaysShowActionCues = prefs.getBoolean("action_cues", d.alwaysShowActionCues),
        assistShieldBoost = prefs.getBoolean("assist_shield", d.assistShieldBoost),
        screenCaptureShield = prefs.getBoolean("screen_capture_shield", d.screenCaptureShield),
        chatSafetyFilter = prefs.getBoolean("chat_safety_filter", d.chatSafetyFilter),
        musicEnabled = prefs.getBoolean("music_enabled", d.musicEnabled),
        musicVolume = prefs.getFloat("music_volume", d.musicVolume),
        selectedMusicTrack = prefs.getInt("selected_music_track", d.selectedMusicTrack),
        immersiveFullscreen = prefs.getBoolean("immersive_fullscreen", d.immersiveFullscreen),
        fullscreenMode = runCatching {
          FullscreenMode.fromId(prefs.getString("fullscreen_mode", d.fullscreenMode.id) ?: d.fullscreenMode.id)
        }.getOrDefault(d.fullscreenMode),
        collectionResolutionMode = runCatching {
          CollectionResolutionMode.fromId(
            prefs.getString("collection_resolution_mode", d.collectionResolutionMode.id)
              ?: d.collectionResolutionMode.id
          )
        }.getOrDefault(d.collectionResolutionMode),
        menuScale = prefs.getFloat("menu_scale", d.menuScale),
        selectedRegionId = prefs.getString("selected_region_id", d.selectedRegionId) ?: d.selectedRegionId,
        selectedServerId = prefs.getString("selected_server_id", d.selectedServerId) ?: d.selectedServerId,
        useRegionDefaultSettings = prefs.getBoolean("use_region_defaults", d.useRegionDefaultSettings),
        selectedLanguageCode = prefs.getString("selected_language_code", d.selectedLanguageCode) ?: d.selectedLanguageCode,
        controllerStyle = prefs.getString("controller_style", d.controllerStyle) ?: d.controllerStyle,
        controllerOpacity = prefs.getFloat("controller_opacity", d.controllerOpacity),
        controllerScale = prefs.getFloat("controller_scale", d.controllerScale),
        controllerShowDpad = prefs.getBoolean("controller_show_dpad", d.controllerShowDpad),
        controllerSpacingDp = prefs.getInt("controller_spacing_dp", d.controllerSpacingDp),
        controllerButtonShape = prefs.getString("controller_button_shape", d.controllerButtonShape) ?: d.controllerButtonShape,
        controllerActionA = prefs.getString("controller_action_a", d.controllerActionA) ?: d.controllerActionA,
        controllerActionB = prefs.getString("controller_action_b", d.controllerActionB) ?: d.controllerActionB,
        controllerActionX = prefs.getString("controller_action_x", d.controllerActionX) ?: d.controllerActionX,
        controllerActionY = prefs.getString("controller_action_y", d.controllerActionY) ?: d.controllerActionY,
        controllerActionL1 = prefs.getString("controller_action_l1", d.controllerActionL1) ?: d.controllerActionL1,
        controllerActionR1 = prefs.getString("controller_action_r1", d.controllerActionR1) ?: d.controllerActionR1,
        controllerActionL2 = prefs.getString("controller_action_l2", d.controllerActionL2) ?: d.controllerActionL2,
        controllerActionR2 = prefs.getString("controller_action_r2", d.controllerActionR2) ?: d.controllerActionR2,
        osPreferredBrowser = prefs.getString("os_preferred_browser", d.osPreferredBrowser) ?: d.osPreferredBrowser,
        osDesktopTheme = prefs.getString("os_desktop_theme", d.osDesktopTheme) ?: d.osDesktopTheme,
        osDockPosition = prefs.getString("os_dock_position", d.osDockPosition) ?: d.osDockPosition,
        osWindowBlur = prefs.getBoolean("os_window_blur", d.osWindowBlur),
        osClock24H = prefs.getBoolean("os_clock_24h", d.osClock24H),
        osSoundScheme = prefs.getString("os_sound_scheme", d.osSoundScheme) ?: d.osSoundScheme,
        osDisplayScaling = prefs.getFloat("os_display_scaling", d.osDisplayScaling),
      )
    )
  }

  private fun saveToPrefs(s: AppSettings) {
    prefs.edit {
      putBoolean("auto_aim", s.autoAimEnabled)
      putBoolean("auto_fire", s.autoFireEnabled)
      putBoolean("touch_aim", s.touchCanvasAimEnabled)
      putBoolean("left_handed", s.leftHandedDeck)
      putFloat("joystick_scale", s.joystickScale)
      putFloat("button_scale", s.buttonScale)
      putFloat("move_sens", s.moveSensitivity)
      putBoolean("haptics", s.hapticFeedbackEnabled)
      putInt("fps_cap", s.targetFpsCap)
      putString("particle_density", s.particleDensity.name)
      putBoolean("tactical_grid", s.showTacticalGrid)
      putBoolean("mini_radar", s.showMiniRadar)
      putBoolean("fps_counter", s.showFpsCounter)
      putString("arena_render_mode", s.arenaRenderMode.id)
      putString("camera_perspective", s.cameraPerspective.id)
      putString("multi_cam_preset", s.multiCamPreset.id)
      putBoolean("multi_cam_pip", s.multiCamPipEnabled)
      putFloat("camera_look_sens", s.cameraLookSensitivity)
      putBoolean("camera_lock_aim", s.cameraLockToAim)
      putString("gfx_quality", s.graphicsQuality.name)
      putString("ram_gfx_mode", s.ramGraphicsMode.id)
      putInt("ram_gfx_budget_mb", s.ramGraphicsBudgetMb)
      putBoolean("ram_shader_cache", s.ramShaderCacheEnabled)
      putString("theme_mode", s.themeMode.name)
      putBoolean("dynamic_glow", s.dynamicGlowEffects)
      putFloat("hud_opacity", s.hudOpacity)
      putInt("screen_margin", s.screenMarginDp)
      putBoolean("reduce_flashes", s.reduceFlashes)
      putBoolean("reduce_motion", s.reduceMotion)
      putString("color_blind", s.colorBlindMode.name)
      putBoolean("high_contrast", s.highContrastMode)
      putFloat("text_scale", s.textScale)
      putFloat("game_speed", s.gameSpeedMultiplier)
      putBoolean("simplified_hud", s.simplifiedHud)
      putBoolean("action_cues", s.alwaysShowActionCues)
      putBoolean("assist_shield", s.assistShieldBoost)
      putBoolean("screen_capture_shield", s.screenCaptureShield)
      putBoolean("chat_safety_filter", s.chatSafetyFilter)
      putBoolean("music_enabled", s.musicEnabled)
      putFloat("music_volume", s.musicVolume)
      putInt("selected_music_track", s.selectedMusicTrack)
      putBoolean("immersive_fullscreen", s.immersiveFullscreen)
      putString("fullscreen_mode", s.fullscreenMode.id)
      putString("collection_resolution_mode", s.collectionResolutionMode.id)
      putFloat("menu_scale", s.menuScale)
      putString("selected_region_id", s.selectedRegionId)
      putString("selected_server_id", s.selectedServerId)
      putBoolean("use_region_defaults", s.useRegionDefaultSettings)
      putString("selected_language_code", s.selectedLanguageCode)
      putString("controller_style", s.controllerStyle)
      putFloat("controller_opacity", s.controllerOpacity)
      putFloat("controller_scale", s.controllerScale)
      putBoolean("controller_show_dpad", s.controllerShowDpad)
      putInt("controller_spacing_dp", s.controllerSpacingDp)
      putString("controller_button_shape", s.controllerButtonShape)
      putString("controller_action_a", s.controllerActionA)
      putString("controller_action_b", s.controllerActionB)
      putString("controller_action_x", s.controllerActionX)
      putString("controller_action_y", s.controllerActionY)
      putString("controller_action_l1", s.controllerActionL1)
      putString("controller_action_r1", s.controllerActionR1)
      putString("controller_action_l2", s.controllerActionL2)
      putString("controller_action_r2", s.controllerActionR2)
      putString("os_preferred_browser", s.osPreferredBrowser)
      putString("os_desktop_theme", s.osDesktopTheme)
      putString("os_dock_position", s.osDockPosition)
      putBoolean("os_window_blur", s.osWindowBlur)
      putBoolean("os_clock_24h", s.osClock24H)
      putString("os_sound_scheme", s.osSoundScheme)
      putFloat("os_display_scaling", s.osDisplayScaling)
    }
  }

  companion object {
    const val PREFS_NAME = "unknown_os_app_settings"
  }
}
