package com.example.data

import com.example.data.local.AgendaBlockEntity
import com.example.data.local.AppointmentEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class TimeSlotOption(
    val fecha: String, // yyyy-MM-dd
    val fechaEtiqueta: String, // e.g. "Hoy • 15 Dic"
    val horaInicio: String, // HH:mm
    val horaFin: String // HH:mm
)

object DateSlotUtils {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDayFormat = SimpleDateFormat("EEE d MMM", Locale("es", "VE"))

    val standardSlots: List<String> = listOf(
        "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
        "12:00", "13:00", "13:30", "14:00", "14:30", "15:00",
        "15:30", "16:00", "16:30", "17:00", "17:30", "18:00",
        "18:30", "19:00", "19:30"
    )

    fun todayIso(): String = isoFormat.format(Calendar.getInstance().time)

    fun addDaysIso(baseIso: String, offsetDays: Int): String {
        val cal = Calendar.getInstance()
        val parsed = runCatching { isoFormat.parse(baseIso) }.getOrNull()
        if (parsed != null) cal.time = parsed
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return isoFormat.format(cal.time)
    }

    fun formatDayLabel(fechaIso: String): String {
        val today = todayIso()
        val tomorrow = addDaysIso(today, 1)
        val parsed = runCatching { isoFormat.parse(fechaIso) }.getOrNull() ?: return fechaIso
        val pretty = displayDayFormat.format(parsed).replaceFirstChar { it.uppercase() }
        return when (fechaIso) {
            today -> "Hoy • $pretty"
            tomorrow -> "Mañana • $pretty"
            else -> pretty
        }
    }

    fun upcomingDays(count: Int = 10): List<String> {
        val today = todayIso()
        return (0 until count).map { addDaysIso(today, it) }
    }

    fun monthDaysForCalendar(year: Int, monthZeroBased: Int): List<String?> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        val leadingEmpty = (firstDayOfWeek + 5) % 7 // Mon=0..Sun=6
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = MutableList<String?>(leadingEmpty) { null }
        for (day in 1..maxDay) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            cells.add(isoFormat.format(cal.time))
        }
        return cells
    }

    fun toMinutes(hhmm: String): Int {
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    fun addMinutesToTime(hhmm: String, durationMinutes: Int): String {
        val total = toMinutes(hhmm) + durationMinutes
        val h = (total / 60).coerceIn(0, 23)
        val m = total % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun isSlotAvailable(
        fecha: String,
        horaInicio: String,
        durationMinutes: Int,
        appointments: List<AppointmentEntity>,
        blocks: List<AgendaBlockEntity>,
        ignoreAppointmentId: Long? = null
    ): Boolean {
        val reqStart = toMinutes(horaInicio)
        val reqEnd = reqStart + durationMinutes.coerceAtLeast(15)

        val blocked = blocks.any { block ->
            if (block.fecha != fecha) return@any false
            val bStart = toMinutes(block.horaInicio)
            val bEnd = toMinutes(block.horaFin)
            reqStart < bEnd && reqEnd > bStart
        }
        if (blocked) return false

        val conflict = appointments.any { appt ->
            if (appt.id == ignoreAppointmentId) return@any false
            if (appt.fecha != fecha) return@any false
            if (appt.estado == AppointmentEntity.STATUS_REPROGRAMAR ||
                appt.estado == AppointmentEntity.STATUS_CANCELADA
            ) {
                return@any false
            }
            val aStart = toMinutes(appt.horaInicio)
            val aEnd = toMinutes(appt.horaFin)
            reqStart < aEnd && reqEnd > aStart
        }
        return !conflict
    }

    fun findNearestFreeSlots(
        preferredDate: String,
        durationMinutes: Int,
        appointments: List<AppointmentEntity>,
        blocks: List<AgendaBlockEntity>,
        limit: Int = 6,
        ignoreAppointmentId: Long? = null
    ): List<TimeSlotOption> {
        val results = mutableListOf<TimeSlotOption>()
        val daysToScan = (0..14).map { addDaysIso(preferredDate, it) }
        for (day in daysToScan) {
            for (slot in standardSlots) {
                if (isSlotAvailable(day, slot, durationMinutes, appointments, blocks, ignoreAppointmentId)) {
                    results.add(
                        TimeSlotOption(
                            fecha = day,
                            fechaEtiqueta = formatDayLabel(day),
                            horaInicio = slot,
                            horaFin = addMinutesToTime(slot, durationMinutes)
                        )
                    )
                    if (results.size >= limit) return results
                }
            }
        }
        return results
    }
}
