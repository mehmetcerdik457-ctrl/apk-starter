package com.orbastudios.unitconverter
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class ConversionEngineTest {
    private fun unit(id:String)=ConversionEngine.allUnits.first { it.id==id }
    private fun check(value:String,from:String,to:String,expected:String) {
        assertEquals(expected,ConversionEngine.convert(BigDecimal(value),unit(from),unit(to)).toPlainString())
    }
    @Test fun length_allDirections(){check("2.5","km","m","2500");check("1","in","cm","2.54");check("1","mi","m","1609.344")}
    @Test fun weight_allDirections(){check("1.5","kg","g","1500");check("1","kg","lb","2.2046226218");check("1","lb","oz","16")}
    @Test fun temperature_allScales(){check("100","c","f","212");check("32","f","c","0");check("0","c","k","273.15");check("-40","c","f","-40")}
    @Test fun dataStorage_siDecimalVsIecBinary(){check("1","kb","b","1000");check("2","gb","mb","2000");check("1","kib","b","1024");check("2","gib","mib","2048");check("1","gib","gb","1.073741824")}
    @Test fun area_allDirections(){check("1","ha","sqm","10000");check("1","sqkm","ha","100");check("1","sqft","sqm","0.09290304")}
    @Test fun speed_exactRationalPrecision(){check("36","kmh","mps","10");check("10","mps","kmh","36");check("72","kmh","mps","20");check("1","mph","mps","0.44704")}
    @Test fun verySmallNonzeroValuesArePreserved(){check("1","b","tb","0.000000000001");check("0.000000001","m","km","0.000000000001")}
    @Test(expected=IllegalArgumentException::class) fun crossCategory_throwsException(){ConversionEngine.convert(BigDecimal.ONE,unit("m"),unit("kg"))}
    @Test fun displayInputDoesNotExpandUnboundedExponents(){for(input in listOf("1e2147483647","1e-2147483647","1,2.3","NaN","1".repeat(25))) assertNull(input,ConversionEngine.parseDisplayInput(input))}
    @Test fun displayInputAcceptsTurkishAndEnglishDecimals(){assertEquals(BigDecimal("-12.5"),ConversionEngine.parseDisplayInput(" -12,5 "));assertEquals(BigDecimal("0.25"),ConversionEngine.parseDisplayInput(".25"));assertEquals(BigDecimal("12.5"),ConversionEngine.parseDisplayInput("+12.5"))}
}
