package com.civilcalc.pro.engine

import kotlin.math.*

enum class AngleMode { DEG, RAD }

object ExpressionEvaluator {

    fun evaluate(rawInput: String, angleMode: AngleMode = AngleMode.DEG, ans: Double = 0.0): Result<Double> {
        val cleaned = preprocess(rawInput)
        if (cleaned.isBlank()) return Result.failure(IllegalArgumentException("空表达式"))
        return try {
            val tokens = tokenize(cleaned)
            val parser = Parser(tokens, angleMode, ans)
            val value = parser.parseExpression()
            if (parser.hasRemaining()) {
                return Result.failure(IllegalArgumentException("语法错误"))
            }
            if (value.isNaN() || value.isInfinite()) {
                return Result.failure(ArithmeticException("数值溢出或无定义"))
            }
            Result.success(value)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return "∞"
        if (abs(value) < 1e-13) return "0"
        val rounded = round(value)
        if (abs(value - rounded) < 1e-10 && abs(value) < 1e12) {
            return rounded.toLong().toString()
        }
        return if (abs(value) >= 1e10 || (abs(value) < 1e-5 && value != 0.0)) {
            String.format("%.6e", value).replace("e+0", "e+").replace("e-0", "e-")
        } else {
            val formatted = String.format("%.8f", value)
            formatted.trimEnd('0').trimEnd('.')
        }
    }

    fun formatEngineering(value: Double): String {
        if (value == 0.0 || value.isNaN() || value.isInfinite()) return "0"
        val exp = floor(log10(abs(value))).toInt()
        val engExp = floor(exp / 3.0).toInt() * 3
        val mantissa = value / 10.0.pow(engExp)
        val mStr = String.format("%.4f", mantissa).trimEnd('0').trimEnd('.')
        return if (engExp == 0) mStr else "${mStr}×10^$engExp"
    }

    private fun preprocess(input: String): String {
        return input
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("（", "(")
            .replace("）", ")")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("°", "deg")
            .replace(" ", "")
    }

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Ident(val name: String) : Token()
        data class Op(val ch: Char) : Token()
        object LParen : Token()
        object RParen : Token()
        object Comma : Token()
    }

    private fun tokenize(s: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                    if (i < s.length && (s[i] == 'E' || s[i] == 'e')) {
                        val nextIdx = i + 1
                        if (nextIdx < s.length && (s[nextIdx].isDigit() || s[nextIdx] == '+' || s[nextIdx] == '-')) {
                            i++
                            if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
                            while (i < s.length && s[i].isDigit()) i++
                        }
                    }
                    val numStr = s.substring(start, i)
                    raw.add(Token.Number(numStr.toDouble()))
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '_')) i++
                    raw.add(Token.Ident(s.substring(start, i).lowercase()))
                }
                c == '(' -> { raw.add(Token.LParen); i++ }
                c == ')' -> { raw.add(Token.RParen); i++ }
                c == ',' -> { raw.add(Token.Comma); i++ }
                c in charArrayOf('+', '-', '*', '/', '^', '!', '%') -> {
                    raw.add(Token.Op(c)); i++
                }
                else -> throw IllegalArgumentException("无法识别字符: $c")
            }
        }

        // Insert implicit multiplication: e.g. 2pi, 2(3+4), (2)(3), 2sin(30), pi(2)
        val out = mutableListOf<Token>()
        for (idx in raw.indices) {
            val curr = raw[idx]
            if (idx > 0) {
                val prev = raw[idx - 1]
                val prevCanMul = prev is Token.Number ||
                    prev is Token.RParen ||
                    (prev is Token.Op && (prev.ch == '!' || prev.ch == '%')) ||
                    (prev is Token.Ident && prev.name in setOf("pi", "e", "ans", "g"))
                val currCanMul = curr is Token.LParen || curr is Token.Ident || curr is Token.Number
                if (prevCanMul && currCanMul) {
                    // Don't multiply before 'deg' suffix
                    if (!(curr is Token.Ident && curr.name == "deg")) {
                        out.add(Token.Op('*'))
                    }
                }
            }
            out.add(curr)
        }
        return out
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
        private val ans: Double
    ) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.ch == '+' || t.ch == '-')) {
                    consume()
                    val right = parseTerm()
                    left = if (t.ch == '+') left + right else left - right
                } else break
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.ch == '*' || t.ch == '/')) {
                    consume()
                    val right = parsePower()
                    if (t.ch == '/') {
                        if (right == 0.0) throw ArithmeticException("除数不能为 0")
                        left /= right
                    } else {
                        left *= right
                    }
                } else break
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            val t = peek()
            return if (t is Token.Op && t.ch == '^') {
                consume()
                val exp = parsePower()
                base.pow(exp)
            } else {
                base
            }
        }

        private fun parseUnary(): Double {
            val t = peek()
            if (t is Token.Op && t.ch == '+') {
                consume()
                return parseUnary()
            }
            if (t is Token.Op && t.ch == '-') {
                consume()
                return -parseUnary()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                val t = peek()
                when {
                    t is Token.Op && t.ch == '!' -> {
                        consume()
                        value = factorial(value)
                    }
                    t is Token.Op && t.ch == '%' -> {
                        consume()
                        value /= 100.0
                    }
                    t is Token.Ident && t.name == "deg" -> {
                        consume()
                        value = Math.toRadians(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val t = peek() ?: throw IllegalArgumentException("表达式不完整")
            return when (t) {
                is Token.Number -> {
                    consume()
                    t.value
                }
                is Token.LParen -> {
                    consume()
                    val v = parseExpression()
                    if (peek() is Token.RParen) consume()
                    v
                }
                is Token.Ident -> {
                    consume()
                    when (t.name) {
                        "pi" -> PI
                        "e" -> E
                        "ans" -> ans
                        "g" -> 9.80665
                        else -> {
                            val arg = if (peek() is Token.LParen) {
                                consume()
                                val v = parseExpression()
                                if (peek() is Token.RParen) consume()
                                v
                            } else {
                                parseUnary()
                            }
                            applyFunction(t.name, arg)
                        }
                    }
                }
                else -> throw IllegalArgumentException("意外符号")
            }
        }

        private fun toRad(x: Double): Double = if (angleMode == AngleMode.DEG) Math.toRadians(x) else x
        private fun fromRad(x: Double): Double = if (angleMode == AngleMode.DEG) Math.toDegrees(x) else x

        private fun applyFunction(name: String, x: Double): Double = when (name) {
            "sin" -> sin(toRad(x))
            "cos" -> cos(toRad(x))
            "tan" -> tan(toRad(x))
            "asin" -> fromRad(asin(x))
            "acos" -> fromRad(acos(x))
            "atan" -> fromRad(atan(x))
            "sinh" -> sinh(x)
            "cosh" -> cosh(x)
            "tanh" -> tanh(x)
            "sqrt" -> {
                if (x < 0) throw ArithmeticException("负数不能开平方")
                sqrt(x)
            }
            "cbrt" -> cbrt(x)
            "ln" -> {
                if (x <= 0) throw ArithmeticException("对数真数必须大于 0")
                ln(x)
            }
            "log", "log10" -> {
                if (x <= 0) throw ArithmeticException("对数真数必须大于 0")
                log10(x)
            }
            "exp" -> exp(x)
            "abs" -> abs(x)
            else -> throw IllegalArgumentException("未知函数: $name")
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || x > 170 || x != floor(x)) {
                throw ArithmeticException("阶乘仅支持 0~170 的非负整数")
            }
            var r = 1.0
            for (k in 2..x.toInt()) r *= k
            return r
        }
    }
}
