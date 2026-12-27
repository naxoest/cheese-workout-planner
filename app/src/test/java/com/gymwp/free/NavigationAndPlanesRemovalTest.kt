package com.gymwp.free

import com.gymwp.free.data.FinishedExerciseEntity
import com.gymwp.free.domain.MuscleCatalog
import com.gymwp.free.domain.ProgressiveOverloadAdvisor
import com.gymwp.free.ui.components.MuscleVisualCatalog
import com.gymwp.free.ui.theme.AppThemeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationAndPlanesRemovalTest {

    @Test
    fun bottomNavTabs_doNotContainPlanesOrExplore() {
        val labels = BottomNavTab.entries.map { it.label }
        val names = BottomNavTab.entries.map { it.name }

        assertFalse("La pestaña 'Planes' debe estar eliminada", labels.contains("Planes"))
        assertFalse("La ruta 'EXPLORE' debe estar eliminada", names.contains("EXPLORE"))
        assertEquals(
            listOf("Entrenar", "Fatiga", "Ejercicios", "Mi Cuerpo", "Ajustes"),
            labels
        )
    }

    @Test
    fun muscleVisualCatalog_coversAllMusclesWithAnatomyDrawables() {
        assertEquals(MuscleCatalog.ALL_MUSCLES.size, MuscleVisualCatalog.ALL_SPECS.size)
        val anatomicalSpecs = MuscleVisualCatalog.ALL_SPECS.filter { it.muscleId in 0..15 }
        assertEquals(16, anatomicalSpecs.size)
        anatomicalSpecs.forEach { spec ->
            assertNotNull("Falta drawable base para ${spec.shortLabel}", spec.baseDrawableRes)
            assertNotNull("Falta drawable resaltado para ${spec.shortLabel}", spec.highlightDrawableRes)
        }
    }

    @Test
    fun defaultThemes_hasFiveSelectableThemesWithoutChristmas() {
        assertEquals(5, AppThemeOption.selectableEntries.size)
        assertEquals(5, AppThemeOption.entries.size)
        assertEquals(AppThemeOption.ORANGE_RED, AppThemeOption.fromId("christmas"))
    }

    @Test
    fun previousWeightReference_showsLastWeightWithoutForcedIncrement() {
        val now = 1_700_000_000_000L
        val sevenDaysAgo = now - 7L * 86_400_000L
        val history = listOf(
            FinishedExerciseEntity(
                finishedDayId = 1L,
                exerciseId = 10,
                exerciseName = "Prensa",
                muscles = "00000000000000000",
                timestampMillis = sevenDaysAgo,
                maxLoadKg = 80f,
                avgLoadKg = 80f,
                totalVolumeKg = 2400f,
                totalReps = 30,
                setsCount = 3,
                setsDetailText = "S1: 10x80 kg | S2: 10x80 kg | S3: 10x80 kg"
            )
        )
        val suggestion = ProgressiveOverloadAdvisor.computeSuggestion(
            unitType = 0,
            historyForExercise = history,
            nowMillis = now
        )
        assertNotNull(suggestion)
        assertEquals("Semana pasada: 80 kg", suggestion!!.summaryText)
        assertEquals("Usar 80 kg", suggestion.buttonLabel)
        assertEquals(80f, suggestion.suggestedLoadKg)
        assertFalse(suggestion.summaryText.contains("Prueba"))
    }
}
