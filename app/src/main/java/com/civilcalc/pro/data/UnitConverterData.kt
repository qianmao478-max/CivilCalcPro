package com.civilcalc.pro.data

data class UnitItem(
    val name: String,
    val symbol: String,
    val toBaseFactor: Double // value_in_base = value * toBaseFactor
)

data class UnitCategory(
    val id: String,
    val title: String,
    val units: List<UnitItem>
)

object UnitConverterRepository {
    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            id = "stress",
            title = "应力 / 压强",
            units = listOf(
                UnitItem("兆帕", "MPa", 1e6),
                UnitItem("牛每平方毫米", "N/mm²", 1e6),
                UnitItem("千帕", "kPa", 1e3),
                UnitItem("帕斯卡", "Pa", 1.0),
                UnitItem("吉帕", "GPa", 1e9),
                UnitItem("千克力每平方厘米", "kgf/cm²", 98066.5),
                UnitItem("巴", "bar", 1e5),
                UnitItem("磅每平方英寸", "psi", 6894.757)
            )
        ),
        UnitCategory(
            id = "force",
            title = "力 / 荷载",
            units = listOf(
                UnitItem("千牛", "kN", 1e3),
                UnitItem("牛顿", "N", 1.0),
                UnitItem("兆牛", "MN", 1e6),
                UnitItem("千克力", "kgf", 9.80665),
                UnitItem("吨力", "tf", 9806.65),
                UnitItem("磅力", "lbf", 4.44822)
            )
        ),
        UnitCategory(
            id = "moment",
            title = "弯矩 / 力矩",
            units = listOf(
                UnitItem("千牛·米", "kN·m", 1e3),
                UnitItem("牛·米", "N·m", 1.0),
                UnitItem("牛·毫米", "N·mm", 1e-3),
                UnitItem("千牛·厘米", "kN·cm", 10.0),
                UnitItem("千克力·米", "kgf·m", 9.80665)
            )
        ),
        UnitCategory(
            id = "line_load",
            title = "线荷载",
            units = listOf(
                UnitItem("千牛每米", "kN/m", 1e3),
                UnitItem("牛每毫米", "N/mm", 1e3),
                UnitItem("牛每米", "N/m", 1.0),
                UnitItem("千克力每米", "kgf/m", 9.80665)
            )
        ),
        UnitCategory(
            id = "area",
            title = "面积",
            units = listOf(
                UnitItem("平方米", "m²", 1.0),
                UnitItem("平方毫米", "mm²", 1e-6),
                UnitItem("平方厘米", "cm²", 1e-4),
                UnitItem("公顷", "ha", 1e4),
                UnitItem("市亩", "亩", 666.6666667),
                UnitItem("平方千米", "km²", 1e6)
            )
        ),
        UnitCategory(
            id = "volume",
            title = "体积 / 土方",
            units = listOf(
                UnitItem("立方米", "m³", 1.0),
                UnitItem("升", "L", 1e-3),
                UnitItem("立方厘米", "cm³", 1e-6),
                UnitItem("立方毫米", "mm³", 1e-9)
            )
        ),
        UnitCategory(
            id = "flow",
            title = "水力流量",
            units = listOf(
                UnitItem("立方米每秒", "m³/s", 1.0),
                UnitItem("升每秒", "L/s", 1e-3),
                UnitItem("立方米每小时", "m³/h", 1.0 / 3600.0),
                UnitItem("立方米每天", "m³/d", 1.0 / 86400.0)
            )
        ),
        UnitCategory(
            id = "angle",
            title = "角度",
            units = listOf(
                UnitItem("度", "°", 1.0),
                UnitItem("弧度", "rad", 57.295779513),
                UnitItem("分", "′", 1.0 / 60.0),
                UnitItem("秒", "″", 1.0 / 3600.0),
                UnitItem("百分度", "gon", 0.9)
            )
        )
    )
}
