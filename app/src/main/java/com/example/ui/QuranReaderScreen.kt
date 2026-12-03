package com.example.ui

import android.icu.text.SimpleDateFormat
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Date
import java.util.Locale

private data class TajweedLegendItem(val label: String, val color: Color)

private val tajweedLegend = listOf(
    TajweedLegendItem("إدغام", Color(0xFF66BB6A)),
    TajweedLegendItem("إخفاء", Color(0xFFAB47BC)),
    TajweedLegendItem("إقلاب", Color(0xFFFFA726)),
    TajweedLegendItem("قلقلة", Color(0xFF5C6BC0)),
    TajweedLegendItem("مد", Color(0xFFEF5350)),
    TajweedLegendItem("غنة", Color(0xFF26A69A))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(suraId: Int, ayahId: Int, navController: NavController, viewModel: MainViewModel) {
    val fontSize by viewModel.readingFontSize.collectAsState()
    val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()
    val initialPage = remember(suraId, ayahId) {
        val ayah = viewModel.quranSuras.find { it.id == suraId }?.ayas?.find { it.id == ayahId }
        (ayah?.page ?: 1) - 1
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 604 })

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("صفحة ${convertNumberToArabic(pagerState.currentPage + 1)}") },
                    navigationIcon = {
                        ReaderIconButton(onClick = { navController.navigateUp() }, description = "رجوع") {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        }
                    },
                    actions = {
                        ReaderIconButton(onClick = { if (fontSize < 42f) viewModel.saveReadingFontSize(fontSize + 2f) }, description = "تكبير الخط") {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                        ReaderIconButton(onClick = { if (fontSize > 16f) viewModel.saveReadingFontSize(fontSize - 2f) }, description = "تصغير الخط") {
                            Icon(Icons.Default.Remove, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.secondary,
                        actionIconContentColor = MaterialTheme.colorScheme.secondary
                    )
                )
            }
        ) { padding ->
            LaunchedEffect(pagerState.currentPage) {
                val page = pagerState.currentPage + 1
                viewModel.getAyahsByPage(page).firstOrNull()?.let {
                    viewModel.saveLastRead(it.first.id, it.second.id, page)
                }
            }

            Column(
                Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)
            ) {
                if (tajweedEnabled) TajweedLegendBar()
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false
                ) { pageIndex ->
                    val pageNumber = pageIndex + 1
                    val ayahs = remember(pageNumber) { viewModel.getAyahsByPage(pageNumber) }
                    MushafPage(
                        ayahsOnPage = ayahs,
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
}

@Composable
private fun ReaderIconButton(
    onClick: () -> Unit,
    description: String,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp).border(
            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)),
            CircleShape
        ).semantics { contentDescription = description },
    ) {
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajweedLegendBar() {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 1.dp) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            tajweedLegend.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(8.dp).background(item.color, CircleShape))
                    Text(item.label, color = item.color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun highlightSuraId(suraId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) suraId else -1

fun highlightAyahId(ayahId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) ayahId else -1

@Composable
fun MushafPage(
    ayahsOnPage: List<Pair<com.example.data.QuranSura, com.example.data.QuranAyah>>,
    fontSize: Float,
    highlightSuraId: Int,
    highlightAyahId: Int,
    tajweedProvider: (Int, Int) -> List<com.example.data.TajweedAnnotation>,
    tajweedEnabled: Boolean
) {
    val scrollState = rememberScrollState()
    val gold = MaterialTheme.colorScheme.secondary
    val first = ayahsOnPage.firstOrNull()
    val pageTitle = first?.let {
        "سورة ${it.first.name}  •  الجزء ${convertNumberToArabic(juzNumberFor(it.first.id, it.second.id))}"
    } ?: "مصحف القرآن الكريم"
    val dates = remember { readerDateLabels() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .border(1.5.dp, gold, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dates.first, color = gold, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                Text(dates.second, color = gold, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                text = pageTitle,
                color = gold,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            var currentSuraId = -1
            ayahsOnPage.forEach { (sura, ayah) ->
                if (sura.id != currentSuraId) {
                    currentSuraId = sura.id
                    val typeArabic = if (sura.type.equals("Meccan", true)) "مكية" else "مدنية"
                    Text(
                        text = "سورة ${sura.name}  •  $typeArabic",
                        color = gold,
                        fontSize = (fontSize + 4).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp)
                    )
                    if (ayah.bismillah != null && sura.id != 1 && sura.id != 9) {
                        Text(
                            text = ayah.bismillah,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = fontSize.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        )
                    }
                }

                val isHighlighted = sura.id == highlightSuraId && ayah.id == highlightAyahId
                val annotations = if (tajweedEnabled) tajweedProvider(sura.id, ayah.id) else emptyList()
                TajweedAyahText(
                    text = ayah.text,
                    annotations = annotations,
                    verseNumber = ayah.id,
                    fontSize = fontSize,
                    highlight = isHighlighted,
                    textAlign = TextAlign.Justify,
                    lineHeight = (fontSize * 1.9f).sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Tajweed is applied to complete words, not individual glyph fragments.
 * This preserves Arabic joining/shaping while still reflecting the source offsets.
 */
@Composable
fun TajweedAyahText(
    text: String,
    annotations: List<com.example.data.TajweedAnnotation>,
    verseNumber: Int,
    fontSize: Float = 22f,
    highlight: Boolean = false,
    textAlign: TextAlign = TextAlign.Center,
    lineHeight: androidx.compose.ui.unit.TextUnit = (fontSize * 1.65f).sp,
    modifier: Modifier = Modifier
) {
    val gold = MaterialTheme.colorScheme.secondary
    val base = MaterialTheme.colorScheme.onSurface
    val highlightColor = gold.copy(alpha = 0.17f)
    val markerKey = "ayah_marker_$verseNumber"
    val annotated = buildAnnotatedString {
        val regex = Regex("\\S+|\\s+")
        regex.findAll(text).forEach { match ->
            val part = match.value
            if (part.isBlank()) {
                append(part)
            } else {
                val start = match.range.first
                val end = match.range.last + 1
                val active = annotations
                    .filter { it.start < end && it.end > start }
                    .maxByOrNull { minOf(it.end, end) - maxOf(it.start, start) }
                val color = active?.let { tajweedRuleColor(it.rule) } ?: base
                withStyle(SpanStyle(color = color, background = if (highlight) highlightColor else Color.Transparent, fontSize = fontSize.sp)) {
                    append(part)
                }
            }
        }
        append(" ")
        appendInlineContent(markerKey, alternateText = "۞${convertNumberToArabic(verseNumber)}")
        append(" ")
    }
    val inline = mapOf(
        markerKey to InlineTextContent(
            Placeholder(28.sp, 28.sp, PlaceholderVerticalAlign.Center)
        ) {
            Box(
                modifier = Modifier.size(25.dp).border(1.2.dp, gold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(convertNumberToArabic(verseNumber), color = gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    )
    Text(
        text = annotated,
        inlineContent = inline,
        textAlign = textAlign,
        lineHeight = lineHeight,
        modifier = modifier.padding(vertical = 2.dp)
    )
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

private val juzStarts = listOf(
    1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148,
    5 to 82, 6 to 111, 7 to 88, 8 to 41, 9 to 93, 11 to 6,
    12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1,
    25 to 21, 27 to 56, 29 to 46, 33 to 31, 36 to 28, 39 to 32,
    41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
)

private fun juzNumberFor(surah: Int, ayah: Int): Int {
    var result = 1
    juzStarts.forEachIndexed { index, start ->
        if (surah > start.first || (surah == start.first && ayah >= start.second)) {
            result = index + 1
        }
    }
    return result
}

private fun readerDateLabels(): Pair<String, String> {
    val now = Date()
    val locale = ULocale.forLocale(Locale("ar"))
    val hijriCalendar = IslamicCalendar(TimeZone.getDefault(), locale).apply {
        setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        time = now
    }
    val hijriFormat = SimpleDateFormat("d MMMM yyyy هـ", locale).apply { calendar = hijriCalendar }
    val gregorianFormat = SimpleDateFormat("d MMMM yyyy م", locale)
    return hijriFormat.format(now) to gregorianFormat.format(now)
}
