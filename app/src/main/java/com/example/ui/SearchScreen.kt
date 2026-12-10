package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.QuranAyah
import com.example.data.QuranSura
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafInk
import com.example.ui.theme.MushafPaper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController, viewModel: MainViewModel, surahId: Int? = null) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Pair<QuranSura, QuranAyah>>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val context = LocalContext.current

    suspend fun performSearch(text: String) {
        if (text.isBlank()) { results = emptyList(); hasSearched = false; return }
        hasSearched = true
        results = viewModel.searchQuran(text, surahId)
    }

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                title = { Text(if (surahId == null) "البحث في المصحف" else "البحث في سورة ${viewModel.getSura(surahId)?.name ?: ""}", color = MushafGold, fontWeight = FontWeight.Bold) },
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
            IslamicPaperFrame(Modifier.fillMaxWidth().padding(12.dp)) {
                Column {
                    Text(if (surahId == null) "ابحث في جميع آيات القرآن الكريم" else "ابحث داخل سورة ${viewModel.getSura(surahId)?.name ?: ""}", color = MushafGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            searchJob?.cancel()
                            searchJob = scope.launch { delay(400); performSearch(it) }
                        },
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = if (surahId == null) "حقل البحث في المصحف كاملاً" else "حقل البحث داخل السورة الحالية" },
                        placeholder = { Text("اكتب كلمة أو عبارة...") },
                        singleLine = true,
                        trailingIcon = {
                            if (query.isNotEmpty()) IconButton(onClick = {
                                query = ""; searchJob?.cancel(); results = emptyList(); hasSearched = false
                            }) { Icon(Icons.Default.Clear, contentDescription = "مسح") }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MushafGold,
                            focusedLabelColor = MushafGreen,
                            cursorColor = MushafGreen
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { searchJob?.cancel(); searchJob = scope.launch { performSearch(query) } },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MushafGreen, contentColor = MushafGold)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null)
                        Spacer(Modifier.width(7.dp))
                        Text("بحث")
                    }
                }
            }

            when {
                !hasSearched -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (surahId == null) "اكتب كلمة للبحث في المصحف كاملاً" else "اكتب كلمة للبحث داخل السورة الحالية", color = MushafGreen, textAlign = TextAlign.Center)
                }
                results.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لم يتم العثور على آيات مطابقة", color = MushafGreen, textAlign = TextAlign.Center)
                }
                else -> {
                    Text("تم العثور على ${convertNumberToArabic(results.size)} آية",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                        color = MushafGold, fontWeight = FontWeight.Bold)
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(results, key = { "ayah_${it.first.id}_${it.second.id}" }) { pair ->
                            IslamicPaperFrame(Modifier.fillMaxWidth().clickable {
                                navController.navigate("ayah_focus/${pair.first.id}/${pair.second.id}")
                            }) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("سورة ${pair.first.name} • الآية ${convertNumberToArabic(pair.second.id)}",
                                            color = MushafGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        IconButton(onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Ayah", pair.second.text))
                                            Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                                        }) { Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = MushafGreen) }
                                    }
                                    Text(
                                        buildHighlightedString(pair.second.text, query, MushafGold.copy(alpha = .35f)),
                                        color = MushafInk, fontSize = 22.sp, lineHeight = 39.sp, textAlign = TextAlign.Center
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


private fun buildHighlightedString(
    text: String,
    query: String,
    highlightColor: Color
) = buildAnnotatedString {
    if (query.isBlank()) {
        append(text)
        return@buildAnnotatedString
    }

    var start = 0
    while (start < text.length) {
        val index = text.indexOf(query, start, ignoreCase = true)
        if (index < 0) {
            append(text.substring(start))
            break
        }

        append(text.substring(start, index))
        pushStyle(SpanStyle(background = highlightColor))
        append(text.substring(index, index + query.length))
        pop()
        start = index + query.length
    }
}
