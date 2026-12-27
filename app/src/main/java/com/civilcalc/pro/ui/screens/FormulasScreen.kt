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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.civilcalc.pro.data.CivilFormula
import com.civilcalc.pro.data.CivilFormulaRepository
import com.civilcalc.pro.data.FormulaCategory
import com.civilcalc.pro.engine.ExpressionEvaluator
import com.civilcalc.pro.ui.theme.*

@Composable
fun FormulasScreen(
    onSendToCalculator: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(FormulaCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFormula by remember { mutableStateOf<CivilFormula?>(null) }

    if (activeFormula != null) {
        FormulaSolverDetail(
            formula = activeFormula!!,
            onBack = { activeFormula = null },
            onSendToCalculator = onSendToCalculator,
            onShowMessage = onShowMessage
        )
        return
    }

    val filtered = remember(selectedCategory, searchQuery) {
        CivilFormulaRepository.formulas.filter { f ->
            val catOk = selectedCategory == FormulaCategory.ALL || f.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                f.title.contains(searchQuery, ignoreCase = true) ||
                f.description.contains(searchQuery, ignoreCase = true) ||
                f.expressionDisplay.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("搜索土木公式（如：弯矩、曼宁、竖曲线、配筋）", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = BorderSubtle,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FormulaCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanMuted,
                        selectedLabelColor = CyanAccent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { formula ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .clickable { activeFormula = formula }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formula.title,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyanMuted)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(formula.category.label, color = CyanAccent, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formula.expressionDisplay,
                        color = AmberAccent,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formula.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FormulaSolverDetail(
    formula: CivilFormula,
    onBack: () -> Unit,
    onSendToCalculator: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val inputStates = remember(formula.id) {
        mutableStateMapOf<String, String>().apply {
            formula.params.forEach { put(it.key, it.defaultValue) }
        }
    }

    val numericMap = formula.params.associate { param ->
        param.key to (inputStates[param.key]?.toDoubleOrNull() ?: 0.0)
    }

    val results = remember(numericMap) {
        try {
            formula.compute(numericMap)
        } catch (_: Exception) {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = TextPrimary)
            }
            Text(
                text = formula.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = formula.expressionDisplay,
                        color = AmberAccent,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(formula.description, color = TextSecondary, fontSize = 12.sp)
                }
            }

            item {
                Text("输入参数", color = CyanAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            items(formula.params) { param ->
                OutlinedTextField(
                    value = inputStates[param.key] ?: "",
                    onValueChange = { inputStates[param.key] = it },
                    label = { Text("${param.symbol} — ${param.label}") },
                    suffix = {
                        if (param.unit.isNotEmpty()) {
                            Text(param.unit, color = AmberAccent, fontSize = 13.sp)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("实时计算结果", color = EmeraldAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            items(results) { out ->
                val formattedVal = ExpressionEvaluator.formatNumber(out.value)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDark)
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${out.label} (${out.symbol})", color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$formattedVal ${out.unit}".trim(),
                            color = EmeraldAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        if (out.note.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(out.note, color = AmberAccent, fontSize = 12.sp)
                        }
                    }
                    Row {
                        IconButton(onClick = {
                            val copyText = "${out.symbol} = $formattedVal ${out.unit}".trim()
                            clipboard.setText(AnnotatedString(copyText))
                            onShowMessage("已复制：$copyText")
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = TextSecondary)
                        }
                        IconButton(onClick = {
                            onSendToCalculator(formattedVal)
                            onShowMessage("已发送到主计算器：$formattedVal")
                        }) {
                            Icon(Icons.Default.Calculate, contentDescription = "送入计算器", tint = CyanAccent)
                        }
                    }
                }
            }
        }
    }
}
