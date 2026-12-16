package com.example.greentime.views.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.greentime.views.components.ItemApplication
import com.example.greentime.views.components.PeriodTabBar
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.scroll.rememberChartScrollSpec
import com.patrykandpatrick.vico.compose.component.lineComponent
import com.patrykandpatrick.vico.compose.component.textComponent
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.entryModelOf
import java.util.Locale

private val GreenDark = Color(0xFF1B5E3A)
private val GreenMid = Color(0xFF2E7D4F)
private val MintGreen = Color(0xFFA8E0BA)

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    onAppClick: (String) -> Unit = {},
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedIndex by rememberUpdatedState(state.selectedIndex)
    var hasLoadedOnce by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val days = when (selectedIndex) {
                    0 -> 7
                    1 -> 30
                    2 -> 180
                    else -> 7
                }
                if (hasLoadedOnce) viewModel.loadStats(days)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadStats(7)
        hasLoadedOnce = true
    }

    val options = listOf("7 jours", "30 jours", "6 mois")

    val chartData = if (state.dailyCo2List.isNotEmpty()) state.dailyCo2List else listOf(0f)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ThemedText("Statistiques", type = TextType.Title)
            }

            item {
                PeriodTabBar(
                    options = options,
                    selectedIndex = state.selectedIndex,
                    onSelect = { index ->
                        viewModel.setSelectedIndex(index)
                    }
                )
            }

            if (state.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GreenDark)
                    }
                }
            } else {
                state.errorMessage?.let { message ->
                    item {
                        ThemedText(
                            text = message,
                            type = TextType.Body,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(GreenDark, GreenMid)))
                                .padding(20.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column {
                                    ThemedText(
                                        text = "Émission de CO2",
                                        type = TextType.Subtitle,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val (valStr, unitStr) = formatMass(state.totalCo2Kg)
                                    ThemedText(
                                        text = "$valStr $unitStr",
                                        type = TextType.Title,
                                        color = Color.White
                                    )
                                }

                                val startAxisFormatter = AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
                                    "${value.toInt()} g"
                                }
                                val bottomAxisFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
                                    state.chartLabels.getOrNull(value.toInt()) ?: ""
                                }

                                Chart(
                                    chart = columnChart(
                                        columns = listOf(
                                            lineComponent(
                                                color = MintGreen,
                                                thickness = if (state.selectedIndex == 0) 22.dp else if (state.selectedIndex == 1) 14.dp else 8.dp,
                                                shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                            )
                                        )
                                    ),
                                    model = entryModelOf(*chartData.toTypedArray()),
                                    startAxis = rememberStartAxis(
                                        label = textComponent(color = Color.White.copy(alpha = 0.85f)),
                                        axis = lineComponent(color = Color.White.copy(alpha = 0.2f), thickness = 2.dp),
                                        tick = null,
                                        guideline = null,
                                        valueFormatter = startAxisFormatter
                                    ),
                                    bottomAxis = rememberBottomAxis(
                                        label = textComponent(color = Color.White.copy(alpha = 0.85f)),
                                        axis = lineComponent(color = Color.White.copy(alpha = 0.2f), thickness = 2.dp),
                                        tick = null,
                                        guideline = null,
                                        valueFormatter = bottomAxisFormatter
                                    ),
                                    chartScrollSpec = rememberChartScrollSpec(isScrollEnabled = false),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    ThemedText(text = "Utilisation des Applications", type = TextType.Subtitle)
                }

                items(state.appStats) { appStat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) {
                                onAppClick(appStat.packageName)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        ItemApplication(
                            name = appStat.label,
                            packageName = appStat.packageName,
                            valuePercent = appStat.percent,
                            valueCarbon = appStat.co2Kg,
                            loadIcon = viewModel::loadIcon,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatScreen(
    modifier: Modifier = Modifier,
    onAppClick: (String) -> Unit = {},
    viewModel: StatsViewModel = hiltViewModel()
) {
    StatsScreen(modifier = modifier, onAppClick = onAppClick, viewModel = viewModel)
}

private fun formatMass(kg: Double): Pair<String, String> =
    if (kg >= 1.0) String.format(Locale.getDefault(), "%.1f", kg) to "kg"
    else String.format(Locale.getDefault(), "%.0f", kg * 1000) to "g"
