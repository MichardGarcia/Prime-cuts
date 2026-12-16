package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BarberRepository
import com.example.data.BookingResult
import com.example.data.DateSlotUtils
import com.example.data.EmergencyBlockReport
import com.example.data.TimeSlotOption
import com.example.data.local.AgendaBlockEntity
import com.example.data.local.AppointmentEntity
import com.example.data.local.GalleryItemEntity
import com.example.data.local.PrimeCutsDatabase
import com.example.data.local.ServiceEntity
import com.example.data.local.SystemConfigEntity
import com.example.data.local.TestimonialEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AdminTab {
    INICIO,
    SERVICIOS,
    AGENDA,
    GALERIA
}

data class DailyCashSummary(
    val totalEfectivoUsd: Double = 0.0,
    val totalPagoMovilBs: Double = 0.0,
    val totalEfectivoBs: Double = 0.0,
    val completedCutsToday: Int = 0
)

data class ConflictPopupState(
    val visible: Boolean = false,
    val title: String = "Horario no disponible",
    val message: String = "",
    val alternatives: List<TimeSlotOption> = emptyList(),
    val rescheduleTarget: AppointmentEntity? = null
)

data class PrimeCutsUiState(
    val config: SystemConfigEntity = SystemConfigEntity(),
    val services: List<ServiceEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList(),
    val blocks: List<AgendaBlockEntity> = emptyList(),
    val testimonials: List<TestimonialEntity> = emptyList(),
    val gallery: List<GalleryItemEntity> = emptyList(),
    val dailyCash: DailyCashSummary = DailyCashSummary(),
    val todayIso: String = DateSlotUtils.todayIso(),
    val supabaseStatus: String = "Verificando conexión...",
    val isSupabaseConfigured: Boolean = false
)

class PrimeCutsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = PrimeCutsDatabase.getInstance(application).barberDao()
    private val repository = BarberRepository(dao)

    private val _supabaseStatus = MutableStateFlow(
        if (repository.isSupabaseEnabled) "Conectado" else "Modo Local"
    )
    private val _todayIso = MutableStateFlow(DateSlotUtils.todayIso())

    private val _conflictPopup = MutableStateFlow(ConflictPopupState())
    val conflictPopup: StateFlow<ConflictPopupState> = _conflictPopup.asStateFlow()

    private val _emergencyReport = MutableStateFlow<EmergencyBlockReport?>(null)
    val emergencyReport: StateFlow<EmergencyBlockReport?> = _emergencyReport.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _lastBookedAppointment = MutableStateFlow<AppointmentEntity?>(null)
    val lastBookedAppointment: StateFlow<AppointmentEntity?> = _lastBookedAppointment.asStateFlow()

    val uiState: StateFlow<PrimeCutsUiState> = combine(
        repository.configFlow,
        repository.servicesFlow,
        repository.appointmentsFlow,
        repository.blocksFlow,
        repository.testimonialsFlow,
        repository.galleryFlow,
        _supabaseStatus,
        _todayIso
    ) { values ->
        val config = values[0] as SystemConfigEntity
        @Suppress("UNCHECKED_CAST")
        val services = values[1] as List<ServiceEntity>
        @Suppress("UNCHECKED_CAST")
        val appointments = values[2] as List<AppointmentEntity>
        @Suppress("UNCHECKED_CAST")
        val blocks = values[3] as List<AgendaBlockEntity>
        @Suppress("UNCHECKED_CAST")
        val testimonials = values[4] as List<TestimonialEntity>
        @Suppress("UNCHECKED_CAST")
        val gallery = values[5] as List<GalleryItemEntity>
        val syncStatus = values[6] as String
        val today = values[7] as String

        val todayPaid = appointments.filter {
            it.fecha == today && it.estado == AppointmentEntity.STATUS_PAGADO
        }

        val summary = DailyCashSummary(
            totalEfectivoUsd = todayPaid
                .filter { it.metodoPago == AppointmentEntity.PAY_EFECTIVO_USD }
                .sumOf { it.montoUsd },
            totalPagoMovilBs = todayPaid
                .filter { it.metodoPago == AppointmentEntity.PAY_PAGO_MOVIL }
                .sumOf { it.montoBs },
            totalEfectivoBs = todayPaid
                .filter { it.metodoPago == AppointmentEntity.PAY_EFECTIVO_BS }
                .sumOf { it.montoBs },
            completedCutsToday = todayPaid.size
        )

        PrimeCutsUiState(
            config = config,
            services = services,
            appointments = appointments,
            blocks = blocks,
            testimonials = testimonials,
            gallery = gallery,
            dailyCash = summary,
            todayIso = today,
            supabaseStatus = syncStatus,
            isSupabaseConfigured = repository.isSupabaseEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrimeCutsUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _todayIso.value = DateSlotUtils.todayIso()
            var lastStatus = repository.syncWithSupabase()
            _supabaseStatus.value = lastStatus
            while (isActive) {
                val waitMs = when {
                    !repository.isSupabaseEnabled -> 30_000L
                    lastStatus == "Sincronizado" -> 10_000L
                    else -> 60_000L
                }
                delay(waitMs)
                val currentToday = DateSlotUtils.todayIso()
                if (_todayIso.value != currentToday) {
                    _todayIso.value = currentToday
                }
                if (repository.isSupabaseEnabled) {
                    lastStatus = repository.syncWithSupabase()
                    _supabaseStatus.value = lastStatus
                }
            }
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearLastBooked() {
        _lastBookedAppointment.value = null
    }

    fun dismissConflictPopup() {
        _conflictPopup.value = ConflictPopupState()
    }

    fun dismissEmergencyReport() {
        _emergencyReport.value = null
    }

    fun syncSupabaseNow() {
        viewModelScope.launch {
            _supabaseStatus.value = "Actualizando..."
            val status = repository.syncWithSupabase()
            _supabaseStatus.value = status
            _toastMessage.value = "Agenda y precios actualizados."
        }
    }

    fun refreshQuietly() {
        if (!repository.isSupabaseEnabled) return
        viewModelScope.launch {
            _supabaseStatus.value = repository.syncWithSupabase()
        }
    }

    fun submitBooking(
        clienteNombre: String,
        clienteTelefono: String,
        clienteEmail: String,
        selectedServices: List<ServiceEntity>,
        fecha: String,
        horaInicio: String
    ) {
        if (clienteNombre.isBlank() || clienteTelefono.isBlank()) {
            _toastMessage.value = "Ingresa tu nombre y teléfono para reservar."
            return
        }
        if (selectedServices.isEmpty()) {
            _toastMessage.value = "Selecciona al menos un servicio."
            return
        }
        viewModelScope.launch {
            val snapshot = uiState.value
            when (
                val result = repository.bookAppointment(
                    clienteNombre = clienteNombre,
                    clienteTelefono = clienteTelefono,
                    clienteEmail = clienteEmail,
                    selectedServices = selectedServices,
                    fecha = fecha,
                    horaInicio = horaInicio,
                    appointmentsSnapshot = snapshot.appointments,
                    blocksSnapshot = snapshot.blocks
                )
            ) {
                is BookingResult.Confirmed -> {
                    _lastBookedAppointment.value = result.appointment
                    _toastMessage.value = "¡Cita confirmada para ${result.appointment.horaInicio}!"
                }
                is BookingResult.Conflict -> {
                    _conflictPopup.value = ConflictPopupState(
                        visible = true,
                        title = "Horario no disponible",
                        message = result.reason,
                        alternatives = result.alternatives,
                        rescheduleTarget = null
                    )
                }
            }
        }
    }

    fun bookAlternativeSlot(
        slot: TimeSlotOption,
        clienteNombre: String,
        clienteTelefono: String,
        clienteEmail: String,
        selectedServices: List<ServiceEntity>
    ) {
        val target = _conflictPopup.value.rescheduleTarget
        if (target != null) {
            viewModelScope.launch {
                repository.rescheduleWithToken(target, slot)
                _conflictPopup.value = ConflictPopupState()
                _lastBookedAppointment.value = target.copy(
                    fecha = slot.fecha,
                    horaInicio = slot.horaInicio,
                    horaFin = slot.horaFin,
                    estado = AppointmentEntity.STATUS_PENDIENTE
                )
                _toastMessage.value = "¡Turno reprogramado con prioridad para ${slot.fechaEtiqueta} ${slot.horaInicio}!"
            }
        } else {
            _conflictPopup.value = ConflictPopupState()
            submitBooking(
                clienteNombre = clienteNombre,
                clienteTelefono = clienteTelefono,
                clienteEmail = clienteEmail,
                selectedServices = selectedServices,
                fecha = slot.fecha,
                horaInicio = slot.horaInicio
            )
        }
    }

    fun rescheduleAppointmentByToken(token: String, slot: TimeSlotOption) {
        viewModelScope.launch {
            val target = repository.getAppointmentByToken(token)
                ?: uiState.value.appointments.firstOrNull { it.tokenReprogramacion == token }
            if (target != null) {
                repository.rescheduleWithToken(target, slot)
                _toastMessage.value = "¡Turno reprogramado con prioridad para ${slot.fechaEtiqueta} ${slot.horaInicio}!"
            }
        }
    }

    fun openRescheduleTokenLink(token: String) {
        viewModelScope.launch {
            val appt = repository.getAppointmentByToken(token)
            val snapshot = uiState.value
            if (appt == null) {
                _toastMessage.value = "Enlace de reprogramación inválido o ya utilizado."
                return@launch
            }
            val duration = (DateSlotUtils.toMinutes(appt.horaFin) - DateSlotUtils.toMinutes(appt.horaInicio))
                .coerceAtLeast(30)
            val freeSlots = DateSlotUtils.findNearestFreeSlots(
                preferredDate = appt.fecha,
                durationMinutes = duration,
                appointments = snapshot.appointments,
                blocks = snapshot.blocks,
                limit = 6,
                ignoreAppointmentId = appt.id
            )
            _conflictPopup.value = ConflictPopupState(
                visible = true,
                title = "Reprogramación Prioritaria",
                message = "Hola ${appt.clienteNombre}, elige en 1 clic tu nuevo horario disponible sin perder prioridad:",
                alternatives = freeSlots,
                rescheduleTarget = appt
            )
        }
    }

    fun payAppointmentOneTap(appointment: AppointmentEntity, metodoPago: String) {
        viewModelScope.launch {
            repository.payAppointmentOneTap(appointment, metodoPago)
            _toastMessage.value = if (metodoPago == AppointmentEntity.PAY_FIADO) {
                "Registrado en Cuentas por Cobrar (Fiado)."
            } else {
                "Cobro registrado • Caja actualizada."
            }
        }
    }

    fun settleFiado(appointment: AppointmentEntity, paymentMethod: String) {
        viewModelScope.launch {
            repository.settleFiadoAccount(appointment, paymentMethod)
            _toastMessage.value = "Cuenta de ${appointment.clienteNombre} saldada."
        }
    }

    fun cancelAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.cancelAppointment(appointment)
            _toastMessage.value = "Cita de ${appointment.clienteNombre} cancelada. Horario liberado."
        }
    }

    fun deleteAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
            _toastMessage.value = "Cita de ${appointment.clienteNombre} eliminada."
        }
    }

    fun updateBcvRate(rateText: String) {
        val parsed = rateText.replace(",", ".").toDoubleOrNull()
        if (parsed == null || parsed <= 0.0) {
            _toastMessage.value = "Ingresa una tasa válida en Bs/$."
            return
        }
        viewModelScope.launch {
            repository.updateBcvRate(parsed)
            _toastMessage.value = "Tasa BCV actualizada a Bs. ${String.format("%.2f", parsed)}"
        }
    }

    fun saveService(service: ServiceEntity) {
        viewModelScope.launch {
            repository.saveService(service)
            _toastMessage.value = "Servicio guardado correctamente."
        }
    }

    fun deleteService(id: Long) {
        viewModelScope.launch {
            repository.deleteService(id)
            _toastMessage.value = "Servicio eliminado."
        }
    }

    fun createEmergencyBlock(
        fecha: String,
        horaInicio: String,
        horaFin: String,
        motivo: String
    ) {
        viewModelScope.launch {
            val report = repository.triggerEmergencyBlock(
                fecha = fecha,
                horaInicio = horaInicio,
                horaFin = horaFin,
                motivo = motivo,
                currentAppointments = uiState.value.appointments
            )
            _emergencyReport.value = report
        }
    }

    fun removeBlock(id: Long) {
        viewModelScope.launch {
            repository.removeBlock(id)
            _toastMessage.value = "Bloqueo de agenda eliminado."
        }
    }

    fun submitTestimonial(nombre: String, calificacion: Int, comentario: String) {
        if (nombre.isBlank() || comentario.isBlank()) {
            _toastMessage.value = "Completa tu nombre y reseña."
            return
        }
        viewModelScope.launch {
            repository.addTestimonial(nombre, calificacion, comentario)
            _toastMessage.value = "¡Gracias por tu reseña para Yeremy Barber!"
        }
    }

    fun addGalleryPhoto(titulo: String, categoria: String, imageUri: String) {
        viewModelScope.launch {
            repository.addGalleryPhoto(titulo, categoria, imageUri)
            _toastMessage.value = "Foto añadida a la galería."
        }
    }

    fun deleteGalleryPhoto(id: Long) {
        viewModelScope.launch {
            repository.deleteGalleryPhoto(id)
            _toastMessage.value = "Foto eliminada de la galería."
        }
    }
}
