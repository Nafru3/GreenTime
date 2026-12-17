package com.example.greentime.views.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.greentime.ui.theme.dark_green
import com.example.greentime.views.apps.AppImpactUi
import com.example.greentime.views.components.AppIcon
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import java.util.Locale

// Palette de l'écran (à déplacer dans ton thème Material 3 si tu veux)
private val GreenDark = Color(0xFF1B5E3A)
private val GreenMid = Color(0xFF2E7D4F)
private val GreenSoft = Color(0xFFE6F2EA)
private val WaterBlue = Color(0xFF1E88B5)
private val EnergyGreen = Color(0xFF2E7D32)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToLimit: () -> Unit = {},
    onAppClick: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var hasLoadedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.load()
        hasLoadedOnce = true
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasLoadedOnce) viewModel.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Greeting(state.userName, onNavigateToLimit) }

            when {
                state.needsPermission -> item {
                    PermissionCard(onGrant = {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    })
                }

                state.isLoading && state.topApps.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                else -> {
                    state.errorMessage?.let { message ->
                        item {
                            ThemedText(
                                text = message,
                                type = TextType.Body,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    item { ImpactHeroCard(state.co2Kg, state.co2ChangePercent) }
                    item { StatsRow(state) }
                    item { AppsCard(state.topApps, viewModel::loadIcon, onAppClick) }
                }
            }
        }
    }
}

@Composable
private fun Greeting(name: String?, onNavigateToLimit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ThemedText(
                text = if (name.isNullOrBlank()) "Bonjour 👋" else "Bonjour $name 👋",
                type = TextType.Title
            )
            ThemedText(
                text = "Voici l'impact de tes applications aujourd'hui",
                type = TextType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = onNavigateToLimit,
            colors = ButtonDefaults.buttonColors(containerColor = dark_green)
        ) {
            ThemedText(
                text = "Limites",
                type = TextType.Caption,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ImpactHeroCard(co2Kg: Double, changePercent: Int?) {
    val animationRes = when {
        changePercent == null -> R.raw.veryhappy
        changePercent < 0 -> R.raw.veryhappy
        changePercent > 0 -> R.raw.sad
        else -> R.raw.veryhappy
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            Modifier
                .background(Brush.linearGradient(listOf(GreenDark, GreenMid)))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Eco, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    ThemedText(
                        text = "Ton impact aujourd'hui",
                        type = TextType.Subtitle,
                        color = Color.White
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        ThemedText(
                            text = formatMass(co2Kg).first,
                            type = TextType.Title,
                            color = Color.White
                        )
                        ThemedText(
                            text = "${formatMass(co2Kg).second} de CO₂",
                            type = TextType.Body,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    if (changePercent != null) {
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            ThemedText(
                                text = "${if (changePercent > 0) "+" else ""}$changePercent %",
                                type = TextType.Subtitle,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            ThemedText(
                                text = "par rapport à hier",
                                type = TextType.Caption,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    RiveAnimation(
                        resId = animationRes,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(100.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsRow(state: HomeUiState) {
    val locale = LocalConfiguration.current.locales[0]
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                icon = Icons.Filled.WaterDrop,
                tint = WaterBlue,
                value = String.format(locale, "%.1f L", state.waterLiters),
                label = "d'eau"
            )
            StatItem(
                icon = Icons.Filled.Bolt,
                tint = EnergyGreen,
                value = String.format(locale, "%.2f kWh", state.energyKwh),
                label = "d'énergie"
            )
            StatItem(
                icon = Icons.Filled.Park,
                tint = GreenMid,
                value = String.format(locale, "%.1f j", state.treeDays),
                label = "d'absorption d'un arbre"
            )
        }
    }
}

@Composable
private fun StatItem(icon: ImageVector, tint: Color, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            ThemedText(text = value, type = TextType.Subtitle)
            ThemedText(
                text = label,
                type = TextType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AppsCard(
    apps: List<AppImpactUi>,
    loadIcon: suspend (String) -> android.graphics.drawable.Drawable?,
    onAppClick: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            ThemedText(
                text = "Utilisation des applications",
                type = TextType.Subtitle
            )
            Spacer(Modifier.height(8.dp))

            if (apps.isEmpty()) {
                ThemedText(
                    text = "Aucune utilisation enregistrée pour le moment. Ouvre quelques applications, puis reviens ici.",
                    type = TextType.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            apps.forEachIndexed { index, app ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                AppRow(app, loadIcon) { onAppClick(app.packageName) }
            }
        }
    }
}

@Composable
private fun AppRow(
    app: AppImpactUi,
    loadIcon: suspend (String) -> android.graphics.drawable.Drawable?,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(
            packageName = app.packageName,
            loadIcon = loadIcon,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ThemedText(
                    text = app.label,
                    modifier = Modifier.weight(1f),
                    type = TextType.Subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                ThemedText(
                    text = "${(app.share * 100).toInt()} %",
                    type = TextType.Subtitle
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { app.share },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = GreenDark,
                    trackColor = GreenSoft,
                    drawStopIndicator = {}
                )
                Spacer(Modifier.width(12.dp))
                val (value, unit) = formatMass(app.co2Kg)
                ThemedText(
                    text = "$value $unit CO₂",
                    type = TextType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(onGrant: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GreenSoft),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            ThemedText(
                text = "Autorise l'accès aux statistiques d'utilisation",
                type = TextType.Subtitle
            )
            Spacer(Modifier.height(8.dp))
            ThemedText(
                text = "GreenTime a besoin de savoir quelles applications tu utilises, et combien de temps, pour estimer leur impact. Ces données restent sur ton téléphone.",
                type = TextType.Body
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onGrant) {
                ThemedText(
                    text = "Autoriser l'accès",
                    type = TextType.Caption,
                    color = Color.White
                )
            }
        }
    }
}

/** Retourne (valeur, unité) : toujours en grammes. */
private fun formatMass(kg: Double): Pair<String, String> =
    String.format(Locale.getDefault(), "%.0f", kg * 1000) to "g"
