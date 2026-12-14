package com.aurora.calculator.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.aurora.calculator.domain.math.MathEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

 data class CalculatorUiState(
    val expression: String = "",
    val answer: String = "0",
    val error: String? = null,
    val evaluated: Boolean = false
)

class CalculatorViewModel : ViewModel() {
    private val _state = MutableStateFlow(CalculatorUiState())
    val state = _state.asStateFlow()

    fun setExpression(value: String) {
        _state.value = _state.value.copy(expression = value.take(512), error = null, evaluated = false)
    }

    /** Returns a successful evaluation only when the equals key was pressed. */
    fun press(key: String, angleMode: MathEngine.AngleMode, precision: Int): MathEngine.Evaluation? {
        val current = _state.value
        when (key) {
            "AC" -> _state.value = CalculatorUiState()
            "DEL" -> _state.value = current.copy(expression = current.expression.dropLast(1), error = null, evaluated = false)
            "=" -> {
                if (current.expression.isBlank()) return null
                return runCatching { MathEngine.evaluate(current.expression, angleMode, displayPrecision = precision) }
                    .fold(
                        onSuccess = { evaluation ->
                            _state.value = current.copy(answer = evaluation.display, error = null, evaluated = true)
                            evaluation
                        },
                        onFailure = { error ->
                            _state.value = current.copy(error = error.message ?: "Invalid expression", evaluated = false)
                            null
                        }
                    )
            }
            "±" -> {
                val expression = when {
                    current.expression.isBlank() -> "-"
                    current.expression.startsWith("-") && current.expression.count { it == '(' } == current.expression.count { it == ')' } -> current.expression.drop(1)
                    else -> "-(${current.expression})"
                }
                _state.value = current.copy(expression = expression, error = null, evaluated = false)
            }
            else -> {
                val isOperator = key in listOf("+", "-", "*", "/", "^")
                var expression = current.expression
                if (current.evaluated && !isOperator) expression = ""
                if (current.evaluated && isOperator) expression = current.answer
                _state.value = current.copy(expression = expression + key, error = null, evaluated = false)
            }
        }
        return null
    }
}
