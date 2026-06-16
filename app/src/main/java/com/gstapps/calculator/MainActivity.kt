package com.gstapps.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF1C1C1E)
                ) {
                    val viewModel = viewModel<CalculatorViewModel>()
                    CalculatorView(viewModel)
                }
            }
        }
    }
}

@Composable
fun CalculatorView(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = viewModel.displayText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 8.dp),
            fontSize = 64.sp,
            color = Color.White,
            textAlign = TextAlign.End,
            maxLines = 1
        )

        val buttons = listOf(
            listOf("MC", "MR", "MS", "⌫"),
            listOf("CE", "( )", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("C", "0", ".", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalculatorOpButton(
                        symbol = symbol,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        onClick = { mapOperationToAction(symbol, viewModel) }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorOpButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        symbol in listOf("+", "-", "*", "/", "=") -> Color(0xFFFF9F0A)
        symbol in listOf("MC", "MR", "MS", "⌫", "CE", "C", "( )", "%") -> Color(0xFFA5A5A5)
        else -> Color(0xFF333333)
    }

    // Updated to make operation buttons ('+', '-', '*', '/', '=') also have Black text
    val textColor = when {
        symbol in listOf("+", "-", "*", "/", "=", "MC", "MR", "MS", "⌫", "CE", "C", "( )", "%") -> Color.Black
        else -> Color.White
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CutCornerShape(12.dp))
            .background(backgroundColor)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = if (symbol.length > 1) 32.sp else 48.sp, // Smoothly scales down MC/MR/MS labels so 48sp doesn't clip
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}



private fun mapOperationToAction(symbol: String, viewModel: CalculatorViewModel) {
    when (symbol) {
        "MC" -> viewModel.onAction(CalculatorAction.MemoryClear)
        "MR" -> viewModel.onAction(CalculatorAction.MemoryRecall)
        "MS" -> viewModel.onAction(CalculatorAction.MemoryStore)
        "⌫" -> viewModel.onAction(CalculatorAction.Backspace)
        "CE", "C" -> viewModel.onAction(CalculatorAction.ClearEntry)
        "=" -> viewModel.onAction(CalculatorAction.Calculate)
        "." -> viewModel.onAction(CalculatorAction.Decimal)
        in listOf("+", "-", "*", "/") -> viewModel.onAction(CalculatorAction.Operation(symbol))
        else -> viewModel.onAction(CalculatorAction.Number(symbol))
    }
}
