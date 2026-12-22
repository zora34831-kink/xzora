package com.xzora.kids

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KidsSetup() }
    }
}

@Composable
private fun KidsSetup() {
    var nickname by remember { mutableStateOf("") }
    val pairingCode = remember { (100000..999999).random().toString() }
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF4169E1))) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("XZORA Kids", color = Color(0xFF4169E1), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            Text("Siapkan perangkat", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Aplikasi ini membantu keluarga mengatur waktu layar dan kebiasaan digital secara terbuka.")
            OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("Nama perangkat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kode pemasangan", fontWeight = FontWeight.SemiBold)
                    Text(pairingCode, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                    Text("Bagikan kode ini kepada orang tua untuk memulai pemasangan.", fontSize = 13.sp)
                }
            }
            Text("Status izin: belum ada izin khusus yang diminta.", color = Color.Gray, fontSize = 12.sp)
            Text("Pengaturan kontrol akan meminta persetujuan dan menampilkan statusnya di perangkat ini.", color = Color.Gray, fontSize = 12.sp)
        }
    }
}
