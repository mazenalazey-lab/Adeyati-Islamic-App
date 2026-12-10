package com.example.ui

import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafPaper
import com.example.ui.theme.MushafInk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BookmarkAdd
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
fun AyahFocusScreen(suraId: Int, ayahId: Int, navController: NavController, viewModel: MainViewModel) {
    val sura = viewModel.getSura(suraId)
    val ayah = sura?.ayas?.find { it.id == ayahId }
    val favoriteId = "ayah_${suraId}_${ayahId}"
    val isFavorite by viewModel.isFavorite(favoriteId).collectAsState(initial = false)

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                title = { Text("تدبر الآية", fontWeight = FontWeight.Bold) },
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
            modifier = Modifier.fillMaxSize().background(MushafPaper).padding(padding)
                .verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MushafGreen,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MushafGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(vertical = 14.dp, horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("القرآن الكريم", color = MushafGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("سورة ${sura?.name ?: ""}", color = MushafPaper, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("الآية ${convertNumberToArabic(ayahId)}", color = MushafGold, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(18.dp))

            Surface(
                color = Color(0xFFFFFCF4),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MushafGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("۞", color = MushafGold, fontSize = 25.sp)
                    Spacer(Modifier.height(12.dp))
                    if (ayah != null) {
                        val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()
                        TajweedAyahText(
                            text = ayah.text,
                            annotations = if (tajweedEnabled) viewModel.getTajweedAnnotations(suraId, ayahId) else emptyList(),
                            verseNumber = ayahId,
                            fontSize = viewModel.getReadingFontSize() + 5f,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text("تعذر العثور على نص الآية.", color = MushafInk, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("۞", color = MushafGold, fontSize = 25.sp)
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { viewModel.toggleFavorite(favoriteId, "ayah", isFavorite) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MushafGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MushafGreen)
                ) {
                    Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = MushafGold)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { viewModel.saveBookmark(suraId, ayahId, ayah?.page ?: 1) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MushafGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MushafGreen)
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = MushafGold)
                    Spacer(Modifier.width(6.dp))
                    Text("حفظ الموضع", fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { navController.navigate("quran_reader/$suraId/$ayahId") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MushafGreen, contentColor = MushafPaper)
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MushafGold)
                Spacer(Modifier.width(9.dp))
                Text("عرض الآية في المصحف")
            }
            TextButton(
                onClick = { navController.navigate("bookmarks") },
                colors = ButtonDefaults.textButtonColors(contentColor = MushafGreen)
            ) { Text("عرض العلامات والملاحظات") }
        }
    }
}
