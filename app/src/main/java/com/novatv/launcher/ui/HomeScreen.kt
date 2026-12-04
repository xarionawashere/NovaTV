package com.novatv.launcher.ui

import android.content.Context
import android.content.Intent
import android.util.Log
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.Image
import androidx.tv.material3.Border
import androidx.compose.foundation.BorderStroke
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.novatv.launcher.data.AppRepository
import com.novatv.launcher.data.orderAppsByPackagePriority
import com.novatv.launcher.data.TvApp
import com.novatv.launcher.ui.components.AppRow
import com.novatv.launcher.ui.components.TopBar
import com.novatv.launcher.ui.SettingsPanel
import com.novatv.launcher.ui.theme.AccentBlue
import com.novatv.launcher.ui.theme.BackgroundDark
import com.novatv.launcher.ui.theme.CardDark
import com.novatv.launcher.ui.theme.CardFocused
import com.novatv.launcher.ui.theme.TextPrimary
import com.novatv.launcher.ui.theme.TextSecondary
import com.novatv.launcher.util.UiSoundEffects
import com.novatv.launcher.util.launchApp

private val quickAccessPackages = listOf(
    "com.google.android.youtube.tv",
    "com.google.android.youtube",
    "com.netflix.ninja",
    "com.amazon.amazonvideo.livingroom",
    "com.disney.disneyplus",
    "com.spotify.tv.android",
    "com.android.vending"
)

private const val PREF_FAVORITES = "favorite_packages"
private const val PREF_RECENTS = "recent_packages"
private const val MAX_RECENTS = 8

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(refreshTrigger: Int = 0) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("nova_preferences", Context.MODE_PRIVATE)
    }
    var soundsEnabled by remember(preferences) {
        mutableStateOf(preferences.getBoolean("navigation_sounds_enabled", true))
    }
    var backgroundColor by remember(preferences) {
        mutableIntStateOf(preferences.getInt("background_color", 0xFF080B14.toInt()))
    }
    var wallpaperUriString by remember(preferences) {
        mutableStateOf(preferences.getString("wallpaper_uri", null))
    }
    var wallpaperBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            wallpaperUriString = uri.toString()
            preferences.edit().putString("wallpaper_uri", wallpaperUriString).apply()
        }
    }
    LaunchedEffect(wallpaperUriString) {
        wallpaperBitmap = if (wallpaperUriString.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching { loadWallpaperBitmap(context, Uri.parse(wallpaperUriString!!)) }.getOrNull()
        }
    }
    val uiSounds = remember(context.applicationContext) {
        UiSoundEffects(context.applicationContext)
    }
    DisposableEffect(uiSounds) {
        onDispose { uiSounds.release() }
    }

    var apps by remember { mutableStateOf<List<TvApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableStateOf("home") }
    var favoritePackages by remember {
        mutableStateOf(preferences.getStringSet(PREF_FAVORITES, emptySet())?.toSet() ?: emptySet())
    }
    var recentPackages by remember {
        mutableStateOf(
            preferences.getString(PREF_RECENTS, "")
                .orEmpty().split("|").filter { it.isNotBlank() }.distinct().take(MAX_RECENTS)
        )
    }

    LaunchedEffect(refreshTrigger, retryTrigger) {
        isLoading = true
        loadFailed = false
        val result = runCatching { AppRepository.loadInstalledApps(context) }
        result.exceptionOrNull()?.let { Log.e("NovaTV", "Uygulama kataloğu yüklenemedi", it) }
        apps = result.getOrElse { emptyList() }
        loadFailed = result.isFailure
        isLoading = false
    }

    val quickAccess = remember(apps) { orderAppsByPackagePriority(apps, quickAccessPackages) }
    val appsByPackage = remember(apps) { apps.associateBy { it.packageName } }
    val favorites = remember(apps, favoritePackages) {
        apps.filter { favoritePackages.contains(it.packageName) }
            .sortedBy { it.name.lowercase(java.util.Locale.getDefault()) }
    }
    val recents = remember(apps, recentPackages) { recentPackages.mapNotNull { appsByPackage[it] } }
    val featuredApp = quickAccess.firstOrNull() ?: apps.firstOrNull()

    fun launchAndRemember(app: TvApp) {
        recentPackages = (listOf(app.packageName) + recentPackages.filterNot { it == app.packageName })
            .take(MAX_RECENTS)
        preferences.edit().putString(PREF_RECENTS, recentPackages.joinToString("|")).apply()
        uiSounds.playActivation(enabled = soundsEnabled)
        context.launchApp(app.packageName)
    }

    fun toggleFavorite(app: TvApp) {
        favoritePackages = if (favoritePackages.contains(app.packageName)) {
            favoritePackages - app.packageName
        } else {
            favoritePackages + app.packageName
        }
        preferences.edit().putStringSet(PREF_FAVORITES, favoritePackages).apply()
        uiSounds.playActivation(enabled = soundsEnabled)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (wallpaperBitmap != null && !wallpaperUriString.isNullOrBlank()) {
            Image(
                bitmap = wallpaperBitmap!!.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)))
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(Color(backgroundColor), Color(backgroundColor).copy(alpha = 0.84f), BackgroundDark)
                    )
                )
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
        TopBar(
            soundsEnabled = soundsEnabled,
            onToggleSounds = {
                val nextValue = !soundsEnabled
                soundsEnabled = nextValue
                preferences.edit().putBoolean("navigation_sounds_enabled", nextValue).apply()
                if (nextValue) uiSounds.playActivation(enabled = true)
            },
            onFocusableControlFocused = {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp).padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationChip("KEŞFET", selectedTab == "home", { selectedTab = "home" }) {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
            NavigationChip("FAVORİLER", selectedTab == "favorites", { selectedTab = "favorites" }) {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
            NavigationChip("UYGULAMALAR", selectedTab == "apps", { selectedTab = "apps" }) {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
            NavigationChip("⚙  AYARLAR", selectedTab == "settings", { selectedTab = "settings" }) {
                uiSounds.onFocusEntered(enabled = soundsEnabled)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (isLoading) "HAZIRLANIYOR" else "${apps.size} UYGULAMA",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (selectedTab == "home") {
                item(key = "hero") {
                    HeroPanel(
                        app = featuredApp,
                        appCount = apps.size,
                        isLoading = isLoading,
                        onLaunch = { featuredApp?.let { launchAndRemember(it) } },
                        onExplore = { selectedTab = "apps" },
                        onFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) }
                    )
                }
            }

            if (selectedTab == "settings") {
                item(key = "settings-panel") {
                    SettingsPanel(
                        backgroundColor = backgroundColor,
                        wallpaperSelected = wallpaperBitmap != null && !wallpaperUriString.isNullOrBlank(),
                        soundsEnabled = soundsEnabled,
                        onSelectColor = { color ->
                            backgroundColor = color
                            preferences.edit().putInt("background_color", color).apply()
                            wallpaperUriString = null
                            wallpaperBitmap = null
                            preferences.edit().remove("wallpaper_uri").apply()
                        },
                        onChooseWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                        onClearWallpaper = {
                            wallpaperUriString = null
                            wallpaperBitmap = null
                            preferences.edit().remove("wallpaper_uri").apply()
                        },
                        onToggleSounds = {
                            val nextValue = !soundsEnabled
                            soundsEnabled = nextValue
                            preferences.edit().putBoolean("navigation_sounds_enabled", nextValue).apply()
                            if (nextValue) uiSounds.playActivation(enabled = true)
                        },
                        onOpenBrowserSettings = {
                            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                            runCatching { context.startActivity(intent) }.onFailure {
                                runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                            }
                        }
                    )
                }
            } else if (isLoading) {
                item(key = "loading") { StatusMessage(text = "Uygulamalar hazırlanıyor…") }
            } else if (loadFailed || apps.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        message = if (loadFailed) "Uygulamalar yüklenemedi. Yeniden taramayı deneyin."
                        else "Başlatılabilir uygulama bulunamadı.",
                        onRetry = { retryTrigger++ }
                    )
                }
            } else {
                when (selectedTab) {
                    "favorites" -> {
                        if (favorites.isEmpty()) {
                            item(key = "favorites-empty") {
                                InfoPanel(
                                    title = "Favori alanın henüz boş",
                                    message = "Bir uygulama kartının üzerinde kumandanın OK tuşuna uzun basarak favorilerine ekle."
                                )
                            }
                        } else {
                            item(key = "favorites-row") {
                                AppRow(
                                    title = "Favorilerin",
                                    apps = favorites,
                                    onAppClick = ::launchAndRemember,
                                    onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                    onAppLongClick = ::toggleFavorite,
                                    favoritePackages = favoritePackages
                                )
                            }
                        }
                    }
                    "apps" -> {
                        item(key = "all-apps") {
                            AppRow(
                                title = "Tüm uygulamalar · ${apps.size}",
                                apps = apps,
                                onAppClick = ::launchAndRemember,
                                onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                onAppLongClick = ::toggleFavorite,
                                favoritePackages = favoritePackages
                            )
                        }
                    }
                    else -> {
                        if (favorites.isNotEmpty()) {
                            item(key = "favorites-row") {
                                AppRow(
                                    title = "★  Favoriler",
                                    apps = favorites,
                                    onAppClick = ::launchAndRemember,
                                    onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                    onAppLongClick = ::toggleFavorite,
                                    favoritePackages = favoritePackages
                                )
                            }
                        }
                        if (recents.isNotEmpty()) {
                            item(key = "recent-row") {
                                AppRow(
                                    title = "Son açılanlar",
                                    apps = recents,
                                    onAppClick = ::launchAndRemember,
                                    onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                    onAppLongClick = ::toggleFavorite,
                                    favoritePackages = favoritePackages
                                )
                            }
                        }
                        if (quickAccess.isNotEmpty()) {
                            item(key = "quick-access") {
                                AppRow(
                                    title = "Hızlı erişim",
                                    apps = quickAccess,
                                    onAppClick = ::launchAndRemember,
                                    onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                    onAppLongClick = ::toggleFavorite,
                                    favoritePackages = favoritePackages
                                )
                            }
                        }
                        item(key = "all-apps") {
                            AppRow(
                                title = "Tüm uygulamalar · ${apps.size}",
                                apps = apps,
                                onAppClick = ::launchAndRemember,
                                onAppFocus = { uiSounds.onFocusEntered(enabled = soundsEnabled) },
                                onAppLongClick = ::toggleFavorite,
                                favoritePackages = favoritePackages
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun NavigationChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onFocus: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.onFocusChanged { state -> if (state.isFocused) onFocus() },
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(50)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) Color(0xFF183B3B) else CardDark,
            focusedContainerColor = Color(0xFF2C4557)
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.dp, AccentBlue),
                shape = RoundedCornerShape(50)
            )
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) AccentBlue else TextSecondary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeroPanel(
    app: TvApp?,
    appCount: Int,
    isLoading: Boolean,
    onLaunch: () -> Unit,
    onExplore: () -> Unit,
    onFocus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp)
            .heightIn(min = 218.dp).clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(colors = listOf(
                Color(0xFF174A50), Color(0xFF21344D), Color(0xFF25243E), Color(0xFF171B2A)
            )))
            .padding(horizontal = 30.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Box(
            modifier = Modifier.size(132.dp).clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(colors = listOf(
                    Color(0xFF254E5D), Color(0xFF18273B), Color(0xFF302B51)
                ))),
            contentAlignment = Alignment.Center
        ) {
            if (app?.icon != null) {
                Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(82.dp), contentScale = ContentScale.Fit)
            } else {
                Text("N", style = MaterialTheme.typography.displayLarge, color = AccentBlue, fontWeight = FontWeight.Bold)
            }
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                .size(width = 34.dp, height = 4.dp).clip(RoundedCornerShape(50)).background(AccentBlue))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("N O V A   /   YOUR TV, REIMAGINED", style = MaterialTheme.typography.labelMedium, color = AccentBlue, fontWeight = FontWeight.Bold)
            Text(
                text = when { isLoading -> "Alan hazırlanıyor."; app != null -> "Bu akşam ne izliyoruz?"; else -> "Ekran senin evrenin." },
                style = MaterialTheme.typography.headlineLarge, color = TextPrimary, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    isLoading -> "Uygulamaların senin için düzenleniyor."
                    app != null -> "Kaldığın yerden devam et veya yeni bir şey keşfet.  •  $appCount uygulama"
                    else -> "Uygulamalarını keşfet ve kendi ana ekranını oluştur."
                },
                style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC1CDDE),
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onLaunch, modifier = Modifier,
                    shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(13.dp)),
                    colors = ClickableSurfaceDefaults.colors(containerColor = AccentBlue, focusedContainerColor = Color(0xFFC2FFE9)),
                    border = ClickableSurfaceDefaults.border(focusedBorder = Border(
                        border = BorderStroke(2.dp, Color.White), shape = RoundedCornerShape(13.dp)
                    ))
                ) {
                    Text(
                        text = if (app == null) "BAŞLAYALIM  ↗" else "▶   ${app.name} AÇ",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
                        style = MaterialTheme.typography.labelLarge, color = Color(0xFF07171B),
                        fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onExplore, modifier = Modifier,
                    shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(13.dp)),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF2B354B), focusedContainerColor = Color(0xFF354A61)),
                    border = ClickableSurfaceDefaults.border(focusedBorder = Border(
                        border = BorderStroke(1.dp, AccentBlue), shape = RoundedCornerShape(13.dp)
                    ))
                ) {
                    Text("KOLEKSİYONU AÇ", modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                        style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(modifier = Modifier.padding(start = 4.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("N° 01", color = Color(0xFF8EA5C0), style = MaterialTheme.typography.labelSmall)
            Text("NOVA", color = Color(0xFF435B78), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun InfoPanel(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StatusMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = TextSecondary
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EmptyState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Surface(
            onClick = onRetry,
            modifier = Modifier.height(48.dp).fillMaxWidth(0.32f),
            shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(10.dp)),
            colors = ClickableSurfaceDefaults.colors(
                containerColor = CardDark,
                focusedContainerColor = CardFocused
            )
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Yeniden tara", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            }
        }
    }
}


/** Decode user wallpapers at a bounded size to avoid exhausting memory on older TVs. */
private fun loadWallpaperBitmap(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = 1
        while (bounds.outWidth / inSampleSize > 1920 || bounds.outHeight / inSampleSize > 1080) {
            inSampleSize *= 2
        }
        inPreferredConfig = Bitmap.Config.RGB_565
    }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}
