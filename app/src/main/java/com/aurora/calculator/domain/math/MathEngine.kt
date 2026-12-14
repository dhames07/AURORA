package com.aurora.calculator.domain.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

/** A deterministic expression evaluator. It never executes source code or delegates to eval(). */
object MathEngine {
    val CONTEXT: MathContext = MathContext(16, RoundingMode.HALF_EVEN)
    private val HUNDRED = BigDecimal("100")

    enum class AngleMode { DEG, RAD }

    data class Evaluation(val value: BigDecimal, val display: String)

    class CalculationException(message: String) : IllegalArgumentException(message)

    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEG,
        variables: Map<String, Double> = emptyMap(),
        displayPrecision: Int = 16
    ): Evaluation {
        if (expression.isBlank()) throw CalculationException("Enter an expression")
        if (expression.length > 512) throw CalculationException("Expression is too long")
        return try {
            val parser = Parser(tokenize(expression), angleMode, variables)
            val value = parser.parse().round(CONTEXT)
            Evaluation(value, format(value, displayPrecision))
        } catch (error: CalculationException) {
            throw error
        } catch (_: ArithmeticException) {
            throw CalculationException("Math error: check the operation")
        } catch (_: NumberFormatException) {
            throw CalculationException("Invalid number")
        } catch (_: Exception) {
            throw CalculationException("Invalid expression")
        }
    }

    fun format(value: BigDecimal, precision: Int = 16): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        val effectivePrecision = precision.coerceIn(2, 16)
        val normalized = value.round(MathContext(effectivePrecision, RoundingMode.HALF_EVEN)).stripTrailingZeros()
        return if (normalized.scale() < -8 || normalized.scale() > 12) {
            normalized.toString().replace("E+", "E")
        } else {
            normalized.toPlainString()
        }
    }

    private sealed interface Token {
        data class Number(val text: String) : Token
        data class Identifier(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Comma : Token
        data object Factorial : Token
        data object Percent : Token
    }

    private fun tokenize(source: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < source.length) {
            val c = source[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    var seenExponent = false
                    var seenDot = false
                    while (i < source.length) {
                        val n = source[i]
                        when {
                            n.isDigit() -> i++
                            n == '.' && !seenDot && !seenExponent -> { seenDot = true; i++ }
                            (n == 'e' || n == 'E') && !seenExponent -> {
                                seenExponent = true
                                i++
                                if (i < source.length && (source[i] == '+' || source[i] == '-')) i++
                                val exponentStart = i
                                while (i < source.length && source[i].isDigit()) i++
                                if (i == exponentStart) throw CalculationException("Invalid scientific notation")
                            }
                            else -> break
                        }
                    }
                    val literal = source.substring(start, i)
                    if (literal == ".") throw CalculationException("Invalid number")
                    raw += Token.Number(literal)
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < source.length && (source[i].isLetterOrDigit() || source[i] == '_')) i++
                    raw += Token.Identifier(source.substring(start, i).lowercase())
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    raw += Token.Operator(c); i++
                }
                c == '(' -> { raw += Token.LeftParen; i++ }
                c == ')' -> { raw += Token.RightParen; i++ }
                c == ',' -> { raw += Token.Comma; i++ }
                c == '!' -> { raw += Token.Factorial; i++ }
                c == '%' -> { raw += Token.Percent; i++ }
                else -> throw CalculationException("Unsupported character: $c")
            }
        }
        if (raw.isEmpty()) throw CalculationException("Enter an expression")

        // Support implicit multiplication: 2pi, 3(4+1), (2)(3), and 2sin(pi/2).
        val result = mutableListOf<Token>()
        raw.forEach { token ->
            val previous = result.lastOrNull()
            val nextIsFunctionCall = token is Token.LeftParen &&
                previous is Token.Identifier && previous.name in FUNCTIONS
            val endsValue = previous is Token.Number || previous is Token.RightParen ||
                previous is Token.Factorial || previous is Token.Percent ||
                (previous is Token.Identifier && previous.name !in FUNCTIONS)
            val startsValue = token is Token.Number || token is Token.Identifier || token is Token.LeftParen
            if (endsValue && startsValue && !nextIsFunctionCall) result += Token.Operator('*')
            result += token
        }
        return result
    }

    private val FUNCTIONS = setOf(
        "sqrt", "cbrt", "abs", "sin", "cos", "tan", "asin", "acos", "atan",
        "sinh", "cosh", "tanh", "ln", "log", "log10", "exp", "root", "logb",
        "pow", "min", "max", "floor", "ceil", "round", "comb", "perm", "mod", "rand"
    )

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
        private val variables: Map<String, Double>
    ) {
        private var position = 0

        fun parse(): BigDecimal {
            val result = expression()
            if (position != tokens.size) throw CalculationException("Unexpected token")
            return result
        }

        private fun expression(): BigDecimal {
            var value = term()
            while (true) {
                val op = peekOperator() ?: break
                if (op != '+' && op != '-') break
                position++
                val right = term()
                value = if (op == '+') value.add(right, CONTEXT) else value.subtract(right, CONTEXT)
            }
            return value
        }

        private fun term(): BigDecimal {
            var value = unary()
            while (true) {
                val op = peekOperator() ?: break
                if (op != '*' && op != '/') break
                position++
                val right = unary()
                value = when (op) {
                    '*' -> value.multiply(right, CONTEXT)
                    '/' -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) throw CalculationException("Cannot divide by zero")
                        value.divide(right, CONTEXT)
                    }
                    else -> value
                }
            }
            return value
        }

        private fun unary(): BigDecimal {
            return when (peek()) {
                is Token.Operator -> {
                    val op = (tokens[position] as Token.Operator).symbol
                    if (op == '+' || op == '-') {
                        position++
                        val value = unary()
                        if (op == '-') value.negate(CONTEXT) else value
                    } else power()
                }
                else -> power()
            }
        }

        private fun power(): BigDecimal {
            val base = postfix()
            if (peekOperator() == '^') {
                position++
                val exponent = unary() // Right-associative; also permits 2^-3.
                return powerOf(base, exponent)
            }
            return base
        }

        private fun postfix(): BigDecimal {
            var value = primary()
            while (true) {
                when (peek()) {
                    Token.Factorial -> {
                        position++
                        val n = exactInt(value, "Factorial requires a whole number")
                        if (n < 0 || n > 170) throw CalculationException("Factorial supports integers from 0 to 170")
                        var result = BigDecimal.ONE
                        for (factor in 2..n) result = result.multiply(BigDecimal.valueOf(factor.toLong()))
                        value = result
                    }
                    Token.Percent -> {
                        position++
                        value = value.divide(BigDecimal("100"), CONTEXT)
                    }
                    else -> return value
                }
            }
        }

        private fun primary(): BigDecimal {
            return when (val token = peek()) {
                is Token.Number -> {
                    position++
                    BigDecimal(token.text, CONTEXT)
                }
                is Token.Identifier -> {
                    position++
                    if (peek() == Token.LeftParen) {
                        if (token.name !in FUNCTIONS) throw CalculationException("Unknown function: ${token.name}")
                        position++
                        val args = mutableListOf<BigDecimal>()
                        if (peek() != Token.RightParen) {
                            do {
                                args += expression()
                                if (peek() != Token.Comma) break
                                position++
                            } while (true)
                        }
                        expect(Token.RightParen, "Missing closing parenthesis")
                        applyFunction(token.name, args)
                    } else constantOrVariable(token.name)
                }
                Token.LeftParen -> {
                    position++
                    val inside = expression()
                    expect(Token.RightParen, "Missing closing parenthesis")
                    inside
                }
                else -> throw CalculationException("Expected a number or opening parenthesis")
            }
        }

        private fun constantOrVariable(name: String): BigDecimal {
            val constant = when (name) {
                "pi" -> Math.PI
                "e" -> Math.E
                "tau" -> Math.PI * 2.0
                "phi" -> (1.0 + sqrt(5.0)) / 2.0
                else -> null
            }
            if (constant != null) return BigDecimal.valueOf(constant)
            val variable = variables[name] ?: throw CalculationException("Unknown value: $name")
            if (!variable.isFinite()) throw CalculationException("Invalid graph value")
            return BigDecimal.valueOf(variable)
        }

        private fun applyFunction(name: String, args: List<BigDecimal>): BigDecimal {
            fun count(expected: Int) {
                if (args.size != expected) throw CalculationException("$name() needs $expected argument(s)")
            }
            fun number(index: Int): Double = args[index].toDouble()
            fun decimal(value: Double): BigDecimal {
                if (!value.isFinite()) throw CalculationException("$name() is undefined for this input")
                return BigDecimal.valueOf(value).round(CONTEXT)
            }
            fun trigInput(value: Double): Double = if (angleMode == AngleMode.DEG) Math.toRadians(value) else value
            fun trigOutput(value: Double): Double = if (angleMode == AngleMode.DEG) Math.toDegrees(value) else value

            return when (name) {
                "sqrt" -> { count(1); if (number(0) < 0) throw CalculationException("Square root needs a non-negative value"); decimal(sqrt(number(0))) }
                "cbrt" -> { count(1); decimal(cbrt(number(0))) }
                "abs" -> { count(1); args[0].abs(CONTEXT) }
                "sin" -> { count(1); decimal(sin(trigInput(number(0)))) }
                "cos" -> { count(1); decimal(cos(trigInput(number(0)))) }
                "tan" -> { count(1); val angle = trigInput(number(0)); if (abs(cos(angle)) < 1e-14) throw CalculationException("Tangent is undefined at this angle"); decimal(tan(angle)) }
                "asin" -> { count(1); if (number(0) !in -1.0..1.0) throw CalculationException("asin() input must be between -1 and 1"); decimal(trigOutput(asin(number(0)))) }
                "acos" -> { count(1); if (number(0) !in -1.0..1.0) throw CalculationException("acos() input must be between -1 and 1"); decimal(trigOutput(acos(number(0)))) }
                "atan" -> { count(1); decimal(trigOutput(atan(number(0)))) }
                "sinh" -> { count(1); decimal(sinh(number(0))) }
                "cosh" -> { count(1); decimal(cosh(number(0))) }
                "tanh" -> { count(1); decimal(tanh(number(0))) }
                "ln" -> { count(1); if (number(0) <= 0) throw CalculationException("ln() needs a positive value"); decimal(ln(number(0))) }
                "log", "log10" -> { count(1); if (number(0) <= 0) throw CalculationException("log() needs a positive value"); decimal(log10(number(0))) }
                "exp" -> { count(1); decimal(exp(number(0))) }
                "root" -> { count(2); val degree = number(1); val value = number(0); if (degree == 0.0) throw CalculationException("Root degree cannot be zero"); if (value < 0 && degree % 2.0 == 0.0) throw CalculationException("Even root of a negative value is undefined"); decimal(if (value < 0) -abs(value).pow(1.0 / degree) else value.pow(1.0 / degree)) }
                "logb" -> { count(2); val value = number(0); val base = number(1); if (value <= 0 || base <= 0 || base == 1.0) throw CalculationException("Invalid logarithm base or value"); decimal(ln(value) / ln(base)) }
                "pow" -> { count(2); powerOf(args[0], args[1]) }
                "min" -> { if (args.isEmpty()) throw CalculationException("min() needs at least one value"); args.minOrNull()!! }
                "max" -> { if (args.isEmpty()) throw CalculationException("max() needs at least one value"); args.maxOrNull()!! }
                "floor" -> { count(1); decimal(floor(number(0))) }
                "ceil" -> { count(1); decimal(ceil(number(0))) }
                "round" -> { count(1); BigDecimal.valueOf(number(0)).setScale(0, RoundingMode.HALF_UP) }
                "mod" -> { count(2); if (args[1].compareTo(BigDecimal.ZERO) == 0) throw CalculationException("Modulo by zero"); args[0].remainder(args[1], CONTEXT) }
                "comb" -> { count(2); combinatoric(number(0), number(1), false) }
                "perm" -> { count(2); combinatoric(number(0), number(1), true) }
                "rand" -> { count(0); decimal(Math.random()) }
                else -> throw CalculationException("Unsupported function: $name")
            }
        }

        private fun combinatoric(nValue: Double, rValue: Double, permutation: Boolean): BigDecimal {
            val n = nValue.toInt()
            val r = rValue.toInt()
            if (nValue != n.toDouble() || rValue != r.toDouble() || n < 0 || r < 0 || r > n || n > 170) {
                throw CalculationException("Use whole numbers with 0 ≤ r ≤ n ≤ 170")
            }
            val count = if (permutation) r else minOf(r, n - r)
            var result = BigDecimal.ONE
            for (i in 0 until count) result = result.multiply(BigDecimal.valueOf((n - i).toLong()))
            if (!permutation) for (i in 2..count) result = result.divide(BigDecimal.valueOf(i.toLong()))
            return result
        }

        private fun powerOf(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            if (exponent.stripTrailingZeros().scale() <= 0) {
                val n = try { exponent.intValueExact() } catch (_: ArithmeticException) { Int.MIN_VALUE }
                if (n in 0..999) return base.pow(n, CONTEXT)
                if (n in -999..-1) {
                    if (base.compareTo(BigDecimal.ZERO) == 0) throw CalculationException("Zero cannot have a negative power")
                    return BigDecimal.ONE.divide(base.pow(-n, CONTEXT), CONTEXT)
                }
            }
            val result = base.toDouble().pow(exponent.toDouble())
            if (!result.isFinite()) throw CalculationException("Power result is outside the supported range")
            return BigDecimal.valueOf(result).round(CONTEXT)
        }

        private fun exactInt(value: BigDecimal, message: String): Int = try {
            value.intValueExact()
        } catch (_: ArithmeticException) {
            throw CalculationException(message)
        }

        private fun peek(): Token? = tokens.getOrNull(position)
        private fun peekOperator(): Char? = (peek() as? Token.Operator)?.symbol
        private fun expect(token: Token, error: String) {
            if (peek() != token) throw CalculationException(error)
            position++
        }
    }
}
