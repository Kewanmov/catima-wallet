package protect.card_locker.compose.theme

import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import protect.card_locker.R
import protect.card_locker.preferences.Settings

private fun variableFont(res: Int, weight: Int) = Font(
    res,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

private fun variableFamily(res: Int) = FontFamily(variableFont(res, 400), variableFont(res, 500), variableFont(res, 600), variableFont(res, 700))

val Onest = variableFamily(R.font.onest_variable)
private val Inter = variableFamily(R.font.inter_variable)
private val Jakarta = variableFamily(R.font.jakarta_variable)

private fun catimaTypography(family: FontFamily) = Typography().let {
    fun TextStyle.withOnest() = copy(fontFamily = family)
    Typography(
        displayLarge = it.displayLarge.withOnest(),
        displayMedium = it.displayMedium.withOnest(),
        displaySmall = it.displaySmall.withOnest(),
        headlineLarge = it.headlineLarge.withOnest().copy(fontWeight = FontWeight.Bold),
        headlineMedium = it.headlineMedium.withOnest().copy(fontWeight = FontWeight.Bold),
        headlineSmall = it.headlineSmall.withOnest().copy(fontWeight = FontWeight.SemiBold),
        titleLarge = it.titleLarge.withOnest().copy(fontWeight = FontWeight.SemiBold),
        titleMedium = it.titleMedium.withOnest(),
        titleSmall = it.titleSmall.withOnest(),
        bodyLarge = it.bodyLarge.withOnest(),
        bodyMedium = it.bodyMedium.withOnest(),
        bodySmall = it.bodySmall.withOnest(),
        labelLarge = it.labelLarge.withOnest(),
        labelMedium = it.labelMedium.withOnest(),
        labelSmall = it.labelSmall.withOnest()
    )
}

private val CatimaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
private fun appLightScheme(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.md_theme_light_primary),
    onPrimary = colorResource(R.color.md_theme_light_onPrimary),
    primaryContainer = colorResource(R.color.md_theme_light_primaryContainer),
    onPrimaryContainer = colorResource(R.color.md_theme_light_onPrimaryContainer),
    secondary = colorResource(R.color.md_theme_light_secondary),
    onSecondary = colorResource(R.color.md_theme_light_onSecondary),
    secondaryContainer = colorResource(R.color.md_theme_light_secondaryContainer),
    onSecondaryContainer = colorResource(R.color.md_theme_light_onSecondaryContainer),
    tertiary = colorResource(R.color.md_theme_light_tertiary),
    onTertiary = colorResource(R.color.md_theme_light_onTertiary),
    tertiaryContainer = colorResource(R.color.md_theme_light_tertiaryContainer),
    onTertiaryContainer = colorResource(R.color.md_theme_light_onTertiaryContainer),
    error = colorResource(R.color.md_theme_light_error),
    onError = colorResource(R.color.md_theme_light_onError),
    errorContainer = colorResource(R.color.md_theme_light_errorContainer),
    onErrorContainer = colorResource(R.color.md_theme_light_onErrorContainer),
    background = colorResource(R.color.md_theme_light_background),
    onBackground = colorResource(R.color.md_theme_light_onBackground),
    surface = colorResource(R.color.md_theme_light_surface),
    onSurface = colorResource(R.color.md_theme_light_onSurface),
    surfaceVariant = colorResource(R.color.md_theme_light_surfaceVariant),
    onSurfaceVariant = colorResource(R.color.md_theme_light_onSurfaceVariant),
    outline = colorResource(R.color.md_theme_light_outline),
    inverseSurface = colorResource(R.color.md_theme_light_inverseSurface),
    inverseOnSurface = colorResource(R.color.md_theme_light_inverseOnSurface),
    inversePrimary = colorResource(R.color.md_theme_light_primaryInverse)
)

@Composable
private fun appDarkScheme(): ColorScheme = darkColorScheme(
    primary = colorResource(R.color.md_theme_dark_primary),
    onPrimary = colorResource(R.color.md_theme_dark_onPrimary),
    primaryContainer = colorResource(R.color.md_theme_dark_primaryContainer),
    onPrimaryContainer = colorResource(R.color.md_theme_dark_onPrimaryContainer),
    secondary = colorResource(R.color.md_theme_dark_secondary),
    onSecondary = colorResource(R.color.md_theme_dark_onSecondary),
    secondaryContainer = colorResource(R.color.md_theme_dark_secondaryContainer),
    onSecondaryContainer = colorResource(R.color.md_theme_dark_onSecondaryContainer),
    tertiary = colorResource(R.color.md_theme_dark_tertiary),
    onTertiary = colorResource(R.color.md_theme_dark_onTertiary),
    tertiaryContainer = colorResource(R.color.md_theme_dark_tertiaryContainer),
    onTertiaryContainer = colorResource(R.color.md_theme_dark_onTertiaryContainer),
    error = colorResource(R.color.md_theme_dark_error),
    onError = colorResource(R.color.md_theme_dark_onError),
    errorContainer = colorResource(R.color.md_theme_dark_errorContainer),
    onErrorContainer = colorResource(R.color.md_theme_dark_onErrorContainer),
    background = colorResource(R.color.md_theme_dark_background),
    onBackground = colorResource(R.color.md_theme_dark_onBackground),
    surface = colorResource(R.color.md_theme_dark_surface),
    onSurface = colorResource(R.color.md_theme_dark_onSurface),
    surfaceVariant = colorResource(R.color.md_theme_dark_surfaceVariant),
    onSurfaceVariant = colorResource(R.color.md_theme_dark_onSurfaceVariant),
    outline = colorResource(R.color.md_theme_dark_outline),
    inverseSurface = colorResource(R.color.md_theme_dark_inverseSurface),
    inverseOnSurface = colorResource(R.color.md_theme_dark_inverseOnSurface),
    inversePrimary = colorResource(R.color.md_theme_dark_primaryInverse)
)

@Composable
fun CatimaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val settings = Settings(context)

    val useDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.dynamicColors

    val background = protect.card_locker.AppBackgrounds.find(settings.appBackground)

    val custom = settings.appBackground == protect.card_locker.AppBackgrounds.CUSTOM
    val customColor = settings.appBackgroundCustomColor

    val lightTheme = if (useDynamicColor) dynamicLightColorScheme(context).let { it.copy(surface = it.surfaceContainerHigh) } else appLightScheme().copy(
        background = Color(if (custom) protect.card_locker.AppBackgrounds.customBackground(customColor) else background.lightBg),
        surface = Color(background.lightSurface)
    )

    var darkTheme = if (useDynamicColor) dynamicDarkColorScheme(context).let { it.copy(surface = it.surfaceContainerHigh) } else appDarkScheme().copy(
        background = Color(if (custom) protect.card_locker.AppBackgrounds.customBackground(customColor) else background.darkBg),
        surface = Color(background.darkSurface)
    )

    if (settings.oledDark) {
        darkTheme = darkTheme.copy(background = Color.Black, surface = Color(0xFF141417))
    }

    val colorScheme = when (settings.theme) {
        AppCompatDelegate.MODE_NIGHT_NO -> lightTheme
        AppCompatDelegate.MODE_NIGHT_YES -> darkTheme
        else -> if (isSystemInDarkTheme()) darkTheme else lightTheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = catimaTypography(
            when (settings.fontFamily) {
                "inter" -> Inter
                "jakarta" -> Jakarta
                else -> Onest
            }
        ),
        shapes = CatimaShapes,
        content = content
    )
}
