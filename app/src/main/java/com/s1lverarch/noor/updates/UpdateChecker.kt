/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Checks the latest GitHub release of s1lverarch/noor and reports whether it is newer.
 */
package com.s1lverarch.noor.updates

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val version: String, val apkUrl: String, val notes: String)

sealed interface UpdateResult {
  data object UpToDate : UpdateResult
  data class Available(val info: UpdateInfo) : UpdateResult
  data class Failed(val reason: String) : UpdateResult
}

object UpdateChecker {
  const val REPO = "s1lverarch/noor"
  private const val LATEST_URL = "https://api.github.com/repos/$REPO/releases/latest"

  fun check(currentVersion: String): UpdateResult {
    return try {
      val conn = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
        setRequestProperty("Accept", "application/vnd.github+json")
        connectTimeout = 10_000
        readTimeout = 10_000
      }
      when (conn.responseCode) {
        404 -> UpdateResult.UpToDate // no releases published yet
        200 -> parse(conn.inputStream.bufferedReader().use { it.readText() }, currentVersion)
        else -> UpdateResult.Failed("GitHub answered ${conn.responseCode}")
      }
    } catch (e: Exception) {
      UpdateResult.Failed(e.message ?: "network error")
    }
  }

  private fun parse(body: String, currentVersion: String): UpdateResult {
    val json = JSONObject(body)
    val tag = json.optString("tag_name").removePrefix("v")
    if (tag.isEmpty() || compareVersions(tag, currentVersion) <= 0) return UpdateResult.UpToDate
    val assets = json.optJSONArray("assets")
    var apk: String? = null
    if (assets != null) {
      for (i in 0 until assets.length()) {
        val asset = assets.getJSONObject(i)
        if (asset.optString("name").endsWith(".apk")) {
          apk = asset.optString("browser_download_url")
          break
        }
      }
    }
    if (apk.isNullOrEmpty()) return UpdateResult.Failed("release $tag has no APK")
    return UpdateResult.Available(UpdateInfo(tag, apk, json.optString("body")))
  }

  /** Numeric compare of dotted versions, e.g. 1.13.12 > 1.13.11. */
  fun compareVersions(a: String, b: String): Int {
    val pa = a.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    val pb = b.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(pa.size, pb.size)) {
      val x = pa.getOrElse(i) { 0 }
      val y = pb.getOrElse(i) { 0 }
      if (x != y) return x.compareTo(y)
    }
    return 0
  }
}
