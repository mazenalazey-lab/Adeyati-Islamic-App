package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahFocusScreen(suraId: Int, ayahId: Int, navController: NavController, viewModel: MainViewModel) {
    val sura = viewModel.getSura(suraId)
    val ayah = sura?.ayas?.find { it.id == ayahId }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سورة ${sura?.name ?: ""} - آية $ayahId") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "﴿ ${ayah?.text ?: ""} ﴾",
                fontSize = 28.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 24.dp)
            )

            OutlinedButton(
                onClick = { viewModel.saveBookmark(suraId, ayahId, ayah?.page ?: 1) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) { Text("إضافة علامة مرجعية") }

            OutlinedButton(
                onClick = { navController.navigate("bookmarks") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) { Text("العلامات المرجعية والملاحظات") }

            Button(
                onClick = { navController.navigate("quran_reader/$suraId/$ayahId") },
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("عرض في المصحف")
            }
        }
    }
}
