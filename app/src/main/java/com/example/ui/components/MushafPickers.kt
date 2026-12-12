package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.BookmarkEntity
import com.example.data.model.MushafStyle
import com.example.data.model.QuranCatalog
import com.example.data.model.ScrollDirectionMode
import com.example.ui.theme.MushafBgTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafNavigatorSheet(
    currentPage: Int,
    cachedSurahs: Set<Int>,
    bookmarks: List<BookmarkEntity>,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var filterQuery by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf(currentPage.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 620.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "فهرس المصحف الشريف",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("السور") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الأجزاء") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("الصفحات والعلامات") })
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> {
                    OutlinedTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = { Text("ابحث عن اسم السورة...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_filter_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val filtered = remember(filterQuery) {
                        if (filterQuery.isBlank()) QuranCatalog.surahs
                        else {
                            val norm = QuranCatalog.normalizeArabic(filterQuery)
                            QuranCatalog.surahs.filter {
                                QuranCatalog.normalizeArabic(it.nameAr).contains(norm) ||
                                    it.number.toString() == filterQuery.trim()
                            }
                        }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filtered, key = { it.number }) { surah ->
                            val isCached = surah.number in cachedSurahs
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onJumpToPage(surah.startPage)
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = QuranCatalog.toArabicDigits(surah.number),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "سورة ${surah.nameAr}",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "${surah.revelationType} • ${QuranCatalog.toArabicDigits(surah.ayahCount)} آية • جزء ${QuranCatalog.toArabicDigits(surah.juz)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isCached) {
                                            Icon(
                                                imageVector = Icons.Rounded.CloudDone,
                                                contentDescription = "متاحة بدون إنترنت",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = "ص ${QuranCatalog.toArabicDigits(surah.startPage)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }

                1 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(QuranCatalog.ajza, key = { it.number }) { juz ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onJumpToPage(juz.startPage)
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(juz.nameAr, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "صفحة ${QuranCatalog.toArabicDigits(juz.startPage)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }

                2 -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pageInput,
                                onValueChange = { txt ->
                                    if (txt.all { it.isDigit() } && txt.length <= 3) pageInput = txt
                                },
                                label = { Text("رقم الصفحة (1 - 604)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = {
                                    val p = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: currentPage
                                    onJumpToPage(p)
                                    onDismiss()
                                }
                            ) {
                                Text("انتقال")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("العلامات المرجعية المحفوظة", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (bookmarks.isEmpty()) {
                            Text(
                                text = "لا توجد علامات مرجعية محفوظة بعد. اضغط على أيقونة العلامة في أعلى المصحف لحفظ صفحة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(bookmarks, key = { it.page }) { bm ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onJumpToPage(bm.page)
                                                onDismiss()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bookmark,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("سورة ${bm.surahName}", style = MaterialTheme.typography.titleMedium)
                                                    Text(bm.note, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            Text(
                                                text = "ص ${QuranCatalog.toArabicDigits(bm.page)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAppearanceSheet(
    preferences: UserPreferences,
    onSelectBgTheme: (MushafBgTheme) -> Unit,
    onSelectStyle: (MushafStyle) -> Unit,
    onSelectScrollDirection: (ScrollDirectionMode) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("تنسيق المصحف والخلفية", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(14.dp))

            Text("لون خلفية الصفحة (يُحفظ تلقائياً)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(MushafBgTheme.entries) { theme ->
                    val isSelected = theme == preferences.bgTheme
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSelectBgTheme(theme) }
                            .testTag("theme_swatch_${theme.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(theme.pageSurfaceColor)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else theme.borderColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = theme.labelAr,
                                    tint = theme.accentColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = theme.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Text("نوع المصحف / العرض", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MushafStyle.entries.forEach { style ->
                    FilterChip(
                        selected = preferences.mushafStyle == style,
                        onClick = { onSelectStyle(style) },
                        label = { Text(style.labelAr) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("اتجاه التقليب أو التمرير", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ScrollDirectionMode.entries) { mode ->
                    FilterChip(
                        selected = preferences.scrollDirection == mode,
                        onClick = { onSelectScrollDirection(mode) },
                        label = { Text(mode.labelAr) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("حجم خط الآيات", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${preferences.fontSizeSp.roundToInt()} sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = preferences.fontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 18f..36f
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun LogReadingSessionDialog(
    currentPage: Int,
    onConfirm: (surahNumber: Int, fromPage: Int, toPage: Int, minutes: Int, readingType: String) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultSurah = QuranCatalog.surahForPage(currentPage)
    var fromPageStr by remember { mutableStateOf(currentPage.toString()) }
    var toPageStr by remember { mutableStateOf(currentPage.toString()) }
    var minutesStr by remember { mutableStateOf("10") }
    var selectedType by remember { mutableStateOf("تلاوة") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل قراءة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "السورة الحالية: سورة ${defaultSurah.nameAr}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fromPageStr,
                        onValueChange = { if (it.all(Char::isDigit)) fromPageStr = it },
                        label = { Text("من صفحة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toPageStr,
                        onValueChange = { if (it.all(Char::isDigit)) toPageStr = it },
                        label = { Text("إلى صفحة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minutesStr,
                    onValueChange = { if (it.all(Char::isDigit)) minutesStr = it },
                    label = { Text("المدة بالدقائق") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("نوع القراءة:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("تلاوة", "حفظ", "مراجعة").forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fromP = fromPageStr.toIntOrNull()?.coerceIn(1, 604) ?: currentPage
                    val toP = toPageStr.toIntOrNull()?.coerceIn(fromP, 604) ?: fromP
                    val mins = minutesStr.toIntOrNull()?.coerceIn(1, 300) ?: 10
                    val surah = QuranCatalog.surahForPage(fromP).number
                    onConfirm(surah, fromP, toP, mins, selectedType)
                    onDismiss()
                }
            ) {
                Text("حفظ في السجل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
