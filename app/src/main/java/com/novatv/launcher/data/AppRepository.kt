package com.novatv.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min

/** A launchable app shown by Nova TV. Icons are rasterized to small bitmaps off the UI thread. */
data class TvApp(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap?
)

object AppRepository {
    private const val ICON_SIZE_PX = 80

    private data class CachedIcon(val lastUpdateTime: Long, val bitmap: ImageBitmap)
    private val iconCache = ConcurrentHashMap<String, CachedIcon>()

    /**
     * Finds installed apps that expose either the Android TV launcher category or the normal
     * Android launcher category. The Leanback result is preferred when a package exposes both.
     * Package-manager queries and icon loading run off the main thread to keep older TVs smooth.
     */
    suspend fun loadInstalledApps(context: Context): List<TvApp> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val packageManager = appContext.packageManager
        val launchableActivities = linkedMapOf<String, ResolveInfo>()

        val queries = listOf(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        )

        queries.forEach { query ->
            @Suppress("DEPRECATION")
            val activities = packageManager.queryIntentActivities(query, 0)

            activities.forEach activityLoop@ { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@activityLoop
                val packageName = activityInfo.packageName
                if (packageName.isBlank() || packageName == appContext.packageName || !activityInfo.exported) {
                    return@activityLoop
                }
                // Leanback queries run first, so they win when the same package exposes both types.
                if (!launchableActivities.containsKey(packageName)) {
                    launchableActivities[packageName] = resolveInfo
                }
            }
        }

        launchableActivities.values.mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            val packageName = activityInfo.packageName
            val label = try {
                resolveInfo.loadLabel(packageManager)?.toString()?.trim().orEmpty()
            } catch (_: Exception) {
                ""
            }.ifBlank { packageName.substringAfterLast('.') }

            val lastUpdateTime = try {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0).lastUpdateTime
            } catch (_: Exception) {
                0L
            }
            val cachedIcon = iconCache[packageName]?.takeIf { it.lastUpdateTime == lastUpdateTime }
            val icon = cachedIcon?.bitmap ?: try {
                resolveInfo.loadIcon(packageManager)
                    .toSmallImageBitmap(ICON_SIZE_PX)
                    .also { iconCache[packageName] = CachedIcon(lastUpdateTime, it) }
            } catch (_: Exception) {
                null
            }

            TvApp(
                name = label,
                packageName = packageName,
                icon = icon
            )
        }.sortedBy { it.name.lowercase(Locale.getDefault()) }
    }

    private fun Drawable.toSmallImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val previousBounds = Rect(bounds)

        val sourceWidth = intrinsicWidth.takeIf { it > 0 } ?: sizePx
        val sourceHeight = intrinsicHeight.takeIf { it > 0 } ?: sizePx
        val scale = min(sizePx.toFloat() / sourceWidth, sizePx.toFloat() / sourceHeight)
        val targetWidth = max(1, (sourceWidth * scale).toInt())
        val targetHeight = max(1, (sourceHeight * scale).toInt())
        val left = (sizePx - targetWidth) / 2
        val top = (sizePx - targetHeight) / 2

        setBounds(left, top, left + targetWidth, top + targetHeight)
        draw(canvas)
        setBounds(previousBounds)
        return bitmap.asImageBitmap()
    }
}
