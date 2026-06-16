package com.gstapps.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CalculatorViewModel : ViewModel() {

    var displayText by mutableStateOf("0")
        private set

    private var memory: Double = 0.0
    private var operand1: Double? = null
    private var pendingOperation: String? = null
    private var isNewInput = true

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> enterNumber(action.value)
            is CalculatorAction.Decimal -> enterDecimal()
            is CalculatorAction.Operation -> enterOperation(action.op)
            CalculatorAction.Calculate -> calculateResult()
            CalculatorAction.ClearEntry -> clearEntry()
            CalculatorAction.Backspace -> handleBackspace()
            CalculatorAction.MemoryStore -> memoryStore()
            CalculatorAction.MemoryRecall -> memoryRecall()
            CalculatorAction.MemoryClear -> memoryClear()
        }
    }

    private fun enterNumber(number: String) {
        if (isNewInput || displayText == "0" || displayText == "Error") {
            displayText = number
            isNewInput = false
        } else {
            displayText += number
        }
    }

    private fun enterDecimal() {
        if (isNewInput) {
            displayText = "0."
            isNewInput = false
        } else if (!displayText.contains(".")) {
            displayText += "."
        }
    }

    private fun enterOperation(op: String) {
        val currentValue = displayText.toDoubleOrNull() ?: return
        if (operand1 != null && !isNewInput) {
            calculateResult()
        }
        operand1 = displayText.toDoubleOrNull()
        pendingOperation = op
        isNewInput = true
    }

    private fun calculateResult() {
        val op1 = operand1 ?: return
        val op2 = displayText.toDoubleOrNull() ?: return
        val op = pendingOperation ?: return

        val result = when (op) {
            "+" -> op1 + op2
            "-" -> op1 - op2
            "*" -> op1 * op2
            "/" -> if (op2 != 0.0) op1 / op2 else Double.NaN
            else -> return
        }

        displayText = formatResult(result)
        operand1 = null
        pendingOperation = null
        isNewInput = true
    }

    private fun clearEntry() {
        displayText = "0"
        isNewInput = true
    }

    private fun handleBackspace() {
        if (isNewInput || displayText == "Error") return
        displayText = if (displayText.length > 1) {
            displayText.dropLast(1)
        } else {
            "0"
        }
    }

    private fun memoryStore() {
        val value = displayText.toDoubleOrNull() ?: return
        memory = value
        isNewInput = true
    }

    private fun memoryRecall() {
        displayText = formatResult(memory)
        isNewInput = true
    }

    private fun memoryClear() {
        memory = 0.0
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        return if (value % 1 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}

sealed class CalculatorAction {
    data class Number(val value: String) : CalculatorAction()
    data class Operation(val op: String) : CalculatorAction()
    object Decimal : CalculatorAction()
    object Calculate : CalculatorAction()
    object ClearEntry : CalculatorAction()
    object Backspace : CalculatorAction()
    object MemoryStore : CalculatorAction()
    object MemoryRecall : CalculatorAction()
    object MemoryClear : CalculatorAction()
}
