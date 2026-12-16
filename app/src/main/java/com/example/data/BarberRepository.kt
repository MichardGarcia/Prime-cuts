package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.AgendaBlockEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.BarberDao
import com.example.data.local.GalleryItemEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.SystemConfigEntity
import com.example.data.local.TestimonialEntity
import com.example.data.remote.SupabaseAppointmentDto
import com.example.data.remote.SupabaseBlockDto
import com.example.data.remote.SupabaseClientDto
import com.example.data.remote.SupabaseConfigDto
import com.example.data.remote.SupabaseGalleryDto
import com.example.data.remote.SupabaseNetworkClient
import com.example.data.remote.SupabasePostgrestApi
import com.example.data.remote.SupabaseServiceDto
import com.example.data.remote.SupabaseTestimonialDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.Response
import java.util.UUID

sealed class BookingResult {
    data class Confirmed(val appointment: AppointmentEntity) : BookingResult()
    data class Conflict(
        val reason: String,
        val alternatives: List<TimeSlotOption>
    ) : BookingResult()
}

data class EmergencyNotificationPreview(
    val clienteNombre: String,
    val clienteTelefono: String,
    val clienteEmail: String,
    val fechaHoraAnterior: String,
    val token: String,
    val mensajeWhatsapp: String
)

data class EmergencyBlockReport(
    val block: AgendaBlockEntity,
    val affectedNotifications: List<EmergencyNotificationPreview>
)

class BarberRepository(private val dao: BarberDao) {

    private val supabaseConfigured: Boolean =
        SupabaseNetworkClient.isConfigured(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)

    private val supabaseApi: SupabasePostgrestApi? by lazy {
        if (supabaseConfigured) {
            SupabaseNetworkClient.createApi(
                SupabaseNetworkClient.resolveUrl(BuildConfig.SUPABASE_URL),
                BuildConfig.SUPABASE_ANON_KEY
            )
        } else {
            null
        }
    }

    val isSupabaseEnabled: Boolean get() = supabaseConfigured

    val configFlow: Flow<SystemConfigEntity> =
        dao.observeConfig().map { it ?: SystemConfigEntity() }

    val servicesFlow: Flow<List<ServiceEntity>> = dao.observeServices()
    val appointmentsFlow: Flow<List<AppointmentEntity>> = dao.observeAppointments()
    val blocksFlow: Flow<List<AgendaBlockEntity>> = dao.observeBlocks()
    val testimonialsFlow: Flow<List<TestimonialEntity>> = dao.observeTestimonials()
    val galleryFlow: Flow<List<GalleryItemEntity>> = dao.observeGallery()

    private class SupabaseHttpException(
        val statusCode: Int,
        val detail: String,
        message: String
    ) : IllegalStateException(message)

    private var schemaWarnLogged = false

    private fun logSyncIssue(context: String, err: Throwable) {
        if (err is SupabaseHttpException && err.statusCode in setOf(401, 403, 404)) {
            if (!schemaWarnLogged) {
                Log.w("PrimeCutsSync", "$context (${err.statusCode}): ${err.detail}")
            }
        } else {
            Log.w("PrimeCutsSync", "$context: ${err.localizedMessage}")
        }
    }

    private fun <T> Response<T>.requireBodyOrThrow(label: String): T? {
        if (!isSuccessful) {
            val err = errorBody()?.string()?.take(220).orEmpty()
            throw SupabaseHttpException(code(), err, "$label HTTP ${code()}: $err")
        }
        return body()
    }

    suspend fun ensureSeeded() {
        if (dao.getConfigOnce() == null) {
            dao.upsertConfig(SystemConfigEntity())
        }
        val tasa = dao.getConfigOnce()?.tasaBcvBs ?: 46.50

        if (dao.countServices() == 0) {
            dao.insertServices(
                listOf(
                    ServiceEntity(
                        nombre = "Corte de Cabello",
                        descripcion = "Clásico y moderno con acabado limpio de estudio",
                        precioUsd = 8.0,
                        duracionMinutos = 35,
                        iconKey = "cut"
                    ),
                    ServiceEntity(
                        nombre = "Degradados",
                        descripcion = "Fade limpio y preciso a cero o navaja",
                        precioUsd = 10.0,
                        duracionMinutos = 45,
                        iconKey = "fade"
                    ),
                    ServiceEntity(
                        nombre = "Barba",
                        descripcion = "Perfilada, hidratada y cuidada con toalla caliente",
                        precioUsd = 5.0,
                        duracionMinutos = 25,
                        iconKey = "beard"
                    ),
                    ServiceEntity(
                        nombre = "Cejas",
                        descripcion = "Líneas bien definidas y simetría natural",
                        precioUsd = 3.0,
                        duracionMinutos = 15,
                        iconKey = "brows"
                    ),
                    ServiceEntity(
                        nombre = "Diseños",
                        descripcion = "Figuras y líneas geométricas a tu estilo",
                        precioUsd = 6.0,
                        duracionMinutos = 30,
                        iconKey = "design"
                    ),
                    ServiceEntity(
                        nombre = "Afeitado a Navaja",
                        descripcion = "Acabado premium tradicional con espuma tibia",
                        precioUsd = 7.0,
                        duracionMinutos = 30,
                        iconKey = "razor"
                    )
                )
            )
        }

        if (dao.countAppointments() == 0) {
            val today = DateSlotUtils.todayIso()
            val tomorrow = DateSlotUtils.addDaysIso(today, 1)
            dao.insertAppointments(
                listOf(
                    AppointmentEntity(
                        clienteNombre = "Carlos Mendoza",
                        clienteTelefono = "0414 221 8890",
                        clienteEmail = "carlos.m@gmail.com",
                        servicioResumen = "Degradados + Barba",
                        fecha = today,
                        horaInicio = "09:30",
                        horaFin = "10:40",
                        montoUsd = 15.0,
                        montoBs = 15.0 * tasa,
                        metodoPago = AppointmentEntity.PAY_EFECTIVO_USD,
                        estado = AppointmentEntity.STATUS_PAGADO
                    ),
                    AppointmentEntity(
                        clienteNombre = "Luis Fernando Rojas",
                        clienteTelefono = "0424 778 4412",
                        clienteEmail = "luisrojas@hotmail.com",
                        servicioResumen = "Corte de Cabello + Cejas",
                        fecha = today,
                        horaInicio = "11:00",
                        horaFin = "11:50",
                        montoUsd = 11.0,
                        montoBs = 11.0 * tasa,
                        metodoPago = AppointmentEntity.PAY_PAGO_MOVIL,
                        estado = AppointmentEntity.STATUS_PAGADO
                    ),
                    AppointmentEntity(
                        clienteNombre = "Andrés Villalobos",
                        clienteTelefono = "0412 509 3311",
                        clienteEmail = "andresv@gmail.com",
                        servicioResumen = "Degradados + Diseños",
                        fecha = today,
                        horaInicio = "14:00",
                        horaFin = "15:15",
                        montoUsd = 16.0,
                        montoBs = 16.0 * tasa,
                        metodoPago = null,
                        estado = AppointmentEntity.STATUS_PENDIENTE
                    ),
                    AppointmentEntity(
                        clienteNombre = "Mateo Contreras",
                        clienteTelefono = "0416 901 2345",
                        clienteEmail = "mateo.c@gmail.com",
                        servicioResumen = "Corte de Cabello + Barba",
                        fecha = today,
                        horaInicio = "15:30",
                        horaFin = "16:30",
                        montoUsd = 13.0,
                        montoBs = 13.0 * tasa,
                        metodoPago = null,
                        estado = AppointmentEntity.STATUS_PENDIENTE
                    ),
                    AppointmentEntity(
                        clienteNombre = "Gabriel Quintero",
                        clienteTelefono = "0412 882 1904",
                        clienteEmail = "gabrielq@gmail.com",
                        servicioResumen = "Afeitado a Navaja + Cejas",
                        fecha = today,
                        horaInicio = "17:00",
                        horaFin = "17:45",
                        montoUsd = 10.0,
                        montoBs = 10.0 * tasa,
                        metodoPago = AppointmentEntity.PAY_FIADO,
                        estado = AppointmentEntity.STATUS_FIADO,
                        fiadoSaldado = false
                    ),
                    AppointmentEntity(
                        clienteNombre = "Sebastián Paredes",
                        clienteTelefono = "0424 334 9912",
                        clienteEmail = "sebastian@gmail.com",
                        servicioResumen = "Degradados",
                        fecha = tomorrow,
                        horaInicio = "10:00",
                        horaFin = "10:45",
                        montoUsd = 10.0,
                        montoBs = 10.0 * tasa,
                        metodoPago = null,
                        estado = AppointmentEntity.STATUS_PENDIENTE
                    )
                )
            )
        }

        if (dao.countTestimonials() == 0) {
            dao.insertTestimonials(
                listOf(
                    TestimonialEntity(
                        clienteNombre = "Diego Hernández",
                        calificacion = 5,
                        comentario = "Yeremy tiene un pulso increíble con la navaja. El degradado quedó limpio y el ambiente del estudio es otro nivel.",
                        fechaTexto = "Hace 2 días"
                    ),
                    TestimonialEntity(
                        clienteNombre = "Ricardo Salazar",
                        calificacion = 5,
                        comentario = "Puntualidad total desde que reservé online. La barba con toalla caliente vale cada dólar.",
                        fechaTexto = "Hace 5 días"
                    ),
                    TestimonialEntity(
                        clienteNombre = "Jhonatan Briceño",
                        calificacion = 5,
                        comentario = "El mejor fade de la zona, atención VIP y precios claros tanto en dólares como en bolívares.",
                        fechaTexto = "Hace 1 semana"
                    )
                )
            )
        }

        if (dao.countGallery() == 0) {
            dao.insertGalleryItems(
                listOf(
                    GalleryItemEntity(
                        titulo = "Skin Fade & Línea Frontal",
                        categoria = "Degradados",
                        drawableKey = "fade"
                    ),
                    GalleryItemEntity(
                        titulo = "Perfilado de Barba Real",
                        categoria = "Barba",
                        drawableKey = "beard"
                    ),
                    GalleryItemEntity(
                        titulo = "Diseño Geométrico Low Taper",
                        categoria = "Diseños",
                        drawableKey = "design"
                    )
                )
            )
        }
    }

    suspend fun syncWithSupabase(): String {
        val api = supabaseApi ?: return "Modo Local"
        val errors = mutableListOf<String>()

        var effectiveRate = dao.getConfigOnce()?.tasaBcvBs ?: 46.50

        // 1. Configuracion Sistema
        runCatching {
            val localConfig = dao.getConfigOnce() ?: SystemConfigEntity()
            val remoteConfigs = api.getConfig().requireBodyOrThrow("configuracion_sistema").orEmpty()
            val remoteConfig = remoteConfigs.firstOrNull()
            if (remoteConfig != null) {
                effectiveRate = remoteConfig.tasaBcvBs
                dao.upsertConfig(
                    localConfig.copy(
                        tasaBcvBs = remoteConfig.tasaBcvBs,
                        nombreBarberia = remoteConfig.nombreBarberia ?: localConfig.nombreBarberia,
                        totalCutsHistorical = remoteConfig.totalCortesHistoricos ?: localConfig.totalCutsHistorical
                    )
                )
            } else {
                api.upsertConfig(
                    SupabaseConfigDto(
                        id = 1,
                        tasaBcvBs = localConfig.tasaBcvBs,
                        nombreBarberia = localConfig.nombreBarberia,
                        totalCortesHistoricos = localConfig.totalCutsHistorical
                    )
                ).requireBodyOrThrow("upsert configuracion_sistema")
            }
        }.onFailure { err ->
            logSyncIssue("Config sync", err)
            errors.add("config: ${err.localizedMessage}")
        }

        // 2. Servicios (Bidireccional)
        runCatching {
            val remoteServices = api.getServices().requireBodyOrThrow("servicios").orEmpty()
            if (remoteServices.isEmpty()) {
                dao.getServicesOnce().forEach { localSvc ->
                    val inserted = api.insertService(
                        SupabaseServiceDto(
                            nombre = localSvc.nombre,
                            descripcion = localSvc.descripcion,
                            precioUsd = localSvc.precioUsd,
                            precioBs = localSvc.precioBsEfectivo(effectiveRate),
                            duracionMinutos = localSvc.duracionMinutos
                        )
                    ).requireBodyOrThrow("seed servicios")?.firstOrNull()
                    if (inserted?.id != null) {
                        dao.updateService(localSvc.copy(remoteId = inserted.id))
                    }
                }
            } else {
                val remoteIds = mutableSetOf<Long>()
                remoteServices.forEach { dto ->
                    val rId = dto.id ?: return@forEach
                    remoteIds.add(rId)
                    val existing = dao.findServiceByRemoteId(rId)
                        ?: dao.getServicesOnce().firstOrNull {
                            it.remoteId == null && it.nombre.equals(dto.nombre, ignoreCase = true)
                        }
                    val entity = ServiceEntity(
                        id = existing?.id ?: 0L,
                        remoteId = rId,
                        nombre = dto.nombre,
                        descripcion = dto.descripcion ?: existing?.descripcion ?: "",
                        precioUsd = dto.precioUsd,
                        precioBsManual = existing?.precioBsManual,
                        duracionMinutos = dto.duracionMinutos ?: existing?.duracionMinutos ?: 30,
                        iconKey = existing?.iconKey ?: inferIconKey(dto.nombre)
                    )
                    if (existing == null) dao.insertService(entity) else dao.updateService(entity)
                }
                // Reconcile deletions & local-only creations
                dao.getServicesOnce().forEach { localSvc ->
                    val rId = localSvc.remoteId
                    if (rId != null && rId !in remoteIds) {
                        dao.deleteService(localSvc.id)
                    } else if (rId == null) {
                        val inserted = api.insertService(
                            SupabaseServiceDto(
                                nombre = localSvc.nombre,
                                descripcion = localSvc.descripcion,
                                precioUsd = localSvc.precioUsd,
                                precioBs = localSvc.precioBsEfectivo(effectiveRate),
                                duracionMinutos = localSvc.duracionMinutos
                            )
                        ).requireBodyOrThrow("push local servicio")?.firstOrNull()
                        if (inserted?.id != null) {
                            dao.updateService(localSvc.copy(remoteId = inserted.id))
                        }
                    }
                }
            }
        }.onFailure { err ->
            logSyncIssue("Servicios sync", err)
            errors.add("servicios: ${err.localizedMessage}")
        }

        // 3. Citas (Bidireccional)
        runCatching {
            val remoteAppts = api.getAppointments().requireBodyOrThrow("citas").orEmpty()
            val localBefore = dao.getAppointmentsOnce()
            val hadRemoteBefore = localBefore.any { it.remoteId != null }

            if (remoteAppts.isEmpty() && !hadRemoteBefore) {
                // Initial push of seeded appointments so App and Web start aligned
                localBefore.forEach { localAppt ->
                    val created = pushAppointmentDto(api, localAppt)
                    if (created?.id != null) {
                        dao.updateAppointment(localAppt.copy(remoteId = created.id))
                    }
                }
            } else {
                val remoteIds = mutableSetOf<Long>()
                remoteAppts.forEach { dto ->
                    val rId = dto.id ?: return@forEach
                    remoteIds.add(rId)
                    val (fecha, horaInicio) = parseIsoDateTime(dto.fechaHoraInicio)
                    val (_, horaFin) = parseIsoDateTime(dto.fechaHoraFin)
                    val existing = dao.findAppointmentByRemoteId(rId)
                    val status = dto.estado?.takeIf { it.isNotBlank() } ?: AppointmentEntity.STATUS_PENDIENTE
                    val entity = AppointmentEntity(
                        id = existing?.id ?: 0L,
                        remoteId = rId,
                        clienteNombre = dto.clienteNombre?.takeIf { it.isNotBlank() }
                            ?: existing?.clienteNombre
                            ?: "Cliente Web #${dto.clienteId ?: rId}",
                        clienteTelefono = dto.clienteTelefono?.takeIf { it.isNotBlank() }
                            ?: existing?.clienteTelefono
                            ?: "",
                        clienteEmail = existing?.clienteEmail ?: "",
                        servicioResumen = dto.servicioResumen?.takeIf { it.isNotBlank() }
                            ?: existing?.servicioResumen
                            ?: "Servicio Barbería",
                        fecha = fecha,
                        horaInicio = horaInicio,
                        horaFin = horaFin,
                        montoUsd = dto.montoUsd ?: existing?.montoUsd ?: 0.0,
                        montoBs = dto.montoBs ?: existing?.montoBs ?: 0.0,
                        metodoPago = dto.metodoPago,
                        estado = status,
                        tokenReprogramacion = dto.tokenReprogramacion,
                        fiadoSaldado = dto.fiadoSaldado ?: (status == AppointmentEntity.STATUS_PAGADO)
                    )
                    if (existing == null) dao.insertAppointment(entity) else dao.updateAppointment(entity)
                }

                dao.getAppointmentsOnce().forEach { localAppt ->
                    val rId = localAppt.remoteId
                    if (rId != null && rId !in remoteIds) {
                        dao.deleteAppointment(localAppt.id)
                    } else if (rId == null && !hadRemoteBefore) {
                        // First sync against an already-populated remote DB: drop un-synced local samples
                        dao.deleteAppointment(localAppt.id)
                    } else if (rId == null && hadRemoteBefore) {
                        // Created/updated locally while offline: push to Supabase now
                        val created = pushAppointmentDto(api, localAppt)
                        if (created?.id != null) {
                            dao.updateAppointment(localAppt.copy(remoteId = created.id))
                        }
                    }
                }
            }
        }.onFailure { err ->
            logSyncIssue("Citas sync", err)
            errors.add("citas: ${err.localizedMessage}")
        }

        // 4. Bloqueos de Agenda
        runCatching {
            val remoteBlocks = api.getBlocks().requireBodyOrThrow("bloqueos_agenda").orEmpty()
            val remoteIds = mutableSetOf<Long>()
            remoteBlocks.forEach { dto ->
                val rId = dto.id ?: return@forEach
                remoteIds.add(rId)
                val (fecha, horaInicio) = parseIsoDateTime(dto.fechaInicio)
                val (_, horaFin) = parseIsoDateTime(dto.fechaFin)
                val existing = dao.findBlockByRemoteId(rId)
                val entity = AgendaBlockEntity(
                    id = existing?.id ?: 0L,
                    remoteId = rId,
                    fecha = fecha,
                    horaInicio = horaInicio,
                    horaFin = horaFin,
                    motivo = dto.motivo ?: ""
                )
                if (existing == null) dao.insertBlock(entity) else dao.updateBlock(entity)
            }
            dao.getBlocksOnce().forEach { localBlock ->
                val rId = localBlock.remoteId
                if (rId != null && rId !in remoteIds) {
                    dao.deleteBlock(localBlock.id)
                } else if (rId == null) {
                    val created = api.insertBlock(
                        SupabaseBlockDto(
                            fechaInicio = "${localBlock.fecha}T${localBlock.horaInicio}:00Z",
                            fechaFin = "${localBlock.fecha}T${localBlock.horaFin}:00Z",
                            motivo = localBlock.motivo
                        )
                    ).requireBodyOrThrow("push local bloqueo")?.firstOrNull()
                    if (created?.id != null) {
                        dao.updateBlock(localBlock.copy(remoteId = created.id))
                    }
                }
            }
        }.onFailure { err ->
            logSyncIssue("Bloqueos sync", err)
            errors.add("bloqueos: ${err.localizedMessage}")
        }

        // 5. Testimonios
        runCatching {
            val remoteTestimonials = api.getTestimonials().requireBodyOrThrow("testimonios").orEmpty()
            if (remoteTestimonials.isEmpty()) {
                dao.getTestimonialsOnce().forEach { localTest ->
                    val created = api.insertTestimonial(
                        SupabaseTestimonialDto(
                            clienteNombre = localTest.clienteNombre,
                            calificacion = localTest.calificacion,
                            comentario = localTest.comentario,
                            aprobado = localTest.aprobado
                        )
                    ).requireBodyOrThrow("seed testimonios")?.firstOrNull()
                    if (created?.id != null) {
                        dao.insertTestimonial(localTest.copy(remoteId = created.id))
                    }
                }
            } else {
                remoteTestimonials.forEach { dto ->
                    val rId = dto.id ?: return@forEach
                    val existing = dao.findTestimonialByRemoteId(rId)
                    if (existing == null) {
                        dao.insertTestimonial(
                            TestimonialEntity(
                                remoteId = rId,
                                clienteNombre = dto.clienteNombre?.takeIf { it.isNotBlank() } ?: "Cliente Web",
                                calificacion = (dto.calificacion ?: 5).coerceIn(1, 5),
                                comentario = dto.comentario ?: "",
                                aprobado = dto.aprobado ?: true,
                                fechaTexto = "Web"
                            )
                        )
                    }
                }
            }
        }.onFailure { err ->
            logSyncIssue("Testimonios sync", err)
            errors.add("testimonios: ${err.localizedMessage}")
        }

        // 6. Galería
        runCatching {
            val remoteGallery = api.getGallery().requireBodyOrThrow("galeria_cortes").orEmpty()
            val remoteIds = mutableSetOf<Long>()
            remoteGallery.forEach { dto ->
                val rId = dto.id ?: return@forEach
                remoteIds.add(rId)
                val existing = dao.findGalleryByRemoteId(rId)
                if (existing == null) {
                    dao.insertGalleryItem(
                        GalleryItemEntity(
                            remoteId = rId,
                            titulo = dto.titulo?.takeIf { it.isNotBlank() } ?: "Corte Studio",
                            categoria = dto.categoria?.takeIf { it.isNotBlank() } ?: "Degradados",
                            imageUri = dto.imageUrl
                        )
                    )
                }
            }
            dao.getGalleryOnce().forEach { localGal ->
                val rId = localGal.remoteId
                if (rId != null && rId !in remoteIds) {
                    dao.deleteGalleryItem(localGal.id)
                }
            }
        }.onFailure { err ->
            logSyncIssue("Galeria sync", err)
            errors.add("galeria: ${err.localizedMessage}")
        }

        if (errors.isNotEmpty()) {
            schemaWarnLogged = true
        } else {
            schemaWarnLogged = false
        }

        return if (errors.isEmpty()) {
            "Sincronizado"
        } else {
            "Sync parcial: ${errors.joinToString("; ")}"
        }
    }

    private suspend fun pushAppointmentDto(
        api: SupabasePostgrestApi,
        appt: AppointmentEntity
    ): SupabaseAppointmentDto? {
        return api.insertAppointment(
            SupabaseAppointmentDto(
                clienteId = null,
                barberoId = null,
                clienteNombre = appt.clienteNombre,
                clienteTelefono = appt.clienteTelefono,
                servicioResumen = appt.servicioResumen,
                fechaHoraInicio = "${appt.fecha}T${appt.horaInicio}:00Z",
                fechaHoraFin = "${appt.fecha}T${appt.horaFin}:00Z",
                montoUsd = appt.montoUsd,
                montoBs = appt.montoBs,
                metodoPago = appt.metodoPago,
                estado = appt.estado,
                fiadoSaldado = appt.fiadoSaldado,
                tokenReprogramacion = appt.tokenReprogramacion
            )
        ).requireBodyOrThrow("insert citas")?.firstOrNull()
    }

    private fun parseIsoDateTime(iso: String): Pair<String, String> {
        // Accepts e.g. "2026-12-15T14:00:00Z", "2026-12-15T14:00:00+00:00", or "2026-12-15 14:00:00+00"
        val clean = iso.trim()
        val datePart = if (clean.length >= 10) clean.substring(0, 10) else DateSlotUtils.todayIso()
        val timePart = if (clean.length >= 16 && (clean[10] == 'T' || clean[10] == ' ')) {
            clean.substring(11, 16)
        } else {
            "09:00"
        }
        return datePart to timePart
    }

    private fun inferIconKey(name: String): String {
        val lower = name.lowercase()
        return when {
            "degrad" in lower || "fade" in lower -> "fade"
            "barba" in lower -> "beard"
            "ceja" in lower -> "brows"
            "diseñ" in lower -> "design"
            "navaja" in lower || "afeit" in lower -> "razor"
            else -> "cut"
        }
    }

    suspend fun updateBcvRate(newRate: Double): String? {
        val current = dao.getConfigOnce() ?: SystemConfigEntity()
        val updated = current.copy(tasaBcvBs = newRate)
        dao.upsertConfig(updated)
        return runCatching {
            val api = supabaseApi ?: return null
            api.upsertConfig(
                SupabaseConfigDto(
                    id = 1,
                    tasaBcvBs = newRate,
                    nombreBarberia = updated.nombreBarberia,
                    totalCortesHistoricos = updated.totalCutsHistorical
                )
            ).requireBodyOrThrow("upsert configuracion_sistema")
            dao.getServicesOnce().forEach { svc ->
                val dto = SupabaseServiceDto(
                    nombre = svc.nombre,
                    descripcion = svc.descripcion,
                    precioUsd = svc.precioUsd,
                    precioBs = svc.precioBsEfectivo(newRate),
                    duracionMinutos = svc.duracionMinutos
                )
                val rId = svc.remoteId
                if (rId != null) {
                    api.updateServiceById(idFilter = "eq.$rId", body = dto).requireBodyOrThrow("update servicios tasa")
                } else {
                    val created = api.insertService(dto).requireBodyOrThrow("insert servicio tasa")?.firstOrNull()
                    if (created?.id != null) {
                        dao.updateService(svc.copy(remoteId = created.id))
                    }
                }
            }
            null
        }.onFailure { err ->
            logSyncIssue("updateBcvRate", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun saveService(service: ServiceEntity): String? {
        val tasa = dao.getConfigOnce()?.tasaBcvBs ?: 46.50
        val localId = if (service.id == 0L) {
            dao.insertService(service)
        } else {
            dao.updateService(service)
            service.id
        }
        val savedLocal = dao.getServiceById(localId) ?: service.copy(id = localId)

        return runCatching {
            val api = supabaseApi ?: return null
            val dto = SupabaseServiceDto(
                nombre = savedLocal.nombre,
                descripcion = savedLocal.descripcion,
                precioUsd = savedLocal.precioUsd,
                precioBs = savedLocal.precioBsEfectivo(tasa),
                duracionMinutos = savedLocal.duracionMinutos
            )
            if (savedLocal.remoteId == null) {
                val created = api.insertService(dto)
                    .requireBodyOrThrow("insert servicios")
                    ?.firstOrNull()
                if (created?.id != null) {
                    dao.updateService(savedLocal.copy(remoteId = created.id))
                }
            } else {
                api.updateServiceById(
                    idFilter = "eq.${savedLocal.remoteId}",
                    body = dto
                ).requireBodyOrThrow("update servicios")
            }
            null
        }.getOrElse { it.localizedMessage }
    }

    suspend fun deleteService(id: Long): String? {
        val existing = dao.getServiceById(id)
        dao.deleteService(id)
        return runCatching {
            val api = supabaseApi ?: return null
            val rId = existing?.remoteId ?: return null
            api.deleteServiceById("eq.$rId").requireBodyOrThrow("delete servicios")
            null
        }.getOrElse { it.localizedMessage }
    }

    suspend fun bookAppointment(
        clienteNombre: String,
        clienteTelefono: String,
        clienteEmail: String,
        selectedServices: List<ServiceEntity>,
        fecha: String,
        horaInicio: String,
        appointmentsSnapshot: List<AppointmentEntity>,
        blocksSnapshot: List<AgendaBlockEntity>
    ): BookingResult {
        val totalDuration = selectedServices.sumOf { it.duracionMinutos }.coerceAtLeast(30)
        val config = dao.getConfigOnce() ?: SystemConfigEntity()
        val totalUsd = selectedServices.sumOf { it.precioUsd }
        val totalBs = selectedServices.sumOf { it.precioBsEfectivo(config.tasaBcvBs) }

        val available = DateSlotUtils.isSlotAvailable(
            fecha = fecha,
            horaInicio = horaInicio,
            durationMinutes = totalDuration,
            appointments = appointmentsSnapshot,
            blocks = blocksSnapshot
        )

        if (!available) {
            val isBlocked = blocksSnapshot.any { block ->
                block.fecha == fecha &&
                    DateSlotUtils.toMinutes(horaInicio) < DateSlotUtils.toMinutes(block.horaFin) &&
                    DateSlotUtils.toMinutes(DateSlotUtils.addMinutesToTime(horaInicio, totalDuration)) >
                    DateSlotUtils.toMinutes(block.horaInicio)
            }
            val alternatives = DateSlotUtils.findNearestFreeSlots(
                preferredDate = fecha,
                durationMinutes = totalDuration,
                appointments = appointmentsSnapshot,
                blocks = blocksSnapshot,
                limit = 6
            )
            val reason = if (isBlocked) {
                "Ese horario fue suspendido por bloqueo de agenda."
            } else {
                "Ya existe otra reserva confirmada en esa hora."
            }
            return BookingResult.Conflict(reason = reason, alternatives = alternatives)
        }

        val horaFin = DateSlotUtils.addMinutesToTime(horaInicio, totalDuration)
        val newEntity = AppointmentEntity(
            clienteNombre = clienteNombre.trim(),
            clienteTelefono = clienteTelefono.trim(),
            clienteEmail = clienteEmail.trim(),
            servicioResumen = selectedServices.joinToString(" + ") { it.nombre }.ifBlank { "Corte" },
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            montoUsd = totalUsd,
            montoBs = totalBs,
            metodoPago = null,
            estado = AppointmentEntity.STATUS_PENDIENTE
        )
        val id = dao.insertAppointment(newEntity)
        var saved = newEntity.copy(id = id)

        runCatching {
            val api = supabaseApi ?: return@runCatching
            val clientId = runCatching {
                api.insertClient(
                    SupabaseClientDto(
                        nombre = saved.clienteNombre,
                        telefono = saved.clienteTelefono,
                        email = saved.clienteEmail.ifBlank { null },
                        totalCortes = 1
                    )
                ).requireBodyOrThrow("insert clientes")?.firstOrNull()?.id
            }.onFailure { err ->
                Log.w("PrimeCutsSync", "insertClient optional warning: ${err.localizedMessage}")
            }.getOrNull()

            val createdAppt = api.insertAppointment(
                SupabaseAppointmentDto(
                    clienteId = clientId,
                    barberoId = null,
                    clienteNombre = saved.clienteNombre,
                    clienteTelefono = saved.clienteTelefono,
                    servicioResumen = saved.servicioResumen,
                    fechaHoraInicio = "${saved.fecha}T${saved.horaInicio}:00Z",
                    fechaHoraFin = "${saved.fecha}T${saved.horaFin}:00Z",
                    montoUsd = saved.montoUsd,
                    montoBs = saved.montoBs,
                    metodoPago = null,
                    estado = saved.estado,
                    fiadoSaldado = false
                )
            ).requireBodyOrThrow("insert citas")?.firstOrNull()
            if (createdAppt?.id != null) {
                saved = saved.copy(remoteId = createdAppt.id)
                dao.updateAppointment(saved)
            }
        }.onFailure { err ->
            logSyncIssue("bookAppointment", err)
        }
        return BookingResult.Confirmed(saved)
    }

    suspend fun payAppointmentOneTap(
        appointment: AppointmentEntity,
        metodoPago: String
    ): String? {
        val newStatus = if (metodoPago == AppointmentEntity.PAY_FIADO) {
            AppointmentEntity.STATUS_FIADO
        } else {
            AppointmentEntity.STATUS_PAGADO
        }
        val fiadoSaldado = metodoPago != AppointmentEntity.PAY_FIADO
        val updated = appointment.copy(
            metodoPago = metodoPago,
            estado = newStatus,
            fiadoSaldado = fiadoSaldado
        )
        dao.updateAppointment(updated)

        var newTotalCuts: Int? = null
        if (newStatus == AppointmentEntity.STATUS_PAGADO) {
            val config = dao.getConfigOnce() ?: SystemConfigEntity()
            newTotalCuts = config.totalCutsHistorical + 1
            dao.upsertConfig(config.copy(totalCutsHistorical = newTotalCuts))
        }

        return runCatching {
            val api = supabaseApi ?: return null
            val rId = updated.remoteId
            if (rId != null) {
                api.patchAppointmentById(
                    idFilter = "eq.$rId",
                    body = mapOf(
                        "metodo_pago" to metodoPago,
                        "estado" to newStatus,
                        "fiado_saldado" to fiadoSaldado
                    )
                ).requireBodyOrThrow("patch citas pago")
            } else {
                val created = pushAppointmentDto(api, updated)
                if (created?.id != null) {
                    dao.updateAppointment(updated.copy(remoteId = created.id))
                }
            }
            if (newTotalCuts != null) {
                val cfg = dao.getConfigOnce() ?: SystemConfigEntity()
                api.upsertConfig(
                    SupabaseConfigDto(
                        id = 1,
                        tasaBcvBs = cfg.tasaBcvBs,
                        nombreBarberia = cfg.nombreBarberia,
                        totalCortesHistoricos = newTotalCuts
                    )
                ).requireBodyOrThrow("upsert configuracion_sistema cuts")
            }
            null
        }.onFailure { err ->
            logSyncIssue("payAppointmentOneTap", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun settleFiadoAccount(
        appointment: AppointmentEntity,
        paymentMethod: String
    ): String? {
        val updated = appointment.copy(
            metodoPago = paymentMethod,
            estado = AppointmentEntity.STATUS_PAGADO,
            fiadoSaldado = true
        )
        dao.updateAppointment(updated)
        val config = dao.getConfigOnce() ?: SystemConfigEntity()
        val newCuts = config.totalCutsHistorical + 1
        dao.upsertConfig(config.copy(totalCutsHistorical = newCuts))

        return runCatching {
            val api = supabaseApi ?: return null
            val rId = updated.remoteId
            if (rId != null) {
                api.patchAppointmentById(
                    idFilter = "eq.$rId",
                    body = mapOf(
                        "metodo_pago" to paymentMethod,
                        "estado" to AppointmentEntity.STATUS_PAGADO,
                        "fiado_saldado" to true
                    )
                ).requireBodyOrThrow("patch citas fiado")
            } else {
                val created = pushAppointmentDto(api, updated)
                if (created?.id != null) {
                    dao.updateAppointment(updated.copy(remoteId = created.id))
                }
            }
            api.upsertConfig(
                SupabaseConfigDto(
                    id = 1,
                    tasaBcvBs = config.tasaBcvBs,
                    nombreBarberia = config.nombreBarberia,
                    totalCortesHistoricos = newCuts
                )
            ).requireBodyOrThrow("upsert configuracion_sistema fiado")
            null
        }.onFailure { err ->
            logSyncIssue("settleFiadoAccount", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun cancelAppointment(appointment: AppointmentEntity): String? {
        val updated = appointment.copy(
            estado = AppointmentEntity.STATUS_CANCELADA,
            tokenReprogramacion = null
        )
        dao.updateAppointment(updated)
        return runCatching {
            val api = supabaseApi ?: return null
            val rId = updated.remoteId
            if (rId != null) {
                api.patchAppointmentById(
                    idFilter = "eq.$rId",
                    body = mapOf(
                        "estado" to AppointmentEntity.STATUS_CANCELADA,
                        "token_reprogramacion" to null
                    )
                ).requireBodyOrThrow("patch citas cancelar")
            } else {
                val created = pushAppointmentDto(api, updated)
                if (created?.id != null) {
                    dao.updateAppointment(updated.copy(remoteId = created.id))
                }
            }
            null
        }.onFailure { err ->
            logSyncIssue("cancelAppointment", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun deleteAppointment(appointment: AppointmentEntity): String? {
        dao.deleteAppointment(appointment.id)
        return runCatching {
            val api = supabaseApi ?: return null
            val rId = appointment.remoteId ?: return null
            api.deleteAppointmentById("eq.$rId").requireBodyOrThrow("delete citas")
            null
        }.onFailure { err ->
            logSyncIssue("deleteAppointment", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun triggerEmergencyBlock(
        fecha: String,
        horaInicio: String,
        horaFin: String,
        motivo: String,
        currentAppointments: List<AppointmentEntity>
    ): EmergencyBlockReport {
        val block = AgendaBlockEntity(
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            motivo = motivo.ifBlank { "Emergencia del barbero" }
        )
        val blockId = dao.insertBlock(block)
        var savedBlock = block.copy(id = blockId)

        runCatching {
            val api = supabaseApi ?: return@runCatching
            val remoteBlock = api.insertBlock(
                SupabaseBlockDto(
                    fechaInicio = "${fecha}T${horaInicio}:00Z",
                    fechaFin = "${fecha}T${horaFin}:00Z",
                    motivo = savedBlock.motivo
                )
            ).requireBodyOrThrow("insert bloqueos_agenda")?.firstOrNull()
            if (remoteBlock?.id != null) {
                savedBlock = savedBlock.copy(remoteId = remoteBlock.id)
                dao.updateBlock(savedBlock)
            }
        }.onFailure { err ->
            logSyncIssue("insertBlock", err)
        }

        val bStart = DateSlotUtils.toMinutes(horaInicio)
        val bEnd = DateSlotUtils.toMinutes(horaFin)

        val affected = currentAppointments.filter { appt ->
            appt.fecha == fecha &&
                appt.estado == AppointmentEntity.STATUS_PENDIENTE &&
                DateSlotUtils.toMinutes(appt.horaInicio) < bEnd &&
                DateSlotUtils.toMinutes(appt.horaFin) > bStart
        }

        val previews = mutableListOf<EmergencyNotificationPreview>()
        affected.forEach { appt ->
            val token = "PC-${UUID.randomUUID().toString().take(8).uppercase()}"
            val updated = appt.copy(
                estado = AppointmentEntity.STATUS_REPROGRAMAR,
                tokenReprogramacion = token
            )
            dao.updateAppointment(updated)
            val link = "https://primecuts.studio/reprogramar/$token"
            previews.add(
                EmergencyNotificationPreview(
                    clienteNombre = appt.clienteNombre,
                    clienteTelefono = appt.clienteTelefono,
                    clienteEmail = appt.clienteEmail,
                    fechaHoraAnterior = "${DateSlotUtils.formatDayLabel(appt.fecha)} • ${appt.horaInicio}",
                    token = token,
                    mensajeWhatsapp = "Hola ${appt.clienteNombre}, soy Yeremy Barber (Prime Cuts). Tu cita del ${appt.fecha} a las ${appt.horaInicio} fue afectada por: ${savedBlock.motivo}. Elige tu nuevo turno prioritario aquí: $link"
                )
            )
            runCatching {
                val api = supabaseApi ?: return@runCatching
                val rId = appt.remoteId
                if (rId != null) {
                    api.patchAppointmentById(
                        idFilter = "eq.$rId",
                        body = mapOf(
                            "estado" to AppointmentEntity.STATUS_REPROGRAMAR,
                            "token_reprogramacion" to token
                        )
                    ).requireBodyOrThrow("patch citas reprogramar")
                } else {
                    val created = pushAppointmentDto(api, updated)
                    if (created?.id != null) {
                        dao.updateAppointment(updated.copy(remoteId = created.id))
                    }
                }
            }.onFailure { err ->
                logSyncIssue("emergency appt patch", err)
            }
        }

        return EmergencyBlockReport(savedBlock, previews)
    }

    suspend fun removeBlock(blockId: Long): String? {
        val existing = dao.getBlockById(blockId)
        dao.deleteBlock(blockId)
        return runCatching {
            val api = supabaseApi ?: return null
            val rId = existing?.remoteId ?: return null
            api.deleteBlockById("eq.$rId").requireBodyOrThrow("delete bloqueos_agenda")
            null
        }.onFailure { err ->
            logSyncIssue("removeBlock", err)
        }.getOrElse { it.localizedMessage }
    }

    suspend fun getAppointmentByToken(token: String): AppointmentEntity? =
        dao.findByToken(token)

    suspend fun rescheduleWithToken(
        appointment: AppointmentEntity,
        newSlot: TimeSlotOption
    ) {
        val tokenBefore = appointment.tokenReprogramacion
        val updated = appointment.copy(
            fecha = newSlot.fecha,
            horaInicio = newSlot.horaInicio,
            horaFin = newSlot.horaFin,
            estado = AppointmentEntity.STATUS_PENDIENTE,
            tokenReprogramacion = null
        )
        dao.updateAppointment(updated)
        runCatching {
            val api = supabaseApi ?: return@runCatching
            val body = mapOf(
                "fecha_hora_inicio" to "${newSlot.fecha}T${newSlot.horaInicio}:00Z",
                "fecha_hora_fin" to "${newSlot.fecha}T${newSlot.horaFin}:00Z",
                "estado" to AppointmentEntity.STATUS_PENDIENTE,
                "token_reprogramacion" to null
            )
            if (updated.remoteId != null) {
                api.patchAppointmentById("eq.${updated.remoteId}", body).requireBodyOrThrow("patch citas token id")
            } else if (!tokenBefore.isNullOrBlank()) {
                api.patchAppointmentByToken("eq.$tokenBefore", body).requireBodyOrThrow("patch citas token")
            }
        }.onFailure { err ->
            logSyncIssue("rescheduleWithToken", err)
        }
    }

    suspend fun addTestimonial(
        nombre: String,
        calificacion: Int,
        comentario: String
    ) {
        val item = TestimonialEntity(
            clienteNombre = nombre.trim(),
            calificacion = calificacion.coerceIn(1, 5),
            comentario = comentario.trim(),
            aprobado = true,
            fechaTexto = "Hoy"
        )
        val localId = dao.insertTestimonial(item)
        runCatching {
            val api = supabaseApi ?: return@runCatching
            val created = api.insertTestimonial(
                SupabaseTestimonialDto(
                    clienteId = null,
                    clienteNombre = item.clienteNombre,
                    calificacion = item.calificacion,
                    comentario = item.comentario,
                    aprobado = true
                )
            ).requireBodyOrThrow("insert testimonios")?.firstOrNull()
            if (created?.id != null) {
                dao.insertTestimonial(item.copy(id = localId, remoteId = created.id))
            }
        }.onFailure { err ->
            logSyncIssue("addTestimonial", err)
        }
    }

    suspend fun addGalleryPhoto(titulo: String, categoria: String, imageUri: String) {
        val localItem = GalleryItemEntity(
            titulo = titulo.ifBlank { "Corte Prime Studio" },
            categoria = categoria.ifBlank { "Degradados" },
            imageUri = imageUri
        )
        val localId = dao.insertGalleryItem(localItem)
        runCatching {
            val api = supabaseApi ?: return@runCatching
            val created = api.insertGalleryItem(
                SupabaseGalleryDto(
                    titulo = localItem.titulo,
                    categoria = localItem.categoria,
                    imageUrl = imageUri
                )
            ).requireBodyOrThrow("insert galeria_cortes")?.firstOrNull()
            if (created?.id != null) {
                dao.insertGalleryItem(localItem.copy(id = localId, remoteId = created.id))
            }
        }.onFailure { err ->
            logSyncIssue("addGalleryPhoto", err)
        }
    }

    suspend fun deleteGalleryPhoto(id: Long) {
        val existing = dao.getGalleryById(id)
        dao.deleteGalleryItem(id)
        runCatching {
            val api = supabaseApi ?: return@runCatching
            val rId = existing?.remoteId ?: return@runCatching
            api.deleteGalleryById("eq.$rId").requireBodyOrThrow("delete galeria_cortes")
        }.onFailure { err ->
            logSyncIssue("deleteGalleryPhoto", err)
        }
    }
}
