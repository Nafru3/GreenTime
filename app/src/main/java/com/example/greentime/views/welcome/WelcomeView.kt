package com.example.greentime.views.welcome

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation

private val RichDarkGreen = Color(0xFF143822)
private val CardGreen = Color(0xFF1E5232)
private val AccentMint = Color(0xFF80E2A3)
private val BadgeBackground = Color(0xFF1B5E3A)
private val TextMuted = Color(0xFFC8E6D0)

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = hiltViewModel(),
    onContinueClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = RichDarkGreen
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Fond dégradé vert lumineux en haut
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2E7D4F).copy(alpha = 0.6f),
                                RichDarkGreen
                            )
                        )
                    )
            )

            // Halo lumineux vert menthe en haut à droite
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, end = 10.dp)
                    .size(180.dp)
                    .align(Alignment.TopEnd)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AccentMint.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Badge d'éco-responsabilité
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BadgeBackground,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = AccentMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Numérique Responsable",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentMint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Titre principal mis en avant en gros
                Text(
                    text = "BIENVENUE SUR",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "GreenTime",
                    style = MaterialTheme.typography.displayMedium,
                    color = AccentMint,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Mesurez, réduisez et maîtrisez l'empreinte carbone de vos applications au quotidien.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Carte centrale de l'animation Rive sur fond vert foncé
//                Card(
//                    shape = RoundedCornerShape(32.dp),
//                    colors = CardDefaults.cardColors(
//                        containerColor = CardGreen
//                    ),
//                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
//                    modifier = Modifier.padding(vertical = 8.dp)
//                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RiveAnimation(
                            resId = R.raw.hi,
                            modifier = Modifier.size(240.dp)
                        )
                   // }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bouton d'action lumineux
                Button(
                    onClick = onContinueClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMint)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Commencer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RichDarkGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = RichDarkGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
