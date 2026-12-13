package com.example.data.bible

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class BibleApiResponse(
    val reference: String,
    val verses: List<BibleApiVerse>,
    val text: String,
    @Json(name = "translation_id") val translationId: String,
    @Json(name = "translation_name") val translationName: String,
    @Json(name = "translation_note") val translationNote: String? = null
)

@JsonClass(generateAdapter = true)
data class BibleApiVerse(
    @Json(name = "book_id") val bookId: String,
    @Json(name = "book_name") val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)

interface BibleApiService {
    @GET("{passage}")
    suspend fun getPassage(
        @Path("passage") passage: String,
        @Query("translation") translation: String
    ): BibleApiResponse
}

object BibleApiClient {
    private const val BASE_URL = "https://bible-api.com/"

    fun createService(context: Context): BibleApiService {
        val cacheDir = File(context.applicationContext.cacheDir, "bible_http_cache")
        val httpCache = Cache(cacheDir, 10L * 1024L * 1024L) // 10 MB lightweight JSON cache
        val client = OkHttpClient.Builder()
            .cache(httpCache)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(BibleApiService::class.java)
    }
}
