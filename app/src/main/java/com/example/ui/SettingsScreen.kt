package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafPaper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: MainViewModel) {
    val context = LocalContext.current
    val fontSize by viewModel.readingFontSize.collectAsState()
    val tajweedEnabled by viewModel.tajweedEnabled.collectAsState()
    Scaffold(containerColor = MushafPaper, topBar = {
        TopAppBar(title = { Text("الإعدادات", color = MushafGold, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = MushafGold)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MushafGreen))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            IslamicPaperFrame(Modifier.fillMaxWidth()) {
                Column {
                    Text("إعدادات القراءة", color = MushafGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("تلوين أحكام التجويد", modifier = Modifier.weight(1f), color = MushafGreen)
                        Switch(checked = tajweedEnabled, onCheckedChange = viewModel::setTajweedEnabled)
                    }
                    Text("حجم خط المصحف: ${fontSize.toInt()}", color = MushafGreen)
                    Slider(value = fontSize, onValueChange = viewModel::saveReadingFontSize,
                        valueRange = 16f..42f, steps = 12,
                        colors = SliderDefaults.colors(thumbColor = MushafGreen, activeTrackColor = MushafGold))
                }
            }
            IslamicGreenPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(54.dp), tint = MushafGold)
                    Text("المطور", fontSize = 16.sp, color = MushafPaper)
                    Text("Mazen Alazey", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = MushafGold)
                }
            }
            IslamicPaperFrame(Modifier.fillMaxWidth().clickable {
                val intent = Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse("mailto:mazenalazey@gmail.com") }
                context.startActivity(Intent.createChooser(intent, "إرسال بريد"))
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = MushafGold)
                    Spacer(Modifier.width(13.dp))
                    Text("mazenalazey@gmail.com", color = MushafGreen)
                }
            }
            IslamicPaperFrame(Modifier.fillMaxWidth().clickable {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/1l8.1_")))
            }) {
                Text("Instagram  •  @1l8.1_", color = MushafGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}
