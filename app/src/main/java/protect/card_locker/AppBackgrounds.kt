package protect.card_locker

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import protect.card_locker.preferences.Settings

object AppBackgrounds {
    data class Background(val key: String, val lightBg: Int, val lightSurface: Int, val darkBg: Int, val darkSurface: Int)

    private fun bg(key: String, lb: String, ls: String, db: String, ds: String) =
        Background(key, Color.parseColor(lb), Color.parseColor(ls), Color.parseColor(db), Color.parseColor(ds))

    const val DEFAULT = "steel"
    const val CUSTOM = "custom"
    const val PHOTO = "photo"

    @JvmStatic
    fun customBackground(color: Int): Int = color or 0xFF000000.toInt()

    val all: List<Background> = listOf(
        bg("steel", "#E9EBEE", "#F7F8FA", "#0D0D0F", "#17171B"),
        bg("sand", "#EFE9DF", "#FAF7F2", "#16130F", "#221E18"),
        bg("mint", "#E3EFEA", "#F5FAF8", "#0D1513", "#16211E"),
        bg("lavender", "#ECE9F5", "#F8F7FC", "#110F18", "#1C1925"),
        bg("sky", "#E4ECF6", "#F5F8FC", "#0C111A", "#151C28"),
        bg("rose", "#F4E6E8", "#FCF6F7", "#170E10", "#23171A"),
        bg("peach", "#F6E7DC", "#FDF7F2", "#18110D", "#241A15"),
        bg("lemon", "#F3F0D6", "#FCFBF1", "#15140C", "#201E14"),
        bg("sage", "#E4E8DC", "#F6F8F2", "#111410", "#1B1F19"),
        bg("ocean", "#DCEDEE", "#F2F9F9", "#0A1416", "#131F22"),
        bg("lilac", "#F0E4F2", "#FBF6FC", "#150E17", "#211823"),
        bg("graphite", "#C9CDD3", "#E6E8EB", "#1C1E22", "#26292E")
    )

    @JvmStatic
    fun find(key: String?): Background = all.firstOrNull { it.key == key } ?: all.first()

    @JvmStatic
    fun styleFor(key: String?): Int = if (key == PHOTO) R.style.AppBackground_Photo else when (find(key).key) {
        "sand" -> R.style.AppBackground_Sand
        "mint" -> R.style.AppBackground_Mint
        "lavender" -> R.style.AppBackground_Lavender
        "sky" -> R.style.AppBackground_Sky
        "rose" -> R.style.AppBackground_Rose
        "peach" -> R.style.AppBackground_Peach
        "lemon" -> R.style.AppBackground_Lemon
        "sage" -> R.style.AppBackground_Sage
        "ocean" -> R.style.AppBackground_Ocean
        "lilac" -> R.style.AppBackground_Lilac
        "graphite" -> R.style.AppBackground_Graphite
        else -> 0
    }

    @JvmStatic
    fun splashThemeFor(settings: Settings, dark: Boolean): Int = when {
        dark && settings.oledDark -> R.style.Theme_App_Starting_Oled
        settings.dynamicColors -> R.style.Theme_App_Starting_Dynamic
        else -> when (settings.appBackground) {
            "sand" -> R.style.Theme_App_Starting_Sand
            "mint" -> R.style.Theme_App_Starting_Mint
            "lavender" -> R.style.Theme_App_Starting_Lavender
            "sky" -> R.style.Theme_App_Starting_Sky
            "rose" -> R.style.Theme_App_Starting_Rose
            "peach" -> R.style.Theme_App_Starting_Peach
            "lemon" -> R.style.Theme_App_Starting_Lemon
            "sage" -> R.style.Theme_App_Starting_Sage
            "ocean" -> R.style.Theme_App_Starting_Ocean
            "lilac" -> R.style.Theme_App_Starting_Lilac
            "graphite" -> R.style.Theme_App_Starting_Graphite
            else -> R.style.Theme_App_Starting
        }
    }

    @JvmStatic
    fun accentStyleFor(accent: String): Int = when (accent.uppercase()) {
        "#2B59FF" -> R.style.Accent_Blue
        "#E2412F" -> R.style.Accent_Red
        "#0E8F5A" -> R.style.Accent_Green
        "#6B2BD9" -> R.style.Accent_Purple
        "#E58A00" -> R.style.Accent_Orange
        else -> 0
    }

    @JvmStatic
    fun withFontScale(base: Context): Context {
        val scale = Settings(base).fontScale
        if (scale == 1f) return base
        val configuration = Configuration(base.resources.configuration)
        configuration.fontScale *= scale
        return base.createConfigurationContext(configuration)
    }
}
