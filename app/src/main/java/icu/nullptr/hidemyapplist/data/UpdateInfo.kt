package icu.nullptr.hidemyapplist.data

import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class UpdateInfo(
    val versionName: String,
    val content: String,
    val downloadUrl: String,
)

fun fetchLatestUpdate(onGetUpdateInfo: suspend (UpdateInfo) -> Unit) {
    thread {
        val jsonText = runCatching {
            val connection = URL(AppConstants.UPDATE_CHECK_URL).openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "HMA-OSS-UID")
            try {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull() ?: return@thread

        val json = runCatching { JSONObject(jsonText) }.getOrNull() ?: return@thread
        val tagName = json.optString("tag_name").takeIf { it.isNotBlank() } ?: return@thread
        val body = json.optString("body")
        var downloadUrl = json.optString("html_url")
        json.optJSONArray("assets")?.let { assets ->
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.endsWith(".zip", ignoreCase = true) && url.isNotBlank()) {
                    downloadUrl = url
                    break
                }
            }
        }

        runBlocking {
            onGetUpdateInfo(
                UpdateInfo(
                    versionName = tagName,
                    content = body.ifBlank { tagName },
                    downloadUrl = downloadUrl,
                )
            )
        }
    }
}
