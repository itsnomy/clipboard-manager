package com.pocketdev.clipboard_manager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pocketdev.clipboard_manager.model.AppTheme
import com.pocketdev.clipboard_manager.model.ThemeMode

private fun lightScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color
) = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    background = Color(0xFFF9F9FC),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFEEF0F6),
    onSurfaceVariant = Color(0xFF44474F),
    outline = Color(0xFF74777F)
)

private fun darkScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    amoled: Boolean = false
) = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color(0xFF111318),
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    background = if (amoled) Color(0xFF000000) else Color(0xFF111318),
    onBackground = Color(0xFFE3E2E6),
    surface = if (amoled) Color(0xFF0B0C0E) else Color(0xFF191C22),
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = if (amoled) Color(0xFF17191E) else Color(0xFF252830),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099)
)

fun colorSchemeFor(theme: AppTheme, dark: Boolean): ColorScheme {
    return when (theme) {
        AppTheme.INDIGO -> if (dark) {
            darkScheme(
                primary = Color(0xFFBAC3FF),
                onPrimary = Color(0xFF1D296B),
                primaryContainer = Color(0xFF344083),
                onPrimaryContainer = Color(0xFFDEE1FF),
                secondary = Color(0xFFC3C5DD),
                secondaryContainer = Color(0xFF434659),
                onSecondaryContainer = Color(0xFFDFE1F9),
                tertiary = Color(0xFFE6BAD7)
            )
        } else {
            lightScheme(
                primary = Color(0xFF4B589D),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDEE1FF),
                onPrimaryContainer = Color(0xFF021157),
                secondary = Color(0xFF5B5D72),
                secondaryContainer = Color(0xFFDFE1F9),
                onSecondaryContainer = Color(0xFF171B2C),
                tertiary = Color(0xFF77536D)
            )
        }

        AppTheme.EMERALD -> if (dark) {
            darkScheme(
                primary = Color(0xFF6DDBAC),
                onPrimary = Color(0xFF003824),
                primaryContainer = Color(0xFF005236),
                onPrimaryContainer = Color(0xFF8AF8C7),
                secondary = Color(0xFFB4CCB9),
                secondaryContainer = Color(0xFF364B3D),
                onSecondaryContainer = Color(0xFFD0E8D5),
                tertiary = Color(0xFFA5CCDF)
            )
        } else {
            lightScheme(
                primary = Color(0xFF006C48),
                onPrimary = Color.White,
                primaryContainer = Color(0xFF8AF8C7),
                onPrimaryContainer = Color(0xFF002113),
                secondary = Color(0xFF4D6354),
                secondaryContainer = Color(0xFFD0E8D5),
                onSecondaryContainer = Color(0xFF0B1F14),
                tertiary = Color(0xFF3D6373)
            )
        }

        AppTheme.OCEAN -> if (dark) {
            darkScheme(
                primary = Color(0xFF8ACEFF),
                onPrimary = Color(0xFF00344E),
                primaryContainer = Color(0xFF004B6F),
                onPrimaryContainer = Color(0xFFC9E6FF),
                secondary = Color(0xFFB7C9D8),
                secondaryContainer = Color(0xFF384956),
                onSecondaryContainer = Color(0xFFD3E5F5),
                tertiary = Color(0xFFD0BFE8)
            )
        } else {
            lightScheme(
                primary = Color(0xFF006492),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFC9E6FF),
                onPrimaryContainer = Color(0xFF001E2F),
                secondary = Color(0xFF50606E),
                secondaryContainer = Color(0xFFD3E5F5),
                onSecondaryContainer = Color(0xFF0C1D29),
                tertiary = Color(0xFF65587B)
            )
        }

        AppTheme.SUNSET -> if (dark) {
            darkScheme(
                primary = Color(0xFFFFB68B),
                onPrimary = Color(0xFF522300),
                primaryContainer = Color(0xFF743503),
                onPrimaryContainer = Color(0xFFFFDBC7),
                secondary = Color(0xFFE5BFA9),
                secondaryContainer = Color(0xFF5B4131),
                onSecondaryContainer = Color(0xFFFFDBC7),
                tertiary = Color(0xFFCACA93)
            )
        } else {
            lightScheme(
                primary = Color(0xFF96490C),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFDBC7),
                onPrimaryContainer = Color(0xFF321300),
                secondary = Color(0xFF755847),
                secondaryContainer = Color(0xFFFFDBC7),
                onSecondaryContainer = Color(0xFF2B170A),
                tertiary = Color(0xFF606135)
            )
        }

        AppTheme.CRIMSON -> if (dark) {
            darkScheme(
                primary = Color(0xFFFFB2BC),
                onPrimary = Color(0xFF5F1126),
                primaryContainer = Color(0xFF7E293C),
                onPrimaryContainer = Color(0xFFFFD9DD),
                secondary = Color(0xFFE5BDC1),
                secondaryContainer = Color(0xFF5C3F43),
                onSecondaryContainer = Color(0xFFFFD9DD),
                tertiary = Color(0xFFEBBF90)
            )
        } else {
            lightScheme(
                primary = Color(0xFF9C4053),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFD9DD),
                onPrimaryContainer = Color(0xFF400013),
                secondary = Color(0xFF75565B),
                secondaryContainer = Color(0xFFFFD9DD),
                onSecondaryContainer = Color(0xFF2C1519),
                tertiary = Color(0xFF795831)
            )
        }

        AppTheme.MIDNIGHT -> if (dark) {
            darkScheme(
                primary = Color(0xFF90CAF9),
                onPrimary = Color(0xFF002D47),
                primaryContainer = Color(0xFF14354E),
                onPrimaryContainer = Color(0xFFCBE6FF),
                secondary = Color(0xFFB0BEC5),
                secondaryContainer = Color(0xFF222831),
                onSecondaryContainer = Color(0xFFE0E6EB),
                tertiary = Color(0xFFCE93D8),
                amoled = true
            )
        } else {
            lightScheme(
                primary = Color(0xFF263238),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCFD8DC),
                onPrimaryContainer = Color(0xFF102027),
                secondary = Color(0xFF546E7A),
                secondaryContainer = Color(0xFFECEFF1),
                onSecondaryContainer = Color(0xFF1C313A),
                tertiary = Color(0xFF5E35B1)
            )
        }
    }
}

fun buildAppTypography(fontFamily: FontFamily): Typography {
    return Typography(
        displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
        headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
    )
}

@Composable
fun ClipboardManagerTheme(
    appTheme: AppTheme,
    themeMode: ThemeMode,
    fontFamily: FontFamily,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val effectiveDark = if (appTheme == AppTheme.MIDNIGHT && themeMode == ThemeMode.SYSTEM) true else isDark
    val colors = colorSchemeFor(appTheme, effectiveDark)
    val typography = buildAppTypography(fontFamily)

    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content
    )
}
