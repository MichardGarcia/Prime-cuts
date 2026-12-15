package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.EmergencyBlockReport
import com.example.ui.AdminTab
import com.example.ui.PrimeCutsUiState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldSoft
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.PureWhite

@Composable
fun AdminDashboardScreen(
    state: PrimeCutsUiState,
    emergencyReport: EmergencyBlockReport?,
    viewModel: PrimeCutsViewModel,
    onOpenClientWebPortal: () -> Unit,
    onSimulateClientTokenLink: (String) -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(AdminTab.INICIO) }

    BackHandler(enabled = activeTab != AdminTab.INICIO) {
        activeTab = AdminTab.INICIO
    }

    Scaffold(
        containerColor = CharcoalBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = CharcoalCard,
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art_1797369769298),
                            contentDescription = "Yeremy Barber Admin",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.dp, LuxuryGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "PRIME CUTS • YEREMY",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = "App Control del Barbero",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenClientWebPortal,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("open_web_clientes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Web Externa de Clientes",
                            tint = LuxuryGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Web Clientes",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGold
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalCard,
                tonalElevation = 6.dp
            ) {
                val items = listOf(
                    Triple(AdminTab.INICIO, "Inicio", Icons.Filled.Home),
                    Triple(AdminTab.SERVICIOS, "Servicios", Icons.Filled.ContentCut),
                    Triple(AdminTab.AGENDA, "Agenda", Icons.Filled.CalendarMonth),
                    Triple(AdminTab.GALERIA, "Galería", Icons.Filled.Collections)
                )
                items.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = LuxuryGold,
                            selectedTextColor = LuxuryGold,
                            indicatorColor = LuxuryGoldSoft,
                            unselectedIconColor = NeutralLightGray,
                            unselectedTextColor = NeutralLightGray
                        ),
                        modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CharcoalBackground)
        ) {
            when (activeTab) {
                AdminTab.INICIO -> AdminInicioTab(state = state, viewModel = viewModel)
                AdminTab.SERVICIOS -> AdminServiciosTab(state = state, viewModel = viewModel)
                AdminTab.AGENDA -> AdminAgendaTab(
                    state = state,
                    emergencyReport = emergencyReport,
                    viewModel = viewModel,
                    onSimulateClientTokenLink = onSimulateClientTokenLink
                )
                AdminTab.GALERIA -> AdminGaleriaTab(state = state, viewModel = viewModel)
            }
        }
    }
}
