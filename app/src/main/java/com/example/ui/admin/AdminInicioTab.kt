package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DateSlotUtils
import com.example.data.local.AppointmentEntity
import com.example.ui.PrimeCutsUiState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.formatBs
import com.example.ui.components.formatUsd
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertSoft
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.EmeraldPaidSoft
import com.example.ui.theme.LuxuryAmber
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldSoft
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberSoft
import com.example.ui.theme.PureWhite

@Composable
fun AdminInicioTab(
    state: PrimeCutsUiState,
    viewModel: PrimeCutsViewModel
) {
    val today = state.todayIso
    val todayLabel = remember(today) { DateSlotUtils.formatDayLabel(today) }
    val todayAppointments = state.appointments.filter { it.fecha == today }
    val fiadoList = state.appointments.filter {
        it.estado == AppointmentEntity.STATUS_FIADO && !it.fiadoSaldado
    }

    var checkoutTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var settleTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var cancelTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<AppointmentEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Live Daily Cash Counters (filtered strictly for today)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading(
                    eyebrow = "Recogido Hoy • $todayLabel",
                    title = "Resumen de Caja de Hoy",
                    subtitle = "Tasa BCV: ${formatBs(state.config.tasaBcvBs)} • Cortes hoy: ${state.dailyCash.completedCutsToday}"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CashCounterCard(
                        title = "Efectivo USD (Hoy)",
                        amount = formatUsd(state.dailyCash.totalEfectivoUsd),
                        accent = EmeraldPaid,
                        modifier = Modifier.weight(1f)
                    )
                    CashCounterCard(
                        title = "Pago Móvil (Hoy)",
                        amount = formatBs(state.dailyCash.totalPagoMovilBs),
                        accent = LuxuryGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CashCounterCard(
                        title = "Efectivo Bs (Hoy)",
                        amount = formatBs(state.dailyCash.totalEfectivoBs),
                        accent = LuxuryAmber,
                        modifier = Modifier.weight(1f)
                    )
                    CashCounterCard(
                        title = "Cortes Hoy",
                        amount = "${state.dailyCash.completedCutsToday}",
                        accent = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Today's Appointments ONLY (tomorrow's show tomorrow)
        item {
            SectionHeading(
                eyebrow = "Solo Citas de Hoy",
                title = "Citas de Hoy (${todayAppointments.size})",
                subtitle = "$todayLabel • Toca [Pendiente] para cobrar, o cancela/elimina si el cliente no asiste"
            )
        }

        if (todayAppointments.isEmpty()) {
            item {
                EmptyAdminCard(
                    icon = Icons.Filled.ContentCut,
                    message = "No hay citas programadas para hoy ($todayLabel)."
                )
            }
        } else {
            items(todayAppointments, key = { it.id }) { appt ->
                AppointmentCheckoutCard(
                    appointment = appt,
                    onTapStatus = {
                        if (appt.estado == AppointmentEntity.STATUS_PENDIENTE) {
                            checkoutTarget = appt
                        }
                    },
                    onCancelClick = { cancelTarget = appt },
                    onDeleteClick = { deleteTarget = appt }
                )
            }
        }

        // Fiado / Cuentas por Cobrar Module
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeading(
                eyebrow = "Cuentas de Confianza",
                title = "Fiado / Por Cobrar (${fiadoList.size})",
                subtitle = "Salda las cuentas pendientes cuando el cliente realice el pago"
            )
        }

        if (fiadoList.isEmpty()) {
            item {
                EmptyAdminCard(
                    icon = Icons.Filled.AccountBalanceWallet,
                    message = "Sin cuentas pendientes por cobrar. ¡Caja al día!"
                )
            }
        } else {
            items(fiadoList, key = { "fiado_${it.id}" }) { fiado ->
                FiadoAccountCard(
                    appointment = fiado,
                    onSettleClick = { settleTarget = fiado }
                )
            }
        }
    }

    // One-Tap Payment Modal
    checkoutTarget?.let { target ->
        OneTapPaymentDialog(
            title = "Cobro Rápido • ${target.clienteNombre}",
            amountUsd = target.montoUsd,
            amountBs = target.montoBs,
            includeFiado = true,
            onSelectMethod = { method ->
                viewModel.payAppointmentOneTap(target, method)
                checkoutTarget = null
            },
            onDismiss = { checkoutTarget = null }
        )
    }

    // Settle Fiado Modal
    settleTarget?.let { target ->
        OneTapPaymentDialog(
            title = "Saldar Cuenta • ${target.clienteNombre}",
            amountUsd = target.montoUsd,
            amountBs = target.montoBs,
            includeFiado = false,
            onSelectMethod = { method ->
                viewModel.settleFiado(target, method)
                settleTarget = null
            },
            onDismiss = { settleTarget = null }
        )
    }

    // Confirm Cancel Appointment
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
                    modifier = Modifier.testTag("confirm_cancel_appt_btn")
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

    // Confirm Delete Appointment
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
                    modifier = Modifier.testTag("confirm_delete_appt_btn")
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
private fun CashCounterCard(
    title: String,
    amount: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CharcoalCard,
        border = BorderStroke(1.dp, CharcoalBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = NeutralLightGray
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}

@Composable
private fun AppointmentCheckoutCard(
    appointment: AppointmentEntity,
    onTapStatus: () -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isPaid = appointment.estado == AppointmentEntity.STATUS_PAGADO
    val isFiado = appointment.estado == AppointmentEntity.STATUS_FIADO
    val isReprogram = appointment.estado == AppointmentEntity.STATUS_REPROGRAMAR
    val isCancelled = appointment.estado == AppointmentEntity.STATUS_CANCELADA

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CharcoalCard,
        border = BorderStroke(
            1.dp,
            when {
                isPaid -> EmeraldPaid.copy(alpha = 0.55f)
                isReprogram || isCancelled -> CrimsonAlert.copy(alpha = 0.55f)
                else -> CharcoalBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_appt_card_${appointment.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${appointment.horaInicio} - ${appointment.horaFin}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = LuxuryGold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = appointment.clienteNombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = appointment.servicioResumen,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralLightGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = formatUsd(appointment.montoUsd),
                            style = MaterialTheme.typography.labelLarge,
                            color = LuxuryGold
                        )
                        Text(
                            text = formatBs(appointment.montoBs),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                when {
                    isPaid -> {
                        Column(horizontalAlignment = Alignment.End) {
                            StatusPill(
                                label = "✓ Pagado",
                                textColor = EmeraldPaid,
                                backgroundColor = EmeraldPaidSoft
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = paymentMethodLabel(appointment.metodoPago),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = NeutralLightGray
                            )
                        }
                    }
                    isFiado -> {
                        StatusPill(
                            label = "Fiado",
                            textColor = PendingAmber,
                            backgroundColor = PendingAmberSoft
                        )
                    }
                    isReprogram -> {
                        StatusPill(
                            label = "Reprogramar",
                            textColor = CrimsonAlert,
                            backgroundColor = CrimsonAlertSoft
                        )
                    }
                    isCancelled -> {
                        StatusPill(
                            label = "Cancelada",
                            textColor = CrimsonAlert,
                            backgroundColor = CrimsonAlertSoft
                        )
                    }
                    else -> {
                        Button(
                            onClick = onTapStatus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PendingAmber,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("one_tap_pay_btn_${appointment.id}")
                        ) {
                            Text(
                                text = "Pendiente",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                            )
                        }
                    }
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
                        onClick = onCancelClick,
                        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_appt_btn_${appointment.id}")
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
                    onClick = onDeleteClick,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("delete_appt_btn_${appointment.id}")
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

@Composable
private fun FiadoAccountCard(
    appointment: AppointmentEntity,
    onSettleClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CharcoalCard,
        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appointment.clienteNombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Text(
                    text = "${appointment.servicioResumen} • ${appointment.clienteTelefono}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralLightGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${formatUsd(appointment.montoUsd)}  /  ${formatBs(appointment.montoBs)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = PendingAmber
                )
            }

            Button(
                onClick = onSettleClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPaid,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("settle_fiado_btn_${appointment.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Saldar Cuenta", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OneTapPaymentDialog(
    title: String,
    amountUsd: Double,
    amountBs: Double,
    includeFiado: Boolean,
    onSelectMethod: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CharcoalCard,
            border = BorderStroke(1.5.dp, LuxuryGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("one_tap_payment_dialog")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar modal de cobro",
                            tint = NeutralLightGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${formatUsd(amountUsd)}  •  ${formatBs(amountBs)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LuxuryGold
                )

                Spacer(modifier = Modifier.height(16.dp))

                PaymentOptionButton(
                    icon = Icons.Filled.AttachMoney,
                    label = "Efectivo USD",
                    sublabel = formatUsd(amountUsd),
                    accent = EmeraldPaid,
                    onClick = { onSelectMethod(AppointmentEntity.PAY_EFECTIVO_USD) },
                    testTag = "pay_efectivo_usd"
                )
                Spacer(modifier = Modifier.height(10.dp))
                PaymentOptionButton(
                    icon = Icons.Filled.PhoneAndroid,
                    label = "Pago Móvil",
                    sublabel = formatBs(amountBs),
                    accent = LuxuryGold,
                    onClick = { onSelectMethod(AppointmentEntity.PAY_PAGO_MOVIL) },
                    testTag = "pay_pago_movil"
                )
                Spacer(modifier = Modifier.height(10.dp))
                PaymentOptionButton(
                    icon = Icons.Filled.AccountBalanceWallet,
                    label = "Efectivo Bs",
                    sublabel = formatBs(amountBs),
                    accent = LuxuryAmber,
                    onClick = { onSelectMethod(AppointmentEntity.PAY_EFECTIVO_BS) },
                    testTag = "pay_efectivo_bs"
                )
                if (includeFiado) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PaymentOptionButton(
                        icon = Icons.Filled.ReceiptLong,
                        label = "Fiado / Cuentas por Cobrar",
                        sublabel = "Mover a cuentas pendientes",
                        accent = PendingAmber,
                        onClick = { onSelectMethod(AppointmentEntity.PAY_FIADO) },
                        testTag = "pay_fiado"
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    sublabel: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CharcoalElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent
                )
            }
        }
    }
}

@Composable
fun EmptyAdminCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CharcoalCard,
        border = BorderStroke(1.dp, CharcoalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LuxuryGoldSoft.copy(alpha = 0.9f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralLightGray
            )
        }
    }
}

fun paymentMethodLabel(method: String?): String = when (method) {
    AppointmentEntity.PAY_EFECTIVO_USD -> "Efectivo USD"
    AppointmentEntity.PAY_PAGO_MOVIL -> "Pago Móvil"
    AppointmentEntity.PAY_EFECTIVO_BS -> "Efectivo Bs"
    AppointmentEntity.PAY_FIADO -> "Fiado"
    else -> "Pendiente"
}
