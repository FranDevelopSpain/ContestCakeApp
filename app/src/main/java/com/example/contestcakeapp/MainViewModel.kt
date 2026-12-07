package com.example.contestcakeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ContestUiState>(ContestUiState())
    val uiState: StateFlow<ContestUiState> = _uiState.asStateFlow()

    fun validarCampos(
        nombre: String,
        apellido: String,
        edadVisible: Boolean,
        edadStr: String,
        concursoVisible: Boolean,
        concurso: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, validationState = ValidationState.Idle) }
            
            delay(500) // Feedback de procesamiento

            val errors = mutableMapOf<FormField, Int?>()

            // 1. Validación de Identidad
            if (nombre.trim().isBlank()) {
                errors[FormField.NOMBRE] = R.string.error_name
            }

            if (apellido.trim().isBlank()) {
                errors[FormField.APELLIDO] = R.string.error_apellido
            }

            // 2. Validación Crítica de Edad (Regla de Negocio: Prohibido menores de 18)
            if (!edadVisible) {
                // Si no confirma ser mayor de 18 mediante el switch, es un error de política
                errors[FormField.EDAD] = R.string.error_no_participar
            } else {
                val edad = edadStr.toIntOrNull()
                when {
                    edadStr.isBlank() -> errors[FormField.EDAD] = R.string.error_edad
                    edad == null || edad < 18 -> errors[FormField.EDAD] = R.string.error_no_participar
                    edad > 120 -> errors[FormField.EDAD] = R.string.error_edad
                }
            }

            // 3. Validación de Participación Previa
            if (concursoVisible && concurso.trim().isBlank()) {
                errors[FormField.CONCURSO] = R.string.error_concurso_no_especificado
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    fieldErrors = errors,
                    validationState = if (errors.isEmpty()) ValidationState.Success else ValidationState.Error
                )
            }
        }
    }

    fun resetState() {
        _uiState.update { ContestUiState() }
    }
}

data class ContestUiState(
    val isLoading: Boolean = false,
    val fieldErrors: Map<FormField, Int?> = emptyMap(),
    val validationState: ValidationState = ValidationState.Idle
)

enum class FormField {
    NOMBRE, APELLIDO, EDAD, CONCURSO
}

sealed class ValidationState {
    object Idle : ValidationState()
    object Error : ValidationState()
    object Success : ValidationState()
}
