package com.example.data.remote

import android.content.Context
import com.example.data.model.AyahEntity
import com.example.data.model.QuranCatalog
import com.example.data.model.TafsirEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class QuranApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun fetchSurahAyahs(surahNumber: Int): Result<List<AyahEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,quran-simple-clean"
            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty response")
            }
            val root = JSONObject(body)
            val dataArray = root.getJSONArray("data")
            val uthmaniAyahs = dataArray.getJSONObject(0).getJSONArray("ayahs")
            val simpleAyahs = if (dataArray.length() > 1) {
                dataArray.getJSONObject(1).getJSONArray("ayahs")
            } else null

            val list = ArrayList<AyahEntity>(uthmaniAyahs.length())
            for (i in 0 until uthmaniAyahs.length()) {
                val u = uthmaniAyahs.getJSONObject(i)
                val s = simpleAyahs?.optJSONObject(i)
                val simpleText = s?.optString("text") ?: u.getString("text")
                val hizbQuarter = u.optInt("hizbQuarter", 1)
                val hizb = ((hizbQuarter - 1) / 4 + 1).coerceIn(1, 60)
                list.add(
                    AyahEntity(
                        globalNumber = u.getInt("number"),
                        surahNumber = surahNumber,
                        ayahNumber = u.getInt("numberInSurah"),
                        page = u.optInt("page", QuranCatalog.surahByNumber(surahNumber).startPage),
                        juz = u.optInt("juz", QuranCatalog.surahByNumber(surahNumber).juz),
                        hizb = hizb,
                        textUthmani = u.getString("text"),
                        textSimple = simpleText,
                        normalizedText = QuranCatalog.normalizeArabic(simpleText)
                    )
                )
            }
            list
        }
    }

    suspend fun fetchPageAyahs(page: Int): Result<List<AyahEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.alquran.cloud/v1/page/$page/quran-uthmani"
            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty response")
            }
            val root = JSONObject(body)
            val ayahsJson = root.getJSONObject("data").getJSONArray("ayahs")
            val list = ArrayList<AyahEntity>(ayahsJson.length())
            for (i in 0 until ayahsJson.length()) {
                val a = ayahsJson.getJSONObject(i)
                val surahObj = a.getJSONObject("surah")
                val surahNum = surahObj.getInt("number")
                val text = a.getString("text")
                val hizbQuarter = a.optInt("hizbQuarter", 1)
                val hizb = ((hizbQuarter - 1) / 4 + 1).coerceIn(1, 60)
                list.add(
                    AyahEntity(
                        globalNumber = a.getInt("number"),
                        surahNumber = surahNum,
                        ayahNumber = a.getInt("numberInSurah"),
                        page = a.optInt("page", page),
                        juz = a.optInt("juz", 1),
                        hizb = hizb,
                        textUthmani = text,
                        textSimple = text,
                        normalizedText = QuranCatalog.normalizeArabic(text)
                    )
                )
            }
            list
        }
    }

    suspend fun fetchTafsir(surahNumber: Int, tafsirId: String): Result<List<TafsirEntryEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            when (tafsirId) {
                "muyassar", "jalalayn" -> {
                    val edition = if (tafsirId == "jalalayn") "ar.jalalayn" else "ar.muyassar"
                    fetchFromAlQuranCloudTafsir(surahNumber, tafsirId, edition)
                }
                "saadi" -> {
                    fetchFromQuranComTafsir(surahNumber, tafsirId, quranComId = 91)
                        .ifEmpty { fetchFromAlQuranCloudTafsir(surahNumber, tafsirId, "ar.muyassar") }
                }
                "kathir" -> {
                    fetchFromQuranComTafsir(surahNumber, tafsirId, quranComId = 14)
                        .ifEmpty { fetchFromAlQuranCloudTafsir(surahNumber, tafsirId, "ar.muyassar") }
                }
                "baghawi" -> {
                    fetchFromQuranComTafsir(surahNumber, tafsirId, quranComId = 94)
                        .ifEmpty { fetchFromAlQuranCloudTafsir(surahNumber, tafsirId, "ar.jalalayn") }
                }
                else -> fetchFromAlQuranCloudTafsir(surahNumber, tafsirId, "ar.muyassar")
            }
        }
    }

    private fun fetchFromAlQuranCloudTafsir(
        surahNumber: Int,
        tafsirId: String,
        edition: String
    ): List<TafsirEntryEntity> {
        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/$edition"
        val request = Request.Builder().url(url).build()
        val body = client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            resp.body?.string() ?: error("Empty")
        }
        val ayahs = JSONObject(body).getJSONObject("data").getJSONArray("ayahs")
        val list = ArrayList<TafsirEntryEntity>(ayahs.length())
        for (i in 0 until ayahs.length()) {
            val a = ayahs.getJSONObject(i)
            list.add(
                TafsirEntryEntity(
                    surahNumber = surahNumber,
                    ayahNumber = a.getInt("numberInSurah"),
                    tafsirId = tafsirId,
                    text = stripHtmlTags(a.getString("text"))
                )
            )
        }
        return list
    }

    private fun fetchFromQuranComTafsir(
        surahNumber: Int,
        tafsirId: String,
        quranComId: Int
    ): List<TafsirEntryEntity> {
        val url = "https://api.quran.com/api/v4/tafsirs/$quranComId/by_chapter/$surahNumber?per_page=300"
        val request = Request.Builder().url(url).build()
        val body = client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            resp.body?.string() ?: return emptyList()
        }
        val tafsirs = JSONObject(body).optJSONArray("tafsirs") ?: return emptyList()
        val list = ArrayList<TafsirEntryEntity>(tafsirs.length())
        for (i in 0 until tafsirs.length()) {
            val item = tafsirs.getJSONObject(i)
            val verseKey = item.optString("verse_key", "")
            val ayahNum = verseKey.substringAfter(':', "0").toIntOrNull() ?: (i + 1)
            val rawText = item.optString("text", "")
            if (rawText.isNotBlank()) {
                list.add(
                    TafsirEntryEntity(
                        surahNumber = surahNumber,
                        ayahNumber = ayahNum,
                        tafsirId = tafsirId,
                        text = stripHtmlTags(rawText)
                    )
                )
            }
        }
        return list
    }

    suspend fun searchOnline(query: String): Result<List<AyahEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://api.alquran.cloud/v1/search/$encoded/all/quran-simple-clean"
            val request = Request.Builder().url(url).build()
            val body = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty")
            }
            val matches = JSONObject(body).getJSONObject("data").optJSONArray("matches")
                ?: return@runCatching emptyList()
            val results = ArrayList<AyahEntity>(matches.length().coerceAtMost(80))
            for (i in 0 until matches.length().coerceAtMost(80)) {
                val m = matches.getJSONObject(i)
                val surahObj = m.getJSONObject("surah")
                val surahNum = surahObj.getInt("number")
                val meta = QuranCatalog.surahByNumber(surahNum)
                val text = m.getString("text")
                results.add(
                    AyahEntity(
                        globalNumber = m.getInt("number"),
                        surahNumber = surahNum,
                        ayahNumber = m.getInt("numberInSurah"),
                        page = meta.startPage,
                        juz = meta.juz,
                        hizb = meta.hizb,
                        textUthmani = text,
                        textSimple = text,
                        normalizedText = QuranCatalog.normalizeArabic(text)
                    )
                )
            }
            results
        }
    }

    suspend fun downloadAudioFile(
        reciterId: String,
        surahNumber: Int,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val reciter = QuranCatalog.reciters.find { it.id == reciterId } ?: QuranCatalog.reciters.first()
            val url = "${reciter.audioBaseUrl}/$surahNumber.mp3"
            val audioDir = File(context.filesDir, "quran_audio").apply { mkdirs() }
            val destFile = File(audioDir, "${reciter.id}_$surahNumber.mp3")
            val tempFile = File(audioDir, "${reciter.id}_$surahNumber.tmp")

            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body ?: error("Empty body")
                val totalBytes = body.contentLength()
                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(8192)
                        var bytesRead: Long = 0
                        var lastProgress = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesRead += read
                            if (totalBytes > 0) {
                                val pct = ((bytesRead * 100) / totalBytes).toInt().coerceIn(0, 99)
                                if (pct != lastProgress) {
                                    lastProgress = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }
            }
            if (destFile.exists()) destFile.delete()
            tempFile.renameTo(destFile)
            onProgress(100)
            destFile
        }
    }

    fun getLocalAudioFile(reciterId: String, surahNumber: Int): File {
        val audioDir = File(context.filesDir, "quran_audio")
        return File(audioDir, "${reciterId}_$surahNumber.mp3")
    }

    private fun stripHtmlTags(raw: String): String {
        return raw
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
