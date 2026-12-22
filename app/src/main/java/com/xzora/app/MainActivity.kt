package com.xzora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17243A)
private val Blue = Color(0xFF4169E1)
private val Surface = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XzoraHome() }
    }
}

@Composable
private fun XzoraHome() {
    var tab by remember { mutableStateOf("Beranda") }
    var code by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Surface, surface = Color.White)) {
        Scaffold(containerColor = Surface, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Beranda", "Perangkat", "Aktivitas", "Pengaturan").forEach {
                    NavigationBarItem(selected = tab == it, onClick = { tab = it }, icon = {}, label = { Text(it, fontSize = 11.sp) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("XZORA", color = Blue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(when(tab) { "Perangkat" -> "Perangkat keluarga"; "Aktivitas" -> "Ringkasan aktivitas"; "Pengaturan" -> "Pengaturan keluarga"; else -> "Pantau dengan bijak." }, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Hubungkan perangkat anak", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                        Text("Masukkan kode pemasangan yang ditampilkan di aplikasi XZORA Kids.", color = Color.Gray)
                        OutlinedTextField(value = code, onValueChange = { code = it.take(8) }, label = { Text("Kode pemasangan") }, singleLine = true)
                        Button(onClick = { }, enabled = code.length >= 6, modifier = Modifier.fillMaxWidth()) { Text("Hubungkan perangkat") }
                        Text("Koneksi akun dan sinkronisasi server akan diaktifkan pada tahap integrasi berikutnya.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF0FF))) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Privasi dan keterbukaan", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Perangkat anak menampilkan status pengawasan dan izin yang aktif. Tidak ada perekaman kamera atau mikrofon secara diam-diam.", color = Ink)
                    }
                }
            }
        }
    }
}
