package io.github.t605.tipcalculator

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** How long to wait before giving up and using the fallback, as on the website. */
private const val TIMEOUT_MS = 5000

val HttpFetcher = Fetcher { url ->
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty("Accept", "application/json")
        if (connection.responseCode !in 200..299) throw IOException("HTTP ${connection.responseCode}")
        connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
