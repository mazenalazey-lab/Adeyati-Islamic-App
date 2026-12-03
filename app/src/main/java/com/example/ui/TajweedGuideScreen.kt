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

private data class TajweedRule(val title: String, val description: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TajweedGuideScreen(navController: NavController) {
    val rules = listOf(
        TajweedRule("الإظهار", "إظهار النون الساكنة أو التنوين عند حروف الحلق الستة.", Color(0xFF42A5F5)),
        TajweedRule("الإدغام بغنة", "إدخال النون الساكنة أو التنوين في حروف (ينمو) مع الغنة.", Color(0xFF26A69A)),
        TajweedRule("الإدغام بغير غنة", "إدخال النون الساكنة أو التنوين في اللام والراء دون غنة.", Color(0xFF66BB6A)),
        TajweedRule("الإقلاب", "قلب النون الساكنة أو التنوين ميمًا مخفاة عند الباء.", Color(0xFFFFA726)),
        TajweedRule("الإخفاء", "النطق بالنون الساكنة أو التنوين بين الإظهار والإدغام مع الغنة.", Color(0xFFAB47BC)),
        TajweedRule("القلقلة", "اضطراب صوت حرف القلقلة الساكن حتى يسمع له نبرة.", Color(0xFF5C6BC0)),
        TajweedRule("الغنة", "صوت يخرج من الخيشوم، ومقدارها حركتان في مواضعها.", Color(0xFFEC407A)),
        TajweedRule("المد", "إطالة الصوت بحرف من حروف المد وفق سبب المد ومقداره.", Color(0xFFEF5350))
    )
    Scaffold(topBar = {
        TopAppBar(title = { Text("دليل أحكام التجويد") }, navigationIcon = {
            IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع") }
        })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("مرجع مختصر للأحكام", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("تُعرض مواضع الأحكام بألوانها داخل صفحات المصحف، وهذه القائمة مفتاح الألوان.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            items(rules) { rule ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(14.dp).background(rule.color, CircleShape))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(rule.title, fontWeight = FontWeight.Bold)
                            Text(rule.description, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
