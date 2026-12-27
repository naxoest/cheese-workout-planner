package com.gymwp.free

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymwp.free.data.PersistedWorkoutSession
import com.gymwp.free.ui.GymWpViewModel
import com.gymwp.free.ui.components.AppUpdateDialogIfNeeded
import com.gymwp.free.ui.screens.*
import com.gymwp.free.ui.theme.FatigueGreen
import com.gymwp.free.ui.theme.FatigueYellow
import com.gymwp.free.ui.theme.GymCardBg
import com.gymwp.free.ui.theme.GymDarkBg
import com.gymwp.free.ui.theme.GymOnPrimary
import com.gymwp.free.ui.theme.GymOrange
import com.gymwp.free.ui.theme.GymSurfaceElevated
import com.gymwp.free.ui.theme.GymTextPrimary
import com.gymwp.free.ui.theme.GymTextSecondary
import com.gymwp.free.ui.theme.GymWpTheme
import com.gymwp.free.ui.theme.LocalGymAdaptive
import kotlinx.coroutines.delay

internal enum class BottomNavTab(val label: String, val icon: ImageVector) {
    HOME("Entrenar", Icons.Default.FitnessCenter),
    FATIGUE("Fatiga", Icons.Default.AccessibilityNew),
    EXERCISES("Ejercicios", Icons.Default.Insights),
    BODY("Mi Cuerpo", Icons.Default.MonitorWeight),
    SETTINGS("Ajustes", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: GymWpViewModel = viewModel()
            val selectedTheme by vm.selectedTheme.collectAsState()

            GymWpTheme(themeOption = selectedTheme) {
                val context = LocalContext.current
                val view = LocalView.current
                val adaptive = LocalGymAdaptive.current
                val navBarArgb = GymCardBg.toArgb()

                if (!view.isInEditMode) {
                    SideEffect {
                        val transparent = android.graphics.Color.TRANSPARENT
                        val statusStyle = if (selectedTheme.isLight) {
                            SystemBarStyle.light(transparent, transparent)
                        } else {
                            SystemBarStyle.dark(transparent)
                        }
                        val navStyle = if (selectedTheme.isLight) {
                            SystemBarStyle.light(navBarArgb, navBarArgb)
                        } else {
                            SystemBarStyle.dark(navBarArgb)
                        }
                        enableEdgeToEdge(
                            statusBarStyle = statusStyle,
                            navigationBarStyle = navStyle
                        )
                        val window = (view.context as? Activity)?.window ?: return@SideEffect
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            window.isNavigationBarContrastEnforced = false
                        }
                    }
                }

                val notifPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { _ ->
                    vm.checkForAppUpdates(notifyIfAvailable = true)
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                // Diálogo automático de actualización OTA desde GitHub sin perder datos
                AppUpdateDialogIfNeeded(viewModel = vm)

                var currentTabName by rememberSaveable { mutableStateOf(BottomNavTab.HOME.name) }
                val currentTab = remember(currentTabName) {
                    BottomNavTab.entries.firstOrNull { it.name == currentTabName } ?: BottomNavTab.HOME
                }

                // Live workout session persisted to disk so it stays open and auto-saved even if the user leaves the app
                val activeLiveSession by vm.activeLiveSession.collectAsState()
                val isLiveSessionMinimized by vm.isLiveSessionMinimized.collectAsState()

                val navLabelFontSize = remember(adaptive.isCompactWidth, adaptive.fontScale) {
                    val baseSp = if (adaptive.isCompactWidth) 10f else 11f
                    val compensated = if (adaptive.fontScale > 1.12f) {
                        (baseSp / (adaptive.fontScale / 1.12f)).coerceAtLeast(8.5f)
                    } else {
                        baseSp
                    }
                    compensated.sp
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GymDarkBg),
                    color = GymDarkBg
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val liveSession = activeLiveSession
                        if (liveSession != null && !isLiveSessionMinimized) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(GymDarkBg)
                                    .imePadding(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = adaptive.contentMaxWidth)
                                        .fillMaxSize()
                                ) {
                                    LiveWorkoutAssistantScreen(
                                        viewModel = vm,
                                        planId = liveSession.planId,
                                        planName = liveSession.planName,
                                        dayId = liveSession.dayId,
                                        fallbackDayName = liveSession.fallbackDayName,
                                        initialPersistedSession = liveSession,
                                        onMinimizeSession = {
                                            vm.minimizeLiveWorkout()
                                        },
                                        onExitSession = {
                                            vm.clearActiveLiveSession()
                                        }
                                    )
                                }
                            }
                        } else {
                            val topAndHorizontalSafeInsets = WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                            )
                            val bottomAndHorizontalSafeInsets = WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                            )

                            Scaffold(
                                contentWindowInsets = topAndHorizontalSafeInsets,
                                containerColor = GymDarkBg,
                                bottomBar = {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(GymCardBg)
                                    ) {
                                        if (liveSession != null && isLiveSessionMinimized) {
                                            ActiveWorkoutMiniBar(
                                                session = liveSession,
                                                onResume = { vm.resumeMinimizedLiveWorkout() }
                                            )
                                        }
                                        NavigationBar(
                                            containerColor = GymCardBg,
                                            contentColor = GymTextPrimary,
                                            windowInsets = bottomAndHorizontalSafeInsets
                                        ) {
                                            BottomNavTab.entries.forEach { tab ->
                                                val selected = currentTab == tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { currentTabName = tab.name },
                                                    alwaysShowLabel = true,
                                                    icon = {
                                                        Icon(
                                                            imageVector = tab.icon,
                                                            contentDescription = tab.label,
                                                            modifier = Modifier.size(if (adaptive.isCompactWidth) 22.dp else 24.dp)
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = tab.label,
                                                            fontSize = navLabelFontSize,
                                                            lineHeight = (navLabelFontSize.value + 2f).sp,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = GymOrange,
                                                        selectedTextColor = GymOrange,
                                                        indicatorColor = GymOrange.copy(alpha = 0.16f),
                                                        unselectedIconColor = GymTextSecondary,
                                                        unselectedTextColor = GymTextSecondary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .imePadding(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = adaptive.contentMaxWidth)
                                            .fillMaxWidth()
                                            .fillMaxHeight()
                                    ) {
                                        when (currentTab) {
                                            BottomNavTab.HOME -> HomeWorkoutsScreen(
                                                viewModel = vm,
                                                onStartLiveWorkout = { plan, day, _ ->
                                                    vm.startOrResumeLiveWorkout(
                                                        planId = plan?.id,
                                                        planName = plan?.name ?: "Entrenamiento Libre",
                                                        dayId = day.id,
                                                        fallbackDayName = day.name
                                                    )
                                                },
                                                onNavigateToSettings = { currentTabName = BottomNavTab.SETTINGS.name }
                                            )
                                            BottomNavTab.FATIGUE -> MuscleFatigueScreen(viewModel = vm)
                                            BottomNavTab.EXERCISES -> CatalogAndStatsScreen(viewModel = vm)
                                            BottomNavTab.BODY -> MyBodyScreen(
                                                viewModel = vm,
                                                onNavigateToSettings = { currentTabName = BottomNavTab.SETTINGS.name }
                                            )
                                            BottomNavTab.SETTINGS -> SettingsScreen(viewModel = vm)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWorkoutMiniBar(
    session: PersistedWorkoutSession,
    onResume: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(session.startedWallClockMs, session.isPaused, session.restEndWallClockMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val currentPauseDelta = if (session.isPaused && session.pauseStartedWallClockMs > 0L) {
        (nowMs - session.pauseStartedWallClockMs).coerceAtLeast(0L)
    } else 0L
    val activeMs = (nowMs - session.startedWallClockMs - session.accumulatedPausedMs - currentPauseDelta).coerceAtLeast(0L)
    val elapsedSec = (activeMs / 1000L).toInt()
    val elapsedText = "%02d:%02d".format(elapsedSec / 60, elapsedSec % 60)

    val restRemainingSec = if (session.restEndWallClockMs > nowMs) {
        ((session.restEndWallClockMs - nowMs + 999L) / 1000L).toInt()
    } else 0

    Surface(
        color = GymSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .border(1.dp, GymOrange.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { onResume() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (session.isPaused) FatigueYellow else FatigueGreen)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.fallbackDayName,
                        color = GymTextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (session.isPaused) "En pausa • $elapsedText" else "Entrenando • $elapsedText",
                        color = if (session.isPaused) FatigueYellow else GymTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (restRemainingSec > 0) {
                    val restText = "%02d:%02d".format(restRemainingSec / 60, restRemainingSec % 60)
                    Surface(
                        color = GymOrange.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Desc. $restText",
                            color = GymOrange,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    color = GymOrange,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Volver",
                            color = GymOnPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Volver al entrenamiento",
                            tint = GymOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
