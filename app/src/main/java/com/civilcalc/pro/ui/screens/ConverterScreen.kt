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
import androidx.compose.material.icons.filled.ContentCopy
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
import com.civilcalc.pro.data.UnitConverterRepository
import com.civilcalc.pro.engine.ExpressionEvaluator
import com.civilcalc.pro.ui.theme.*

@Composable
fun ConverterScreen(
    onShowMessage: (String) -> Unit
) {
    val categories = UnitConverterRepository.categories
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var selectedSourceUnit by remember(selectedCategory) { mutableStateOf(selectedCategory.units.first()) }
    var inputValue by remember { mutableStateOf("1") }
    val clipboard = LocalClipboardManager.current

    val numericInput = inputValue.toDoubleOrNull() ?: 0.0
    val baseValue = numericInput * selectedSourceUnit.toBaseFactor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory.id == cat.id,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.title, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanMuted,
                        selectedLabelColor = CyanAccent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input box + source unit selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            OutlinedTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = { Text("输入数值（当前单位：${selectedSourceUnit.name} ${selectedSourceUnit.symbol}）") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = BgDark,
                    unfocusedContainerColor = BgDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedCategory.units.forEach { u ->
                    val isSel = u.symbol == selectedSourceUnit.symbol
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) AmberMuted else SurfaceKey)
                            .border(
                                1.dp,
                                if (isSel) AmberAccent else BorderSubtle,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedSourceUnit = u }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            u.symbol,
                            color = if (isSel) AmberAccent else TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // All converted results
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(selectedCategory.units) { target ->
                val converted = baseValue / target.toBaseFactor
                val formatted = ExpressionEvaluator.formatNumber(converted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString("$formatted ${target.symbol}"))
                            onShowMessage("已复制：$formatted ${target.symbol}")
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(target.name, color = TextSecondary, fontSize = 12.sp)
                        Text(target.symbol, color = AmberAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatted,
                            color = CyanAccent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "复制",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
