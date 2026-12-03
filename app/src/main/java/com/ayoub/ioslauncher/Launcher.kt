package com.ayoub.ioslauncher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class AppItem(val label: String, val pkg: String, val icon: ImageBitmap)

fun loadApps(ctx: Context): List<AppItem> {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != ctx.packageName }
        .map {
            AppItem(
                it.loadLabel(pm).toString(),
                it.activityInfo.packageName,
                it.loadIcon(pm).toBitmap(160, 160).asImageBitmap()
            )
        }
        .distinctBy { it.pkg }
        .sortedBy { it.label.lowercase() }
}

@Composable
fun LauncherScreen(prefs: Prefs, reload: Int) {
    val ctx = LocalContext.current
    val apps by produceState(emptyList<AppItem>(), reload) {
        value = withContext(Dispatchers.Default) { loadApps(ctx) }
    }
    var showSettings by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }

    BackHandler(enabled = showSettings || showSearch) { showSettings = false; showSearch = false }

    val dockPkgs = prefs.dock ?: apps.take(4).map { it.pkg }
    val dockApps = dockPkgs.mapNotNull { p -> apps.find { it.pkg == p } }.take(4)
    val grid = apps.filter { it.pkg !in dockApps.map { d -> d.pkg } }

    fun toggleDock(app: AppItem) {
        val cur = dockApps.map { it.pkg }
        prefs.setDock(if (app.pkg in cur) cur - app.pkg else (cur + app.pkg).takeLast(4))
    }

    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = prefs.dim))) {
        if (showSettings) {
            SettingsScreen(prefs) { showSettings = false }
        } else if (showSearch) {
            SearchScreen(apps) { showSearch = false }
        } else {
            HomeScreen(prefs, grid, dockApps, ::toggleDock, onSettings = { showSettings = true },
                onSearch = { showSearch = true })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    prefs: Prefs, grid: List<AppItem>, dock: List<AppItem>,
    onToggleDock: (AppItem) -> Unit, onSettings: () -> Unit, onSearch: () -> Unit
) {
    val rows = 5
    val pages = grid.chunked(prefs.columns * rows).ifEmpty { listOf(emptyList()) }
    val pager = rememberPagerState { pages.size }

    Column(
        Modifier.fillMaxSize()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null,
                onClick = {}, onLongClick = onSettings
            )
            .statusBarsPadding().navigationBarsPadding()
    ) {
        if (prefs.clock) ClockWidget() else Spacer(Modifier.height(24.dp))

        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            Column(
                Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                pages[page].chunked(prefs.columns).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { app ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                AppCell(app, prefs, false) { onToggleDock(app) }
                            }
                        }
                        repeat(prefs.columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        // Puntos de página + búsqueda (como iOS)
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                Box(
                    Modifier.padding(3.dp).size(7.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = if (i == pager.currentPage) 0.95f else 0.4f))
                )
            }
        }
        Box(
            Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.25f))
                .combinedClickable(onClick = onSearch)
                .padding(horizontal = 28.dp, vertical = 6.dp)
        ) { Text("🔍  Buscar", color = Color.White, fontSize = 13.sp) }

        // Dock
        Row(
            Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.28f)).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            dock.forEach { AppCell(it, prefs, true, showLabel = false) { onToggleDock(it) } }
        }
    }
}

@Composable
fun ClockWidget() {
    val now by produceState(LocalDateTime.now()) {
        while (true) { value = LocalDateTime.now(); delay(15_000) }
    }
    Column(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            now.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.getDefault())),
            color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, fontWeight = FontWeight.Medium
        )
        Text(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCell(
    app: AppItem, prefs: Prefs, inDock: Boolean,
    showLabel: Boolean = prefs.labels, onToggleDock: () -> Unit
) {
    val ctx = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Column(
        Modifier.combinedClickable(
            onClick = { ctx.packageManager.getLaunchIntentForPackage(app.pkg)?.let { ctx.startActivity(it) } },
            onLongClick = { menu = true }
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            app.icon, null,
            Modifier.size(prefs.iconSize.dp).clip(RoundedCornerShape(percent = prefs.corner))
        )
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                app.label, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = (prefs.iconSize + 12).dp),
                style = TextStyle(fontSize = 11.sp, shadow = Shadow(Color.Black.copy(alpha = 0.5f), blurRadius = 4f))
            )
        }
        DropdownMenu(menu, { menu = false }) {
            DropdownMenuItem(
                text = { Text(if (inDock) "Quitar del dock" else "Fijar en el dock") },
                onClick = { menu = false; onToggleDock() })
            DropdownMenuItem(text = { Text("Información de la app") }, onClick = {
                menu = false
                ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.pkg}")))
            })
            DropdownMenuItem(text = { Text("Desinstalar", color = Color(0xFFFF3B30)) }, onClick = {
                menu = false
                ctx.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.pkg}")))
            })
        }
    }
}

@Composable
fun SearchScreen(apps: List<AppItem>, onClose: () -> Unit) {
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    val results = if (q.isBlank()) apps else apps.filter { it.label.contains(q, ignoreCase = true) }
    Column(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).statusBarsPadding().padding(16.dp)) {
        OutlinedTextField(
            q, { q = it }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Buscar apps") }, shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedContainerColor = Color.White.copy(alpha = 0.15f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.15f)
            )
        )
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyColumn {
            items(results.size) { i ->
                val a = results[i]
                Row(
                    Modifier.fillMaxWidth().combinedClickable(onClick = {
                        ctx.packageManager.getLaunchIntentForPackage(a.pkg)?.let { ctx.startActivity(it) }
                        onClose()
                    }).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(a.icon, null, Modifier.size(44.dp).clip(RoundedCornerShape(22)))
                    Spacer(Modifier.width(12.dp))
                    Text(a.label, color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}
