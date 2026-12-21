package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.ThemePalette

data class PalettePreview(
    val palette: ThemePalette,
    val label: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchTint: Color
)

val HydroPalettes = listOf(
    PalettePreview(
        palette = ThemePalette.OCEAN,
        label = "Aqua Ocean",
        swatchPrimary = Color(0xFF0077B6),
        swatchSecondary = Color(0xFF00B4D8),
        swatchTint = Color(0xFFD6EEF8)
    ),
    PalettePreview(
        palette = ThemePalette.MINT,
        label = "Forest Mint",
        swatchPrimary = Color(0xFF0D7C66),
        swatchSecondary = Color(0xFF28B59B),
        swatchTint = Color(0xFFD5F2EB)
    ),
    PalettePreview(
        palette = ThemePalette.AMBER,
        label = "Solar Amber",
        swatchPrimary = Color(0xFFB45309),
        swatchSecondary = Color(0xFFF59E0B),
        swatchTint = Color(0xFFFEF0D6)
    ),
    PalettePreview(
        palette = ThemePalette.CORAL,
        label = "Coral Pulse",
        swatchPrimary = Color(0xFFC2414B),
        swatchSecondary = Color(0xFFFF6B6B),
        swatchTint = Color(0xFFFCE0E2)
    ),
    PalettePreview(
        palette = ThemePalette.COBALT,
        label = "Cobalt Peak",
        swatchPrimary = Color(0xFF1D4ED8),
        swatchSecondary = Color(0xFF38BDF8),
        swatchTint = Color(0xFFDBEAFE)
    )
)

fun paletteColorScheme(palette: ThemePalette, darkTheme: Boolean): ColorScheme {
    return when (palette) {
        ThemePalette.OCEAN -> if (darkTheme) OceanDark else OceanLight
        ThemePalette.MINT -> if (darkTheme) MintDark else MintLight
        ThemePalette.AMBER -> if (darkTheme) AmberDark else AmberLight
        ThemePalette.CORAL -> if (darkTheme) CoralDark else CoralLight
        ThemePalette.COBALT -> if (darkTheme) CobaltDark else CobaltLight
    }
}

private val OceanLight = lightColorScheme(
    primary = Color(0xFF0077B6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0ECFA),
    onPrimaryContainer = Color(0xFF002B45),
    secondary = Color(0xFF0096C7),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9F3FB),
    onSecondaryContainer = Color(0xFF003647),
    tertiary = Color(0xFF0D9488),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF4F9FC),
    onBackground = Color(0xFF0C1D29),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0C1D29),
    surfaceVariant = Color(0xFFE5F0F6),
    onSurfaceVariant = Color(0xFF425B6B),
    outline = Color(0xFF8AA4B5),
    outlineVariant = Color(0xFFD0E1EB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF5FC6F5),
    onPrimary = Color(0xFF00314A),
    primaryContainer = Color(0xFF004B72),
    onPrimaryContainer = Color(0xFFCDEEFF),
    secondary = Color(0xFF48CAE4),
    onSecondary = Color(0xFF003644),
    secondaryContainer = Color(0xFF0B4F62),
    onSecondaryContainer = Color(0xFFCAF3FC),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF0F4C45),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF08131A),
    onBackground = Color(0xFFE3F0F7),
    surface = Color(0xFF0E1D27),
    onSurface = Color(0xFFE3F0F7),
    surfaceVariant = Color(0xFF172C3A),
    onSurfaceVariant = Color(0xFF9EB9C9),
    outline = Color(0xFF527082),
    outlineVariant = Color(0xFF203847),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val MintLight = lightColorScheme(
    primary = Color(0xFF0D7C66),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC9F2E7),
    onPrimaryContainer = Color(0xFF032D24),
    secondary = Color(0xFF1E9B8A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4F5EF),
    onSecondaryContainer = Color(0xFF063A33),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5EEFB),
    onTertiaryContainer = Color(0xFF042D45),
    background = Color(0xFFF3FAF7),
    onBackground = Color(0xFF0B221D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B221D),
    surfaceVariant = Color(0xFFE2F1EC),
    onSurfaceVariant = Color(0xFF3F5F56),
    outline = Color(0xFF83A49A),
    outlineVariant = Color(0xFFCBE0D9),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val MintDark = darkColorScheme(
    primary = Color(0xFF6CE5CB),
    onPrimary = Color(0xFF00382C),
    primaryContainer = Color(0xFF005141),
    onPrimaryContainer = Color(0xFFC6F5E8),
    secondary = Color(0xFF5AD6C4),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF0B5047),
    onSecondaryContainer = Color(0xFFCFF7F1),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF00344E),
    tertiaryContainer = Color(0xFF064C70),
    onTertiaryContainer = Color(0xFFD3EFFF),
    background = Color(0xFF071512),
    onBackground = Color(0xFFE0F2ED),
    surface = Color(0xFF0D201B),
    onSurface = Color(0xFFE0F2ED),
    surfaceVariant = Color(0xFF16312A),
    onSurfaceVariant = Color(0xFF9AC0B5),
    outline = Color(0xFF4D7469),
    outlineVariant = Color(0xFF1F3E36),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val AmberLight = lightColorScheme(
    primary = Color(0xFFB45309),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDE7C2),
    onPrimaryContainer = Color(0xFF3A1A00),
    secondary = Color(0xFFD97706),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8EEFC),
    onTertiaryContainer = Color(0xFF002D47),
    background = Color(0xFFFCF8F2),
    onBackground = Color(0xFF261A0D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF261A0D),
    surfaceVariant = Color(0xFFF4ECDF),
    onSurfaceVariant = Color(0xFF63503C),
    outline = Color(0xFFA9937B),
    outlineVariant = Color(0xFFE4D6C3),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val AmberDark = darkColorScheme(
    primary = Color(0xFFFBBF24),
    onPrimary = Color(0xFF451F00),
    primaryContainer = Color(0xFF6B3100),
    onPrimaryContainer = Color(0xFFFFE6B8),
    secondary = Color(0xFFFCD34D),
    onSecondary = Color(0xFF422006),
    secondaryContainer = Color(0xFF5D3408),
    onSecondaryContainer = Color(0xFFFEF0C7),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF00344E),
    tertiaryContainer = Color(0xFF064C70),
    onTertiaryContainer = Color(0xFFD3EFFF),
    background = Color(0xFF161009),
    onBackground = Color(0xFFF5EBDF),
    surface = Color(0xFF21180E),
    onSurface = Color(0xFFF5EBDF),
    surfaceVariant = Color(0xFF302416),
    onSurfaceVariant = Color(0xFFC5B19A),
    outline = Color(0xFF7A6650),
    outlineVariant = Color(0xFF3E2F1E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val CoralLight = lightColorScheme(
    primary = Color(0xFFC2414B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDDCE0),
    onPrimaryContainer = Color(0xFF42060E),
    secondary = Color(0xFFE05A66),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = Color(0xFF4C0519),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8EEFC),
    onTertiaryContainer = Color(0xFF002D47),
    background = Color(0xFFFCF6F6),
    onBackground = Color(0xFF261214),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF261214),
    surfaceVariant = Color(0xFFF5E6E7),
    onSurfaceVariant = Color(0xFF65474A),
    outline = Color(0xFFA8898C),
    outlineVariant = Color(0xFFE5CFD1),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val CoralDark = darkColorScheme(
    primary = Color(0xFFFF8F98),
    onPrimary = Color(0xFF560A15),
    primaryContainer = Color(0xFF7E1D28),
    onPrimaryContainer = Color(0xFFFFDADE),
    secondary = Color(0xFFFDA4AF),
    onSecondary = Color(0xFF4C0519),
    secondaryContainer = Color(0xFF701A2C),
    onSecondaryContainer = Color(0xFFFFE4E6),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF00344E),
    tertiaryContainer = Color(0xFF064C70),
    onTertiaryContainer = Color(0xFFD3EFFF),
    background = Color(0xFF170B0D),
    onBackground = Color(0xFFF6E4E6),
    surface = Color(0xFF221215),
    onSurface = Color(0xFFF6E4E6),
    surfaceVariant = Color(0xFF331C20),
    onSurfaceVariant = Color(0xFFC9A4A8),
    outline = Color(0xFF7E595E),
    outlineVariant = Color(0xFF44262A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val CobaltLight = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E5FF),
    onPrimaryContainer = Color(0xFF001A5C),
    secondary = Color(0xFF0EA5E9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9F2FF),
    onSecondaryContainer = Color(0xFF00314A),
    tertiary = Color(0xFF0D9488),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF4F6FC),
    onBackground = Color(0xFF0E162B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E162B),
    surfaceVariant = Color(0xFFE5EAF6),
    onSurfaceVariant = Color(0xFF424F6E),
    outline = Color(0xFF8896B6),
    outlineVariant = Color(0xFFCFD8EC),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFF8EB4FF),
    onPrimary = Color(0xFF00277D),
    primaryContainer = Color(0xFF123BA6),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF00344E),
    secondaryContainer = Color(0xFF064C70),
    onSecondaryContainer = Color(0xFFD3EFFF),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF0F4C45),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF090E1C),
    onBackground = Color(0xFFE3E8F7),
    surface = Color(0xFF10182C),
    onSurface = Color(0xFFE3E8F7),
    surfaceVariant = Color(0xFF1B2742),
    onSurfaceVariant = Color(0xFFA0AEC9),
    outline = Color(0xFF53658A),
    outlineVariant = Color(0xFF233252),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)
