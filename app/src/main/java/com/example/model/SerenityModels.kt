package com.example.model

enum class AppLang(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLang = if (code == "en") EN else AR
    }
}

enum class AppTab {
    HOME,
    COLOR,
    MEDITATE,
    SOUND,
    PROFILE
}

enum class ColoringMode {
    STAY_IN_LINES,
    TAP_TO_FILL,
    FREEHAND
}

enum class BrushType {
    PENCIL,
    WATERCOLOR,
    OIL,
    MARKER,
    ERASER
}

data class BilingualText(
    val ar: String,
    val en: String
) {
    fun resolve(lang: AppLang): String = if (lang == AppLang.AR) ar else en
}

data class ColorPalette(
    val id: String,
    val name: BilingualText,
    val colors: List<Long>
)

data class QuoteItem(
    val id: String,
    val text: BilingualText,
    val author: BilingualText
)

data class SoundMixLevels(
    val rain: Float = 0f,
    val birds: Float = 0f,
    val ocean: Float = 0f,
    val chimes: Float = 0f,
    val drone: Float = 0f
) {
    fun get(key: String): Float = when (key) {
        "rain" -> rain
        "birds" -> birds
        "ocean" -> ocean
        "chimes" -> chimes
        "drone" -> drone
        else -> 0f
    }

    fun withKey(key: String, value: Float): SoundMixLevels {
        val clamped = value.coerceIn(0f, 1f)
        return when (key) {
            "rain" -> copy(rain = clamped)
            "birds" -> copy(birds = clamped)
            "ocean" -> copy(ocean = clamped)
            "chimes" -> copy(chimes = clamped)
            "drone" -> copy(drone = clamped)
            else -> this
        }
    }
}

data class SoundTrack(
    val id: String,
    val title: BilingualText,
    val durationLabel: String,
    val durationSec: Int,
    val mix: SoundMixLevels
)

data class MixerChannel(
    val key: String,
    val label: BilingualText
)

enum class BreathPhase {
    READY,
    INHALE,
    HOLD,
    EXHALE
}

data class BreathStep(
    val phase: BreathPhase,
    val seconds: Int
)

data class BreathPattern(
    val id: String,
    val name: BilingualText,
    val steps: List<BreathStep>
)

data class ArtworkItem(
    val id: String,
    val title: BilingualText,
    val customFilePath: String? = null
)

data class SavedArtworkItem(
    val id: String,
    val artworkId: String,
    val title: String,
    val previewPath: String,
    val paintLayerPath: String,
    val savedAtMillis: Long
)
