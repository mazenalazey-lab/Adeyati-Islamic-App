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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaListScreen(title: String, duas: List<UiDua>, navController: NavController, viewModel: MainViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.secondary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val groupedDuas = duas.groupBy { it.subtitle }
            groupedDuas.forEach { (subtitle, duaList) ->
                if (subtitle != null) {
                    item(key = "header_$subtitle") {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                }
                items(duaList, key = { it.id }) { dua ->
                    DuaCard(dua, navController, viewModel, showSubtitle = false)
                }
            }
        }
    }
}

@Composable
fun DuaCard(dua: UiDua, navController: NavController, viewModel: MainViewModel, showSubtitle: Boolean = true) {
    val context = LocalContext.current
    val isFavorite by viewModel.isFavorite(dua.id).collectAsState(initial = false)
    val gold = MaterialTheme.colorScheme.secondary
    val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, gold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (showSubtitle && dua.subtitle != null) {
                Text(dua.subtitle, color = gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
            }
            Text(dua.title, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = gold)
            Spacer(Modifier.height(12.dp))

            // Render every referenced ayah separately so its verse number and tajweed remain visible.
            dua.ayahReferences.forEach { ref ->
                val ayahText = viewModel.getAyahText(ref.surahNumber, ref.ayahNumber)
                if (ayahText.isNotBlank()) {
                    TajweedAyahText(
                        text = ayahText,
                        annotations = if (tajweedEnabled) viewModel.getTajweedAnnotations(ref.surahNumber, ref.ayahNumber) else emptyList(),
                        verseNumber = ref.ayahNumber,
                        fontSize = 22f,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            val first = dua.ayahReferences.firstOrNull()
            val last = dua.ayahReferences.lastOrNull()
            val sura = first?.let { viewModel.getSura(it.surahNumber) }
            val refText = when {
                first == null -> ""
                first == last -> "سورة ${sura?.name.orEmpty()} • الآية ${convertNumberToArabic(first.ayahNumber)}"
                else -> "سورة ${sura?.name.orEmpty()} • الآيات ${convertNumberToArabic(first.ayahNumber)}–${convertNumberToArabic(last?.ayahNumber ?: first.ayahNumber)}"
            }
            Text(refText, fontSize = 12.sp, color = gold, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text(dua.meaning, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    DuaRoundIconButton("نسخ", onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Dua", dua.quranText))
                        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = gold)
                    }
                    DuaRoundIconButton(if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة", onClick = {
                        val type = if (dua.subtitle != null) "prophet_dua" else "quranic_dua"
                        viewModel.toggleFavorite(dua.id, type, isFavorite)
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) gold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Button(
                    onClick = {
                        first?.let { navController.navigate("ayah_focus/${it.surahNumber}/${it.ayahNumber}") }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = gold)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("الذهاب للآية")
                }
            }
        }
    }
}

@Composable
private fun DuaRoundIconButton(
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp).semantics { contentDescription = description },
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f))
        ) {
            Box(contentAlignment = Alignment.Center) { content() }
        }
    }
}
