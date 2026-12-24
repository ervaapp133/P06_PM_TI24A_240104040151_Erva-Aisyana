package id.antasari.p06.wargahub.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import id.antasari.p06.wargahub.domain.*

@Composable
fun ReportsScreen(
    user: User,
    feed: Feed,
    newest: Boolean,
    add: () -> Unit,
    open: (Long) -> Unit,
    retry: () -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("SEMUA") }

    val rows = feed.rows.filter {
        (it.title.contains(search.trim(), true) || it.location.contains(search.trim(), true)) &&
            (filter == "SEMUA" || it.status == filter)
    }.let { if (newest) it else it.reversed() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (user.role == Role.WARGA) "Laporan saya" else "Semua laporan",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("reports_title")
                )
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    label = { Text("Cari judul atau lokasi") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search")
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("SEMUA") + Status.entries.map { it.name }).forEach { value ->
                        FilterChip(
                            selected = filter == value,
                            onClick = { filter = value },
                            label = { Text(value) }
                        )
                    }
                }
            }
            if (Policy.canCreate(user)) {
                item {
                    Action("Tambah Laporan", "tambah", click = add)
                }
            }
            when {
                feed.loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                feed.error != null -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ErrorText(feed.error)
                        OutlinedButton(
                            onClick = retry,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Coba lagi")
                        }
                    }
                }
                rows.isEmpty() -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoCard(
                            title = if (feed.rows.isEmpty()) "Belum ada laporan" else "Hasil tidak ditemukan",
                            text = if (feed.rows.isEmpty()) {
                                "Laporan tersimpan akan muncul di sini."
                            } else {
                                "Ubah kata pencarian atau pilih status SEMUA."
                            },
                            icon = Icons.Default.Search
                        )
                        TextButton(
                            onClick = {
                                search = ""
                                filter = "SEMUA"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset pencarian dan filter")
                        }
                    }
                }
                else -> items(rows, key = { it.id }) { r ->
                    ReportCard(r) { open(r.id) }
                }
            }
        }
    }
}
