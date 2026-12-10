package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.QuranSura
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafPaper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranIndexScreen(navController: NavController, viewModel: MainViewModel) {
    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                title = { Text("فهرس القرآن الكريم", color = MushafGold, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = MushafGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            IslamicGreenPanel(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("۞  فهرس السور  ۞", color = MushafGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("١١٤ سورة من القرآن الكريم", color = MushafPaper, fontSize = 13.sp)
                }
            }
            SurahList(
                suras = viewModel.quranSuras,
                onSurahClick = { navController.navigate("quran_reader/$it/1") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SurahList(suras: List<QuranSura>, onSurahClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items(suras, key = { it.id }) { sura -> SurahListItem(sura) { onSurahClick(sura.id) } }
    }
}

@Composable
fun SurahListItem(sura: QuranSura, onClick: () -> Unit) {
    val typeArabic = if (sura.type.equals("Meccan", true)) "مكية" else "مدنية"
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        border = BorderStroke(1.dp, MushafGold.copy(alpha = .8f)),
        colors = CardDefaults.cardColors(containerColor = MushafPaper)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).background(MushafGreen, CircleShape), contentAlignment = Alignment.Center) {
                Text(convertNumberToArabic(sura.id), color = MushafGold, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("سورة ${sura.name}", color = MushafGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("$typeArabic  •  ${convertNumberToArabic(sura.totalAyas)} آية",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MushafGold)
        }
    }
}
