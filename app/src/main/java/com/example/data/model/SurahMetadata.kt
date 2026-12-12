package com.example.data.model

data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val revelationType: String,
    val ayahCount: Int,
    val startPage: Int,
    val juz: Int,
    val hizb: Int
)

data class JuzMeta(
    val number: Int,
    val nameAr: String,
    val startPage: Int
)

data class TafsirSource(
    val id: String,
    val titleAr: String,
    val authorAr: String,
    val descriptionAr: String,
    val apiEdition: String
)

data class ReciterInfo(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val audioBaseUrl: String
)

enum class MushafStyle(val id: String, val labelAr: String, val descriptionAr: String) {
    MADINAH("MADINAH", "مصحف المدينة", "مدمج (بدون إنترنت)"),
    SIMPLIFIED("SIMPLIFIED", "مصحف المدينة (ملون)", "مكتمل (متاح حالياً)");

    companion object {
        fun fromId(id: String): MushafStyle = entries.find { it.id == id } ?: MADINAH
    }
}

enum class ScrollDirectionMode(val id: String, val labelAr: String) {
    HORIZONTAL("HORIZONTAL", "أفقي"),
    VERTICAL("VERTICAL", "عمودي"),
    AUTO("AUTO", "تلقائي");

    companion object {
        fun fromId(id: String): ScrollDirectionMode = entries.find { it.id == id } ?: VERTICAL
    }
}

enum class ReadingType(val labelAr: String) {
    RECITATION("تلاوة"),
    MEMORIZATION("حفظ"),
    REVISION("مراجعة")
}

object QuranCatalog {

    val tafsirSources = listOf(
        TafsirSource(
            id = "jalalayn",
            titleAr = "تفسير الجلالين",
            authorAr = "جلال الدين المحلي وجلال الدين السيوطي",
            descriptionAr = "تفسير موجز دقيق يركز على بيان المعاني والإعراب باختصار.",
            apiEdition = "ar.jalalayn"
        ),
        TafsirSource(
            id = "muyassar",
            titleAr = "التفسير الميسر",
            authorAr = "نخبة من العلماء - مجمع الملك فهد",
            descriptionAr = "تفسير ميسر وواضح لمعاني الآيات بأسلوب معاصر سهل الفهم.",
            apiEdition = "ar.muyassar"
        ),
        TafsirSource(
            id = "saadi",
            titleAr = "التفسير المختصر / السعدي",
            authorAr = "الشيخ عبد الرحمن بن ناصر السعدي",
            descriptionAr = "تيسير الكريم الرحمن في تفسير كلام المنان بأسلوب تربوي مؤثر.",
            apiEdition = "ar.saadi"
        ),
        TafsirSource(
            id = "kathir",
            titleAr = "تفسير ابن كثير",
            authorAr = "الحافظ عماد الدين إسماعيل بن كثير",
            descriptionAr = "خلاصة التفسير بالمأثور وربط الآيات بالأحاديث وأقوال السلف.",
            apiEdition = "ar.kathir"
        ),
        TafsirSource(
            id = "baghawi",
            titleAr = "تفسير البغوي",
            authorAr = "الإمام الحسين بن مسعود البغوي",
            descriptionAr = "معالم التنزيل في جمع الروايات الصحيحة واللطائف اللغوية.",
            apiEdition = "ar.baghawi"
        )
    )

    val reciters = listOf(
        ReciterInfo(
            id = "ar.alafasy",
            nameAr = "مشاري راشد العفاسي",
            styleAr = "مرتّل - حفص عن عاصم",
            audioBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy"
        ),
        ReciterInfo(
            id = "ar.husary",
            nameAr = "محمود خليل الحصري",
            styleAr = "مرتّل - مصحف معلم",
            audioBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.husary"
        ),
        ReciterInfo(
            id = "ar.abdulbasitmurattal",
            nameAr = "عبد الباسط عبد الصمد",
            styleAr = "مرتّل - تجويد متقن",
            audioBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal"
        ),
        ReciterInfo(
            id = "ar.mahermuaiqly",
            nameAr = "ماهر المعيقلي",
            styleAr = "مرتّل - تلاوة الحرم المكي",
            audioBaseUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly"
        )
    )

    val surahs = listOf(
        SurahMeta(1, "الفاتحة", "مكية", 7, 1, 1, 1),
        SurahMeta(2, "البقرة", "مدنية", 286, 2, 1, 1),
        SurahMeta(3, "آل عمران", "مدنية", 200, 50, 3, 5),
        SurahMeta(4, "النساء", "مدنية", 176, 77, 4, 8),
        SurahMeta(5, "المائدة", "مدنية", 120, 106, 6, 11),
        SurahMeta(6, "الأنعام", "مكية", 165, 128, 7, 13),
        SurahMeta(7, "الأعراف", "مكية", 206, 151, 8, 16),
        SurahMeta(8, "الأنفال", "مدنية", 75, 177, 9, 18),
        SurahMeta(9, "التوبة", "مدنية", 129, 187, 10, 19),
        SurahMeta(10, "يونس", "مكية", 109, 208, 11, 21),
        SurahMeta(11, "هود", "مكية", 123, 221, 11, 22),
        SurahMeta(12, "يوسف", "مكية", 111, 235, 12, 24),
        SurahMeta(13, "الرعد", "مدنية", 43, 249, 13, 25),
        SurahMeta(14, "إبراهيم", "مكية", 52, 255, 13, 26),
        SurahMeta(15, "الحجر", "مكية", 99, 262, 14, 27),
        SurahMeta(16, "النحل", "مكية", 128, 267, 14, 27),
        SurahMeta(17, "الإسراء", "مكية", 111, 282, 15, 29),
        SurahMeta(18, "الكهف", "مكية", 110, 293, 15, 30),
        SurahMeta(19, "مريم", "مكية", 98, 305, 16, 31),
        SurahMeta(20, "طه", "مكية", 135, 312, 16, 32),
        SurahMeta(21, "الأنبياء", "مكية", 112, 322, 17, 33),
        SurahMeta(22, "الحج", "مدنية", 78, 332, 17, 34),
        SurahMeta(23, "المؤمنون", "مكية", 118, 342, 18, 35),
        SurahMeta(24, "النور", "مدنية", 64, 350, 18, 35),
        SurahMeta(25, "الفرقان", "مكية", 77, 359, 18, 36),
        SurahMeta(26, "الشعراء", "مكية", 227, 367, 19, 37),
        SurahMeta(27, "النمل", "مكية", 93, 377, 19, 38),
        SurahMeta(28, "القصص", "مكية", 88, 385, 20, 39),
        SurahMeta(29, "العنكبوت", "مكية", 69, 396, 20, 40),
        SurahMeta(30, "الروم", "مكية", 60, 404, 21, 41),
        SurahMeta(31, "لقمان", "مكية", 34, 411, 21, 42),
        SurahMeta(32, "السجدة", "مكية", 30, 415, 21, 42),
        SurahMeta(33, "الأحزاب", "مدنية", 73, 418, 21, 42),
        SurahMeta(34, "سبأ", "مكية", 54, 428, 22, 43),
        SurahMeta(35, "فاطر", "مكية", 45, 434, 22, 44),
        SurahMeta(36, "يس", "مكية", 83, 440, 22, 44),
        SurahMeta(37, "الصافات", "مكية", 182, 446, 23, 45),
        SurahMeta(38, "ص", "مكية", 88, 453, 23, 46),
        SurahMeta(39, "الزمر", "مكية", 75, 458, 23, 46),
        SurahMeta(40, "غافر", "مكية", 85, 467, 24, 47),
        SurahMeta(41, "فصلت", "مكية", 54, 477, 24, 48),
        SurahMeta(42, "الشورى", "مكية", 53, 483, 25, 49),
        SurahMeta(43, "الزخرف", "مكية", 89, 489, 25, 49),
        SurahMeta(44, "الدخان", "مكية", 59, 496, 25, 50),
        SurahMeta(45, "الجاثية", "مكية", 37, 499, 25, 50),
        SurahMeta(46, "الأحقاف", "مكية", 35, 502, 26, 51),
        SurahMeta(47, "محمد", "مدنية", 38, 507, 26, 51),
        SurahMeta(48, "الفتح", "مدنية", 29, 511, 26, 52),
        SurahMeta(49, "الحجرات", "مدنية", 18, 515, 26, 52),
        SurahMeta(50, "ق", "مكية", 45, 518, 26, 52),
        SurahMeta(51, "الذاريات", "مكية", 60, 520, 26, 52),
        SurahMeta(52, "الطور", "مكية", 49, 523, 27, 53),
        SurahMeta(53, "النجم", "مكية", 62, 526, 27, 53),
        SurahMeta(54, "القمر", "مكية", 55, 528, 27, 53),
        SurahMeta(55, "الرحمن", "مدنية", 78, 531, 27, 54),
        SurahMeta(56, "الواقعة", "مكية", 96, 534, 27, 54),
        SurahMeta(57, "الحديد", "مدنية", 29, 537, 27, 54),
        SurahMeta(58, "المجادلة", "مدنية", 22, 542, 28, 55),
        SurahMeta(59, "الحشر", "مدنية", 24, 545, 28, 55),
        SurahMeta(60, "الممتحنة", "مدنية", 13, 549, 28, 55),
        SurahMeta(61, "الصف", "مدنية", 14, 551, 28, 56),
        SurahMeta(62, "الجمعة", "مدنية", 11, 553, 28, 56),
        SurahMeta(63, "المنافقون", "مدنية", 11, 554, 28, 56),
        SurahMeta(64, "التغابن", "مدنية", 18, 556, 28, 56),
        SurahMeta(65, "الطلاق", "مدنية", 12, 558, 28, 56),
        SurahMeta(66, "التحريم", "مدنية", 12, 560, 28, 56),
        SurahMeta(67, "الملك", "مكية", 30, 562, 29, 57),
        SurahMeta(68, "القلم", "مكية", 52, 564, 29, 57),
        SurahMeta(69, "الحاقة", "مكية", 52, 566, 29, 57),
        SurahMeta(70, "المعارج", "مكية", 44, 568, 29, 57),
        SurahMeta(71, "نوح", "مكية", 28, 570, 29, 58),
        SurahMeta(72, "الجن", "مكية", 28, 572, 29, 58),
        SurahMeta(73, "المزمل", "مكية", 20, 574, 29, 58),
        SurahMeta(74, "المدثر", "مكية", 56, 575, 29, 58),
        SurahMeta(75, "القيامة", "مكية", 40, 577, 29, 58),
        SurahMeta(76, "الإنسان", "مدنية", 31, 578, 29, 58),
        SurahMeta(77, "المرسلات", "مكية", 50, 580, 29, 58),
        SurahMeta(78, "النبأ", "مكية", 40, 582, 30, 59),
        SurahMeta(79, "النازعات", "مكية", 46, 583, 30, 59),
        SurahMeta(80, "عبس", "مكية", 42, 585, 30, 59),
        SurahMeta(81, "التكوير", "مكية", 29, 586, 30, 59),
        SurahMeta(82, "الانفطار", "مكية", 19, 587, 30, 59),
        SurahMeta(83, "المطففين", "مكية", 36, 587, 30, 59),
        SurahMeta(84, "الانشقاق", "مكية", 25, 589, 30, 59),
        SurahMeta(85, "البروج", "مكية", 22, 590, 30, 59),
        SurahMeta(86, "الطارق", "مكية", 17, 591, 30, 60),
        SurahMeta(87, "الأعلى", "مكية", 19, 591, 30, 60),
        SurahMeta(88, "الغاشية", "مكية", 26, 592, 30, 60),
        SurahMeta(89, "الفجر", "مكية", 30, 593, 30, 60),
        SurahMeta(90, "البلد", "مكية", 20, 594, 30, 60),
        SurahMeta(91, "الشمس", "مكية", 15, 595, 30, 60),
        SurahMeta(92, "الليل", "مكية", 21, 595, 30, 60),
        SurahMeta(93, "الضحى", "مكية", 11, 596, 30, 60),
        SurahMeta(94, "الشرح", "مكية", 8, 596, 30, 60),
        SurahMeta(95, "التين", "مكية", 8, 597, 30, 60),
        SurahMeta(96, "العلق", "مكية", 19, 597, 30, 60),
        SurahMeta(97, "القدر", "مكية", 5, 598, 30, 60),
        SurahMeta(98, "البينة", "مدنية", 8, 598, 30, 60),
        SurahMeta(99, "الزلزلة", "مدنية", 8, 599, 30, 60),
        SurahMeta(100, "العاديات", "مكية", 11, 599, 30, 60),
        SurahMeta(101, "القارعة", "مكية", 11, 600, 30, 60),
        SurahMeta(102, "التكاثر", "مكية", 8, 600, 30, 60),
        SurahMeta(103, "العصر", "مكية", 3, 601, 30, 60),
        SurahMeta(104, "الهمزة", "مكية", 9, 601, 30, 60),
        SurahMeta(105, "الفيل", "مكية", 5, 601, 30, 60),
        SurahMeta(106, "قريش", "مكية", 4, 602, 30, 60),
        SurahMeta(107, "الماعون", "مكية", 7, 602, 30, 60),
        SurahMeta(108, "الكوثر", "مكية", 3, 602, 30, 60),
        SurahMeta(109, "الكافرون", "مكية", 6, 603, 30, 60),
        SurahMeta(110, "النصر", "مدنية", 3, 603, 30, 60),
        SurahMeta(111, "المسد", "مكية", 5, 603, 30, 60),
        SurahMeta(112, "الإخلاص", "مكية", 4, 604, 30, 60),
        SurahMeta(113, "الفلق", "مكية", 5, 604, 30, 60),
        SurahMeta(114, "الناس", "مكية", 6, 604, 30, 60)
    )

    val ajza = listOf(
        JuzMeta(1, "الجزء الأول (الم)", 1),
        JuzMeta(2, "الجزء الثاني (سيقول)", 22),
        JuzMeta(3, "الجزء الثالث (تلك الرسل)", 42),
        JuzMeta(4, "الجزء الرابع (لن تنالوا)", 62),
        JuzMeta(5, "الجزء الخامس (والمحصنات)", 82),
        JuzMeta(6, "الجزء السادس (لا يحب الله)", 102),
        JuzMeta(7, "الجزء السابع (وإذا سمعوا)", 121),
        JuzMeta(8, "الجزء الثامن (ولو أننا)", 142),
        JuzMeta(9, "الجزء التاسع (قال الملأ)", 162),
        JuzMeta(10, "الجزء العاشر (واعلموا)", 182),
        JuzMeta(11, "الجزء الحادي عشر (يعتذرون)", 201),
        JuzMeta(12, "الجزء الثاني عشر (وما من دابة)", 222),
        JuzMeta(13, "الجزء الثالث عشر (وما أبرئ)", 242),
        JuzMeta(14, "الجزء الرابع عشر (ربما)", 262),
        JuzMeta(15, "الجزء الخامس عشر (سبحان الذي)", 282),
        JuzMeta(16, "الجزء السادس عشر (قال ألم)", 302),
        JuzMeta(17, "الجزء السابع عشر (اقترب للناس)", 322),
        JuzMeta(18, "الجزء الثامن عشر (قد أفلح)", 342),
        JuzMeta(19, "الجزء التاسع عشر (وقال الذين)", 362),
        JuzMeta(20, "الجزء العشرون (أمن خلق)", 382),
        JuzMeta(21, "الجزء الحادي والعشرون (اتل ما أوحي)", 402),
        JuzMeta(22, "الجزء الثاني والعشرون (ومن يقنت)", 422),
        JuzMeta(23, "الجزء الثالث والعشرون (وما لي)", 442),
        JuzMeta(24, "الجزء الرابع والعشرون (فمن أظلم)", 462),
        JuzMeta(25, "الجزء الخامس والعشرون (إليه يرد)", 482),
        JuzMeta(26, "الجزء السادس والعشرون (حم)", 502),
        JuzMeta(27, "الجزء السابع والعشرون (قال فما خطبكم)", 522),
        JuzMeta(28, "الجزء الثامن والعشرون (قد سمع الله)", 542),
        JuzMeta(29, "الجزء التاسع والعشرون (تبارك الذي)", 562),
        JuzMeta(30, "الجزء الثلاثون (عم يتساءلون)", 582)
    )

    fun surahByNumber(number: Int): SurahMeta =
        surahs.find { it.number == number } ?: surahs.first()

    fun surahForPage(page: Int): SurahMeta {
        val clamped = page.coerceIn(1, 604)
        return surahs.lastOrNull { it.startPage <= clamped } ?: surahs.first()
    }

    fun juzForPage(page: Int): JuzMeta {
        val clamped = page.coerceIn(1, 604)
        return ajza.lastOrNull { it.startPage <= clamped } ?: ajza.first()
    }

    fun hizbForPage(page: Int): Int {
        val clamped = page.coerceIn(1, 604)
        return (((clamped - 1) * 60) / 604 + 1).coerceIn(1, 60)
    }

    fun toArabicDigits(number: Int): String {
        val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicChars[ch - '0'] else ch
        }.joinToString("")
    }

    fun normalizeArabic(input: String): String {
        val tashkeelRegex = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]")
        return input
            .replace(tashkeelRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace("ـ", "")
            .trim()
    }
}
