package id.antasari.p06.wargahub.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import id.antasari.p06.wargahub.domain.*

@Composable
private fun DraftField(
    value: String,
    label: String,
    tag: String,
    error: String?,
    enabled: Boolean,
    multi: Boolean = false,
    change: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        label = { Text(label) },
        enabled = enabled,
        singleLine = !multi,
        minLines = if (multi) 4 else 1,
        isError = error != null,
        shape = MaterialTheme.shapes.small,
        supportingText = { if (error != null) Text(error) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

@Composable
fun FormScreen(id: Long, s: FormState, vm: FormViewModel) {
    BackHandler(enabled = s.busy) { /* Tunggu operasi database selesai. */ }
    Page {
        Text(
            text = if (id == 0L) "Buat laporan" else "Ubah laporan #$id",
            style = MaterialTheme.typography.titleLarge
        )
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    "Data latihan disimpan pada perangkat; belum dikirim ke kelurahan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        if (s.loading) CircularProgressIndicator()
        if (s.message != null) ErrorText(s.message)

        val enabled = s.editable && !s.busy && !s.loading

        DraftField(s.draft.title, "Judul", "judul", s.errors["title"], enabled) { value ->
            vm.change { it.copy(title = value) }
        }

        Text("Kategori", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Validation.categories.forEach { c ->
                FilterChip(
                    selected = s.draft.category == c,
                    onClick = { vm.change { it.copy(category = c) } },
                    enabled = enabled,
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(c),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text(c) },
                    modifier = Modifier.testTag("kategori_$c")
                )
            }
        }
        s.errors["category"]?.let { ErrorText(it) }

        DraftField(s.draft.location, "Lokasi umum", "lokasi", s.errors["location"], enabled) { value ->
            vm.change { it.copy(location = value) }
        }

        DraftField(
            s.draft.description,
            "Deskripsi",
            "deskripsi",
            s.errors["description"],
            enabled,
            multi = true
        ) { value ->
            vm.change { it.copy(description = value) }
        }

        Action(
            text = if (s.busy) "Menyimpan..." else "Simpan ke Perangkat",
            tag = "simpan",
            enabled = enabled
        ) {
            vm.save()
        }
    }
}

@Composable
fun DetailScreen(user: User, s: DetailState, vm: DetailViewModel, edit: (Long) -> Unit) {
    var deleting by remember { mutableStateOf(false) }
    BackHandler(enabled = s.busy) {}

    Page {
        Text(
            "Rincian laporan",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag("detail_title")
        )
        if (s.loading) CircularProgressIndicator()
        s.message?.let { ErrorText(it) }

        val r = s.row
        if (r == null && !s.loading) {
            OutlinedButton(
                onClick = vm::reload,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Muat ulang")
            }
        }

        r?.let {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = categoryIcon(r.category),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                r.category,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        StatusBadge(r.status)
                    }

                    Text(r.title, style = MaterialTheme.typography.titleLarge)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            r.location,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text("Status: ${r.status}", style = MaterialTheme.typography.titleMedium)
                    Text(r.description, style = MaterialTheme.typography.bodyLarge)

                    Text(
                        "ID ${r.id} • ${dateText(r.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                "Tersimpan lokal. Status merupakan simulasi tindak lanjut.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (Policy.canEdit(user, r.ownerId, r.state())) {
                Action("Ubah laporan", "ubah", !s.busy) { edit(r.id) }
                OutlinedButton(
                    onClick = { deleting = true },
                    enabled = !s.busy,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hapus")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Hapus laporan")
                }
            }

            if (Policy.canAdvance(user, r.state())) {
                Action(
                    text = "Ubah ke ${Policy.next(r.state()).name}",
                    tag = "status",
                    enabled = !s.busy
                ) {
                    vm.act(false)
                }
            }

            if (user.role == Role.WARGA && r.state() != Status.BARU) {
                InfoCard(
                    title = "Laporan terkunci",
                    text = "Laporan yang sudah diproses tidak dapat diubah atau dihapus oleh warga.",
                    icon = Icons.Default.Info
                )
            }
        }

        if (s.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }

    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("Hapus laporan?") },
            text = { Text("Catatan ini akan dihapus dari perangkat.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleting = false
                        vm.act(true)
                    },
                    modifier = Modifier.testTag("hapus_konfirmasi")
                ) {
                    Text("Ya, hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = false }) { Text("Batal") }
            }
        )
    }
}
