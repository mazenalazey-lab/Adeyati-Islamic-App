package com.example.ui

import com.example.ui.theme.MushafGreen
import com.example.ui.theme.MushafGold
import com.example.ui.theme.MushafPaper
import com.example.ui.theme.MushafInk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(navController: NavController, viewModel: MainViewModel) {
    val bookmarks by viewModel.bookmarks.collectAsState(initial = emptyList())
    var editingId by remember { mutableStateOf<Long?>(null) }
    var note by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                title = { Text("العلامات والملاحظات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafGreen,
                    titleContentColor = MushafPaper,
                    navigationIconContentColor = MushafGold
                )
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().background(MushafPaper).padding(padding)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                Text("مواضع توقفت عندها", color = MushafGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${bookmarks.size} علامة مرجعية", color = MushafInk.copy(alpha = .65f), fontSize = 12.sp)
            }

            if (bookmarks.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = MushafGold, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(14.dp))
                        Text("لا توجد علامات مرجعية", color = MushafGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("احفظ موضع القراءة من صفحة الآية أو المصحف، ويمكنك إضافة ملاحظة شخصية لكل علامة.", color = MushafInk.copy(alpha = .75f), lineHeight = 22.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookmarks, key = { it.bookmarkId }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MushafGold.copy(alpha = .75f)),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(15.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = MushafGold)
                                    Spacer(Modifier.width(8.dp))
                                    Column(
                                        Modifier.weight(1f).clickable {
                                            navController.navigate("quran_reader/${item.suraId}/${item.ayahId}")
                                        }
                                    ) {
                                        Text(
                                            "سورة ${viewModel.getSura(item.suraId)?.name ?: "—"}",
                                            color = MushafGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp
                                        )
                                        Text(
                                            "الآية ${convertNumberToArabic(item.ayahId)}  •  الصفحة ${convertNumberToArabic(item.page)}",
                                            color = MushafInk.copy(alpha = .7f), fontSize = 12.sp
                                        )
                                    }
                                    IconButton(onClick = { editingId = item.bookmarkId; note = item.note }) {
                                        Icon(Icons.Default.Edit, contentDescription = "تعديل الملاحظة", tint = MushafGreen)
                                    }
                                    IconButton(onClick = { viewModel.deleteBookmark(item.bookmarkId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف العلامة", tint = Color(0xFF9B3932))
                                    }
                                }
                                if (item.note.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        color = MushafPaper,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(item.note, color = MushafInk, modifier = Modifier.padding(12.dp), lineHeight = 21.sp)
                                    }
                                } else {
                                    Spacer(Modifier.height(5.dp))
                                    Text("لا توجد ملاحظة — اضغط القلم لإضافتها", color = MushafInk.copy(alpha = .55f), fontSize = 11.sp)
                                }
                                Spacer(Modifier.height(10.dp))
                                TextButton(
                                    onClick = { navController.navigate("quran_reader/${item.suraId}/${item.ayahId}") },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MushafGreen)
                                ) { Text("متابعة القراءة") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingId != null) {
        AlertDialog(
            onDismissRequest = { editingId = null },
            containerColor = MushafPaper,
            title = { Text("ملاحظتك على هذا الموضع", color = MushafGreen, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("اكتب ملاحظة شخصية") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MushafGold,
                        focusedLabelColor = MushafGreen,
                        cursorColor = MushafGreen
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editingId?.let { viewModel.updateBookmarkNote(it, note.trim()) }
                    editingId = null
                }) { Text("حفظ", color = MushafGreen) }
            },
            dismissButton = {
                TextButton(onClick = { editingId = null }) { Text("إلغاء", color = MushafInk) }
            }
        )
    }
}
