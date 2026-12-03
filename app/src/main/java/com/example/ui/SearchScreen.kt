package com.example.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Color

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController, viewModel: MainViewModel) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Pair<QuranSura, QuranAyah>>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val context = LocalContext.current

    suspend fun performSearch(text: String) {
        if (text.isBlank()) {
            results = emptyList()
            hasSearched = false
            return
        }
        hasSearched = true
        results = viewModel.searchQuran(text)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("البحث في القرآن") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.navigateUp() },
                        modifier = Modifier.semantics { contentDescription = "رجوع" }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { 
                        query = it 
                        searchJob?.cancel()
                        searchJob = coroutineScope.launch {
                            delay(400)
                            performSearch(it)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "حقل إدخال كلمة البحث في القرآن" },
                    placeholder = { Text("اكتب كلمة للبحث في القرآن...") },
                    singleLine = true,
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { 
                                    query = "" 
                                    searchJob?.cancel()
                                    searchJob = coroutineScope.launch {
                                        performSearch("")
                                    }
                                },
                                modifier = Modifier.semantics { contentDescription = "مسح البحث" }
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { 
                        searchJob?.cancel()
                        searchJob = coroutineScope.launch {
                            performSearch(query)
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)
                        .padding(4.dp)
                        .semantics { contentDescription = "زر تنفيذ البحث" }
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }

            if (!hasSearched) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "اكتب كلمة للبحث في آيات القرآن الكريم",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "لم يتم العثور على آيات مطابقة",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Text(
                    text = "تم العثور على ${results.size} آية",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { "ayah_${it.first.id}_${it.second.id}" }) { pair ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    onClickLabel = "فتح سورة ${pair.first.name} الآية ${pair.second.id}"
                                ) { 
                                    navController.navigate("ayah_focus/${pair.first.id}/${pair.second.id}") 
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "سورة ${pair.first.name} — الآية ${pair.second.id}", 
                                        color = MaterialTheme.colorScheme.secondary, 
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row {
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("Ayah text", "${pair.second.text} [سورة ${pair.first.name}: ${pair.second.id}]")
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.semantics { contentDescription = "نسخ نص الآية" }
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = buildHighlightedString(
                                        originalText = pair.second.text, 
                                        query = query, 
                                        highlightColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    lineHeight = 32.sp,
                                    modifier = Modifier.semantics { contentDescription = "النص القرآني: ${pair.second.text}" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


fun buildHighlightedString(originalText: String, query: String, highlightColor: Color): AnnotatedString {
    val normalizedQuery = normalizeArabicText(query)
    if (normalizedQuery.isBlank()) return AnnotatedString(originalText)

    val indexMap = mutableListOf<Int>()
    for (i in originalText.indices) {
        val norm = normalizeArabicText(originalText[i].toString())
        if (norm.isNotEmpty()) {
            indexMap.add(i)
        }
    }
    
    val normalizedText = originalText.map { normalizeArabicText(it.toString()) }.joinToString("")
    
    val matches = mutableListOf<IntRange>()
    var startIndex = 0
    while (true) {
        val matchIndex = normalizedText.indexOf(normalizedQuery, startIndex)
        if (matchIndex == -1) break
        matches.add(matchIndex until (matchIndex + normalizedQuery.length))
        startIndex = matchIndex + normalizedQuery.length
    }

    return buildAnnotatedString {
        var currentOriginalIndex = 0
        for (match in matches) {
            val startOriginal = if (match.first < indexMap.size) indexMap[match.first] else originalText.length
            val endOriginal = if (match.last + 1 < indexMap.size) indexMap[match.last + 1] else originalText.length
            
            if (startOriginal > currentOriginalIndex) {
                append(originalText.substring(currentOriginalIndex, startOriginal))
            }
            
            withStyle(SpanStyle(background = highlightColor)) {
                append(originalText.substring(startOriginal, endOriginal))
            }
            currentOriginalIndex = endOriginal
        }
        if (currentOriginalIndex < originalText.length) {
            append(originalText.substring(currentOriginalIndex))
        }
    }
}
