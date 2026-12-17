package com.s1lverarch.noor.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
  val code: Int,
  val status: String,
  val data: List<AlQuranSurahEditionDto>,
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahEditionDto(
  val number: Int,
  val name: String,
  val englishName: String,
  val englishNameTranslation: String,
  val revelationType: String,
  val ayahs: List<AlQuranAyahDto>,
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
  val number: Int,
  val text: String,
  val numberInSurah: Int,
  val juz: Int,
)

interface QuranApiService {
  @GET("surah/{surahNumber}/editions/quran-uthmani,{edition}")
  suspend fun getSurahWithTranslation(
    @Path("surahNumber") surahNumber: Int,
    @Path("edition") edition: String,
  ): AlQuranMultiEditionResponse

  companion object {
    private const val BASE_URL = "https://api.alquran.cloud/v1/"

    fun create(): QuranApiService {
      val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
      val client =
        OkHttpClient.Builder()
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(20, TimeUnit.SECONDS)
          .build()
      return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(QuranApiService::class.java)
    }
  }
}
