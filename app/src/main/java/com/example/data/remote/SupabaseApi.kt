package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class SupabaseConfigDto(
    val id: Int = 1,
    @Json(name = "tasa_bcv_bs") val tasaBcvBs: Double,
    @Json(name = "nombre_barberia") val nombreBarberia: String
)

@JsonClass(generateAdapter = true)
data class SupabaseServiceDto(
    val id: Long? = null,
    val nombre: String,
    val descripcion: String,
    @Json(name = "precio_usd") val precioUsd: Double,
    @Json(name = "precio_bs") val precioBs: Double,
    @Json(name = "duracion_minutos") val duracionMinutos: Int
)

@JsonClass(generateAdapter = true)
data class SupabaseClientDto(
    val id: Long? = null,
    val nombre: String,
    val telefono: String,
    val email: String? = null,
    @Json(name = "total_cortes") val totalCortes: Int = 0
)

@JsonClass(generateAdapter = true)
data class SupabaseAppointmentDto(
    val id: Long? = null,
    @Json(name = "cliente_id") val clienteId: Long? = null,
    @Json(name = "barbero_id") val barberoId: Long = 1,
    @Json(name = "fecha_hora_inicio") val fechaHoraInicio: String,
    @Json(name = "fecha_hora_fin") val fechaHoraFin: String,
    @Json(name = "monto_usd") val montoUsd: Double,
    @Json(name = "monto_bs") val montoBs: Double,
    @Json(name = "metodo_pago") val metodoPago: String? = null,
    val estado: String,
    @Json(name = "token_reprogramacion") val tokenReprogramacion: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseBlockDto(
    val id: Long? = null,
    @Json(name = "fecha_inicio") val fechaInicio: String,
    @Json(name = "fecha_fin") val fechaFin: String,
    val motivo: String
)

@JsonClass(generateAdapter = true)
data class SupabaseTestimonialDto(
    val id: Long? = null,
    @Json(name = "cliente_id") val clienteId: Long? = null,
    val calificacion: Int,
    val comentario: String,
    val aprobado: Boolean = true
)

interface SupabasePostgrestApi {
    @GET("rest/v1/configuracion_sistema?select=*")
    suspend fun getConfig(): Response<List<SupabaseConfigDto>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/configuracion_sistema")
    suspend fun upsertConfig(@Body body: SupabaseConfigDto): Response<List<SupabaseConfigDto>>

    @GET("rest/v1/servicios?select=*&order=id.asc")
    suspend fun getServices(): Response<List<SupabaseServiceDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/servicios")
    suspend fun insertService(@Body body: SupabaseServiceDto): Response<List<SupabaseServiceDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/clientes")
    suspend fun insertClient(@Body body: SupabaseClientDto): Response<List<SupabaseClientDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/citas")
    suspend fun insertAppointment(@Body body: SupabaseAppointmentDto): Response<List<SupabaseAppointmentDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/citas")
    suspend fun patchAppointmentByToken(
        @Query("token_reprogramacion") tokenFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<SupabaseAppointmentDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/bloqueos_agenda")
    suspend fun insertBlock(@Body body: SupabaseBlockDto): Response<List<SupabaseBlockDto>>

    @GET("rest/v1/testimonios?select=*")
    suspend fun getTestimonials(): Response<List<SupabaseTestimonialDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/testimonios")
    suspend fun insertTestimonial(@Body body: SupabaseTestimonialDto): Response<List<SupabaseTestimonialDto>>
}

object SupabaseNetworkClient {
    fun isConfigured(url: String, anonKey: String): Boolean {
        return url.startsWith("https://") &&
            !url.contains("tu-proyecto", ignoreCase = true) &&
            anonKey.isNotBlank() &&
            !anonKey.startsWith("YOUR_", ignoreCase = true)
    }

    fun createApi(baseUrl: String, anonKey: String): SupabasePostgrestApi {
        val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer $anonKey")
                    .addHeader("Content-Type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(cleanBase)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(SupabasePostgrestApi::class.java)
    }
}
