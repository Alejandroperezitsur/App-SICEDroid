package com.example.sicedroid

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sicedroid.db.LocalDataSource
import com.example.sicedroid.network.SiceApiService
import com.example.sicedroid.network.SNRepository
import com.example.sicedroid.model.*
import com.example.sicedroid.ui.*
import com.example.sicedroid.viewmodel.AcademicDataState
import com.example.sicedroid.viewmodel.LoginUiState
import com.example.sicedroid.viewmodel.SicedroidViewModel

private val SicenetGreen = Color(0xFF1B5E20)
private val SicenetGreenLight = Color(0xFFC8E6C9)

expect fun currentTimeMillis(): Long

//SE DEFINEN LAS PANTALLAS
enum class Screen {
    LOGIN, PROFILE, ACADEMIC_HOME, KARDEX, CARGA, CALIFICACIONES
}

@Composable
fun App(localDataSource: LocalDataSource, allowDemo: Boolean = false, startInDemo: Boolean = false) {
    var showDemo by remember { mutableStateOf(allowDemo && startInDemo) }
    if (showDemo) {
        AcademicDemo(onExit = { showDemo = false })
        return
    }

    val apiService = remember { SiceApiService() }
    val repository = remember { SNRepository(apiService) }
    val viewModel: SicedroidViewModel = viewModel { SicedroidViewModel(repository, localDataSource) }

    val currentScreen by viewModel.currentScreen.collectAsState()
    val loginState by viewModel.loginState.collectAsState()
    val matricula by viewModel.matricula.collectAsState()
    val password by viewModel.password.collectAsState()
    val profileData by viewModel.profileData.collectAsState()
    val lastUpdate by viewModel.lastUpdate.collectAsState()
    val kardexData by viewModel.kardexData.collectAsState()
    val cargaData by viewModel.cargaData.collectAsState()
    val parcialesData by viewModel.parcialesData.collectAsState()
    val finalesData by viewModel.finalesData.collectAsState()
    val academicState by viewModel.academicState.collectAsState()

    HandleSystemBack(enabled = currentScreen != Screen.LOGIN, onBack = { viewModel.goBack() })

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = SicenetGreen,
            primaryContainer = SicenetGreenLight,
            onPrimary = Color.White,
            onPrimaryContainer = Color(0xFF002105),
            secondary = Color(0xFF00695C),
            secondaryContainer = Color(0xFFB2DFDB),
            surface = Color(0xFFF8F9FA),
            background = Color(0xFFF8F9FA),
            onSurface = Color(0xFF1C1B1F),
            onSurfaceVariant = Color(0xFF43483F),
            error = Color(0xFFB3261E),
            errorContainer = Color(0xFFF9DEDC),
            onErrorContainer = Color(0xFF410E0B)
        )
    ) {
        when (loginState) {
            is LoginUiState.CheckingSession -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Cargando sesión...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            //UI REACCIONA AL ESTADO
            else -> when (currentScreen) {
                Screen.LOGIN -> {
                    val isLoading = loginState is LoginUiState.Loading
                    val loginError = loginState is LoginUiState.Error
                    val errorMessage = (loginState as? LoginUiState.Error)?.message ?: ""
                    var passwordVisible by remember { mutableStateOf(false) }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AnimatedContent(
                            targetState = isLoading,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                            },
                            label = "login_loading"
                        ) { loading ->
                            if (loading) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.padding(32.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(40.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(56.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                strokeWidth = 4.dp
                                            )
                                            Text(
                                                "Iniciando sesión...",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                LoginContent(
                                    matricula = matricula,
                                    password = password,
                                    passwordVisible = passwordVisible,
                                    loginError = loginError,
                                    errorMessage = errorMessage,
                                    onMatriculaChange = { viewModel.updateMatricula(it) },
                                    onPasswordChange = { viewModel.updatePassword(it) },
                                    onPasswordVisibleToggle = { passwordVisible = !passwordVisible },
                                    onLogin = { viewModel.login() },
                                    onClear = { viewModel.clearLoginError() },
                                    onDemo = if (allowDemo) ({ showDemo = true }) else null
                                )
                            }
                        }
                    }
                }

                Screen.PROFILE -> {
                    ProfileScreen(
                        profile = profileData,
                        lastUpdate = lastUpdate,
                        onLogout = { viewModel.logout() },
                        onAcademicHome = {
                            viewModel.loadAcademicData()
                            viewModel.navigateTo(Screen.ACADEMIC_HOME)
                        }
                    )
                }

                Screen.ACADEMIC_HOME -> {
                    val academicLoading = academicState is AcademicDataState.Loading
                    val isOffline = (academicState as? AcademicDataState.Success)?.isOffline ?: false
                    AcademicHomeScreen(
                        isLoading = academicLoading,
                        isOffline = isOffline,
                        onKardexClick = { viewModel.navigateTo(Screen.KARDEX) },
                        onCargaClick = { viewModel.navigateTo(Screen.CARGA) },
                        onCalificacionesClick = { viewModel.navigateTo(Screen.CALIFICACIONES) },
                        onBack = { viewModel.goBack() }
                    )
                }

                Screen.KARDEX -> {
                    val isOffline = (academicState as? AcademicDataState.Success)?.isOffline ?: false
                    KardexScreen(
                        materias = kardexData,
                        isLoading = false,
                        isOffline = isOffline,
                        onBack = { viewModel.goBack() }
                    )
                }

                Screen.CARGA -> {
                    val isOffline = (academicState as? AcademicDataState.Success)?.isOffline ?: false
                    CargaScreen(
                        materias = cargaData,
                        isLoading = false,
                        isOffline = isOffline,
                        onBack = { viewModel.goBack() }
                    )
                }

                Screen.CALIFICACIONES -> {
                    val isOffline = (academicState as? AcademicDataState.Success)?.isOffline ?: false
                    CalificacionesScreen(
                        parciales = parcialesData,
                        finales = finalesData,
                        isLoading = false,
                        isOffline = isOffline,
                        onBack = { viewModel.goBack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginContent(
    matricula: String,
    password: String,
    passwordVisible: Boolean,
    loginError: Boolean,
    errorMessage: String,
    onMatriculaChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibleToggle: () -> Unit,
    onLogin: () -> Unit,
    onClear: () -> Unit,
    onDemo: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onDemo != null) {
            OutlinedButton(onClick = onDemo) { Text("Explorar con datos de ejemplo") }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp).fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "SICEDroid",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Sistema de Control Escolar",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!loginError) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Iniciar Sesión",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = matricula,
                        onValueChange = onMatriculaChange,
                        label = { Text("Matrícula") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            IconButton(onClick = onPasswordVisibleToggle) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("Entrar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "Error de Autenticación",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Reintentar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = matricula,
                        onValueChange = onMatriculaChange,
                        label = { Text("Matrícula") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            IconButton(onClick = onPasswordVisibleToggle) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onClear,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Limpiar")
                        }
                        Button(
                            onClick = onLogin,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Entrar")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Instituto Tecnológico Superior del Sur de Guanajuato",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
