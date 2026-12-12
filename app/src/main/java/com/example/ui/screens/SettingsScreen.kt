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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.data.model.KhatmahEntity
import com.example.data.model.MushafStyle
import com.example.data.model.ScrollDirectionMode
import com.example.ui.components.GoldenTopHeader
import com.example.ui.components.HeroDedicationBannerCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MushafBgTheme
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    khatmat: List<KhatmahEntity>,
    onSelectBgTheme: (MushafBgTheme) -> Unit,
    onSelectStyle: (MushafStyle) -> Unit,
    onSelectScrollDirection: (ScrollDirectionMode) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onStartOfDayChange: (Int) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onActivateKhatmah: (Long) -> Unit,
    onCreateKhatmahTrack: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenKhatmat: () -> Unit,
    onResetCache: () -> Unit,
    onAmeenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showStartOfDayDialog by remember { mutableStateOf(false) }
    var showAndroidGuideDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val isDark = preferences.bgTheme.isDark

    Column(modifier = modifier.fillMaxSize()) {
        // Screenshot 2 Left Phone: Golden Top Header "الإعدادات"
        GoldenTopHeader(
            title = "الإعدادات",
            isDark = isDark
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp)
        ) {
            item {
                HeroDedicationBannerCard(
                    ameenCount = preferences.ameenCount,
                    onAmeenClick = onAmeenClick
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "المظهر والقراءة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Screenshot 2: نوع المصحف (2 side-by-side cards)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "نوع المصحف",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MushafStyle.entries.forEach { style ->
                                val selected = preferences.mushafStyle == style
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) TealContainer.copy(alpha = 0.7f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSelectStyle(style) }
                                        .testTag("mushaf_style_${style.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = if (style == MushafStyle.MADINAH) Icons.Rounded.MenuBook else Icons.Rounded.AutoStories,
                                            contentDescription = null,
                                            tint = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = style.labelAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = style.descriptionAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Screenshot 2: الختمة (3 track cards: تلاوة | حفظ | مراجعة)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الختمة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "إدارة الختمات",
                                style = MaterialTheme.typography.labelMedium,
                                color = TealPrimary,
                                modifier = Modifier.clickable { onOpenKhatmat() }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("تلاوة", "حفظ", "مراجعة").forEach { track ->
                                val matching = khatmat.firstOrNull { it.trackType == track && !it.isCompleted }
                                val isActive = matching?.isActive == true
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isActive) TealContainer.copy(alpha = 0.7f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (isActive) 1.5.dp else 1.dp,
                                        color = if (isActive) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (matching != null) onActivateKhatmah(matching.id)
                                            else onCreateKhatmahTrack(track)
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = if (isActive) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = track,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) TealPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${matching?.currentPage ?: 1} ص",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Screenshot 2: لون الخلفية (5 circular color swatches)
                        Text(
                            text = "لون الخلفية",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MushafBgTheme.entries.forEach { theme ->
                                val isSelected = theme == preferences.bgTheme
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clickable { onSelectBgTheme(theme) }
                                        .testTag("settings_theme_${theme.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(theme.pageSurfaceColor)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) TealPrimary else theme.borderColor,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = theme.labelAr,
                                                tint = TealPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = theme.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Screenshot 2: اتجاه الشاشة (3 icon cards: تلقائي | عمودي | أفقي)
                        Text(
                            text = "اتجاه الشاشة والتقليب",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DirectionOptionCard(
                                label = "تلقائي",
                                icon = Icons.Rounded.ScreenRotation,
                                selected = preferences.scrollDirection == ScrollDirectionMode.AUTO,
                                onClick = { onSelectScrollDirection(ScrollDirectionMode.AUTO) },
                                modifier = Modifier.weight(1f)
                            )
                            DirectionOptionCard(
                                label = "عمودي",
                                icon = Icons.Rounded.StayCurrentPortrait,
                                selected = preferences.scrollDirection == ScrollDirectionMode.VERTICAL,
                                onClick = { onSelectScrollDirection(ScrollDirectionMode.VERTICAL) },
                                modifier = Modifier.weight(1f)
                            )
                            DirectionOptionCard(
                                label = "أفقي",
                                icon = Icons.Rounded.StayCurrentLandscape,
                                selected = preferences.scrollDirection == ScrollDirectionMode.HORIZONTAL,
                                onClick = { onSelectScrollDirection(ScrollDirectionMode.HORIZONTAL) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("حجم خط المصحف", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${preferences.fontSizeSp.roundToInt()} sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = TealPrimary
                            )
                        }
                        Slider(
                            value = preferences.fontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 18f..36f
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = preferences.bgTheme.pageSurfaceColor,
                            border = BorderStroke(1.dp, preferences.bgTheme.borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾",
                                fontFamily = AmiriFontFamily,
                                fontSize = preferences.fontSizeSp.sp,
                                color = preferences.bgTheme.textColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "التفضيلات وإدارة البيانات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = TealPrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("اللغة العربية (RTL)", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "الواجهة العربية الكاملة مفعّلة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(checked = true, onCheckedChange = {})
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إبقاء الشاشة مضاءة أثناء القراءة", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "يمنع انطفاء الشاشة أثناء تلاوة الصفحات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = preferences.keepScreenOn,
                                onCheckedChange = onKeepScreenOnChange
                            )
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showStartOfDayDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TealPrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("بداية اليوم في السجل", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = formatHourAr(preferences.startOfDayHour),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text("تغيير", color = TealPrimary, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenDownloads,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إدارة التنزيلات")
                            }
                            OutlinedButton(
                                onClick = { showResetConfirm = true }
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("مسح الكاش")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = TealContainer.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAndroidGuideDialog = true }
                        .testTag("android_export_guide_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = "تجهيز الأندرويد",
                            tint = TealPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تجهيز الأندرويد واستخراج APK / AAB",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            Text(
                                text = "اضغط لعرض خطوات استخراج حزمة APK أو AAB والتشغيل بدون إنترنت.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStartOfDayDialog) {
        StartOfDayPickerDialog(
            currentHour = preferences.startOfDayHour,
            onConfirm = onStartOfDayChange,
            onDismiss = { showStartOfDayDialog = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("إعادة ضبط البيانات المحملة") },
            text = { Text("سيتم الاحتفاظ بسجل القراءة والختمات، وإرجاع نصوص المصحف إلى الحزمة الأساسية المدمجة.") },
            confirmButton = {
                Button(onClick = {
                    onResetCache()
                    showResetConfirm = false
                }) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    if (showAndroidGuideDialog) {
        AlertDialog(
            onDismissRequest = { showAndroidGuideDialog = false },
            title = { Text("دليل استخراج APK / AAB للأندرويد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "١. التطبيق مبني أصلاً للأندرويد بالاسم «صدقة جارية على أبي» مع قاعدة بيانات Room للعمل بدون إنترنت.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "٢. لاستخراج ملف APK أو حزمة AAB: اختر تصدير APK / AAB من قائمة الإعدادات في المنصة، أو افتح المشروع في Android Studio واختر Build > Generate Signed App Bundle / APK.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "٣. وفي حال تغليف نسخة ويب (PWA)، يمكنك استخدام PWABuilder مع ملف manifest.json لتوليد حزمة AAB جاهزة لمتجر Google Play.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAndroidGuideDialog = false }) {
                    Text("فهمت")
                }
            }
        )
    }
}

@Composable
private fun DirectionOptionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TealContainer.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
