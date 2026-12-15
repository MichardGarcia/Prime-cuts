package com.example.data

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
import com.example.data.remote.SupabaseNetworkClient
import com.example.data.remote.SupabasePostgrestApi
import com.example.data.remote.SupabaseServiceDto
import com.example.data.remote.SupabaseTestimonialDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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
            SupabaseNetworkClient.createApi(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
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
        val api = supabaseApi ?: return "Modo Local (Configura SUPABASE_URL y SUPABASE_ANON_KEY en Secrets)"
        return runCatching {
            val configRes = api.getConfig()
            val remoteConfig = configRes.body()?.firstOrNull()
            if (remoteConfig != null) {
                val current = dao.getConfigOnce() ?: SystemConfigEntity()
                dao.upsertConfig(
                    current.copy(
                        tasaBcvBs = remoteConfig.tasaBcvBs,
                        nombreBarberia = remoteConfig.nombreBarberia
                    )
                )
            }
            val servicesRes = api.getServices()
            val remoteServices = servicesRes.body().orEmpty()
            if (remoteServices.isNotEmpty()) {
                remoteServices.forEach { dto ->
                    dao.insertService(
                        ServiceEntity(
                            id = dto.id ?: 0L,
                            nombre = dto.nombre,
                            descripcion = dto.descripcion,
                            precioUsd = dto.precioUsd,
                            duracionMinutos = dto.duracionMinutos,
                            iconKey = inferIconKey(dto.nombre)
                        )
                    )
                }
            }
            "Sincronizado con Supabase en tiempo real"
        }.getOrElse { err ->
            "Local activo (Supabase: ${err.localizedMessage ?: "sin conexión"})"
        }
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

    suspend fun updateBcvRate(newRate: Double) {
        val current = dao.getConfigOnce() ?: SystemConfigEntity()
        val updated = current.copy(tasaBcvBs = newRate)
        dao.upsertConfig(updated)
        runCatching {
            supabaseApi?.upsertConfig(
                SupabaseConfigDto(
                    id = 1,
                    tasaBcvBs = newRate,
                    nombreBarberia = updated.nombreBarberia
                )
            )
        }
    }

    suspend fun saveService(service: ServiceEntity) {
        val tasa = dao.getConfigOnce()?.tasaBcvBs ?: 46.50
        if (service.id == 0L) {
            dao.insertService(service)
        } else {
            dao.updateService(service)
        }
        runCatching {
            supabaseApi?.insertService(
                SupabaseServiceDto(
                    id = if (service.id == 0L) null else service.id,
                    nombre = service.nombre,
                    descripcion = service.descripcion,
                    precioUsd = service.precioUsd,
                    precioBs = service.precioBsEfectivo(tasa),
                    duracionMinutos = service.duracionMinutos
                )
            )
        }
    }

    suspend fun deleteService(id: Long) {
        dao.deleteService(id)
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
            servicioResumen = selectedServices.joinToString(" + ") { it.nombre },
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            montoUsd = totalUsd,
            montoBs = totalBs,
            metodoPago = null,
            estado = AppointmentEntity.STATUS_PENDIENTE
        )
        val id = dao.insertAppointment(newEntity)
        val saved = newEntity.copy(id = id)

        runCatching {
            val api = supabaseApi ?: return@runCatching
            val clientRes = api.insertClient(
                SupabaseClientDto(
                    nombre = saved.clienteNombre,
                    telefono = saved.clienteTelefono,
                    email = saved.clienteEmail.ifBlank { null },
                    totalCortes = 1
                )
            )
            val clientId = clientRes.body()?.firstOrNull()?.id
            api.insertAppointment(
                SupabaseAppointmentDto(
                    clienteId = clientId,
                    barberoId = 1,
                    fechaHoraInicio = "${saved.fecha}T${saved.horaInicio}:00Z",
                    fechaHoraFin = "${saved.fecha}T${saved.horaFin}:00Z",
                    montoUsd = saved.montoUsd,
                    montoBs = saved.montoBs,
                    metodoPago = null,
                    estado = saved.estado
                )
            )
        }
        return BookingResult.Confirmed(saved)
    }

    suspend fun payAppointmentOneTap(
        appointment: AppointmentEntity,
        metodoPago: String
    ) {
        val newStatus = if (metodoPago == AppointmentEntity.PAY_FIADO) {
            AppointmentEntity.STATUS_FIADO
        } else {
            AppointmentEntity.STATUS_PAGADO
        }
        val updated = appointment.copy(
            metodoPago = metodoPago,
            estado = newStatus,
            fiadoSaldado = metodoPago != AppointmentEntity.PAY_FIADO
        )
        dao.updateAppointment(updated)

        if (newStatus == AppointmentEntity.STATUS_PAGADO) {
            val config = dao.getConfigOnce() ?: SystemConfigEntity()
            dao.upsertConfig(config.copy(totalCutsHistorical = config.totalCutsHistorical + 1))
        }
    }

    suspend fun settleFiadoAccount(
        appointment: AppointmentEntity,
        paymentMethod: String
    ) {
        val updated = appointment.copy(
            metodoPago = paymentMethod,
            estado = AppointmentEntity.STATUS_PAGADO,
            fiadoSaldado = true
        )
        dao.updateAppointment(updated)
        val config = dao.getConfigOnce() ?: SystemConfigEntity()
        dao.upsertConfig(config.copy(totalCutsHistorical = config.totalCutsHistorical + 1))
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
        val savedBlock = block.copy(id = blockId)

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
                supabaseApi?.patchAppointmentByToken(
                    tokenFilter = "eq.$token",
                    body = mapOf("estado" to AppointmentEntity.STATUS_REPROGRAMAR, "token_reprogramacion" to token)
                )
            }
        }

        runCatching {
            supabaseApi?.insertBlock(
                SupabaseBlockDto(
                    fechaInicio = "${fecha}T${horaInicio}:00Z",
                    fechaFin = "${fecha}T${horaFin}:00Z",
                    motivo = savedBlock.motivo
                )
            )
        }

        return EmergencyBlockReport(savedBlock, previews)
    }

    suspend fun removeBlock(blockId: Long) {
        dao.deleteBlock(blockId)
    }

    suspend fun getAppointmentByToken(token: String): AppointmentEntity? =
        dao.findByToken(token)

    suspend fun rescheduleWithToken(
        appointment: AppointmentEntity,
        newSlot: TimeSlotOption
    ) {
        val updated = appointment.copy(
            fecha = newSlot.fecha,
            horaInicio = newSlot.horaInicio,
            horaFin = newSlot.horaFin,
            estado = AppointmentEntity.STATUS_PENDIENTE,
            tokenReprogramacion = null
        )
        dao.updateAppointment(updated)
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
        dao.insertTestimonial(item)
        runCatching {
            supabaseApi?.insertTestimonial(
                SupabaseTestimonialDto(
                    clienteId = 1,
                    calificacion = item.calificacion,
                    comentario = "${item.clienteNombre}: ${item.comentario}",
                    aprobado = true
                )
            )
        }
    }

    suspend fun addGalleryPhoto(titulo: String, categoria: String, imageUri: String) {
        dao.insertGalleryItem(
            GalleryItemEntity(
                titulo = titulo.ifBlank { "Corte Prime Studio" },
                categoria = categoria.ifBlank { "Degradados" },
                imageUri = imageUri
            )
        )
    }

    suspend fun deleteGalleryPhoto(id: Long) {
        dao.deleteGalleryItem(id)
    }
}
