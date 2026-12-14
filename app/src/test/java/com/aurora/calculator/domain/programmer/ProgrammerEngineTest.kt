package com.aurora.calculator.domain.programmer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class ProgrammerEngineTest {
    @Test fun basesAndWidthAreConsistent() {
        val value = ProgrammerEngine.parse("FF", ProgrammerEngine.Base.HEX)
        assertEquals("255", ProgrammerEngine.display(value, ProgrammerEngine.Width.W8).decimal)
        assertEquals("11111111", ProgrammerEngine.display(value, ProgrammerEngine.Width.W8).binary)
    }

    @Test fun bitwiseOperationsUseFixedWidth() {
        val a = BigInteger("240")
        val b = BigInteger("15")
        assertEquals(BigInteger("0"), ProgrammerEngine.operate(a, b, ProgrammerEngine.Operation.AND, ProgrammerEngine.Width.W8))
        assertEquals(BigInteger("255"), ProgrammerEngine.operate(a, b, ProgrammerEngine.Operation.OR, ProgrammerEngine.Width.W8))
    }
}
