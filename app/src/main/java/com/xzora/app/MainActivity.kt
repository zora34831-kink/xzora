package com.xzora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFF3EEE6)
private val Black = Color(0xFF111111)
private val Yellow = Color(0xFFFFD500)
private val Muted = Color(0xFF77716A)
private val Pink = Color(0xFFFF77A8)
private val BlueTile = Color(0xFF6597F4)
private val Green = Color(0xFF18C99B)
private val Orange = Color(0xFFFF9D18)

private enum class Panel(val heading: String) {
    FLASH("SENTER"),
    SCREEN("LOCK LAYAR"),
    APPS("PILIH APLIKASI"),
    LOCK_V2("LOCK V2 (BETA)"),
    CAMERA("KAMERA"),
    ACTIVITY("AKTIVITAS"),
    SETTINGS("PENGATURAN")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XzoraControl() }
    }
}

@Composable
private fun XzoraControl() {
    var panel by remember { mutableStateOf<Panel?>(null) }
    var selectedDevice by remember { mutableStateOf("BELUM ADA PERANGKAT") }
    var flashlight by remember { mutableStateOf(false) }
    var flashAlert by remember { mutableStateOf(false) }
    var lockEnabled by remember { mutableStateOf(false) }
    var lockV2Enabled by remember { mutableStateOf(false) }
    var cameraMode by remember { mutableStateOf("BELUM TERHUBUNG") }

    MaterialTheme(colorScheme = lightColorScheme(primary = Yellow, background = Paper, surface = Paper)) {
        Surface(Modifier.fillMaxSize(), color = Paper) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    RetroButton("←", Modifier.size(34.dp), onClick = {}) 
                    Box(Modifier.weight(1f).height(36.dp).background(Yellow).borderRetro().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                        Text(selectedDevice, color = Black, fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    }
                    RetroButton("⋮", Modifier.size(34.dp), onClick = { panel = Panel.SETTINGS })
                }

                Column(Modifier.fillMaxWidth().background(Color.White).borderRetro().padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("▣  STATUS PERANGKAT", color = Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Perangkat belum terhubung", color = Black, fontSize = 11.sp)
                    Text("BATERAI  --", color = Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().height(9.dp).borderRetro().padding(1.dp)) {
                        Box(Modifier.fillMaxWidth(0.02f).fillMaxHeight().background(Green))
                    }
                    Text("!  Instal XZORA Kids dan setujui koneksi perangkat untuk memulai.", color = Color(0xFFD52C57), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Text("▦  PILIH MENU", color = Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MenuTile("♜", "SENTER", Yellow, Modifier.weight(1f)) { panel = Panel.FLASH }
                    MenuTile("♙", "LOCK LAYAR", Pink, Modifier.weight(1f)) { panel = Panel.SCREEN }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MenuTile("▦", "LOCK APP", BlueTile, Modifier.weight(1f)) { panel = Panel.APPS }
                    MenuTile("◇", "LOCK V2 (BETA)", Green, Modifier.weight(1f)) { panel = Panel.LOCK_V2 }
                }
                MenuTile("▣", "KAMERA", Orange, Modifier.fillMaxWidth()) { panel = Panel.CAMERA }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MenuTile("▤", "AKTIVITAS", Color(0xFFE7E0D5), Modifier.weight(1f)) { panel = Panel.ACTIVITY }
                    MenuTile("⚙", "PENGATURAN", Color(0xFFE7E0D5), Modifier.weight(1f)) { panel = Panel.SETTINGS }
                }
                Spacer(Modifier.height(10.dp))
                Text("XZORA CONTROL", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                UpdateCard()
            }
        }

        panel?.let { active ->
            AlertDialog(
                onDismissRequest = { panel = null },
                shape = RectangleShape,
                containerColor = Paper,
                titleContentColor = Black,
                textContentColor = Black,
                title = { Text("▣  ${active.heading}", fontSize = 13.sp, fontWeight = FontWeight.Black) },
                text = {
                    Column(Modifier.fillMaxWidth().heightIn(max = 390.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("PERANGKAT: BELUM TERHUBUNG", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Muted)
                        when (active) {
                            Panel.FLASH -> {
                                RetroSettingRow("FLASH SENTER BIASA", flashlight) { flashlight = it }
                                RetroSettingRow("FLASHLIGHT KEDIP-KEDIP", flashAlert) { flashAlert = it }
                            }
                            Panel.SCREEN -> {
                                Text("Atur jadwal dan persetujuan kunci layar perangkat.", fontSize = 11.sp)
                                OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("JADWAL / WAKTU BELAJAR") }, modifier = Modifier.fillMaxWidth())
                                RetroSettingRow("AKTIFKAN LOCK LAYAR", lockEnabled) { lockEnabled = it }
                            }
                            Panel.APPS -> {
                                Text("Daftar aplikasi akan dimuat setelah XZORA Kids terhubung dan pemilik perangkat menyetujui akses yang diperlukan.", fontSize = 11.sp)
                                listOf("PILIH SEMUA APLIKASI", "AUTO CLEANER", "CAPCUT", "CALCULATOR", "CATATAN", "CHATGPT").forEach { RetroSettingRow(it, false, enabled = false) {} }
                            }
                            Panel.LOCK_V2 -> {
                                Text("Pengaturan Lock V2 tersedia setelah perangkat terhubung.", fontSize = 11.sp)
                                OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("PESAN / CATATAN") }, modifier = Modifier.fillMaxWidth())
                                RetroSettingRow("LOCK V2 KE LAYAR ANAK", lockV2Enabled) { lockV2Enabled = it }
                            }
                            Panel.CAMERA -> {
                                Text("Kamera hanya dapat digunakan dengan persetujuan eksplisit dan indikator yang terlihat pada perangkat Kids.", fontSize = 11.sp)
                                Text("STATUS: $cameraMode", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { cameraMode = "MENUNGGU PERSETUJUAN" }, enabled = cameraMode != "MENUNGGU PERSETUJUAN", colors = ButtonDefaults.buttonColors(containerColor = Orange), modifier = Modifier.weight(1f)) { Text("MINTA IZIN", color = Black, fontSize = 10.sp) }
                                    OutlinedButton(onClick = { cameraMode = "BELUM TERHUBUNG" }, modifier = Modifier.weight(1f)) { Text("BATAL", fontSize = 10.sp) }
                                }
                            }
                            Panel.ACTIVITY -> Text("Riwayat aktivitas akan tampil setelah sinkronisasi perangkat diaktifkan.", fontSize = 11.sp)
                            Panel.SETTINGS -> {
                                Text("Perangkat keluarga muncul otomatis setelah masuk ke akun keluarga yang sama dan menyetujui pendaftaran.", fontSize = 11.sp)
                                Text("Belum ada perangkat yang terdaftar.", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Kontrol belum dikirim: koneksi perangkat belum aktif.", color = Color(0xFFD52C57), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                },
                confirmButton = {
                    Button(onClick = { panel = null }, shape = RectangleShape, colors = ButtonDefaults.buttonColors(containerColor = Color.White), border = BorderStroke(2.dp, Black)) {
                        Text("←  TUTUP", color = Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun Modifier.borderRetro(): Modifier = this.then(Modifier.background(Color.Transparent)).then(Modifier)

@Composable
private fun RetroButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.background(Color.White).border(BorderStroke(2.dp, Black)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = Black, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun MenuTile(icon: String, label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(48.dp).background(color).border(BorderStroke(2.dp, Black)).clickable(onClick = onClick).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(icon, color = Black, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(7.dp))
        Text(label, color = Black, fontSize = 9.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
    }
}

@Composable
private fun RetroSettingRow(label: String, checked: Boolean, enabled: Boolean = true, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp).background(Color.White).border(BorderStroke(2.dp, Black)).clickable(enabled = enabled) { onChecked(!checked) }.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (enabled) Black else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked, enabled = enabled)
    }
}
