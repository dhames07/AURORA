import com.aurora.calculator.domain.converter.UnitConverter
import com.aurora.calculator.domain.finance.FinancialEngine
import com.aurora.calculator.domain.math.MathEngine
import com.aurora.calculator.domain.programmer.ProgrammerEngine
import java.math.BigInteger
import java.time.LocalDate
import kotlin.math.abs

private var assertions = 0

private fun checkNear(actual: Double, expected: Double, tolerance: Double = 1e-8) {
    check(actual.isFinite() && abs(actual - expected) <= tolerance) { "Expected $expected, got $actual" }
    assertions++
}

private fun checkFailure(expression: String) {
    var didFail = false
    try {
        MathEngine.evaluate(expression)
    } catch (_: MathEngine.CalculationException) {
        didFail = true
    }
    check(didFail) { "Expected an explicit calculation error for: $expression" }
    assertions++
}

private fun checkValue(expression: String, expected: Double, angleMode: MathEngine.AngleMode = MathEngine.AngleMode.DEG) {
    checkNear(MathEngine.evaluate(expression, angleMode).value.toDouble(), expected)
}

fun main() {
    checkValue("2+3*4", 14.0)
    checkValue("(2+3)*4", 20.0)
    checkValue("-2^2", -4.0)
    checkValue("2^3^2", 512.0)
    checkValue("1.25e2", 125.0)
    checkValue("2pi", 2.0 * Math.PI)
    checkValue("(2)(3)", 6.0)
    checkValue("50%", 0.5)
    checkValue("sin(30)", 0.5)
    checkValue("sin(pi/6)", 0.5, MathEngine.AngleMode.RAD)
    checkValue("root(-8,3)", -2.0)
    checkValue("comb(5,2)", 10.0)
    checkValue("perm(5,2)", 20.0)
    checkValue("sqrt(81)", 9.0)
    checkValue("logb(8,2)", 3.0)
    checkValue("2^-3", 0.125)
    checkFailure("1/0")
    checkFailure("sqrt(-1)")
    checkFailure("sin(")
    checkFailure("(-3)!")

    checkNear(FinancialEngine.gst(1180.0, 18.0, true, false).tax, 180.0)
    checkNear(FinancialEngine.emi(100000.0, 0.0, 10).monthlyEmi, 10000.0)
    checkNear(FinancialEngine.discount(100.0, 20.0).finalPrice, 80.0)
    checkNear(FinancialEngine.percentageDifference(100.0, 125.0), 22.2222222222)
    checkNear(UnitConverter.convert(0.0, UnitConverter.Category.TEMPERATURE, "c", "f"), 32.0)
    checkNear(UnitConverter.convert(100.0, UnitConverter.Category.TEMPERATURE, "c", "k"), 373.15)
    check(ProgrammerEngine.display(BigInteger("255"), ProgrammerEngine.Width.W8).hex == "FF"); assertions++
    check(ProgrammerEngine.operate(BigInteger("15"), BigInteger("3"), ProgrammerEngine.Operation.AND, ProgrammerEngine.Width.W8) == BigInteger("3")); assertions++
    val age = FinancialEngine.age(LocalDate.parse("2000-01-01"), LocalDate.parse("2020-01-02"))
    check(age.years == 20 && age.months == 0 && age.days == 1); assertions++

    println("AURORA domain smoke tests: $assertions successful assertions")
}
