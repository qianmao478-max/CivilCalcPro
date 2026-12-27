package com.civilcalc.pro.data

import com.civilcalc.pro.engine.ExpressionEvaluator
import kotlin.math.*

enum class FormulaCategory(val label: String) {
    ALL("全部"),
    MECHANICS("结构力学"),
    CONCRETE("钢筋混凝土"),
    ROAD_BRIDGE("道路与桥梁"),
    HYDRAULICS("水力排水"),
    GEOTECH("土力学"),
    SURVEY("工程测量")
}

data class FormulaParam(
    val key: String,
    val symbol: String,
    val label: String,
    val unit: String,
    val defaultValue: String
)

data class FormulaOutput(
    val label: String,
    val symbol: String,
    val value: Double,
    val unit: String,
    val note: String = ""
)

data class CivilFormula(
    val id: String,
    val category: FormulaCategory,
    val title: String,
    val expressionDisplay: String,
    val description: String,
    val params: List<FormulaParam>,
    val compute: (Map<String, Double>) -> List<FormulaOutput>
)

object CivilFormulaRepository {

    val formulas: List<CivilFormula> = listOf(
        // ---------------- 结构与材料力学 ----------------
        CivilFormula(
            id = "beam_udl",
            category = FormulaCategory.MECHANICS,
            title = "简支梁均布荷载内力",
            expressionDisplay = "M_max = q·L² / 8 ， V_max = q·L / 2",
            description = "计算跨度为 L、承受均布荷载 q 的简支梁跨中最大弯矩与支座最大剪力。",
            params = listOf(
                FormulaParam("q", "q", "均布荷载", "kN/m", "20"),
                FormulaParam("L", "L", "计算跨度", "m", "6")
            ),
            compute = { p ->
                val q = p["q"] ?: 0.0
                val l = p["L"] ?: 0.0
                listOf(
                    FormulaOutput("跨中最大弯矩", "M_max", q * l * l / 8.0, "kN·m"),
                    FormulaOutput("支座最大剪力", "V_max", q * l / 2.0, "kN")
                )
            }
        ),
        CivilFormula(
            id = "beam_point",
            category = FormulaCategory.MECHANICS,
            title = "简支梁跨中集中荷载弯矩与挠度",
            expressionDisplay = "M = P·L / 4 ， f = P·L³ / (48·E·I)",
            description = "计算跨中集中荷载 P 作用下的最大弯矩与跨中挠度。",
            params = listOf(
                FormulaParam("P", "P", "集中荷载", "kN", "50"),
                FormulaParam("L", "L", "计算跨度", "m", "6"),
                FormulaParam("E", "E", "弹性模量", "GPa", "30"),
                FormulaParam("I", "I", "截面惯性矩", "×10⁸ mm⁴", "16")
            ),
            compute = { p ->
                val P = p["P"] ?: 0.0
                val L = p["L"] ?: 0.0
                val E = p["E"] ?: 30.0
                val I = p["I"] ?: 16.0
                val M = P * L / 4.0
                // P(N)=P*1e3, L(mm)=L*1e3, E(MPa)=E*1e3, I(mm4)=I*1e8
                val fMm = (P * 1e3 * (L * 1e3).pow(3)) / (48.0 * (E * 1e3) * (I * 1e8))
                listOf(
                    FormulaOutput("跨中最大弯矩", "M_max", M, "kN·m"),
                    FormulaOutput("跨中最大挠度", "f_max", fMm, "mm"),
                    FormulaOutput("挠跨比倒数", "L/f", if (fMm > 0) (L * 1000.0) / fMm else 0.0, "")
                )
            }
        ),
        CivilFormula(
            id = "cantilever_udl",
            category = FormulaCategory.MECHANICS,
            title = "悬臂梁均布荷载内力与端挠度",
            expressionDisplay = "M = q·L² / 2 ， f = q·L⁴ / (8·E·I)",
            description = "计算悬臂梁根部最大弯矩、剪力及自由端挠度。",
            params = listOf(
                FormulaParam("q", "q", "均布荷载", "kN/m", "15"),
                FormulaParam("L", "L", "悬挑长度", "m", "2.5"),
                FormulaParam("E", "E", "弹性模量", "GPa", "30"),
                FormulaParam("I", "I", "截面惯性矩", "×10⁸ mm⁴", "8")
            ),
            compute = { p ->
                val q = p["q"] ?: 0.0
                val L = p["L"] ?: 0.0
                val E = p["E"] ?: 30.0
                val I = p["I"] ?: 8.0
                val fMm = (q * (L * 1e3).pow(4)) / (8.0 * (E * 1e3) * (I * 1e8))
                listOf(
                    FormulaOutput("根部最大弯矩", "M_max", q * L * L / 2.0, "kN·m"),
                    FormulaOutput("根部最大剪力", "V_max", q * L, "kN"),
                    FormulaOutput("自由端挠度", "f_max", fMm, "mm")
                )
            }
        ),
        CivilFormula(
            id = "rect_section",
            category = FormulaCategory.MECHANICS,
            title = "矩形截面几何特性",
            expressionDisplay = "Iₓ = b·h³/12 ， Wₓ = b·h²/6 ， iₓ = h/√12",
            description = "计算矩形梁/柱截面的面积、惯性矩、截面抵抗矩和回转半径。",
            params = listOf(
                FormulaParam("b", "b", "截面宽度", "mm", "300"),
                FormulaParam("h", "h", "截面高度", "mm", "600")
            ),
            compute = { p ->
                val b = p["b"] ?: 0.0
                val h = p["h"] ?: 0.0
                listOf(
                    FormulaOutput("截面面积", "A", b * h, "mm²"),
                    FormulaOutput("惯性矩", "Iₓ", b * h.pow(3) / 12.0 / 1e8, "×10⁸ mm⁴"),
                    FormulaOutput("截面抵抗矩", "Wₓ", b * h.pow(2) / 6.0 / 1e6, "×10⁶ mm³"),
                    FormulaOutput("回转半径", "iₓ", h / sqrt(12.0), "mm")
                )
            }
        ),
        CivilFormula(
            id = "hollow_circle_section",
            category = FormulaCategory.MECHANICS,
            title = "圆形/空心圆截面惯性矩",
            expressionDisplay = "I = π(D⁴ − d⁴)/64 ， W = π(D⁴ − d⁴)/(32D)",
            description = "适用于桥墩圆桩、钢管柱（实心圆时内径 d 填 0）。",
            params = listOf(
                FormulaParam("D", "D", "外径", "mm", "1200"),
                FormulaParam("d", "d", "内径 (实心填0)", "mm", "0")
            ),
            compute = { p ->
                val D = p["D"] ?: 0.0
                val d = p["d"] ?: 0.0
                val area = PI * (D * D - d * d) / 4.0
                val I = PI * (D.pow(4) - d.pow(4)) / 64.0
                val W = if (D > 0) I / (D / 2.0) else 0.0
                listOf(
                    FormulaOutput("截面面积", "A", area / 1e6, "m²"),
                    FormulaOutput("惯性矩", "I", I / 1e8, "×10⁸ mm⁴"),
                    FormulaOutput("抵抗矩", "W", W / 1e6, "×10⁶ mm³")
                )
            }
        ),
        CivilFormula(
            id = "euler_buckling",
            category = FormulaCategory.MECHANICS,
            title = "欧拉压杆临界荷载",
            expressionDisplay = "P_cr = π²·E·I / (μ·L)²",
            description = "计算细长轴心受压杆件的弹性屈曲临界荷载（两端铰支 μ=1，两端固接 μ=0.5）。",
            params = listOf(
                FormulaParam("E", "E", "弹性模量", "GPa", "206"),
                FormulaParam("I", "I", "最小惯性矩", "×10⁶ mm⁴", "20"),
                FormulaParam("L", "L", "杆件长度", "m", "6"),
                FormulaParam("mu", "μ", "长度系数", "", "1.0")
            ),
            compute = { p ->
                val E = p["E"] ?: 206.0
                val I = p["I"] ?: 20.0
                val L = p["L"] ?: 6.0
                val mu = p["mu"] ?: 1.0
                val pCrKN = (PI * PI * (E * 1e3) * (I * 1e6)) / ((mu * L * 1e3).pow(2)) / 1e3
                listOf(
                    FormulaOutput("临界屈曲荷载", "P_cr", pCrKN, "kN"),
                    FormulaOutput("计算长度", "l₀", mu * L, "m")
                )
            }
        ),

        // ---------------- 钢筋混凝土 ----------------
        CivilFormula(
            id = "rc_bending",
            category = FormulaCategory.CONCRETE,
            title = "单筋矩形截面受弯配筋估算",
            expressionDisplay = "α_s = M/(α₁·f_c·b·h₀²)，ξ = 1−√(1−2α_s)，A_s = α₁·f_c·b·h₀·ξ/f_y",
            description = "按 GB 50010 计算单筋矩形截面受弯所需纵筋面积 A_s（C30 f_c=14.3, HRB400 f_y=360）。",
            params = listOf(
                FormulaParam("M", "M", "弯矩设计值", "kN·m", "180"),
                FormulaParam("b", "b", "截面宽度", "mm", "250"),
                FormulaParam("h0", "h₀", "有效高度", "mm", "560"),
                FormulaParam("fc", "f_c", "砼抗压设计值", "MPa", "14.3"),
                FormulaParam("fy", "f_y", "钢筋抗拉设计值", "MPa", "360")
            ),
            compute = { p ->
                val M = (p["M"] ?: 0.0) * 1e6 // N·mm
                val b = p["b"] ?: 250.0
                val h0 = p["h0"] ?: 560.0
                val fc = p["fc"] ?: 14.3
                val fy = p["fy"] ?: 360.0
                val alphaS = M / (1.0 * fc * b * h0 * h0)
                if (alphaS >= 0.5) {
                    listOf(
                        FormulaOutput("受压区系数", "α_s", alphaS, "", "超筋！需加大截面或双筋")
                    )
                } else {
                    val xi = 1.0 - sqrt(1.0 - 2.0 * alphaS)
                    val As = (1.0 * fc * b * h0 * xi) / fy
                    val rho = As / (b * h0) * 100.0
                    listOf(
                        FormulaOutput("弯矩系数", "α_s", alphaS, ""),
                        FormulaOutput("相对受压高度", "ξ", xi, "", if (xi > 0.518) "超过 HRB400 界限 ξ_b=0.518" else "满足适筋要求"),
                        FormulaOutput("计算配筋面积", "A_s", As, "mm²"),
                        FormulaOutput("配筋率", "ρ", rho, "%")
                    )
                }
            }
        ),
        CivilFormula(
            id = "rebar_area",
            category = FormulaCategory.CONCRETE,
            title = "钢筋截面积与理论重量",
            expressionDisplay = "A_s = n·π·d²/4 ， m = 0.00617·d²",
            description = "快速核算 n 根直径 d 的钢筋总截面积及每米理论重量。",
            params = listOf(
                FormulaParam("d", "d", "钢筋直径", "mm", "20"),
                FormulaParam("n", "n", "钢筋根数", "根", "4")
            ),
            compute = { p ->
                val d = p["d"] ?: 0.0
                val n = p["n"] ?: 0.0
                val singleA = PI * d * d / 4.0
                val unitW = 0.006165 * d * d
                listOf(
                    FormulaOutput("总截面积", "A_s", singleA * n, "mm²"),
                    FormulaOutput("单根截面积", "A₁", singleA, "mm²"),
                    FormulaOutput("单根线重", "m₁", unitW, "kg/m"),
                    FormulaOutput("总每米重量", "m_总", unitW * n, "kg/m")
                )
            }
        ),
        CivilFormula(
            id = "rebar_ratio",
            category = FormulaCategory.CONCRETE,
            title = "混凝土截面配筋率校核",
            expressionDisplay = "ρ = A_s / (b·h₀) × 100%",
            description = "已知实配钢筋面积 A_s 时核算截面配筋率。",
            params = listOf(
                FormulaParam("As", "A_s", "实配钢筋面积", "mm²", "1256.6"),
                FormulaParam("b", "b", "截面宽度", "mm", "250"),
                FormulaParam("h0", "h₀", "截面有效高度", "mm", "560")
            ),
            compute = { p ->
                val As = p["As"] ?: 0.0
                val b = p["b"] ?: 1.0
                val h0 = p["h0"] ?: 1.0
                listOf(
                    FormulaOutput("配筋率", "ρ", As / (b * h0) * 100.0, "%")
                )
            }
        ),

        // ---------------- 道路与桥梁工程 ----------------
        CivilFormula(
            id = "horizontal_curve",
            category = FormulaCategory.ROAD_BRIDGE,
            title = "平曲线圆曲线要素计算",
            expressionDisplay = "T = R·tan(α/2)，L = πRα/180，E = R·(sec(α/2)−1)，J = 2T−L",
            description = "根据圆曲线半径 R 与转角 α（度）计算切线长 T、曲线长 L、外距 E 及切曲差 J。",
            params = listOf(
                FormulaParam("R", "R", "圆曲线半径", "m", "500"),
                FormulaParam("alpha", "α", "路线转角", "°", "36")
            ),
            compute = { p ->
                val R = p["R"] ?: 0.0
                val aDeg = p["alpha"] ?: 0.0
                val aRad = Math.toRadians(aDeg)
                val T = R * tan(aRad / 2.0)
                val L = R * aRad
                val E = R * (1.0 / cos(aRad / 2.0) - 1.0)
                val J = 2.0 * T - L
                listOf(
                    FormulaOutput("切线长", "T", T, "m"),
                    FormulaOutput("曲线长", "L", L, "m"),
                    FormulaOutput("外距", "E", E, "m"),
                    FormulaOutput("切曲差", "J", J, "m")
                )
            }
        ),
        CivilFormula(
            id = "vertical_curve",
            category = FormulaCategory.ROAD_BRIDGE,
            title = "道路竖曲线要素计算",
            expressionDisplay = "ω = i₂ − i₁，L = R·|ω|，T = L/2，E = T²/(2R)",
            description = "输入前后纵坡 i₁、i₂（百分比 %，上坡为正、下坡为负）及竖曲线半径 R。",
            params = listOf(
                FormulaParam("i1", "i₁", "前坡纵坡", "%", "2.5"),
                FormulaParam("i2", "i₂", "后坡纵坡", "%", "-1.8"),
                FormulaParam("R", "R", "竖曲线半径", "m", "4000")
            ),
            compute = { p ->
                val i1 = (p["i1"] ?: 0.0) / 100.0
                val i2 = (p["i2"] ?: 0.0) / 100.0
                val R = p["R"] ?: 0.0
                val omega = i2 - i1
                val L = R * abs(omega)
                val T = L / 2.0
                val E = if (R > 0) T * T / (2.0 * R) else 0.0
                val typeNote = if (omega < 0) "凸形竖曲线" else if (omega > 0) "凹形竖曲线" else "无变坡"
                listOf(
                    FormulaOutput("代数差", "ω", omega * 100.0, "%", typeNote),
                    FormulaOutput("竖曲线长", "L", L, "m"),
                    FormulaOutput("切线长", "T", T, "m"),
                    FormulaOutput("外距", "E", E, "m")
                )
            }
        ),
        CivilFormula(
            id = "spiral_curve",
            category = FormulaCategory.ROAD_BRIDGE,
            title = "缓和曲线基本参数",
            expressionDisplay = "A = √(R·L_s)，β₀ = L_s/(2R)，p = L_s²/(24R)，q = L_s/2 − L_s³/(240R²)",
            description = "计算回旋线参数 A、缓和曲线角 β₀、内移值 p 及切线增长值 q。",
            params = listOf(
                FormulaParam("R", "R", "圆曲线半径", "m", "400"),
                FormulaParam("Ls", "L_s", "缓和曲线长", "m", "80")
            ),
            compute = { p ->
                val R = p["R"] ?: 1.0
                val Ls = p["Ls"] ?: 0.0
                val A = sqrt(R * Ls)
                val beta0Deg = Math.toDegrees(Ls / (2.0 * R))
                val pShift = Ls * Ls / (24.0 * R)
                val qShift = Ls / 2.0 - Ls.pow(3) / (240.0 * R * R)
                listOf(
                    FormulaOutput("回旋线参数", "A", A, "m"),
                    FormulaOutput("缓和曲线角", "β₀", beta0Deg, "°"),
                    FormulaOutput("圆曲线内移值", "p", pShift, "m"),
                    FormulaOutput("切线增长值", "q", qShift, "m")
                )
            }
        ),
        CivilFormula(
            id = "earthwork_volume",
            category = FormulaCategory.ROAD_BRIDGE,
            title = "路基土方量（平均断面法）",
            expressionDisplay = "V = (A₁ + A₂) / 2 × L",
            description = "根据相邻两桩号横断面面积 A₁、A₂ 及间距 L 计算挖/填方体积。",
            params = listOf(
                FormulaParam("A1", "A₁", "断面 1 面积", "m²", "45.6"),
                FormulaParam("A2", "A₂", "断面 2 面积", "m²", "52.4"),
                FormulaParam("L", "L", "两断面间距", "m", "20")
            ),
            compute = { p ->
                val a1 = p["A1"] ?: 0.0
                val a2 = p["A2"] ?: 0.0
                val l = p["L"] ?: 0.0
                listOf(
                    FormulaOutput("土方体积", "V", (a1 + a2) / 2.0 * l, "m³")
                )
            }
        ),

        // ---------------- 水力学与排水 ----------------
        CivilFormula(
            id = "manning_flow",
            category = FormulaCategory.HYDRAULICS,
            title = "曼宁公式（流速与过水流量）",
            expressionDisplay = "v = (1/n)·R^(2/3)·i^(1/2) ， Q = A·v",
            description = "用于排水管道、边沟、涵洞及明渠均匀流流速与流量验算（混凝土管常取 n=0.013）。",
            params = listOf(
                FormulaParam("n", "n", "糙率系数", "", "0.013"),
                FormulaParam("R", "R", "水力半径", "m", "0.25"),
                FormulaParam("i", "i", "水力坡度 (小数)", "", "0.005"),
                FormulaParam("A", "A", "过水断面面积", "m²", "0.785")
            ),
            compute = { p ->
                val n = p["n"] ?: 0.013
                val R = p["R"] ?: 0.0
                val i = p["i"] ?: 0.0
                val A = p["A"] ?: 0.0
                val v = (1.0 / n) * R.pow(2.0 / 3.0) * sqrt(i)
                val Q = A * v
                listOf(
                    FormulaOutput("断面平均流速", "v", v, "m/s"),
                    FormulaOutput("设计过水流量", "Q", Q, "m³/s"),
                    FormulaOutput("流量 (升/秒)", "Q", Q * 1000.0, "L/s")
                )
            }
        ),
        CivilFormula(
            id = "storm_runoff",
            category = FormulaCategory.HYDRAULICS,
            title = "雨水设计流量（推理公式）",
            expressionDisplay = "Q = Ψ · q · F",
            description = "市政/道路雨水排水设计流量计算（q 单位 L/(s·ha)，F 为汇水面积 ha）。",
            params = listOf(
                FormulaParam("psi", "Ψ", "综合径流系数", "", "0.65"),
                FormulaParam("q", "q", "设计暴雨强度", "L/(s·ha)", "280"),
                FormulaParam("F", "F", "汇水面积", "ha", "3.2")
            ),
            compute = { p ->
                val psi = p["psi"] ?: 0.0
                val q = p["q"] ?: 0.0
                val F = p["F"] ?: 0.0
                val qLs = psi * q * F
                listOf(
                    FormulaOutput("雨水设计流量", "Q", qLs, "L/s"),
                    FormulaOutput("折合立方米/秒", "Q", qLs / 1000.0, "m³/s")
                )
            }
        ),
        CivilFormula(
            id = "trapezoid_channel",
            category = FormulaCategory.HYDRAULICS,
            title = "梯形明渠水力要素",
            expressionDisplay = "A = (b+mh)h ， χ = b+2h√(1+m²) ， R = A/χ",
            description = "计算梯形边沟/排水渠的过水面积 A、湿周 χ 和水力半径 R（矩形渠 m 填 0）。",
            params = listOf(
                FormulaParam("b", "b", "渠底宽度", "m", "0.6"),
                FormulaParam("h", "h", "设计水深", "m", "0.5"),
                FormulaParam("m", "m", "边坡系数 (1:m)", "", "1.0")
            ),
            compute = { p ->
                val b = p["b"] ?: 0.0
                val h = p["h"] ?: 0.0
                val m = p["m"] ?: 0.0
                val A = (b + m * h) * h
                val chi = b + 2.0 * h * sqrt(1.0 + m * m)
                val R = if (chi > 0) A / chi else 0.0
                listOf(
                    FormulaOutput("过水断面面积", "A", A, "m²"),
                    FormulaOutput("湿周", "χ", chi, "m"),
                    FormulaOutput("水力半径", "R", R, "m")
                )
            }
        ),

        // ---------------- 土力学与基础 ----------------
        CivilFormula(
            id = "rankine_earth_pressure",
            category = FormulaCategory.GEOTECH,
            title = "朗肯主动/被动土压力系数",
            expressionDisplay = "K_a = tan²(45° − φ/2) ， K_p = tan²(45° + φ/2)",
            description = "输入土体内摩擦角 φ（度）及墙高 H、重度 γ，计算土压力系数及无黏性土墙底主动土压力强度。",
            params = listOf(
                FormulaParam("phi", "φ", "内摩擦角", "°", "30"),
                FormulaParam("gamma", "γ", "土的重度", "kN/m³", "18.5"),
                FormulaParam("H", "H", "挡土墙高度", "m", "5")
            ),
            compute = { p ->
                val phi = p["phi"] ?: 30.0
                val gamma = p["gamma"] ?: 18.5
                val H = p["H"] ?: 5.0
                val ka = tan(Math.toRadians(45.0 - phi / 2.0)).pow(2)
                val kp = tan(Math.toRadians(45.0 + phi / 2.0)).pow(2)
                val pa = gamma * H * ka
                val Ea = 0.5 * gamma * H * H * ka
                listOf(
                    FormulaOutput("主动土压力系数", "K_a", ka, ""),
                    FormulaOutput("被动土压力系数", "K_p", kp, ""),
                    FormulaOutput("墙底主动土压力", "p_a", pa, "kPa"),
                    FormulaOutput("每延米主动合力", "E_a", Ea, "kN/m")
                )
            }
        ),
        CivilFormula(
            id = "foundation_pressure",
            category = FormulaCategory.GEOTECH,
            title = "偏心受压基底压力验算",
            expressionDisplay = "p_max/min = (F+G)/(b·l) ± 6M/(b·l²)",
            description = "计算矩形独立基础在竖向力与弯矩共同作用下的基底最大/最小边缘压力。",
            params = listOf(
                FormulaParam("N", "F+G", "基底总竖向力", "kN", "1200"),
                FormulaParam("M", "M", "基底弯矩", "kN·m", "150"),
                FormulaParam("b", "b", "基础宽度", "m", "2.4"),
                FormulaParam("l", "l", "弯矩方向长度", "m", "3.0")
            ),
            compute = { p ->
                val N = p["N"] ?: 0.0
                val M = p["M"] ?: 0.0
                val b = p["b"] ?: 1.0
                val l = p["l"] ?: 1.0
                val A = b * l
                val W = b * l * l / 6.0
                val pAvg = N / A
                val pMax = pAvg + M / W
                val pMin = pAvg - M / W
                val e = if (N > 0) M / N else 0.0
                listOf(
                    FormulaOutput("基底平均压力", "p_k", pAvg, "kPa"),
                    FormulaOutput("最大边缘压力", "p_max", pMax, "kPa"),
                    FormulaOutput("最小边缘压力", "p_min", pMin, "kPa", if (pMin < 0) "出现零应力区 (e > l/6)" else "全截面受压"),
                    FormulaOutput("偏心距", "e", e, "m")
                )
            }
        ),
        CivilFormula(
            id = "soil_phase",
            category = FormulaCategory.GEOTECH,
            title = "土体三相指标换算",
            expressionDisplay = "γ_d = γ/(1+w) ， e = G_s·γ_w/γ_d − 1 ， n = e/(1+e)",
            description = "由天然重度 γ、含水率 w(%) 和土粒比重 G_s 换算干重度、孔隙比、孔隙率和饱和度。",
            params = listOf(
                FormulaParam("gamma", "γ", "天然重度", "kN/m³", "19.2"),
                FormulaParam("w", "w", "含水率", "%", "22"),
                FormulaParam("Gs", "G_s", "土粒比重", "", "2.70")
            ),
            compute = { p ->
                val gamma = p["gamma"] ?: 19.2
                val w = (p["w"] ?: 22.0) / 100.0
                val gs = p["Gs"] ?: 2.70
                val gammaW = 9.81
                val gammaD = gamma / (1.0 + w)
                val e = gs * gammaW / gammaD - 1.0
                val n = e / (1.0 + e) * 100.0
                val sr = if (e > 0) (w * gs / e) * 100.0 else 0.0
                listOf(
                    FormulaOutput("干重度", "γ_d", gammaD, "kN/m³"),
                    FormulaOutput("孔隙比", "e", e, ""),
                    FormulaOutput("孔隙率", "n", n, "%"),
                    FormulaOutput("饱和度", "S_r", sr, "%")
                )
            }
        ),

        // ---------------- 工程测量 ----------------
        CivilFormula(
            id = "coord_inverse",
            category = FormulaCategory.SURVEY,
            title = "坐标反算（距离与方位角）",
            expressionDisplay = "D = √(Δx² + Δy²) ， α = atan2(Δy, Δx)",
            description = "测量坐标系（X 向北、Y 向东）下，由两点坐标反算平距 D 与坐标方位角 α。",
            params = listOf(
                FormulaParam("x1", "X₁", "起点 X", "m", "1000"),
                FormulaParam("y1", "Y₁", "起点 Y", "m", "2000"),
                FormulaParam("x2", "X₂", "终点 X", "m", "1120"),
                FormulaParam("y2", "Y₂", "终点 Y", "m", "2090")
            ),
            compute = { p ->
                val dx = (p["x2"] ?: 0.0) - (p["x1"] ?: 0.0)
                val dy = (p["y2"] ?: 0.0) - (p["y1"] ?: 0.0)
                val dist = hypot(dx, dy)
                var az = Math.toDegrees(atan2(dy, dx))
                if (az < 0) az += 360.0
                val d = az.toInt()
                val mFull = (az - d) * 60.0
                val m = mFull.toInt()
                val s = (mFull - m) * 60.0
                val dms = String.format("%d°%02d′%05.2f″", d, m, s)
                listOf(
                    FormulaOutput("水平距离", "D", dist, "m"),
                    FormulaOutput("坐标方位角", "α", az, "°", "度分秒：$dms")
                )
            }
        ),
        CivilFormula(
            id = "coord_forward",
            category = FormulaCategory.SURVEY,
            title = "坐标正算（求待定点坐标）",
            expressionDisplay = "X₂ = X₁ + D·cos(α) ， Y₂ = Y₁ + D·sin(α)",
            description = "由起点坐标、平距 D 和方位角 α（度）推算终点坐标。",
            params = listOf(
                FormulaParam("x1", "X₁", "起点 X", "m", "1000"),
                FormulaParam("y1", "Y₁", "起点 Y", "m", "2000"),
                FormulaParam("D", "D", "水平距离", "m", "150"),
                FormulaParam("az", "α", "方位角", "°", "36.87")
            ),
            compute = { p ->
                val x1 = p["x1"] ?: 0.0
                val y1 = p["y1"] ?: 0.0
                val D = p["D"] ?: 0.0
                val rad = Math.toRadians(p["az"] ?: 0.0)
                listOf(
                    FormulaOutput("终点 X 坐标", "X₂", x1 + D * cos(rad), "m"),
                    FormulaOutput("终点 Y 坐标", "Y₂", y1 + D * sin(rad), "m")
                )
            }
        ),
        CivilFormula(
            id = "slope_convert",
            category = FormulaCategory.SURVEY,
            title = "坡度 / 坡角 / 坡比互算",
            expressionDisplay = "i = tan(θ) × 100% = 1 : m",
            description = "输入坡度百分比 i(%)，换算对应倾角 θ（度）与放坡比例 1:m。",
            params = listOf(
                FormulaParam("i", "i", "坡度百分比", "%", "5")
            ),
            compute = { p ->
                val iPct = p["i"] ?: 0.0
                val iDec = iPct / 100.0
                val deg = Math.toDegrees(atan(iDec))
                val m = if (abs(iDec) > 1e-9) 1.0 / abs(iDec) else 0.0
                listOf(
                    FormulaOutput("对应坡角", "θ", deg, "°"),
                    FormulaOutput("坡比 (1:m)", "m", m, "", "即 1 : ${ExpressionEvaluator.formatNumber(m)}"),
                    FormulaOutput("千分坡度", "i", iPct * 10.0, "‰")
                )
            }
        )
    )
}
