package com.casaoro.studio

import org.junit.Assert.assertEquals
import org.junit.Test

class BaselineUnitTest {
    @Test
    fun baselineSanityCheck() {
        assertEquals("CasaOro Studio", "CasaOro" + " Studio")
    }
}
