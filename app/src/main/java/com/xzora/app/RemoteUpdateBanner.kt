package com.xzora.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

@Composable
fun RemoteUpdateBanner() {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var revision by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        val remote = FirebaseRemoteConfig.getInstance()
        remote.setDefaultsAsync(mapOf(
            "xzora_announcement_enabled" to false,
            "xzora_announcement_title" to "INFO XZORA",
            "xzora_announcement_message" to "",
            "xzora_control_message" to "",
            "xzora_revision" to 0L
        )).addOnCompleteListener {
            remote.setConfigSettingsAsync(
                FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(60).build()
            ).addOnCompleteListener {
                remote.fetchAndActivate().addOnCompleteListener {
                    if (remote.getBoolean("xzora_announcement_enabled")) {
                        title = remote.getString("xzora_announcement_title").ifBlank { "INFO XZORA" }
                        message = remote.getString("xzora_control_message").ifBlank {
                            remote.getString("xzora_announcement_message")
                        }
                        revision = remote.getLong("xzora_revision")
                    }
                }
            }
        }
    }
    if (message.isNotBlank()) Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF111111)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4C2))
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color(0xFF111111), fontSize = 12.sp, fontWeight = FontWeight.Black)
            Text(message, color = Color(0xFF34302A), fontSize = 12.sp, lineHeight = 17.sp)
            if (revision > 0) Text("PEMBARUAN KONTEN #$revision", color = Color(0xFF77716A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
