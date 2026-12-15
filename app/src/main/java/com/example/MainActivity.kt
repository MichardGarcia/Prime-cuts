package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.PrimeCutsViewModel
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.admin.ClientWebPreviewScreen
import com.example.ui.components.PrimeCutsSplashOverlay
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.PrimeCutsTheme
import com.example.ui.theme.PureWhite

const val ROUTE_ADMIN_DASHBOARD = "admin_dashboard"
const val ROUTE_WEB_PREVIEW = "web_preview"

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
                val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

                var showSplash by rememberSaveable { mutableStateOf(true) }
                var previewToken by rememberSaveable { mutableStateOf<String?>(null) }
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(toastMessage) {
                    val msg = toastMessage ?: return@LaunchedEffect
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_ADMIN_DASHBOARD,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ROUTE_ADMIN_DASHBOARD) {
                            AdminDashboardScreen(
                                state = uiState,
                                emergencyReport = emergencyReport,
                                viewModel = viewModel,
                                onOpenClientWebPortal = {
                                    previewToken = null
                                    navController.navigate(ROUTE_WEB_PREVIEW) {
                                        launchSingleTop = true
                                    }
                                },
                                onSimulateClientTokenLink = { token ->
                                    previewToken = token
                                    navController.navigate(ROUTE_WEB_PREVIEW) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(ROUTE_WEB_PREVIEW) {
                            ClientWebPreviewScreen(
                                state = uiState,
                                viewModel = viewModel,
                                tokenParam = previewToken,
                                onBack = {
                                    previewToken = null
                                    navController.popBackStack()
                                }
                            )
                        }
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
