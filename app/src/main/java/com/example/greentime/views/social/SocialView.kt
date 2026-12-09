package com.example.greentime.views.social

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.greentime.domain.model.SocialProfile
import com.example.greentime.ui.theme.dark_green
import java.util.Locale

private enum class RankingTab { Friends, Global }

@Composable
fun SocialView(
    modifier: Modifier = Modifier,
    viewModel: SocialViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(RankingTab.Friends) }
    var isCreatingAccount by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var friendUsername by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Amis & classement", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        state.infoMessage?.let {
            Text(it, color = dark_green, style = MaterialTheme.typography.bodyMedium)
        }

        ImpactSummary(state)

        val account = state.account
        if (account == null) {
            AccountForm(
                isCreatingAccount = isCreatingAccount,
                username = username,
                onUsernameChange = { username = it },
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                onSubmit = {
                    if (isCreatingAccount) viewModel.createAccount(email, password, username)
                    else viewModel.signIn(email, password)
                },
                onModeChange = { isCreatingAccount = !isCreatingAccount },
                isLoading = state.isLoading
            )
        } else {
            Text(
                "Connecté en tant que @${account.username}",
                style = MaterialTheme.typography.bodyMedium,
                color = dark_green
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == RankingTab.Friends,
                    onClick = { selectedTab = RankingTab.Friends },
                    label = { Text("Mes contacts") }
                )
                FilterChip(
                    selected = selectedTab == RankingTab.Global,
                    onClick = { selectedTab = RankingTab.Global },
                    label = { Text("Classement global") }
                )
            }

            if (selectedTab == RankingTab.Friends) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = friendUsername,
                        onValueChange = { friendUsername = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Nom d'utilisateur") },
                        singleLine = true,
                        enabled = !state.isLoading
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.addFriend(friendUsername)
                            friendUsername = ""
                        },
                        enabled = friendUsername.isNotBlank() && !state.isLoading
                    ) {
                        Text("Ajouter")
                    }
                }
            }

            val ranking = if (selectedTab == RankingTab.Friends) {
                state.friendsRanking
            } else {
                state.globalRanking
            }
            if (ranking.isEmpty() && !state.isLoading) {
                Text(
                    if (selectedTab == RankingTab.Friends) {
                        "Aucun contact à afficher aujourd'hui. Ajoutez un ami par son nom d'utilisateur."
                    } else {
                        "Aucun impact partagé aujourd'hui. Revenez plus tard pour voir le classement."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                ranking.forEachIndexed { index, profile ->
                    RankingRow(
                        profile = profile,
                        rank = index + 1,
                        isCurrentUser = profile.uid == account.uid
                    )
                }
            }

            OutlinedButton(
                onClick = viewModel::signOut,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Se déconnecter")
            }
        }
    }
}

@Composable
private fun ImpactSummary(state: SocialUiState) {
    val impact = state.todayImpact
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Ton impact aujourd'hui", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "${formatNumber(impact.co2Kg)} kg CO₂e",
                style = MaterialTheme.typography.headlineSmall,
                color = dark_green,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${formatNumber(impact.waterLiters)} L d'eau  ·  ${formatNumber(impact.energyKwh)} kWh",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "${formatNumber(impact.treeDays)} jours-arbre nécessaires pour absorber ce CO₂",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AccountForm(
    isCreatingAccount: Boolean,
    username: String,
    onUsernameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onModeChange: () -> Unit,
    isLoading: Boolean
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (isCreatingAccount) "Créer un compte" else "Se connecter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (isCreatingAccount) {
                OutlinedTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nom d'utilisateur") },
                    singleLine = true,
                    enabled = !isLoading
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Courriel") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !isLoading
            )
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mot de passe") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !isLoading
            )
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank() &&
                    (!isCreatingAccount || username.isNotBlank())
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (isCreatingAccount) "Créer mon compte" else "Connexion")
            }
            TextButton(
                onClick = onModeChange,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = !isLoading
            ) {
                Text(
                    if (isCreatingAccount) "J'ai déjà un compte" else "Créer un compte"
                )
            }
        }
    }
}

@Composable
private fun RankingRow(profile: SocialProfile, rank: Int, isCurrentUser: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(dark_green.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    profile.username.firstOrNull()?.uppercase() ?: "?",
                    color = dark_green,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    "@${profile.username}${if (isCurrentUser) " (toi)" else ""}",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${formatNumber(profile.co2Kg)} kg CO₂e aujourd'hui",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                if (rank == 1) "1er" else "${rank}e",
                color = if (rank == 1) dark_green else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatNumber(value: Double): String =
    String.format(Locale.FRANCE, "%.1f", value)

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SocialViewPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Amis & classement", style = MaterialTheme.typography.headlineSmall)
        ImpactSummary(SocialUiState())
        AccountForm(
            isCreatingAccount = false,
            username = "",
            onUsernameChange = {},
            email = "",
            onEmailChange = {},
            password = "",
            onPasswordChange = {},
            onSubmit = {},
            onModeChange = {},
            isLoading = false
        )
    }
}
