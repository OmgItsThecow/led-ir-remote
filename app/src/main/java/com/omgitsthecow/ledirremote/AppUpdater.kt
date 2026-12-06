package com.omgitsthecow.ledirremote

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object AppUpdater {
    private const val RELEASE_API_URL =
        "https://api.github.com/repos/OmgItsThecow/led-ir-remote/releases/tags/latest"
    private const val PREFS_NAME = "updater_prefs"
    private const val KEY_LAST_ASSET_UPDATED_AT = "last_asset_updated_at"

    fun checkAndInstallUpdate(context: Context, onStatus: (String) -> Unit) {
        Thread {
            try {
                val conn = URL(RELEASE_API_URL).openConnection() as HttpURLConnection
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.connectTimeout = 8000
                conn.readTimeout = 8000

                if (conn.responseCode != 200) return@Thread
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val assets = json.optJSONArray("assets") ?: return@Thread

                var apkUrl: String? = null
                var updatedAt: String? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name") == "app-debug.apk") {
                        apkUrl = asset.optString("browser_download_url")
                        updatedAt = asset.optString("updated_at")
                        break
                    }
                }
                if (apkUrl == null || updatedAt == null) return@Thread

                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val savedUpdatedAt = prefs.getString(KEY_LAST_ASSET_UPDATED_AT, null)
                if (savedUpdatedAt == updatedAt) return@Thread

                onStatus("Downloading update...")
                val apkFile = File(context.cacheDir, "update.apk")
                URL(apkUrl).openStream().use { input ->
                    apkFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                prefs.edit().putString(KEY_LAST_ASSET_UPDATED_AT, updatedAt).apply()

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
                onStatus("Update ready to install")
            } catch (_: Exception) {
                // Ignore network/update errors silently
            }
        }.start()
    }
}
