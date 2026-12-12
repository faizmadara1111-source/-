package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("صدقة جارية على أبي", appName)
  }

  @Test
  fun `quran catalog and normalization work`() {
    assertEquals(114, com.example.data.model.QuranCatalog.surahs.size)
    assertEquals(30, com.example.data.model.QuranCatalog.ajza.size)
    val norm = com.example.data.model.QuranCatalog.normalizeArabic("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
    assertEquals("بسم الله الرحمن الرحيم", norm)
  }
}
