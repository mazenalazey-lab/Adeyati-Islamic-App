package com.example.ui

import android.icu.text.DateFormat
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import android.graphics.Typeface
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSp
import androidx.navigation.NavController
import com.example.data.QuranSura
import com.example.data.QuranAyah
import com.example.data.TajweedAnnotation
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafGreenDeep
import com.example.ui.theme.MushafInk
import com.example.ui.theme.MushafPaper
import java.util.Date

private data class TajweedLegendItem(val label: String, val color: Color)

private val tajweedLegend = listOf(
    TajweedLegendItem("الإخفاء", tajweedRuleColor("ikhfa")),
    TajweedLegendItem("الإدغام", tajweedRuleColor("idghaam_ghunnah")),
    TajweedLegendItem("الإقلاب", tajweedRuleColor("iqlab")),
    TajweedLegendItem("الغنة", Color(0xFF168FC9)),
    TajweedLegendItem("المد", tajweedRuleColor("madd_2")),
    TajweedLegendItem("القلقلة", tajweedRuleColor("qalqalah")),
    TajweedLegendItem("الوقف", Color(0xFFB9B9B9))
)

@Composable
private fun rememberQuranFontFamily(): FontFamily {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            FontFamily(Typeface.createFromAsset(context.assets, "fonts/uthmanic_hafs.ttf"))
        }.getOrElse { FontFamily.Serif }
    }
}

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
    val readerScope = rememberCoroutineScope()
    val context = LocalContext.current
    var showJumpDialog by remember { mutableStateOf(false) }
    var jumpPageText by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = MushafGreenDeep,
            topBar = {
                ReaderHeader(
                    pageLabel = convertNumberToArabic(pagerState.currentPage + 1),
                    onSearch = { navController.navigate("search_surah/$suraId") },
                    onBookmarks = { navController.navigate("bookmarks") },
                    onSettings = { navController.navigate("settings") },
                    onIncrease = { if (fontSize < 42f) viewModel.saveReadingFontSize(fontSize + 2f) },
                    onDecrease = { if (fontSize > 16f) viewModel.saveReadingFontSize(fontSize - 2f) }
                )
            },
            bottomBar = {
                ReaderBottomBar(
                    onMore = { navController.navigate("settings") },
                    onSavePosition = {
                        val page = pagerState.currentPage + 1
                        viewModel.getAyahsByPage(page).firstOrNull()?.let { (sura, ayah) ->
                            viewModel.saveBookmark(sura.id, ayah.id, page) { saved ->
                                val message = if (saved) "تم حفظ موضع القراءة في العلامات" else "تعذر حفظ موضع القراءة"
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        } ?: Toast.makeText(context, "تعذر العثور على آية في هذه الصفحة", Toast.LENGTH_SHORT).show()
                    },
                    onPrevious = {
                        if (pagerState.currentPage > 0) readerScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    },
                    onNext = {
                        if (pagerState.currentPage < 603) readerScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    onJump = { showJumpDialog = true },
                    pageLabel = convertNumberToArabic(pagerState.currentPage + 1)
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
                modifier = Modifier.fillMaxSize().padding(padding).background(MushafGreenDeep),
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
                        viewModel.saveBookmark(sura, ayah, page) { saved ->
                            val message = if (saved) "تم حفظ علامة المتابعة" else "تعذر حفظ العلامة"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
        if (showJumpDialog) {
            AlertDialog(
                onDismissRequest = { showJumpDialog = false },
                containerColor = MushafPaper,
                title = { Text("الانتقال إلى صفحة", color = MushafGreenDeep) },
                text = {
                    OutlinedTextField(
                        value = jumpPageText,
                        onValueChange = { jumpPageText = it.filter(Char::isDigit).take(3) },
                        label = { Text("رقم الصفحة من 1 إلى 604") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val page = jumpPageText.toIntOrNull()
                        if (page != null && page in 1..604) {
                            readerScope.launch { pagerState.animateScrollToPage(page - 1) }
                            showJumpDialog = false
                            jumpPageText = ""
                        }
                    }) { Text("انتقال", color = MushafGreenDeep) }
                },
                dismissButton = {
                    TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
                }
            )
        }
    }
}

@Composable
private fun ReaderHeader(
    pageLabel: String,
    onSearch: () -> Unit,
    onBookmarks: () -> Unit,
    onSettings: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF063A2C), Color(0xFF001F18))))
            .border(BorderStroke(1.dp, MushafGold))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                ReaderIconButton(onClick = onSettings, description = "المزيد") {
                    Icon(Icons.Default.MoreVert, null, tint = MushafGold)
                }
                ReaderIconButton(onClick = onBookmarks, description = "العلامات") {
                    Icon(Icons.Default.Bookmark, null, tint = MushafGold)
                }
                ReaderIconButton(onClick = onSearch, description = "البحث") {
                    Icon(Icons.Default.Search, null, tint = MushafGold)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("مسلم", color = MushafGold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("القرآن الكريم والأدعية", color = MushafPaper, fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReaderIconButton(onClick = onDecrease, description = "تصغير الخط") {
                    Text("A−", color = MushafGold, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(5.dp))
                ReaderIconButton(onClick = onIncrease, description = "تكبير الخط") {
                    Text("A+", color = MushafGold, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 5.dp).height(1.dp).background(MushafGold.copy(alpha = .8f)))
        Text("صفحة $pageLabel", color = MushafPaper, fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 3.dp))
    }
}

@Composable
private fun ReaderBottomBar(
    onMore: () -> Unit,
    onSavePosition: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJump: () -> Unit,
    pageLabel: String
) {
    Surface(color = Color(0xFF00251D), tonalElevation = 4.dp) {
        Column(Modifier.fillMaxWidth().border(1.dp, MushafGold, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                ReaderBottomAction("المزيد", Icons.Default.MoreVert, onMore)
                ReaderBottomAction("حفظ الموضع", Icons.Default.Bookmark, onSavePosition)
                ReaderBottomAction("السابق", Icons.AutoMirrored.Filled.ArrowBack, onPrevious)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("صفحة $pageLabel", color = MushafGold, fontSize = 10.sp)
                    Text("المصحف", color = MushafPaper, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                ReaderBottomAction("التالي", Icons.AutoMirrored.Filled.ArrowForward, onNext)
                ReaderBottomAction("إلى صفحة", Icons.Default.Add, onJump)
            }
        }
    }
}

@Composable
private fun ReaderBottomAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 3.dp, vertical = 2.dp)) {
        Icon(icon, contentDescription = label, tint = MushafGold, modifier = Modifier.size(22.dp))
        Text(label, color = MushafPaper, fontSize = 9.sp)
    }
}

@Composable
private fun ReaderIconButton(onClick: () -> Unit, description: String, content: @Composable () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp)
            .border(BorderStroke(1.dp, MushafGold.copy(alpha = 0.9f)), CircleShape)
            .semantics { contentDescription = description }
    ) { content() }
}

fun highlightSuraId(suraId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) suraId else -1

fun highlightAyahId(ayahId: Int, currentPage: Int, initialPage: Int): Int =
    if (currentPage == initialPage) ayahId else -1

@Composable
private fun QuranCornerOrnaments(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val gold = MushafGold.copy(alpha = 0.92f)
        val unit = 1.dp.toPx()
        val span = 43.dp.toPx()
        val stroke = Stroke(width = 1.15.dp.toPx())
        val corners = listOf(
            Triple(0f, 0f, Pair(1f, 1f)),
            Triple(size.width, 0f, Pair(-1f, 1f)),
            Triple(0f, size.height, Pair(1f, -1f)),
            Triple(size.width, size.height, Pair(-1f, -1f))
        )
        corners.forEach { (ox, oy, sign) ->
            fun pt(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(
                ox + x * sign.first, oy + y * sign.second
            )
            val path = Path().apply {
                moveTo(pt(0f, span).x, pt(0f, span).y)
                cubicTo(
                    pt(5f * unit, 13f * unit).x, pt(5f * unit, 13f * unit).y,
                    pt(13f * unit, 5f * unit).x, pt(13f * unit, 5f * unit).y,
                    pt(span, 0f).x, pt(span, 0f).y
                )
                moveTo(pt(0f, 29f * unit).x, pt(0f, 29f * unit).y)
                cubicTo(
                    pt(10f * unit, 27f * unit).x, pt(10f * unit, 27f * unit).y,
                    pt(27f * unit, 10f * unit).x, pt(27f * unit, 10f * unit).y,
                    pt(29f * unit, 0f).x, pt(29f * unit, 0f).y
                )
                moveTo(pt(4f * unit, 38f * unit).x, pt(4f * unit, 38f * unit).y)
                cubicTo(
                    pt(18f * unit, 37f * unit).x, pt(18f * unit, 37f * unit).y,
                    pt(37f * unit, 18f * unit).x, pt(37f * unit, 18f * unit).y,
                    pt(38f * unit, 4f * unit).x, pt(38f * unit, 4f * unit).y
                )
            }
            drawPath(path, gold, style = stroke)
            drawCircle(gold, radius = 2.1.dp.toPx(), center = pt(18f * unit, 18f * unit))
            drawLine(gold, pt(12f * unit, 18f * unit), pt(24f * unit, 18f * unit), strokeWidth = 0.8.dp.toPx())
            drawLine(gold, pt(18f * unit, 12f * unit), pt(18f * unit, 24f * unit), strokeWidth = 0.8.dp.toPx())
        }
    }
}

@Composable
private fun QuranOrnamentalDivider() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(
            Brush.horizontalGradient(listOf(Color.Transparent, MushafGold.copy(alpha = .9f)))
        ))
        Text("❧", color = MushafGold, fontSize = 19.sp, modifier = Modifier.padding(horizontal = 9.dp))
        Box(Modifier.weight(1f).height(1.dp).background(
            Brush.horizontalGradient(listOf(MushafGold.copy(alpha = .9f), Color.Transparent))
        ))
    }
}

@Composable
private fun SuraInfoRibbon(
    suraName: String,
    juzLabel: String,
    revelation: String
) {
    Row(
        Modifier.fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF073D2F), Color(0xFF001F18), Color(0xFF073D2F))),
                RoundedCornerShape(50)
            )
            .border(1.3.dp, MushafGold, RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(juzLabel, color = MushafPaper, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("سورة $suraName", color = MushafGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(revelation, color = MushafPaper, fontSize = 10.sp)
        }
        Text("✦", color = MushafGold, fontSize = 19.sp)
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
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
    val context = LocalContext.current
    val quranFontFamily = rememberQuranFontFamily()
    val first = ayahsOnPage.firstOrNull()
    val dates = remember { readerDateLabels() }
    val annotated = buildAnnotatedString {
        var previousSura = -1
        ayahsOnPage.forEach { (sura, ayah) ->
            if (sura.id != previousSura) {
                val isFirstSuraOnPage = previousSura == -1
                previousSura = sura.id
                if (!isFirstSuraOnPage) {
                    append("\n")
                    withStyle(SpanStyle(color = MushafGold, fontWeight = FontWeight.Bold)) {
                        append("✦  سورة ${sura.name}  ✦\n")
                    }
                }
                if (ayah.bismillah != null && sura.id != 1 && sura.id != 9 &&
                    !(isFirstSuraOnPage && ayah.id == 1)) {
                    withStyle(SpanStyle(color = MushafInk, fontWeight = FontWeight.Medium)) {
                        append(ayah.bismillah)
                        append("\n")
                    }
                }
            }
            val isHighlighted = sura.id == highlightSuraId && ayah.id == highlightAyahId
            if (isHighlighted) pushStyle(SpanStyle(background = MushafGold.copy(alpha = 0.18f)))
            appendTajweedCharacters(ayah.text, if (tajweedEnabled) tajweedProvider(sura.id, ayah.id) else emptyList())
            if (isHighlighted) pop()
            append(" ")
            appendInlineContent("ayah_${sura.id}_${ayah.id}", alternateText = "(${convertNumberToArabic(ayah.id)})")
            append("  ")
        }
    }

    val markerSize = (fontSize * 1.12f).coerceIn(22f, 38f).dp
    val markerPlaceholderSize = with(LocalDensity.current) { markerSize.toSp() }
    val inlineContent = remember(ayahsOnPage, onBookmark, pageNumber, context, markerSize, markerPlaceholderSize, fontSize) {
        ayahsOnPage.associate { (sura, ayah) ->
            "ayah_${sura.id}_${ayah.id}" to InlineTextContent(
                Placeholder(
                    width = markerPlaceholderSize,
                    height = markerPlaceholderSize,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Box(
                    modifier = Modifier.size(markerSize)
                        .border(1.6.dp, MushafGold, CircleShape)
                        .background(MushafPaper, CircleShape)
                        .clickable {
                            onBookmark(sura.id, ayah.id, pageNumber)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        convertNumberToArabic(ayah.id),
                        color = MushafGreen,
                        fontSize = (fontSize * 0.42f).coerceIn(9f, 15f).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IslamicPaperFrame(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(dates.second, color = MushafGreenDeep, fontSize = 8.sp, fontWeight = FontWeight.Medium)
                    Text("المصحف الشريف", color = MushafGreenDeep, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(dates.first, color = MushafGreenDeep, fontSize = 8.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(8.dp))
                SuraInfoRibbon(
                    suraName = first?.first?.name ?: "المصحف",
                    juzLabel = "الجزء ${convertNumberToArabic(first?.let { juzNumberFor(it.first.id, it.second.id) } ?: 1)}",
                    revelation = if (first?.first?.type.equals("Meccan", true)) "مكية" else "مدنية"
                )
                QuranOrnamentalDivider()
                if (first != null && first.second.id == 1 && first.first.id != 1 && first.first.id != 9) {
                    Text(
                        text = first.second.bismillah ?: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        color = MushafInk,
                        fontSize = (fontSize + 4).sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = quranFontFamily,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    QuranOrnamentalDivider()
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = annotated,
                    inlineContent = inlineContent,
                    color = MushafInk,
                    fontSize = fontSize.sp,
                    fontFamily = quranFontFamily,
                    textAlign = TextAlign.Justify,
                    lineHeight = (fontSize * 2.05f).sp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("✦  ${convertNumberToArabic(pageNumber)}  ✦", color = MushafGold, fontSize = 15.sp)
            }
            QuranCornerOrnaments(Modifier.matchParentSize())
            }
        }

        if (tajweedEnabled) {
            Spacer(Modifier.height(10.dp))
            IslamicGreenPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = MushafGold)
                        Spacer(Modifier.width(7.dp))
                        Text("مفتاح التجويد", color = MushafGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        tajweedLegend.forEach { item ->
                            Column(
                                modifier = Modifier.widthIn(min = 92.dp, max = 118.dp)
                                    .heightIn(min = 42.dp)
                                    .border(0.8.dp, item.color.copy(alpha = .75f), RoundedCornerShape(13.dp))
                                    .background(Color(0xFF05291F), RoundedCornerShape(13.dp))
                                    .padding(horizontal = 7.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(Modifier.size(9.dp).background(item.color, CircleShape))
                                    Text(item.label, color = MushafPaper, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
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
    val safeAnnotations = annotations.mapNotNull { annotation ->
        var start = annotation.start.coerceIn(0, text.length)
        var end = annotation.end.coerceIn(start, text.length)
        while (start < end && text[start].isWhitespace()) start++
        while (end > start && text[end - 1].isWhitespace()) end--
        if (start == end) {
            val next = annotation.end.coerceIn(0, text.length)
            if (next < text.length && !text[next].isWhitespace()) {
                start = next
                end = next + 1
            }
        }
        if (start < end) annotation.copy(start = start, end = end) else null
    }
    var index = 0
    while (index < text.length) {
        val active = safeAnnotations.filter { index >= it.start && index < it.end }
            .maxWithOrNull(compareBy<TajweedAnnotation> { tajweedRulePriority(it.rule) }.thenBy { it.end - it.start })
        val color = active?.let { tajweedRuleColor(it.rule) }
        var end = index + 1
        while (end < text.length) {
            val next = safeAnnotations.filter { end >= it.start && end < it.end }
                .maxWithOrNull(compareBy<TajweedAnnotation> { tajweedRulePriority(it.rule) }.thenBy { it.end - it.start })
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
    val quranFontFamily = rememberQuranFontFamily()
    val annotated = buildAnnotatedString {
        if (highlight) pushStyle(SpanStyle(background = MushafGold.copy(alpha = 0.17f)))
        appendTajweedCharacters(text, annotations)
        if (highlight) pop()
        append("  (${convertNumberToArabic(verseNumber)})  ")
    }
    Text(text = annotated, color = MushafInk, fontSize = fontSize.sp,
        fontFamily = quranFontFamily, textAlign = textAlign, lineHeight = lineHeight,
        modifier = modifier.padding(vertical = 2.dp))
}

private fun tajweedRulePriority(rule: String): Int = when {
    rule == "iqlab" -> 100
    rule.startsWith("ikhfa") -> 90
    rule.startsWith("idghaam") -> 80
    rule == "qalqalah" -> 70
    rule.startsWith("madd") -> 60
    rule == "ghunnah" -> 50
    rule == "hamzat_wasl" || rule == "lam_shamsiyyah" -> 30
    rule == "silent" -> 10
    else -> 20
}

private fun tajweedRuleColor(rule: String): Color = when (rule) {
    "ghunnah" -> Color(0xFF168FC9)
    "idghaam_ghunnah", "idghaam_shafawi" -> Color(0xFF258A57)
    "ikhfa", "ikhfa_shafawi" -> Color(0xFF8B35A6)
    "iqlab" -> Color(0xFFE58B18)
    "qalqalah" -> Color(0xFF315BC0)
    "idghaam_no_ghunnah", "idghaam_mutajanisayn", "idghaam_mutaqaribayn" -> Color(0xFF248B48)
    "madd_2", "madd_6", "madd_246", "madd_munfasil", "madd_muttasil" -> Color(0xFFD83B35)
    "hamzat_wasl", "lam_shamsiyyah" -> Color(0xFF277BB5)
    "silent" -> Color(0xFF777777)
    else -> Color(0xFF258A57)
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
