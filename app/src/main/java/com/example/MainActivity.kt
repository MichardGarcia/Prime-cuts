package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TimeSlotOption
import com.example.ui.ConflictPopupState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.PrimeCutsSplashOverlay
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.PrimeCutsTheme
import com.example.ui.theme.PureWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            PrimeCutsTheme {
                val viewModel: PrimeCutsViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val emergencyReport by viewModel.emergencyReport.collectAsStateWithLifecycle()
                val conflictPopup by viewModel.conflictPopup.collectAsStateWithLifecycle()
                val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

                var showSplash by rememberSaveable { mutableStateOf(true) }
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(toastMessage) {
                    val msg = toastMessage ?: return@LaunchedEffect
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AdminDashboardScreen(
                        state = uiState,
                        emergencyReport = emergencyReport,
                        viewModel = viewModel,
                        onSimulateClientTokenLink = { token ->
                            viewModel.openRescheduleTokenLink(token)
                        }
                    )

                    if (conflictPopup.visible) {
                        RescheduleOptionsDialog(
                            popup = conflictPopup,
                            onSelectSlot = { slot ->
                                val target = conflictPopup.rescheduleTarget
                                if (target != null) {
                                    viewModel.bookAlternativeSlot(
                                        slot = slot,
                                        clienteNombre = target.clienteNombre,
                                        clienteTelefono = target.clienteTelefono,
                                        clienteEmail = target.clienteEmail,
                                        selectedServices = emptyList()
                                    )
                                } else {
                                    viewModel.dismissConflictPopup()
                                }
                            },
                            onDismiss = { viewModel.dismissConflictPopup() }
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = CharcoalElevated,
                            contentColor = PureWhite,
                            actionColor = LuxuryGold
                        )
                    }

                    PrimeCutsSplashOverlay(
                        visible = showSplash,
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun RescheduleOptionsDialog(
    popup: ConflictPopupState,
    onSelectSlot: (TimeSlotOption) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CharcoalCard,
            border = BorderStroke(1.5.dp, LuxuryGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = popup.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = LuxuryGold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint = NeutralLightGray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = popup.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralLightGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    popup.alternatives.forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CharcoalElevated,
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSlot(slot) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = slot.fechaEtiqueta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryGold
                                )
                                Text(
                                    text = "${slot.horaInicio} - ${slot.horaFin}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
