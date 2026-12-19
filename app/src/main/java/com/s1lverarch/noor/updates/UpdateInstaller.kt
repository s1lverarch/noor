/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Downloads the release APK and hands it to the system installer.
 * Android always asks the user to confirm an install; it cannot be silent.
 */
package com.s1lverarch.noor.updates

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object UpdateInstaller {
  private const val CHANNEL_ID = "noor_updates"
  private const val NOTIFY_ID = 4201
  const val EXTRA_UPDATE_APK = "noor_update_apk"

  /** True when F-Droid installed this copy. F-Droid signs its own builds, so the GitHub updater must not replace them. */
  fun isInstalledFromFdroid(context: Context): Boolean =
    runCatching { context.packageManager.getInstallerPackageName(context.packageName) }
      .getOrNull()
      .let { it == "org.fdroid.fdroid" || it == "org.fdroid.fdroid.privileged" }

  fun versionName(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
      .getOrNull() ?: "unknown"

  /** Blocking: call from a background thread. */
  fun download(context: Context, apkUrl: String): File {
    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
    val target = File(dir, "noor-update.apk")
    val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
      instanceFollowRedirects = true
      connectTimeout = 15_000
      readTimeout = 60_000
    }
    conn.inputStream.use { input -> target.outputStream().use { input.copyTo(it) } }
    return target
  }

  /** Blocking download, then open the system installer on the main thread. */
  fun downloadAndInstall(context: Context, apkUrl: String, onError: (String) -> Unit = {}) {
    try {
      val apk = download(context, apkUrl)
      Handler(Looper.getMainLooper()).post { install(context, apk) }
    } catch (e: Exception) {
      Handler(Looper.getMainLooper()).post { onError(e.message ?: "download failed") }
    }
  }

  fun install(context: Context, apk: File) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
      // The user must allow "install unknown apps" for Noor once.
      context.startActivity(
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
      return
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
    context.startActivity(
      Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
  }

  /** Shows a notification; tapping it opens Noor and starts the update. */
  fun notifyUpdate(context: Context, info: UpdateInfo) {
    if (Build.VERSION.SDK_INT >= 33 &&
      context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
        android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return

    val manager = context.getSystemService(NotificationManager::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      manager.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, "App updates", NotificationManager.IMPORTANCE_DEFAULT)
      )
    }
    val launch = Intent(context, com.s1lverarch.noor.MainActivity::class.java)
      .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      .putExtra(EXTRA_UPDATE_APK, info.apkUrl)
    val pending = PendingIntent.getActivity(
      context, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val note = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.stat_sys_download_done)
      .setContentTitle("Noor ${info.version} is available")
      .setContentText("Tap to download and install the update")
      .setContentIntent(pending)
      .setAutoCancel(true)
      .build()
    NotificationManagerCompat.from(context).notify(NOTIFY_ID, note)
  }
}
