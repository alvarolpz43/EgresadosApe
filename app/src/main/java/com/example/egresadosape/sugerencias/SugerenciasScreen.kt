package com.example.egresadosape.sugerencias


import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.egresadosape.navHost.SugerenciasScreens
import com.example.egresadosape.utils.TokenManager
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/* ========== Entrada con ViewModel ========== */
@Composable
fun SugerenciasScreen(
    navController: NavController,
    viewModel: SugerenciasViewModel,
    onVerDetalles: (TrabajosStructureDto) -> Unit = {},
    tokenManager: TokenManager
) {
    val ui = viewModel.ui.collectAsStateWithLifecycle().value
    val scope = rememberCoroutineScope()

    val userId by produceState<String?>(initialValue = null, tokenManager) {
        value = tokenManager.getUserId()     // tu función suspend del TokenManager
    }

    // 🔁 Si cambia de usuario => recarga datos para el nuevo usuario
    LaunchedEffect(userId) {
        if (userId != null) viewModel.refresh()
    }


    val onLogout: () -> Unit = {
        scope.launch {
            tokenManager.clearToken()    // suspende y espera
            navController.navigate(SugerenciasScreens.LOGIN) {
                popUpTo(0)               // 💥 limpia TODO el backstack (destruye VM previos)
                launchSingleTop = true
            }
        }
    }

    SugerenciasContent(
        ui = ui,
        onVerDetalles = onVerDetalles,
        onRetry = viewModel::refresh,
        navController = navController,
        onLogout = onLogout
    )
}

/* ========== Solo UI (sin estado local) ========== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SugerenciasContent(
    navController: NavController,
    ui: SugerenciasUiState,
    onVerDetalles: (TrabajosStructureDto) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = {
                    Text(
                        "Ofertas de Trabajo",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Rounded.ExitToApp, contentDescription = "Filtros")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
        ) {
            when {
                ui.isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                ui.error != null -> {
                    Column(
                        Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = ui.error ?: "Error",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onRetry) { Text("Reintentar") }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(ui.trabajos, key = { it.titulo + it.perfil_requerido }) { job ->
                            JobCard(item = job, onVerDetalles = onVerDetalles)
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}

/* ========== Componentes ========== */
@Composable
private fun JobCard(
    item: TrabajosStructureDto,
    onVerDetalles: (TrabajosStructureDto) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = item.titulo,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                MatchPill(score = item.score_compatibilidad)
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WorkOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Perfil: ${item.perfil_requerido}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AttachMoney,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Salario: ${item.salario.toCurrency()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { onVerDetalles(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Ver Detalles") }
        }
    }
}

@Composable
private fun MatchPill(score: Int) {
    val bg = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    val content = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${score}%",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = content
            )
        )
        Text(
            text = "Match",
            style = MaterialTheme.typography.labelMedium.copy(color = content)
        )
    }
}

private fun Int.toCurrency(): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("es", "MX")) // Ajusta país/moneda
    return nf.format(this)
}

/* ========== Preview ========== */
//@Preview(showSystemUi = true)
//@Composable
//private fun SugerenciasPreview() {
//    val mock = listOf(
//        TrabajosStructureDto(
//            titulo = "Analista de Datos",
//            descripcion = "Empresa de tecnología busca analista de datos con experiencia en Python y SQL.",
//            perfil_requerido = "Python y SQL",
//            salario = 75000,
//            score_compatibilidad = 92
//        ),
//        TrabajosStructureDto(
//            titulo = "Desarrollador Full Stack",
//            descripcion = "Startup innovadora busca full stack con React y Node.js.",
//            perfil_requerido = "React y Node.js",
//            salario = 85000,
//            score_compatibilidad = 85
//        )
//    )
//    val ui = SugerenciasUiState(trabajos = mock)
//    SugerenciasContent(ui = ui, onVerDetalles = {}, onRetry = {})
//}