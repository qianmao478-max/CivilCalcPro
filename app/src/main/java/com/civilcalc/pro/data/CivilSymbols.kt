package com.civilcalc.pro.data

data class SymbolGroup(
    val title: String,
    val symbols: List<String>
)

object CivilSymbolRepository {
    val groups: List<SymbolGroup> = listOf(
        SymbolGroup(
            title = "常用希腊字母（力学/岩土/道路）",
            symbols = listOf(
                "α", "β", "γ", "δ", "ε", "ζ", "η", "θ",
                "λ", "μ", "ν", "ξ", "π", "ρ", "σ", "τ",
                "φ", "ψ", "ω", "Δ", "Σ", "Ω", "Φ", "Ψ"
            )
        ),
        SymbolGroup(
            title = "钢筋、型钢与土木标注",
            symbols = listOf(
                "Φ", "∅", "HRB400", "HRB500", "HPB300", "C30", "C40", "@",
                "∠", "⊥", "∥", "△", "□", "▽", "±", "‰",
                "‱", "°", "′", "″", "№", "§", "×", "÷"
            )
        ),
        SymbolGroup(
            title = "上标字符（幂次与面积体积单位）",
            symbols = listOf(
                "⁰", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷",
                "⁸", "⁹", "⁺", "⁻", "⁼", "⁽", "⁾", "ⁿ"
            )
        ),
        SymbolGroup(
            title = "下标字符（材料强度/截面参数）",
            symbols = listOf(
                "₀", "₁", "₂", "₃", "₄", "₅", "₆", "₇",
                "₈", "₉", "₊", "₋", "ₓ", "ᵢ", "ₙ", "ₐ"
            )
        ),
        SymbolGroup(
            title = "高等数学与逻辑运算符",
            symbols = listOf(
                "√", "∛", "∜", "∫", "∬", "∮", "∑", "∏",
                "∂", "∇", "∞", "≈", "≠", "≤", "≥", "≡",
                "∝", "·", "→", "⇒", "⇔", "∈", "∉", "∴"
            )
        ),
        SymbolGroup(
            title = "土木高频单位与参数模板（一键插入）",
            symbols = listOf(
                "kN·m", "kN/m", "kN/m²", "kN/m³", "N/mm²", "MPa",
                "GPa", "mm²", "cm⁴", "m³", "m³/s", "L/s",
                "h₀", "A_s", "f_c", "f_y", "Iₓ", "Wₓ",
                "M_max", "V_max", "K_a", "R²/³", "i¹/²", "γ_d"
            )
        )
    )
}
