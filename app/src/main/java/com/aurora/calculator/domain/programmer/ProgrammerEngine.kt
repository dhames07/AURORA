package com.aurora.calculator.domain.programmer

import java.math.BigInteger

object ProgrammerEngine {
    enum class Base(val radix: Int, val label: String) { BIN(2,"BIN"), OCT(8,"OCT"), DEC(10,"DEC"), HEX(16,"HEX") }
    enum class Width(val bits: Int) { W8(8), W16(16), W32(32), W64(64) }
    enum class Operation { AND, OR, XOR, NOT, SHL, SHR }

    data class Display(val binary: String, val octal: String, val decimal: String, val hex: String)

    fun parse(input: String, base: Base): BigInteger {
        val clean = input.trim().replace("_", "")
        if (clean.isEmpty()) throw IllegalArgumentException("Enter a value")
        return try { BigInteger(clean, base.radix) } catch (_: NumberFormatException) { throw IllegalArgumentException("Invalid ${base.label} value") }
    }

    fun normalize(value: BigInteger, width: Width): BigInteger {
        val mask = BigInteger.ONE.shiftLeft(width.bits).subtract(BigInteger.ONE)
        return value.and(mask)
    }

    fun display(value: BigInteger, width: Width): Display {
        val normalized = normalize(value, width)
        return Display(pad(normalized.toString(2), width.bits), pad(normalized.toString(8), ((width.bits + 2) / 3)), normalized.toString(10), normalized.toString(16).uppercase())
    }

    fun operate(left: BigInteger, right: BigInteger, operation: Operation, width: Width): BigInteger {
        val a = normalize(left, width)
        val b = normalize(right, width)
        val result = when (operation) {
            Operation.AND -> a.and(b)
            Operation.OR -> a.or(b)
            Operation.XOR -> a.xor(b)
            Operation.NOT -> a.not()
            Operation.SHL -> a.shiftLeft(shiftCount(b, width))
            Operation.SHR -> a.shiftRight(shiftCount(b, width))
        }
        return normalize(result, width)
    }

    private fun shiftCount(value: BigInteger, width: Width): Int {
        val count = try { value.intValueExact() } catch (_: ArithmeticException) { width.bits }
        return count.coerceIn(0, width.bits)
    }

    private fun pad(value: String, minLength: Int): String = value.padStart(minLength, '0')
}
