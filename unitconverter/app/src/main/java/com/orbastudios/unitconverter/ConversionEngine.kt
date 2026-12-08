package com.orbastudios.unitconverter

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class UnitCategory { LENGTH, WEIGHT, TEMPERATURE, DATA_STORAGE, AREA, SPEED }

data class UnitItem(val id: String, val symbol: String, val nameEn: String, val nameTr: String,
    val category: UnitCategory, val numToBase: BigDecimal, val denToBase: BigDecimal = BigDecimal.ONE)

object ConversionEngine {
    private val MC = MathContext(34, RoundingMode.HALF_UP)
    private fun u(id:String,symbol:String,en:String,tr:String,c:UnitCategory,n:String,d:String="1") =
        UnitItem(id,symbol,en,tr,c,BigDecimal(n),BigDecimal(d))
    val allUnits: List<UnitItem> = listOf(
        u("m","m","Meter","Metre",UnitCategory.LENGTH,"1"),
        u("km","km","Kilometer","Kilometre",UnitCategory.LENGTH,"1000"),
        u("cm","cm","Centimeter","Santimetre",UnitCategory.LENGTH,"1","100"),
        u("mm","mm","Millimeter","Milimetre",UnitCategory.LENGTH,"1","1000"),
        u("in","in","Inch","İnç",UnitCategory.LENGTH,"254","10000"),
        u("ft","ft","Foot","Fit",UnitCategory.LENGTH,"3048","10000"),
        u("mi","mi","Mile","Mil",UnitCategory.LENGTH,"1609344","1000"),
        u("kg","kg","Kilogram","Kilogram",UnitCategory.WEIGHT,"1"),
        u("g","g","Gram","Gram",UnitCategory.WEIGHT,"1","1000"),
        u("mg","mg","Milligram","Miligram",UnitCategory.WEIGHT,"1","1000000"),
        u("t","t","Metric Ton","Ton",UnitCategory.WEIGHT,"1000"),
        u("lb","lb","Pound","Libre (Pound)",UnitCategory.WEIGHT,"45359237","100000000"),
        u("oz","oz","Ounce","Ons",UnitCategory.WEIGHT,"28349523125","1000000000000"),
        u("c","°C","Celsius","Santigrat",UnitCategory.TEMPERATURE,"1"),
        u("f","°F","Fahrenheit","Fahrenhayt",UnitCategory.TEMPERATURE,"1"),
        u("k","K","Kelvin","Kelvin",UnitCategory.TEMPERATURE,"1"),
        u("b","B","Byte","Bayt",UnitCategory.DATA_STORAGE,"1"),
        u("kb","KB","Kilobyte (1000 B)","Kilobayt (1000 B)",UnitCategory.DATA_STORAGE,"1000"),
        u("mb","MB","Megabyte (1000² B)","Megabayt (1000² B)",UnitCategory.DATA_STORAGE,"1000000"),
        u("gb","GB","Gigabyte (1000³ B)","Gigabayt (1000³ B)",UnitCategory.DATA_STORAGE,"1000000000"),
        u("tb","TB","Terabyte (1000⁴ B)","Terabayt (1000⁴ B)",UnitCategory.DATA_STORAGE,"1000000000000"),
        u("kib","KiB","Kibibyte (1024 B)","Kibibayt (1024 B)",UnitCategory.DATA_STORAGE,"1024"),
        u("mib","MiB","Mebibyte (1024² B)","Mebibayt (1024² B)",UnitCategory.DATA_STORAGE,"1048576"),
        u("gib","GiB","Gibibyte (1024³ B)","Gibibayt (1024³ B)",UnitCategory.DATA_STORAGE,"1073741824"),
        u("tib","TiB","Tebibyte (1024⁴ B)","Tebibayt (1024⁴ B)",UnitCategory.DATA_STORAGE,"1099511627776"),
        u("sqm","m²","Square Meter","Metrekare",UnitCategory.AREA,"1"),
        u("sqkm","km²","Square Kilometer","Kilometrekare",UnitCategory.AREA,"1000000"),
        u("ha","ha","Hectare","Hektar",UnitCategory.AREA,"10000"),
        u("sqft","ft²","Square Foot","Fitkare",UnitCategory.AREA,"9290304","100000000"),
        u("mps","m/s","Meters/sec","Metre/sn",UnitCategory.SPEED,"1"),
        u("kmh","km/h","Kilometers/hour","Kilometre/saat",UnitCategory.SPEED,"1000","3600"),
        u("mph","mph","Miles/hour","Mil/saat",UnitCategory.SPEED,"1609344","3600000")
    )
    fun unitsFor(category: UnitCategory) = allUnits.filter { it.category == category }
    private val decimalInput = Regex("[+-]?(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)")
    fun parseDisplayInput(input: String): BigDecimal? {
        if (input.length > 24) return null
        val trimmed=input.trim()
        if (!decimalInput.matches(trimmed)) return null
        return trimmed.replace(',', '.').toBigDecimalOrNull()
    }
    fun convert(value: BigDecimal, from: UnitItem, to: UnitItem): BigDecimal {
        require(from.category == to.category)
        if (from.id == to.id) return normalize(value)
        if (from.category == UnitCategory.TEMPERATURE) return normalize(convertTemperature(value,from.id,to.id))
        val numerator=value.multiply(from.numToBase).multiply(to.denToBase)
        val denominator=from.denToBase.multiply(to.numToBase)
        val raw=numerator.divide(denominator,MC)
        val rounded=numerator.divide(denominator,10,RoundingMode.HALF_UP)
        return normalize(if(rounded.signum()==0 && raw.signum()!=0) raw else rounded)
    }
    private fun normalize(bd:BigDecimal):BigDecimal {
        val stripped=bd.stripTrailingZeros()
        return if(stripped.compareTo(BigDecimal.ZERO)==0) BigDecimal.ZERO else stripped
    }
    private fun convertTemperature(value:BigDecimal,fromId:String,toId:String):BigDecimal {
        val celsius=when(fromId){
            "c"->value
            "f"->value.subtract(BigDecimal("32"),MC).multiply(BigDecimal("5"),MC).divide(BigDecimal("9"),12,RoundingMode.HALF_UP)
            "k"->value.subtract(BigDecimal("273.15"),MC)
            else->throw IllegalArgumentException("Unknown temperature unit")
        }
        return when(toId){
            "c"->celsius
            "f"->celsius.multiply(BigDecimal("9"),MC).divide(BigDecimal("5"),12,RoundingMode.HALF_UP).add(BigDecimal("32"),MC)
            "k"->celsius.add(BigDecimal("273.15"),MC)
            else->throw IllegalArgumentException("Unknown temperature unit")
        }
    }
}
