package id.antasari.p06.wargahub.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.antasari.p06.wargahub.data.ReportEntity
import id.antasari.p06.wargahub.domain.*
import java.text.DateFormat
import java.util.Date

fun dateText(value: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(value))

@Composable
fun ReportCard(r: ReportEntity, open: () -> Unit) {
    Card(
        onClick = open,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_${r.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIcon(r.category),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = r.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusBadge(r.status)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${r.category} • ${r.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID ${r.id} • ${dateText(r.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HomeScreen(
    user: User,
    feed: Feed,
    add: () -> Unit,
    list: () -> Unit,
    open: (Long) -> Unit,
    retry: () -> Unit
) {
    Page {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "RUANG ${user.role.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Halo, ${user.name}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("home_title")
                )
                Text(
                    text = if (user.role == Role.WARGA) {
                        "Laporan Anda tersimpan pada perangkat ini."
                    } else {
                        "Tindak lanjut di sini adalah simulasi, bukan proses kelurahan daring."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }

        when {
            feed.loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            feed.error != null -> {
                ErrorText(feed.error)
                OutlinedButton(
                    onClick = retry,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Coba lagi")
                }
            }
            else -> {
                val baru = feed.rows.count { it.status == "BARU" }
                val diproses = feed.rows.count { it.status == "DIPROSES" }
                val selesai = feed.rows.count { it.status == "SELESAI" }

                Text(
                    text = "Ringkasan laporan (${feed.rows.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile("Baru", baru, Modifier.weight(1f))
                    StatTile("Diproses", diproses, Modifier.weight(1f))
                    StatTile("Selesai", selesai, Modifier.weight(1f))
                }

                if (Policy.canCreate(user)) {
                    Action("Buat Laporan", "buat", click = add)
                }
                OutlinedButton(
                    onClick = list,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Lihat semua laporan")
                }

                Text("Laporan terbaru", style = MaterialTheme.typography.titleLarge)
                if (feed.rows.isEmpty()) {
                    InfoCard(
                        title = "Belum ada laporan",
                        text = "Mulai dengan catatan fiktif pertama menggunakan tombol Buat Laporan.",
                        icon = Icons.Default.EditNote
                    )
                }
                feed.rows.take(3).forEach { r ->
                    ReportCard(r) { open(r.id) }
                }
            }
        }
    }
}

data class ServiceInfo(val title: String, val body: String, val icon: ImageVector)

private val services = listOf(
    ServiceInfo(
        title = "Panduan laporan",
        body = "Tulis judul yang jelas, kategori, lokasi umum, dan deskripsi faktual. " +
            "Gunakan data fiktif dalam praktikum. Tekan Simpan ke Perangkat setelah isian lengkap.",
        icon = Icons.AutoMirrored.Filled.MenuBook
    ),
    ServiceInfo(
        title = "Alur tindak lanjut",
        body = "Warga membuat laporan BARU. Petugas demo mengubahnya menjadi " +
            "DIPROSES lalu SELESAI. Semua perubahan terjadi pada database perangkat yang sama.",
        icon = Icons.Default.Timeline
    ),
    ServiceInfo(
        title = "Pertanyaan umum",
        body = "Tidak ada biaya atau pendaftaran akun. Akun demo ditentukan modul. " +
            "Fitur utama dapat dipakai tanpa internet. Data dapat hilang bila penyimpanan aplikasi dihapus.",
        icon = Icons.AutoMirrored.Filled.HelpOutline
    ),
    ServiceInfo(
        title = "Bantuan penggunaan",
        body = "Jika login gagal, periksa akun demo. Jika laporan tidak terlihat, " +
            "periksa akun yang aktif, pencarian, dan filter status. Catat error tanpa merekam kata sandi.",
        icon = Icons.Default.SupportAgent
    )
)

@Composable
fun ServicesScreen() {
    var selected by remember { mutableStateOf<ServiceInfo?>(null) }
    Page {
        Text(
            "Layanan dan panduan",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag("services_title")
        )
        Text(
            "Informasi bantuan lokal untuk memakai WargaHub.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        services.forEach { s ->
            Card(
                onClick = { selected = s },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = s.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Buka panduan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    selected?.let { s ->
        AlertDialog(
            onDismissRequest = { selected = null },
            icon = { Icon(s.icon, contentDescription = null) },
            title = { Text(s.title) },
            text = { Text(s.body) },
            confirmButton = {
                TextButton(onClick = { selected = null }) { Text("Tutup") }
            }
        )
    }
}
