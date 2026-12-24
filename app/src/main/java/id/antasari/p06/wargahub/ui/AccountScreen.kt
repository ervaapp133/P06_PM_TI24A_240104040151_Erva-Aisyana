package id.antasari.p06.wargahub.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.antasari.p06.wargahub.data.Settings
import id.antasari.p06.wargahub.domain.User
import id.antasari.p06.wargahub.platform.Notifier

@Composable
private fun SettingRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    enabled: Boolean,
    change: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = change,
            enabled = enabled,
            modifier = Modifier.semantics { contentDescription = title }
        )
    }
}

@Composable
fun AccountScreen(
    user: User,
    s: Settings,
    busy: Boolean,
    authBusy: Boolean,
    vm: AppViewModel,
    notifier: Notifier
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var allowed by remember { mutableStateOf(notifier.allowed()) }
    var consent by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf(false) }
    var logout by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
        allowed = notifier.allowed()
        if (allowed) {
            vm.saveSettings(s.copy(notifications = true))
        } else {
            vm.notify("Notifikasi belum diizinkan. Fitur laporan tetap dapat digunakan.")
        }
    }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) allowed = notifier.allowed()
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }

    Page {
        Text(
            "Akun dan privasi",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag("account_title")
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        user.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Text(
                        "Peran: ${user.role.name} • Akun demo lokal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Preferensi aplikasi", style = MaterialTheme.typography.titleMedium)
                SettingRow("Tema gelap", Icons.Default.DarkMode, s.dark, !busy) {
                    vm.saveSettings(s.copy(dark = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow("Urutan ID terbaru dahulu", Icons.Default.SwapVert, s.newest, !busy) {
                    vm.saveSettings(s.copy(newest = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(
                    "Notifikasi bukti simpan lokal",
                    Icons.Default.Notifications,
                    s.notifications && allowed,
                    !busy
                ) { on ->
                    if (!on) vm.saveSettings(s.copy(notifications = false)) else consent = true
                }
                Text(
                    text = if (allowed) {
                        "Izin sistem tersedia; notifikasi tetap mengikuti pilihan Anda."
                    } else {
                        "Notifikasi sistem belum aktif. Fitur utama tetap tersedia."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = {
                val shown = s.notifications && notifier.send()
                vm.notify(
                    if (shown) {
                        "Notifikasi uji dikirim."
                    } else {
                        "Aktifkan pilihan dan izin notifikasi dahulu."
                    }
                )
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Uji notifikasi")
        }

        OutlinedButton(
            onClick = {
                try {
                    context.startActivity(
                        Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                } catch (_: Exception) {
                    vm.notify("Setelan tidak tersedia pada perangkat ini.")
                }
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buka setelan notifikasi")
        }

        TextButton(
            onClick = { privacy = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Baca privasi dan penyimpanan data")
        }

        Action("Keluar", "keluar", !authBusy && !busy) { logout = true }

        Text(
            "Logout tidak menghapus laporan. Setelah proses aplikasi berakhir, login ulang diperlukan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        InfoCard(
            title = "Pengembang Praktikum 06",
            text = "$DEVELOPER_NAME ($DEVELOPER_NIM)\n$DEVELOPER_CLASS\nPraktikum Pemrograman Mobile (PTI23043)",
            icon = Icons.Default.Person
        )
    }

    if (consent) {
        AlertDialog(
            onDismissRequest = { consent = false },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            title = { Text("Aktifkan notifikasi?") },
            text = {
                Text(
                    "Notifikasi hanya memberi bukti operasi lokal. " +
                        "Tidak memuat judul, lokasi, atau identitas. Menolak tidak menghalangi laporan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        consent = false
                        if (notifier.allowed()) {
                            vm.saveSettings(s.copy(notifications = true))
                        } else if (Build.VERSION.SDK_INT >= 33) {
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            vm.notify("Aktifkan notifikasi melalui setelan sistem bila diperlukan.")
                        }
                    }
                ) {
                    Text("Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { consent = false }) { Text("Nanti") }
            }
        )
    }

    if (privacy) PrivacyDialog { privacy = false }

    if (logout) {
        AlertDialog(
            onDismissRequest = { logout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Sesi ditutup; laporan lokal tetap disimpan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        logout = false
                        vm.logout()
                    },
                    modifier = Modifier.testTag("keluar_konfirmasi")
                ) {
                    Text("Ya, keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { logout = false }) { Text("Batal") }
            }
        )
    }
}
