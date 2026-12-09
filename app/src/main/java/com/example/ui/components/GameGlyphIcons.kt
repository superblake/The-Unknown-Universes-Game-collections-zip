package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.model.DogCompanionSpec
import com.example.data.model.EquipmentSlotType
import com.example.data.model.HealingCatCompanionSpec
import com.example.data.model.StuffedAnimalSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeaponGlyphIcon(
  weaponId: String,
  accentColor: Color,
  modifier: Modifier = Modifier.size(34.dp),
  isWonder: Boolean = false,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val stroke = Stroke(width = (w * 0.065f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)

    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.28f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.50f,
      center = Offset(cx, cy),
    )

    val id = weaponId.lowercase()
    when {
      id.contains("sword") || id.contains("blade") || id.contains("spear") || id.contains("kunai") || id.contains("bow") -> {
        rotate(-35f, pivot = Offset(cx, cy)) {
          // Glow blade
          val blade = Path().apply {
            moveTo(w * 0.16f, cy)
            lineTo(w * 0.72f, cy - h * 0.08f)
            lineTo(w * 0.90f, cy)
            lineTo(w * 0.72f, cy + h * 0.08f)
            close()
          }
          drawPath(blade, color = accentColor.copy(alpha = 0.85f))
          drawPath(blade, color = Color.White, style = Stroke(width = w * 0.04f))
          // Crossguard + hilt
          drawLine(Color(0xFFE2E8F0), Offset(w * 0.25f, cy - h * 0.18f), Offset(w * 0.25f, cy + h * 0.18f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
          drawLine(Color(0xFF94A3B8), Offset(w * 0.08f, cy), Offset(w * 0.25f, cy), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        }
      }
      isWonder || id.contains("ray") || id.contains("staff") || id.contains("phaser") || id.contains("plasma") || id.contains("arc") -> {
        rotate(-20f, pivot = Offset(cx, cy)) {
          // Futuristic emitter barrel + coils + glowing orb
          drawRoundRect(
            color = accentColor.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.16f, cy - h * 0.13f),
            size = Size(w * 0.52f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.16f, cy - h * 0.13f),
            size = Size(w * 0.52f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = stroke,
          )
          // Fins/rings
          drawLine(Color.White, Offset(w * 0.54f, cy - h * 0.20f), Offset(w * 0.54f, cy + h * 0.18f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
          drawLine(Color.White, Offset(w * 0.65f, cy - h * 0.16f), Offset(w * 0.65f, cy + h * 0.14f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
          // Grip
          drawLine(accentColor, Offset(w * 0.28f, cy + h * 0.10f), Offset(w * 0.20f, cy + h * 0.30f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
          // Energy tip
          drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.80f, cy))
          drawCircle(color = accentColor, radius = w * 0.14f, center = Offset(w * 0.80f, cy), style = Stroke(w * 0.04f))
        }
      }
      id.contains("gjallarhorn") || id.contains("launcher") -> {
        rotate(-18f, pivot = Offset(cx, cy)) {
          // Heavy shoulder tube
          drawRoundRect(
            color = accentColor.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.10f, cy - h * 0.16f),
            size = Size(w * 0.78f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.10f, cy - h * 0.16f),
            size = Size(w * 0.78f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = stroke,
          )
          // Collar bands
          drawLine(Color(0xFFFFD54F), Offset(w * 0.72f, cy - h * 0.18f), Offset(w * 0.72f, cy + h * 0.14f), strokeWidth = w * 0.07f)
          drawLine(Color.White, Offset(w * 0.34f, cy + h * 0.12f), Offset(w * 0.30f, cy + h * 0.28f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }
      }
      id.contains("pistol") || id.contains("m1911") || id.contains("mauser") || id.contains("ace_spades") || id.contains("thorn") -> {
        rotate(-15f, pivot = Offset(cx, cy)) {
          drawRoundRect(
            color = accentColor.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.20f, cy - h * 0.18f),
            size = Size(w * 0.62f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.20f, cy - h * 0.18f),
            size = Size(w * 0.62f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = stroke,
          )
          // Grip + Trigger guard
          drawLine(accentColor, Offset(w * 0.32f, cy), Offset(w * 0.24f, cy + h * 0.28f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
          drawCircle(Color.White, radius = w * 0.06f, center = Offset(w * 0.45f, cy + h * 0.07f), style = Stroke(w * 0.035f))
        }
      }
      id.contains("sniper") || id.contains("drakon") -> {
        rotate(-20f, pivot = Offset(cx, cy)) {
          // Long barrel + optic scope
          drawLine(accentColor, Offset(w * 0.08f, cy + h * 0.04f), Offset(w * 0.92f, cy + h * 0.04f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
          drawRoundRect(Color.White, Offset(w * 0.28f, cy - h * 0.18f), Size(w * 0.34f, h * 0.12f), CornerRadius(4f, 4f))
          drawLine(Color(0xFFCBD5E1), Offset(w * 0.48f, cy + h * 0.08f), Offset(w * 0.44f, cy + h * 0.24f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        }
      }
      else -> {
        // Carbine / AR / SMG / LMG silhouette with magazine & optic
        rotate(-22f, pivot = Offset(cx, cy)) {
          // Body receiver
          drawRoundRect(
            color = accentColor.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.14f, cy - h * 0.10f),
            size = Size(w * 0.56f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.14f, cy - h * 0.10f),
            size = Size(w * 0.56f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = stroke,
          )
          // Extended barrel
          drawLine(Color.White, Offset(w * 0.70f, cy - h * 0.03f), Offset(w * 0.90f, cy - h * 0.03f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
          // Curved magazine + pistol grip
          drawLine(accentColor, Offset(w * 0.52f, cy + h * 0.06f), Offset(w * 0.58f, cy + h * 0.28f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
          drawLine(Color(0xFFE2E8F0), Offset(w * 0.30f, cy + h * 0.06f), Offset(w * 0.24f, cy + h * 0.24f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
          // Top holo optic
          drawRoundRect(Color.White, Offset(w * 0.34f, cy - h * 0.21f), Size(w * 0.18f, h * 0.09f), CornerRadius(3f, 3f))
        }
      }
    }
  }
}

@Composable
fun EquipmentGlyphIcon(
  equipmentId: String,
  slotType: EquipmentSlotType,
  accentColor: Color,
  modifier: Modifier = Modifier.size(32.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val stroke = Stroke(width = (w * 0.07f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      color = accentColor.copy(alpha = 0.20f),
      radius = w * 0.46f,
      center = Offset(cx, cy),
    )

    val id = equipmentId.lowercase()
    when {
      id.contains("stim") || id.contains("heal") || id.contains("insertion") -> {
        // Syringe / med cross
        rotate(-30f, pivot = Offset(cx, cy)) {
          drawRoundRect(accentColor.copy(alpha = 0.35f), Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.48f), CornerRadius(6f, 6f))
          drawRoundRect(accentColor, Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.48f), CornerRadius(6f, 6f), style = stroke)
          drawLine(Color.White, Offset(cx, h * 0.12f), Offset(cx, h * 0.24f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
          drawLine(Color.White, Offset(cx, h * 0.72f), Offset(cx, h * 0.88f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        }
        drawLine(Color.White, Offset(cx - w * 0.09f, cy), Offset(cx + w * 0.09f, cy), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx, cy - h * 0.09f), Offset(cx, cy + h * 0.09f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
      }
      id.contains("c4") || id.contains("satchel") -> {
        drawRoundRect(accentColor.copy(alpha = 0.38f), Offset(w * 0.22f, h * 0.28f), Size(w * 0.56f, h * 0.48f), CornerRadius(6f, 6f))
        drawRoundRect(accentColor, Offset(w * 0.22f, h * 0.28f), Size(w * 0.56f, h * 0.48f), CornerRadius(6f, 6f), style = stroke)
        drawLine(Color.White, Offset(w * 0.64f, h * 0.14f), Offset(w * 0.64f, h * 0.28f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFF1744), radius = w * 0.08f, center = Offset(cx, cy))
      }
      id.contains("molotov") || id.contains("sandstorm") -> {
        // Bottle + flame
        drawRoundRect(accentColor.copy(alpha = 0.42f), Offset(w * 0.32f, h * 0.44f), Size(w * 0.36f, h * 0.40f), CornerRadius(8f, 8f))
        drawRoundRect(accentColor, Offset(w * 0.32f, h * 0.44f), Size(w * 0.36f, h * 0.40f), CornerRadius(8f, 8f), style = stroke)
        drawLine(Color.White, Offset(cx, h * 0.28f), Offset(cx, h * 0.44f), strokeWidth = w * 0.10f)
        drawCircle(Color(0xFFFFD54F), radius = w * 0.11f, center = Offset(cx, h * 0.22f))
      }
      id.contains("web") -> {
        for (i in 0 until 6) {
          val ang = (i * PI / 3.0).toFloat()
          drawLine(accentColor, Offset(cx, cy), Offset(cx + cos(ang) * w * 0.36f, cy + sin(ang) * h * 0.36f), strokeWidth = w * 0.05f)
        }
        drawCircle(Color.White, radius = w * 0.22f, center = Offset(cx, cy), style = Stroke(w * 0.04f))
        drawCircle(accentColor, radius = w * 0.10f, center = Offset(cx, cy))
      }
      id.contains("emp") || id.contains("force") || id.contains("gersh") || id.contains("kazimir") -> {
        drawCircle(accentColor, radius = w * 0.20f, center = Offset(cx, cy))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(w * 0.055f))
        drawBolt(cx, cy, w * 0.18f, Color(0xFF0F172A))
      }
      slotType == EquipmentSlotType.LETHAL -> {
        // Frag grenade pineapple + lever
        drawCircle(accentColor.copy(alpha = 0.45f), radius = w * 0.26f, center = Offset(cx, cy + h * 0.06f))
        drawCircle(accentColor, radius = w * 0.26f, center = Offset(cx, cy + h * 0.06f), style = stroke)
        drawLine(Color.White, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.62f, h * 0.22f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFD54F), radius = w * 0.08f, center = Offset(w * 0.68f, h * 0.26f), style = Stroke(w * 0.04f))
      }
      else -> {
        // Tactical emitter beacon
        drawCircle(accentColor.copy(alpha = 0.35f), radius = w * 0.22f, center = Offset(cx, cy))
        drawCircle(accentColor, radius = w * 0.32f, center = Offset(cx, cy), style = Stroke(w * 0.06f))
        drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx, cy))
      }
    }
  }
}

@Composable
fun PerkGlyphIcon(
  perkId: String,
  isBottle: Boolean,
  accentColor: Color,
  modifier: Modifier = Modifier.size(34.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f
    val stroke = Stroke(width = (w * 0.06f).coerceAtLeast(1.7f), cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Backlight glow
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.36f), Color.Transparent), center = Offset(cx, h * 0.5f), radius = w * 0.50f),
      radius = w * 0.48f,
      center = Offset(cx, h * 0.5f),
    )

    if (isBottle) {
      // Classic Zombies Perk Bottle Silhouette
      val bottlePath = Path().apply {
        moveTo(w * 0.41f, h * 0.14f)
        lineTo(w * 0.59f, h * 0.14f)
        lineTo(w * 0.59f, h * 0.30f)
        lineTo(w * 0.72f, h * 0.44f)
        lineTo(w * 0.72f, h * 0.86f)
        lineTo(w * 0.28f, h * 0.86f)
        lineTo(w * 0.28f, h * 0.44f)
        lineTo(w * 0.41f, h * 0.30f)
        close()
      }
      drawPath(bottlePath, color = accentColor.copy(alpha = 0.35f))
      drawPath(bottlePath, color = accentColor, style = stroke)
      // Bottle Cap
      drawRoundRect(Color.White, Offset(w * 0.38f, h * 0.09f), Size(w * 0.24f, h * 0.07f), CornerRadius(3f, 3f))
    } else {
      // Classic Zombies Perk Can Silhouette
      drawRoundRect(
        color = accentColor.copy(alpha = 0.36f),
        topLeft = Offset(w * 0.26f, h * 0.20f),
        size = Size(w * 0.48f, h * 0.68f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
      )
      drawRoundRect(
        color = accentColor,
        topLeft = Offset(w * 0.26f, h * 0.20f),
        size = Size(w * 0.48f, h * 0.68f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        style = stroke,
      )
      drawLine(Color.White, Offset(w * 0.30f, h * 0.26f), Offset(w * 0.70f, h * 0.26f), strokeWidth = w * 0.045f)
      drawCircle(Color(0xFFE2E8F0), radius = w * 0.055f, center = Offset(cx, h * 0.16f), style = Stroke(w * 0.035f))
    }

    // Inner Emblem per Perk ID
    val id = perkId.lowercase()
    when {
      id.contains("juggernog") || id.contains("juggernaut") || id.contains("aegis") -> {
        drawLine(Color.White, Offset(cx - w * 0.11f, cy + h * 0.06f), Offset(cx + w * 0.11f, cy + h * 0.06f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx, cy - h * 0.05f), Offset(cx, cy + h * 0.17f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
      }
      id.contains("speed") || id.contains("overdrive") -> {
        drawLine(Color.White, Offset(cx - w * 0.12f, cy + h * 0.02f), Offset(cx - w * 0.01f, cy + h * 0.10f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx - w * 0.01f, cy + h * 0.10f), Offset(cx - w * 0.12f, cy + h * 0.18f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + w * 0.02f, cy + h * 0.02f), Offset(cx + w * 0.13f, cy + h * 0.10f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + w * 0.13f, cy + h * 0.10f), Offset(cx + w * 0.02f, cy + h * 0.18f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
      }
      id.contains("double") -> {
        drawLine(Color(0xFFFFF59D), Offset(cx - w * 0.07f, cy - h * 0.02f), Offset(cx - w * 0.07f, cy + h * 0.18f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFF59D), Offset(cx + w * 0.07f, cy - h * 0.02f), Offset(cx + w * 0.07f, cy + h * 0.18f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
      }
      id.contains("mule") -> {
        drawLine(Color.White, Offset(cx - w * 0.10f, cy), Offset(cx - w * 0.10f, cy + h * 0.17f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx, cy - h * 0.02f), Offset(cx, cy + h * 0.17f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + w * 0.10f, cy), Offset(cx + w * 0.10f, cy + h * 0.17f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
      }
      id.contains("quick") || id.contains("revive") -> {
        drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx, cy + h * 0.08f), style = Stroke(w * 0.045f))
        drawCircle(Color.White, radius = w * 0.04f, center = Offset(cx, cy + h * 0.08f))
      }
      id.contains("stamin") || id.contains("freeflow") -> {
        val sprint = Path().apply {
          moveTo(cx - w * 0.10f, cy + h * 0.16f)
          lineTo(cx, cy - h * 0.03f)
          lineTo(cx + w * 0.10f, cy + h * 0.16f)
        }
        drawPath(sprint, color = Color.White, style = Stroke(w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
      }
      id.contains("electric") || id.contains("elemental") -> {
        drawBolt(cx, cy + h * 0.07f, w * 0.16f, Color.White)
      }
      id.contains("deadshot") -> {
        drawCircle(Color.White, radius = w * 0.11f, center = Offset(cx, cy + h * 0.07f), style = Stroke(w * 0.04f))
        drawLine(Color.White, Offset(cx - w * 0.15f, cy + h * 0.07f), Offset(cx + w * 0.15f, cy + h * 0.07f), strokeWidth = w * 0.035f)
        drawLine(Color.White, Offset(cx, cy - h * 0.08f), Offset(cx, cy + h * 0.22f), strokeWidth = w * 0.035f)
      }
      id.contains("widow") -> {
        drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx, cy + h * 0.07f), style = Stroke(w * 0.04f))
        drawLine(Color(0xFFFF1744), Offset(cx - w * 0.06f, cy + h * 0.07f), Offset(cx + w * 0.06f, cy + h * 0.07f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
      }
      id.contains("vulture") -> {
        val diamond = Path().apply {
          moveTo(cx, cy - h * 0.06f)
          lineTo(cx + w * 0.12f, cy + h * 0.07f)
          lineTo(cx, cy + h * 0.20f)
          lineTo(cx - w * 0.12f, cy + h * 0.07f)
          close()
        }
        drawPath(diamond, color = Color.White)
      }
      id.contains("spartan") || id.contains("fury") -> {
        drawLine(Color.White, Offset(cx - w * 0.10f, cy - h * 0.02f), Offset(cx + w * 0.10f, cy + h * 0.17f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + w * 0.10f, cy - h * 0.02f), Offset(cx - w * 0.10f, cy + h * 0.17f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
      }
      else -> {
        drawStarBurst(cx, cy + h * 0.07f, w * 0.14f, Color.White)
      }
    }
  }
}

@Composable
fun AbilityGlyphIcon(
  abilityId: String,
  accentColor: Color,
  modifier: Modifier = Modifier.size(32.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val stroke = Stroke(width = (w * 0.068f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.34f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.48f,
      center = Offset(cx, cy),
    )

    val id = abilityId.lowercase()
    when {
      id.contains("stasis") || id.contains("cryo") -> {
        // Cryo snowflake prism
        for (i in 0 until 6) {
          val a = (i * PI / 3.0).toFloat()
          drawLine(Color.White, Offset(cx, cy), Offset(cx + cos(a) * w * 0.34f, cy + sin(a) * h * 0.34f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        }
        drawCircle(accentColor, radius = w * 0.14f, center = Offset(cx, cy))
      }
      id.contains("soul") || id.contains("heal") || id.contains("cat") -> {
        // Healing shield / radiant spirit cross
        drawCircle(accentColor.copy(alpha = 0.35f), radius = w * 0.34f, center = Offset(cx, cy))
        drawCircle(accentColor, radius = w * 0.34f, center = Offset(cx, cy), style = stroke)
        drawLine(Color.White, Offset(cx - w * 0.16f, cy), Offset(cx + w * 0.16f, cy), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx, cy - h * 0.16f), Offset(cx, cy + h * 0.16f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
      }
      id.contains("kyber") || id.contains("arc") || id.contains("dash") -> {
        drawBolt(cx, cy, w * 0.32f, Color.White)
        drawBolt(cx, cy, w * 0.24f, accentColor)
      }
      id.contains("slide") -> {
        // Double aerodynamic slide chevrons + speed line
        drawLine(Color.White, Offset(w * 0.20f, h * 0.72f), Offset(w * 0.78f, h * 0.72f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        val ch1 = Path().apply {
          moveTo(w * 0.26f, h * 0.24f)
          lineTo(w * 0.48f, h * 0.44f)
          lineTo(w * 0.26f, h * 0.62f)
        }
        val ch2 = Path().apply {
          moveTo(w * 0.50f, h * 0.24f)
          lineTo(w * 0.72f, h * 0.44f)
          lineTo(w * 0.50f, h * 0.62f)
        }
        drawPath(ch1, color = accentColor, style = stroke)
        drawPath(ch2, color = Color.White, style = stroke)
      }
      id.contains("nova") || id.contains("barrage") || id.contains("magic") -> {
        // Cosmic arcane star + orbit ring
        drawCircle(accentColor.copy(alpha = 0.75f), radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(w * 0.055f))
        drawStarBurst(cx, cy, w * 0.26f, Color.White)
        drawCircle(accentColor, radius = w * 0.10f, center = Offset(cx, cy))
      }
      else -> {
        drawStarBurst(cx, cy, w * 0.28f, accentColor)
        drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx, cy))
      }
    }
  }
}

@Composable
fun HealingCatVectorPortrait(
  spec: HealingCatCompanionSpec,
  modifier: Modifier = Modifier.size(56.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    val primary = Color(spec.primaryHex)
    val secondary = Color(spec.secondaryHex)
    val accent = Color(spec.accentHex)

    // Healing aura backdrop
    drawCircle(
      brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.38f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.50f,
      center = Offset(cx, cy),
    )

    // Tail (Felix has fluffy long tail, Tom/Twin/Zeena have striped long tail, Jeffery has short bobtail)
    if (spec.hasShortTail) {
      drawCircle(primary, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.64f))
      drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.78f, h * 0.63f))
    } else {
      val tailThickness = if (spec.hasLongFluffyHair) w * 0.12f else w * 0.075f
      drawLine(
        color = primary,
        start = Offset(w * 0.68f, h * 0.72f),
        end = Offset(w * 0.86f, h * 0.42f),
        strokeWidth = tailThickness,
        cap = StrokeCap.Round,
      )
      if (spec.hasTabbyStripes) {
        drawLine(secondary, Offset(w * 0.73f, h * 0.63f), Offset(w * 0.77f, h * 0.59f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
        drawLine(secondary, Offset(w * 0.79f, h * 0.53f), Offset(w * 0.83f, h * 0.49f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
      }
      drawCircle(Color.White, radius = tailThickness * 0.48f, center = Offset(w * 0.86f, h * 0.42f))
    }

    // Fluffy fur puffs if Felix (long haired tuxedo)
    if (spec.hasLongFluffyHair) {
      drawCircle(primary, radius = w * 0.27f, center = Offset(cx, h * 0.64f))
      drawCircle(primary, radius = w * 0.25f, center = Offset(cx, h * 0.44f))
      // Cheek fluff
      drawCircle(Color.White, radius = w * 0.12f, center = Offset(cx - w * 0.16f, h * 0.49f))
      drawCircle(Color.White, radius = w * 0.12f, center = Offset(cx + w * 0.16f, h * 0.49f))
    }

    // Cat ears + soft pink inner ears
    val leftEar = Path().apply {
      moveTo(w * 0.27f, h * 0.40f)
      lineTo(w * 0.24f, h * 0.16f)
      lineTo(w * 0.43f, h * 0.29f)
      close()
    }
    val rightEar = Path().apply {
      moveTo(w * 0.73f, h * 0.40f)
      lineTo(w * 0.76f, h * 0.16f)
      lineTo(w * 0.57f, h * 0.29f)
      close()
    }
    drawPath(leftEar, color = primary)
    drawPath(rightEar, color = primary)
    drawCircle(Color(0xFFF48FB1).copy(alpha = 0.7f), radius = w * 0.04f, center = Offset(w * 0.31f, h * 0.28f))
    drawCircle(Color(0xFFF48FB1).copy(alpha = 0.7f), radius = w * 0.04f, center = Offset(w * 0.69f, h * 0.28f))

    // Body + White Tuxedo/Chest Bib
    drawCircle(primary, radius = w * 0.23f, center = Offset(cx, h * 0.67f))
    if (spec.hasTabbyStripes) {
      drawLine(secondary, Offset(cx - w * 0.16f, h * 0.60f), Offset(cx - w * 0.08f, h * 0.62f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
      drawLine(secondary, Offset(cx + w * 0.16f, h * 0.60f), Offset(cx + w * 0.08f, h * 0.62f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    }
    if (spec.whiteChestAndPaws) {
      drawCircle(Color(0xFFF8FAFC), radius = w * 0.12f, center = Offset(cx, h * 0.68f))
      // Front paws
      drawCircle(Color.White, radius = w * 0.065f, center = Offset(cx - w * 0.11f, h * 0.84f))
      drawCircle(Color.White, radius = w * 0.065f, center = Offset(cx + w * 0.11f, h * 0.84f))
    }

    // Head
    drawCircle(primary, radius = w * 0.22f, center = Offset(cx, h * 0.42f))

    // Tabby stripes (Forehead M-stripes + cheek stripes) & white/cream muzzle
    if (spec.hasTabbyStripes) {
      drawLine(secondary, Offset(cx - w * 0.08f, h * 0.25f), Offset(cx - w * 0.04f, h * 0.34f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
      drawLine(secondary, Offset(cx, h * 0.23f), Offset(cx, h * 0.34f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
      drawLine(secondary, Offset(cx + w * 0.08f, h * 0.25f), Offset(cx + w * 0.04f, h * 0.34f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
      drawLine(secondary, Offset(cx - w * 0.19f, h * 0.43f), Offset(cx - w * 0.11f, h * 0.44f), strokeWidth = w * 0.026f, cap = StrokeCap.Round)
      drawLine(secondary, Offset(cx + w * 0.19f, h * 0.43f), Offset(cx + w * 0.11f, h * 0.44f), strokeWidth = w * 0.026f, cap = StrokeCap.Round)
      // White/cream muzzle + chin
      drawCircle(Color(0xFFF8FAFC), radius = w * 0.095f, center = Offset(cx, h * 0.50f))
    } else {
      // Tuxedo white inverted V muzzle
      val tuxMask = Path().apply {
        moveTo(cx, h * 0.37f)
        lineTo(cx - w * 0.13f, h * 0.54f)
        lineTo(cx + w * 0.13f, h * 0.54f)
        close()
      }
      drawPath(tuxMask, color = Color(0xFFF8FAFC))
    }

    // Eyes + Nose + Healing Cross
    drawCircle(accent, radius = w * 0.042f, center = Offset(cx - w * 0.085f, h * 0.41f))
    drawCircle(accent, radius = w * 0.042f, center = Offset(cx + w * 0.085f, h * 0.41f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.018f, center = Offset(cx - w * 0.085f, h * 0.41f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.018f, center = Offset(cx + w * 0.085f, h * 0.41f))
    drawCircle(Color(0xFFF48FB1), radius = w * 0.028f, center = Offset(cx, h * 0.48f))

    // Floating heal spark badge top-left
    drawLine(accent, Offset(w * 0.12f, h * 0.20f), Offset(w * 0.24f, h * 0.20f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(accent, Offset(w * 0.18f, h * 0.14f), Offset(w * 0.18f, h * 0.26f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
  }
}

@Composable
fun DogCompanionVectorPortrait(
  spec: DogCompanionSpec,
  modifier: Modifier = Modifier.size(56.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    val primary = Color(spec.primaryHex)
    val secondary = Color(spec.secondaryHex)
    val accent = Color(spec.accentHex)
    val ink = if (spec.isBlackFur) Color(0xFF030508) else Color(0xFF1E293B)

    // Guardian aura backdrop
    drawCircle(
      brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.36f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.50f,
      center = Offset(cx, cy),
    )

    // Wagging tail
    val tailThickness = w * 0.08f
    drawLine(
      color = primary,
      start = Offset(w * 0.68f, h * 0.72f),
      end = Offset(w * 0.88f, h * 0.44f),
      strokeWidth = tailThickness,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = ink,
      start = Offset(w * 0.68f, h * 0.72f),
      end = Offset(w * 0.88f, h * 0.44f),
      strokeWidth = 1.8f,
      cap = StrokeCap.Round,
    )

    // Dog Ears (Rocxie has alert upright ears; Trixie has sleek athletic guard ears)
    if (spec.isWhiteFur) {
      val leftEar = Path().apply {
        moveTo(w * 0.26f, h * 0.42f)
        lineTo(w * 0.22f, h * 0.14f)
        lineTo(w * 0.40f, h * 0.28f)
        close()
      }
      val rightEar = Path().apply {
        moveTo(w * 0.60f, h * 0.28f)
        lineTo(w * 0.78f, h * 0.14f)
        lineTo(w * 0.74f, h * 0.42f)
        close()
      }
      drawPath(leftEar, color = primary)
      drawPath(rightEar, color = primary)
      drawPath(leftEar, color = ink, style = Stroke(width = 1.8f))
      drawPath(rightEar, color = ink, style = Stroke(width = 1.8f))
      // Soft pink inner ear
      drawCircle(Color(0xFFFFB5C5), radius = w * 0.045f, center = Offset(w * 0.29f, h * 0.26f))
      drawCircle(Color(0xFFFFB5C5), radius = w * 0.045f, center = Offset(w * 0.71f, h * 0.26f))
    } else {
      val leftEar = Path().apply {
        moveTo(w * 0.28f, h * 0.38f)
        lineTo(w * 0.16f, h * 0.22f)
        lineTo(w * 0.36f, h * 0.25f)
        close()
      }
      val rightEar = Path().apply {
        moveTo(w * 0.64f, h * 0.25f)
        lineTo(w * 0.84f, h * 0.22f)
        lineTo(w * 0.72f, h * 0.38f)
        close()
      }
      drawPath(leftEar, color = primary)
      drawPath(rightEar, color = primary)
      drawPath(leftEar, color = secondary, style = Stroke(width = 2.0f))
      drawPath(rightEar, color = secondary, style = Stroke(width = 2.0f))
    }

    // Torso
    drawRoundRect(
      color = primary,
      topLeft = Offset(cx - w * 0.24f, h * 0.52f),
      size = Size(w * 0.48f, h * 0.36f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
    )
    drawRoundRect(
      color = ink,
      topLeft = Offset(cx - w * 0.24f, h * 0.52f),
      size = Size(w * 0.48f, h * 0.36f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
      style = Stroke(width = 2.0f),
    )

    // Head
    drawCircle(primary, radius = w * 0.24f, center = Offset(cx, h * 0.42f))
    drawCircle(ink, radius = w * 0.24f, center = Offset(cx, h * 0.42f), style = Stroke(width = 2.0f))

    // Dog Muzzle / Snout
    drawOval(
      color = if (spec.isWhiteFur) Color(0xFFF1F5F9) else Color(0xFF1E222D),
      topLeft = Offset(cx - w * 0.12f, h * 0.42f),
      size = Size(w * 0.24f, h * 0.15f),
    )
    drawOval(
      color = ink,
      topLeft = Offset(cx - w * 0.12f, h * 0.42f),
      size = Size(w * 0.24f, h * 0.15f),
      style = Stroke(width = 1.5f),
    )

    // Nose & Mouth
    drawCircle(Color(0xFF0F172A), radius = w * 0.032f, center = Offset(cx, h * 0.45f))
    drawLine(Color(0xFF0F172A), Offset(cx, h * 0.45f), Offset(cx, h * 0.52f), strokeWidth = 1.8f)

    // Eyes (Cyan guard for Rocxie, Glowing amber for Trixie)
    drawCircle(accent, radius = w * 0.040f, center = Offset(cx - w * 0.088f, h * 0.38f))
    drawCircle(accent, radius = w * 0.040f, center = Offset(cx + w * 0.088f, h * 0.38f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.018f, center = Offset(cx - w * 0.088f, h * 0.38f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.018f, center = Offset(cx + w * 0.088f, h * 0.38f))
    drawCircle(Color.White, radius = w * 0.010f, center = Offset(cx - w * 0.096f, h * 0.37f))
    drawCircle(Color.White, radius = w * 0.010f, center = Offset(cx + w * 0.080f, h * 0.37f))

    // Collar & Medal Tag
    drawLine(accent, Offset(cx - w * 0.18f, h * 0.56f), Offset(cx + w * 0.18f, h * 0.56f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD54F), radius = w * 0.034f, center = Offset(cx, h * 0.60f))
    drawCircle(ink, radius = w * 0.034f, center = Offset(cx, h * 0.60f), style = Stroke(width = 1.2f))

    // Top-left Canine crest badge
    drawCircle(accent, radius = w * 0.08f, center = Offset(w * 0.18f, h * 0.18f))
    drawCircle(Color.White, radius = w * 0.04f, center = Offset(w * 0.18f, h * 0.18f))
  }
}

@Composable
fun StuffedAnimalVectorIcon(
  spec: StuffedAnimalSpec,
  modifier: Modifier = Modifier.size(48.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f
    val bodyColor = Color(spec.primaryHex)
    val bellyColor = Color(spec.secondaryHex)
    val accent = Color(spec.accentHex)

    drawCircle(
      brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.30f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.50f),
      radius = w * 0.48f,
      center = Offset(cx, cy),
    )

    // Plush ears
    drawCircle(bodyColor, radius = w * 0.12f, center = Offset(cx - w * 0.18f, h * 0.27f))
    drawCircle(bodyColor, radius = w * 0.12f, center = Offset(cx + w * 0.18f, h * 0.27f))
    drawCircle(accent.copy(alpha = 0.7f), radius = w * 0.06f, center = Offset(cx - w * 0.18f, h * 0.27f))
    drawCircle(accent.copy(alpha = 0.7f), radius = w * 0.06f, center = Offset(cx + w * 0.18f, h * 0.27f))

    // Plush torso + arms
    drawCircle(bodyColor, radius = w * 0.24f, center = Offset(cx, h * 0.67f))
    drawCircle(bodyColor, radius = w * 0.10f, center = Offset(cx - w * 0.24f, h * 0.64f))
    drawCircle(bodyColor, radius = w * 0.10f, center = Offset(cx + w * 0.24f, h * 0.64f))
    drawCircle(bellyColor, radius = w * 0.14f, center = Offset(cx, h * 0.69f))

    // Plush head
    drawCircle(bodyColor, radius = w * 0.21f, center = Offset(cx, h * 0.41f))
    // Button eyes + stitched nose
    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx - w * 0.08f, h * 0.39f))
    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx + w * 0.08f, h * 0.39f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(cx - w * 0.08f, h * 0.39f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(cx + w * 0.08f, h * 0.39f))
    drawCircle(accent, radius = w * 0.032f, center = Offset(cx, h * 0.45f))

    // Stitched belly heart / cross
    drawCircle(accent, radius = w * 0.05f, center = Offset(cx, h * 0.69f))
  }
}

@Composable
fun ElementalPrismGlyphIcon(
  accentColor: Color,
  modifier: Modifier = Modifier.size(24.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.36f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.48f,
      center = Offset(cx, cy),
    )
    val crystal = Path().apply {
      moveTo(cx, h * 0.10f)
      lineTo(w * 0.82f, cy)
      lineTo(cx, h * 0.90f)
      lineTo(w * 0.18f, cy)
      close()
    }
    drawPath(crystal, color = accentColor.copy(alpha = 0.42f))
    drawPath(crystal, color = accentColor, style = Stroke(width = (w * 0.08f).coerceAtLeast(1.8f), join = StrokeJoin.Round))
    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, h * 0.18f), Offset(cx, h * 0.82f), strokeWidth = (w * 0.05f).coerceAtLeast(1.2f))
  }
}

@Composable
fun PackAPunchGlyphIcon(
  accentColor: Color,
  modifier: Modifier = Modifier.size(24.dp),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.36f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
      radius = w * 0.48f,
      center = Offset(cx, cy),
    )
    // Anvil / Upgrade double-chevron crest
    val chevTop = Path().apply {
      moveTo(w * 0.24f, h * 0.46f)
      lineTo(cx, h * 0.20f)
      lineTo(w * 0.76f, h * 0.46f)
    }
    val chevBot = Path().apply {
      moveTo(w * 0.24f, h * 0.72f)
      lineTo(cx, h * 0.46f)
      lineTo(w * 0.76f, h * 0.72f)
    }
    val sw = (w * 0.11f).coerceAtLeast(2f)
    drawPath(chevTop, color = accentColor, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(chevBot, color = Color.White, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}

private fun DrawScope.drawBolt(cx: Float, cy: Float, r: Float, color: Color) {
  val path = Path().apply {
    moveTo(cx + r * 0.16f, cy - r * 0.95f)
    lineTo(cx - r * 0.45f, cy + r * 0.06f)
    lineTo(cx + r * 0.06f, cy + r * 0.06f)
    lineTo(cx - r * 0.22f, cy + r * 0.95f)
    lineTo(cx + r * 0.48f, cy - r * 0.10f)
    lineTo(cx - r * 0.04f, cy - r * 0.10f)
    close()
  }
  drawPath(path, color = color)
}

private fun DrawScope.drawStarBurst(cx: Float, cy: Float, r: Float, color: Color) {
  val path = Path().apply {
    for (i in 0 until 8) {
      val rad = if (i % 2 == 0) r else r * 0.40f
      val ang = (i * PI / 4.0 - PI / 2.0).toFloat()
      val x = cx + cos(ang) * rad
      val y = cy + sin(ang) * rad
      if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
  }
  drawPath(path, color = color)
}
