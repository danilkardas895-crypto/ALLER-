package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AlarmTheme(val displayName: String) {
    LAVENDER("Lavender Mist"),
    SAGE("Soft Sage"),
    ROSE("Rose Quartz"),
    OCEAN("Ocean Breeze"),
    PEACH("Creamy Peach"),
    MINT("Classic Mint");

    val lightScheme: ColorScheme
        get() = when (this) {
            LAVENDER -> lightColorScheme(
                primary = Color(0xFF6750A4),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEADDFF),
                onPrimaryContainer = Color(0xFF21005D),
                secondary = Color(0xFF625B71),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE8DEF8),
                onSecondaryContainer = Color(0xFF1D192B),
                tertiary = Color(0xFF7D5260),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFBF8FD),
                onBackground = Color(0xFF1C1B1F),
                surface = Color(0xFFF5F2F9),
                onSurface = Color(0xFF1C1B1F),
                surfaceVariant = Color(0xFFE7E0EC),
                onSurfaceVariant = Color(0xFF49454F),
                outline = Color(0xFF79747E)
            )
            SAGE -> lightColorScheme(
                primary = Color(0xFF48684D),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFC9F0CE),
                onPrimaryContainer = Color(0xFF04210C),
                secondary = Color(0xFF536353),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFD6E8D6),
                onSecondaryContainer = Color(0xFF111E13),
                tertiary = Color(0xFF386567),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF7F9F7),
                onBackground = Color(0xFF191C19),
                surface = Color(0xFFEEF2EE),
                onSurface = Color(0xFF191C19),
                surfaceVariant = Color(0xFFDFE4DE),
                onSurfaceVariant = Color(0xFF424942),
                outline = Color(0xFF737972)
            )
            ROSE -> lightColorScheme(
                primary = Color(0xFF8F4C5A),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFD9DF),
                onPrimaryContainer = Color(0xFF3B0718),
                secondary = Color(0xFF74545A),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFD9DF),
                onSecondaryContainer = Color(0xFF2B1218),
                tertiary = Color(0xFF7E5238),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFFF8F8),
                onBackground = Color(0xFF201A1B),
                surface = Color(0xFFF7ECEE),
                onSurface = Color(0xFF201A1B),
                surfaceVariant = Color(0xFFF2DDE0),
                onSurfaceVariant = Color(0xFF514345),
                outline = Color(0xFF837375)
            )
            OCEAN -> lightColorScheme(
                primary = Color(0xFF2D6475),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFB1ECFF),
                onPrimaryContainer = Color(0xFF001F28),
                secondary = Color(0xFF4D6168),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFD0E6EE),
                onSecondaryContainer = Color(0xFF0A1E24),
                tertiary = Color(0xFF585B7E),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF4F9FB),
                onBackground = Color(0xFF191C1D),
                surface = Color(0xFFE9F2F5),
                onSurface = Color(0xFF191C1D),
                surfaceVariant = Color(0xFFDBE4E7),
                onSurfaceVariant = Color(0xFF40484A),
                outline = Color(0xFF70787C)
            )
            PEACH -> lightColorScheme(
                primary = Color(0xFF8D4F2E),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFDCCF),
                onPrimaryContainer = Color(0xFF351000),
                secondary = Color(0xFF72594D),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFEDFCE),
                onSecondaryContainer = Color(0xFF29170E),
                tertiary = Color(0xFF616135),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFFF9F6),
                onBackground = Color(0xFF211A17),
                surface = Color(0xFFF9EDE7),
                onSurface = Color(0xFF211A17),
                surfaceVariant = Color(0xFFF4DFD4),
                onSurfaceVariant = Color(0xFF52443C),
                outline = Color(0xFF84746B)
            )
            MINT -> lightColorScheme(
                primary = Color(0xFF226A59),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFA7F2DD),
                onPrimaryContainer = Color(0xFF002018),
                secondary = Color(0xFF4C635B),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFCEE9DE),
                onSecondaryContainer = Color(0xFF082019),
                tertiary = Color(0xFF40637A),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF2FBF7),
                onBackground = Color(0xFF191C1B),
                surface = Color(0xFFE3F2ED),
                onSurface = Color(0xFF191C1B),
                surfaceVariant = Color(0xFFDBE5E0),
                onSurfaceVariant = Color(0xFF3F4945),
                outline = Color(0xFF707975)
            )
        }

    val darkScheme: ColorScheme
        get() = when (this) {
            LAVENDER -> darkColorScheme(
                primary = Color(0xFFD0BCFF),
                onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF4F378B),
                onPrimaryContainer = Color(0xFFEADDFF),
                secondary = Color(0xFFCCC2DC),
                onSecondary = Color(0xFF332D41),
                secondaryContainer = Color(0xFF4A4458),
                onSecondaryContainer = Color(0xFFE8DEF8),
                tertiary = Color(0xFFEFB8C8),
                onTertiary = Color(0xFF492532),
                background = Color(0xFF131118),
                onBackground = Color(0xFFE6E1E5),
                surface = Color(0xFF1D1B22),
                onSurface = Color(0xFFE6E1E5),
                surfaceVariant = Color(0xFF49454F),
                onSurfaceVariant = Color(0xFFCAC4D0),
                outline = Color(0xFF938F99)
            )
            SAGE -> darkColorScheme(
                primary = Color(0xFFAED3B3),
                onPrimary = Color(0xFF1B3822),
                primaryContainer = Color(0xFF314F37),
                onPrimaryContainer = Color(0xFFC9F0CE),
                secondary = Color(0xFFBACDBA),
                onSecondary = Color(0xFF263527),
                secondaryContainer = Color(0xFF3C4C3C),
                onSecondaryContainer = Color(0xFFD6E8D6),
                tertiary = Color(0xFFA1CED0),
                onTertiary = Color(0xFF053538),
                background = Color(0xFF111411),
                onBackground = Color(0xFFE2E3DE),
                surface = Color(0xFF181C18),
                onSurface = Color(0xFFE2E3DE),
                surfaceVariant = Color(0xFF424942),
                onSurfaceVariant = Color(0xFFC1C8C0),
                outline = Color(0xFF8D938B)
            )
            ROSE -> darkColorScheme(
                primary = Color(0xFFFFB2C0),
                onPrimary = Color(0xFF561D2B),
                primaryContainer = Color(0xFF723442),
                onPrimaryContainer = Color(0xFFFFD9DF),
                secondary = Color(0xFFE4BDC3),
                onSecondary = Color(0xFF42272D),
                secondaryContainer = Color(0xFF5B3D43),
                onSecondaryContainer = Color(0xFFFFD9DF),
                tertiary = Color(0xFFF1B996),
                onTertiary = Color(0xFF492610),
                background = Color(0xFF171212),
                onBackground = Color(0xFFEDDFDF),
                surface = Color(0xFF211B1B),
                onSurface = Color(0xFFEDDFDF),
                surfaceVariant = Color(0xFF514345),
                onSurfaceVariant = Color(0xFFD5C2C4),
                outline = Color(0xFF9E8C8E)
            )
            OCEAN -> darkColorScheme(
                primary = Color(0xFF97CEE1),
                onPrimary = Color(0xFF003541),
                primaryContainer = Color(0xFF0D4C5E),
                onPrimaryContainer = Color(0xFFB1ECFF),
                secondary = Color(0xFFB4CAD2),
                onSecondary = Color(0xFF1F333A),
                secondaryContainer = Color(0xFF354A50),
                onSecondaryContainer = Color(0xFFD0E6EE),
                tertiary = Color(0xFFC1C4EB),
                onTertiary = Color(0xFF2A2D4E),
                background = Color(0xFF101416),
                onBackground = Color(0xFFE0E3E5),
                surface = Color(0xFF181D1F),
                onSurface = Color(0xFFE0E3E5),
                surfaceVariant = Color(0xFF40484A),
                onSurfaceVariant = Color(0xFFBFC8CB),
                outline = Color(0xFF8A9295)
            )
            PEACH -> darkColorScheme(
                primary = Color(0xFFFFB690),
                onPrimary = Color(0xFF542205),
                primaryContainer = Color(0xFF703819),
                onPrimaryContainer = Color(0xFFFFDCCF),
                secondary = Color(0xFFE1C3B4),
                onSecondary = Color(0xFF402C22),
                secondaryContainer = Color(0xFF584237),
                onSecondaryContainer = Color(0xFFFEDFCE),
                tertiary = Color(0xFFCBCB9A),
                onTertiary = Color(0xFF33330C),
                background = Color(0xFF15110E),
                onBackground = Color(0xFFECE0DA),
                surface = Color(0xFF201916),
                onSurface = Color(0xFFECE0DA),
                surfaceVariant = Color(0xFF52443C),
                onSurfaceVariant = Color(0xFFD7C3B8),
                outline = Color(0xFF9F8D83)
            )
            MINT -> darkColorScheme(
                primary = Color(0xFF8BD5C1),
                onPrimary = Color(0xFF00382D),
                primaryContainer = Color(0xFF005142),
                onPrimaryContainer = Color(0xFFA7F2DD),
                secondary = Color(0xFFB2CCC3),
                onSecondary = Color(0xFF1F352E),
                secondaryContainer = Color(0xFF354C44),
                onSecondaryContainer = Color(0xFFCEE9DE),
                tertiary = Color(0xFFA7CADE),
                onTertiary = Color(0xFF0A344D),
                background = Color(0xFF0E1513),
                onBackground = Color(0xFFE0E3E1),
                surface = Color(0xFF161E1B),
                onSurface = Color(0xFFE0E3E1),
                surfaceVariant = Color(0xFF3F4945),
                onSurfaceVariant = Color(0xFFBEC9C4),
                outline = Color(0xFF89938F)
            )
        }
}
