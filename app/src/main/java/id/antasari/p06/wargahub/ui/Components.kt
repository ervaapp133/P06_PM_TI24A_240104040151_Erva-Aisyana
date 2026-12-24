package id.antasari.p06.wargahub.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

const val DEVELOPER_NAME = "Erva Aisyana"
const val DEVELOPER_NIM = "240104040151"
const val DEVELOPER_CLASS = "TI24A • Teknologi Informasi UIN Antasari Banjarmasin"

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (icon != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (container, content, icon) = when (status) {
        "DIPROSES" -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Default.Schedule
        )
        "SELESAI" -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Default.CheckCircle
        )
        else -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Default.FiberNew
        )
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = container
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelLarge,
                color = content
            )
        }
    }
}

fun categoryIcon(category: String): ImageVector = when (category) {
    "Jalan" -> Icons.Default.DirectionsCar
    "Sampah" -> Icons.Default.DeleteOutline
    "Lampu" -> Icons.Default.Lightbulb
    "Drainase" -> Icons.Default.WaterDrop
    else -> Icons.Default.Category
}

@Composable
fun Action(text: String, tag: String, enabled: Boolean = true, click: () -> Unit) {
    Button(
        onClick = click,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(tag)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ErrorText(text: String, tag: String = "error") {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Perhatian: $text",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .testTag(tag)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

const val PRIVACY = """WargaHub P06 adalah simulasi layanan pada satu perangkat.
Akun demo bukan identitas warga terverifikasi. Laporan disimpan di database privat aplikasi;
semua akun demo berbagi perangkat ini. Warga hanya melihat laporannya melalui aturan aplikasi,
sedangkan petugas demo dapat membaca semua laporan dan memperbarui status simulasi.
Gunakan data fiktif; jangan menulis NIK, kata sandi, alamat rumah rinci, atau data sensitif.
Aplikasi tidak mengirim data ke server. Tidak ada akses kamera, kontak, lokasi, atau galeri.
Izin notifikasi bersifat pilihan. Notifikasi hanya berisi pesan umum tanpa isi laporan.
Tema, urutan, dan pilihan notifikasi disimpan pada perangkat; kata sandi dan sesi tidak disimpan.
Logout mengakhiri sesi, tetapi tidak menghapus laporan. Warga dapat menghapus laporan miliknya
yang berstatus BARU. Status setelah itu merupakan simulasi tindak lanjut pada perangkat ini.
Force stop mengakhiri sesi; login ulang diperlukan. Clear storage/uninstall dapat menghapus data.
Penyimpanan privat bukan enkripsi database dan bukan pengganti otorisasi server."""

@Composable
fun PrivacyDialog(close: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        icon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
        title = { Text("Privasi dan batas simulasi") },
        text = {
            Text(
                PRIVACY,
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = close) { Text("Tutup") }
        }
    )
}
