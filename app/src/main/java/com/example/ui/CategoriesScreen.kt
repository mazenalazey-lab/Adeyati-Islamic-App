package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafPaper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(navController: NavController, viewModel: MainViewModel) {
    Scaffold(containerColor = MushafPaper, topBar = {
        TopAppBar(title = { Text("أنواع الأدعية", color = MushafGold, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = MushafGold)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                IslamicGreenPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("۞  أبواب الدعاء  ۞", color = MushafGold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("اختر التصنيف للوصول إلى الأدعية", color = MushafPaper, fontSize = 13.sp)
                    }
                }
            }
            items(viewModel.categories, key = { it.id }) { category ->
                Card(Modifier.fillMaxWidth().clickable { navController.navigate("category_duas/${category.id}") },
                    border = BorderStroke(1.2.dp, MushafGold),
                    colors = CardDefaults.cardColors(containerColor = MushafPaper)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MushafGold, modifier = Modifier.size(27.dp))
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(category.nameArabic, color = MushafGreen, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            if (category.description.isNotBlank()) Text(category.description,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 2)
                            Text("${convertNumberToArabic(category.duaIds.size)} أدعية", color = MushafGold, fontSize = 12.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = MushafGold)
                    }
                }
            }
        }
    }
}
