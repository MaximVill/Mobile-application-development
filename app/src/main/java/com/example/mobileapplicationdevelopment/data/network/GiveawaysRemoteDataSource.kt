package com.example.mobileapplicationdevelopment.data.network

import com.example.mobileapplicationdevelopment.data.model.GiveawayItemDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup

/**
 * Fetches and parses active free game giveaways from FreeSteam.
 */
class GiveawaysRemoteDataSource(
    private val okHttpClient: OkHttpClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Loads active giveaways from FreeSteam on [ioDispatcher].
     */
    suspend fun getGiveaways(): List<GiveawayItemDto> = withContext(ioDispatcher) {
        val request = Request.Builder()
            .url(BASE_URL)
            .header("User-Agent", USER_AGENT)
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("FreeSteam request failed with HTTP ${response.code}")
            }
            val html = response.body?.string().orEmpty()
            parseGiveawaysHtml(html)
        }
    }

    /**
     * Extracts unique giveaway entries from FreeSteam HTML.
     */
    fun parseGiveawaysHtml(html: String): List<GiveawayItemDto> {
        if (html.isBlank()) return emptyList()

        val document = Jsoup.parse(html)
        val links = document.select("a[href]")
        val giveaways = mutableListOf<GiveawayItemDto>()
        val seenLinks = mutableSetOf<String>()

        for (element in links) {
            val href = element.attr("href")
            if (!href.contains(GIVEAWAY_PATH_MARKER)) continue

            val baseHref = href.substringBefore('#')
            val title = element.text().trim()
            val isValidTitle = title.length > MIN_TITLE_LENGTH &&
                title.any { !it.isDigit() } &&
                title.lowercase() !in IGNORED_TITLES

            if (!isValidTitle) continue

            val fullLink = if (baseHref.startsWith("http")) {
                baseHref
            } else {
                "$BASE_URL${baseHref.removePrefix("/")}"
            }

            if (seenLinks.add(fullLink)) {
                giveaways.add(GiveawayItemDto(title = title, link = fullLink))
            }

            if (giveaways.size >= MAX_ITEMS) break
        }
        return giveaways
    }

    companion object {
        const val BASE_URL = "https://freesteam.ru/"
        private const val GIVEAWAY_PATH_MARKER = "/razdacha-"
        private const val MIN_TITLE_LENGTH = 10
        private const val MAX_ITEMS = 15
        private val IGNORED_TITLES = setOf("читать далее", "комментарии", "подробнее")
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
}
