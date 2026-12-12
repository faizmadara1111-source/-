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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DownloadRecordEntity
import com.example.data.model.QuranCatalog
import com.example.ui.components.GoldenTopHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun DownloadsScreen(
    downloads: List<DownloadRecordEntity>,
    selectedTafsirId: String,
    selectedReciterId: String,
    isDark: Boolean = false,
    onDownloadSurahText: (Int) -> Unit,
    onDownloadTafsir: (Int, String) -> Unit,
    onDownloadAudio: (Int, String) -> Unit,
    onDownloadStarterPack: () -> Unit,
    onDeleteDownload: (DownloadRecordEntity) -> Unit,
    onOpenSurahInMushaf: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchFilter by remember { mutableStateOf("") }

    val downloadedItems = remember(downloads) { downloads.filter { it.status == "DOWNLOADED" } }
    val totalSizeKb = remember(downloadedItems) {
        (downloadedItems.sumOf { it.sizeBytes } / 1024L).coerceAtLeast(0L)
    }

    val filteredSurahs = remember(searchFilter) {
        if (searchFilter.isBlank()) QuranCatalog.surahs
        else {
            val norm = QuranCatalog.normalizeArabic(searchFilter)
            QuranCatalog.surahs.filter {
                QuranCatalog.normalizeArabic(it.nameAr).contains(norm) ||
                    it.number.toString() == searchFilter.trim()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Screenshot 5 Right Phone: Golden Top Header
        GoldenTopHeader(
            title = "إدارة التنزيلات",
            isDark = isDark
        )

        // Screenshot 5 Right Phone: الصوتيات | التفاسير | السور
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("الصوتيات") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("التفاسير") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("السور") })
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Quick offline summary + starter pack button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TealContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${downloadedItems.size} ملف محفوظ (${formatKb(totalSizeKb)})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary
                        )
                        Text(
                            text = "حفظ السور والتفاسير للعمل بدون إنترنت",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onDownloadStarterPack,
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("download_pack_button")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("المختارات", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchFilter,
                onValueChange = { searchFilter = it },
                placeholder = { Text("ابحث عن السورة...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val reciter = QuranCatalog.reciters.find { it.id == selectedReciterId }
                            ?: QuranCatalog.reciters.first()
                        items(filteredSurahs, key = { "audio_${it.number}" }) { surah ->
                            val record = downloads.find { it.id == "AUDIO_${selectedReciterId}_${surah.number}" }
                            MedallionDownloadRow(
                                number = surah.number,
                                surahName = surah.nameAr,
                                subtitle = reciter.nameAr,
                                status = record?.status ?: "NONE",
                                sizeLabel = record?.let { if (it.sizeBytes > 0) formatKb(it.sizeBytes / 1024L) else "" } ?: "",
                                onDownload = { onDownloadAudio(surah.number, selectedReciterId) },
                                onDelete = { record?.let(onDeleteDownload) },
                                onClick = { onOpenSurahInMushaf(surah.startPage) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }

                    1 -> {
                        val tafsirSource = QuranCatalog.tafsirSources.find { it.id == selectedTafsirId }
                            ?: QuranCatalog.tafsirSources.first()
                        items(filteredSurahs, key = { "tafsir_${it.number}" }) { surah ->
                            val record = downloads.find { it.id == "TAFSIR_${selectedTafsirId}_${surah.number}" }
                            MedallionDownloadRow(
                                number = surah.number,
                                surahName = surah.nameAr,
                                subtitle = tafsirSource.titleAr,
                                status = record?.status ?: "NONE",
                                sizeLabel = record?.let { if (it.sizeBytes > 0) formatKb(it.sizeBytes / 1024L) else "" } ?: "",
                                onDownload = { onDownloadTafsir(surah.number, selectedTafsirId) },
                                onDelete = { record?.let(onDeleteDownload) },
                                onClick = { onOpenSurahInMushaf(surah.startPage) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }

                    2 -> {
                        items(filteredSurahs, key = { "text_${it.number}" }) { surah ->
                            val record = downloads.find { it.id == "TEXT_${surah.number}" }
                            MedallionDownloadRow(
                                number = surah.number,
                                surahName = surah.nameAr,
                                subtitle = "${surah.revelationType} • ${surah.ayahCount} آية",
                                status = record?.status ?: "NONE",
                                sizeLabel = record?.let { if (it.sizeBytes > 0) formatKb(it.sizeBytes / 1024L) else "" } ?: "",
                                onDownload = { onDownloadSurahText(surah.number) },
                                onDelete = { record?.let(onDeleteDownload) },
                                onClick = { onOpenSurahInMushaf(surah.startPage) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedallionDownloadRow(
    number: Int,
    surahName: String,
    subtitle: String,
    status: String,
    sizeLabel: String,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Ornate Medallion Number Badge matching Screenshot 5 Right Phone
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TealContainer.copy(alpha = 0.65f))
                    .border(1.5.dp, TealPrimary.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = surahName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val statusLabel = when (status) {
                    "DOWNLOADED" -> "محمّل ${if (sizeLabel.isNotBlank()) "• $sizeLabel" else ""}"
                    "DOWNLOADING" -> "جاري التنزيل..."
                    "ERROR" -> "فشل التنزيل"
                    else -> subtitle
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (status == "DOWNLOADED") TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            when (status) {
                "DOWNLOADING" -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = TealPrimary
                    )
                }
                "DOWNLOADED" -> {
                    IconButton(onClick = {}, enabled = false) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = "محمّل",
                            tint = TealPrimary
                        )
                    }
                }
                else -> {
                    IconButton(onClick = onDownload) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "تنزيل",
                            tint = TealPrimary
                        )
                    }
                }
            }
            IconButton(
                onClick = onDelete,
                enabled = status == "DOWNLOADED" || status == "ERROR"
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف",
                    tint = if (status == "DOWNLOADED" || status == "ERROR")
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                )
            }
        }
    }
}

private fun formatKb(kb: Long): String {
    return if (kb >= 1024L) {
        val mb = kb / 1024.0
        String.format("%.1f م.ب", mb)
    } else {
        "$kb ك.ب"
    }
}
