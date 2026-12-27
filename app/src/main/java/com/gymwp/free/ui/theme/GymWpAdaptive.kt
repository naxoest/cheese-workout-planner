package com.gymwp.free.ui.theme

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

/**
 * Métricas adaptativas calculadas en tiempo real según el ancho/alto lógico en dp
 * y el factor de escala tipográfica (fontScale) del sistema (ej. Samsung One UI Display Zoom).
 */
@Immutable
data class GymAdaptiveInfo(
    val screenWidthDp: Int = 411,
    val screenHeightDp: Int = 891,
    val fontScale: Float = 1f,
    val effectiveWidthDp: Float = 411f,
    val isCompactWidth: Boolean = false,
    val isExpandedWidth: Boolean = false,
    val isShortHeight: Boolean = false,
    val screenHorizontalPadding: Dp = 14.dp,
    val cardPadding: Dp = 14.dp,
    val dialogMaxWidth: Dp = 540.dp,
    val contentMaxWidth: Dp = 680.dp,
    val anatomyMapHeight: Dp = 260.dp,
    val dialogAnatomyMapHeight: Dp = 195.dp,
    val dialogGifHeight: Dp = 195.dp
)

val LocalGymAdaptive = staticCompositionLocalOf { GymAdaptiveInfo() }

fun computeGymAdaptiveInfo(
    rawWidthDp: Int,
    rawHeightDp: Int,
    rawFontScale: Float
): GymAdaptiveInfo {
    val widthDp = rawWidthDp.coerceAtLeast(280)
    val heightDp = rawHeightDp.coerceAtLeast(420)
    val fontScale = rawFontScale.coerceAtLeast(0.85f)
    val effectiveWidth = widthDp / fontScale.coerceAtLeast(1f)
    val isCompact = widthDp < 392 || effectiveWidth < 372f
    val isExpanded = widthDp >= 600
    val isShort = heightDp < 740

    return GymAdaptiveInfo(
        screenWidthDp = widthDp,
        screenHeightDp = heightDp,
        fontScale = fontScale,
        effectiveWidthDp = effectiveWidth,
        isCompactWidth = isCompact,
        isExpandedWidth = isExpanded,
        isShortHeight = isShort,
        screenHorizontalPadding = when {
            isExpanded -> 24.dp
            isCompact -> 11.dp
            else -> 14.dp
        },
        cardPadding = if (isCompact) 12.dp else 15.dp,
        dialogMaxWidth = if (isExpanded) 600.dp else 540.dp,
        contentMaxWidth = if (isExpanded) 720.dp else 680.dp,
        anatomyMapHeight = (heightDp * 0.30f).coerceIn(195f, 285f).dp,
        dialogAnatomyMapHeight = (heightDp * 0.23f).coerceIn(155f, 215f).dp,
        dialogGifHeight = (heightDp * 0.24f).coerceIn(155f, 215f).dp
    )
}

@Composable
fun rememberGymAdaptiveInfo(): GymAdaptiveInfo {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val widthDp = configuration.screenWidthDp
    val heightDp = configuration.screenHeightDp
    val fontScale = density.fontScale

    return remember(widthDp, heightDp, fontScale) {
        computeGymAdaptiveInfo(widthDp, heightDp, fontScale)
    }
}

/**
 * Márgenes seguros reales medidos desde la Activity raíz (status bar, notch, navigation bar e IME).
 * Se propagan a todos los Dialog porque en Android 15 (especialmente Motorola / OEMs con edge-to-edge)
 * las ventanas separadas de Dialog a menudo reportan 0 dp en WindowInsets.safeDrawing.
 */
@Immutable
data class ActivitySafeInsets(
    val top: Dp = 0.dp,
    val bottom: Dp = 0.dp,
    val start: Dp = 0.dp,
    val end: Dp = 0.dp
)

val LocalActivitySafeInsets = staticCompositionLocalOf { ActivitySafeInsets() }

/**
 * Propiedades estándar para diálogos personalizados en Android 15 (targetSdk 35) y anteriores.
 */
val ResponsiveDialogProperties = DialogProperties(
    usePlatformDefaultWidth = false,
    decorFitsSystemWindows = false
)

/**
 * Contenedor seguro para diálogos personalizados (`ResponsiveDialogProperties`):
 * combina los insets locales del diálogo con los insets reales de la Activity raíz para garantizar
 * que ningún botón (como "Guardar") ni lista quede jamás detrás de la barra de navegación, notch o teclado.
 */
fun Modifier.responsiveDialogContainer(
    maxWidth: Dp = 540.dp,
    verticalPadding: Dp = 12.dp
): Modifier = composed {
    val adaptive = LocalGymAdaptive.current
    val layoutDirection = LocalLayoutDirection.current
    val activityInsets = LocalActivitySafeInsets.current
    val dialogInsets = WindowInsets.safeDrawing.asPaddingValues()

    val safeTop = maxOf(dialogInsets.calculateTopPadding(), activityInsets.top)
    val safeBottom = maxOf(dialogInsets.calculateBottomPadding(), activityInsets.bottom)
    val safeStart = maxOf(dialogInsets.calculateStartPadding(layoutDirection), activityInsets.start)
    val safeEnd = maxOf(dialogInsets.calculateEndPadding(layoutDirection), activityInsets.end)

    this
        .padding(
            top = safeTop + verticalPadding,
            bottom = safeBottom + verticalPadding,
            start = safeStart + adaptive.screenHorizontalPadding,
            end = safeEnd + adaptive.screenHorizontalPadding
        )
        .widthIn(max = maxWidth)
        .fillMaxWidth()
}
