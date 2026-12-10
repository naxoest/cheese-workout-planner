package com.gymwp.free.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymwp.free.data.MuscleFatigueEntity
import com.gymwp.free.domain.MuscleCatalog
import com.gymwp.free.domain.MuscleFatigueCalculator
import com.gymwp.free.ui.GymWpViewModel
import com.gymwp.free.ui.components.AnatomyFatigueBodyMap
import com.gymwp.free.ui.components.ConfirmDeleteDialog
import com.gymwp.free.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleFatigueScreen(viewModel: GymWpViewModel) {
    val adaptive = LocalGymAdaptive.current
    val fatigueList by viewModel.muscleFatigueList.collectAsState()
    val fatigueEntityMap = remember(fatigueList) {
        fatigueList.associateBy { it.muscleId }
    }
    val fatigueMap = remember(fatigueList) {
        fatigueList.associate { it.muscleId to it.fatiguePercent }
    }
    var editingMuscle by remember { mutableStateOf<MuscleFatigueEntity?>(null) }
    var showConfirmResetFatigue by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GymDarkBg)
            .padding(horizontal = adaptive.screenHorizontalPadding),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "fatigue_header") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Mapa de Fatiga Muscular 2D",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GymOrange
                    )
                    Text(
                        text = "Recuperación horaria automática • Toca un músculo para ajustar su fatiga",
                        color = GymTextSecondary,
                        fontSize = 12.sp
                    )
                }
                TextButton(
                    onClick = { showConfirmResetFatigue = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Reiniciar fatiga muscular",
                        tint = GymOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Recuperar 100%", color = GymOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2D Front & Back Anatomy Map Card
        item(key = "fatigue_anatomy_map") {
            Card(
                colors = CardDefaults.cardColors(containerColor = GymCardBg),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(adaptive.cardPadding)) {
                    AnatomyFatigueBodyMap(
                        fatigueByMuscleId = fatigueMap,
                        mapHeight = adaptive.anatomyMapHeight
                    )
                    Spacer(Modifier.height(12.dp))
                    // 4-Band Legend (2x2 grid on compact screens / 1x4 row on wider screens)
                    if (adaptive.isCompactWidth) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FatigueLegendDot("0-19% Óptimo", FatigueGreen, Modifier.weight(1f))
                                FatigueLegendDot("20-44% Leve", FatigueBlue, Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FatigueLegendDot("45-69% Media", FatigueYellow, Modifier.weight(1f))
                                FatigueLegendDot("70-100% Alta", FatigueRed, Modifier.weight(1f))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FatigueLegendDot("0-19% Óptimo", FatigueGreen)
                            FatigueLegendDot("20-44% Leve", FatigueBlue)
                            FatigueLegendDot("45-69% Media", FatigueYellow)
                            FatigueLegendDot("70-100% Alta", FatigueRed)
                        }
                    }
                }
            }
        }

        // All 17 Muscle Groups List with Recovery Hours Countdown
        items(MuscleCatalog.ALL_MUSCLES, key = { it.id }) { mInfo ->
            val entity = fatigueEntityMap[mInfo.id] ?: MuscleFatigueEntity(mInfo.id, 0)
            val pct = entity.fatiguePercent
            val color = getFatigueColor(pct)
            val statusLabel = MuscleFatigueCalculator.getFatigueStatusLabel(pct)
            val hoursRemaining = MuscleFatigueCalculator.hoursUntilFullRecovery(pct, mInfo.id)

            Card(
                colors = CardDefaults.cardColors(containerColor = GymCardBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingMuscle = entity }
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = mInfo.nameEs,
                                color = GymTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (hoursRemaining > 0) {
                                    "$statusLabel • Recuperación total en ~${hoursRemaining}h"
                                } else {
                                    "100% Recuperado y listo para entrenar"
                                },
                                color = GymTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "$pct%",
                            color = color,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                        color = color,
                        trackColor = GymSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }

    editingMuscle?.let { item ->
        var sliderVal by remember(item.muscleId) { mutableFloatStateOf(item.fatiguePercent.toFloat()) }
        val mName = MuscleCatalog.getName(item.muscleId)
        AlertDialog(
            onDismissRequest = { editingMuscle = null },
            title = { Text("Ajustar Fatiga: $mName", color = GymTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nivel de fatiga actual: ${sliderVal.toInt()}% (${MuscleFatigueCalculator.getFatigueStatusLabel(sliderVal.toInt())})",
                        color = getFatigueColor(sliderVal.toInt()),
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = getFatigueColor(sliderVal.toInt()),
                            activeTrackColor = getFatigueColor(sliderVal.toInt())
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateMuscleFatigueManually(item.muscleId, sliderVal.toInt())
                        editingMuscle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GymOrange, contentColor = GymOnPrimary)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMuscle = null }) { Text("Cancelar", color = GymTextSecondary) }
            },
            containerColor = GymCardBg
        )
    }

    if (showConfirmResetFatigue) {
        ConfirmDeleteDialog(
            itemTitle = "toda la fatiga acumulada de los 17 grupos musculares",
            customQuestion = "¿Estás seguro que quieres reiniciar la fatiga muscular al 0% (100% recuperado)?",
            confirmButtonText = "Sí, Reiniciar",
            onConfirm = {
                viewModel.resetAllMuscleFatigue()
                showConfirmResetFatigue = false
            },
            onDismiss = { showConfirmResetFatigue = false }
        )
    }
}

@Composable
private fun FatigueLegendDot(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, color = GymTextSecondary, fontSize = 11.sp)
    }
}
