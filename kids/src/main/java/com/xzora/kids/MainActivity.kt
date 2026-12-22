package com.xzora.kids

import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF172B3A)
private val Blue = Color(0xFF3979A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KidsSetup(Build.MODEL ?: "Android") }
    }
}

@Composable
private fun KidsSetup(model: String) {
    var deviceName by remember { mutableStateOf("") }
    var familyCode by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF3F7FA))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF3F7FA)) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Spacer(Modifier.height(18.dp))
                Text("XZORA Kids", color = Navy, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Pendamping perangkat keluarga", color = Color.Gray)
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Pendaftaran perangkat", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        OutlinedTextField(value = deviceName, onValueChange = { deviceName = it }, label = { Text("Nama perangkat") }, placeholder = { Text("Contoh: HP Anak") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = familyCode, onValueChange = { familyCode = it }, label = { Text("Kode keluarga dari orang tua") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text("Model terdeteksi: $model", color = Color.Gray, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = consent, onCheckedChange = { consent = it })
                            Text("Saya memahami perangkat ini akan terhubung ke akun keluarga dan status koneksi ditampilkan.", fontSize = 12.sp, color = Navy)
                        }
                        Button(onClick = { sent = true }, enabled = deviceName.isNotBlank() && familyCode.isNotBlank() && consent, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Text("Ajukan pemasangan")
                        }
                    }
                }
                if (sent) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F1F8)), shape = RoundedCornerShape(18.dp)) {
                        Text("Permintaan disiapkan. Sinkronisasi belum aktif sampai Firebase Authentication, aturan database, dan persetujuan perangkat keluarga dikonfigurasi.", color = Navy, modifier = Modifier.padding(16.dp), fontSize = 13.sp)
                    }
                }
                UpdateCard()\n                Spacer(Modifier.weight(1f))
                Text("Aplikasi ini tidak menyembunyikan dirinya dan tidak menghalangi pemilik perangkat untuk menghapusnya.", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}
