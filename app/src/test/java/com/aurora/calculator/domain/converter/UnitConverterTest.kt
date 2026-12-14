package com.aurora.calculator.domain.converter

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {
    @Test fun lengthAndTemperature() {
        assertEquals(1.0, UnitConverter.convert(1000.0, UnitConverter.Category.LENGTH, "m", "km"), 1e-10)
        assertEquals(32.0, UnitConverter.convert(0.0, UnitConverter.Category.TEMPERATURE, "c", "f"), 1e-8)
        assertEquals(0.0, UnitConverter.convert(32.0, UnitConverter.Category.TEMPERATURE, "f", "c"), 1e-8)
    }
}
