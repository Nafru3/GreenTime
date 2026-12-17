package com.example.greentime.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.greentime.ui.theme.AccentMint
import com.example.greentime.ui.theme.BackgroundLight
import com.example.greentime.ui.theme.DarkBackground
import com.example.greentime.ui.theme.DarkSurfaceVariant
import com.example.greentime.ui.theme.background
import com.example.greentime.ui.theme.black
import com.example.greentime.ui.theme.dark_green
import com.example.greentime.ui.theme.gray
import com.example.greentime.ui.theme.light_gray


@Composable
fun PeriodTabBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val barBg = if (isDark) DarkBackground else BackgroundLight
    val unselectedBg = if (isDark) DarkSurfaceVariant else light_gray
    val selectedBg = if (isDark) AccentMint else dark_green
    val unselectedTextColor = if (isDark) Color(0xFFF0F4F1) else black
    val selectedTextColor = if (isDark) DarkBackground else Color.White

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(barBg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(
                            topStart = if (index == 0) 28.dp else 0.dp,
                            bottomStart = if (index == 0) 28.dp else 0.dp,
                            topEnd = if (index == options.lastIndex) 28.dp else 0.dp,
                            bottomEnd = if (index == options.lastIndex) 28.dp else 0.dp
                        )
                    )
                    .background(
                        if (index == selectedIndex)
                            selectedBg
                        else
                            unselectedBg
                    )
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                if (index == selectedIndex)
                    ThemedText(
                        text = label,
                        type = TextType.Body,
                        color = selectedTextColor
                    )
                else
                    ThemedText(
                        text = label,
                        type = TextType.Body,
                        color = unselectedTextColor
                    )
            }
        }
    }
}
