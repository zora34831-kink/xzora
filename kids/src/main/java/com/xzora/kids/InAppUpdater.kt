package com.xzora.kids

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(val version: String, val notes: String, val apkUrl: String)

object InAppUpdater {
    private const val API = "https://api.github.com/repos/zora34831-kink/xzora/releases/latest"
    private const val PREFS = "xzora_update"
    private const val DOWNLOAD_ID = "download_id"
    private const val DOWNLOAD_VERSION = "download_version"

    fun check(context: Context, callback: (Result<ReleaseInfo?>) -> Unit) {
        Thread {
            try {
                val connection = (URL(API).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 12000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                }
                val code = connection.responseCode
                if (code == 404) {
                    connection.disconnect()
                    callback(Result.success(null))
                    return@Thread
                }
                if (code !in 200..299) error("Server pembaruan merespons HTTP $code")
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                connection.disconnect()
                val tag = json.optString("tag_name").removePrefix("v")
                val notes = json.optString("body", "Pembaruan XZORA tersedia.")
                val remoteBuild = Regex("(?m)^Build number:\\s*(\\d+)").find(notes)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
                val assets = json.getJSONArray("assets")
                val wanted = if (context.packageName == "com.xzora.kids") "xzora-kids.apk" else "xzora-app.apk"
                var assetUrl: String? = null
                for (i in 0 until assets.length()) {
                    val item = assets.getJSONObject(i)
                    if (item.optString("name") == wanted) assetUrl = item.optString("browser_download_url")
                }
                if (assetUrl.isNullOrBlank()) error("File $wanted belum tersedia pada rilis terbaru.")
                @Suppress("DEPRECATION")
                val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                val hasUpdate = isNewer(tag, current) || remoteBuild > BuildConfig.BUILD_NUMBER
                callback(Result.success(if (hasUpdate) ReleaseInfo(tag.replace("-alpha", " Alpha"), notes, assetUrl!!) else null))
            } catch (e: Exception) {
                callback(Result.failure(e))
            }
        }.start()
    }

    private fun isNewer(latest: String, current: String): Boolean {
        fun parts(value: String) = value.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    fun openInstallPermissionSettings(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return "Android ini tidak memerlukan izin sumber aplikasi eksternal."
        }
        if (context.packageManager.canRequestPackageInstalls()) {
            return "Izin pemasangan untuk XZORA Kids sudah aktif."
        }
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
        if (context !is android.app.Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return null
    }

    fun download(context: Context, release: ReleaseInfo) {
        val file = if (context.packageName == "com.xzora.kids") "xzora-kids-update.apk" else "xzora-app-update.apk"
        val request = DownloadManager.Request(Uri.parse(release.apkUrl))
            .setTitle("Pembaruan XZORA ${release.version}")
            .setDescription("Unduhan selesai? Kembali ke aplikasi dan tekan Install.")
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, file)
        val id = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(DOWNLOAD_ID, id)
            .putString(DOWNLOAD_VERSION, release.version)
            .apply()
    }

    fun installDownloaded(context: Context, expectedVersion: String): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val id = prefs.getLong(DOWNLOAD_ID, -1L)
        val downloadedVersion = prefs.getString(DOWNLOAD_VERSION, null)
        if (id < 0 || downloadedVersion != expectedVersion) return "Belum ada file pembaruan versi ini. Tekan Install untuk mulai mengunduh."
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val query = manager.query(DownloadManager.Query().setFilterById(id))
        if (query == null || !query.moveToFirst()) {
            query?.close()
            return "Unduhan tidak ditemukan. Tekan Install untuk mengunduh ulang."
        }
        val status = query.getInt(query.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
        val reason = query.getInt(query.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
        query.close()
        if (status != DownloadManager.STATUS_SUCCESSFUL) {
            return if (status == DownloadManager.STATUS_FAILED) "Unduhan gagal (kode $reason). Tekan Install untuk mencoba lagi."
            else "Pembaruan masih diunduh. Tunggu sampai selesai, lalu tekan Install lagi."
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            return "Izin belum aktif. Tekan Izinkan Pembaruan untuk membuka Pengaturan Android."
        }
        val uri = manager.getUriForDownloadedFile(id) ?: return "File unduhan tidak dapat dibuka. Silakan unduh ulang."
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        return null
    }
}
