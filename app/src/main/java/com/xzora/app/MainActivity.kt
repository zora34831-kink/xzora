package com.xzora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF14243A)
private val Blue = Color(0xFF4169E1)
private val Canvas = Color(0xFFF3F6FC)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XzoraApp() }
    }
}

@Composable
private fun XzoraApp() {
    var page by remember { mutableStateOf("Beranda") }
    var pairingCode by remember { mutableStateOf("") }
    var showPairInfo by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Canvas, surface = Color.White)) {
        Scaffold(containerColor = Canvas, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Beranda", "Perangkat", "Aktivitas", "Pengaturan").forEach { item ->
                    val icon = when(item) {
                        "Beranda" -> Icons.Rounded.Home
                        "Perangkat" -> Icons.Rounded.Devices
                        "Aktivitas" -> Icons.Rounded.History
                        else -> Icons.Rounded.Settings
                    }
                    NavigationBarItem(selected = page == item, onClick = { page = item },
                        icon = { Icon(icon, contentDescription = item) }, label = { Text(item, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("XZORA", color = Blue, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            Text(when(page) {
                                "Perangkat" -> "Perangkat keluarga"
                                "Aktivitas" -> "Riwayat aktivitas"
                                "Pengaturan" -> "Pengaturan"
                                else -> "Ruang aman keluarga"
                            }, color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.size(44.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Shield, contentDescription = "XZORA", tint = Blue)
                        }
                    }
                }
                when(page) {
                    "Beranda" -> {
                        item {
                            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Text("STATUS KELUARGA", color = Color(0xFFB9C9E8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Belum ada perangkat terhubung", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Text("Pasangkan XZORA Kids untuk mulai berbagi status perangkat secara terbuka.", color = Color(0xFFD7E0F2), fontSize = 13.sp)
                                    Button(onClick = { page = "Perangkat" }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy)) {
                                        Text("Pasangkan perangkat")
                                    }
                                }
                            }
                        }
                        item { Text("Akses cepat", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                QuickTile("Lokasi", Icons.Rounded.LocationOn, Modifier.weight(1f)) { page = "Perangkat" }
                                QuickTile("Pesan", Icons.Rounded.Message, Modifier.weight(1f)) { page = "Perangkat" }
                                QuickTile("Riwayat", Icons.Rounded.History, Modifier.weight(1f)) { page = "Aktivitas" }
                            }
                        }
                        item {
                            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text("Mode kehilangan", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("Penanda perangkat hilang akan menjadi pemberitahuan yang terlihat dan tidak menonaktifkan panggilan darurat.", color = Muted, fontSize = 13.sp)
                                    OutlinedButton(onClick = { page = "Perangkat" }, enabled = false) { Text("Perlu perangkat terhubung") }
                                }
                            }
                        }
                    }
                    "Perangkat" -> {
                        item {
                            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Hubungkan XZORA Kids", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                    Text("Buka XZORA Kids di perangkat yang ingin dipasangkan, lalu masukkan kode yang terlihat di sana.", color = Muted, fontSize = 13.sp)
                                    OutlinedTextField(value = pairingCode, onValueChange = { pairingCode = it.filter(Char::isDigit).take(6) },
                                        label = { Text("Kode 6 angka") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = { showPairInfo = true }, enabled = pairingCode.length == 6, modifier = Modifier.fillMaxWidth()) {
                                        Text("Periksa kode pemasangan")
                                    }
                                    Text("Pemasangan online belum aktif: server keluarga belum dikonfigurasi.", color = Color(0xFF9A641A), fontSize = 12.sp)
                                }
                            }
                        }
                        item {
                            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.PhoneAndroid, tint = Blue, contentDescription = null)
                                        Spacer(Modifier.width(10.dp))
                                        Text("Belum ada perangkat", color = Navy, fontWeight = FontWeight.Bold)
                                    }
                                    Text("Perangkat akan muncul setelah kode diverifikasi oleh layanan pemasangan.", color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    "Aktivitas" -> {
                        item {
                            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.History, tint = Blue, contentDescription = null)
                                    Text("Belum ada aktivitas", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Text("Riwayat lokasi, status baterai, dan perubahan pengaturan tampil setelah perangkat terhubung dan menyetujui berbagi data.", color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Privasi dan keamanan", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Text("XZORA menampilkan indikator pengawasan pada perangkat anak. Kamera dan mikrofon tidak direkam dari jarak jauh.", color = Muted, fontSize = 13.sp)
                                    HorizontalDivider()
                                    Text("Kontrol perangkat", color = Navy, fontWeight = FontWeight.SemiBold)
                                    Text("Tidak ada penguncian paksa yang menutup akses darurat, pengaturan keamanan sistem, atau kemampuan pemilik perangkat untuk menghentikan pengawasan.", color = Muted, fontSize = 13.sp)
                                    Text("Versi 1.0.0 • XZORA", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        if(showPairInfo) AlertDialog(onDismissRequest = { showPairInfo = false },
            title = { Text("Layanan belum disiapkan") },
            text = { Text("Kode sudah terisi, tetapi verifikasi lintas perangkat memerlukan URL dan aturan keamanan Firebase. Belum ada perangkat yang dipasangkan.") },
            confirmButton = { TextButton(onClick = { showPairInfo = false }) { Text("Mengerti") } })
    }
}

@Composable
private fun QuickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(vertical = 16.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Blue)
            Text(label, color = Navy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
