package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KhatmahEntity
import com.example.data.model.QuranCatalog
import com.example.ui.components.GoldenTopHeader
import com.example.ui.components.LogReadingSessionDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.StatAmberBg
import com.example.ui.theme.StatAmberTint
import com.example.ui.theme.StatBlueBg
import com.example.ui.theme.StatBlueTint
import com.example.ui.theme.StatMintBg
import com.example.ui.theme.StatMintTint
import com.example.ui.theme.StatPurpleBg
import com.example.ui.theme.StatPurpleTint
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.DailyReadingSummary
import com.example.ui.viewmodel.ReadingStatsUiState
import com.example.ui.viewmodel.SessionSortOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ReadingLogScreen(
    stats: ReadingStatsUiState,
    khatmat: List<KhatmahEntity>,
    startOfDayHour: Int,
    sortOrder: SessionSortOrder,
    currentMushafPage: Int,
    isDark: Boolean = false,
    onStartOfDayChange: (Int) -> Unit,
    onSortOrderChange: (SessionSortOrder) -> Unit,
    onLogSession: (Int, Int, Int, Int, String) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onCreateKhatmah: (String, String, Int, Int) -> Unit,
    onUpdateKhatmahPage: (KhatmahEntity, Int) -> Unit,
    onActivateKhatmah: (Long) -> Unit,
    onDeleteKhatmah: (Long) -> Unit,
    onOpenPageInMushaf: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDaySummary by remember { mutableStateOf<DailyReadingSummary?>(null) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showStartOfDayDialog by remember { mutableStateOf(false) }
    var showCreateKhatmahDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Screenshot 3 Golden Top Bar
        GoldenTopHeader(
            title = "سجل القراءة",
            isDark = isDark,
            trailingAction = {
                IconButton(
                    onClick = {
                        if (selectedTab == 0) showLogDialog = true else showCreateKhatmahDialog = true
                    },
                    modifier = Modifier.testTag("add_log_or_khatmah_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = if (selectedTab == 0) "تسجيل قراءة" else "ختمة جديدة"
                    )
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("الإحصائيات والسجل") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الختمات") })
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
            ) {
                // Screenshot 3: 2x2 Pastel Stat Cards Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PastelStatCard(
                                title = "اليوم",
                                value = "${stats.todayPages}",
                                unit = "صفحة",
                                icon = Icons.Rounded.CalendarToday,
                                bgColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else StatMintBg,
                                tintColor = if (isDark) MaterialTheme.colorScheme.primary else StatMintTint,
                                modifier = Modifier.weight(1f)
                            )
                            PastelStatCard(
                                title = "الأمس",
                                value = "${stats.yesterdayPages}",
                                unit = "صفحة",
                                icon = Icons.Rounded.Event,
                                bgColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else StatBlueBg,
                                tintColor = if (isDark) MaterialTheme.colorScheme.primary else StatBlueTint,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PastelStatCard(
                                title = "الإجمالي",
                                value = "${stats.totalPages}",
                                unit = "صفحة",
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                bgColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else StatAmberBg,
                                tintColor = if (isDark) GoldAccent else StatAmberTint,
                                modifier = Modifier.weight(1f)
                            )
                            PastelStatCard(
                                title = "الوقت",
                                value = "${stats.totalMinutes}",
                                unit = "دقيقة",
                                icon = Icons.Rounded.Timer,
                                bgColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else StatPurpleBg,
                                tintColor = if (isDark) MaterialTheme.colorScheme.primary else StatPurpleTint,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Screenshot 3: Start of Day Card Row
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStartOfDayDialog = true }
                            .testTag("start_of_day_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "بداية اليوم",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = formatHourAr(startOfDayHour),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "تعديل بداية اليوم",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "آخر 7 أيام (اضغط للتفاصيل)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Screenshot 3: Last 7 Days List with Date Badge
                items(stats.last7Days, key = { it.dayKey }) { day ->
                    val dayNumFormat = remember { SimpleDateFormat("d", Locale.ENGLISH) }
                    val monthFormat = remember { SimpleDateFormat("MMM", Locale.ENGLISH) }
                    val fullDateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH) }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedDaySummary = day }
                            .testTag("day_summary_${day.labelAr}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = TealContainer,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNumFormat.format(Date(day.dayKey)),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TealPrimary
                                        )
                                        Text(
                                            text = monthFormat.format(Date(day.dayKey)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TealPrimary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = day.labelAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = fullDateFormat.format(Date(day.dayKey)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${day.totalPages} ص",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (day.totalPages > 0) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${day.totalMinutes} د",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val completedCount = remember(khatmat) { khatmat.count { it.isCompleted } }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ثواب الختمات المهداة لأبي رحمه الله",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "الختمات المكتملة: ${completedCount} • الختمات الجارية: ${khatmat.count { !it.isCompleted }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                items(khatmat, key = { it.id }) { khatmah ->
                    KhatmahCard(
                        khatmah = khatmah,
                        onActivate = { onActivateKhatmah(khatmah.id) },
                        onAdvancePages = { delta ->
                            onUpdateKhatmahPage(khatmah, khatmah.currentPage + delta)
                        },
                        onOpenInMushaf = { onOpenPageInMushaf(khatmah.currentPage) },
                        onDelete = { onDeleteKhatmah(khatmah.id) }
                    )
                }
            }
        }
    }

    selectedDaySummary?.let { day ->
        DayDetailsBottomSheet(
            day = day,
            sortOrder = sortOrder,
            isDark = isDark,
            onSortOrderChange = onSortOrderChange,
            onDeleteSession = onDeleteSession,
            onOpenPage = { page ->
                selectedDaySummary = null
                onOpenPageInMushaf(page)
            },
            onDismiss = { selectedDaySummary = null }
        )
    }

    if (showLogDialog) {
        LogReadingSessionDialog(
            currentPage = currentMushafPage,
            onConfirm = onLogSession,
            onDismiss = { showLogDialog = false }
        )
    }

    if (showStartOfDayDialog) {
        StartOfDayPickerDialog(
            currentHour = startOfDayHour,
            onConfirm = onStartOfDayChange,
            onDismiss = { showStartOfDayDialog = false }
        )
    }

    if (showCreateKhatmahDialog) {
        CreateKhatmahDialog(
            onConfirm = onCreateKhatmah,
            onDismiss = { showCreateKhatmahDialog = false }
        )
    }
}

@Composable
private fun PastelStatCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    bgColor: Color,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tintColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = tintColor
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KhatmahCard(
    khatmah: KhatmahEntity,
    onActivate: () -> Unit,
    onAdvancePages: (Int) -> Unit,
    onOpenInMushaf: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = (khatmah.currentPage.toFloat() / 604f).coerceIn(0f, 1f)
    val percent = (progress * 100).roundToInt()
    val currentSurah = remember(khatmah.currentPage) { QuranCatalog.surahForPage(khatmah.currentPage) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (khatmah.isActive) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        border = if (khatmah.isActive) BorderStroke(1.5.dp, TealPrimary) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TealContainer
                        ) {
                            Text(
                                text = khatmah.trackType,
                                style = MaterialTheme.typography.labelSmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (khatmah.isActive) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نشطة الآن",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (khatmah.isCompleted) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "مكتملة",
                                tint = TealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = khatmah.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "وصلت إلى سورة ${currentSurah.nameAr} • صفحة ${khatmah.currentPage} من 604",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف الختمة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "الإنجاز: $percent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = TealPrimary
                )
                Text(
                    text = "الورد اليومي: ${khatmah.targetDailyPages} صفحات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!khatmah.isCompleted) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenInMushaf,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text("متابعة القراءة")
                    }
                    OutlinedButton(
                        onClick = { onAdvancePages(khatmah.targetDailyPages) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("+${khatmah.targetDailyPages} ص")
                    }
                    if (!khatmah.isActive) {
                        OutlinedButton(
                            onClick = onActivate,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("تفعيل")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDetailsBottomSheet(
    day: DailyReadingSummary,
    sortOrder: SessionSortOrder,
    isDark: Boolean,
    onSortOrderChange: (SessionSortOrder) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onOpenPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sortedSessions = remember(day.sessions, sortOrder) {
        when (sortOrder) {
            SessionSortOrder.NEWEST -> day.sessions.sortedByDescending { it.timestampMillis }
            SessionSortOrder.LONGEST -> day.sessions.sortedByDescending { it.durationMinutes }
            SessionSortOrder.MOST_PAGES -> day.sessions.sortedByDescending { it.pagesCount }
            SessionSortOrder.BY_TYPE -> day.sessions.sortedBy { it.readingType }
        }
    }
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.ENGLISH) }
    val dateHeaderFormat = remember { SimpleDateFormat("d/M/yyyy", Locale.ENGLISH) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, dragHandle = null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 640.dp)
        ) {
            GoldenTopHeader(
                title = "سجل القراءة",
                isDark = isDark,
                leadingAction = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = day.labelAr,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${dateHeaderFormat.format(Date(day.dayKey))} • ${day.totalPages} صفحات • ${day.totalMinutes} د",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable {
                            val entries = SessionSortOrder.entries
                            val next = entries[(entries.indexOf(sortOrder) + 1) % entries.size]
                            onSortOrderChange(next)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(sortOrder.labelAr, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SessionSortOrder.entries) { order ->
                        FilterChip(
                            selected = order == sortOrder,
                            onClick = { onSortOrderChange(order) },
                            label = { Text(order.labelAr) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (sortedSessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لم تُسجَّل جلسات قراءة في هذا اليوم.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(sortedSessions, key = { it.id }) { session ->
                            val typeColor = when (session.readingType) {
                                "حفظ" -> StatMintTint
                                "مراجعة" -> StatPurpleTint
                                else -> TealPrimary
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(TealContainer)
                                                .border(1.dp, TealPrimary.copy(alpha = 0.3f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${session.fromPage}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = TealPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "سورة ${session.surahName}",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "الوقت: ${session.durationMinutes} د • ${timeFormat.format(Date(session.timestampMillis))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = session.readingType,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = typeColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onOpenPage(session.fromPage) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "فتح الصفحة",
                                                tint = TealPrimary
                                            )
                                        }
                                        IconButton(onClick = { onDeleteSession(session.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف الجلسة",
                                                tint = MaterialTheme.colorScheme.error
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

@Composable
fun StartOfDayPickerDialog(
    currentHour: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(currentHour) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ضبط بداية اليوم") },
        text = {
            Column {
                Text(
                    text = "اختر الساعة التي يبدأ عندها حساب يوم جديد في سجل القراءة (مثلاً الفجر 4:00 ص أو 7:00 م).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "الساعة المختارة: ${formatHourAr(selectedHour)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TealPrimary
                )
                Slider(
                    value = selectedHour.toFloat(),
                    onValueChange = { selectedHour = it.roundToInt().coerceIn(0, 23) },
                    valueRange = 0f..23f,
                    steps = 22
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(selectedHour)
                onDismiss()
            }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun CreateKhatmahDialog(
    onConfirm: (title: String, trackType: String, targetDailyPages: Int, startPage: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("ختمة جديدة — صدقة جارية على أبي") }
    var trackType by remember { mutableStateOf("تلاوة") }
    var dailyPages by remember { mutableStateOf("4") }
    var startPage by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إنشاء ختمة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الختمة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("مسار الختمة:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("تلاوة", "حفظ", "مراجعة").forEach { type ->
                        FilterChip(
                            selected = trackType == type,
                            onClick = { trackType = type },
                            label = { Text(type) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyPages,
                        onValueChange = { if (it.all(Char::isDigit)) dailyPages = it },
                        label = { Text("الورد اليومي") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = startPage,
                        onValueChange = { if (it.all(Char::isDigit)) startPage = it },
                        label = { Text("صفحة البداية") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(
                    title.trim(),
                    trackType,
                    dailyPages.toIntOrNull()?.coerceIn(1, 50) ?: 4,
                    startPage.toIntOrNull()?.coerceIn(1, 604) ?: 1
                )
                onDismiss()
            }) {
                Text("إنشاء الختمة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

fun formatHourAr(hour: Int): String {
    return when {
        hour == 0 -> "12 منتصف الليل (12 AM)"
        hour < 12 -> "$hour صباحاً ($hour AM)"
        hour == 12 -> "12 ظهراً (12 PM)"
        else -> "${hour - 12} مساءً (${hour - 12} PM)"
    }
}
