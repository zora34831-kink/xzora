package com.xzora.kids

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.os.BatteryManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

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
    val context = LocalContext.current
    val activity = context as Activity
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var consent by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var linked by remember { mutableStateOf(false) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val signInLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data).getResult(ApiException::class.java)
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                auth.signInWithCredential(credential).addOnCompleteListener { task ->
                    status = if (task.isSuccessful) "Akun Google berhasil terhubung." else
                        "Login gagal: ${task.exception?.localizedMessage ?: "periksa konfigurasi Firebase Authentication"}"
                }
            } catch (error: Exception) {
                status = "Login Google gagal: ${error.localizedMessage ?: "coba lagi"}"
            }
        } else status = "Login dibatalkan."
    }

    fun startGoogleSignIn() {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id)).requestEmail().build()
        signInLauncher.launch(GoogleSignIn.getClient(context, options).signInIntent)
    }

    fun registerDevice() {
        val currentUser = auth.currentUser ?: run { status = "Login Google terlebih dahulu."; return }
        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "android-${Build.FINGERPRINT.hashCode()}"
        val batteryManager = context.getSystemService(android.content.Context.BATTERY_SERVICE) as BatteryManager
        val battery = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
        val deviceRef = FirebaseDatabase.getInstance().reference.child("families")
            .child(currentUser.uid).child("devices").child(deviceId)
        val data = mapOf(
            "deviceId" to deviceId, "deviceName" to "${Build.MANUFACTURER} $model".trim(),
            "model" to model, "manufacturer" to Build.MANUFACTURER, "battery" to battery,
            "online" to true, "consent" to true, "lastSeen" to ServerValue.TIMESTAMP
        )
        deviceRef.updateChildren(data).addOnSuccessListener {
            deviceRef.onDisconnect().updateChildren(mapOf("online" to false, "lastSeen" to ServerValue.TIMESTAMP))
            linked = true
            status = "Perangkat berhasil didaftarkan. Buka XZORA Control dengan akun Google yang sama."
        }.addOnFailureListener { error ->
            status = "Gagal mendaftarkan perangkat: ${error.localizedMessage ?: "periksa aturan Firebase Database"}"
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF3F7FA))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF3F7FA)) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(8.dp))
                Text("XZORA Kids", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Pendamping perangkat keluarga", color = Color.Gray, fontSize = 14.sp)
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Perangkat ini", color = Navy, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(color = Color(0xFFE5F1F8), shape = RoundedCornerShape(14.dp), modifier = Modifier.size(52.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text("XZ", color = Blue, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(model, color = Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text("Nama dan model terdeteksi otomatis", color = Color.Gray, fontSize = 12.sp)
                            }
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Terdeteksi", tint = Color(0xFF299B72))
                        }
                        HorizontalDivider(color = Color(0xFFE8EDF0))
                        Text("Akun keluarga", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        if (user == null) {
                            Text("Masuk menggunakan akun Google keluarga yang juga dipakai di XZORA Control.", color = Color(0xFF536574), fontSize = 13.sp, lineHeight = 19.sp)
                            Button(onClick = { startGoogleSignIn() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Masuk dengan Google", fontWeight = FontWeight.SemiBold) }
                        } else {
                            Text("Masuk sebagai ${user?.email ?: "akun Google"}", color = Navy, fontSize = 13.sp)
                            Text("Pastikan akun ini sama dengan akun di XZORA Control.", color = Color(0xFF536574), fontSize = 12.sp)
                            OutlinedButton(onClick = { auth.signOut(); linked = false; status = "Akun telah keluar." }, modifier = Modifier.fillMaxWidth()) { Text("Keluar dari akun") }
                        }
                        HorizontalDivider(color = Color(0xFFE8EDF0))
                        Text("Persetujuan koneksi", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Perangkat ini hanya didaftarkan setelah pemilik menyetujui. Status perangkat dan baterai akan terlihat di XZORA Control.", color = Color(0xFF536574), fontSize = 13.sp, lineHeight = 19.sp)
                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = user != null && !linked)
                            Text("Saya menyetujui perangkat ini ditautkan ke akun keluarga.", fontSize = 12.sp, color = Navy, modifier = Modifier.padding(top = 10.dp))
                        }
                        Button(onClick = { registerDevice() }, enabled = user != null && consent && !linked, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                            Text(if (linked) "Perangkat sudah terhubung" else "Izinkan koneksi perangkat", fontWeight = FontWeight.SemiBold)
                        }
                        if (status.isNotBlank()) Text(status, color = if (linked) Color(0xFF21845F) else Color(0xFF536574), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                RemoteUpdateBanner()
                UpdateCard()
                Spacer(Modifier.height(8.dp))
                Text("XZORA Kids tetap terlihat dan pemilik perangkat dapat memutuskan koneksi atau menghapus aplikasi kapan saja.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}
