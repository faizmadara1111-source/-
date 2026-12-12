package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.data.model.AyahEntity
import com.example.data.model.BookmarkEntity
import com.example.data.model.MushafStyle
import com.example.data.model.QuranCatalog
import com.example.data.model.ScrollDirectionMode
import com.example.ui.components.CompactDedicationStrip
import com.example.ui.components.LogReadingSessionDialog
import com.example.ui.components.MushafNavigatorSheet
import com.example.ui.components.QuickAppearanceSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MushafBgTheme
import com.example.ui.theme.TealPrimary
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun MushafScreen(
    currentPage: Int,
    pageAyahs: List<AyahEntity>,
    highlightedAyahKey: String?,
    isPageLoading: Boolean,
    pageNetworkMessage: String?,
    preferences: UserPreferences,
    isBookmarked: Boolean,
    bookmarks: List<BookmarkEntity>,
    cachedSurahs: Set<Int>,
    onPageChanged: (Int) -> Unit,
    onRetryLoadPage: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenTafsir: (AyahEntity?) -> Unit,
    onPlaySurahAudio: (Int) -> Unit,
    onSelectBgTheme: (MushafBgTheme) -> Unit,
    onSelectStyle: (MushafStyle) -> Unit,
    onSelectScrollDirection: (ScrollDirectionMode) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onLogSession: (Int, Int, Int, Int, String) -> Unit,
    onAmeenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNavigatorSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showLogDialog by remember { mutableStateOf(false) }

    val theme = preferences.bgTheme
    val surahMeta = remember(currentPage) { QuranCatalog.surahForPage(currentPage) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.pageSurfaceColor)
    ) {
        // Subtle Dedication Strip + Quick Action Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CompactDedicationStrip(
                ameenCount = preferences.ameenCount,
                onAmeenClick = onAmeenClick
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = theme.accentColor.copy(alpha = 0.10f),
                    modifier = Modifier
                        .clickable { showNavigatorSheet = true }
                        .testTag("mushaf_index_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "فهرس المصحف",
                            tint = theme.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سورة ${surahMeta.nameAr}",
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onPlaySurahAudio(surahMeta.number) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("mushaf_play_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "تشغيل التلاوة",
                            tint = theme.accentColor
                        )
                    }
                    IconButton(
                        onClick = { onOpenTafsir(null) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("mushaf_tafsir_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "التفسير",
                            tint = theme.accentColor
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("mushaf_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "علامة مرجعية",
                            tint = if (isBookmarked) GoldAccent else theme.secondaryTextColor
                        )
                    }
                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("mushaf_appearance_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "لون الخلفية ونوع المصحف",
                            tint = theme.accentColor
                        )
                    }
                }
            }
        }

        // Main Authentic Mushaf Page Viewer (Screenshot 4 Layout)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val useVerticalPager = when (preferences.scrollDirection) {
                ScrollDirectionMode.VERTICAL -> true
                ScrollDirectionMode.HORIZONTAL -> false
                ScrollDirectionMode.AUTO -> maxWidth > maxHeight
            }

            val pagerState = rememberPagerState(
                initialPage = (currentPage - 1).coerceIn(0, 603),
                pageCount = { 604 }
            )

            LaunchedEffect(currentPage) {
                val targetIndex = (currentPage - 1).coerceIn(0, 603)
                if (pagerState.currentPage != targetIndex) {
                    pagerState.scrollToPage(targetIndex)
                }
            }

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { settled ->
                        val pageNum = settled + 1
                        if (pageNum != currentPage) {
                            onPageChanged(pageNum)
                        }
                    }
            }

            if (useVerticalPager) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    pageSpacing = 8.dp
                ) { pageIndex ->
                    AuthenticMushafPage(
                        pageNumber = pageIndex + 1,
                        isCurrentActivePage = (pageIndex + 1) == currentPage,
                        ayahs = if ((pageIndex + 1) == currentPage) pageAyahs else emptyList(),
                        highlightedAyahKey = highlightedAyahKey,
                        isLoading = isPageLoading && (pageIndex + 1) == currentPage,
                        networkMessage = if ((pageIndex + 1) == currentPage) pageNetworkMessage else null,
                        preferences = preferences,
                        onOpenTafsir = onOpenTafsir,
                        onRetryLoad = onRetryLoadPage,
                        onJumpToPage = onPageChanged
                    )
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    pageSpacing = 8.dp
                ) { pageIndex ->
                    AuthenticMushafPage(
                        pageNumber = pageIndex + 1,
                        isCurrentActivePage = (pageIndex + 1) == currentPage,
                        ayahs = if ((pageIndex + 1) == currentPage) pageAyahs else emptyList(),
                        highlightedAyahKey = highlightedAyahKey,
                        isLoading = isPageLoading && (pageIndex + 1) == currentPage,
                        networkMessage = if ((pageIndex + 1) == currentPage) pageNetworkMessage else null,
                        preferences = preferences,
                        onOpenTafsir = onOpenTafsir,
                        onRetryLoad = onRetryLoadPage,
                        onJumpToPage = onPageChanged
                    )
                }
            }
        }

        // Clean Bottom Mushaf Footer Bar
        Surface(
            color = theme.pageSurfaceColor,
            border = BorderStroke(0.5.dp, theme.borderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (currentPage > 1) onPageChanged(currentPage - 1) },
                    enabled = currentPage > 1,
                    modifier = Modifier.testTag("prev_page_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "الصفحة السابقة",
                        tint = if (currentPage > 1) theme.accentColor else theme.secondaryTextColor.copy(alpha = 0.4f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = theme.accentColor.copy(alpha = 0.1f),
                        modifier = Modifier.clickable { showNavigatorSheet = true }
                    ) {
                        Text(
                            text = "${currentPage} / 604",
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TealPrimary.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clickable { showLogDialog = true }
                            .testTag("quick_log_reading_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = "تسجيل تلاوة",
                                tint = theme.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "تلاوة",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.accentColor
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { if (currentPage < 604) onPageChanged(currentPage + 1) },
                    enabled = currentPage < 604,
                    modifier = Modifier.testTag("next_page_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "الصفحة التالية",
                        tint = if (currentPage < 604) theme.accentColor else theme.secondaryTextColor.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }

    if (showNavigatorSheet) {
        MushafNavigatorSheet(
            currentPage = currentPage,
            cachedSurahs = cachedSurahs,
            bookmarks = bookmarks,
            onJumpToPage = onPageChanged,
            onDismiss = { showNavigatorSheet = false }
        )
    }

    if (showAppearanceSheet) {
        QuickAppearanceSheet(
            preferences = preferences,
            onSelectBgTheme = onSelectBgTheme,
            onSelectStyle = onSelectStyle,
            onSelectScrollDirection = onSelectScrollDirection,
            onFontSizeChange = onFontSizeChange,
            onDismiss = { showAppearanceSheet = false }
        )
    }

    if (showLogDialog) {
        LogReadingSessionDialog(
            currentPage = currentPage,
            onConfirm = onLogSession,
            onDismiss = { showLogDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthenticMushafPage(
    pageNumber: Int,
    isCurrentActivePage: Boolean,
    ayahs: List<AyahEntity>,
    highlightedAyahKey: String?,
    isLoading: Boolean,
    networkMessage: String?,
    preferences: UserPreferences,
    onOpenTafsir: (AyahEntity?) -> Unit,
    onRetryLoad: () -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    val theme = preferences.bgTheme
    val pageSurah = remember(pageNumber) { QuranCatalog.surahForPage(pageNumber) }
    val pageJuz = remember(pageNumber) { QuranCatalog.juzForPage(pageNumber) }
    val pageHizb = remember(pageNumber) { QuranCatalog.hizbForPage(pageNumber) }
    val isColoredMode = preferences.mushafStyle == MushafStyle.SIMPLIFIED
    val markerAccent = if (isColoredMode && !theme.isDark) TealPrimary else theme.accentColor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.pageSurfaceColor, RoundedCornerShape(14.dp))
            .border(1.dp, theme.borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Screenshot 4 exact top row: الجزء 23 | الحزب 46 | سورة ...
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "الجزء ${pageJuz.number}",
                style = MaterialTheme.typography.labelMedium,
                color = theme.secondaryTextColor
            )
            Text(
                text = "الحزب $pageHizb",
                style = MaterialTheme.typography.labelMedium,
                color = theme.secondaryTextColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = pageSurah.nameAr,
                style = MaterialTheme.typography.labelMedium,
                color = theme.secondaryTextColor,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(color = theme.borderColor.copy(alpha = 0.6f))

        if (!isCurrentActivePage || (isLoading && ayahs.isEmpty())) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = markerAccent)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "صفحة $pageNumber — سورة ${pageSurah.nameAr}",
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        color = theme.textColor
                    )
                }
            }
        } else if (ayahs.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "صفحة $pageNumber • سورة ${pageSurah.nameAr}",
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    color = theme.textColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = networkMessage ?: "هذه الصفحة غير محمّلة محلياً بعد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.secondaryTextColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetryLoad) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تنزيل الصفحة الآن")
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "صفحات متاحة دائماً بدون إنترنت:",
                    style = MaterialTheme.typography.labelLarge,
                    color = markerAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "الفاتحة" to 1,
                        "آية الكرسي" to 42,
                        "سورة الملك" to 562,
                        "الضحى والشرح" to 596,
                        "المعوذات" to 604
                    ).forEach { (label, targetPage) ->
                        AssistChip(
                            onClick = { onJumpToPage(targetPage) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        } else {
            val groupedBySurah = remember(ayahs) { ayahs.groupBy { it.surahNumber } }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                groupedBySurah.forEach { (surahNum, surahAyahs) ->
                    val surahInfo = QuranCatalog.surahByNumber(surahNum)
                    val startsHere = surahAyahs.first().ayahNumber == 1
                    if (startsHere) {
                        OrnateSurahBanner(
                            surahName = surahInfo.nameAr,
                            isColoredMode = isColoredMode,
                            isDark = theme.isDark
                        )
                        if (surahNum != 1 && surahNum != 9) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = (preferences.fontSizeSp + 1).sp,
                                color = theme.textColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }

                    val verseParagraph = buildAnnotatedString {
                        surahAyahs.forEach { a ->
                            val isHighlighted = highlightedAyahKey == "${a.surahNumber}:${a.ayahNumber}"
                            val text = a.textUthmani
                            if (isHighlighted) {
                                withStyle(
                                    SpanStyle(
                                        background = Color(0xFFFCE883),
                                        color = Color(0xFF1A221E),
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(text)
                                }
                            } else {
                                append(text)
                            }
                            withStyle(
                                SpanStyle(
                                    color = markerAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(" ﴿${QuranCatalog.toArabicDigits(a.ayahNumber)}﴾ ")
                            }
                        }
                    }

                    Text(
                        text = verseParagraph,
                        fontFamily = AmiriFontFamily,
                        fontSize = preferences.fontSizeSp.sp,
                        lineHeight = (preferences.fontSizeSp * 1.82f).sp,
                        color = theme.textColor,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTafsir(surahAyahs.first()) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(surahAyahs, key = { it.globalNumber }) { ayah ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = markerAccent.copy(alpha = 0.09f),
                                modifier = Modifier.clickable { onOpenTafsir(ayah) }
                            ) {
                                Text(
                                    text = "تفسير ${QuranCatalog.toArabicDigits(ayah.ayahNumber)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = markerAccent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Screenshot 4 bottom row: page number centered & mode label on side
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تلاوة",
                style = MaterialTheme.typography.labelSmall,
                color = markerAccent.copy(alpha = 0.85f)
            )
            Text(
                text = "$pageNumber",
                style = MaterialTheme.typography.labelMedium,
                color = theme.secondaryTextColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isColoredMode) "ملون" else "المدينة",
                style = MaterialTheme.typography.labelSmall,
                color = theme.secondaryTextColor
            )
        }
    }
}

@Composable
private fun OrnateSurahBanner(
    surahName: String,
    isColoredMode: Boolean,
    isDark: Boolean
) {
    val bgColor = when {
        isDark -> Color(0xFF1A332B)
        isColoredMode -> Color(0xFFE0EFF8)
        else -> Color(0xFFE7F0E4)
    }
    val borderColor = when {
        isDark -> GoldAccent.copy(alpha = 0.7f)
        isColoredMode -> TealPrimary.copy(alpha = 0.65f)
        else -> Color(0xFF3E6B47)
    }
    val textColor = when {
        isDark -> Color(0xFFF3E5B8)
        isColoredMode -> TealPrimary
        else -> Color(0xFF1C3B22)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(3.dp)
            .border(0.75.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "۞", color = GoldAccent, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "سُورَةُ $surahName",
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "۞", color = GoldAccent, fontSize = 16.sp)
        }
    }
}
