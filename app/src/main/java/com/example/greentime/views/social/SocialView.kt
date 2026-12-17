package com.example.greentime.views.social

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.greentime.domain.model.SocialProfile
import com.example.greentime.ui.theme.dark_green
import com.example.greentime.ui.theme.gray
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation
import java.util.Locale

private enum class RankingTab { Friends, Global }

@Composable
fun SocialView(
    modifier: Modifier = Modifier,
    viewModel: SocialViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAccountStatusChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(RankingTab.Friends) }
    var friendUsername by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.account, state.isLoading) {
        if (!state.isLoading) {
            onAccountStatusChanged(state.account != null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.account == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                    ThemedText("Connexion", type = TextType.Title)
                }
            } else {
                ThemedText("Amis & classement", type = TextType.Title)
            }

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.errorMessage?.let {
                ThemedText(it, type = TextType.Body, color = Color(0xFFBA1A1A))
            }
            state.infoMessage?.let {
                ThemedText(it, type = TextType.Body, color = dark_green)
            }

            val account = state.account
            if (account == null) {
                ThemedText("Connecte-toi pour accéder à l'espace social.", type = TextType.Body)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTab == RankingTab.Friends,
                        onClick = { selectedTab = RankingTab.Friends },
                        label = { ThemedText("Mes contacts", type = TextType.Body) }
                    )
                    FilterChip(
                        selected = selectedTab == RankingTab.Global,
                        onClick = { selectedTab = RankingTab.Global },
                        label = { ThemedText("Classement global", type = TextType.Body) }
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
                            label = { ThemedText("Nom d'utilisateur", type = TextType.Body) },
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
                            ThemedText("Ajouter", type = TextType.Body, color = Color.White)
                        }
                    }
                }

                val ranking = if (selectedTab == RankingTab.Friends) {
                    state.friendsRanking
                } else {
                    state.globalRanking
                }
                if (ranking.isEmpty() && !state.isLoading) {
                    ThemedText(
                        if (selectedTab == RankingTab.Friends) {
                            "Aucun contact à afficher aujourd'hui. Ajoutez un ami par son nom d'utilisateur."
                        } else {
                            "Aucun impact partagé aujourd'hui. Revenez plus tard pour voir le classement."
                        },
                        type = TextType.Body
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
                    ThemedText("Se déconnecter", type = TextType.Body)
                }
            }
        }

        if (state.account != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.Center
            ) {
                RiveAnimation(
                    resId = R.raw.sunglass,
                    modifier = Modifier.size(110.dp)
                )
            }
        }
    }
}

@Composable
fun SocialLoginView(
    modifier: Modifier = Modifier,
    viewModel: SocialViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAccountStatusChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isCreatingAccount by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.account, state.isLoading) {
        if (!state.isLoading) {
            onAccountStatusChanged(state.account != null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour"
                    )
                }
                ThemedText(
                    if (isCreatingAccount) "Créer un compte" else "Connexion",
                    type = TextType.Title
                )
            }

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.errorMessage?.let {
                ThemedText(it, type = TextType.Body, color = Color(0xFFBA1A1A))
            }
            state.infoMessage?.let {
                ThemedText(it, type = TextType.Body, color = dark_green)
            }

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
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.Center
        ) {
            RiveAnimation(
                resId = R.raw.fakebottom,
                modifier = Modifier.size(130.dp)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = dark_green.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemedText(
                if (isCreatingAccount) "Créer un compte" else "Se connecter",
                type = TextType.Subtitle
            )
            if (isCreatingAccount) {
                OutlinedTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { ThemedText("Nom d'utilisateur", type = TextType.Body) },
                    singleLine = true,
                    enabled = !isLoading
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                label = { ThemedText("Courriel", type = TextType.Body) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !isLoading
            )
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { ThemedText("Mot de passe", type = TextType.Body) },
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
                ThemedText(
                    if (isCreatingAccount) "Créer mon compte" else "Connexion",
                    type = TextType.Body,
                    color = Color.White
                )
            }
            TextButton(
                onClick = onModeChange,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = !isLoading
            ) {
                ThemedText(
                    if (isCreatingAccount) "J'ai déjà un compte" else "Créer un compte",
                    type = TextType.Body
                )
            }
        }
    }
}

@Composable
private fun RankingRow(profile: SocialProfile, rank: Int, isCurrentUser: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) dark_green.copy(alpha = 0.08f) else Color.White
        )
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
                ThemedText(
                    profile.username.firstOrNull()?.uppercase() ?: "?",
                    type = TextType.Subtitle,
                    color = dark_green
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                ThemedText(
                    "@${profile.username}${if (isCurrentUser) " (toi)" else ""}",
                    type = TextType.Subtitle
                )
                ThemedText(
                    "${formatNumber(profile.co2Kg * 1_000.0)} g CO₂e aujourd'hui",
                    type = TextType.Body,
                    color = gray
                )
            }
            ThemedText(
                if (rank == 1) "1er" else "${rank}e",
                type = TextType.Subtitle,
                color = if (rank == 1) dark_green else gray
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
        ThemedText("Amis & classement", type = TextType.Title)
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
