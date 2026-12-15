package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ServiceEntity
import com.example.data.remote.SupabaseSchema
import com.example.ui.PrimeCutsUiState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.components.SectionHeading
import com.example.ui.components.formatBs
import com.example.ui.components.formatUsd
import com.example.ui.components.luxuryTextFieldColors
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun AdminServiciosTab(
    state: PrimeCutsUiState,
    viewModel: PrimeCutsViewModel
) {
    var rateInput by remember(state.config.tasaBcvBs) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", state.config.tasaBcvBs))
    }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSqlModal by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // BCV Exchange Rate Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CharcoalCard,
                border = BorderStroke(1.5.dp, LuxuryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CurrencyExchange,
                            contentDescription = null,
                            tint = LuxuryGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tasa del Día (Bs / $)",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Al actualizar la tasa, todos los precios en Bolívares se sincronizan automáticamente en la web de clientes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralLightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = rateInput,
                            onValueChange = { rateInput = it },
                            label = { Text("Tasa BCV (Bs)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bcv_rate_input")
                        )
                        Button(
                            onClick = { viewModel.updateBcvRate(rateInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LuxuryGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("update_bcv_button")
                        ) {
                            Text("Aplicar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Supabase Integration & PostgreSQL Schema Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CharcoalElevated,
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                tint = EmeraldPaid
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Supabase PostgreSQL",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.supabaseStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.isSupabaseConfigured) EmeraldPaid else LuxuryGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.syncSupabaseNow() },
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sincronizar", color = PureWhite, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showSqlModal = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CharcoalCard,
                                contentColor = LuxuryGold
                            ),
                            border = BorderStroke(1.dp, CharcoalBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ver SQL (7 Tablas)", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Services CRUD Header
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SectionHeading(
                    eyebrow = "CRUD de Catálogo",
                    title = "Servicios (${state.services.size})",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryGold,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_service_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(state.services, key = { it.id }) { service ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CharcoalCard,
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = service.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = service.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralLightGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${formatUsd(service.precioUsd)}  •  ${formatBs(service.precioBsEfectivo(state.config.tasaBcvBs))}  •  ${service.duracionMinutos} min",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = LuxuryGold
                        )
                    }

                    IconButton(onClick = { editingService = service }) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar servicio",
                            tint = LuxuryGold
                        )
                    }
                    IconButton(onClick = { viewModel.deleteService(service.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Eliminar servicio",
                            tint = CrimsonAlert
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ServiceEditorDialog(
            initial = null,
            tasaBcv = state.config.tasaBcvBs,
            onSave = {
                viewModel.saveService(it)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    editingService?.let { svc ->
        ServiceEditorDialog(
            initial = svc,
            tasaBcv = state.config.tasaBcvBs,
            onSave = {
                viewModel.saveService(it)
                editingService = null
            },
            onDismiss = { editingService = null }
        )
    }

    if (showSqlModal) {
        SupabaseSqlSchemaDialog(onDismiss = { showSqlModal = false })
    }
}

@Composable
private fun ServiceEditorDialog(
    initial: ServiceEntity?,
    tasaBcv: Double,
    onSave: (ServiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(initial?.descripcion ?: "") }
    var precioUsd by remember { mutableStateOf(initial?.precioUsd?.toString() ?: "10.0") }
    var precioBsManual by remember { mutableStateOf(initial?.precioBsManual?.toString() ?: "") }
    var duracion by remember { mutableStateOf(initial?.duracionMinutos?.toString() ?: "30") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CharcoalCard,
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (initial == null) "Nuevo Servicio" else "Editar Servicio",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del servicio") },
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precioUsd,
                        onValueChange = { precioUsd = it },
                        label = { Text("Precio USD ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duracion,
                        onValueChange = { duracion = it },
                        label = { Text("Minutos") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = luxuryTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val autoBs = (precioUsd.replace(",", ".").toDoubleOrNull() ?: 0.0) * tasaBcv
                OutlinedTextField(
                    value = precioBsManual,
                    onValueChange = { precioBsManual = it },
                    label = { Text("Bs manual (vacío = ${formatBs(autoBs)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CharcoalBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", color = PureWhite)
                    }
                    Button(
                        onClick = {
                            if (nombre.isNotBlank()) {
                                val usdVal = precioUsd.replace(",", ".").toDoubleOrNull() ?: 8.0
                                val bsVal = precioBsManual.replace(",", ".").toDoubleOrNull()
                                val minVal = duracion.toIntOrNull() ?: 30
                                onSave(
                                    (initial ?: ServiceEntity(nombre = "", descripcion = "", precioUsd = 0.0, duracionMinutos = 30)).copy(
                                        nombre = nombre.trim(),
                                        descripcion = descripcion.trim().ifBlank { "Servicio profesional Prime Cuts" },
                                        precioUsd = usdVal,
                                        precioBsManual = bsVal,
                                        duracionMinutos = minVal
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupabaseSqlSchemaDialog(onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CharcoalCard,
            border = BorderStroke(1.dp, EmeraldPaid.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Esquema SQL PostgreSQL (Supabase)",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ejecuta este script en el SQL Editor de tu proyecto Supabase y añade SUPABASE_URL y SUPABASE_ANON_KEY en Secrets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralLightGray
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    Text(
                        text = SupabaseSchema.POSTGRESQL_DDL,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        ),
                        color = EmeraldPaid,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, CharcoalBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cerrar", color = PureWhite)
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(SupabaseSchema.POSTGRESQL_DDL))
                            copied = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copied) "¡Copiado!" else "Copiar SQL", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
