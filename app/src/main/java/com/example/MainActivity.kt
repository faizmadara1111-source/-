package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.TafsirSheet
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.ReadingLogScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SadaqahQuranTheme
import com.example.ui.viewmodel.MainViewModel

const val ROUTE_MUSHAF = "mushaf"
const val ROUTE_LOG = "reading_log"
const val ROUTE_DOWNLOADS = "downloads"
const val ROUTE_SEARCH = "search"
const val ROUTE_SETTINGS = "settings"

private data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            DisposableEffect(preferences.keepScreenOn) {
                if (preferences.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SadaqahQuranTheme(darkTheme = preferences.bgTheme.isDark) {
                    SadaqahQuranApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun SadaqahQuranApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_MUSHAF

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val pageAyahs by viewModel.currentPageAyahs.collectAsStateWithLifecycle()
    val highlightedAyahKey by viewModel.highlightedAyahKey.collectAsStateWithLifecycle()
    val isPageLoading by viewModel.isPageLoading.collectAsStateWithLifecycle()
    val pageNetworkMessage by viewModel.pageNetworkMessage.collectAsStateWithLifecycle()
    val isBookmarked by viewModel.isCurrentPageBookmarked.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val cachedSurahs by viewModel.cachedSurahNumbers.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val selectedTafsirAyah by viewModel.selectedTafsirAyah.collectAsStateWithLifecycle()
    val isTafsirLoading by viewModel.isTafsirLoading.collectAsStateWithLifecycle()
    val tafsirEntries by viewModel.currentTafsirEntries.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val readingStats by viewModel.readingStats.collectAsStateWithLifecycle()
    val khatmat by viewModel.khatmat.collectAsStateWithLifecycle()
    val sessionSortOrder by viewModel.sessionSortOrder.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showTafsirSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navItems = remember {
        listOf(
            NavItem(ROUTE_MUSHAF, "المصحف", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            NavItem(ROUTE_LOG, "السجل", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
            NavItem(ROUTE_DOWNLOADS, "التنزيلات", Icons.Rounded.CloudDownload, Icons.Outlined.CloudDownload),
            NavItem(ROUTE_SEARCH, "البحث", Icons.Rounded.Search, Icons.Outlined.Search),
            NavItem(ROUTE_SETTINGS, "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(ROUTE_MUSHAF) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column {
                    MiniAudioPlayerBar(
                        audioState = audioState,
                        onTogglePlayPause = viewModel.audioController::togglePlayPause,
                        onNextSurah = viewModel.audioController::playNextSurah,
                        onPrevSurah = viewModel.audioController::playPreviousSurah,
                        onSeekTo = viewModel.audioController::seekTo,
                        onSkipBy = viewModel.audioController::skipBy,
                        onCycleRepeat = viewModel.audioController::cycleRepeatMode,
                        onSelectReciter = viewModel::setReciter,
                        onDismiss = viewModel.audioController::dismissPlayer
                    )
                    if (!useNavigationRail) {
                        NavigationBar {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_MUSHAF,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_MUSHAF) {
                        MushafScreen(
                            currentPage = currentPage,
                            pageAyahs = pageAyahs,
                            highlightedAyahKey = highlightedAyahKey,
                            isPageLoading = isPageLoading,
                            pageNetworkMessage = pageNetworkMessage,
                            preferences = preferences,
                            isBookmarked = isBookmarked,
                            bookmarks = bookmarks,
                            cachedSurahs = cachedSurahs,
                            onPageChanged = { viewModel.navigateToPage(it) },
                            onRetryLoadPage = viewModel::retryLoadCurrentPage,
                            onToggleBookmark = viewModel::toggleCurrentPageBookmark,
                            onOpenTafsir = { ayah ->
                                viewModel.openTafsirForAyah(ayah)
                                showTafsirSheet = true
                            },
                            onPlaySurahAudio = viewModel::playSurahAudio,
                            onSelectBgTheme = viewModel::setBgTheme,
                            onSelectStyle = viewModel::setMushafStyle,
                            onSelectScrollDirection = viewModel::setScrollDirection,
                            onFontSizeChange = viewModel::setFontSize,
                            onLogSession = viewModel::logManualSession,
                            onAmeenClick = viewModel::incrementAmeen
                        )
                    }

                    composable(ROUTE_LOG) {
                        ReadingLogScreen(
                            stats = readingStats,
                            khatmat = khatmat,
                            startOfDayHour = preferences.startOfDayHour,
                            sortOrder = sessionSortOrder,
                            currentMushafPage = currentPage,
                            isDark = preferences.bgTheme.isDark,
                            onStartOfDayChange = viewModel::setStartOfDayHour,
                            onSortOrderChange = viewModel::setSessionSortOrder,
                            onLogSession = viewModel::logManualSession,
                            onDeleteSession = viewModel::deleteReadingSession,
                            onCreateKhatmah = viewModel::createKhatmah,
                            onUpdateKhatmahPage = viewModel::updateKhatmahPage,
                            onActivateKhatmah = viewModel::activateKhatmah,
                            onDeleteKhatmah = viewModel::deleteKhatmah,
                            onOpenPageInMushaf = { page ->
                                viewModel.navigateToPage(page)
                                navigateToTab(ROUTE_MUSHAF)
                            }
                        )
                    }

                    composable(ROUTE_DOWNLOADS) {
                        DownloadsScreen(
                            downloads = downloads,
                            selectedTafsirId = preferences.selectedTafsirId,
                            selectedReciterId = preferences.selectedReciterId,
                            isDark = preferences.bgTheme.isDark,
                            onDownloadSurahText = viewModel::downloadSurahText,
                            onDownloadTafsir = viewModel::downloadTafsirForSurah,
                            onDownloadAudio = viewModel::downloadSurahAudio,
                            onDownloadStarterPack = viewModel::downloadStarterOfflinePack,
                            onDeleteDownload = viewModel::deleteDownload,
                            onOpenSurahInMushaf = { page ->
                                viewModel.navigateToPage(page)
                                navigateToTab(ROUTE_MUSHAF)
                            }
                        )
                    }

                    composable(ROUTE_SEARCH) {
                        SearchScreen(
                            searchState = searchState,
                            isDark = preferences.bgTheme.isDark,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSearchSubmit = viewModel::executeSearch,
                            onResultClick = { page, surah, ayah ->
                                viewModel.navigateToPage(page, surah, ayah)
                                navigateToTab(ROUTE_MUSHAF)
                            }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            khatmat = khatmat,
                            onSelectBgTheme = viewModel::setBgTheme,
                            onSelectStyle = viewModel::setMushafStyle,
                            onSelectScrollDirection = viewModel::setScrollDirection,
                            onFontSizeChange = viewModel::setFontSize,
                            onStartOfDayChange = viewModel::setStartOfDayHour,
                            onKeepScreenOnChange = viewModel::setKeepScreenOn,
                            onActivateKhatmah = viewModel::activateKhatmah,
                            onCreateKhatmahTrack = { track ->
                                viewModel.createKhatmah("ختمة $track — صدقة جارية على أبي", track, 4, 1)
                            },
                            onOpenDownloads = { navigateToTab(ROUTE_DOWNLOADS) },
                            onOpenKhatmat = { navigateToTab(ROUTE_LOG) },
                            onResetCache = viewModel::resetOfflineCache,
                            onAmeenClick = viewModel::incrementAmeen
                        )
                    }
                }
            }
        }
    }

    if (showTafsirSheet) {
        TafsirSheet(
            currentPage = currentPage,
            selectedAyah = selectedTafsirAyah,
            pageAyahs = pageAyahs,
            selectedTafsirId = preferences.selectedTafsirId,
            tafsirEntries = tafsirEntries,
            isLoading = isTafsirLoading,
            onSelectTafsirSource = viewModel::selectTafsirSource,
            onDownloadCurrentTafsir = viewModel::downloadTafsirForSurah,
            onPlayPageAudio = viewModel::playSurahAudio,
            onNavigatePage = { page -> viewModel.navigateToPage(page) },
            onDismiss = {
                showTafsirSheet = false
                viewModel.closeTafsir()
            }
        )
    }
}
