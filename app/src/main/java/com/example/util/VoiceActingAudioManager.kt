package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import com.example.data.model.VoiceBindingSpec
import java.io.File
import java.io.FileOutputStream

object VoiceActingAudioManager {
  private var activePlayer: MediaPlayer? = null
  private var lastPlayedMs: Long = 0L
  private const val MIN_GAMEPLAY_COOLDOWN_MS = 2200L

  fun importAudioFromUri(
    context: Context,
    uri: Uri,
    slotId: String,
  ): Result<VoiceBindingSpec> = runCatching {
    val resolver = context.applicationContext.contentResolver
    var displayName = "custom_voice_${slotId}.audio"
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) {
          cursor.getString(idx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
        }
      }
    }
    val voiceDir = File(context.applicationContext.filesDir, "voice_acting").apply {
      if (!exists()) mkdirs()
    }
    val safeSlot = slotId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    val destFile = File(voiceDir, "${safeSlot}_${System.currentTimeMillis()}.aud")
    resolver.openInputStream(uri)?.use { input ->
      FileOutputStream(destFile).use { output ->
        val copied = input.copyTo(output)
        if (copied <= 0L) error("Selected audio file was empty")
      }
    } ?: error("Unable to open selected audio file")

    VoiceBindingSpec(
      slotId = slotId,
      fileName = displayName,
      localFilePath = destFile.absolutePath,
      volume = 0.92f,
      pitch = 1.0f,
      enabled = true,
    )
  }

  fun playVoiceCue(
    context: Context,
    bindings: Map<String, VoiceBindingSpec>,
    primarySlotId: String,
    fallbackSlotId: String? = null,
    forceImmediate: Boolean = false,
  ): Boolean {
    val binding = bindings[primarySlotId]?.takeIf { it.enabled }
      ?: fallbackSlotId?.let { bindings[it] }?.takeIf { it.enabled }
      ?: return false
    val file = File(binding.localFilePath)
    if (!file.exists() || file.length() <= 0L) return false

    val now = System.currentTimeMillis()
    if (!forceImmediate && (now - lastPlayedMs) < MIN_GAMEPLAY_COOLDOWN_MS) {
      return false
    }
    lastPlayedMs = now

    return try {
      stopCurrent()
      val player = MediaPlayer()
      activePlayer = player
      player.setDataSource(file.absolutePath)
      val vol = binding.volume.coerceIn(0.05f, 1.0f)
      player.setVolume(vol, vol)
      player.setOnPreparedListener { mp ->
        if (activePlayer !== mp) {
          runCatching { mp.release() }
          return@setOnPreparedListener
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          runCatching {
            val pitchVal = binding.pitch.coerceIn(0.6f, 1.6f)
            mp.playbackParams = PlaybackParams().setPitch(pitchVal).setSpeed(1.0f)
          }
        }
        mp.start()
      }
      player.setOnCompletionListener { mp ->
        if (activePlayer === mp) activePlayer = null
        runCatching { mp.release() }
      }
      player.setOnErrorListener { mp, _, _ ->
        if (activePlayer === mp) activePlayer = null
        runCatching { mp.release() }
        true
      }
      player.prepareAsync()
      true
    } catch (e: Exception) {
      Log.w("VoiceActingManager", "Could not play custom voice: ${e.localizedMessage}")
      false
    }
  }

  fun deleteLocalFile(path: String?) {
    if (path.isNullOrBlank()) return
    runCatching {
      val f = File(path)
      if (f.exists()) f.delete()
    }
  }

  fun stopCurrent() {
    val p = activePlayer
    activePlayer = null
    if (p != null) {
      runCatching { if (p.isPlaying) p.stop() }
      runCatching { p.release() }
    }
  }
}
