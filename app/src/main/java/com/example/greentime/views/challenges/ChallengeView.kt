package com.example.greentime.views.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Park
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

private val StrongOrange = Color(0xFFFF8A32)
private val SoftCream = Color(0xFFFFF5DE)
private val TextDarkBrown = Color(0xFF4A2800)
private val FlameOrange = StrongOrange
@Composable
fun ChallengeScreen(
    onContinue: () -> Unit,
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasLoadedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.load()
        hasLoadedOnce = true
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasLoadedOnce) viewModel.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ChallengeHeader() }

            if (state.isLoading && state.weekDays.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                state.errorMessage?.let { message ->
                    item {
                        ThemedText(text = message, type = TextType.Body, color = MaterialTheme.colorScheme.error)
                    }
                }
                if (state.needsPermission) {
                    item {
                        ThemedText(
                            text = "Autorise l'accès aux statistiques d'utilisation pour suivre ton défi.",
                            type = TextType.Body
                        )
                    }
                } else {
                    item { StreakCard(state) }
                    item { DailyGoalCard(state) }
                    item { WeekCard(state.weekDays) }
                    item { RewardCard(state.streakDays) }
                }
            }
        }
    }
}

@Composable
private fun ChallengeHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(30.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            ThemedText("Défi Streak", type = TextType.Title)
            ThemedText(
                text = "Consomme moins que la limite et garde ta série !",
                type = TextType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StreakCard(state: ChallengeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SoftCream,
            contentColor = TextDarkBrown
        )
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedText(
                            text = "${state.streakDays} ${if (state.streakDays == 1) "jour" else "jours"}",
                            type = TextType.Title,
                            color = StrongOrange
                        )
                        ThemedText("de streak", type = TextType.Body, color = TextDarkBrown)
                    }
                    Spacer(Modifier.height(2.dp))
                    ThemedText(
                        text = "🏅 ${nextMilestone(state.streakDays)} jours",
                        type = TextType.Caption,
                        color = TextDarkBrown.copy(alpha = 0.8f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                RiveAnimation(
                    resId = R.raw.firev2,
                    modifier = Modifier.size(100.dp)
                )
            }
            LinearProgressIndicator(
                progress = { milestoneProgress(state.streakDays) },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = StrongOrange,
                trackColor = StrongOrange.copy(alpha = 0.2f),
                drawStopIndicator = {}
            )
        }
    }
}

@Composable
private fun DailyGoalCard(state: ChallengeUiState) {
    val statusColor = if (state.isUnderLimit) MaterialTheme.colorScheme.primary else FlameOrange
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemedText("Ta limite quotidienne", type = TextType.Subtitle)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    ThemedText(
                        text = "${formatKg(state.dailyLimitKg)} kg CO₂e",
                        type = TextType.Title
                    )
                    ThemedText(
                        text = "Tu es à ${formatKg(state.todayCo2Kg)} kg aujourd'hui",
                        type = TextType.Body,
                        color = statusColor
                    )
                }
                Box(
                    modifier = Modifier.size(28.dp).background(statusColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isUnderLimit) Icons.Filled.Check else Icons.Filled.LocalFireDepartment,
                        contentDescription = if (state.isUnderLimit) "Objectif respecté" else "Limite dépassée",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { state.dailyProgress },
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                drawStopIndicator = {}
            )
            ThemedText(
                text = if (state.isUnderLimit) "Tu es sous ta limite pour le moment." else "Ta limite du jour est dépassée.",
                type = TextType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeekCard(days: List<ChallengeDayUi>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ThemedText("Cette semaine", type = TextType.Subtitle)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedText(day.label, type = TextType.Caption)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    when {
                                        day.isCompleted -> MaterialTheme.colorScheme.primary
                                        day.isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day.isCompleted) {
                                Icon(Icons.Filled.Check, contentDescription = "Défi réussi", tint = Color.White)
                            } else {
                                ThemedText(
                                    text = day.date,
                                    type = TextType.Caption,
                                    color = if (day.isToday) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardCard(streakDays: Int) {
    val allRewardsUnlocked = streakDays >= 100
    val milestone = nextMilestone(streakDays)
    val rewardName = when (milestone) {
        7 -> "Badge Graine"
        14 -> "Badge Pousse"
        30 -> "Badge Forêt"
        60 -> "Badge Gardien"
        else -> "Badge Légende"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = SoftCream,
            contentColor = TextDarkBrown
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Eco,
                contentDescription = null,
                tint = StrongOrange,
                modifier = Modifier.size(30.dp)
            )
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                ThemedText(
                    text = if (allRewardsUnlocked) "Tous les paliers débloqués" else "Prochaine récompense",
                    type = TextType.Caption,
                    color = TextDarkBrown.copy(alpha = 0.8f)
                )
                ThemedText(
                    text = if (allRewardsUnlocked) "100 jours" else "$milestone jours",
                    type = TextType.Subtitle,
                    color = StrongOrange
                )
                ThemedText(
                    text = if (allRewardsUnlocked) "Série légendaire !" else "$rewardName · encore ${milestone - streakDays} jours",
                    type = TextType.Body,
                    color = TextDarkBrown
                )
            }
            Icon(
                Icons.Filled.Park,
                contentDescription = null,
                tint = StrongOrange,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

private fun nextMilestone(streakDays: Int): Int =
    listOf(7, 14, 30, 60, 100).firstOrNull { streakDays < it } ?: 100

private fun milestoneProgress(streakDays: Int): Float {
    val milestones = listOf(7, 14, 30, 60, 100)
    val previousMilestone = milestones.lastOrNull { streakDays >= it } ?: 0
    val next = nextMilestone(streakDays)
    return if (next == previousMilestone) 1f
    else ((streakDays - previousMilestone).toFloat() / (next - previousMilestone)).coerceIn(0f, 1f)
}

private fun formatKg(value: Double): String = String.format(Locale.FRANCE, "%.1f", value)
