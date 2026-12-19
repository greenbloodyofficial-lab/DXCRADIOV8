package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RadioBrowserStationDto(
    @Json(name = "stationuuid") val stationUuid: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "url_resolved") val urlResolved: String = "",
    @Json(name = "url") val url: String = "",
    @Json(name = "favicon") val favicon: String? = null,
    @Json(name = "tags") val tags: String = "",
    @Json(name = "language") val language: String = "",
    @Json(name = "codec") val codec: String = "MP3",
    @Json(name = "bitrate") val bitrate: Int = 128,
    @Json(name = "lastcheckok") val lastCheckOk: Int = 1
)

interface RadioBrowserApi {
    @GET("json/stations/bycountrycodeexact/LK")
    suspend fun getSriLankaStations(
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 200
    ): List<RadioBrowserStationDto>

    @GET("json/stations/bylanguage/sinhala")
    suspend fun getSinhalaStations(
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 120
    ): List<RadioBrowserStationDto>

    @GET("json/stations/bytag/buddhist")
    suspend fun getBuddhistStations(
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 60
    ): List<RadioBrowserStationDto>

    @GET("json/stations/bytag/pirith")
    suspend fun getPirithStations(
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 40
    ): List<RadioBrowserStationDto>

    @GET("json/stations/bytag/sinhala")
    suspend fun getSinhalaTagStations(
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 120
    ): List<RadioBrowserStationDto>

    @GET("json/stations/search")
    suspend fun searchStationsByName(
        @Query("name") name: String,
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("limit") limit: Int = 20
    ): List<RadioBrowserStationDto>

    companion object {
        private val MIRRORS = listOf(
            "https://de1.api.radio-browser.info/",
            "https://nl1.api.radio-browser.info/",
            "https://at1.api.radio-browser.info/"
        )

        fun create(baseUrl: String = MIRRORS.first()): RadioBrowserApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "DXCRADIO/2.0 (Android)")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(RadioBrowserApi::class.java)
        }

        fun mirrors(): List<String> = MIRRORS
    }
}
