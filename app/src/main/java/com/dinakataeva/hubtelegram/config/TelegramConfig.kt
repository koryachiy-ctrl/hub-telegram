package com.dinakataeva.hubtelegram.config

import android.content.Context
import android.net.Uri
import com.dinakataeva.hubtelegram.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File

/**
 * Конфигурация клиента hub_telegram.
 *
 * ВАЖНО: API_ID и API_HASH задаются ОДИН РАЗ перед сборкой (либо через GitHub Secrets
 * TELEGRAM_API_ID / TELEGRAM_API_HASH, либо прямо здесь в DEFAULT_API_ID / DEFAULT_API_HASH).
 * После сборки в .apk пользователю (и при пересылке приложения) НИКОГДА не показывается
 * экран ввода API-адреса или API-ключа — только обычный вход по номеру телефона.
 */
object TelegramConfig {
    const val APP_NAME = "Global goals"
    const val APP_AUTHOR = "моя любовь Dina kataeva"
    const val APP_VERSION = "26.06.27"

    // Вставьте свой api_id и api_hash с my.telegram.org один раз перед сборкой,
    // либо добавьте их в GitHub Repository Secrets: TELEGRAM_API_ID и TELEGRAM_API_HASH.
    const val DEFAULT_API_ID: Int = 0
    const val DEFAULT_API_HASH: String = ""

    fun resolveApiId(prefs: AppPreferencesState): Int {
        if (BuildConfig.TELEGRAM_API_ID != 0) return BuildConfig.TELEGRAM_API_ID
        if (DEFAULT_API_ID != 0) return DEFAULT_API_ID
        return prefs.devOverrideApiId
    }

    fun resolveApiHash(prefs: AppPreferencesState): String {
        if (BuildConfig.TELEGRAM_API_HASH.isNotBlank()) return BuildConfig.TELEGRAM_API_HASH
        if (DEFAULT_API_HASH.isNotBlank()) return DEFAULT_API_HASH
        return prefs.devOverrideApiHash
    }
}

enum class WallpaperSlot(val key: String, val label: String) {
    HUB("wallpaper_hub", "Главный экран (hub_telegram)"),
    CHATS("wallpaper_chats", "Список чатов (выбор чата)"),
    CHAT_ROOM("wallpaper_chat_room", "Экран переписки (внутри чата)")
}

data class AppPreferencesState(
    val hubWallpaperPath: String? = null,
    val chatsWallpaperPath: String? = null,
    val chatRoomWallpaperPath: String? = null,
    val glassOpacity: Float = 0.44f,
    val wallpaperDim: Float = 0.48f,
    val bubbleOpacity: Float = 0.72f,
    val blurEnabled: Boolean = true,
    val bloodGlowIntensity: Float = 0.80f,
    val belovedChatId: Long = 0L,
    val belovedChatTitle: String = "",
    val devOverrideApiId: Int = 0,
    val devOverrideApiHash: String = ""
)

class AppPreferences(private val context: Context) {
    private val prefs = context.getSharedPreferences("hub_telegram_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitial())
    val state: StateFlow<AppPreferencesState> = _state.asStateFlow()

    private fun loadInitial(): AppPreferencesState = AppPreferencesState(
        hubWallpaperPath = prefs.getString(WallpaperSlot.HUB.key, null),
        chatsWallpaperPath = prefs.getString(WallpaperSlot.CHATS.key, null),
        chatRoomWallpaperPath = prefs.getString(WallpaperSlot.CHAT_ROOM.key, null),
        glassOpacity = prefs.getFloat("glass_opacity", 0.44f),
        wallpaperDim = prefs.getFloat("wallpaper_dim", 0.48f),
        bubbleOpacity = prefs.getFloat("bubble_opacity", 0.72f),
        blurEnabled = prefs.getBoolean("blur_enabled", true),
        bloodGlowIntensity = prefs.getFloat("blood_glow", 0.80f),
        belovedChatId = prefs.getLong("beloved_chat_id", 0L),
        belovedChatTitle = prefs.getString("beloved_chat_title", "") ?: "",
        devOverrideApiId = prefs.getInt("dev_api_id", 0),
        devOverrideApiHash = prefs.getString("dev_api_hash", "") ?: ""
    )

    fun saveWallpaperFromUri(slot: WallpaperSlot, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
            val dest = File(dir, "${slot.key}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            val path = "${dest.absolutePath}?t=${System.currentTimeMillis()}"
            prefs.edit().putString(slot.key, path).apply()
            _state.update { current ->
                when (slot) {
                    WallpaperSlot.HUB -> current.copy(hubWallpaperPath = path)
                    WallpaperSlot.CHATS -> current.copy(chatsWallpaperPath = path)
                    WallpaperSlot.CHAT_ROOM -> current.copy(chatRoomWallpaperPath = path)
                }
            }
            path
        } catch (_: Exception) {
            null
        }
    }

    fun clearWallpaper(slot: WallpaperSlot) {
        prefs.edit().remove(slot.key).apply()
        val file = File(File(context.filesDir, "wallpapers"), "${slot.key}.jpg")
        if (file.exists()) file.delete()
        _state.update { current ->
            when (slot) {
                WallpaperSlot.HUB -> current.copy(hubWallpaperPath = null)
                WallpaperSlot.CHATS -> current.copy(chatsWallpaperPath = null)
                WallpaperSlot.CHAT_ROOM -> current.copy(chatRoomWallpaperPath = null)
            }
        }
    }

    fun setGlassOpacity(value: Float) {
        val clamped = value.coerceIn(0.15f, 0.95f)
        prefs.edit().putFloat("glass_opacity", clamped).apply()
        _state.update { it.copy(glassOpacity = clamped) }
    }

    fun setWallpaperDim(value: Float) {
        val clamped = value.coerceIn(0.05f, 0.92f)
        prefs.edit().putFloat("wallpaper_dim", clamped).apply()
        _state.update { it.copy(wallpaperDim = clamped) }
    }

    fun setBubbleOpacity(value: Float) {
        val clamped = value.coerceIn(0.25f, 0.95f)
        prefs.edit().putFloat("bubble_opacity", clamped).apply()
        _state.update { it.copy(bubbleOpacity = clamped) }
    }

    fun setBlurEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("blur_enabled", enabled).apply()
        _state.update { it.copy(blurEnabled = enabled) }
    }

    fun setBloodGlowIntensity(value: Float) {
        val clamped = value.coerceIn(0.1f, 1.0f)
        prefs.edit().putFloat("blood_glow", clamped).apply()
        _state.update { it.copy(bloodGlowIntensity = clamped) }
    }

    fun setBelovedChat(chatId: Long, title: String) {
        prefs.edit()
            .putLong("beloved_chat_id", chatId)
            .putString("beloved_chat_title", title)
            .apply()
        _state.update { it.copy(belovedChatId = chatId, belovedChatTitle = title) }
    }

    fun setDevApiOverride(apiId: Int, apiHash: String) {
        prefs.edit()
            .putInt("dev_api_id", apiId)
            .putString("dev_api_hash", apiHash.trim())
            .apply()
        _state.update { it.copy(devOverrideApiId = apiId, devOverrideApiHash = apiHash.trim()) }
    }
}
