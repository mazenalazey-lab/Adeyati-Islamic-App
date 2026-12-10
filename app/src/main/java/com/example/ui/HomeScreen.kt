package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafGreenDeep
import com.example.ui.theme.MushafPaper

private data class HomeMenuItem(val title: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val menuItems = listOf(
        HomeMenuItem("القرآن الكريم", Icons.AutoMirrored.Filled.MenuBook, "quran_index"),
        HomeMenuItem("أدعية الأنبياء", Icons.Default.VolunteerActivism, "prophet_duas"),
        HomeMenuItem("أنواع الأدعية", Icons.Default.AutoAwesome, "categories"),
        HomeMenuItem("المفضلة", Icons.Default.Favorite, "favorites"),
        HomeMenuItem("العلامات والملاحظات", Icons.Default.Bookmark, "bookmarks"),
        HomeMenuItem("أحكام التجويد", Icons.Default.Palette, "tajweed")
    )
    val lastRead by viewModel.lastRead.collectAsState()
    Scaffold(
        containerColor = MushafGreenDeep,
        topBar = {
            TopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("المسلم", fontWeight = FontWeight.Bold, color = MushafGold, fontSize = 27.sp)
                        Text("القرآن الكريم والأدعية", color = MushafPaper, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "الإعدادات", tint = MushafGold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Default.Search, contentDescription = "البحث", tint = MushafGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen)
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                IslamicGreenPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("۞", color = MushafGold, fontSize = 27.sp)
                        Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            color = MushafPaper, fontSize = 21.sp, fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center)
                        Text("وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
                            color = MushafGold, fontSize = 15.sp, modifier = Modifier.padding(top = 7.dp))
                    }
                }
            }
            items(menuItems.size) { index ->
                val item = menuItems[index]
                Card(
                    modifier = Modifier.fillMaxWidth().height(132.dp)
                        .clickable { navController.navigate(item.route) },
                    shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(1.4.dp, MushafGold),
                    colors = CardDefaults.cardColors(containerColor = MushafPaper),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(57.dp)
                                .background(
                                    Brush.verticalGradient(listOf(MushafGreen, MushafGreenDeep)),
                                    CircleShape
                                )
                                .border(1.2.dp, MushafGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = item.title, tint = MushafGold, modifier = Modifier.size(29.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(item.title, color = MushafGreenDeep, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                if (lastRead != null) {
                    val saved = lastRead!!
                    val sura = viewModel.getSura(saved.suraId)
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            navController.navigate("quran_reader/${saved.suraId}/${saved.ayahId}")
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MushafPaper),
                        border = BorderStroke(1.5.dp, MushafGold)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = MushafGold)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("متابعة القراءة", color = MushafGreen, fontSize = 12.sp)
                                Text("سورة ${sura?.name.orEmpty()} · الآية ${convertNumberToArabic(saved.ayahId)}",
                                    color = MushafGreenDeep, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MushafGold)
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedButton(
                    onClick = { navController.navigate("settings") },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.2.dp, MushafGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MushafGold)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("الإعدادات")
                }
            }
        }
    }
}
