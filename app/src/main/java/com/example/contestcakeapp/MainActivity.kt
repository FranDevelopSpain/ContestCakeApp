package com.example.contestcakeapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ContestCakeTheme {
                ContestCakeScreen(viewModel)
            }
        }
    }
}

@Composable
fun ContestCakeTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = Color(0xFFE65100),
        onPrimary = Color.White,
        surface = Color.White,
        background = Color(0xFFFFF3E0),
        error = Color(0xFFD32F2F)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}

@Composable
fun ContestCakeScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var edadVisible by remember { mutableStateOf(false) }
    var edadStr by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var concursoVisible by remember { mutableStateOf(false) }
    var concurso by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.validationState) {
        when (uiState.validationState) {
            is ValidationState.Success -> {
                Toast.makeText(context, context.getString(R.string.validate_str_success), Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            is ValidationState.Error -> {
                // Si el error específico de ser menor de edad está presente, mostramos el Toast
                if (uiState.fieldErrors[FormField.EDAD] == R.string.error_no_participar) {
                    Toast.makeText(context, context.getString(R.string.error_no_participar), Toast.LENGTH_LONG).show()
                }
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE65100), Color(0xFFFF9800), Color(0xFFFFCC80))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Icono Central con Sombra Suave
            Surface(
                modifier = Modifier.size(100.dp).shadow(24.dp, CircleShape),
                shape = CircleShape,
                color = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Cake,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp),
                        tint = Color(0xFFE65100)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.contest_cake),
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = (-1.5).sp
            )

            Text(
                text = "Un paso más cerca de tu premio",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 40.dp)
            )

            // Tarjeta Principal
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text(
                        text = "Datos de Registro",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )

                    CustomTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = stringResource(R.string.nombre),
                        icon = Icons.Default.Person,
                        isError = uiState.fieldErrors.containsKey(FormField.NOMBRE),
                        errorText = uiState.fieldErrors[FormField.NOMBRE]?.let { stringResource(it) }
                    )

                    CustomTextField(
                        value = apellido,
                        onValueChange = { apellido = it },
                        label = stringResource(R.string.apellido),
                        icon = Icons.Default.AccountCircle,
                        isError = uiState.fieldErrors.containsKey(FormField.APELLIDO),
                        errorText = uiState.fieldErrors[FormField.APELLIDO]?.let { stringResource(it) }
                    )

                    // Sección Edad
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFFDEFE0))
                                .padding(16.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFE65100))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.mayor_de_18_a_os),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Switch(
                                checked = edadVisible,
                                onCheckedChange = { edadVisible = it }
                            )
                        }

                        AnimatedVisibility(
                            visible = edadVisible,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Box(modifier = Modifier.padding(top = 16.dp)) {
                                CustomTextField(
                                    value = edadStr,
                                    onValueChange = { edadStr = it },
                                    label = "Tu edad",
                                    icon = Icons.Default.Cake,
                                    keyboardType = KeyboardType.Number,
                                    isError = uiState.fieldErrors.containsKey(FormField.EDAD),
                                    errorText = uiState.fieldErrors[FormField.EDAD]?.let { stringResource(it) }
                                )
                            }
                        }
                    }

                    // Género con Chips Modernos
                    Column {
                        Text(
                            text = stringResource(R.string.eres_hombre_o_mujer),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                        )
                        Row(
                            Modifier.selectableGroup().fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf(stringResource(R.string.hombre), stringResource(R.string.mujer)).forEach { text ->
                                val selected = genero == text
                                FilterChip(
                                    selected = selected,
                                    onClick = { genero = text },
                                    label = { Text(text, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFE65100),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Concurso previa
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF5F5F5))
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "¿Has participado antes?", fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.weight(1f))
                        Checkbox(checked = concursoVisible, onCheckedChange = { concursoVisible = it })
                    }

                    AnimatedVisibility(visible = concursoVisible) {
                        CustomTextField(
                            value = concurso,
                            onValueChange = { concurso = it },
                            label = "Nombre del último concurso",
                            icon = Icons.Default.Edit,
                            isError = uiState.fieldErrors.containsKey(FormField.CONCURSO),
                            errorText = uiState.fieldErrors[FormField.CONCURSO]?.let { stringResource(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Botón de Acción Principal con Loading
            val isInputStarted = nombre.isNotEmpty() || apellido.isNotEmpty()
            val scale by animateFloatAsState(if (isInputStarted) 1.05f else 1f, label = "scale")
            
            Button(
                onClick = {
                    viewModel.validarCampos(nombre, apellido, edadVisible, edadStr, concursoVisible, concurso)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .scale(scale)
                    .shadow(24.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFFE65100)
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFFE65100),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.registrar).uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorText: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontWeight = FontWeight.Medium) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFFE65100)) },
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF7F7F7),
                unfocusedContainerColor = Color(0xFFF7F7F7),
                errorContainerColor = Color(0xFFFFF1F0),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )
        if (isError && errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
