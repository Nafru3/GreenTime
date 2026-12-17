package com.example.greentime.views.limit

import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.greentime.ui.theme.BackgroundLight
import com.example.greentime.ui.theme.DarkBackground
import com.example.greentime.ui.theme.DarkSurface
import com.example.greentime.ui.theme.DarkSurfaceVariant
import com.example.greentime.ui.theme.SurfaceVariantLight
import com.example.greentime.ui.theme.TextSecondary
import com.example.greentime.data.local.AppLimitAccessibilityService
import com.example.greentime.domain.model.LimitType
import com.example.greentime.domain.model.LimitUnit
import com.example.greentime.ui.theme.dark_green
import com.example.greentime.ui.theme.green
import com.example.greentime.ui.theme.gray
import com.example.greentime.ui.theme.light_gray
import com.example.greentime.views.components.AppIcon
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LimitScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    viewModel: LimitViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isAccessibilityEnabled = remember { isAccessibilityServiceEnabled(context) }
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) DarkBackground else BackgroundLight
    val surfaceColor = if (isDark) DarkSurface else Color.White
    val surfaceVariantColor = if (isDark) DarkSurfaceVariant else SurfaceVariantLight
    val textVariantColor = if (isDark) Color(0xFFA3B8AC) else TextSecondary

    Scaffold(
        modifier = modifier,
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { ThemedText(text = "Contrôle des applications", type = TextType.Title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    scrolledContainerColor = bgColor
                )
            )
        },
        bottomBar = {
            Button(
                onClick = { viewModel.openAddModal() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = dark_green)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.size(8.dp))
                ThemedText("Ajouter une limite", type = TextType.Body, color = Color.White)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RiveAnimation(
                        resId = R.raw.bell,
                        modifier = Modifier.size(84.dp)
                    )
                    ThemedText(
                        text = "Fixe des limites pour certaines applis\net réduis automatiquement ta consommation.",
                        type = TextType.Body,
                        color = textVariantColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!isAccessibilityEnabled) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = surfaceVariantColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedText(
                                text = "Active le service d'accessibilité pour permettre le blocage.",
                                type = TextType.Body
                            )
                            Button(onClick = {
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }) {
                                ThemedText("Configurer le blocage", type = TextType.Caption, color = Color.White)
                            }
                        }
                    }
                }
            }

            if (state.limits.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedText(
                            text = "Aucune limite configurée.\nAppuie sur le bouton pour en ajouter une.",
                            type = TextType.Body
                        )
                    }
                }
            } else {
                items(state.limits, key = { it.id }) { limit ->
                    val isExceeded = limit.isEnabled && limit.id in state.exceededLimitIds
                    val isExpanded = limit.id in state.expandedLimitIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { viewModel.toggleLimitExpanded(limit.id) },
                                onDoubleClick = { viewModel.openEditModal(limit) },
                                onLongClick = { viewModel.openEditModal(limit) }
                            ),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = surfaceColor
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(
                                    packageName = limit.packageName,
                                    loadIcon = viewModel::loadIcon,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    ThemedText(limit.appName, type = TextType.Subtitle)
                                    ThemedText(
                                        text = limitSummary(limit),
                                        type = TextType.Caption,
                                        color = textVariantColor
                                    )
                                }
                                Switch(
                                    checked = limit.isEnabled,
                                    onCheckedChange = { viewModel.setLimitEnabled(limit.id, it) }
                                )
                            }
                            if (isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(surfaceVariantColor)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemedText(
                                        if (isExceeded) {
                                            "Tu as dépassé la limite aujourd'hui !"
                                        } else {
                                            "Que faire lorsque la limite est atteinte ?"
                                        },
                                        type = TextType.Body
                                    )
                                    LimitActionOption(
                                        title = "Notifier (recommandé)",
                                        icon = Icons.Filled.Notifications,
                                        selected = limit.type == LimitType.NOTIFY,
                                        onClick = {
                                            viewModel.updateLimitType(limit.id, LimitType.NOTIFY)
                                        }
                                    )
                                    LimitActionOption(
                                        title = "Bloquer l'accès",
                                        icon = Icons.Filled.Lock,
                                        selected = limit.type == LimitType.BLOCK,
                                        onClick = {
                                            viewModel.updateLimitType(limit.id, LimitType.BLOCK)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isAddModalOpen) {
            AlertDialog(
                onDismissRequest = { viewModel.closeAddModal() },
                title = {
                    ThemedText(
                        text = if (state.editingLimitId != null) "Modifier la limite" else "Ajouter une limite",
                        type = TextType.Title
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp)
                            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val selectedApp = state.selectedApp
                        if (selectedApp == null) {
                            ThemedText(
                                text = "Choisis l'application à encadrer",
                                type = TextType.Subtitle
                            )
                            OutlinedTextField(
                                value = state.appSearchQuery,
                                onValueChange = viewModel::setAppSearchQuery,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null
                                    )
                                },
                                placeholder = {
                                    ThemedText("Rechercher une application", type = TextType.Body)
                                }
                            )
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (state.selectableApps.isEmpty()) {
                                    item {
                                        ThemedText(
                                            text = if (state.appSearchQuery.isBlank()) {
                                                "Aucune application disponible."
                                            } else {
                                                "Aucune application trouvée."
                                            },
                                            modifier = Modifier.padding(12.dp),
                                            type = TextType.Body,
                                            color = gray
                                        )
                                    }
                                }
                                items(state.selectableApps, key = { it.packageName }) { app ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectApp(app) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = light_gray.copy(alpha = 0.6f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AppIcon(
                                                packageName = app.packageName,
                                                loadIcon = viewModel::loadIcon,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                            )
                                            Column {
                                                ThemedText(
                                                    app.label,
                                                    type = TextType.Body,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                ThemedText(
                                                    app.packageName,
                                                    type = TextType.Caption,
                                                    color = gray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(light_gray.copy(alpha = 0.55f))
                                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(
                                    packageName = selectedApp.packageName,
                                    loadIcon = viewModel::loadIcon,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                )
                                ThemedText(
                                    text = selectedApp.label,
                                    modifier = Modifier.weight(1f),
                                    type = TextType.Subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(onClick = viewModel::chooseAnotherApp) {
                                    ThemedText("Changer", type = TextType.Caption, color = dark_green)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemedText("Quand la limite est atteinte", type = TextType.Subtitle)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LimitChoiceCard(
                                        title = "M'avertir",
                                        description = "Recevoir une notification",
                                        icon = Icons.Filled.Notifications,
                                        selected = state.limitType == LimitType.NOTIFY,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setLimitType(LimitType.NOTIFY) }
                                    )
                                    LimitChoiceCard(
                                        title = "Bloquer",
                                        description = "Empêcher l'ouverture",
                                        icon = Icons.Filled.Lock,
                                        selected = state.limitType == LimitType.BLOCK,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setLimitType(LimitType.BLOCK) }
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemedText("Critère de la limite", type = TextType.Subtitle)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LimitChoiceCard(
                                        title = "Temps d'écran",
                                        description = "Heures par jour",
                                        icon = Icons.Filled.AccessTime,
                                        selected = state.limitUnit == LimitUnit.HOURS,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setLimitUnit(LimitUnit.HOURS) }
                                    )
                                    LimitChoiceCard(
                                        title = "Empreinte CO₂",
                                        description = "Grammes par jour",
                                        icon = Icons.Filled.Eco,
                                        selected = state.limitUnit == LimitUnit.GRAMS_CO2,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setLimitUnit(LimitUnit.GRAMS_CO2) }
                                    )
                                }
                            }

                            if (state.limitUnit == LimitUnit.HOURS) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = state.thresholdHoursInput,
                                        onValueChange = viewModel::setThresholdHours,
                                        modifier = Modifier.weight(1f),
                                        label = { ThemedText("Heures", type = TextType.Caption) },
                                        suffix = { ThemedText("h", type = TextType.Caption) },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number
                                        ),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = state.thresholdMinutesInput,
                                        onValueChange = viewModel::setThresholdMinutes,
                                        modifier = Modifier.weight(1f),
                                        label = { ThemedText("Minutes", type = TextType.Caption) },
                                        suffix = { ThemedText("min", type = TextType.Caption) },
                                        supportingText = {
                                            if (state.thresholdMinutesInput.toIntOrNull()
                                                    ?.let { it > 59 } == true
                                            ) {
                                                ThemedText(
                                                    "Maximum : 59",
                                                    type = TextType.Caption,
                                                    color = Color(0xFFBA1A1A)
                                                )
                                            }
                                        },
                                        isError = state.thresholdMinutesInput.toIntOrNull()
                                            ?.let { it > 59 } == true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number
                                        ),
                                        singleLine = true
                                    )
                                }
                                ThemedText(
                                    "Temps maximum d'utilisation par jour.",
                                    type = TextType.Caption,
                                    color = gray
                                )
                            } else {
                                OutlinedTextField(
                                    value = state.thresholdInput,
                                    onValueChange = viewModel::setThreshold,
                                    label = {
                                        ThemedText("Limite quotidienne", type = TextType.Caption)
                                    },
                                    supportingText = {
                                        ThemedText(
                                            "Émissions maximales estimées par jour.",
                                            type = TextType.Caption,
                                            color = gray
                                        )
                                    },
                                    trailingIcon = {
                                        ThemedText(
                                            "g CO₂ / jour",
                                            type = TextType.Caption,
                                            color = gray
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    if (state.selectedApp != null) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }
                                viewModel.saveLimit()
                            },
                            enabled = state.isThresholdValid,
                            colors = ButtonDefaults.buttonColors(containerColor = dark_green)
                        ) {
                            ThemedText("Enregistrer", type = TextType.Caption, color = Color.White)
                        }
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.editingLimitId?.let { editingLimitId ->
                            Button(
                                onClick = {
                                    viewModel.deleteLimit(editingLimitId)
                                    viewModel.closeAddModal()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A))
                            ) {
                                ThemedText("Supprimer", type = TextType.Caption, color = Color.White)
                            }
                        }
                        Button(
                            onClick = { viewModel.closeAddModal() },
                            colors = ButtonDefaults.buttonColors(containerColor = green)
                        ) {
                            ThemedText("Annuler", type = TextType.Caption, color = Color.White)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun LimitActionOption(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = dark_green,
            modifier = Modifier.size(20.dp)
        )
        ThemedText(
            title,
            type = TextType.Caption,
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp)
        )
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun LimitChoiceCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            light_gray.copy(alpha = 0.65f)
        } else {
            light_gray.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) dark_green else light_gray
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) dark_green else gray,
                    modifier = Modifier.size(20.dp)
                )
                RadioButton(selected = selected, onClick = onClick)
            }
            ThemedText(
                title,
                type = TextType.Body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ThemedText(
                description,
                type = TextType.Caption,
                color = gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun limitSummary(limit: com.example.greentime.domain.model.AppLimit): String {
    val value = if (limit.thresholdValue % 1f == 0f) {
        limit.thresholdValue.toInt().toString()
    } else {
        limit.thresholdValue.toString()
    }
    return if (limit.thresholdUnit == LimitUnit.HOURS) {
        "Limite : $value h / jour"
    } else {
        "Limite : $value g de CO₂ / jour"
    }
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    val componentName = "${context.packageName}/${AppLimitAccessibilityService::class.java.name}"
    return enabledServices.split(':').any {
        it.equals(componentName, ignoreCase = true) ||
            it.endsWith("/${AppLimitAccessibilityService::class.java.name}")
    }
}
