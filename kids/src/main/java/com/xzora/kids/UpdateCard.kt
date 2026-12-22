package com.xzora.kids

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UpdateCard() {
    val context = LocalContext.current
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var message by remember { mutableStateOf("Memeriksa pembaruan XZORA…") }
    var busy by remember { mutableStateOf(false) }
    var showPopup by remember { mutableStateOf(false) }

    fun check() {
        busy = true
        InAppUpdater.check(context) { result ->
            (context as? Activity)?.runOnUiThread {
                busy = false
                result.fold(
                    onSuccess = {
                        release = it
                        message = if (it == null) "XZORA sudah menggunakan versi terbaru." else "Versi ${it.version} tersedia."
                        showPopup = it != null
                    },
                    onFailure = {
                        message = "Tidak dapat memeriksa pembaruan. Periksa koneksi internet."
                    }
                )
            }
        }
    }

    LaunchedEffect(Unit) { check() }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Pembaruan XZORA", fontWeight = FontWeight.SemiBold)
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { check() }, enabled = !busy) {
                Text(if (busy) "Memeriksa…" else "Periksa")
            }
        }
    }

    val item = release
    if (showPopup && item != null) {
        AlertDialog(
            onDismissRequest = { showPopup = false },
            containerColor = Color(0xFF18283D),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("XZORA", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("PEMBARUAN TERSEDIA", color = Color(0xFF9FC9FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Versi ${item.version}", color = Color(0xFFD7E4F4), fontSize = 13.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Yang baru di versi ini", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(
                        item.notes.ifBlank { "Peningkatan performa dan perbaikan aplikasi." },
                        color = Color(0xFFD0DCEC),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Tekan Izinkan Pembaruan untuk membuka pengaturan izin instalasi Android.",
                        color = Color(0xFF9EADC2),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val info = InAppUpdater.openInstallPermissionSettings(context)
                            if (info != null) Toast.makeText(context, info, Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Izinkan Pembaruan")
                    }
                    Button(
                        onClick = {
                            val result = InAppUpdater.installDownloaded(context, item.version)
                            when {
                                result == null -> showPopup = false
                                result.startsWith("Belum ada file") ||
                                    result.startsWith("Unduhan tidak ditemukan") ||
                                    result.startsWith("Unduhan gagal") -> {
                                    try {
                                        InAppUpdater.download(context, item)
                                        Toast.makeText(
                                            context,
                                            "Unduhan dimulai. Setelah selesai, tekan Unduh lagi untuk melanjutkan pemasangan.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Gagal mengunduh: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                                else -> Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3478E5))
                    ) {
                        Text("Unduh", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { showPopup = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tutup", color = Color(0xFFB7C6D9))
                    }
                }
            },
            dismissButton = null
        )
    }
}
