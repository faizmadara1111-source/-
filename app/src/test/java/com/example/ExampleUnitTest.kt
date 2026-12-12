package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun quranCatalog_hasAllSurahsAndAjza() {
    assertEquals(114, com.example.data.model.QuranCatalog.surahs.size)
    assertEquals(30, com.example.data.model.QuranCatalog.ajza.size)
    assertEquals("الفاتحة", com.example.data.model.QuranCatalog.surahForPage(1).nameAr)
    assertEquals("الملك", com.example.data.model.QuranCatalog.surahForPage(562).nameAr)
    assertEquals("بسم الله الرحمن الرحيم", com.example.data.model.QuranCatalog.normalizeArabic("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))
  }
}
