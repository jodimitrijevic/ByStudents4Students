package com.example.bystudents4students.data.api

import android.util.Log
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class NominatimAddress(
    val road: String? = null,
    val house_number: String? = null,
    val suburb: String? = null,
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val municipality: String? = null,
    val county: String? = null,
    val state: String? = null,
    val postcode: String? = null,
    val country: String? = null,
    val amenity: String? = null,
    val shop: String? = null,
    val building: String? = null,
    val cafe: String? = null,
    val restaurant: String? = null,
    val school: String? = null,
    val university: String? = null
)

data class NominatimLocation(
    @SerializedName("display_name")
    val display_name: String,
    val lat: String,
    val lon: String,
    val type: String? = null,
    val importance: Double? = null,
    @SerializedName("class")
    val locationClass: String? = null,
    val address: NominatimAddress? = null,
    val name: String? = null
) {

    fun getShortDisplay(): String {
        val parts = mutableListOf<String>()

        name?.let { parts.add(it.toLatin()) }

        address?.let { addr ->
            addr.amenity?.let { if (it != name) parts.add(it.toLatin()) }
            addr.cafe?.let { if (it != name) parts.add(it.toLatin()) }
            addr.restaurant?.let { if (it != name) parts.add(it.toLatin()) }
            addr.school?.let { if (it != name) parts.add(it.toLatin()) }
            addr.university?.let { if (it != name) parts.add(it.toLatin()) }
            addr.shop?.let { if (it != name) parts.add(it.toLatin()) }

            if (addr.house_number != null && addr.road != null) {
                parts.add("${addr.road.toLatin()} ${addr.house_number}")
            } else if (addr.road != null && parts.isEmpty()) {
                parts.add(addr.road.toLatin())
            }

            val cityName = addr.city ?: addr.town ?: addr.village ?: addr.municipality
            cityName?.let {
                val cleanCity = it.replace("Град ", "").replace("Grad ", "").toLatin()
                if (!parts.any { p -> p.contains(cleanCity, ignoreCase = true) }) {
                    parts.add(cleanCity)
                }
            }
        }

        return if (parts.isEmpty()) {
            cleanupDisplayName(display_name).toLatin()
        } else {
            parts.joinToString(", ")
        }
    }


    private fun cleanupDisplayName(displayName: String): String {
        return displayName
            .split(", ")
            .filterNot { part ->
                part.contains("Šumadijski", ignoreCase = true) ||
                        part.contains("Шумадијски", ignoreCase = true) ||
                        part.contains("Centralna Srbija", ignoreCase = true) ||
                        part.startsWith("34") ||
                        part.contains("upravni okrug", ignoreCase = true) ||
                        part.contains("округ", ignoreCase = true) ||
                        part == "RS"
            }
            .take(3)
            .joinToString(", ")
    }


    private fun String.toLatin(): String {
        val cyrilToLat = mapOf(
            "А" to "A", "а" to "a",
            "Б" to "B", "б" to "b",
            "В" to "V", "в" to "v",
            "Г" to "G", "г" to "g",
            "Д" to "D", "д" to "d",
            "Ђ" to "Đ", "ђ" to "đ",
            "Е" to "E", "е" to "e",
            "Ж" to "Ž", "ж" to "ž",
            "З" to "Z", "з" to "z",
            "И" to "I", "и" to "i",
            "Ј" to "J", "ј" to "j",
            "К" to "K", "к" to "k",
            "Л" to "L", "л" to "l",
            "Љ" to "Lj", "љ" to "lj",
            "М" to "M", "м" to "m",
            "Н" to "N", "н" to "n",
            "Њ" to "Nj", "њ" to "nj",
            "О" to "O", "о" to "o",
            "П" to "P", "п" to "p",
            "Р" to "R", "р" to "r",
            "С" to "S", "с" to "s",
            "Т" to "T", "т" to "t",
            "Ћ" to "Ć", "ћ" to "ć",
            "У" to "U", "у" to "u",
            "Ф" to "F", "ф" to "f",
            "Х" to "H", "х" to "h",
            "Ц" to "C", "ц" to "c",
            "Ч" to "Č", "ч" to "č",
            "Џ" to "Dž", "џ" to "dž",
            "Ш" to "Š", "ш" to "š"
        )

        var result = this
        cyrilToLat.forEach { (cyril, lat) ->
            result = result.replace(cyril, lat)
        }
        return result
    }
}

interface NominatimApi {
    @Headers(
        "User-Agent: ByStudents4Students-Android-App/1.0"
    )
    @GET("search")
    suspend fun searchLocations(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 8,
        @Query("countrycodes") countryCodes: String = "rs",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("namedetails") nameDetails: Int = 1
    ): List<NominatimLocation>
}

object NominatimService {
    private const val BASE_URL = "https://nominatim.openstreetmap.org/"
    private const val TAG = "NominatimService"

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d(TAG, message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: NominatimApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimApi::class.java)
    }
}