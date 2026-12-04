package com.example.ui

import android.icu.text.DateFormat
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.QuranSura
import com.example.data.QuranAyah
import com.example.data.TajweedAnnotation
import java.util.Date
import java.util.Locale

private data class TajweedLegendItem(val label: String, val color: Color)

private val tajweedLegend = listOf(
    TajweedLegendItem("إدغام بغنة", tajweedRuleColor("idghaam_ghunnah")),
    TajweedLegendItem("إدغام بغير غنة", tajweedRuleColor("idghaam_no_ghunnah")),
    TajweedLegendItem("إدغام شفوي", tajweedRuleColor("idghaam_shafawi")),
    TajweedLegendItem("إخفاء", tajweedRuleColor("ikhfa")),
    TajweedLegendItem("إخفاء شفوي", tajweedRuleColor("ikhfa_shafawi")),
    TajweedLegendItem("إقلاب", tajweedRuleColor("iqlab")),
    TajweedLegendItem("إظهار/غنة", tajweedRuleColor("ghunnah")),
    TajweedLegendItem("قلقلة", tajweedRuleColor("qalqalah")),
    TajweedLegendItem("مد طبيعي", tajweedRuleColor("madd_2")),
    TajweedLegendItem("مد متصل", tajweedRuleColor("madd_muttasil")),
    TajweedLegendItem("مد منفصل", tajweedRuleColor("madd_munfasil")),
    TajweedLegendItem("مد لازم/عارض", tajweedRuleColor("madd_6")),
    TajweedLegendItem("همزة وصل/لام شمسية", tajweedRuleColor("hamzat_wasl")),
    TajweedLegendItem("حرف لا يُنطق", tajweedRuleColor("silent"))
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
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
                reverseLayout = false
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                val ayahs = remember(pageNumber) { viewModel.getAyahsByPage(pageNumber) }
                MushafPage(
                    ayahsOnPage = ayahs,
                    pageNumber = pageNumber,
                    fontSize = fontSize,
                    highlightSuraId = highlightSuraId(suraId, pagerState.currentPage, initialPage),
                    highlightAyahId = highlightAyahId(ayahId, pagerState.currentPage, initialPage),
                    tajweedProvider = viewModel::getTajweedAnnotations,
                    tajweedEnabled = tajweedEnabled,
                    onBookmark = { sura, ayah, page ->
                        viewModel.saveBookmark(sura, ayah, page)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReaderIconButton(onClick: () -> Unit, description: String, content: @Composable () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp).border(
            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)), CircleShape
        ).semantics { contentDescription = description }
    ) { content() }
}

fun highlightSuraId(suraId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) suraId else -1

fun highlightAyahId(ayahId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) ayahId else -1

@Composable
fun MushafPage(
    ayahsOnPage: List<Pair<QuranSura, QuranAyah>>,
    fontSize: Float,
    highlightSuraId: Int,
    highlightAyahId: Int,
    tajweedProvider: (Int, Int) -> List<TajweedAnnotation>,
    tajweedEnabled: Boolean,
    pageNumber: Int = ayahsOnPage.firstOrNull()?.second?.page ?: 1,
    onBookmark: (Int, Int, Int) -> Unit = { _, _, _ -> }
) {
    val scrollState = rememberScrollState()
    val gold = MaterialTheme.colorScheme.secondary
    val context = LocalContext.current
    val first = ayahsOnPage.firstOrNull()
    val dates = remember { readerDateLabels() }
    val pageTitle = first?.let {
        "سورة ${it.first.name}  •  الجزء ${convertNumberToArabic(juzNumberFor(it.first.id, it.second.id))}"
    } ?: "المصحف الشريف"
    val suraTypeTitle = first?.let {
        "سورة ${it.first.name}  •  ${if (it.first.type.equals("Meccan", true)) "مكية" else "مدنية"}"
    }.orEmpty()

    val annotated = buildAnnotatedString {
        var previousSura = -1
        ayahsOnPage.forEach { (sura, ayah) ->
            if (sura.id != previousSura) {
                val isFirstSuraOnPage = previousSura == -1
                previousSura = sura.id
                if (!isFirstSuraOnPage) {
                    append("\n")
                    append("۞  سورة ${sura.name}  ۞\n")
                }
                if (ayah.bismillah != null && sura.id != 1 && sura.id != 9) {
                    append(ayah.bismillah)
                    append("\n")
                }
            }
            val isHighlighted = sura.id == highlightSuraId && ayah.id == highlightAyahId
            if (isHighlighted) pushStyle(SpanStyle(background = gold.copy(alpha = 0.16f)))
            appendTajweedCharacters(ayah.text, if (tajweedEnabled) tajweedProvider(sura.id, ayah.id) else emptyList())
            if (isHighlighted) pop()
            append(" ")
            appendInlineContent("ayah_${sura.id}_${ayah.id}", alternateText = "۞${convertNumberToArabic(ayah.id)}")
            append("  ")
        }
    }
    val inlineContent = remember(ayahsOnPage, gold, onBookmark, pageNumber, context) {
        ayahsOnPage.associate { (sura, ayah) ->
            "ayah_${sura.id}_${ayah.id}" to InlineTextContent(
                Placeholder(width = 30.sp, height = 30.sp, placeholderVerticalAlign = PlaceholderVerticalAlign.Center)
            ) {
                Box(
                    modifier = Modifier.size(27.dp)
                        .border(1.4.dp, gold, CircleShape)
                        .clickable {
                            onBookmark(sura.id, ayah.id, pageNumber)
                            Toast.makeText(context, "تم حفظ علامة المتابعة", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(convertNumberToArabic(ayah.id), color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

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
            if (tajweedEnabled) {
                TajweedLegendBar()
                Spacer(Modifier.height(10.dp))
            }
            Text(
                text = pageTitle,
                color = gold,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
            )
            Text(
                text = suraTypeTitle,
                color = gold,
                fontSize = (fontSize + 2).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            Text(
                text = annotated,
                inlineContent = inlineContent,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = fontSize.sp,
                textAlign = TextAlign.Justify,
                lineHeight = (fontSize * 1.9f).sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            )
        }
    }
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendTajweedCharacters(
    text: String,
    annotations: List<TajweedAnnotation>
) {
    if (annotations.isEmpty()) {
        append(text)
        return
    }
    var index = 0
    while (index < text.length) {
        val active = annotations
            .filter { index >= it.start && index < it.end }
            .maxByOrNull { it.end - it.start }
        val color = active?.let { tajweedRuleColor(it.rule) }
        var end = index + 1
        while (end < text.length) {
            val next = annotations
                .filter { end >= it.start && end < it.end }
                .maxByOrNull { it.end - it.start }
            if (next?.rule != active?.rule) break
            end++
        }
        if (color == null) append(text.substring(index, end))
        else withStyle(SpanStyle(color = color)) { append(text.substring(index, end)) }
        index = end
    }
}

@Composable
fun TajweedAyahText(
    text: String,
    annotations: List<TajweedAnnotation>,
    verseNumber: Int,
    fontSize: Float = 22f,
    highlight: Boolean = false,
    textAlign: TextAlign = TextAlign.Center,
    lineHeight: androidx.compose.ui.unit.TextUnit = (fontSize * 1.65f).sp,
    modifier: Modifier = Modifier
) {
    val gold = MaterialTheme.colorScheme.secondary
    val annotated = buildAnnotatedString {
        if (highlight) pushStyle(SpanStyle(background = gold.copy(alpha = 0.17f)))
        appendTajweedCharacters(text, annotations)
        if (highlight) pop()
        append("  ۞${convertNumberToArabic(verseNumber)}  ")
    }
    Text(
        text = annotated,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = fontSize.sp,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajweedLegendBar() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            tajweedLegend.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(8.dp).background(item.color, CircleShape))
                    Text(item.label, color = item.color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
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
        if (surah > start.first || (surah == start.first && ayah >= start.second)) result = index + 1
    }
    return result
}

private fun readerDateLabels(): Pair<String, String> {
    val now = Date()
    val locale = ULocale("ar")
    val hijriCalendar = IslamicCalendar(TimeZone.getDefault(), locale).apply {
        setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        time = now
    }
    val hijriFormatter = DateFormat.getDateInstance(DateFormat.LONG, ULocale("ar@calendar=islamic-umalqura")).apply {
        timeZone = TimeZone.getDefault()
        calendar = hijriCalendar
    }
    val gregorianFormatter = DateFormat.getDateInstance(DateFormat.LONG, ULocale("ar@calendar=gregorian"))
    return hijriFormatter.format(now) + " هـ" to gregorianFormatter.format(now) + " م"
}
