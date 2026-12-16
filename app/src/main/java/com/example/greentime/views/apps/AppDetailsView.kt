package com.example.greentime.views.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.greentime.views.components.AppIcon
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailsScreen(
    packageName: String,
    onBackClick: () -> Unit,
    onAddLimit: () -> Unit,
    viewModel: AppDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(packageName) {
        viewModel.load(packageName)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { ThemedText(state.app?.label ?: "Détails de l'application", type = TextType.Title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { contentPadding ->
        val app = state.app
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                state.errorMessage != null -> ThemedText(
                    text = state.errorMessage.orEmpty(),
                    type = TextType.Body,
                    color = MaterialTheme.colorScheme.error
                )
                app != null -> {
                    AppSummaryCard(app, viewModel::loadIcon)
                    ThemedText(
                        text = "Consommation aujourd'hui",
                        type = TextType.Title
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.Bolt,
                        title = "Électricité estimée",
                        value = formatEnergy(app.energyKwh)
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.WaterDrop,
                        title = "Eau estimée",
                        value = String.format(Locale.FRANCE, "%.4f L", app.waterLiters)
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.Eco,
                        title = "Émissions de CO₂e",
                        value = formatMass(app.co2Kg)
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.Park,
                        title = "Temps d'utilisation",
                        value = formatDuration(app.foregroundTimeMs)
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.Bolt,
                        title = "Données réseau",
                        value = formatBytes(app.totalBytes)
                    )
                    ImpactDetailCard(
                        icon = Icons.Filled.Park,
                        title = "Absorption par un arbre",
                        value = String.format(Locale.FRANCE, "%.2f jours", app.treeDays)
                    )
                    ThemedText(
                        text = "Ces valeurs sont des estimations basées sur le temps d'utilisation et les données réseau.",
                        type = TextType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddLimit, modifier = Modifier.fillMaxWidth()) {
                        ThemedText("Ajouter une limite", type = TextType.Body, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun AppSummaryCard(
    app: AppImpactUi,
    loadIcon: suspend (String) -> android.graphics.drawable.Drawable?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(
                packageName = app.packageName,
                loadIcon = loadIcon,
                modifier = Modifier.size(52.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column {
                ThemedText(app.label, type = TextType.Subtitle)
                ThemedText(
                    text = String.format(Locale.FRANCE, "%.1f %% du CO₂ quotidien", app.share * 100),
                    type = TextType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ImpactDetailCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            ThemedText(title, modifier = Modifier.weight(1f), type = TextType.Body)
            ThemedText(value, type = TextType.Subtitle)
        }
    }
}

private fun formatEnergy(kwh: Double): String =
    if (kwh >= 0.001) String.format(Locale.FRANCE, "%.4f kWh", kwh)
    else String.format(Locale.FRANCE, "%.2f Wh", kwh * 1000)

private fun formatMass(kg: Double): String =
    if (kg >= 1.0) String.format(Locale.FRANCE, "%.2f kg CO₂e", kg)
    else String.format(Locale.FRANCE, "%.2f g CO₂e", kg * 1000)

private fun formatDuration(milliseconds: Long): String {
    val totalMinutes = milliseconds / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours} h ${minutes} min" else "${minutes} min"
}

private fun formatBytes(bytes: Long): String =
    when {
        bytes >= 1_000_000_000L -> String.format(Locale.FRANCE, "%.2f Go", bytes / 1_000_000_000.0)
        bytes >= 1_000_000L -> String.format(Locale.FRANCE, "%.1f Mo", bytes / 1_000_000.0)
        bytes >= 1_000L -> String.format(Locale.FRANCE, "%.1f Ko", bytes / 1_000.0)
        else -> "$bytes octets"
    }
