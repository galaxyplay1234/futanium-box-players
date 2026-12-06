
package com.futaniumbox.players

import android.content.Context
import android.content.Intent
import org.json.JSONObject

object LinkHelper {

    private fun isDirectMedia(url: String): Boolean {

        // Verifica se é JSON HLS ou DASH
        try {
            val json = JSONObject(url)

            val type = json.optString("type", "")
                .lowercase()

            val mediaUrl = json.optString("url", "")

            if (
                mediaUrl.isNotBlank() &&
                (type == "hls" || type == "dash")
            ) {
                return true
            }
        } catch (_: Exception) {
            // Não é JSON: continua verificando a URL
        }

        val path = try {
            android.net.Uri.parse(url).path.orEmpty().lowercase()
        } catch (_: Exception) {
            url.lowercase()
        }

        return path.endsWith(".m3u8") ||
               path.endsWith(".mpd") ||
               path.endsWith(".mp4") ||
               path.endsWith(".webm") ||
               path.endsWith(".mkv") ||
               path.endsWith(".mov") ||
               path.endsWith(".m4v") ||
               path.endsWith(".ts") ||
               path.endsWith(".txt")
    }

    fun openLinkSmart(
        context: Context,
        url: String,
        title: String? = null,
        referer: String? = null,
        ua: String? = null
    ) {

        if (isDirectMedia(url)) {

            val intent = Intent(
                context,
                PlayerActivity::class.java
            ).apply {

                // Preserva o JSON inteiro, inclusive clearkey
                putExtra(PlayerActivity.EXTRA_URL, url)

                if (!referer.isNullOrBlank()) {
                    putExtra(PlayerActivity.EXTRA_REFERER, referer)
                }

                if (!ua.isNullOrBlank()) {
                    putExtra(PlayerActivity.EXTRA_USER_AGENT, ua)
                }

                if (!title.isNullOrBlank()) {
                    putExtra(PlayerActivity.EXTRA_TITLE, title)
                }
            }

            context.startActivity(intent)

        } else {

            val intent = Intent(
                context,
                WebViewActivity::class.java
            ).apply {
                putExtra(WebViewActivity.EXTRA_URL, url)
            }

            context.startActivity(intent)
        }
    }
}
