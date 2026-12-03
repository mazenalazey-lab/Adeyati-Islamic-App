package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(suraId: Int, ayahId: Int, navController: NavController, viewModel: MainViewModel) {
    val fontSize by viewModel.readingFontSize.collectAsState()
    val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()
    
    val initialPage = remember(suraId, ayahId) {
        val sura = viewModel.quranSuras.find { it.id == suraId }
        val ayah = sura?.ayas?.find { it.id == ayahId }
        (ayah?.page ?: 1) - 1 // 0-indexed for Pager
    }
    
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 604 })
    
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("صفحة ${pagerState.currentPage + 1}") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    actions = {
                        IconButton(onClick = { if (fontSize < 42f) viewModel.saveReadingFontSize(fontSize + 2f) }) {
                            Icon(Icons.Default.Add, contentDescription = "تكبير الخط")
                        }
                        IconButton(onClick = { if (fontSize > 16f) viewModel.saveReadingFontSize(fontSize - 2f) }) {
                            Icon(Icons.Default.Remove, contentDescription = "تصغير الخط")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { padding ->
            LaunchedEffect(pagerState.currentPage) {
                val pageNumber = pagerState.currentPage + 1
                val ayahsOnPage = viewModel.getAyahsByPage(pageNumber)
                val firstAyah = ayahsOnPage.firstOrNull()
                if (firstAyah != null) {
                    viewModel.saveLastRead(firstAyah.first.id, firstAyah.second.id, pageNumber)
                }
            }
            
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.surface),
                reverseLayout = false
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                val ayahsOnPage = remember(pageNumber) { viewModel.getAyahsByPage(pageNumber) }
                
                MushafPage(
                    ayahsOnPage = ayahsOnPage,
                    fontSize = fontSize,
                    highlightSuraId = highlightSuraId(suraId, pagerState.currentPage, initialPage),
                    highlightAyahId = highlightAyahId(ayahId, pagerState.currentPage, initialPage),
                    tajweedProvider = viewModel::getTajweedAnnotations,
                    tajweedEnabled = tajweedEnabled
                )
            }
        }
    }
}

fun highlightSuraId(suraId: Int, currentPage: Int, initialPage: Int): Int {
    return if (currentPage == initialPage) suraId else -1
}

fun highlightAyahId(ayahId: Int, currentPage: Int, initialPage: Int): Int {
    return if (currentPage == initialPage) ayahId else -1
}

@Composable
fun MushafPage(
    ayahsOnPage: List<Pair<com.example.data.QuranSura, com.example.data.QuranAyah>>,
    fontSize: Float,
    highlightSuraId: Int,
    highlightAyahId: Int,
    tajweedProvider: (Int, Int) -> List<com.example.data.TajweedAnnotation>,
    tajweedEnabled: Boolean
) {
    val layoutResult = remember { mutableStateOf<TextLayoutResult?>(null) }
    val scrollState = rememberScrollState()
    
    val annotatedString = buildAnnotatedString {
        var currentSuraId = -1
        for ((sura, ayah) in ayahsOnPage) {
            if (sura.id != currentSuraId) {
                currentSuraId = sura.id
                pushStringAnnotation("SURAH_HEADER", sura.id.toString())
                withStyle(SpanStyle(
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = (fontSize + 6).sp,
                )) {
                    append("\nسورة ${sura.name}\n")
                }
                pop()
                
                if (ayah.bismillah != null && sura.id != 1 && sura.id != 9) {
                    withStyle(SpanStyle(
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = fontSize.sp
                    )) {
                        append("${ayah.bismillah}\n")
                    }
                }
            }
            
            val isHighlighted = sura.id == highlightSuraId && ayah.id == highlightAyahId
            
            val backgroundStyle = if (isHighlighted) {
                SpanStyle(background = Color.Yellow.copy(alpha = 0.3f))
            } else {
                SpanStyle()
            }
            
            pushStringAnnotation("AYAH", "${sura.id}_${ayah.id}")
            val annotations = if (tajweedEnabled) tajweedProvider(sura.id, ayah.id) else emptyList()
            var cursor = 0
            while (cursor < ayah.text.length) {
                val activeRule = annotations
                    .filter { cursor >= it.start && cursor < it.end }
                    .minByOrNull { it.end - it.start }
                var next = cursor + 1
                while (next < ayah.text.length) {
                    val nextRule = annotations
                        .filter { next >= it.start && next < it.end }
                        .minByOrNull { it.end - it.start }
                    if (nextRule?.rule != activeRule?.rule) break
                    next++
                }
                val ruleColor = activeRule?.let { tajweedRuleColor(it.rule) }
                    ?: MaterialTheme.colorScheme.onSurface
                withStyle(backgroundStyle.plus(SpanStyle(fontSize = fontSize.sp, color = ruleColor))) {
                    append(ayah.text.substring(cursor, next))
                }
                cursor = next
            }
            withStyle(SpanStyle(fontSize = (fontSize * 0.82f).sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)) {
                append("  ۞${convertNumberToArabic(ayah.id)}  ")
            }
            pop()
        }
    }

    LaunchedEffect(layoutResult.value, highlightSuraId, highlightAyahId) {
        val layout = layoutResult.value ?: return@LaunchedEffect
        if (highlightSuraId != -1 && highlightAyahId != -1) {
            val annotations = annotatedString.getStringAnnotations("AYAH", 0, annotatedString.length)
            val highlightAnnotation = annotations.find { it.item == "${highlightSuraId}_${highlightAyahId}" }
            if (highlightAnnotation != null) {
                val line = layout.getLineForOffset(highlightAnnotation.start)
                val y = layout.getLineTop(line)
                scrollState.animateScrollTo(maxOf(0, y.toInt() - 100))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(12.dp)
            .padding(bottom = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "۞ مُصْحَفُ الْقُرْآنِ الْكَرِيمِ ۞",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            Text(
                text = annotatedString,
                textAlign = TextAlign.Justify,
                lineHeight = (fontSize * 1.9).sp,
                modifier = Modifier.fillMaxWidth(),
                onTextLayout = { layoutResult.value = it }
            )
        }
    }
}


private fun tajweedRuleColor(rule: String): Color = when (rule) {
    "ghunnah", "idghaam_ghunnah", "idghaam_shafawi" -> Color(0xFF26A69A)
    "ikhfa", "ikhfa_shafawi" -> Color(0xFFAB47BC)
    "iqlab" -> Color(0xFFFFA726)
    "qalqalah" -> Color(0xFF5C6BC0)
    "idghaam_no_ghunnah", "idghaam_mutajanisayn", "idghaam_mutaqaribayn" -> Color(0xFF66BB6A)
    "madd_2", "madd_6", "madd_246", "madd_munfasil", "madd_muttasil" -> Color(0xFFEF5350)
    "hamzat_wasl", "lam_shamsiyyah", "silent" -> Color(0xFF42A5F5)
    else -> Color(0xFF26A69A)
}
