package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.UiDua
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafInk
import com.example.ui.theme.MushafPaper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaListScreen(title: String, duas: List<UiDua>, navController: NavController, viewModel: MainViewModel) {
    Scaffold(containerColor = MushafPaper, topBar = {
        TopAppBar(title = { Text(title, color = MushafGold, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = MushafGold)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(13.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)) {
            val grouped = duas.groupBy { it.subtitle }
            grouped.forEach { (subtitle, list) ->
                if (subtitle != null) item(key = "header_$subtitle") {
                    IslamicGreenPanel(Modifier.fillMaxWidth()) {
                        Text(subtitle, color = MushafGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                items(list, key = { it.id }) { DuaCard(it, navController, viewModel, showSubtitle = false) }
            }
        }
    }
}

@Composable
fun DuaCard(dua: UiDua, navController: NavController, viewModel: MainViewModel, showSubtitle: Boolean = true) {
    val context = LocalContext.current
    val isFavorite by viewModel.isFavorite(dua.id).collectAsState(initial = false)
    val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()
    IslamicPaperFrame(Modifier.fillMaxWidth()) {
        Column {
            if (showSubtitle && dua.subtitle != null) {
                Text(dua.subtitle, color = MushafGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }
            Text(dua.title, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MushafGreen)
            Spacer(Modifier.height(10.dp))
            dua.ayahReferences.forEach { ref ->
                val text = viewModel.getAyahText(ref.surahNumber, ref.ayahNumber)
                if (text.isNotBlank()) TajweedAyahText(
                    text = text,
                    annotations = if (tajweedEnabled) viewModel.getTajweedAnnotations(ref.surahNumber, ref.ayahNumber) else emptyList(),
                    verseNumber = ref.ayahNumber, fontSize = 22f, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
            }
            val first = dua.ayahReferences.firstOrNull()
            val last = dua.ayahReferences.lastOrNull()
            val sura = first?.let { viewModel.getSura(it.surahNumber) }
            val refText = when {
                first == null -> ""
                first == last -> "سورة ${sura?.name.orEmpty()} • الآية ${convertNumberToArabic(first.ayahNumber)}"
                else -> "سورة ${sura?.name.orEmpty()} • الآيات ${convertNumberToArabic(first.ayahNumber)}–${convertNumberToArabic(last?.ayahNumber ?: first.ayahNumber)}"
            }
            Text(refText, fontSize = 12.sp, color = MushafGold, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(7.dp))
            Text(dua.meaning, fontSize = 14.sp, color = MushafGreen, lineHeight = 23.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Dua", dua.quranText))
                        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.semantics { contentDescription = "نسخ الدعاء" }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MushafGreen)
                    }
                    IconButton(onClick = {
                        val type = if (dua.subtitle != null) "prophet_dua" else "quranic_dua"
                        viewModel.toggleFavorite(dua.id, type, isFavorite)
                    }, modifier = Modifier.semantics { contentDescription = "المفضلة" }) {
                        Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null, tint = if (isFavorite) MushafGold else MushafGreen)
                    }
                }
                Button(onClick = { first?.let { navController.navigate("ayah_focus/${it.surahNumber}/${it.ayahNumber}") } },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MushafGreen, contentColor = MushafGold)) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("الذهاب للآية")
                }
            }
        }
    }
}
