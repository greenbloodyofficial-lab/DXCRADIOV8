package com.example.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Resolves live stream URLs when a host (such as Listen2MyRadio / radio12345) rotates
 * its dynamic `typeportmount` token on stream restarts.
 */
object StreamUrlResolver {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val knownPageUrls = mapOf(
        "the_buddhist" to "https://srisambodhiradio.radio12345.com/"
    )

    private val mountRegex = Regex(
        """https?://[a-zA-Z0-9.-]*listen2myradio\.com/live\.mp3\?typeportmount=[A-Za-z0-9_]+"""
    )
    private val rawMountParamRegex = Regex("""typeportmount=(s\d+_\d+_stream_\d+)""")

    suspend fun resolveLiveUrl(stationId: String, currentUrl: String): String? = withContext(Dispatchers.IO) {
        val pageUrl = knownPageUrls[stationId] ?: return@withContext null
        runCatching {
            val req = Request.Builder()
                .url(pageUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
                )
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string().orEmpty()
                mountRegex.find(body)?.value?.takeIf { it != currentUrl }
                    ?: rawMountParamRegex.find(body)?.groupValues?.getOrNull(1)?.let { token ->
                        val base = currentUrl.substringBefore("?").ifBlank {
                            "https://uk14freenew.listen2myradio.com/live.mp3"
                        }
                        "$base?typeportmount=$token".takeIf { it != currentUrl }
                    }
            }
        }.getOrNull()
    }
}
