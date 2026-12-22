package com.xzora.kids

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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

private val Blue = Color(0xFF4169E1)
private val Navy = Color(0xFF14243A)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("xzora_kids", Context.MODE_PRIVATE)
        val code = prefs.getString("pair_code", null) ?: (100000..999999).random().toString().also {
            prefs.edit().putString("pair_code", it).apply()
        }
        setContent { KidsHome(code) }
    }
}

@Composable
private fun KidsHome(pairingCode: String) {
    var deviceName by remember { mutableStateOf("Perangkat saya") }
    var shareStatus by remember { mutableStateOf(false) }
    var shareLocation by remember { mutableStateOf(false) }
    var allowNotices by remember { mutableStateOf(true) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF3F6FC), surface = Color.White)) {
        Scaffold(containerColor = Color(0xFFF3F6FC)) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = Blue)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("XZORA KIDS", color = Blue, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text("Pendamping keluarga", color = Muted, fontSize = 12.sp)
                    }
                }
                Text("Perangkat tetap milikmu.", color = Navy, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Kamu bisa melihat data apa yang dibagikan dan mengubah izin di bawah ini.", color = Muted, fontSize = 14.sp)
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("KODE PEMASANGAN", color = Color(0xFFB9C9E8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(pairingCode, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                        Text("Berikan kode ini kepada orang tua untuk meminta pemasangan.", color = Color(0xFFD7E0F2), fontSize = 12.sp)
                    }
                }
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Pengaturan berbagi", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        OutlinedTextField(value = deviceName, onValueChange = { deviceName = it.take(24) },
                            label = { Text("Nama perangkat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        HorizontalDivider()
                        SettingRow("Bagikan status perangkat", "Status koneksi dan baterai setelah tersambung.", shareStatus) { shareStatus = it }
                        SettingRow("Bagikan lokasi", "Lokasi hanya dibagikan setelah izin Android diberikan.", shareLocation) { shareLocation = it }
                        SettingRow("Tampilkan pesan keluarga", "Pesan orang tua tampil sebagai pemberitahuan.", allowNotices) { allowNotices = it }
                    }
                }
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF0FF))) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Blue)
                        Spacer(Modifier.width(10.dp))
                        Text("Server belum terhubung. Pilihan di atas masih bersifat lokal dan belum mengirim data ke siapa pun.", color = Navy, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("XZORA Kids • Status pengawasan selalu terlihat", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, detail: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Navy, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
