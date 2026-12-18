package com.example.greentime.views.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import com.example.greentime.views.components.TextType
import com.example.greentime.views.components.ThemedText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.greentime.R
import com.example.greentime.views.components.RiveAnimation

private val WelcomeGreen = Color(0xFF0D684F)
private val WelcomeDarkGreen = Color(0xFF104B3E)
private val WelcomeText = Color(0xFF52685F)

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit = {},
    onContinueClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.background_login),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = null,
                    tint = WelcomeGreen,
                    modifier = Modifier.size(44.dp)
                )
                Column {
                    ThemedText(
                        text = "GreenTime",
                        type = TextType.Title,
                        color = WelcomeDarkGreen
                    )
                    ThemedText(
                        text = "Chaque clic compte 🌱",
                        type = TextType.Subtitle,
                        color = WelcomeGreen
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                RiveAnimation(
                    resId = R.raw.hi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(300.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            ThemedText(
                text = "Ensemble pour\nune planète plus verte",
                type = TextType.Title,
                color = WelcomeDarkGreen,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            ThemedText(
                text = "Suis ta consommation numérique,\nréduis ton empreinte carbone et découvre\ndes solutions plus durables.",
                type = TextType.Body,
                color = WelcomeText,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WelcomeGreen)
            ) {
                ThemedText(
                    text = "Se connecter   →",
                    type = TextType.Subtitle,
                    color = Color.White
                )
            }
            TextButton(
                onClick = onContinueClick,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                ThemedText(
                    text = "Continuer sans compte",
                    type = TextType.Body,
                    color = WelcomeGreen
                )
            }
            }
        }
    }
}
