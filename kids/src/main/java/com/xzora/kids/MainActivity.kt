package com.xzora.kids

import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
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
    var consent by remember { mutableStateOf(false) }
    var requested by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF3F7FA))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF3F7FA)) {
            Column(
                Modifier.fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Text("XZORA Kids", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Pendamping perangkat keluarga", color = Color.Gray, fontSize = 14.sp)

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Perangkat ini", color = Navy, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = Color(0xFFE5F1F8),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Devices, contentDescription = "Perangkat", tint = Blue, modifier = Modifier.size(25.dp))
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(model, color = Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text("Nama dan model terdeteksi otomatis", color = Color.Gray, fontSize = 12.sp)
                            }
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Terdeteksi",
                                tint = Color(0xFF299B72)
                            )
                        }
                        HorizontalDivider(color = Color(0xFFE8EDF0))
                        Text("Hubungkan ke keluarga", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(
                            "Perangkat akan muncul di XZORA Control setelah pemilik perangkat menyetujui permintaan koneksi.",
                            color = Color(0xFF536574), fontSize = 13.sp, lineHeight = 19.sp
                        )
                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(checked = consent, onCheckedChange = { consent = it })
                            Text(
                                "Saya memahami dan menyetujui perangkat ini ditautkan ke akun keluarga. Status koneksi akan terlihat.",
                                fontSize = 12.sp, color = Navy, modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                        Button(
                            onClick = { requested = true },
                            enabled = consent,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Izinkan koneksi perangkat", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (requested) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F1F8)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            "Permintaan koneksi disiapkan. Persetujuan dan sinkronisasi akun keluarga belum aktif sampai Firebase Authentication dan aturan database dikonfigurasi.",
                            color = Navy, modifier = Modifier.padding(16.dp), fontSize = 13.sp, lineHeight = 19.sp
                        )
                    }
                }
                UpdateCard()
                Spacer(Modifier.height(8.dp))
                Text(
                    "XZORA Kids tetap terlihat dan pemilik perangkat dapat menghapus aplikasi kapan saja.",
                    color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp
                )
            }
        }
    }
}
