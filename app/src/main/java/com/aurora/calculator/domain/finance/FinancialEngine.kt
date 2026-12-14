package com.aurora.calculator.domain.finance

import kotlin.math.pow
import java.time.LocalDate
import java.time.Period
import kotlin.math.roundToLong

object FinancialEngine {
    data class GstResult(val tax: Double, val total: Double, val baseAmount: Double, val cgst: Double, val sgst: Double, val igst: Double)
    data class EmiResult(val monthlyEmi: Double, val totalInterest: Double, val totalPayment: Double, val principal: Double)
    data class DiscountResult(val discountAmount: Double, val finalPrice: Double)
    data class AgeResult(val years: Int, val months: Int, val days: Int)

    private fun requireFinitePositive(value: Double, name: String, allowZero: Boolean = false) {
        if (!value.isFinite() || if (allowZero) value < 0.0 else value <= 0.0) {
            throw IllegalArgumentException("$name must be ${if (allowZero) "zero or greater" else "greater than zero"}")
        }
    }

    fun gst(amount: Double, ratePercent: Double, inclusive: Boolean, interstate: Boolean): GstResult {
        requireFinitePositive(amount, "Amount")
        requireFinitePositive(ratePercent, "GST rate", allowZero = true)
        requireFinitePositive(100.0 + ratePercent, "GST denominator")
        val base = if (inclusive) amount / (1.0 + ratePercent / 100.0) else amount
        val tax = if (inclusive) amount - base else base * ratePercent / 100.0
        return GstResult(tax, base + tax, base, if (interstate) 0.0 else tax / 2.0,
            if (interstate) 0.0 else tax / 2.0, if (interstate) tax else 0.0)
    }

    fun emi(principal: Double, annualRatePercent: Double, months: Int): EmiResult {
        requireFinitePositive(principal, "Principal")
        requireFinitePositive(annualRatePercent, "Interest rate", allowZero = true)
        if (months !in 1..1200) throw IllegalArgumentException("Duration must be between 1 and 1200 months")
        val monthlyRate = annualRatePercent / 1200.0
        val payment = if (monthlyRate == 0.0) principal / months else {
            val growth = (1.0 + monthlyRate).pow(months)
            principal * monthlyRate * growth / (growth - 1.0)
        }
        val total = payment * months
        if (!payment.isFinite() || !total.isFinite()) throw IllegalArgumentException("EMI is outside the supported range")
        return EmiResult(payment, total - principal, total, principal)
    }

    fun discount(originalPrice: Double, discountPercent: Double): DiscountResult {
        requireFinitePositive(originalPrice, "Original price")
        if (!discountPercent.isFinite() || discountPercent !in 0.0..100.0) throw IllegalArgumentException("Discount must be between 0% and 100%")
        val amount = originalPrice * discountPercent / 100.0
        return DiscountResult(amount, originalPrice - amount)
    }

    fun tip(bill: Double, tipPercent: Double, people: Int): Pair<Double, Double> {
        requireFinitePositive(bill, "Bill")
        requireFinitePositive(tipPercent, "Tip percentage", allowZero = true)
        if (people !in 1..1000) throw IllegalArgumentException("People must be between 1 and 1000")
        val tip = bill * tipPercent / 100.0
        return tip to ((bill + tip) / people)
    }

    fun percentageOf(value: Double, percent: Double): Double {
        if (!value.isFinite() || !percent.isFinite()) throw IllegalArgumentException("Enter valid numbers")
        return value * percent / 100.0
    }

    fun percentageChange(from: Double, to: Double): Double {
        requireFinitePositive(from, "Starting value")
        if (!to.isFinite()) throw IllegalArgumentException("Ending value must be valid")
        return (to - from) / from * 100.0
    }

    /** Symmetric percentage difference relative to the arithmetic mean of both magnitudes. */
    fun percentageDifference(first: Double, second: Double): Double {
        if (!first.isFinite() || !second.isFinite()) throw IllegalArgumentException("Enter valid values")
        val scale = maxOf(kotlin.math.abs(first), kotlin.math.abs(second))
        if (scale == 0.0) throw IllegalArgumentException("Percentage difference is undefined when both values are zero")
        val scaledFirst = first / scale
        val scaledSecond = second / scale
        val scaledMeanMagnitude = (kotlin.math.abs(scaledFirst) + kotlin.math.abs(scaledSecond)) / 2.0
        return kotlin.math.abs(scaledFirst - scaledSecond) / scaledMeanMagnitude * 100.0
    }

    fun simpleInterest(principal: Double, annualRate: Double, years: Double): Double {
        requireFinitePositive(principal, "Principal")
        requireFinitePositive(annualRate, "Rate", allowZero = true)
        requireFinitePositive(years, "Time", allowZero = true)
        return principal * annualRate * years / 100.0
    }

    fun compoundAmount(principal: Double, annualRate: Double, years: Double, compoundsPerYear: Int = 1): Double {
        requireFinitePositive(principal, "Principal")
        requireFinitePositive(annualRate, "Rate", allowZero = true)
        requireFinitePositive(years, "Time", allowZero = true)
        if (compoundsPerYear !in 1..365) throw IllegalArgumentException("Compounding frequency must be between 1 and 365")
        return principal * (1.0 + annualRate / (100.0 * compoundsPerYear)).pow(compoundsPerYear * years)
    }

    fun profitLoss(costPrice: Double, sellingPrice: Double): Pair<Double, Double> {
        requireFinitePositive(costPrice, "Cost price")
        if (!sellingPrice.isFinite() || sellingPrice < 0.0) throw IllegalArgumentException("Selling price must be zero or greater")
        val difference = sellingPrice - costPrice
        return difference to (difference / costPrice * 100.0)
    }

    fun average(values: List<Double>): Double {
        if (values.isEmpty() || values.any { !it.isFinite() }) throw IllegalArgumentException("Enter at least one valid number")
        return values.average()
    }

    fun ratio(first: Double, second: Double): Pair<Long, Long> {
        if (!first.isFinite() || !second.isFinite() || first <= 0 || second <= 0) throw IllegalArgumentException("Both ratio values must be positive")
        val a = (first * 1_000_000).roundToLong()
        val b = (second * 1_000_000).roundToLong()
        val gcd = gcd(a, b)
        return (a / gcd) to (b / gcd)
    }

    fun age(birthDate: LocalDate, asOfDate: LocalDate = LocalDate.now()): AgeResult {
        if (birthDate.isAfter(asOfDate)) throw IllegalArgumentException("Birth date cannot be in the future")
        val period = Period.between(birthDate, asOfDate)
        return AgeResult(period.years, period.months, period.days)
    }

    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)
}
