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

private data class HomeMenuItem(val title: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val menuItems = listOf(
        HomeMenuItem("القرآن الكريم", Icons.AutoMirrored.Filled.MenuBook, "quran_index"),
        HomeMenuItem("أدعية القرآن", Icons.Default.AutoStories, "quranic_duas"),
        HomeMenuItem("أدعية الأنبياء", Icons.Default.VolunteerActivism, "prophet_duas"),
        HomeMenuItem("أنواع الأدعية", Icons.Default.Category, "categories"),
        HomeMenuItem("المفضلة", Icons.Default.Favorite, "favorites"),
        HomeMenuItem("العلامات والملاحظات", Icons.Default.Bookmark, "bookmarks"),
        HomeMenuItem("أحكام التجويد", Icons.Default.Palette, "tajweed"),
        HomeMenuItem("البحث", Icons.Default.Search, "search")
    )
    val lastRead by viewModel.lastRead.collectAsState()
    val gold = MaterialTheme.colorScheme.secondary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("أدعيتي", fontWeight = FontWeight.Bold, color = gold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Menu, contentDescription = "الإعدادات", tint = gold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Default.Search, contentDescription = "البحث", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", color = gold, fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(7.dp))
                    Text("القرآن الكريم والأدعية", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            }
            items(menuItems.size) { index ->
                val item = menuItems[index]
                Card(
                    modifier = Modifier.fillMaxWidth().height(124.dp)
                        .clickable { navController.navigate(item.route) },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, gold.copy(alpha = 0.72f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                .border(1.2.dp, gold.copy(alpha = 0.9f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = item.title, tint = gold, modifier = Modifier.size(27.dp))
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().height(62.dp).clickable { navController.navigate("settings") },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, gold),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        Box(Modifier.size(36.dp).border(1.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = gold, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("الإعدادات", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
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
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, gold.copy(alpha = 0.45f))
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).border(1.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = gold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("متابعة القراءة", color = gold, fontSize = 12.sp)
                                Text("سورة ${sura?.name.orEmpty()} · الآية ${saved.ayahId}",
                                    color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = gold)
                        }
                    }
                }
            }
        }
    }
}
