package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "configuracion_sistema")
data class SystemConfigEntity(
    @PrimaryKey val id: Int = 1,
    val tasaBcvBs: Double = 46.50,
    val nombreBarberia: String = "Prime Cuts Barber Studio",
    val barberName: String = "Yeremy Barber",
    val barberPhone: String = "0412 105 9594",
    val totalCutsHistorical: Int = 1842
)

@Entity(tableName = "servicios")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val nombre: String,
    val descripcion: String,
    val precioUsd: Double,
    val precioBsManual: Double? = null,
    val duracionMinutos: Int,
    val iconKey: String = "cut"
) {
    fun precioBsEfectivo(tasaBcv: Double): Double = precioBsManual ?: (precioUsd * tasaBcv)
}

@Entity(tableName = "citas")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val clienteNombre: String,
    val clienteTelefono: String,
    val clienteEmail: String = "",
    val servicioResumen: String,
    val fecha: String, // yyyy-MM-dd
    val horaInicio: String, // HH:mm
    val horaFin: String, // HH:mm
    val montoUsd: Double,
    val montoBs: Double,
    val metodoPago: String? = null, // EFECTIVO_USD, PAGO_MOVIL, EFECTIVO_BS, FIADO
    val estado: String = STATUS_PENDIENTE,
    val tokenReprogramacion: String? = null,
    val fiadoSaldado: Boolean = false,
    val createdAtEpoch: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDIENTE = "PENDIENTE"
        const val STATUS_PAGADO = "PAGADO"
        const val STATUS_FIADO = "FIADO"
        const val STATUS_REPROGRAMAR = "REPROGRAMAR"
        const val STATUS_CANCELADA = "CANCELADA"

        const val PAY_EFECTIVO_USD = "EFECTIVO_USD"
        const val PAY_PAGO_MOVIL = "PAGO_MOVIL"
        const val PAY_EFECTIVO_BS = "EFECTIVO_BS"
        const val PAY_FIADO = "FIADO"
    }
}

@Entity(tableName = "bloqueos_agenda")
data class AgendaBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val fecha: String, // yyyy-MM-dd
    val horaInicio: String, // HH:mm
    val horaFin: String, // HH:mm
    val motivo: String,
    val createdAtEpoch: Long = System.currentTimeMillis()
)

@Entity(tableName = "testimonios")
data class TestimonialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val clienteNombre: String,
    val calificacion: Int,
    val comentario: String,
    val aprobado: Boolean = true,
    val fechaTexto: String = "Reciente"
)

@Entity(tableName = "galeria_cortes")
data class GalleryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val titulo: String,
    val categoria: String,
    val drawableKey: String? = null,
    val imageUri: String? = null,
    val createdAtEpoch: Long = System.currentTimeMillis()
)
