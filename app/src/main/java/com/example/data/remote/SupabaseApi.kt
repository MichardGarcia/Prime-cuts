package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class SupabaseConfigDto(
    val id: Int = 1,
    @Json(name = "tasa_bcv_bs") val tasaBcvBs: Double = 46.50,
    @Json(name = "nombre_barberia") val nombreBarberia: String? = "Prime Cuts Barber Studio",
    @Json(name = "total_cortes_historicos") val totalCortesHistoricos: Int? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseServiceDto(
    val id: Long? = null,
    val nombre: String,
    val descripcion: String? = "",
    @Json(name = "precio_usd") val precioUsd: Double = 0.0,
    @Json(name = "precio_bs") val precioBs: Double? = null,
    @Json(name = "duracion_minutos") val duracionMinutos: Int? = 30
)

@JsonClass(generateAdapter = true)
data class SupabaseClientDto(
    val id: Long? = null,
    val nombre: String,
    val telefono: String,
    val email: String? = null,
    @Json(name = "total_cortes") val totalCortes: Int? = 0
)

@JsonClass(generateAdapter = true)
data class SupabaseAppointmentDto(
    val id: Long? = null,
    @Json(name = "cliente_id") val clienteId: Long? = null,
    @Json(name = "barbero_id") val barberoId: Long? = null,
    @Json(name = "cliente_nombre") val clienteNombre: String? = null,
    @Json(name = "cliente_telefono") val clienteTelefono: String? = null,
    @Json(name = "servicio_resumen") val servicioResumen: String? = null,
    @Json(name = "fecha_hora_inicio") val fechaHoraInicio: String,
    @Json(name = "fecha_hora_fin") val fechaHoraFin: String,
    @Json(name = "monto_usd") val montoUsd: Double? = 0.0,
    @Json(name = "monto_bs") val montoBs: Double? = 0.0,
    @Json(name = "metodo_pago") val metodoPago: String? = null,
    val estado: String? = "PENDIENTE",
    @Json(name = "fiado_saldado") val fiadoSaldado: Boolean? = null,
    @Json(name = "token_reprogramacion") val tokenReprogramacion: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseBlockDto(
    val id: Long? = null,
    @Json(name = "fecha_inicio") val fechaInicio: String,
    @Json(name = "fecha_fin") val fechaFin: String,
    val motivo: String? = ""
)

@JsonClass(generateAdapter = true)
data class SupabaseTestimonialDto(
    val id: Long? = null,
    @Json(name = "cliente_id") val clienteId: Long? = null,
    @Json(name = "cliente_nombre") val clienteNombre: String? = null,
    val calificacion: Int? = 5,
    val comentario: String? = "",
    val aprobado: Boolean? = true
)

@JsonClass(generateAdapter = true)
data class SupabaseGalleryDto(
    val id: Long? = null,
    val titulo: String? = "",
    val categoria: String? = "Degradados",
    @Json(name = "image_url") val imageUrl: String? = null
)

interface SupabasePostgrestApi {
    // Config
    @GET("rest/v1/configuracion_sistema?select=*")
    suspend fun getConfig(): Response<List<SupabaseConfigDto>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/configuracion_sistema?on_conflict=id")
    suspend fun upsertConfig(@Body body: SupabaseConfigDto): Response<List<SupabaseConfigDto>>

    // Services
    @GET("rest/v1/servicios?select=*&order=id.asc")
    suspend fun getServices(): Response<List<SupabaseServiceDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/servicios")
    suspend fun insertService(@Body body: SupabaseServiceDto): Response<List<SupabaseServiceDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/servicios")
    suspend fun updateServiceById(
        @Query("id") idFilter: String,
        @Body body: SupabaseServiceDto
    ): Response<List<SupabaseServiceDto>>

    @DELETE("rest/v1/servicios")
    suspend fun deleteServiceById(@Query("id") idFilter: String): Response<Unit>

    // Clients
    @Headers("Prefer: return=representation")
    @POST("rest/v1/clientes")
    suspend fun insertClient(@Body body: SupabaseClientDto): Response<List<SupabaseClientDto>>

    // Appointments
    @GET("rest/v1/citas?select=*&order=fecha_hora_inicio.asc")
    suspend fun getAppointments(): Response<List<SupabaseAppointmentDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/citas")
    suspend fun insertAppointment(@Body body: SupabaseAppointmentDto): Response<List<SupabaseAppointmentDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/citas")
    suspend fun patchAppointmentById(
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<SupabaseAppointmentDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/citas")
    suspend fun patchAppointmentByToken(
        @Query("token_reprogramacion") tokenFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): Response<List<SupabaseAppointmentDto>>

    @DELETE("rest/v1/citas")
    suspend fun deleteAppointmentById(@Query("id") idFilter: String): Response<Unit>

    // Blocks
    @GET("rest/v1/bloqueos_agenda?select=*&order=fecha_inicio.asc")
    suspend fun getBlocks(): Response<List<SupabaseBlockDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/bloqueos_agenda")
    suspend fun insertBlock(@Body body: SupabaseBlockDto): Response<List<SupabaseBlockDto>>

    @DELETE("rest/v1/bloqueos_agenda")
    suspend fun deleteBlockById(@Query("id") idFilter: String): Response<Unit>

    // Testimonials
    @GET("rest/v1/testimonios?select=*&order=id.desc")
    suspend fun getTestimonials(): Response<List<SupabaseTestimonialDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/testimonios")
    suspend fun insertTestimonial(@Body body: SupabaseTestimonialDto): Response<List<SupabaseTestimonialDto>>

    // Gallery
    @GET("rest/v1/galeria_cortes?select=*&order=id.desc")
    suspend fun getGallery(): Response<List<SupabaseGalleryDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/galeria_cortes")
    suspend fun insertGalleryItem(@Body body: SupabaseGalleryDto): Response<List<SupabaseGalleryDto>>

    @DELETE("rest/v1/galeria_cortes")
    suspend fun deleteGalleryById(@Query("id") idFilter: String): Response<Unit>
}

object SupabaseNetworkClient {
    const val DEFAULT_SUPABASE_URL = "https://kcenqxqclkmpbotseeje.supabase.co"

    fun resolveUrl(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.startsWith("https://") && !trimmed.contains("tu-proyecto", ignoreCase = true)) {
            trimmed
        } else {
            DEFAULT_SUPABASE_URL
        }
    }

    fun isConfigured(url: String, anonKey: String): Boolean {
        val effectiveUrl = resolveUrl(url)
        val cleanKey = anonKey.trim()
        return effectiveUrl.startsWith("https://") &&
            cleanKey.isNotBlank() &&
            !cleanKey.startsWith("YOUR_", ignoreCase = true)
    }

    fun createApi(baseUrl: String, anonKey: String): SupabasePostgrestApi {
        val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val cleanKey = anonKey.trim()
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                    .addHeader("apikey", cleanKey)
                    .addHeader("Content-Type", "application/json")
                // Only send Authorization: Bearer for legacy JWT keys (eyJ...).
                // New Supabase sb_publishable_... keys reject Bearer headers with 401 Invalid JWT.
                if (cleanKey.startsWith("eyJ")) {
                    builder.addHeader("Authorization", "Bearer $cleanKey")
                }
                chain.proceed(builder.build())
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
