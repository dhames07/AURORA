package com.aurora.calculator.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.data.CalculationDao
import com.aurora.calculator.data.CalculationEntity
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(dao: CalculationDao, favoritesOnly: Boolean, onBack: () -> Unit, onRestore: (String) -> Unit) {
    val allItems by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val items = allItems.filter { (!favoritesOnly || it.favorite) && (search.isBlank() || it.expression.contains(search, true) || it.result.contains(search, true)) }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear calculation history?") },
            text = { Text("This permanently removes all saved calculations from this device.") },
            confirmButton = { TextButton(onClick = { scope.launch { dao.clear() }; confirmClear = false }) { Text("Clear all") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                ScreenHeader(if (favoritesOnly) "Favorites" else "History", if (favoritesOnly) "Your pinned calculations" else "Stored locally on this device", onBack)
            }
            if (allItems.isNotEmpty() && !favoritesOnly) {
                IconButton(onClick = { confirmClear = true }) { Icon(Icons.Rounded.Delete, contentDescription = "Clear history", tint = MaterialTheme.colorScheme.error) }
            }
        }
        OutlinedTextField(
            value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            singleLine = true, leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }, label = { Text("Search calculations") }
        )
        if (items.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (favoritesOnly) "No favorites yet" else "No calculations yet", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text("Your calculations will appear here and stay on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(items, key = { it.id }) { item ->
                    HistoryCard(
                        item = item,
                        onFavorite = { scope.launch { dao.update(item.copy(favorite = !item.favorite)) } },
                        onDelete = { scope.launch { dao.delete(item) } },
                        onRestore = { onRestore(item.expression) },
                        onCopy = {
                            context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("AURORA calculation", "${item.expression} = ${item.result}"))
                        },
                        onShare = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${item.expression} = ${item.result}")
                            }
                            context.startActivity(Intent.createChooser(share, "Share calculation"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(item: CalculationEntity, onFavorite: () -> Unit, onDelete: () -> Unit, onRestore: () -> Unit, onCopy: () -> Unit, onShare: () -> Unit) {
    AuroraCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp).clickable(onClick = onRestore)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.expression, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 2, fontSize = 14.sp)
                IconButton(onClick = onFavorite) {
                    Icon(if (item.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Toggle favorite", tint = if (item.favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onCopy) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy calculation", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, contentDescription = "Share calculation", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Text(item.result, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(item.timestamp)), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
