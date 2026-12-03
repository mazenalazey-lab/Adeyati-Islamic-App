package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.BookmarkEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(navController: NavController, viewModel: MainViewModel) {
    val items by viewModel.bookmarks.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<BookmarkEntity?>(null) }
    var note by remember { mutableStateOf("") }
    Scaffold(topBar = {
        TopAppBar(title = { Text("العلامات المرجعية والملاحظات") }, navigationIcon = {
            IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع") }
        })
    }) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text("لا توجد علامات مرجعية بعد") }
        } else LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.bookmarkId }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { navController.navigate("quran_reader/${item.suraId}/${item.ayahId}") }) {
                            Text("${viewModel.getSura(item.suraId)?.name ?: "سورة"} · الآية ${item.ayahId} · صفحة ${item.page}", fontWeight = FontWeight.Bold)
                            if (item.note.isNotBlank()) Text(item.note, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { editing = item; note = item.note }) { Icon(Icons.Default.Edit, contentDescription = "تعديل الملاحظة") }
                        IconButton(onClick = { viewModel.deleteBookmark(item.bookmarkId) }) { Icon(Icons.Default.Delete, contentDescription = "حذف العلامة") }
                    }
                }
            }
        }
    }
    if (editing != null) AlertDialog(
        onDismissRequest = { editing = null },
        title = { Text("ملاحظة شخصية") },
        text = { OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("اكتب ملاحظتك") }, minLines = 3) },
        confirmButton = { TextButton(onClick = { editing?.let { viewModel.updateBookmarkNote(it.bookmarkId, note) }; editing = null }) { Text("حفظ") } },
        dismissButton = { TextButton(onClick = { editing = null }) { Text("إلغاء") } }
    )
}
