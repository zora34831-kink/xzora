package com.xzora.kids

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun UpdateCard() {
    val context = LocalContext.current
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var message by remember { mutableStateOf("Tekan Periksa untuk mengecek versi terbaru.") }
    var busy by remember { mutableStateOf(false) }
    fun check() {
        busy = true
        InAppUpdater.check(context) { result ->
            (context as? Activity)?.runOnUiThread {
                busy = false
                result.fold(
                    onSuccess = {
                        release = it
                        message = if (it == null) "Aplikasi sudah menggunakan versi terbaru." else "Versi ${it.version} tersedia."
                    },
                    onFailure = { message = "Tidak dapat memeriksa pembaruan: ${it.message ?: "koneksi bermasalah"}" }
                )
            }
        }
    }
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Pembaruan aplikasi", style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            release?.let { item ->
                Text(item.notes.ifBlank { "Pembaruan terbaru tersedia." }, style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    try {
                        InAppUpdater.download(context, item)
                        Toast.makeText(context, "Unduhan dimulai. Tunggu sampai selesai.", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        message = "Gagal memulai unduhan: ${e.message}"
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Unduh versi ${item.version}") }
            }
            OutlinedButton(onClick = {
                val error = InAppUpdater.installDownloaded(context)
                if (error != null) Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }, modifier = Modifier.fillMaxWidth()) { Text("Pasang pembaruan yang diunduh") }
            TextButton(onClick = { check() }, enabled = !busy) { Text(if (busy) "Memeriksa…" else "Periksa pembaruan") }
        }
    }
}
