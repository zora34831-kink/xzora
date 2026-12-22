package com.xzora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172B3A)
private val Blue = Color(0xFF3979A8)
private val Canvas = Color(0xFFF3F7FA)

data class ChildDevice(val name: String, val model: String, val status: String, val battery: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XzoraParent() }
    }
}

@Composable
private fun XzoraParent() {
    var selected by remember { mutableStateOf<ChildDevice?>(null) }
    var showPair by remember { mutableStateOf(false) }
    val devices = remember { mutableStateListOf<ChildDevice>() }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Canvas, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("XZORA", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("Family control", color = Color(0xFF718391), fontSize = 13.sp)
                    }
                    IconButton(onClick = { showPair = true }) { Icon(Icons.Outlined.Settings, "Pengaturan", tint = Ink) }
                }
                Spacer(Modifier.height(22.dp))
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("PERANGKAT KELUARGA", color = Color(0xFFB8D2E2), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(devices.size.toString(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        Text("Perangkat terhubung", color = Color(0xFFD0DCE4), fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { showPair = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF77B5D8)), shape = RoundedCornerShape(14.dp)) {
                            Text("Hubungkan perangkat", color = Ink)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Perangkat", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Semua", color = Blue, fontSize = 13.sp)
                }
                Spacer(Modifier.height(12.dp))
                if (devices.isEmpty()) {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Devices, null, tint = Blue, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("Belum ada perangkat", color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("Perangkat akan muncul setelah XZORA Kids dipasangkan dan disetujui.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(devices) { d ->
                        Card(onClick = { selected = d }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Devices, null, tint = Blue, modifier = Modifier.size(28.dp))
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(d.name, color = Ink, fontWeight = FontWeight.Bold)
                                    Text(d.model + " • " + d.status, color = Color.Gray, fontSize = 12.sp)
                                }
                                Text(d.battery, color = Ink, fontSize = 12.sp)
                            }
                        }
                    }
                }
                UpdateCard()\n                Spacer(Modifier.weight(1f))
                Text("XZORA • Kontrol keluarga yang transparan", color = Color(0xFF8A9AA5), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
            }
        }
        if (showPair) AlertDialog(
            onDismissRequest = { showPair = false },
            title = { Text("Hubungkan XZORA Kids") },
            text = { Text("Untuk keamanan, perangkat harus dipasangkan melalui persetujuan di aplikasi Kids. Daftar perangkat otomatis tampil setelah proses pairing dan sinkronisasi Firebase diaktifkan.") },
            confirmButton = { TextButton(onClick = { showPair = false }) { Text("Mengerti") } }
        )
        selected?.let { d -> AlertDialog(onDismissRequest = { selected = null }, title = { Text(d.name) }, text = { Text("Model: ${d.model}\nStatus: ${d.status}\nBaterai: ${d.battery}\n\nKontrol jarak jauh akan tersedia setelah koneksi Firebase dan izin perangkat dikonfigurasi.") }, confirmButton = { TextButton(onClick = { selected = null }) { Text("Tutup") } }) }
    }
}
