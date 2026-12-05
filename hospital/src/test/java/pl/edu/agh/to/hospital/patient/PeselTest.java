package pl.edu.agh.to.hospital.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PeselTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "44051401359", // 1944-05-14
            "02270803624", // 2002-07-08 (leading zero)
            "00222900115", // 2000-02-29 (leap year)
            "90010100030", // 1990-01-01 (check digit 0)
            "99923100007"  // 1899-12-31
    })
    void shouldCreatePeselWhenValid(String value) {
        Pesel pesel = new Pesel(value);

        assertEquals(value, pesel.getValue());
        assertEquals(value, pesel.toString());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "4405140135",   // too short (10 digits)
            "440514013590", // too long (12 digits)
            "4405140135a",  // non-digit character
            "90130100000",  // invalid month (13)
            "90023000000",  // invalid day (Feb 30)
            "01222900000",  // invalid leap day (2001-02-29)
            "44051401358"   // invalid checksum
    })
    void shouldThrowExceptionWhenPeselIsInvalid(String invalidValue) {
        assertThrows(IllegalArgumentException.class, () -> new Pesel(invalidValue));
    }

    @Test
    void shouldImplementValueEquality() {
        Pesel first = new Pesel("44051401359");
        Pesel second = new Pesel("44051401359");
        Pesel different = new Pesel("02270803624");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
