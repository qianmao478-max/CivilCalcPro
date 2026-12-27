package com.civilcalc.pro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civilcalc.pro.engine.AngleMode
import com.civilcalc.pro.engine.ExpressionEvaluator
import com.civilcalc.pro.ui.theme.*

data class CalcHistoryItem(
    val expression: String,
    val result: String
)

private data class EngConstant(
    val label: String,
    val value: String
)

private val ENG_CONSTANTS = listOf(
    EngConstant("π", "π"),
    EngConstant("g=9.81", "9.80665"),
    EngConstant("γ砼=25", "25"),
    EngConstant("γ钢=78.5", "78.5"),
    EngConstant("γ水=9.81", "9.81"),
    EngConstant("Es=2e5", "200000"),
    EngConstant("Ec30=3e4", "30000")
)

@Composable
fun CalculatorScreen(
    expression: String,
    onExpressionChange: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var angleMode by remember { mutableStateOf(AngleMode.DEG) }
    var lastAns by remember { mutableStateOf(0.0) }
    var isSecondMode by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<CalcHistoryItem>()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val clipboard = LocalClipboardManager.current

    val liveResult = remember(expression, angleMode, lastAns) {
        if (expression.isBlank()) null
        else ExpressionEvaluator.evaluate(expression, angleMode, lastAns).getOrNull()
    }

    fun appendToken(token: String) {
        errorMsg = null
        onExpressionChange(expression + token)
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        val res = ExpressionEvaluator.evaluate(expression, angleMode, lastAns)
        res.onSuccess { v ->
            val formatted = ExpressionEvaluator.formatNumber(v)
            history = listOf(CalcHistoryItem(expression, formatted)) + history.take(39)
            lastAns = v
            errorMsg = null
            onExpressionChange(formatted)
        }.onFailure { err ->
            errorMsg = err.message ?: "计算错误"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Top status bar: DEG/RAD, 2nd, History, Copy
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = true,
                    onClick = {
                        angleMode = if (angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                    },
                    label = {
                        Text(
                            if (angleMode == AngleMode.DEG) "角度 DEG" else "弧度 RAD",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanMuted,
                        selectedLabelColor = CyanAccent
                    )
                )
                FilterChip(
                    selected = isSecondMode,
                    onClick = { isSecondMode = !isSecondMode },
                    label = { Text("2nd 反函数", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberMuted,
                        selectedLabelColor = AmberAccent
                    )
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = {
                    val textToCopy = liveResult?.let { ExpressionEvaluator.formatNumber(it) } ?: expression
                    if (textToCopy.isNotBlank()) {
                        clipboard.setText(AnnotatedString(textToCopy))
                        onShowMessage("已复制结果：$textToCopy")
                    }
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = TextSecondary)
                }
                IconButton(onClick = { showHistory = !showHistory }) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = "历史记录",
                        tint = if (showHistory) CyanAccent else TextSecondary
                    )
                }
            }
        }

        // Display Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Expression Scroll
            val exprScroll = rememberScrollState()
            LaunchedEffect(expression) {
                exprScroll.animateScrollTo(exprScroll.maxValue)
            }
            Text(
                text = expression.ifEmpty { "0" },
                color = TextPrimary,
                fontSize = 28.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll)
            )

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = RoseAccent,
                        fontSize = 14.sp
                    )
                } else if (liveResult != null) {
                    Text(
                        text = "= ${ExpressionEvaluator.formatNumber(liveResult)}",
                        color = CyanAccent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "工程记数: ${ExpressionEvaluator.formatEngineering(liveResult)}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Text(
                        text = "Ans = ${ExpressionEvaluator.formatNumber(lastAns)}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Civil Engineering Quick Constants Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ENG_CONSTANTS.forEach { c ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { appendToken(c.value) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(c.label, color = AmberAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (showHistory) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.72f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("计算历史（点击填入）", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = { history = emptyList() }) {
                        Text("清空", color = RoseAccent)
                    }
                }
                HorizontalDivider(color = BorderSubtle)
                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("暂无历史记录", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        items(history) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard)
                                    .clickable {
                                        onExpressionChange(item.result)
                                        showHistory = false
                                    }
                                    .padding(10.dp)
                            ) {
                                Text(item.expression, color = TextSecondary, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                                Text("= ${item.result}", color = CyanAccent, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        } else {
            // Scientific + Standard Keypad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.72f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: Trig & Log
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SciKey(if (isSecondMode) "asin" else "sin", Modifier.weight(1f)) { appendToken(if (isSecondMode) "asin(" else "sin(") }
                    SciKey(if (isSecondMode) "acos" else "cos", Modifier.weight(1f)) { appendToken(if (isSecondMode) "acos(" else "cos(") }
                    SciKey(if (isSecondMode) "atan" else "tan", Modifier.weight(1f)) { appendToken(if (isSecondMode) "atan(" else "tan(") }
                    SciKey(if (isSecondMode) "eˣ" else "ln", Modifier.weight(1f)) { appendToken(if (isSecondMode) "exp(" else "ln(") }
                    SciKey(if (isSecondMode) "10ˣ" else "log", Modifier.weight(1f)) { appendToken(if (isSecondMode) "10^(" else "log(") }
                }
                // Row 2: Powers, Roots, Parens
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SciKey(if (isSecondMode) "x³" else "x²", Modifier.weight(1f)) { appendToken(if (isSecondMode) "³" else "²") }
                    SciKey("xʸ", Modifier.weight(1f)) { appendToken("^") }
                    SciKey(if (isSecondMode) "∛" else "√", Modifier.weight(1f)) { appendToken(if (isSecondMode) "∛(" else "√(") }
                    SciKey("(", Modifier.weight(1f)) { appendToken("(") }
                    SciKey(")", Modifier.weight(1f)) { appendToken(")") }
                }
                // Row 3: Clear, Backspace, Ans, %, /
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActionKey("AC", RoseAccent, Modifier.weight(1f)) {
                        errorMsg = null
                        onExpressionChange("")
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceKeyAlt)
                            .clickable {
                                errorMsg = null
                                if (expression.isNotEmpty()) onExpressionChange(expression.dropLast(1))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Backspace, contentDescription = "退格", tint = AmberAccent, modifier = Modifier.size(20.dp))
                    }
                    SciKey("Ans", Modifier.weight(1f)) { appendToken("Ans") }
                    SciKey(if (isSecondMode) "n!" else "%", Modifier.weight(1f)) { appendToken(if (isSecondMode) "!" else "%") }
                    OpKey("÷", Modifier.weight(1f)) { appendToken("÷") }
                }
                // Row 4: 7 8 9 ×
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumKey("7", Modifier.weight(1f)) { appendToken("7") }
                    NumKey("8", Modifier.weight(1f)) { appendToken("8") }
                    NumKey("9", Modifier.weight(1f)) { appendToken("9") }
                    SciKey("1/x", Modifier.weight(0.9f)) { appendToken("1/(") }
                    OpKey("×", Modifier.weight(1f)) { appendToken("×") }
                }
                // Row 5: 4 5 6 -
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumKey("4", Modifier.weight(1f)) { appendToken("4") }
                    NumKey("5", Modifier.weight(1f)) { appendToken("5") }
                    NumKey("6", Modifier.weight(1f)) { appendToken("6") }
                    SciKey("×10ˣ", Modifier.weight(0.9f)) { appendToken("e") }
                    OpKey("−", Modifier.weight(1f)) { appendToken("-") }
                }
                // Row 6: 1 2 3 +
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumKey("1", Modifier.weight(1f)) { appendToken("1") }
                    NumKey("2", Modifier.weight(1f)) { appendToken("2") }
                    NumKey("3", Modifier.weight(1f)) { appendToken("3") }
                    SciKey("°", Modifier.weight(0.9f)) { appendToken("°") }
                    OpKey("+", Modifier.weight(1f)) { appendToken("+") }
                }
                // Row 7: 0 . +/- =
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumKey("0", Modifier.weight(1.9f)) { appendToken("0") }
                    NumKey(".", Modifier.weight(1f)) { appendToken(".") }
                    SciKey("abs", Modifier.weight(1f)) { appendToken("abs(") }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyanAccent)
                            .clickable { evaluateNow() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("=", color = Color(0xFF082F49), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NumKey(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceKey)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SciKey(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceKeyAlt)
            .border(1.dp, BorderSubtle.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OpKey(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(CyanMuted)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = CyanAccent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActionKey(label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceKeyAlt)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = tint, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
