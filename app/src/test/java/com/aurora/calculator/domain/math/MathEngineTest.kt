package com.aurora.calculator.domain.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MathEngineTest {
    private fun value(expression: String, angle: MathEngine.AngleMode = MathEngine.AngleMode.DEG) =
        MathEngine.evaluate(expression, angle).value.toDouble()

    @Test fun arithmeticAndPrecedence() {
        assertEquals(14.0, value("2+3*4"), 1e-10)
        assertEquals(20.0, value("(2+3)*4"), 1e-10)
        assertEquals(-4.0, value("-2^2"), 1e-10)
        assertEquals(512.0, value("2^3^2"), 1e-10)
    }

    @Test fun decimalsScientificNotationAndImplicitMultiplication() {
        assertEquals(0.0012, value("1.2e-3"), 1e-12)
        assertEquals(14.0, value("2(3+4)"), 1e-10)
        assertEquals(Math.PI * 2, value("2pi"), 1e-10)
    }

    @Test fun percentageAndFactorial() {
        assertEquals(0.25, value("25%"), 1e-10)
        assertEquals(120.0, value("5!"), 1e-10)
        assertEquals(20.0, value("200*10%"), 1e-10)
    }

    @Test fun scientificFunctionsAndAngles() {
        assertEquals(0.5, value("sin(30)"), 1e-10)
        assertEquals(0.5, value("sin(pi/6)", MathEngine.AngleMode.RAD), 1e-10)
        assertEquals(3.0, value("log(1000)"), 1e-10)
        assertEquals(2.0, value("sqrt(4)"), 1e-10)
        assertEquals(10.0, value("root(1000,3)"), 1e-8)
        assertEquals(10.0, value("comb(5,2)"), 1e-10)
    }

    @Test fun graphVariablesAreSafeAndSupported() {
        assertEquals(9.0, MathEngine.evaluate("x^2", variables = mapOf("x" to 3.0)).value.toDouble(), 1e-10)
    }

    @Test fun invalidInputsFailExplicitly() {
        assertThrows(MathEngine.CalculationException::class.java) { value("1/0") }
        assertThrows(MathEngine.CalculationException::class.java) { value("sqrt(-1)") }
        assertThrows(MathEngine.CalculationException::class.java) { value("2+(") }
        assertThrows(MathEngine.CalculationException::class.java) { value("unknown(3)") }
    }
}
