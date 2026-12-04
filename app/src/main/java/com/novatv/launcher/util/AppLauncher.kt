package com.novatv.launcher.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast

/** Launches the TV-specific activity when available, with the regular launcher as fallback. */
fun Context.launchApp(packageName: String) {
    val launchIntent = try {
        packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage(packageName)
    } catch (_: Exception) {
        null
    }

    if (launchIntent == null) {
        Toast.makeText(this, "Uygulama bulunamadı. Ana ekranı yeniden açın.", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launchIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "Bu uygulama televizyonda açılamadı.", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(this, "Bu uygulamayı açma izni yok.", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
        Toast.makeText(this, "Uygulama açılamadı.", Toast.LENGTH_SHORT).show()
    }
}
