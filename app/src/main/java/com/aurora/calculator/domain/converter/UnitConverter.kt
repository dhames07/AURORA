package com.aurora.calculator.domain.converter

object UnitConverter {
    enum class Category(val label: String) {
        LENGTH("Length"), MASS("Mass"), TEMPERATURE("Temperature"), AREA("Area"), VOLUME("Volume"),
        SPEED("Speed"), TIME("Time"), DATA("Data"), ENERGY("Energy"), POWER("Power"),
        PRESSURE("Pressure"), FORCE("Force"), ANGLE("Angle"), FREQUENCY("Frequency")
    }

    data class Unit(val id: String, val label: String, val symbol: String, val factor: Double, val offset: Double = 0.0)

    private val catalog: Map<Category, List<Unit>> = mapOf(
        Category.LENGTH to listOf(u("m","Meter","m",1.0),u("km","Kilometer","km",1000.0),u("cm","Centimeter","cm",0.01),u("mm","Millimeter","mm",0.001),u("mi","Mile","mi",1609.344),u("yd","Yard","yd",0.9144),u("ft","Foot","ft",0.3048),u("in","Inch","in",0.0254),u("nm","Nautical mile","nmi",1852.0)),
        Category.MASS to listOf(u("kg","Kilogram","kg",1.0),u("g","Gram","g",0.001),u("mg","Milligram","mg",0.000001),u("lb","Pound","lb",0.45359237),u("oz","Ounce","oz",0.028349523125),u("t","Metric tonne","t",1000.0)),
        Category.TEMPERATURE to listOf(u("c","Celsius","°C",1.0,273.15),u("f","Fahrenheit","°F",5.0/9.0,255.3722222222),u("k","Kelvin","K",1.0,0.0)),
        Category.AREA to listOf(u("m2","Square meter","m²",1.0),u("km2","Square kilometer","km²",1_000_000.0),u("ha","Hectare","ha",10_000.0),u("acre","Acre","ac",4046.8564224),u("ft2","Square foot","ft²",0.09290304),u("in2","Square inch","in²",0.00064516)),
        Category.VOLUME to listOf(u("l","Liter","L",1.0),u("ml","Milliliter","mL",0.001),u("m3","Cubic meter","m³",1000.0),u("galus","US gallon","US gal",3.785411784),u("galuk","Imperial gallon","Imp gal",4.54609),u("cup","US cup","cup",0.2365882365),u("floz","US fluid ounce","fl oz",0.02957352956)),
        Category.SPEED to listOf(u("mps","Meters/second","m/s",1.0),u("kph","Kilometers/hour","km/h",1.0/3.6),u("mph","Miles/hour","mph",0.44704),u("knot","Knot","kn",0.5144444444),u("fps","Feet/second","ft/s",0.3048)),
        Category.TIME to listOf(u("s","Second","s",1.0),u("ms","Millisecond","ms",0.001),u("min","Minute","min",60.0),u("h","Hour","h",3600.0),u("day","Day","d",86400.0),u("week","Week","wk",604800.0),u("year","Julian year","yr",31557600.0)),
        Category.DATA to listOf(u("b","Byte","B",1.0),u("kb","Kilobyte","KB",1000.0),u("mb","Megabyte","MB",1_000_000.0),u("gb","Gigabyte","GB",1_000_000_000.0),u("tb","Terabyte","TB",1e12),u("kib","Kibibyte","KiB",1024.0),u("mib","Mebibyte","MiB",1_048_576.0),u("gib","Gibibyte","GiB",1_073_741_824.0)),
        Category.ENERGY to listOf(u("j","Joule","J",1.0),u("kj","Kilojoule","kJ",1000.0),u("cal","Calorie","cal",4.184),u("kcal","Kilocalorie","kcal",4184.0),u("wh","Watt hour","Wh",3600.0),u("kwh","Kilowatt hour","kWh",3_600_000.0),u("ev","Electronvolt","eV",1.602176634e-19)),
        Category.POWER to listOf(u("w","Watt","W",1.0),u("kw","Kilowatt","kW",1000.0),u("mw","Megawatt","MW",1_000_000.0),u("hp","Mechanical horsepower","hp",745.6998716)),
        Category.PRESSURE to listOf(u("pa","Pascal","Pa",1.0),u("kpa","Kilopascal","kPa",1000.0),u("bar","Bar","bar",100000.0),u("atm","Atmosphere","atm",101325.0),u("psi","Pounds/sq inch","psi",6894.757293)),
        Category.FORCE to listOf(u("n","Newton","N",1.0),u("kn","Kilonewton","kN",1000.0),u("lbf","Pound-force","lbf",4.4482216153),u("kgf","Kilogram-force","kgf",9.80665)),
        Category.ANGLE to listOf(u("rad","Radian","rad",1.0),u("deg","Degree","°",Math.PI/180.0),u("grad","Gradian","gon",Math.PI/200.0),u("turn","Turn","turn",2.0*Math.PI)),
        Category.FREQUENCY to listOf(u("hz","Hertz","Hz",1.0),u("khz","Kilohertz","kHz",1000.0),u("mhz","Megahertz","MHz",1_000_000.0),u("ghz","Gigahertz","GHz",1_000_000_000.0))
    )

    private fun u(id: String, label: String, symbol: String, factor: Double, offset: Double = 0.0) = Unit(id, label, symbol, factor, offset)

    fun categories(): List<Category> = Category.entries
    fun units(category: Category): List<Unit> = catalog[category].orEmpty()

    fun convert(value: Double, category: Category, fromId: String, toId: String): Double {
        if (!value.isFinite()) throw IllegalArgumentException("Enter a valid number")
        val units = units(category)
        val from = units.find { it.id == fromId } ?: throw IllegalArgumentException("Unknown source unit")
        val to = units.find { it.id == toId } ?: throw IllegalArgumentException("Unknown target unit")
        val base = value * from.factor + from.offset
        val result = (base - to.offset) / to.factor
        if (!result.isFinite()) throw IllegalArgumentException("Conversion is outside the supported range")
        return result
    }
}
