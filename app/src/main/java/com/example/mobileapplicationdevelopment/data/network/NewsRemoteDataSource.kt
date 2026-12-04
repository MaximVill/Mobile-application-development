package com.example.mobileapplicationdevelopment.data.network

import android.util.Xml
import com.example.mobileapplicationdevelopment.data.model.NewsItemDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

/**
 * Fetches and parses gaming news RSS feeds (StopGame primary, PlayGround fallback).
 */
class NewsRemoteDataSource(
    private val okHttpClient: OkHttpClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Loads latest news from StopGame RSS, falling back to PlayGround RSS if unavailable.
     */
    suspend fun getLatestNews(): List<NewsItemDto> = withContext(ioDispatcher) {
        val primaryNews = runCatching { fetchRss(PRIMARY_URL, SOURCE_STOPGAME) }.getOrNull()
        if (!primaryNews.isNullOrEmpty()) {
            return@withContext primaryNews
        }
        fetchRss(FALLBACK_URL, SOURCE_PLAYGROUND)
    }

    private fun fetchRss(url: String, sourceName: String): List<NewsItemDto> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/xml, text/xml, */*")
            .header("Accept-Language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
            .header("Referer", "https://stopgame.ru/")
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("RSS request failed with HTTP ${response.code}")
            }
            val xmlContent = response.body?.string().orEmpty()
            return parseRss(xmlContent, sourceName)
        }
    }

    /**
     * Parses RSS XML string into a list of [NewsItemDto].
     */
    fun parseRss(xmlContent: String, sourceName: String): List<NewsItemDto> {
        if (xmlContent.isBlank()) return emptyList()

        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(StringReader(xmlContent))
        }

        val items = mutableListOf<NewsItemDto>()
        var insideItem = false
        var currentTitle = ""
        var currentLink = ""
        var currentPubDate = ""
        var currentTag = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < MAX_ITEMS) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name.orEmpty()
                    if (currentTag.equals("item", ignoreCase = true)) {
                        insideItem = true
                        currentTitle = ""
                        currentLink = ""
                        currentPubDate = ""
                    }
                }

                XmlPullParser.TEXT -> {
                    if (insideItem) {
                        val text = parser.text.orEmpty()
                        when (currentTag.lowercase()) {
                            "title" -> currentTitle += text
                            "link" -> currentLink += text
                            "pubdate" -> currentPubDate += text
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val tagName = parser.name.orEmpty()
                    if (tagName.equals("item", ignoreCase = true) && insideItem) {
                        val cleanTitle = currentTitle.trim().replace(WHITESPACE_REGEX, " ")
                        val cleanLink = currentLink.trim()
                        if (cleanTitle.isNotEmpty() && cleanLink.isNotEmpty()) {
                            items.add(
                                NewsItemDto(
                                    title = cleanTitle,
                                    link = cleanLink,
                                    pubDate = currentPubDate.trim(),
                                    source = sourceName
                                )
                            )
                        }
                        insideItem = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return items
    }

    companion object {
        const val PRIMARY_URL = "https://stopgame.ru/rss/news.xml"
        const val FALLBACK_URL = "https://www.playground.ru/rss/news.xml"
        const val SOURCE_STOPGAME = "StopGame"
        const val SOURCE_PLAYGROUND = "PlayGround"
        private const val MAX_ITEMS = 15
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
