package app.estante.reader.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.i18n.Strings
import app.estante.reader.ui.components.EnergyBackground
import app.estante.reader.ui.components.GrainOverlay
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.screens.HomeScreen
import app.estante.reader.ui.screens.QuotesScreen
import app.estante.reader.ui.screens.ReaderScreen
import app.estante.reader.ui.screens.RhythmScreen
import app.estante.reader.ui.screens.SearchScreen
import app.estante.reader.ui.screens.SettingsScreen
import app.estante.reader.ui.theme.EstanteTheme
import app.estante.reader.ui.theme.EnergyMotion
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.themeOf

@Composable
fun EstanteApp(
    vm: AppViewModel = viewModel(),
    importUri: Uri? = null,
    onImportConsumed: () -> Unit = {},
) {
    val data by vm.data.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val strings = remember(data.settings.lang) { Strings.load(context, data.settings.lang) }
    LaunchedEffect(importUri) {
        if (importUri != null) {
            vm.importEpub(importUri)
            onImportConsumed()
        }
    }
    CompositionLocalProvider(LocalStrings provides strings) {
        EstanteTheme(data.settings.theme) {
            var screen by rememberSaveable { mutableStateOf("home") }
            var readerId by rememberSaveable { mutableStateOf<String?>(null) }
            val snackbar = remember { SnackbarHostState() }
            LaunchedEffect(Unit) {
                vm.messages.collect { snackbar.showSnackbar(it) }
            }
            val openDoc = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION,
                        )
                    }
                    vm.importEpub(uri)
                }
            }
            val importBook = { openDoc.launch(arrayOf("application/epub+zip")) }

            BackHandler(enabled = readerId != null || screen != "home") {
                if (readerId != null) readerId = null else screen = "home"
            }

            val tints = LocalTints.current
            Box(Modifier.fillMaxSize().background(tints.bg)) {
                SystemBars(light = themeOf(data.settings.theme).isLight)
                EnergyBackground()
                if (tints.grain) {
                    GrainOverlay(strength = .55f)
                }
                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    Box(Modifier.weight(1f)) {
                        val book = readerId?.let { id -> data.books.firstOrNull { it.id == id } }
                        if (readerId != null && book != null) {
                            ReaderScreen(book = book, data = data, vm = vm, onBack = { readerId = null })
                        } else {
                            AnimatedContent(
                                targetState = screen,
                                transitionSpec = {
                                    (fadeIn(tween(260, easing = EnergyMotion.EaseEmerge)) + slideInVertically(tween(260, easing = EnergyMotion.EaseEmerge)) { it / 24 }) togetherWith fadeOut(tween(140, easing = EnergyMotion.EaseRecede))
                                },
                                label = "screen",
                            ) { target ->
                                when (target) {
                                    "quotes" -> QuotesScreen(data, vm)
                                    "rhythm" -> RhythmScreen(data, vm.streak())
                                    "settings" -> SettingsScreen(
                                        data = data,
                                        streak = vm.streak(),
                                        onUpdateSettings = { transform -> vm.updateSettings(transform) },
                                        onImport = importBook,
                                    )
                                    "search" -> SearchScreen(data, vm) { screen = "home" }
                                    else -> HomeScreen(
                                        data = data,
                                        todaySeconds = vm.todaySeconds(),
                                        streak = vm.streak(),
                                        onOpenBook = { readerId = it.id },
                                        onSearch = { screen = "search" },
                                        onRemoveBook = { vm.removeBook(it) },
                                    )
                                }
                            }
                        }
                    }
                    if (readerId == null) {
                        Dock(current = screen, onSelect = { screen = it })
                    }
                }
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp))

                if (readerId == null && screen != "search") {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 108.dp)
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(tints.pop))
                            .pressable { importBook() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            LocalStrings.current.t("Importar EPUB do armazenamento"),
                            tint = tints.onPop,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemBars(light: Boolean) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val activity = context as? android.app.Activity ?: return@SideEffect
        val controller = androidx.core.view.WindowCompat.getInsetsController(activity.window, view)
        controller.isAppearanceLightStatusBars = light
        controller.isAppearanceLightNavigationBars = light
    }
}

@Composable
private fun Dock(current: String, onSelect: (String) -> Unit) {
    val t = LocalTints.current
    val s = LocalStrings.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(t.card)
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (t.isLight) .85f else .20f),
                            t.rc1.copy(alpha = .14f),
                            Color.Transparent,
                        ),
                    ),
                    RoundedCornerShape(30.dp),
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockItem("home", Icons.Rounded.AutoStories, s.t("Início"), current, t.rc1, t.rc2, onSelect)
            DockItem("quotes", Icons.Rounded.FormatQuote, s.t("Trechos"), current, t.rc1, t.rc2, onSelect)
            DockItem("rhythm", Icons.Rounded.Insights, s.t("Seu ritmo"), current, t.rc1, t.rc2, onSelect)
            DockItem("settings", Icons.Rounded.Tune, s.t("Ajustes"), current, t.rc1, t.rc2, onSelect)
        }
    }
}

@Composable
private fun DockItem(
    id: String,
    icon: ImageVector,
    label: String,
    current: String,
    accent1: androidx.compose.ui.graphics.Color,
    accent2: androidx.compose.ui.graphics.Color,
    onSelect: (String) -> Unit,
) {
    val t = LocalTints.current
    val selected = current == id
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .size(54.dp)
            .clip(shape)
            .background(
                if (selected) Brush.linearGradient(listOf(accent1, accent2))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
            )
            .pressable { onSelect(id) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            label,
            tint = if (selected) t.onPop else t.ink2,
            modifier = Modifier.size(22.dp),
        )
    }
}
