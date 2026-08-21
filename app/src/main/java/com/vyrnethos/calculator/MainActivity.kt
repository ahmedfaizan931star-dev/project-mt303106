package com.vyrnethos.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Midnight Slate Palette
val BgColor = Color(0xFF0B1020)
val SurfaceColor = Color(0xFF111827)
val Surface2Color = Color(0xFF172033)
val PrimaryColor = Color(0xFF7C3AED)
val AccentColor = Color(0xFF22D3EE)
val TextColor = Color(0xFFF8FAFC)
val MutedColor = Color(0xFF94A3B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PrimaryColor,
            background = BgColor,
            surface = SurfaceColor,
            onBackground = TextColor,
            onSurface = TextColor
        ),
        content = content
    )
}

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("") }

    fun onAction(action: String) {
        when (action) {
            "AC" -> {
                expression = "0"
                result = ""
            }
            "=" -> {
                try {
                    val eval = evaluate(expression)
                    result = expression
                    expression = eval
                } catch (e: Exception) {
                    expression = "Error"
                }
            }
            else -> {
                if (expression == "0" || expression == "Error") {
                    expression = action
                } else {
                    expression += action
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(24.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Display Section
        Text(
            text = result,
            color = MutedColor,
            fontSize = 24.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = expression,
            color = TextColor,
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            lineHeight = 72.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Keypad
        val buttons = listOf(
            listOf("AC", "(", ")", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                row.forEach { char ->
                    val isOperator = char in listOf("/", "*", "-", "+", "=")
                    val isSpecial = char == "AC"
                    
                    CalculatorButton(
                        text = char,
                        modifier = Modifier
                            .weight(if (char == "=") 2f else 1f)
                            .aspectRatio(if (char == "=") 2f else 1f),
                        backgroundColor = when {
                            isOperator -> PrimaryColor
                            isSpecial -> AccentColor.copy(alpha = 0.2f)
                            else -> SurfaceColor
                        },
                        textColor = if (isSpecial) AccentColor else TextColor,
                        onClick = { onAction(char) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable { onClick() }
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Simple evaluate function for demo purposes
fun evaluate(expr: String): String {
    return try {
        // Basic regex-based parser for simple expressions
        // In a real app, use an expression library like exp4j
        val clean = expr.replace(" ", "")
        val result = object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < clean.length) clean[pos].toInt() else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.toInt()) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < clean.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.toInt())) x += parseTerm() // addition
                    else if (eat('-'.toInt())) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.toInt())) x *= parseFactor() // multiplication
                    else if (eat('/'.toInt())) x /= parseFactor() // division
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.toInt())) return parseFactor() // unary plus
                if (eat('-'.toInt())) return -parseFactor() // unary minus
                var x: Double
                val startPos = pos
                if (eat('('.toInt())) {
                    x = parseExpression()
                    eat(')'.toInt())
                } else if (ch >= '0'.toInt() && ch <= '9'.toInt() || ch == '.'.toInt()) {
                    while (ch >= '0'.toInt() && ch <= '9'.toInt() || ch == '.'.toInt()) nextChar()
                    x = clean.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }
                return x
            }
        }.parse()
        
        if (result == result.toLong().toDouble()) result.toLong().toString() else result.toString()
    } catch (e: Exception) {
        "Error"
    }
}
