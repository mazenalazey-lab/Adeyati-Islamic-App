package com.example.ui

import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafPaper
import com.example.ui.theme.MushafInk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(navController: NavController, viewModel: MainViewModel) {
    val favorites by viewModel.favorites.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                title = { Text("المفضلة", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafGreen,
                    titleContentColor = MushafPaper,
                    navigationIconContentColor = MushafGold
                )
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().background(MushafPaper).padding(padding)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("محفوظاتك المختارة", color = MushafGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("${favorites.size} عنصر محفوظ", color = MushafInk.copy(alpha = .65f), fontSize = 12.sp)
                }
                Icon(Icons.Default.Favorite, contentDescription = null, tint = MushafGold, modifier = Modifier.size(28.dp))
            }

            if (favorites.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(22.dp))
                            .padding(26.dp)
                    ) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = MushafGold, modifier = Modifier.size(54.dp))
                        Spacer(Modifier.height(14.dp))
                        Text("قائمة المفضلة فارغة", color = MushafGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "أضف الآيات والأدعية التي تريد الرجوع إليها لاحقاً باستخدام علامة القلب.",
                            color = MushafInk.copy(alpha = .75f), textAlign = TextAlign.Center, lineHeight = 22.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites, key = { "${it.type}_${it.id}" }) { fav ->
                        when (fav.type) {
                            "quranic_dua", "prophet_dua" -> {
                                val dua = viewModel.buildUiDua(fav.id)
                                if (dua != null) DuaCard(dua, navController, viewModel)
                            }
                            "ayah" -> {
                                val parts = fav.id.split("_")
                                if (parts.size == 3) {
                                    val suraId = parts[1].toIntOrNull()
                                    val ayahId = parts[2].toIntOrNull()
                                    if (suraId != null && ayahId != null) {
                                        val sura = viewModel.getSura(suraId)
                                        val ayah = sura?.ayas?.find { it.id == ayahId }
                                        if (sura != null && ayah != null) {
                                            Card(
                                                modifier = Modifier.fillMaxWidth().clickable {
                                                    navController.navigate("ayah_focus/$suraId/$ayahId")
                                                },
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, MushafGold.copy(alpha = .75f)),
                                                colors = CardDefaults.cardColors(containerColor = Color.White)
                                            ) {
                                                Column(Modifier.padding(16.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text("آية من القرآن الكريم", color = MushafGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MushafGreen)
                                                    }
                                                    Spacer(Modifier.height(10.dp))
                                                    Text(ayah.text, color = MushafInk, fontSize = 23.sp, lineHeight = 39.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                                    Spacer(Modifier.height(10.dp))
                                                    Text(
                                                        "سورة ${sura.name}  •  الآية ${convertNumberToArabic(ayahId)}",
                                                        color = MushafGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
