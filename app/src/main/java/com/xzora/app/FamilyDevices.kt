package com.xzora.app

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import com.google.firebase.database.*

private data class FamilyDevice(
    val id: String,
    val name: String,
    val model: String,
    val battery: Int,
    val online: Boolean
)

@Composable
internal fun ControlFamilyPanel(onDeviceSelected: (String) -> Unit) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var devices by remember { mutableStateOf<List<FamilyDevice>>(emptyList()) }
    var status by remember { mutableStateOf("") }

    DisposableEffect(auth) {
        val authListener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(authListener)
        onDispose { auth.removeAuthStateListener(authListener) }
    }

    val signInLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data).getResult(ApiException::class.java)
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                auth.signInWithCredential(credential).addOnCompleteListener { task ->
                    status = if (task.isSuccessful) "Login berhasil." else
                        "Login gagal: ${task.exception?.localizedMessage ?: "periksa konfigurasi Firebase"}"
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

    DisposableEffect(user?.uid) {
        val uid = user?.uid
        if (uid == null) {
            devices = emptyList()
            onDispose { }
        } else {
            val ref = FirebaseDatabase.getInstance().reference.child("families").child(uid).child("devices")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    devices = snapshot.children.mapNotNull { child ->
                        val id = child.key ?: return@mapNotNull null
                        FamilyDevice(
                            id = id,
                            name = child.child("deviceName").getValue(String::class.java) ?: "Perangkat Android",
                            model = child.child("model").getValue(String::class.java) ?: "",
                            battery = (child.child("battery").getValue(Long::class.javaObjectType) ?: -1L).toInt(),
                            online = child.child("online").getValue(Boolean::class.javaObjectType) ?: false
                        )
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    status = "Firebase: ${error.message}"
                }
            }
            ref.addValueEventListener(listener)
            onDispose { ref.removeEventListener(listener) }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AKUN KELUARGA", color = Color(0xFF111111), fontSize = 10.sp, fontWeight = FontWeight.Black)
            if (user == null) {
                Text("Masuk dengan akun Google keluarga yang sama seperti di XZORA Kids.", color = Color(0xFF555555), fontSize = 11.sp)
                Button(onClick = { startGoogleSignIn() }, modifier = Modifier.fillMaxWidth()) {
                    Text("MASUK DENGAN GOOGLE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Terhubung sebagai ${user?.email ?: "akun Google"}", color = Color(0xFF333333), fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PERANGKAT TERDAFTAR: ${devices.size}", color = Color(0xFF111111), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { auth.signOut(); GoogleSignIn.getClient(context, GoogleSignInOptions.DEFAULT_SIGN_IN).signOut() }) {
                        Text("KELUAR", fontSize = 10.sp)
                    }
                }
                if (devices.isEmpty()) {
                    Text("Belum ada perangkat. Login di XZORA Kids dengan akun yang sama, setujui koneksi, lalu daftar perangkat.", color = Color(0xFF77716A), fontSize = 11.sp, lineHeight = 16.sp)
                } else {
                    devices.forEach { device ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onDeviceSelected(device.name) }.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(device.name, color = Color(0xFF111111), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(device.model, color = Color(0xFF77716A), fontSize = 10.sp)
                                Text(if (device.online) "ONLINE" else "OFFLINE", color = if (device.online) Color(0xFF16865F) else Color(0xFFB35B42), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(if (device.battery >= 0) "${device.battery}%" else "--", color = Color(0xFF111111), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(color = Color(0xFFE8E3DA))
                    }
                }
            }
            if (status.isNotBlank()) Text(status, color = Color(0xFFB35B42), fontSize = 10.sp)
        }
    }
}
