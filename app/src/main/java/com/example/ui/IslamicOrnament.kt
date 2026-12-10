package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafPaper
import com.example.ui.theme.MushafPaperShade

/**
 * Reusable layered frame for parchment-style content.
 * Decorative geometry is drawn as Compose shapes, not a flattened screenshot,
 * so the content remains accessible, selectable and responsive.
 */
@Composable
fun IslamicPaperFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(MushafPaper, MushafPaperShade, MushafPaper)),
                RoundedCornerShape(22.dp)
            )
            .border(BorderStroke(2.dp, MushafGold), RoundedCornerShape(22.dp))
            .padding(5.dp)
            .border(BorderStroke(0.8.dp, MushafGold.copy(alpha = 0.8f)), RoundedCornerShape(18.dp))
            .padding(9.dp),
        content = content
    )
}

@Composable
fun IslamicGreenPanel(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B4939), Color(0xFF032B22), Color(0xFF0A3C30))
                ),
                RoundedCornerShape(20.dp)
            )
            .border(1.5.dp, MushafGold, RoundedCornerShape(20.dp))
            .padding(2.dp)
            .border(0.7.dp, MushafGold.copy(alpha = 0.55f), RoundedCornerShape(17.dp))
            .padding(12.dp),
        content = content
    )
}
