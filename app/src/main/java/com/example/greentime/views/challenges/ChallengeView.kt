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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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

private val FlameOrange = Color(0xFFFF8A32)
private val StreakBackground = Color(0xFFFFF5DE)
private val Green = Color(0xFF168456)
private val GreenSoft = Color(0xFFE8F4EB)
private val RewardGreen = Color(0xFFE5F2E7)

@Composable
fun ChallengeScreen(
    onContinue: () -> Unit,
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.load()
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.load()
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
                        CircularProgressIndicator(color = Green)
                    }
                }
            } else {
                state.errorMessage?.let { message ->
                    item {
                        Text(message, color = MaterialTheme.colorScheme.error)
                    }
                }
                if (state.needsPermission) {
                    item {
                        Text(
                            "Autorise l'accès aux statistiques d'utilisation pour suivre ton défi.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    item { StreakCard(state) }
                    item { DailyGoalCard(state) }
                    item { WeekCard(state.weekDays) }
                    item { RewardCard(state.streakDays) }
                    item { ContinueCard(state.isUnderLimit, onContinue) }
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
            tint = Green,
            modifier = Modifier.size(30.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Défi Streak", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Consomme moins que la limite et garde ta série !",
                style = MaterialTheme.typography.bodyMedium,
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
        colors = CardDefaults.cardColors(containerColor = StreakBackground)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = FlameOrange,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "${state.streakDays} ${if (state.streakDays == 1) "jour" else "jours"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("de streak", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "🏅 ${nextMilestone(state.streakDays)} jours",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { milestoneProgress(state.streakDays) },
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                color = Green,
                trackColor = Color(0xFFDCE9E1),
                drawStopIndicator = {}
            )
        }
    }
}

@Composable
private fun DailyGoalCard(state: ChallengeUiState) {
    val statusColor = if (state.isUnderLimit) Green else FlameOrange
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ta limite quotidienne", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${formatKg(state.dailyLimitKg)} kg CO₂e",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tu es à ${formatKg(state.todayCo2Kg)} kg aujourd'hui",
                        style = MaterialTheme.typography.bodyMedium,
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
                trackColor = GreenSoft,
                drawStopIndicator = {}
            )
            Text(
                if (state.isUnderLimit) "Tu es sous ta limite pour le moment." else "Ta limite du jour est dépassée.",
                style = MaterialTheme.typography.labelMedium,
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
            Text("Cette semaine", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(day.label, style = MaterialTheme.typography.labelSmall)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    when {
                                        day.isCompleted -> Green
                                        day.isToday -> GreenSoft
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day.isCompleted) {
                                Icon(Icons.Filled.Check, contentDescription = "Défi réussi", tint = Color.White)
                            } else {
                                Text(
                                    day.date,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (day.isToday) Green else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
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
        colors = CardDefaults.cardColors(containerColor = RewardGreen)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Eco, contentDescription = null, tint = Green, modifier = Modifier.size(30.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    if (allRewardsUnlocked) "Tous les paliers débloqués" else "Prochaine récompense",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    if (allRewardsUnlocked) "100 jours" else "$milestone jours",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (allRewardsUnlocked) "Série légendaire !" else "$rewardName · encore ${milestone - streakDays} jours"
                )
            }
            Icon(Icons.Filled.Park, contentDescription = null, tint = Green, modifier = Modifier.size(42.dp))
        }
    }
}

@Composable
private fun ContinueCard(isUnderLimit: Boolean, onContinue: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GreenSoft)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (isUnderLimit) "Continue !" else "Demain, on repart !",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Green
            )
            Text(
                "Chaque petit geste compte pour la planète 🌿",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) {
                Text("Retour à l'accueil")
            }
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
