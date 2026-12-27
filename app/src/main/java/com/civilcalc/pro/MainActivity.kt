package com.civilcalc.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.civilcalc.pro.ui.screens.CalculatorScreen
import com.civilcalc.pro.ui.screens.ConverterScreen
import com.civilcalc.pro.ui.screens.FormulasScreen
import com.civilcalc.pro.ui.screens.SymbolsScreen
import com.civilcalc.pro.ui.theme.*
import kotlinx.coroutines.launch

private enum class MainTab(val label: String, val icon: ImageVector) {
    CALCULATOR("计算器", Icons.Default.Calculate),
    FORMULAS("土木公式", Icons.Default.Functions),
    SYMBOLS("专业符号", Icons.Default.Keyboard),
    CONVERTER("单位换算", Icons.Default.SwapHoriz)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CivilCalcTheme {
                CivilCalcApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivilCalcApp() {
    var currentTab by remember { mutableStateOf(MainTab.CALCULATOR) }
    var sharedExpression by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "土木超算 · CivilCalc Pro",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = CyanMuted,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.CALCULATOR -> CalculatorScreen(
                    expression = sharedExpression,
                    onExpressionChange = { sharedExpression = it },
                    onShowMessage = ::showToast
                )
                MainTab.FORMULAS -> FormulasScreen(
                    onSendToCalculator = { value ->
                        sharedExpression = if (sharedExpression.isBlank()) value else "$sharedExpression+$value"
                        currentTab = MainTab.CALCULATOR
                    },
                    onShowMessage = ::showToast
                )
                MainTab.SYMBOLS -> SymbolsScreen(
                    onShowMessage = ::showToast
                )
                MainTab.CONVERTER -> ConverterScreen(
                    onShowMessage = ::showToast
                )
            }
        }
    }
}
