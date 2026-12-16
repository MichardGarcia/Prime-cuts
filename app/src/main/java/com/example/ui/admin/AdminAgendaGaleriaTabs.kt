package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DateSlotUtils
import com.example.data.EmergencyBlockReport
import com.example.data.local.AppointmentEntity
import com.example.ui.PrimeCutsUiState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.components.GalleryPhotoRender
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.luxuryTextFieldColors
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertSoft
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.EmeraldPaidSoft
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberSoft
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAgendaTab(
    state: PrimeCutsUiState,
    emergencyReport: EmergencyBlockReport?,
    viewModel: PrimeCutsViewModel,
    onSimulateClientTokenLink: (String) -> Unit
) {
    val nowCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }
    var selectedDate by remember { mutableStateOf(state.todayIso) }
    var showEmergencyModal by remember { mutableStateOf(false) }
    var cancelTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<AppointmentEntity?>(null) }

    val monthCells = remember(currentYear, currentMonth) {
        DateSlotUtils.monthDaysForCalendar(currentYear, currentMonth)
    }
    val monthTitle = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale("es", "VE"))
            .format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }

    val dayAppointments = state.appointments.filter { it.fecha == selectedDate }
    val dayBlocks = state.blocks.filter { it.fecha == selectedDate }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Emergency Critical Action Button
        item {
            Button(
                onClick = { showEmergencyModal = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAlert,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("emergency_block_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Bloqueo por Emergencia"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BLOQUEO POR EMERGENCIA",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Monthly Calendar Grid
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalCard,
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = {
                            if (currentMonth == 0) {
                                currentMonth = 11
                                currentYear -= 1
                            } else {
                                currentMonth -= 1
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = "Mes anterior",
                                tint = LuxuryGold
                            )
                        }
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        IconButton(onClick = {
                            if (currentMonth == 11) {
                                currentMonth = 0
                                currentYear += 1
                            } else {
                                currentMonth += 1
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Mes siguiente",
                                tint = LuxuryGold
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("L", "M", "M", "J", "V", "S", "D").forEach { wd ->
                            Text(
                                text = wd,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralLightGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    monthCells.chunked(7).forEach { week ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            for (i in 0 until 7) {
                                val cellDate = week.getOrNull(i)
                                if (cellDate == null) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val isSelected = cellDate == selectedDate
                                    val hasAppts = state.appointments.any {
                                        it.fecha == cellDate && it.estado != AppointmentEntity.STATUS_CANCELADA
                                    }
                                    val hasBlock = state.blocks.any { it.fecha == cellDate }
                                    val dayNumber = cellDate.takeLast(2).trimStart('0')

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            isSelected -> LuxuryGold
                                            hasBlock -> CrimsonAlertSoft
                                            else -> CharcoalElevated
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) LuxuryGold else CharcoalBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable { selectedDate = cellDate }
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayNumber,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                color = if (isSelected) ObsidianBlack else PureWhite
                                            )
                                            if (hasAppts || hasBlock) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                isSelected -> ObsidianBlack
                                                                hasBlock -> CrimsonAlert
                                                                else -> LuxuryGold
                                                            }
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Day Blocks
        if (dayBlocks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "BLOQUEOS ACTIVOS EN ${DateSlotUtils.formatDayLabel(selectedDate).uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonAlert
                    )
                    dayBlocks.forEach { block ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonAlertSoft,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${block.horaInicio} - ${block.horaFin} • ${block.motivo}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Cerrado en el portal público",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CrimsonAlert
                                    )
                                }
                                IconButton(onClick = { viewModel.removeBlock(block.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Quitar bloqueo",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Day Appointments
        item {
            SectionHeading(
                eyebrow = "Detalle del Día",
                title = DateSlotUtils.formatDayLabel(selectedDate),
                subtitle = "${dayAppointments.size} cita(s) programada(s)"
            )
        }

        if (dayAppointments.isEmpty()) {
            item {
                EmptyAdminCard(
                    icon = Icons.Filled.Block,
                    message = "Agenda libre en esta fecha."
                )
            }
        } else {
            items(dayAppointments, key = { "agenda_${it.id}" }) { appt ->
                val isPaid = appt.estado == AppointmentEntity.STATUS_PAGADO
                val isCancelled = appt.estado == AppointmentEntity.STATUS_CANCELADA
                val isReprogram = appt.estado == AppointmentEntity.STATUS_REPROGRAMAR
                val isFiado = appt.estado == AppointmentEntity.STATUS_FIADO

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalCard,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${appt.horaInicio} - ${appt.horaFin}  •  ${appt.clienteNombre}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                label = when {
                                    isCancelled -> "Cancelada"
                                    isPaid -> "Pagado"
                                    isFiado -> "Fiado"
                                    isReprogram -> "Reprogramar"
                                    else -> "Pendiente"
                                },
                                textColor = when {
                                    isReprogram || isCancelled -> CrimsonAlert
                                    isPaid -> EmeraldPaid
                                    isFiado -> PendingAmber
                                    else -> LuxuryGold
                                },
                                backgroundColor = when {
                                    isReprogram || isCancelled -> CrimsonAlertSoft
                                    isPaid -> EmeraldPaidSoft
                                    isFiado -> PendingAmberSoft
                                    else -> CharcoalElevated
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${appt.servicioResumen} • Tel: ${appt.clienteTelefono}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralLightGray
                        )
                        if (!appt.tokenReprogramacion.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onSimulateClientTokenLink(appt.tokenReprogramacion) },
                                border = BorderStroke(1.dp, LuxuryGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Abrir enlace cliente (${appt.tokenReprogramacion})",
                                    color = LuxuryGold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!isPaid && !isCancelled) {
                                OutlinedButton(
                                    onClick = { cancelTarget = appt },
                                    border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("agenda_cancel_appt_btn_${appt.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = null,
                                        tint = PendingAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cancelar cita", color = PendingAmber, fontSize = 12.sp)
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            OutlinedButton(
                                onClick = { deleteTarget = appt },
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("agenda_delete_appt_btn_${appt.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Eliminar cita",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Eliminar", color = CrimsonAlert, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmergencyModal) {
        EmergencyBlockModal(
            initialDate = selectedDate,
            onConfirmBlock = { fecha, inicio, fin, motivo ->
                viewModel.createEmergencyBlock(fecha, inicio, fin, motivo)
                showEmergencyModal = false
            },
            onDismiss = { showEmergencyModal = false }
        )
    }

    emergencyReport?.let { report ->
        EmergencyDispatchReportDialog(
            report = report,
            onOpenTokenLink = { token ->
                viewModel.dismissEmergencyReport()
                onSimulateClientTokenLink(token)
            },
            onDismiss = { viewModel.dismissEmergencyReport() }
        )
    }

    cancelTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            containerColor = CharcoalCard,
            title = { Text("Cancelar cita", color = PureWhite) },
            text = {
                Text(
                    "¿Deseas cancelar la cita de ${target.clienteNombre} (${target.horaInicio})? El horario quedará libre para otro cliente.",
                    color = NeutralLightGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelAppointment(target)
                        cancelTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PendingAmber,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("agenda_confirm_cancel_appt_btn")
                ) {
                    Text("Cancelar cita", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) {
                    Text("Volver", color = PureWhite)
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = CharcoalCard,
            title = { Text("Eliminar cita", color = CrimsonAlert) },
            text = {
                Text(
                    "¿Eliminar permanentemente la cita de ${target.clienteNombre} (${target.horaInicio})?",
                    color = NeutralLightGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAppointment(target)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier.testTag("agenda_confirm_delete_appt_btn")
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Volver", color = PureWhite)
                }
            }
        )
    }
}

@Composable
private fun EmergencyBlockModal(
    initialDate: String,
    onConfirmBlock: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var fullDay by remember { mutableStateOf(false) }
    var horaInicio by remember { mutableStateOf("14:00") }
    var horaFin by remember { mutableStateOf("18:00") }
    var motivo by remember { mutableStateOf("Emergencia familiar / Imprevisto") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CharcoalCard,
            border = BorderStroke(1.5.dp, CrimsonAlert),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("emergency_block_dialog")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Suspender Horario por Emergencia",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrimsonAlert
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Fecha: ${DateSlotUtils.formatDayLabel(initialDate)}. Se cerrará la web de clientes y se enviará enlace de reprogramación prioritaria a los turnos afectados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralLightGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { fullDay = !fullDay }
                ) {
                    Checkbox(
                        checked = fullDay,
                        onCheckedChange = { fullDay = it },
                        colors = CheckboxDefaults.colors(checkedColor = CrimsonAlert)
                    )
                    Text(
                        text = "Bloquear todo el día (00:00 - 23:59)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                }
                if (!fullDay) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = horaInicio,
                            onValueChange = { horaInicio = it },
                            label = { Text("Desde (HH:mm)") },
                            singleLine = true,
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = horaFin,
                            onValueChange = { horaFin = it },
                            label = { Text("Hasta (HH:mm)") },
                            singleLine = true,
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo del bloqueo") },
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CharcoalBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", color = PureWhite)
                    }
                    Button(
                        onClick = {
                            onConfirmBlock(
                                initialDate,
                                if (fullDay) "00:00" else horaInicio,
                                if (fullDay) "23:59" else horaFin,
                                motivo
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAlert,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_emergency_block")
                    ) {
                        Text("Activar Bloqueo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyDispatchReportDialog(
    report: EmergencyBlockReport,
    onOpenTokenLink: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CharcoalCard,
            border = BorderStroke(1.5.dp, LuxuryGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = LuxuryGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bloqueo Activado",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Citas afectadas notificadas vía WhatsApp Meta API / Email: ${report.affectedNotifications.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralLightGray
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (report.affectedNotifications.isEmpty()) {
                    Text(
                        text = "Ninguna cita pendiente chocaba con este rango. El horario quedó cerrado en el portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPaid
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        report.affectedNotifications.forEach { notif ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CharcoalElevated,
                                border = BorderStroke(1.dp, CharcoalBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${notif.clienteNombre} (${notif.fechaHoraAnterior})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = notif.mensajeWhatsapp,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = NeutralLightGray
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { onOpenTokenLink(notif.token) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = LuxuryGold,
                                            contentColor = ObsidianBlack
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("simulate_reschedule_link_${notif.token}")
                                    ) {
                                        Text(
                                            text = "Probar Enlace Cliente (${notif.token})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Entendido", color = PureWhite)
                }
            }
        }
    }
}

@Composable
fun AdminGaleriaTab(
    state: PrimeCutsUiState,
    viewModel: PrimeCutsViewModel
) {
    var pendingTitle by remember { mutableStateOf("") }
    var pendingCategory by remember { mutableStateOf("Degradados") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.addGalleryPhoto(
                    titulo = pendingTitle.ifBlank { "Corte Studio Yeremy" },
                    categoria = pendingCategory.ifBlank { "Degradados" },
                    imageUri = uri.toString()
                )
                pendingTitle = ""
            }
        }
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalCard,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeading(
                        eyebrow = "Portafolio Móvil",
                        title = "Subir Foto de Corte",
                        subtitle = "Las fotos nuevas aparecen al instante en la galería pública"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pendingTitle,
                        onValueChange = { pendingTitle = it },
                        label = { Text("Título del corte (ej. Mid Fade Navaja)") },
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pendingCategory,
                        onValueChange = { pendingCategory = it },
                        label = { Text("Categoría (Degradados, Barba, Diseños)") },
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pick_gallery_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Seleccionar foto del teléfono"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Elegir Foto desde el Teléfono", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(state.gallery, key = { "adm_gal_${it.id}" }) { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CharcoalCard,
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp)
                ) {
                    GalleryPhotoRender(
                        item = item,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.categoria.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGold
                        )
                        Text(
                            text = item.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                    IconButton(
                        onClick = { viewModel.deleteGalleryPhoto(item.id) },
                        modifier = Modifier.testTag("delete_gallery_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Eliminar foto",
                            tint = CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}
