package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreenDeep
import com.example.ui.theme.MushafPaper

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(MushafGreenDeep, androidx.compose.ui.graphics.Color(0xFF001A14)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(24.dp).fillMaxWidth()
                .border(1.5.dp, MushafGold, RoundedCornerShape(26.dp))
                .padding(vertical = 38.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("۞", color = MushafGold, fontSize = 58.sp)
            Text("المسلم", color = MushafGold, fontSize = 43.sp, fontWeight = FontWeight.Bold)
            Text(
                "القرآن الكريم والأدعية",
                color = MushafPaper,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(color = MushafGold, strokeWidth = 2.dp)
        }
    }
}
