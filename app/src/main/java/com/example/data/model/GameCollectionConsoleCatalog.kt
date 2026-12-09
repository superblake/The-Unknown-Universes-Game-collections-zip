package com.example.data.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

enum class GameFileSource(
  val id: String,
  val badgeLabel: String,
  val detailLabel: String,
) {
  USER_IMPORTED_FILE(
    id = "user_imported_file",
    badgeLabel = "USER FILE",
    detailLabel = "Playing from Mounted User Game File",
  ),
  COLLECTION_FALLBACK_FILE(
    id = "collection_fallback_file",
    badgeLabel = "COLLECTION FILE",
    detailLabel = "Playing via Built-In Game Collections File",
  ),
}

enum class CollectionMechanicKind(
  val id: String,
  val label: String,
  val accentHex: Long,
) {
  ARC_CONDUIT_OVERLOAD("arc_conduit", "Voltaic Conduit Overload", 0xFF38BDF8),
  BIOMASS_CONSUME("biomass_consume", "Blacklight Biomass Siphon", 0xFFFF1744),
  FREEFLOW_COUNTER("freeflow_counter", "Arkham Freeflow Crit Streak", 0xFFFFD54F),
  WEB_ZIP_MOMENTUM("web_zip_momentum", "Web-Zip Aerial Acuity", 0xFFFF3D71),
  KRYPTONIAN_SOLAR("kryptonian_solar", "Fortress Solar Overcharge", 0xFF29B6F6),
  RIG_STASIS_PIERCE("rig_stasis_pierce", "RIG Stasis & Limb Pierce", 0xFF00E5FF),
  AETHER_PACK_PUNCH("aether_pack_punch", "115 Pack-a-Punch Cadence", 0xFF7C4DFF),
  LIBERTY_HEAT_HEIST("liberty_heat_heist", "Liberty Heat & Chaos Heist", 0xFFFFAB40),
  SPARTAN_RAGE_CRUCIBLE("spartan_rage", "Spartan & Shao Fury Surge", 0xFFFF5252),
  KYBER_FORCE_DEFLECT("kyber_force", "Kyber Force Deflect & Haste", 0xFFE040FB),
  GUARDIAN_LIGHT_WELL("guardian_light", "Guardian Ghost Light Well", 0xFF00E5FF),
  BRICK_STUD_MASTER("brick_stud_master", "Master Builder Stud Snap", 0xFFFFD54F),
  ABYSS_TORCH_DELVE("abyss_torch_delve", "Abyss Torch & ZED Focus", 0xFFFF8F00),
  TOXIC_SURVIVAL_AIRDROP("toxic_airdrop", "Outbreak Gas Guard & Airdrop", 0xFF69F0AE),
  MARVEL_HERO_FUSION("marvel_fusion", "Stark & Alliance Nano-Fusion", 0xFFFF6D00),
  CHRONO_CHEVRON_FLUX("chrono_chevron", "Chrono 7-Chevron Spirit Flux", 0xFF00E676),
}

@Immutable
data class ImportedCollectionGameFile(
  val gameId: String,
  val consoleId: String,
  val fileName: String,
  val fileExtension: String,
  val fileFormat: String,
  val fileSizeBytes: Long,
  val checksumHex: String,
  val detectedSignature: String,
  val detectedTitle: String,
  val uriString: String? = null,
  val overrideDamageMult: Float = 1.08f,
  val overrideSpeedMult: Float = 1.04f,
  val overrideGravityScale: Float = 1.0f,
  val overrideFireRateMult: Float = 1.06f,
  val overrideEssenceMult: Float = 1.15f,
  val overrideStartingWave: Int = 1,
  val importedAtMillis: Long = 0L,
) {
  fun formattedSize(): String = when {
    fileSizeBytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", fileSizeBytes / (1024.0 * 1024.0 * 1024.0))
    fileSizeBytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", fileSizeBytes / (1024.0 * 1024.0))
    fileSizeBytes >= 1024L -> String.format(Locale.US, "%.1f KB", fileSizeBytes / 1024.0)
    else -> "$fileSizeBytes B"
  }
}

@Immutable
data class ConsoleEnvironmentProfile(
  val envId: String,
  val environmentTitle: String,
  val visualThemeSummary: String,
  val overlayStyleTag: String,
  val skyTintHex: Long,
  val horizonGlowHex: Long,
  val floorTintHex: Long,
  val scanlineAlpha: Float = 0.0f,
  val ribbonWaveAlpha: Float = 0.14f,
)

@Immutable
data class CollectionConsoleProfile(
  val id: String,
  val name: String,
  val shortTag: String,
  val manufacturer: String,
  val architectureNote: String,
  val biosFirmwareId: String,
  val shaderProfile: String,
  val supportedExtensions: List<String>,
  val controllerLayout: List<String>,
  val linkedCollectionWorldIds: List<String>,
  val frameRateTarget: Int,
  val hardwareBoostNote: String,
  val accentHex: Long,
  val environment: ConsoleEnvironmentProfile = ConsoleEnvironmentProfile(
    envId = "${id}_env",
    environmentTitle = "$shortTag Hardware Environment",
    visualThemeSummary = shaderProfile,
    overlayStyleTag = "CORE",
    skyTintHex = 0xFF0A1424,
    horizonGlowHex = accentHex,
    floorTintHex = 0xFF132238,
  ),
) {
  fun supportsWorld(worldId: String): Boolean =
    worldId in linkedCollectionWorldIds || linkedCollectionWorldIds.isEmpty()

  fun supportsExtension(ext: String): Boolean {
    val clean = ext.trim().lowercase(Locale.US).removePrefix(".")
    return clean in supportedExtensions || clean == "gcol" || clean == "json" || clean == "zip"
  }
}

@Immutable
data class CollectionGameProfile(
  val gameId: String,
  val title: String,
  val collectionGroup: String,
  val defaultConsoleId: String,
  val supportedConsoleIds: List<String>,
  val mechanicKind: CollectionMechanicKind,
  val signatureAbilityName: String,
  val signatureCodeSummary: String,
  val defaultFileName: String,
  val defaultFormatTag: String,
  val virtualFileSizeBytes: Long,
  val acceptedExtensions: List<String>,
  val baseDamageMult: Float = 1.0f,
  val baseMoveMult: Float = 1.0f,
  val baseFireRateMult: Float = 1.0f,
  val baseShieldMult: Float = 1.0f,
  val gravityScale: Float = 1.0f,
  val flightBoostMult: Float = 1.0f,
  val spiritHasteMult: Float = 1.0f,
  val essenceMult: Float = 1.0f,
  val passiveTickIntervalTicks: Float = 180f,
  val hazardResistance: Float = 0.15f,
  val accentHex: Long = 0xFF00E5FF,
) {
  fun fallbackChecksumHex(): String =
    Integer.toHexString((gameId.hashCode() * 31) xor defaultFileName.hashCode())
      .uppercase(Locale.US)
      .padStart(8, '0')
}

@Immutable
data class ResolvedGameLaunchConfig(
  val gameProfile: CollectionGameProfile,
  val consoleProfile: CollectionConsoleProfile,
  val fileSource: GameFileSource,
  val activeFileName: String,
  val activeFileFormat: String,
  val activeChecksumHex: String,
  val activeFileSizeLabel: String,
  val detectedSignature: String,
  val effectiveDamageMult: Float,
  val effectiveMoveMult: Float,
  val effectiveFireRateMult: Float,
  val effectiveShieldMult: Float,
  val effectiveGravityScale: Float,
  val effectiveEssenceMult: Float,
  val effectiveStartingWave: Int,
  val hudSourceTag: String,
  val importedRecord: ImportedCollectionGameFile? = null,
) {
  val isUsingUserFile: Boolean
    get() = fileSource == GameFileSource.USER_IMPORTED_FILE
}

object GameCollectionConsoleCatalog {

  val collectionConsoles: List<CollectionConsoleProfile> = listOf(
    CollectionConsoleProfile(
      id = "ps3_cell_rsx",
      name = "PlayStation 3 (Cell B.E. / RSX Collection Deck)",
      shortTag = "PS3-CELL",
      manufacturer = "Sony / Cell SPU Bridge",
      architectureNote = "Rebuilt for inFAMOUS 1-2, Star Wars Force Unleashed I-II, GTA IV Liberty City, Arkham Origins/Asylum, BO1/BO2 Zombies, and Dead Space.",
      biosFirmwareId = "CELL_LV2_CFW_4.91",
      shaderProfile = "RSX 720p Vol-Bloom + Conduit Rim Light",
      supportedExtensions = listOf("iso", "bin", "cue", "pkg", "rap", "self", "sfb", "edat", "gcol", "json", "zip"),
      controllerLayout = listOf("× Cross (Jump/Glide)", "○ Circle (Dash/Crouch)", "□ Square (Interact/Pack)", "△ Triangle (Spirit/Switch)", "L1/R1", "L2/R2"),
      linkedCollectionWorldIds = listOf(
        "empire_city_infamous",
        "aegis_starblade",
        "gotham_arkham",
        "cod_bo1",
        "cod_bo2",
        "dead_space_ishimura",
        "mr_crossover_nexus",
      ),
      frameRateTarget = 60,
      hardwareBoostNote = "SPU-assisted Arc Chains & Telekinesis Physics",
      accentHex = 0xFF38BDF8,
      environment = ConsoleEnvironmentProfile(
        envId = "ps3_xmb_wave_env",
        environmentTitle = "PS3 XMB Flowing Silk Wave Environment",
        visualThemeSummary = "Deep cobalt-violet Cell/RSX horizon with flowing XMB wave ribbons and conduit rim bloom.",
        overlayStyleTag = "XMB-WAVE",
        skyTintHex = 0xFF091330,
        horizonGlowHex = 0xFF38BDF8,
        floorTintHex = 0xFF102040,
        scanlineAlpha = 0.03f,
        ribbonWaveAlpha = 0.24f,
      ),
    ),
    CollectionConsoleProfile(
      id = "ps5_dualsense",
      name = "PlayStation 5 / PS4 Pro (Tempest DualSense)",
      shortTag = "PS5-DUALSENSE",
      manufacturer = "Sony / Prospero & Orbis",
      architectureNote = "Rebuilt for Spider-Man Queens, God of War Crucible, Arkham Knight, Prototype Biohazard, and Destiny Guardians.",
      biosFirmwareId = "PROSPERO_OS_10.01",
      shaderProfile = "Ray-Traced Reflections 60/120Hz",
      supportedExtensions = listOf("pkg", "gp5", "gp4", "iso", "gcol", "json", "zip"),
      controllerLayout = listOf("× Cross (Jump/Flight)", "○ Circle (Evade)", "□ Square (Combo/Loot)", "△ Triangle (Spirit/Weapon)", "L2 Aim/Web", "R2 Adaptive Trigger"),
      linkedCollectionWorldIds = listOf(
        "spiderverse_queens",
        "hellbreaker_citadel",
        "gotham_arkham",
        "blacklight_conduit",
        "destiny_guardians",
        "just_cause_mobile",
      ),
      frameRateTarget = 120,
      hardwareBoostNote = "DualSense Adaptive Triggers & Tempest Spatial Audio",
      accentHex = 0xFF3B82F6,
      environment = ConsoleEnvironmentProfile(
        envId = "ps5_tempest_env",
        environmentTitle = "PS5 Tempest DualSense Particle Environment",
        visualThemeSummary = "Obsidian ceramic sky-dome with sapphire-gold DualSense ambient motes and ray-traced ground sheen.",
        overlayStyleTag = "TEMPEST-RT",
        skyTintHex = 0xFF070F26,
        horizonGlowHex = 0xFF3B82F6,
        floorTintHex = 0xFF0F1B36,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.20f,
      ),
    ),
    CollectionConsoleProfile(
      id = "xbox_360_xenon",
      name = "Xbox 360 / Xenia Back-Compat (Xenon Velocity)",
      shortTag = "X360-XENON",
      manufacturer = "Microsoft / Xbox Xenon",
      architectureNote = "Rebuilt for Superman Returns Metropolis Flight, Prototype 1-2, GTA IV, CoD WaW/BO1/BO2, and Dead Space 1-3.",
      biosFirmwareId = "XENON_KERNEL_17559",
      shaderProfile = "Xenos eDRAM HDR 1440p Boost",
      supportedExtensions = listOf("xex", "iso", "god", "xcp", "gcol", "json", "zip"),
      controllerLayout = listOf("A (Jump/Fly)", "B (Melee/Dash)", "X (Reload/Interact)", "Y (Switch/Spirit)", "LB/RB", "LT/RT"),
      linkedCollectionWorldIds = listOf(
        "mr_crossover_nexus",
        "blacklight_conduit",
        "cod_waw",
        "cod_bo1",
        "cod_bo2",
        "dead_space_ishimura",
        "aegis_starblade",
      ),
      frameRateTarget = 60,
      hardwareBoostNote = "60fps Flight Lift & Blacklight Gore Buffers",
      accentHex = 0xFF22C55E,
      environment = ConsoleEnvironmentProfile(
        envId = "xenon_blades_env",
        environmentTitle = "Xbox 360 Xenon NXE Blades Environment",
        visualThemeSummary = "Emerald Xenos eDRAM sky-halo with swept Xenon Blades curves and high-contrast horizon rings.",
        overlayStyleTag = "XENON-BLADES",
        skyTintHex = 0xFF091B12,
        horizonGlowHex = 0xFF22C55E,
        floorTintHex = 0xFF12281C,
        scanlineAlpha = 0.02f,
        ribbonWaveAlpha = 0.22f,
      ),
    ),
    CollectionConsoleProfile(
      id = "xbox_series",
      name = "Xbox Series X|S (Velocity RDNA2)",
      shortTag = "XSX-SERIES",
      manufacturer = "Microsoft / Velocity Architecture",
      architectureNote = "Rebuilt for Destiny Guardians, CoD MW Warzone/Zombies, Dead Space Remake, and Superman/All-Heroes Sandbox.",
      biosFirmwareId = "VEL_OS_24H2_DX12",
      shaderProfile = "Auto-HDR + Quick-Resume Frame Boost",
      supportedExtensions = listOf("xvd", "xvc", "iso", "xex", "xml", "gcol", "json", "zip"),
      controllerLayout = listOf("A (Jump/Glide)", "B (Slide/Dash)", "X (Use)", "Y (Spirit Form)", "LB", "RB", "LT/RT"),
      linkedCollectionWorldIds = listOf(
        "cod_mw",
        "destiny_guardians",
        "dead_space_ishimura",
        "mr_crossover_nexus",
        "campaign_origins",
        "sector_zero",
      ),
      frameRateTarget = 120,
      hardwareBoostNote = "Quick-Resume Zone Cache & 120fps Aim",
      accentHex = 0xFF10B981,
      environment = ConsoleEnvironmentProfile(
        envId = "xsx_velocity_env",
        environmentTitle = "Xbox Velocity RDNA2 Auto-HDR Environment",
        visualThemeSummary = "Deep monolith matte slate with emerald Velocity light-bars and 120Hz Auto-HDR horizon.",
        overlayStyleTag = "VELOCITY-HDR",
        skyTintHex = 0xFF071612,
        horizonGlowHex = 0xFF10B981,
        floorTintHex = 0xFF0E201B,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.16f,
      ),
    ),
    CollectionConsoleProfile(
      id = "switch_handheld",
      name = "Nintendo Switch (HOS Collection Handheld)",
      shortTag = "SWITCH-HOS",
      manufacturer = "Nintendo / Horizon OS",
      architectureNote = "Rebuilt for Lego Brick-Verse Crossover, Star Wars Prequels, Mortal Kombat, Marvel Ultimate Alliance, and Portable Zombies.",
      biosFirmwareId = "HOS_AMS_19.0",
      shaderProfile = "Dock 1080p / Handheld Gyro Dynamic",
      supportedExtensions = listOf("nsp", "xci", "nsz", "nro", "nso", "gcol", "json", "zip"),
      controllerLayout = listOf("B (Jump/Fly)", "A (Interact/Build)", "Y (Melee)", "X (Spirit/Power)", "ZL/ZR", "+/-"),
      linkedCollectionWorldIds = listOf(
        "brick_verse_nexus",
        "sector_star_wars_nexus",
        "marvel_multiverse_alliance",
        "mortal_kombat_onslaught",
        "ship_of_heroes_apotheosis",
      ),
      frameRateTarget = 60,
      hardwareBoostNote = "Brick-Snap Stud Accelerator & Gyro Aim",
      accentHex = 0xFFEF4444,
      environment = ConsoleEnvironmentProfile(
        envId = "switch_joy_env",
        environmentTitle = "Nintendo Switch Joy-Dock Environment",
        visualThemeSummary = "Split neon-red / electric-cyan Joy rail edge accents with vibrant cartoon-HDR contrast.",
        overlayStyleTag = "JOY-DOCK",
        skyTintHex = 0xFF180D1C,
        horizonGlowHex = 0xFFEF4444,
        floorTintHex = 0xFF1D182C,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.18f,
      ),
    ),
    CollectionConsoleProfile(
      id = "steam_deck",
      name = "Steam Deck / SteamOS Proton Workshop",
      shortTag = "STEAM-DECK",
      manufacturer = "Valve / SteamOS Proton",
      architectureNote = "Rebuilt for BO3 Zombies Mod Tools, H1Z1 Outbreak, Killing Floor Horzine, The Division SHD, and Abyss of Dungeons.",
      biosFirmwareId = "STEAMOS_3.6_PROTON9",
      shaderProfile = "Vulkan FSR 2.2 Sharpness + Workshop",
      supportedExtensions = listOf("ff", "gdt", "vdf", "xmodel_export", "xanim_export", "exe", "pak", "wad", "gcol", "json", "zip"),
      controllerLayout = listOf("A (Jump/Fly)", "B (Crouch/Slide)", "X (Pack/Interact)", "Y (Spirit Form)", "R4/L4 Back Grip", "Trackpad"),
      linkedCollectionWorldIds = listOf(
        "sector_zero",
        "cod_waw",
        "cod_bo1",
        "cod_bo2",
        "cod_mw",
        "h1z1_outbreak",
        "abyss_dungeons_kf",
        "campaign_origins",
      ),
      frameRateTarget = 90,
      hardwareBoostNote = "Full BO3 FastFile / GDT / VDF Workshop Mounting",
      accentHex = 0xFF66C0F4,
      environment = ConsoleEnvironmentProfile(
        envId = "steam_proton_env",
        environmentTitle = "SteamOS Proton Vulkan Scope Environment",
        visualThemeSummary = "Cool Steam Navy atmosphere with FSR sharpening grid lines and Workshop Cyan horizon bloom.",
        overlayStyleTag = "PROTON-VK",
        skyTintHex = 0xFF0A1926,
        horizonGlowHex = 0xFF66C0F4,
        floorTintHex = 0xFF122638,
        scanlineAlpha = 0.02f,
        ribbonWaveAlpha = 0.16f,
      ),
    ),
    CollectionConsoleProfile(
      id = "pc_desktop",
      name = "PC / DirectX 12 Collection Workstation",
      shortTag = "PC-DX12",
      manufacturer = "PC / Win64 & Wine",
      architectureNote = "Rebuilt for Ship of Heroes MMO, Chrono-Vault Stargate, BO3 Mod Tools, Stark Orbital, and Uncapped All-Game Runs.",
      biosFirmwareId = "WIN64_DX12_PROTON",
      shaderProfile = "Uncapped 144Hz Native Ultra",
      supportedExtensions = listOf("exe", "hta", "pak", "ini", "cfg", "vdf", "gdt", "ff", "gcol", "json", "zip"),
      controllerLayout = listOf("WASD / Stick", "Space (Jump/Fly)", "Shift (Dash)", "F (Interact)", "Q/E (Powers)", "Click / Trigger"),
      linkedCollectionWorldIds = listOf(
        "ship_of_heroes_apotheosis",
        "chrono_vault",
        "stark_orbital",
        "sector_zero",
        "cod_mw",
        "h1z1_outbreak",
        "marvel_multiverse_alliance",
      ),
      frameRateTarget = 144,
      hardwareBoostNote = "High-Density Modder Buffer & Uncapped Fire",
      accentHex = 0xFFFFAB40,
      environment = ConsoleEnvironmentProfile(
        envId = "pc_dx12_env",
        environmentTitle = "DX12 Uncapped Workstation Environment",
        visualThemeSummary = "Amber-gold DX12 mesh wire-horizon with crisp 144Hz ultrawide depth clarity.",
        overlayStyleTag = "DX12-ULTRA",
        skyTintHex = 0xFF141008,
        horizonGlowHex = 0xFFFFAB40,
        floorTintHex = 0xFF1E1A14,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.15f,
      ),
    ),
    CollectionConsoleProfile(
      id = "linux_native",
      name = "UnknownOS Native Linux / Proton Console",
      shortTag = "LINUX-OS",
      manufacturer = "Linux / Mesa Vulkan",
      architectureNote = "Native UnknownOS Linux runtime supporting every Game Collection universe with open-source Vulkan & collection fallbacks.",
      biosFirmwareId = "UNKNOWNOS_LINUX_6.12",
      shaderProfile = "Mesa RADV Vulkan Low-Latency",
      supportedExtensions = listOf("sh", "appimage", "iso", "ff", "vdf", "gcol", "json", "zip", "tar"),
      controllerLayout = listOf("Gamepad / KB", "Space (Jump/Fly)", "E (Interact)", "C (Spirit)", "Alt (Glide)"),
      linkedCollectionWorldIds = emptyList(),
      frameRateTarget = 120,
      hardwareBoostNote = "Universal Native Collection Loader",
      accentHex = 0xFF00E676,
      environment = ConsoleEnvironmentProfile(
        envId = "linux_mesa_env",
        environmentTitle = "UnknownOS Linux Kernel Shell Environment",
        visualThemeSummary = "Matrix-emerald UnknownOS terminal aura with Vulkan compositor gridlines.",
        overlayStyleTag = "MESA-TTY",
        skyTintHex = 0xFF081912,
        horizonGlowHex = 0xFF00E676,
        floorTintHex = 0xFF0F261D,
        scanlineAlpha = 0.03f,
        ribbonWaveAlpha = 0.16f,
      ),
    ),
    CollectionConsoleProfile(
      id = "android_collection_deck",
      name = "Android / Mobile Collection Deck (APK-Free Runtime)",
      shortTag = "MOBILE-DECK",
      manufacturer = "Android / Touch + Backbone",
      architectureNote = "Rebuilt specifically for MK Onslaught Mobile, Just Cause Mobile, Abyss of Dungeons, and Marvel Mobile raids — safe manifest mounting without code execution.",
      biosFirmwareId = "ANDROID_ARM64_DECK",
      shaderProfile = "Vulkan Mobile 60fps Battery Saver",
      supportedExtensions = listOf("apk", "obb", "xapk", "gcol", "json", "zip"),
      controllerLayout = listOf("Virtual Stick", "Jump/FlyPad", "Glide", "Spirit Form", "Auto/Manual Aim"),
      linkedCollectionWorldIds = listOf(
        "mortal_kombat_onslaught",
        "just_cause_mobile",
        "abyss_dungeons_kf",
        "marvel_multiverse_alliance",
        "spiderverse_queens",
      ),
      frameRateTarget = 60,
      hardwareBoostNote = "Safe Metadata Mount (No DCL) + Touch Combo Chains",
      accentHex = 0xFF3DDC84,
      environment = ConsoleEnvironmentProfile(
        envId = "android_deck_env",
        environmentTitle = "Android Mobile Collection Deck Environment",
        visualThemeSummary = "Android emerald Touch/Backbone OLED framing with adaptive battery-cool palette.",
        overlayStyleTag = "MOBILE-OLED",
        skyTintHex = 0xFF091B14,
        horizonGlowHex = 0xFF3DDC84,
        floorTintHex = 0xFF11291F,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.14f,
      ),
    ),
    CollectionConsoleProfile(
      id = "android_waydroid",
      name = "Android / Waydroid Touch + Gamepad Bridge",
      shortTag = "WAYDROID",
      manufacturer = "Waydroid / ARM64 Bridge",
      architectureNote = "Linux/Android Waydroid container bridge with full collection metadata support.",
      biosFirmwareId = "WAYDROID_14_MESA",
      shaderProfile = "EGL Wayland Pass-Through",
      supportedExtensions = listOf("apk", "obb", "gcol", "json", "zip"),
      controllerLayout = listOf("Touch + Gamepad", "Jump/Fly", "Dash", "Interact", "Spirit"),
      linkedCollectionWorldIds = emptyList(),
      frameRateTarget = 60,
      hardwareBoostNote = "Container Gamepad Remap",
      accentHex = 0xFF3DDC84,
      environment = ConsoleEnvironmentProfile(
        envId = "waydroid_env",
        environmentTitle = "Waydroid ARM64 Wayland Environment",
        visualThemeSummary = "Wayland bridge mint-teal pass-through layer.",
        overlayStyleTag = "WAYLAND",
        skyTintHex = 0xFF081A18,
        horizonGlowHex = 0xFF3DDC84,
        floorTintHex = 0xFF102824,
      ),
    ),
    CollectionConsoleProfile(
      id = "universal_web",
      name = "Universal HTML5 / UnknownOS Core Console",
      shortTag = "UNIVERSAL-CORE",
      manufacturer = "UnknownOS Multi-Core",
      architectureNote = "Universal zero-install runtime playing every user game file or automatic built-in Game Collection file across all devices.",
      biosFirmwareId = "UNKNOWNOS_CORE_V4",
      shaderProfile = "Adaptive Cross-Platform",
      supportedExtensions = listOf("gcol", "json", "html", "zip", "iso", "pkg", "nsp", "xex", "ff", "vdf"),
      controllerLayout = listOf("Jump/Fly", "Glide", "Dash", "Fire", "Spirit", "Magic"),
      linkedCollectionWorldIds = emptyList(),
      frameRateTarget = 60,
      hardwareBoostNote = "Auto-Routes All Game Collections",
      accentHex = 0xFF00E5FF,
      environment = ConsoleEnvironmentProfile(
        envId = "universal_core_env",
        environmentTitle = "UnknownOS Omni-Core Environment",
        visualThemeSummary = "Neutral UnknownOS Cyan multiverse horizon for cross-console fallback play.",
        overlayStyleTag = "OMNI-CORE",
        skyTintHex = 0xFF091426,
        horizonGlowHex = 0xFF00E5FF,
        floorTintHex = 0xFF122238,
      ),
    ),
    CollectionConsoleProfile(
      id = "ios_safari",
      name = "iOS / iPadOS WebGL Touch Deck",
      shortTag = "IOS-DECK",
      manufacturer = "Apple / WebKit Metal",
      architectureNote = "Portable WebGL metal canvas tuned for iPhone/iPad & Backbone controllers.",
      biosFirmwareId = "IOS_WEBKIT_METAL",
      shaderProfile = "Metal WebGL2 60fps",
      supportedExtensions = listOf("html", "gcol", "json", "zip"),
      controllerLayout = listOf("Touch Pads", "MFi A/B/X/Y", "L/R"),
      linkedCollectionWorldIds = emptyList(),
      frameRateTarget = 60,
      hardwareBoostNote = "Safari Low-Power Touch Controls",
      accentHex = 0xFFFF9F0A,
      environment = ConsoleEnvironmentProfile(
        envId = "ios_metal_env",
        environmentTitle = "iOS WebKit Metal Environment",
        visualThemeSummary = "Warm Retina Sunset Gold horizon with rounded safe-bezel vignette.",
        overlayStyleTag = "WEBKIT-METAL",
        skyTintHex = 0xFF181108,
        horizonGlowHex = 0xFFFF9F0A,
        floorTintHex = 0xFF241B10,
      ),
    ),
    CollectionConsoleProfile(
      id = "raspberry_pi",
      name = "Raspberry Pi / ARM64 Retro Arcade",
      shortTag = "PI-ARCADE",
      manufacturer = "Raspberry Pi OS / ARM",
      architectureNote = "Lightweight retro & Game Collection arcade frontend tuned for low memory.",
      biosFirmwareId = "RPI5_V3D_ARM64",
      shaderProfile = "CRT Scanline Retro Shader",
      supportedExtensions = listOf("gcol", "json", "zip", "iso", "bin", "z64", "nds"),
      controllerLayout = listOf("USB Fightstick", "Jump/Fly", "Action", "Coin/Start"),
      linkedCollectionWorldIds = listOf("brick_verse_nexus", "mortal_kombat_onslaught", "gotham_arkham"),
      frameRateTarget = 60,
      hardwareBoostNote = "Zero-Overhead Arcade Buffers",
      accentHex = 0xFFEF4444,
      environment = ConsoleEnvironmentProfile(
        envId = "pi_crt_arcade_env",
        environmentTitle = "Raspberry Pi CRT Arcade Cabinet Environment",
        visualThemeSummary = "Crimson arcade CRT phosphor scanline mask with retro cabinet vignette.",
        overlayStyleTag = "CRT-ARCADE",
        skyTintHex = 0xFF1B0912,
        horizonGlowHex = 0xFFEF4444,
        floorTintHex = 0xFF24111A,
        scanlineAlpha = 0.14f,
        ribbonWaveAlpha = 0.08f,
      ),
    ),
    CollectionConsoleProfile(
      id = "macos_bsd",
      name = "macOS / BSD Metal Collection Runner",
      shortTag = "MAC-METAL",
      manufacturer = "Apple / FreeBSD",
      architectureNote = "Metal & BSD POSIX collection runner for custom workshop & game packages.",
      biosFirmwareId = "DARWIN_METAL_3",
      shaderProfile = "MetalFX Upscaled",
      supportedExtensions = listOf("gcol", "json", "zip", "sh", "vdf"),
      controllerLayout = listOf("KB + M / Gamepad", "Space", "Dash", "Interact"),
      linkedCollectionWorldIds = emptyList(),
      frameRateTarget = 120,
      hardwareBoostNote = "MetalFX Frame Pacing",
      accentHex = 0xFFA855F7,
      environment = ConsoleEnvironmentProfile(
        envId = "macos_metalfx_env",
        environmentTitle = "macOS / BSD MetalFX Studio Environment",
        visualThemeSummary = "Ultraviolet MetalFX spatial atmosphere with smooth retina sheen.",
        overlayStyleTag = "METAL-FX",
        skyTintHex = 0xFF140B24,
        horizonGlowHex = 0xFFA855F7,
        floorTintHex = 0xFF1E1433,
        scanlineAlpha = 0.0f,
        ribbonWaveAlpha = 0.18f,
      ),
    ),
  )

  val collectionGames: List<CollectionGameProfile> = listOf(
    CollectionGameProfile(
      gameId = "campaign_origins",
      title = "Genesis Fracture: Creator Campaign",
      collectionGroup = "Creator Originals",
      defaultConsoleId = "linux_native",
      supportedConsoleIds = listOf("linux_native", "xbox_series", "ps5_dualsense", "pc_desktop", "universal_web"),
      mechanicKind = CollectionMechanicKind.CHRONO_CHEVRON_FLUX,
      signatureAbilityName = "Creator Fracture Harmonics",
      signatureCodeSummary = "Regenerates Spirit mana faster, +12% Essence gain & unlocks spiritual multi-jump synergy across all zones.",
      defaultFileName = "genesis_fracture_campaign.gcol",
      defaultFormatTag = "GCOL-CORE",
      virtualFileSizeBytes = 1_480_000_000L,
      acceptedExtensions = listOf("gcol", "json", "iso", "zip"),
      baseDamageMult = 1.08f,
      baseMoveMult = 1.04f,
      baseFireRateMult = 1.06f,
      baseShieldMult = 1.12f,
      spiritHasteMult = 1.18f,
      essenceMult = 1.15f,
      accentHex = 0xFF00E5FF,
    ),
    CollectionGameProfile(
      gameId = "brick_verse_nexus",
      title = "Brick-Verse: Lego Crossover Legends",
      collectionGroup = "Brick & Superhero Collections",
      defaultConsoleId = "switch_handheld",
      supportedConsoleIds = listOf("switch_handheld", "ps5_dualsense", "xbox_series", "linux_native", "raspberry_pi"),
      mechanicKind = CollectionMechanicKind.BRICK_STUD_MASTER,
      signatureAbilityName = "Master Builder Stud Snap",
      signatureCodeSummary = "Auto-snaps broken shield studs on every kill (+5 Shield) and boosts pickup Essence & stud magnetism.",
      defaultFileName = "brick_verse_lego_crossover.nsp.gcol",
      defaultFormatTag = "HOS-NSP",
      virtualFileSizeBytes = 3_820_000_000L,
      acceptedExtensions = listOf("nsp", "xci", "gcol", "json", "zip"),
      baseDamageMult = 1.05f,
      baseMoveMult = 1.06f,
      baseShieldMult = 1.15f,
      gravityScale = 0.92f,
      essenceMult = 1.30f,
      passiveTickIntervalTicks = 120f,
      accentHex = 0xFFFFD54F,
    ),
    CollectionGameProfile(
      gameId = "sector_zero",
      title = "BO3 Mod Tools & SHD Sector Zero",
      collectionGroup = "CoD & Division Collections",
      defaultConsoleId = "steam_deck",
      supportedConsoleIds = listOf("steam_deck", "pc_desktop", "xbox_series", "ps5_dualsense", "linux_native"),
      mechanicKind = CollectionMechanicKind.AETHER_PACK_PUNCH,
      signatureAbilityName = "115 FastFile Pack Overclock",
      signatureCodeSummary = "Aether Pack-a-Punch cadence (+14% fire rate), higher Wonder Crate frequency & tactical Division ISAC regen.",
      defaultFileName = "zm_sector_zero_modtools.ff.gcol",
      defaultFormatTag = "BO3-FF",
      virtualFileSizeBytes = 4_950_000_000L,
      acceptedExtensions = listOf("ff", "gdt", "vdf", "xmodel_export", "pak", "gcol", "json", "zip"),
      baseDamageMult = 1.12f,
      baseFireRateMult = 1.14f,
      baseShieldMult = 1.06f,
      essenceMult = 1.18f,
      accentHex = 0xFFFFAB40,
    ),
    CollectionGameProfile(
      gameId = "cod_waw",
      title = "CoD: World at War Zombies Collection",
      collectionGroup = "CoD Zombies & Military",
      defaultConsoleId = "xbox_360_xenon",
      supportedConsoleIds = listOf("xbox_360_xenon", "ps3_cell_rsx", "steam_deck", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.AETHER_PACK_PUNCH,
      signatureAbilityName = "Der Riese Ray-Cell Surge",
      signatureCodeSummary = "Heavy early-round ballistic punch (+15% DMG) and high Wunderwaffe arc bolt speed.",
      defaultFileName = "cod_waw_der_riese_360.iso.gcol",
      defaultFormatTag = "X360-ISO",
      virtualFileSizeBytes = 6_700_000_000L,
      acceptedExtensions = listOf("iso", "xex", "god", "ff", "gcol", "json"),
      baseDamageMult = 1.15f,
      baseFireRateMult = 1.08f,
      essenceMult = 1.15f,
      accentHex = 0xFF26A69A,
    ),
    CollectionGameProfile(
      gameId = "cod_bo1",
      title = "CoD: Black Ops 1 Kino & Zombies",
      collectionGroup = "CoD Zombies & Military",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "xbox_360_xenon", "steam_deck", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.AETHER_PACK_PUNCH,
      signatureAbilityName = "Thundergun Airblast Cadence",
      signatureCodeSummary = "+12% Fire Rate and periodic Teleporter link boost reducing power cooldowns.",
      defaultFileName = "cod_bo1_kino_ps3.iso.gcol",
      defaultFormatTag = "PS3-ISO",
      virtualFileSizeBytes = 14_200_000_000L,
      acceptedExtensions = listOf("iso", "pkg", "bin", "xex", "ff", "gcol", "json"),
      baseDamageMult = 1.12f,
      baseFireRateMult = 1.12f,
      spiritHasteMult = 1.12f,
      essenceMult = 1.16f,
      accentHex = 0xFF90CAF9,
    ),
    CollectionGameProfile(
      gameId = "cod_bo2",
      title = "CoD: Black Ops 2 Origins & TranZit",
      collectionGroup = "CoD Zombies & Military",
      defaultConsoleId = "xbox_360_xenon",
      supportedConsoleIds = listOf("xbox_360_xenon", "ps3_cell_rsx", "steam_deck", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.AETHER_PACK_PUNCH,
      signatureAbilityName = "Origins Elemental Staff Charge",
      signatureCodeSummary = "+14% Damage, +10% Shield & faster Spirit/Magic cooldown cycles like Element 115 Generators.",
      defaultFileName = "cod_bo2_origins_god.xex.gcol",
      defaultFormatTag = "X360-GOD",
      virtualFileSizeBytes = 8_100_000_000L,
      acceptedExtensions = listOf("xex", "god", "iso", "pkg", "ff", "gcol", "json"),
      baseDamageMult = 1.14f,
      baseFireRateMult = 1.10f,
      baseShieldMult = 1.10f,
      spiritHasteMult = 1.15f,
      accentHex = 0xFFFF7043,
    ),
    CollectionGameProfile(
      gameId = "cod_mw",
      title = "CoD: Modern Warfare III & Warzone Zombies",
      collectionGroup = "CoD Zombies & Military",
      defaultConsoleId = "xbox_series",
      supportedConsoleIds = listOf("xbox_series", "ps5_dualsense", "pc_desktop", "steam_deck"),
      mechanicKind = CollectionMechanicKind.AETHER_PACK_PUNCH,
      signatureAbilityName = "Deadbolt Exfil Armor & TAC-Sprint",
      signatureCodeSummary = "Warzone Armor Plate durability (+16% Shield) & high tactical movement agility.",
      defaultFileName = "cod_mw3_urzikstan.xvd.gcol",
      defaultFormatTag = "XSX-XVD",
      virtualFileSizeBytes = 28_500_000_000L,
      acceptedExtensions = listOf("xvd", "pkg", "exe", "ff", "pak", "gcol", "json"),
      baseDamageMult = 1.10f,
      baseMoveMult = 1.10f,
      baseShieldMult = 1.16f,
      essenceMult = 1.18f,
      accentHex = 0xFF78909C,
    ),
    CollectionGameProfile(
      gameId = "blacklight_conduit",
      title = "Prototype: Blacklight Conduit",
      collectionGroup = "Open-World Superhuman",
      defaultConsoleId = "xbox_360_xenon",
      supportedConsoleIds = listOf("xbox_360_xenon", "ps3_cell_rsx", "ps5_dualsense", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.BIOMASS_CONSUME,
      signatureAbilityName = "Blacklight Consume & Tendril Surge",
      signatureCodeSummary = "Every takedown siphons living biomass (+8 Shield), boosts sprint velocity (+12%), and lowers air gravity for building-leaping.",
      defaultFileName = "prototype_blacklight_collection.xex.gcol",
      defaultFormatTag = "X360-XEX",
      virtualFileSizeBytes = 7_400_000_000L,
      acceptedExtensions = listOf("xex", "iso", "god", "pkg", "gcol", "json"),
      baseDamageMult = 1.14f,
      baseMoveMult = 1.12f,
      baseShieldMult = 1.12f,
      gravityScale = 0.86f,
      flightBoostMult = 1.15f,
      accentHex = 0xFFFF3D71,
    ),
    CollectionGameProfile(
      gameId = "empire_city_infamous",
      title = "inFAMOUS: Empire & Seattle Conduit",
      collectionGroup = "Open-World Superhuman",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "ps5_dualsense", "linux_native", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.ARC_CONDUIT_OVERLOAD,
      signatureAbilityName = "High-Voltage Karmic Arc & Static Thrusters",
      signatureCodeSummary = "Moving builds electrical charge, firing periodic chain-lightning arcs, +18% glide lift, and passive shield recharge.",
      defaultFileName = "infamous_cole_collection_ps3.iso.gcol",
      defaultFormatTag = "PS3-CELL",
      virtualFileSizeBytes = 9_600_000_000L,
      acceptedExtensions = listOf("iso", "pkg", "bin", "self", "gcol", "json"),
      baseDamageMult = 1.10f,
      baseMoveMult = 1.12f,
      baseFireRateMult = 1.12f,
      gravityScale = 0.88f,
      flightBoostMult = 1.18f,
      spiritHasteMult = 1.12f,
      passiveTickIntervalTicks = 135f,
      accentHex = 0xFF38BDF8,
    ),
    CollectionGameProfile(
      gameId = "gotham_arkham",
      title = "Batman Arkham: Origins, Asylum, City & Knight",
      collectionGroup = "Superhero Vigilante Collections",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "ps5_dualsense", "xbox_360_xenon", "switch_handheld", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.FREEFLOW_COUNTER,
      signatureAbilityName = "Arkham Freeflow Counter & Cape Glide",
      signatureCodeSummary = "Tuned for rooftop cape-gliding (0.82x glide sink), rapid Freeflow combo fire rate, and periodic Bat-stun pulses.",
      defaultFileName = "batman_arkham_collection.pkg.gcol",
      defaultFormatTag = "ARKHAM-PKG",
      virtualFileSizeBytes = 16_400_000_000L,
      acceptedExtensions = listOf("pkg", "iso", "xex", "nsp", "pak", "gcol", "json"),
      baseDamageMult = 1.12f,
      baseMoveMult = 1.10f,
      baseFireRateMult = 1.15f,
      baseShieldMult = 1.10f,
      gravityScale = 0.82f,
      flightBoostMult = 1.22f,
      passiveTickIntervalTicks = 150f,
      accentHex = 0xFFFFD54F,
    ),
    CollectionGameProfile(
      gameId = "spiderverse_queens",
      title = "Marvel's Spider-Man: Queens & Symbiote",
      collectionGroup = "Superhero Vigilante Collections",
      defaultConsoleId = "ps5_dualsense",
      supportedConsoleIds = listOf("ps5_dualsense", "pc_desktop", "android_collection_deck", "linux_native"),
      mechanicKind = CollectionMechanicKind.WEB_ZIP_MOMENTUM,
      signatureAbilityName = "Spider-Sense Acuity & Web-Wing Glide",
      signatureCodeSummary = "+16% Sprint/Swing speed, +25% Aerial flight/glide agility & rapid Spider-Sense dodge cooldowns.",
      defaultFileName = "spiderman_queens_symbiote.gp5.gcol",
      defaultFormatTag = "PS5-GP5",
      virtualFileSizeBytes = 19_800_000_000L,
      acceptedExtensions = listOf("pkg", "gp5", "iso", "exe", "gcol", "json"),
      baseDamageMult = 1.08f,
      baseMoveMult = 1.16f,
      baseFireRateMult = 1.12f,
      gravityScale = 0.80f,
      flightBoostMult = 1.28f,
      spiritHasteMult = 1.15f,
      accentHex = 0xFFFF1744,
    ),
    CollectionGameProfile(
      gameId = "stark_orbital",
      title = "Iron Man: Stark Orbital Armor",
      collectionGroup = "Marvel & Tech Heroes",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "pc_desktop", "xbox_360_xenon", "ps5_dualsense"),
      mechanicKind = CollectionMechanicKind.MARVEL_HERO_FUSION,
      signatureAbilityName = "Arc Reactor Repulsor & Supersonic Flight",
      signatureCodeSummary = "Supersonic flight thrusters (+35% Flight boost), heavy repulsor cadence & orbital energy regen.",
      defaultFileName = "ironman_stark_orbital.iso.gcol",
      defaultFormatTag = "STARK-ISO",
      virtualFileSizeBytes = 8_900_000_000L,
      acceptedExtensions = listOf("iso", "pkg", "xex", "gcol", "json"),
      baseDamageMult = 1.14f,
      baseFireRateMult = 1.16f,
      baseShieldMult = 1.15f,
      gravityScale = 0.78f,
      flightBoostMult = 1.35f,
      passiveTickIntervalTicks = 150f,
      accentHex = 0xFFFF8F00,
    ),
    CollectionGameProfile(
      gameId = "hellbreaker_citadel",
      title = "God of War & Hellbreaker Crucible",
      collectionGroup = "Action Hack-and-Slash",
      defaultConsoleId = "ps5_dualsense",
      supportedConsoleIds = listOf("ps5_dualsense", "ps3_cell_rsx", "pc_desktop", "linux_native"),
      mechanicKind = CollectionMechanicKind.SPARTAN_RAGE_CRUCIBLE,
      signatureAbilityName = "Spartan Rage & Crucible Valor",
      signatureCodeSummary = "Deals up to +25% bonus damage when shields dip, plus heavier armor & flame shockwave pulses.",
      defaultFileName = "god_of_war_crucible.pkg.gcol",
      defaultFormatTag = "PS5-PKG",
      virtualFileSizeBytes = 22_000_000_000L,
      acceptedExtensions = listOf("pkg", "iso", "gp4", "gp5", "gcol", "json"),
      baseDamageMult = 1.20f,
      baseShieldMult = 1.18f,
      passiveTickIntervalTicks = 140f,
      hazardResistance = 0.28f,
      accentHex = 0xFFFF3D71,
    ),
    CollectionGameProfile(
      gameId = "chrono_vault",
      title = "Chrono-Vault: Space & Time Stargate",
      collectionGroup = "Sci-Fi & Time Collections",
      defaultConsoleId = "pc_desktop",
      supportedConsoleIds = listOf("pc_desktop", "linux_native", "xbox_series", "universal_web"),
      mechanicKind = CollectionMechanicKind.CHRONO_CHEVRON_FLUX,
      signatureAbilityName = "7-Chevron Stasis & Spiritual Cooldown Haste",
      signatureCodeSummary = "Reduces power/spirit cooldowns by +25% and emits cryo-stasis ripples around portals.",
      defaultFileName = "chrono_vault_stargate.pak.gcol",
      defaultFormatTag = "PC-PAK",
      virtualFileSizeBytes = 5_400_000_000L,
      acceptedExtensions = listOf("pak", "exe", "gcol", "json", "zip"),
      baseDamageMult = 1.10f,
      baseFireRateMult = 1.10f,
      spiritHasteMult = 1.28f,
      passiveTickIntervalTicks = 160f,
      accentHex = 0xFF00E676,
    ),
    CollectionGameProfile(
      gameId = "aegis_starblade",
      title = "Star Wars: The Force Unleashed & Starblade",
      collectionGroup = "Star Wars Collections",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "xbox_360_xenon", "switch_handheld", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.KYBER_FORCE_DEFLECT,
      signatureAbilityName = "Force Repulse & Kyber Deflection",
      signatureCodeSummary = "Frequent Force lightning/push bursts (+22% Spirit/Power haste) and +15% Saber/Bolt lethality.",
      defaultFileName = "sw_force_unleashed_sith.iso.gcol",
      defaultFormatTag = "PS3-ISO",
      virtualFileSizeBytes = 12_800_000_000L,
      acceptedExtensions = listOf("iso", "pkg", "xex", "nsp", "gcol", "json"),
      baseDamageMult = 1.15f,
      baseMoveMult = 1.08f,
      gravityScale = 0.85f,
      flightBoostMult = 1.15f,
      spiritHasteMult = 1.22f,
      passiveTickIntervalTicks = 145f,
      accentHex = 0xFF7C4DFF,
    ),
    CollectionGameProfile(
      gameId = "sector_star_wars_nexus",
      title = "Star Wars Prequels: Ep I–III Collection",
      collectionGroup = "Star Wars Collections",
      defaultConsoleId = "switch_handheld",
      supportedConsoleIds = listOf("switch_handheld", "ps3_cell_rsx", "xbox_360_xenon", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.KYBER_FORCE_DEFLECT,
      signatureAbilityName = "Naboo to Mustafar High-Ground",
      signatureCodeSummary = "Aerial Jedi jump boost, Kyber blaster cadence (+12%), and Force-charged spirit cooldown haste.",
      defaultFileName = "sw_prequels_ep1_3.xci.gcol",
      defaultFormatTag = "HOS-XCI",
      virtualFileSizeBytes = 9_200_000_000L,
      acceptedExtensions = listOf("nsp", "xci", "iso", "gcol", "json", "zip"),
      baseDamageMult = 1.12f,
      baseMoveMult = 1.10f,
      baseFireRateMult = 1.12f,
      gravityScale = 0.86f,
      flightBoostMult = 1.18f,
      spiritHasteMult = 1.20f,
      accentHex = 0xFFE040FB,
    ),
    CollectionGameProfile(
      gameId = "ship_of_heroes_apotheosis",
      title = "Ship of Heroes: Apotheosis MMO",
      collectionGroup = "MMO & Superhero Collections",
      defaultConsoleId = "pc_desktop",
      supportedConsoleIds = listOf("pc_desktop", "linux_native", "switch_handheld", "xbox_series"),
      mechanicKind = CollectionMechanicKind.KRYPTONIAN_SOLAR,
      signatureAbilityName = "Apotheosis Super-Flight & Aura Buff",
      signatureCodeSummary = "Tuned for Super-Flight travel (+32% flight lift) & squad regeneration aboard Apotheosis City.",
      defaultFileName = "ship_of_heroes_apotheosis.exe.gcol",
      defaultFormatTag = "PC-MMO",
      virtualFileSizeBytes = 15_500_000_000L,
      acceptedExtensions = listOf("exe", "pak", "vdf", "gcol", "json", "zip"),
      baseDamageMult = 1.10f,
      baseMoveMult = 1.12f,
      baseShieldMult = 1.14f,
      gravityScale = 0.78f,
      flightBoostMult = 1.32f,
      accentHex = 0xFF38BDF8,
    ),
    CollectionGameProfile(
      gameId = "mr_crossover_nexus",
      title = "Superman Returns & GTA IV All-Heroes Nexus",
      collectionGroup = "Superman & Liberty Collections",
      defaultConsoleId = "xbox_360_xenon",
      supportedConsoleIds = listOf("xbox_360_xenon", "ps3_cell_rsx", "xbox_series", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.KRYPTONIAN_SOLAR,
      signatureAbilityName = "Metropolis Solar Flight + Liberty Armor",
      signatureCodeSummary = "Maximum Flight Lift (+38%), Kryptonian shield capacity (+18%), and Liberty Cash score surges.",
      defaultFileName = "superman_gta4_crossover_360.iso.gcol",
      defaultFormatTag = "X360-ISO",
      virtualFileSizeBytes = 11_200_000_000L,
      acceptedExtensions = listOf("iso", "xex", "god", "pkg", "gcol", "json"),
      baseDamageMult = 1.16f,
      baseMoveMult = 1.14f,
      baseShieldMult = 1.18f,
      gravityScale = 0.76f,
      flightBoostMult = 1.38f,
      essenceMult = 1.22f,
      passiveTickIntervalTicks = 130f,
      accentHex = 0xFF29B6F6,
    ),
    CollectionGameProfile(
      gameId = "mortal_kombat_onslaught",
      title = "Mortal Kombat: Onslaught & Konquest",
      collectionGroup = "Fighting & Kombat Collections",
      defaultConsoleId = "android_collection_deck",
      supportedConsoleIds = listOf("android_collection_deck", "switch_handheld", "ps5_dualsense", "raspberry_pi"),
      mechanicKind = CollectionMechanicKind.SPARTAN_RAGE_CRUCIBLE,
      signatureAbilityName = "Outworld Kombat Chain & Brutal Strike",
      signatureCodeSummary = "High melee & rapid-fire lethality (+18% DMG, +14% Cadence) with Konquest stagger shockwaves.",
      defaultFileName = "mk_onslaught_outworld.apk.gcol",
      defaultFormatTag = "MK-DECK",
      virtualFileSizeBytes = 4_200_000_000L,
      acceptedExtensions = listOf("apk", "obb", "nsp", "xci", "pkg", "gcol", "json"),
      baseDamageMult = 1.18f,
      baseMoveMult = 1.10f,
      baseFireRateMult = 1.14f,
      passiveTickIntervalTicks = 135f,
      accentHex = 0xFFFF5252,
    ),
    CollectionGameProfile(
      gameId = "dead_space_ishimura",
      title = "Dead Space 1–3: USG Ishimura & Tau Volantis",
      collectionGroup = "Survival Horror Collections",
      defaultConsoleId = "ps3_cell_rsx",
      supportedConsoleIds = listOf("ps3_cell_rsx", "xbox_360_xenon", "xbox_series", "ps5_dualsense", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.RIG_STASIS_PIERCE,
      signatureAbilityName = "RIG Stasis Capacitor & Plasma Dismemberment",
      signatureCodeSummary = "+18% Armor-Piercing Plasma damage, toxic/vacuum hazard resistance, and periodic Stasis freeze pulses.",
      defaultFileName = "dead_space_1_2_3_ishimura.iso.gcol",
      defaultFormatTag = "RIG-ISO",
      virtualFileSizeBytes = 13_600_000_000L,
      acceptedExtensions = listOf("iso", "pkg", "xex", "god", "xvd", "gcol", "json"),
      baseDamageMult = 1.18f,
      baseShieldMult = 1.12f,
      hazardResistance = 0.45f,
      passiveTickIntervalTicks = 165f,
      accentHex = 0xFF00E5FF,
    ),
    CollectionGameProfile(
      gameId = "h1z1_outbreak",
      title = "H1Z1: Just Survive & King of the Kill",
      collectionGroup = "Survival & Battle Royale",
      defaultConsoleId = "steam_deck",
      supportedConsoleIds = listOf("steam_deck", "pc_desktop", "ps5_dualsense", "linux_native"),
      mechanicKind = CollectionMechanicKind.TOXIC_SURVIVAL_AIRDROP,
      signatureAbilityName = "Pleasant Valley Gas-Mask & Convoy Drop",
      signatureCodeSummary = "Reduces Battle-Royale/gas ring hazard damage by 45%, boosts sprint speed (+12%) & increases armor plate recovery.",
      defaultFileName = "h1z1_kotk_survive.vdf.gcol",
      defaultFormatTag = "STEAM-VDF",
      virtualFileSizeBytes = 10_400_000_000L,
      acceptedExtensions = listOf("vdf", "pak", "exe", "pkg", "gcol", "json", "zip"),
      baseDamageMult = 1.10f,
      baseMoveMult = 1.12f,
      baseFireRateMult = 1.10f,
      hazardResistance = 0.45f,
      essenceMult = 1.20f,
      passiveTickIntervalTicks = 175f,
      accentHex = 0xFF69F0AE,
    ),
    CollectionGameProfile(
      gameId = "marvel_multiverse_alliance",
      title = "Marvel Ultimate Alliance & X-Men Legends",
      collectionGroup = "Marvel & Tech Heroes",
      defaultConsoleId = "switch_handheld",
      supportedConsoleIds = listOf("switch_handheld", "ps5_dualsense", "pc_desktop", "xbox_360_xenon", "android_collection_deck"),
      mechanicKind = CollectionMechanicKind.MARVEL_HERO_FUSION,
      signatureAbilityName = "4-Hero Fusion Resonance",
      signatureCodeSummary = "+14% Team Damage, +14% Fire Rate & boosted Spirit/Special cooldown cycling.",
      defaultFileName = "marvel_ultimate_alliance.nsp.gcol",
      defaultFormatTag = "HOS-NSP",
      virtualFileSizeBytes = 11_900_000_000L,
      acceptedExtensions = listOf("nsp", "xci", "pkg", "iso", "xex", "apk", "gcol", "json"),
      baseDamageMult = 1.14f,
      baseMoveMult = 1.08f,
      baseFireRateMult = 1.14f,
      flightBoostMult = 1.20f,
      spiritHasteMult = 1.18f,
      accentHex = 0xFFFF6D00,
    ),
    CollectionGameProfile(
      gameId = "destiny_guardians",
      title = "Destiny: Tower, Traveler & Ghost Light",
      collectionGroup = "Sci-Fi & Time Collections",
      defaultConsoleId = "ps5_dualsense",
      supportedConsoleIds = listOf("ps5_dualsense", "xbox_series", "pc_desktop", "ps3_cell_rsx"),
      mechanicKind = CollectionMechanicKind.GUARDIAN_LIGHT_WELL,
      signatureAbilityName = "Ghost Light Restoration & Super Charge",
      signatureCodeSummary = "Companion Ghost accelerates mana & spirit recovery (+25% Haste) and triggers Healing Well pulses.",
      defaultFileName = "destiny_guardians_traveler.pkg.gcol",
      defaultFormatTag = "LIGHT-PKG",
      virtualFileSizeBytes = 24_500_000_000L,
      acceptedExtensions = listOf("pkg", "xvd", "exe", "iso", "gcol", "json"),
      baseDamageMult = 1.12f,
      baseMoveMult = 1.08f,
      baseShieldMult = 1.16f,
      flightBoostMult = 1.22f,
      spiritHasteMult = 1.25f,
      passiveTickIntervalTicks = 150f,
      accentHex = 0xFF00E5FF,
    ),
    CollectionGameProfile(
      gameId = "just_cause_mobile",
      title = "Just Cause Mobile: Medici Wingsuit Chaos",
      collectionGroup = "Open-World Superhuman",
      defaultConsoleId = "android_collection_deck",
      supportedConsoleIds = listOf("android_collection_deck", "ps5_dualsense", "xbox_series", "pc_desktop"),
      mechanicKind = CollectionMechanicKind.LIBERTY_HEAT_HEIST,
      signatureAbilityName = "Bavarium Grapple & Wingsuit Glide",
      signatureCodeSummary = "Peak Wingsuit Glide efficiency (+30% flight lift, 0.78x gravity), fast dash velocity & Chaos cash drops.",
      defaultFileName = "just_cause_medici_wingsuit.apk.gcol",
      defaultFormatTag = "JC-DECK",
      virtualFileSizeBytes = 3_900_000_000L,
      acceptedExtensions = listOf("apk", "obb", "pkg", "iso", "gcol", "json", "zip"),
      baseDamageMult = 1.10f,
      baseMoveMult = 1.15f,
      gravityScale = 0.78f,
      flightBoostMult = 1.30f,
      essenceMult = 1.25f,
      accentHex = 0xFFFF9100,
    ),
  )

  // Also include Abyss of Dungeons / Killing Floor / GTA IV standalone virtual helper aliases when resolved by area or custom map
  val extraCollectionGameAliases: Map<String, String> = mapOf(
    "abyss_dungeons" to "hellbreaker_citadel",
    "abyss" to "hellbreaker_citadel",
    "killing_floor" to "sector_zero",
    "gta4" to "mr_crossover_nexus",
    "superman" to "mr_crossover_nexus",
    "division" to "sector_zero",
    "force_unleashed" to "aegis_starblade",
    "bo3" to "sector_zero",
    "prototype" to "blacklight_conduit",
    "arkham" to "gotham_arkham",
    "infamous" to "empire_city_infamous",
    "spiderman" to "spiderverse_queens",
    "godofwar" to "hellbreaker_citadel",
    "ironman" to "stark_orbital",
    "ship_of_heroes" to "ship_of_heroes_apotheosis",
    "mk_onslaught" to "mortal_kombat_onslaught",
    "sw_prequels" to "sector_star_wars_nexus",
    "dead_space" to "dead_space_ishimura",
    "cod_series" to "cod_bo2",
    "h1z1" to "h1z1_outbreak",
    "marvel" to "marvel_multiverse_alliance",
  )

  fun consoleById(consoleId: String): CollectionConsoleProfile =
    collectionConsoles.firstOrNull { it.id == consoleId }
      ?: collectionConsoles.first { it.id == "universal_web" }

  fun consolesForWorld(worldId: String): List<CollectionConsoleProfile> {
    val game = forWorld(worldId)
    val prioritized = game.supportedConsoleIds.mapNotNull { id ->
      collectionConsoles.firstOrNull { it.id == id }
    }
    val remaining = collectionConsoles.filter { c ->
      c.id !in game.supportedConsoleIds && (worldId in c.linkedCollectionWorldIds || c.linkedCollectionWorldIds.isEmpty())
    }
    return (prioritized + remaining).distinctBy { it.id }
  }

  fun forWorld(worldId: String): CollectionGameProfile {
    val direct = collectionGames.firstOrNull { it.gameId == worldId }
    if (direct != null) return direct
    val mappedId = extraCollectionGameAliases[worldId.lowercase(Locale.US)]
    if (mappedId != null) {
      collectionGames.firstOrNull { it.gameId == mappedId }?.let { return it }
    }
    val world = UniverseCatalog.worldById(worldId)
    return collectionGames.firstOrNull { it.gameId == world.id } ?: collectionGames.first()
  }

  fun worldIdForAreaOrCategory(
    areaId: String,
    customMaps: List<UserCustomGameMapSpec> = emptyList(),
  ): String {
    val area = CuratedCustomMapsCatalog.resolveAreaSpec(areaId, customMaps)
    return area.linkedWorldId
  }

  fun resolveLaunchConfig(
    worldId: String,
    requestedConsoleId: String?,
    progression: OperatorProgressionState,
  ): ResolvedGameLaunchConfig {
    val game = forWorld(worldId)
    val imported = progression.importedGameFile(game.gameId)
    val preferredConsoleId = progression.collectionConsoleMap[game.gameId]
      ?: imported?.consoleId?.takeIf { it.isNotBlank() }
      ?: requestedConsoleId?.takeIf { cid ->
        val c = consoleById(cid)
        c.id != "universal_web" && c.supportsWorld(game.gameId)
      }
      ?: game.defaultConsoleId
    val console = consoleById(preferredConsoleId)

    return if (imported != null) {
      ResolvedGameLaunchConfig(
        gameProfile = game,
        consoleProfile = console,
        fileSource = GameFileSource.USER_IMPORTED_FILE,
        activeFileName = imported.fileName,
        activeFileFormat = imported.fileFormat,
        activeChecksumHex = imported.checksumHex,
        activeFileSizeLabel = imported.formattedSize(),
        detectedSignature = imported.detectedSignature,
        effectiveDamageMult = (game.baseDamageMult * imported.overrideDamageMult).coerceIn(0.6f, 2.5f),
        effectiveMoveMult = (game.baseMoveMult * imported.overrideSpeedMult).coerceIn(0.75f, 1.8f),
        effectiveFireRateMult = (game.baseFireRateMult * imported.overrideFireRateMult).coerceIn(0.65f, 2.2f),
        effectiveShieldMult = game.baseShieldMult.coerceIn(0.8f, 2.0f),
        effectiveGravityScale = (game.gravityScale * imported.overrideGravityScale).coerceIn(0.45f, 1.4f),
        effectiveEssenceMult = (game.essenceMult * imported.overrideEssenceMult).coerceIn(0.75f, 3.0f),
        effectiveStartingWave = imported.overrideStartingWave.coerceIn(1, 50),
        hudSourceTag = "USER FILE",
        importedRecord = imported,
      )
    } else {
      ResolvedGameLaunchConfig(
        gameProfile = game,
        consoleProfile = console,
        fileSource = GameFileSource.COLLECTION_FALLBACK_FILE,
        activeFileName = game.defaultFileName,
        activeFileFormat = "${game.defaultFormatTag} (Game Collection Fallback)",
        activeChecksumHex = game.fallbackChecksumHex(),
        activeFileSizeLabel = formatSizeBytes(game.virtualFileSizeBytes),
        detectedSignature = "GCOL_BUILTIN_${game.mechanicKind.id.uppercase(Locale.US)}",
        effectiveDamageMult = game.baseDamageMult,
        effectiveMoveMult = game.baseMoveMult,
        effectiveFireRateMult = game.baseFireRateMult,
        effectiveShieldMult = game.baseShieldMult,
        effectiveGravityScale = game.gravityScale,
        effectiveEssenceMult = game.essenceMult,
        effectiveStartingWave = 1,
        hudSourceTag = "COLLECTION FILE",
        importedRecord = null,
      )
    }
  }

  fun generateCollectionGameFilePayload(
    worldId: String,
    consoleId: String? = null,
  ): String {
    val game = forWorld(worldId)
    val console = consoleById(consoleId ?: game.defaultConsoleId)
    val world = UniverseCatalog.worldById(game.gameId)
    return JSONObject().apply {
      put("format", "UNKNOWNOS_GAME_COLLECTION_FILE_V1")
      put("gameId", game.gameId)
      put("title", game.title)
      put("collectionGroup", game.collectionGroup)
      put("consoleId", console.id)
      put("consoleName", console.name)
      put("biosFirmwareId", console.biosFirmwareId)
      put("shaderProfile", console.shaderProfile)
      put("mechanicKind", game.mechanicKind.id)
      put("signatureAbilityName", game.signatureAbilityName)
      put("defaultModeId", world.defaultModeId)
      put("damageMult", game.baseDamageMult.toDouble())
      put("moveMult", game.baseMoveMult.toDouble())
      put("fireRateMult", game.baseFireRateMult.toDouble())
      put("gravityScale", game.gravityScale.toDouble())
      put("essenceMult", game.essenceMult.toDouble())
      put("startingWave", 1)
      put("sectors", JSONArray(world.mapSectors))
      put("supportedModes", JSONArray(world.supportedModes))
      put("checksumHint", game.fallbackChecksumHex())
    }.toString(2)
  }

  private fun formatSizeBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
  }
}

object GameCollectionFileImporter {

  fun inspectAndImport(
    fileName: String,
    headerBytes: ByteArray,
    totalSizeBytes: Long = headerBytes.size.toLong(),
    targetGameId: String? = null,
    preferredConsoleId: String? = null,
    uriString: String? = null,
  ): Result<ImportedCollectionGameFile> {
    val cleanName = fileName.trim().ifEmpty { "custom_game.gcol" }
    val ext = cleanName.substringAfterLast('.', "").lowercase(Locale.US)
    val effectiveSize = maxOf(totalSizeBytes, headerBytes.size.toLong()).coerceAtLeast(1L)

    // Safety guard: never load executable native binaries into runtime DCL; inspect metadata/bytes read-only.
    val magicSig = detectMagicSignature(ext, headerBytes)
    val textManifest = tryParseJsonManifest(ext, headerBytes)

    val manifestGameId = textManifest?.optString("gameId", "")?.trim()?.ifEmpty { null }
    val manifestConsoleId = textManifest?.optString("consoleId", "")?.trim()?.ifEmpty { null }

    val resolvedGameId = targetGameId?.takeIf { it.isNotBlank() }
      ?: manifestGameId
      ?: inferGameIdFromFileNameAndBytes(cleanName, headerBytes)
    val gameProfile = GameCollectionConsoleCatalog.forWorld(resolvedGameId)

    val resolvedConsoleId = manifestConsoleId?.takeIf { it.isNotBlank() }
      ?: preferredConsoleId?.takeIf { it.isNotBlank() }
      ?: inferConsoleIdFromExtension(ext, magicSig, gameProfile)

    val checksum = computeFastHexChecksum(cleanName, headerBytes, effectiveSize)
    val detectedTitle = textManifest?.optString("title", "")?.trim()?.ifEmpty { null }
      ?: cleanName.substringBeforeLast('.').replace('_', ' ').replace('-', ' ')
        .ifEmpty { gameProfile.title }

    val dmgOverride = textManifest?.optDouble("damageMult", 1.08)?.toFloat()?.coerceIn(0.6f, 2.5f) ?: 1.08f
    val spdOverride = textManifest?.optDouble("moveMult", 1.05)?.toFloat()?.coerceIn(0.75f, 1.8f) ?: 1.05f
    val gravOverride = textManifest?.optDouble("gravityScale", 1.0)?.toFloat()?.coerceIn(0.5f, 1.4f) ?: 1.0f
    val rateOverride = textManifest?.optDouble("fireRateMult", 1.06)?.toFloat()?.coerceIn(0.65f, 2.2f) ?: 1.06f
    val essOverride = textManifest?.optDouble("essenceMult", 1.15)?.toFloat()?.coerceIn(0.75f, 3.0f) ?: 1.15f
    val startWave = textManifest?.optInt("startingWave", 1)?.coerceIn(1, 50) ?: 1

    return Result.success(
      ImportedCollectionGameFile(
        gameId = gameProfile.gameId,
        consoleId = GameCollectionConsoleCatalog.consoleById(resolvedConsoleId).id,
        fileName = cleanName,
        fileExtension = ext.ifEmpty { "bin" },
        fileFormat = formatLabelFor(ext, magicSig),
        fileSizeBytes = effectiveSize,
        checksumHex = checksum,
        detectedSignature = magicSig,
        detectedTitle = detectedTitle,
        uriString = uriString,
        overrideDamageMult = dmgOverride,
        overrideSpeedMult = spdOverride,
        overrideGravityScale = gravOverride,
        overrideFireRateMult = rateOverride,
        overrideEssenceMult = essOverride,
        overrideStartingWave = startWave,
        importedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  private fun detectMagicSignature(ext: String, bytes: ByteArray): String {
    if (bytes.size >= 4) {
      val b0 = bytes[0].toInt() and 0xFF
      val b1 = bytes[1].toInt() and 0xFF
      val b2 = bytes[2].toInt() and 0xFF
      val b3 = bytes[3].toInt() and 0xFF
      when {
        b0 == 0x7F && b1 == 'E'.code && b2 == 'L'.code && b3 == 'F'.code -> return "ELF_BINARY_IMAGE"
        b0 == 'P'.code && b1 == 'K'.code && b2 == 0x03 && b3 == 0x04 -> return if (ext == "apk" || ext == "xapk") "ANDROID_PKG_MANIFEST" else "ZIP_ARCHIVE_CONTAINER"
        b0 == 'X'.code && b1 == 'E'.code && b2 == 'X'.code && b3 == '2'.code -> return "XBOX360_XEX2_DISC"
        b0 == 'P'.code && b1 == 'F'.code && b2 == 'S'.code && b3 == '0'.code -> return "SWITCH_NSP_PFS0"
        b0 == 0x7F && b1 == 'P'.code && b2 == 'K'.code && b3 == 'G'.code -> return "PSN_PKG_CONTAINER"
        b0 == 'I'.code && b1 == 'W'.code && b2 == 'f'.code && b3 == 'f'.code -> return "COD_IW_FASTFILE"
        b0 == 'C'.code && b1 == 'H'.code && b2 == 'D'.code -> return "CHD_DISC_HUNK"
        b0 == '{'.code -> return "JSON_COLLECTION_MANIFEST"
      }
      if (bytes.size > 0x8006) {
        val isoSig = String(bytes, 0x8001, 5, Charsets.US_ASCII)
        if (isoSig == "CD001") return "ISO9660_OPTICAL_DISC"
      }
    }
    return when (ext) {
      "vdf" -> "STEAM_VDF_MANIFEST"
      "gdt" -> "BO3_GDT_TABLE"
      "ff" -> "COD_FASTFILE_BUNDLE"
      "gcol" -> "GCOL_COLLECTION_FILE"
      "json" -> "JSON_MANIFEST"
      "nsp", "xci" -> "SWITCH_CART_IMAGE"
      "iso", "bin", "cue" -> "OPTICAL_DISC_IMAGE"
      "pkg", "gp4", "gp5" -> "PLAYSTATION_PKG_IMAGE"
      "xex", "god", "xvd" -> "XBOX_GAME_CONTAINER"
      "apk", "obb", "xapk" -> "MOBILE_METADATA_PACKAGE"
      else -> "CUSTOM_COLLECTION_DATA"
    }
  }

  private fun tryParseJsonManifest(ext: String, bytes: ByteArray): JSONObject? {
    if (ext !in setOf("json", "gcol", "manifest", "cfg", "vdf")) {
      val firstChar = bytes.firstOrNull()?.toInt()?.toChar()
      if (firstChar != '{') return null
    }
    if (bytes.size > 1024 * 1024) return null
    val text = runCatching { bytes.toString(Charsets.UTF_8).trim() }.getOrNull() ?: return null
    if (!text.startsWith("{")) return null
    return runCatching { JSONObject(text) }.getOrNull()
  }

  private fun inferGameIdFromFileNameAndBytes(fileName: String, bytes: ByteArray): String {
    val lower = fileName.lowercase(Locale.US)
    val snippet = if (bytes.isNotEmpty()) {
      bytes.copyOfRange(0, minOf(bytes.size, 1024)).toString(Charsets.ISO_8859_1).lowercase(Locale.US)
    } else ""
    val hay = "$lower $snippet"
    return when {
      hay.contains("infamous") || hay.contains("empire") || hay.contains("mcgrath") -> "empire_city_infamous"
      hay.contains("prototype") || hay.contains("mercer") || hay.contains("blacklight") -> "blacklight_conduit"
      hay.contains("arkham") || hay.contains("batman") || hay.contains("blackgate") -> "gotham_arkham"
      hay.contains("spider") || hay.contains("symbiote") -> "spiderverse_queens"
      hay.contains("ironman") || hay.contains("iron_man") || hay.contains("stark") -> "stark_orbital"
      hay.contains("godofwar") || hay.contains("god_of_war") || hay.contains("kratos") || hay.contains("abyss") -> "hellbreaker_citadel"
      hay.contains("force_unleashed") || hay.contains("starkiller") -> "aegis_starblade"
      hay.contains("prequel") || hay.contains("mustafar") || hay.contains("naboo") || hay.contains("revenge") -> "sector_star_wars_nexus"
      hay.contains("dead_space") || hay.contains("deadspace") || hay.contains("ishimura") -> "dead_space_ishimura"
      hay.contains("superman") || hay.contains("gta4") || hay.contains("gta_iv") || hay.contains("liberty") -> "mr_crossover_nexus"
      hay.contains("bo3") || hay.contains("shadows") || hay.contains("der_eisendrache") -> "sector_zero"
      hay.contains("bo2") || hay.contains("origins") || hay.contains("tranzit") -> "cod_bo2"
      hay.contains("bo1") || hay.contains("kino") -> "cod_bo1"
      hay.contains("waw") || hay.contains("der_riese") -> "cod_waw"
      hay.contains("warzone") || hay.contains("mw3") || hay.contains("verdansk") -> "cod_mw"
      hay.contains("brick") || hay.contains("lego") -> "brick_verse_nexus"
      hay.contains("h1z1") || hay.contains("kotk") -> "h1z1_outbreak"
      hay.contains("marvel") || hay.contains("alliance") -> "marvel_multiverse_alliance"
      hay.contains("mortal") || hay.contains("kombat") || hay.contains("onslaught") -> "mortal_kombat_onslaught"
      hay.contains("destiny") || hay.contains("traveler") -> "destiny_guardians"
      hay.contains("just_cause") || hay.contains("justcause") || hay.contains("medici") -> "just_cause_mobile"
      hay.contains("ship_of_heroes") || hay.contains("apotheosis") -> "ship_of_heroes_apotheosis"
      hay.contains("chrono") || hay.contains("stargate") -> "chrono_vault"
      else -> "campaign_origins"
    }
  }

  private fun inferConsoleIdFromExtension(
    ext: String,
    magicSig: String,
    game: CollectionGameProfile,
  ): String {
    return when {
      ext in setOf("nsp", "xci", "nsz", "nro") || magicSig == "SWITCH_NSP_PFS0" -> "switch_handheld"
      ext in setOf("xex", "god") || magicSig == "XBOX360_XEX2_DISC" -> "xbox_360_xenon"
      ext in setOf("xvd", "xvc", "xml") -> "xbox_series"
      ext in setOf("gp4", "gp5") -> "ps5_dualsense"
      ext == "pkg" && "ps3_cell_rsx" in game.supportedConsoleIds -> "ps3_cell_rsx"
      ext == "pkg" -> "ps5_dualsense"
      ext in setOf("ff", "gdt", "vdf", "xmodel_export", "xanim_export") -> "steam_deck"
      ext in setOf("apk", "obb", "xapk") -> "android_collection_deck"
      ext == "exe" || ext == "pak" -> "pc_desktop"
      ext == "iso" || ext == "bin" || ext == "cue" || ext == "chd" -> {
        if ("ps3_cell_rsx" in game.supportedConsoleIds) "ps3_cell_rsx"
        else if ("xbox_360_xenon" in game.supportedConsoleIds) "xbox_360_xenon"
        else game.defaultConsoleId
      }
      else -> game.defaultConsoleId
    }
  }

  private fun formatLabelFor(ext: String, magicSig: String): String = when {
    magicSig == "JSON_COLLECTION_MANIFEST" -> "Collection Manifest (.${ext.ifEmpty { "gcol" }.uppercase(Locale.US)})"
    magicSig == "ISO9660_OPTICAL_DISC" -> "ISO9660 Optical Disc (.ISO)"
    magicSig == "XBOX360_XEX2_DISC" -> "Xbox 360 Executable (.XEX)"
    magicSig == "SWITCH_NSP_PFS0" -> "Nintendo Switch PFS0 (.NSP)"
    magicSig == "PSN_PKG_CONTAINER" -> "PlayStation Package (.PKG)"
    magicSig == "COD_IW_FASTFILE" -> "BO3 / CoD FastFile (.FF)"
    magicSig == "STEAM_VDF_MANIFEST" -> "Steam Workshop (.VDF)"
    magicSig == "BO3_GDT_TABLE" -> "BO3 Mod Tools Asset (.GDT)"
    magicSig == "ANDROID_PKG_MANIFEST" -> "Mobile Package Metadata (.APK)"
    else -> "${ext.ifEmpty { "BIN" }.uppercase(Locale.US)} Game File"
  }

  private fun computeFastHexChecksum(fileName: String, bytes: ByteArray, size: Long): String {
    var hash = 0x811C9DC5.toInt()
    val step = maxOf(1, bytes.size / 4096)
    var i = 0
    while (i < bytes.size) {
      hash = (hash xor (bytes[i].toInt() and 0xFF)) * 0x01000193
      i += step
    }
    hash = (hash xor size.toInt()) * 0x01000193
    hash = hash xor fileName.hashCode()
    return Integer.toHexString(hash).uppercase(Locale.US).padStart(8, '0')
  }
}
