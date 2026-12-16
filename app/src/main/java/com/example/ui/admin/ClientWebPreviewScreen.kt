package com.example.ui.admin

import android.content.Intent
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.data.TimeSlotOption
import com.example.data.remote.SupabaseNetworkClient
import com.example.ui.PrimeCutsUiState
import com.example.ui.PrimeCutsViewModel
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import org.json.JSONArray
import org.json.JSONObject

class WebPortalJsBridge(
    private val stateProvider: () -> PrimeCutsUiState,
    private val viewModel: PrimeCutsViewModel
) {
    @JavascriptInterface
    fun getInitialStateJson(): String {
        val s = stateProvider()
        val root = JSONObject()
        root.put("tasaBcvBs", s.config.tasaBcvBs)
        root.put("totalCutsHistorical", s.config.totalCutsHistorical)

        val servicesArr = JSONArray()
        s.services.forEach { svc ->
            servicesArr.put(
                JSONObject().apply {
                    put("id", svc.id)
                    put("nombre", svc.nombre)
                    put("descripcion", svc.descripcion)
                    put("precioUsd", svc.precioUsd)
                    put("duracionMinutos", svc.duracionMinutos)
                }
            )
        }
        root.put("services", servicesArr)

        val apptsArr = JSONArray()
        s.appointments.forEach { appt ->
            apptsArr.put(
                JSONObject().apply {
                    put("id", appt.id)
                    put("clienteNombre", appt.clienteNombre)
                    put("fecha", appt.fecha)
                    put("horaInicio", appt.horaInicio)
                    put("horaFin", appt.horaFin)
                    put("estado", appt.estado)
                    put("tokenReprogramacion", appt.tokenReprogramacion ?: "")
                }
            )
        }
        root.put("appointments", apptsArr)

        val blocksArr = JSONArray()
        s.blocks.forEach { block ->
            blocksArr.put(
                JSONObject().apply {
                    put("fecha", block.fecha)
                    put("horaInicio", block.horaInicio)
                    put("horaFin", block.horaFin)
                    put("motivo", block.motivo)
                }
            )
        }
        root.put("blocks", blocksArr)

        val testArr = JSONArray()
        s.testimonials.forEach { t ->
            testArr.put(
                JSONObject().apply {
                    put("clienteNombre", t.clienteNombre)
                    put("calificacion", t.calificacion)
                    put("comentario", t.comentario)
                }
            )
        }
        root.put("testimonials", testArr)

        val galArr = JSONArray()
        s.gallery.forEach { g ->
            galArr.put(
                JSONObject().apply {
                    put("titulo", g.titulo)
                    put("categoria", g.categoria)
                    put("imageUrl", g.imageUri ?: "")
                }
            )
        }
        root.put("gallery", galArr)

        return root.toString()
    }

    @JavascriptInterface
    fun bookAppointmentJson(payloadJson: String) {
        runCatching {
            val obj = JSONObject(payloadJson)
            val ids = mutableListOf<Long>()
            val arr = obj.optJSONArray("servicioIds")
            if (arr != null) {
                for (i in 0 until arr.length()) ids.add(arr.getLong(i))
            }
            val selected = stateProvider().services.filter { it.id in ids }
            viewModel.submitBooking(
                clienteNombre = obj.optString("clienteNombre"),
                clienteTelefono = obj.optString("clienteTelefono"),
                clienteEmail = obj.optString("clienteEmail"),
                selectedServices = selected,
                fecha = obj.optString("fecha"),
                horaInicio = obj.optString("horaInicio")
            )
        }
    }

    @JavascriptInterface
    fun rescheduleWithTokenJson(payloadJson: String) {
        runCatching {
            val obj = JSONObject(payloadJson)
            val token = obj.optString("token")
            val fecha = obj.optString("fecha")
            val horaInicio = obj.optString("horaInicio")
            val horaFin = obj.optString("horaFin")
            if (token.isNotBlank()) {
                viewModel.rescheduleAppointmentByToken(
                    token = token,
                    slot = TimeSlotOption(
                        fecha = fecha,
                        fechaEtiqueta = fecha,
                        horaInicio = horaInicio,
                        horaFin = horaFin
                    )
                )
            }
        }
    }

    @JavascriptInterface
    fun submitTestimonialJson(payloadJson: String) {
        runCatching {
            val obj = JSONObject(payloadJson)
            viewModel.submitTestimonial(
                nombre = obj.optString("nombre"),
                calificacion = obj.optInt("calificacion", 5),
                comentario = obj.optString("comentario")
            )
        }
    }
}

@Composable
fun ClientWebPreviewScreen(
    state: PrimeCutsUiState,
    viewModel: PrimeCutsViewModel,
    tokenParam: String?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val currentState by rememberUpdatedState(state)
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(onBack = onBack)

    val rawHtmlContent = remember {
        runCatching {
            context.assets.open("web_portal/index.html").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }

    val exportableHtml = remember(rawHtmlContent) {
        val resolvedUrl = SupabaseNetworkClient.resolveUrl(BuildConfig.SUPABASE_URL)
        var out = rawHtmlContent.replace(
            "const SUPABASE_URL = \"https://kcenqxqclkmpbotseeje.supabase.co\";",
            "const SUPABASE_URL = \"$resolvedUrl\";"
        )
        if (SupabaseNetworkClient.isConfigured(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)) {
            out = out.replace(
                "const SUPABASE_ANON_KEY = \"\";",
                "const SUPABASE_ANON_KEY = \"${BuildConfig.SUPABASE_ANON_KEY.trim()}\";"
            )
        }
        out
    }

    val targetUrl = remember(tokenParam) {
        if (!tokenParam.isNullOrBlank()) {
            "file:///android_asset/web_portal/index.html?token=$tokenParam"
        } else {
            "file:///android_asset/web_portal/index.html"
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshQuietly()
    }

    LaunchedEffect(state) {
        webViewRef?.evaluateJavascript("window.refreshFromApp && window.refreshFromApp()", null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .navigationBarsPadding()
    ) {
        Surface(
            color = CharcoalCard,
            border = BorderStroke(1.dp, CharcoalBorder),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver al Dashboard del Barbero",
                                tint = LuxuryGold
                            )
                        }
                        Column {
                            Text(
                                text = "Página Web Externa (Clientes)",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Los clientes reservan por navegador sin instalar app",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                color = EmeraldPaid
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.padding(top = 4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(exportableHtml))
                            viewModel.showToast("HTML de la web pública copiado.")
                        },
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_web_html_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Code,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar HTML Web", color = PureWhite, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Reserva tu corte en Prime Cuts Barber Studio (Yeremy Barber) sin descargar nada: https://primecuts.studio — WhatsApp: 0412 105 9594"
                                )
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir enlace web"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_web_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartir Link", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            view?.evaluateJavascript("window.refreshFromApp && window.refreshFromApp()", null)
                        }
                    }
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(
                        WebPortalJsBridge(stateProvider = { currentState }, viewModel = viewModel),
                        "AndroidBridge"
                    )
                    loadUrl(targetUrl)
                    webViewRef = this
                }
            },
            update = { webView ->
                webViewRef = webView
                if (webView.url != targetUrl) {
                    webView.loadUrl(targetUrl)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
