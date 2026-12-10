package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafPaper

private data class TajweedRule(val title: String, val description: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajweedGuideScreen(navController: NavController) {
    val rules = listOf(
        TajweedRule("الإدغام بغنة", "إدغام النون الساكنة أو التنوين في حروف ينمو مع الغنة.", Color(0xFF258A57)),
        TajweedRule("الإدغام بغير غنة", "إدغام النون الساكنة أو التنوين في اللام والراء دون غنة.", Color(0xFF248B48)),
        TajweedRule("الإدغام الشفوي", "إدغام الميم الساكنة في الميم عند التقائهما.", Color(0xFF258A57)),
        TajweedRule("إدغام المتماثلين والمتجانسين والمتقاربين", "أحكام إدغام الحروف بحسب التماثل أو التجانس أو التقارب.", Color(0xFF248B48)),
        TajweedRule("الإخفاء الحقيقي", "إخفاء النون الساكنة أو التنوين عند حروف الإخفاء مع الغنة.", Color(0xFF8B35A6)),
        TajweedRule("الإخفاء الشفوي", "إخفاء الميم الساكنة عند الباء مع الغنة.", Color(0xFF8B35A6)),
        TajweedRule("الإقلاب", "قلب النون الساكنة أو التنوين ميمًا مخفاة عند الباء.", Color(0xFFE58B18)),
        TajweedRule("الغنة", "صوت يخرج من الخيشوم، ويظهر في مواضع محددة.", Color(0xFF258A57)),
        TajweedRule("القلقلة", "اضطراب صوت أحد حروف قطب جد عند السكون.", Color(0xFF315BC0)),
        TajweedRule("المد الطبيعي", "مد بمقدار حركتين عند عدم وجود همز أو سكون بعد حرف المد.", Color(0xFFD83B35)),
        TajweedRule("المد المتصل", "اجتماع حرف المد والهمزة في كلمة واحدة.", Color(0xFFD83B35)),
        TajweedRule("المد المنفصل", "وقوع الهمزة بعد حرف المد في كلمة أخرى.", Color(0xFFD83B35)),
        TajweedRule("المدود الأخرى", "تشمل رموز المدود المسجلة في بيانات المصحف مثل madd_6 وmadd_246.", Color(0xFFD83B35)),
        TajweedRule("همزة الوصل", "علامة موضع همزة الوصل في النص.", Color(0xFF277BB5)),
        TajweedRule("اللام الشمسية", "إدغام لام التعريف في الحرف الشمسي.", Color(0xFF277BB5)),
        TajweedRule("الحرف الصامت", "موضع حرف أو علامة لا تُنطق وفق ترميز بيانات التجويد.", Color(0xFF277BB5))
    )
    Scaffold(containerColor = MushafPaper, topBar = {
        TopAppBar(title = { Text("دليل أحكام التجويد", color = MushafGold, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = MushafGold)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                IslamicGreenPanel(Modifier.fillMaxWidth()) {
                    Column {
                        Text("مفتاح ألوان التجويد", color = MushafGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("الألوان المستخدمة في المصحف ومعاني أحكامها", color = MushafPaper, fontSize = 12.sp)
                    }
                }
            }
            items(rules) { rule ->
                IslamicPaperFrame(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(13.dp).background(rule.color, CircleShape))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(rule.title, color = MushafGreen, fontWeight = FontWeight.Bold)
                            Text(rule.description, color = MushafGreen, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
