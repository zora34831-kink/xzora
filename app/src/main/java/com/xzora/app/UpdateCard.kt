package com.xzora.app

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val UpdatePaper = Color(0xFFF3EEE6)
private val UpdateInk = Color(0xFF111111)
private val UpdateAccent = Color(0xFFFFD500)
private val UpdateMuted = Color(0xFF77716A)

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
                    onFailure = { message = "Tidak dapat memeriksa pembaruan. Periksa koneksi internet." }
                )
            }
        }
    }

    LaunchedEffect(Unit) { check() }

    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, UpdateInk),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("PEMBARUAN XZORA", color = UpdateInk, fontWeight = FontWeight.Black, fontSize = 12.sp)
                Text(message, color = UpdateMuted, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { check() }, enabled = !busy) {
                Text(if (busy) "MEMERIKSA…" else "PERIKSA", color = UpdateInk, fontWeight = FontWeight.Bold)
            }
        }
    }

    val item = release
    if (showPopup && item != null) {
        Dialog(
            onDismissRequest = { showPopup = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(max = 560.dp)
                    .border(BorderStroke(2.dp, UpdateInk), RoundedCornerShape(10.dp))
                    .background(UpdatePaper, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().border(BorderStroke(1.5.dp, UpdateInk), RoundedCornerShape(6.dp))
                ) {
                    Column(
                        Modifier.fillMaxWidth().background(UpdateAccent, RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("XZORA", color = UpdateInk, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("PEMBARUAN TERSEDIA", color = UpdateInk, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Row(
                        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 11.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("VERSI TERBARU", color = UpdateMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(item.version, color = UpdateInk, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }

                Text("YANG BARU", color = UpdateInk, fontSize = 12.sp, fontWeight = FontWeight.Black)

                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState())
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .border(BorderStroke(1.5.dp, UpdateInk), RoundedCornerShape(6.dp))
                        .padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                            Text("• Tampilan XZORA Control diperbarui dengan gaya khas XZORA.", color = UpdateInk, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp))
                            Text("• Panel perangkat dan menu kontrol ditata lebih rapi.", color = UpdateInk, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp))
                            Text("• Popup pembaruan dibuat lebih jelas dan mudah digunakan.", color = UpdateInk, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp))
                            Text("• Proses unduh APK dan pengaturan izin pemasangan dirapikan.", color = UpdateInk, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp))
                            Text("• Perbaikan kecil pada stabilitas aplikasi.", color = UpdateInk, fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp))
                    Text(
                        "Untuk memasang pembaruan, izinkan XZORA memasang aplikasi melalui pengaturan Android. Setelah unduhan selesai, buka kembali popup ini untuk melanjutkan.",
                        color = UpdateMuted, fontSize = 10.sp,
                        style = androidx.compose.ui.text.TextStyle(lineHeight = 14.sp)
                    )
                }

                OutlinedButton(
                    onClick = {
                        val info = InAppUpdater.openInstallPermissionSettings(context)
                        if (info != null) Toast.makeText(context, info, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, UpdateInk),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UpdateInk)
                ) { Text("IZINKAN PEMBARUAN", fontWeight = FontWeight.Black, fontSize = 11.sp) }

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
                                    Toast.makeText(context, "Unduhan dimulai. Setelah selesai, tekan Unduh lagi untuk melanjutkan pemasangan.", Toast.LENGTH_LONG).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Gagal mengunduh: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                            else -> Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UpdateAccent, contentColor = UpdateInk)
                ) { Text("UNDUH", fontWeight = FontWeight.Black, fontSize = 12.sp) }

                TextButton(onClick = { showPopup = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("TUTUP", color = UpdateMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
