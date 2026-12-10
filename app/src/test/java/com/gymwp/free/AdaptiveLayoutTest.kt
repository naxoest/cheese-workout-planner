package com.gymwp.free

import com.gymwp.free.ui.theme.computeGymAdaptiveInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLayoutTest {

    @Test
    fun motorolaEdge50Fusion_standardDensityAndScale_usesStandardSpaciousLayout() {
        // Motorola Edge 50 Fusion típico: ~412 x 915 dp, fontScale = 1.0f
        val info = computeGymAdaptiveInfo(rawWidthDp = 412, rawHeightDp = 915, rawFontScale = 1.0f)

        assertFalse(info.isCompactWidth)
        assertFalse(info.isExpandedWidth)
        assertFalse(info.isShortHeight)
    }

    @Test
    fun samsungGalaxyA15_oneUiZoomOrNarrowDp_activatesCompactAdaptiveMode() {
        // Samsung Galaxy A15 5G con zoom de pantalla One UI (360 x 780 dp o 384 dp con fontScale 1.15f)
        val zoomed360 = computeGymAdaptiveInfo(rawWidthDp = 360, rawHeightDp = 780, rawFontScale = 1.0f)
        val oneUi384Font115 = computeGymAdaptiveInfo(rawWidthDp = 384, rawHeightDp = 832, rawFontScale = 1.15f)
        val widePhoneLargeFont = computeGymAdaptiveInfo(rawWidthDp = 412, rawHeightDp = 915, rawFontScale = 1.25f)

        assertTrue(zoomed360.isCompactWidth)
        assertTrue(oneUi384Font115.isCompactWidth)
        assertTrue("Un fontScale alto debe activar el modo compacto para evitar recortes", widePhoneLargeFont.isCompactWidth)
    }

    @Test
    fun shortAndExpandedScreens_boundProportionalHeightsCleanly() {
        val compactShort = computeGymAdaptiveInfo(rawWidthDp = 320, rawHeightDp = 640, rawFontScale = 1.1f)
        val tablet = computeGymAdaptiveInfo(rawWidthDp = 720, rawHeightDp = 1024, rawFontScale = 1.0f)

        assertTrue(compactShort.isShortHeight)
        assertTrue(compactShort.anatomyMapHeight.value >= 195f)
        assertTrue(tablet.isExpandedWidth)
        assertTrue(tablet.anatomyMapHeight.value <= 285f)
    }
}
