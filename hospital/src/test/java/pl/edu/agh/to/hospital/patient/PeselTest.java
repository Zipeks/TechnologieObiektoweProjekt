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
            "00222900115", // 2000-02-29 (leap century year)
            "90010100030", // 1990-01-01 (check digit 0)
            "00010100008", // 1900-01-01 (1900s lower month bound: 01)
            "99123100003", // 1999-12-31 (1900s upper month bound: 12)
            "00210100004", // 2000-01-01 (2000s lower month bound: 21)
            "99323100009", // 2099-12-31 (2000s upper month bound: 32, check digit 9)
            "00410100000", // 2100-01-01 (2100s lower month bound: 41, check digit 0)
            "99523100005", // 2199-12-31 (2100s upper month bound: 52)
            "00610100006", // 2200-01-01 (2200s lower month bound: 61)
            "99723100001", // 2299-12-31 (2200s upper month bound: 72, check digit 1)
            "00810100002", // 1800-01-01 (1800s lower month bound: 81)
            "99923100007", // 1899-12-31 (1800s upper month bound: 92)
            "00022800006", // 1900-02-28 (non-leap century max Feb day)
            "04243000005"  // 2004-04-30 (30-day month max day)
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
            " 4405140135",  // leading space (11 chars)
            "4405140135 "   // trailing space (11 chars)
    })
    void shouldThrowExceptionWhenFormatIsInvalid(String invalidValue) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Pesel(invalidValue)
        );
        assertEquals("PESEL must consist of exactly 11 digits", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "90000100008", // monthPart 00 (just below 01)
            "90130100004", // monthPart 13 (just above 12)
            "90200100004", // monthPart 20 (just below 21)
            "90330100000", // monthPart 33 (just above 32)
            "90400100000", // monthPart 40 (just below 41)
            "90530100006", // monthPart 53 (just above 52)
            "90600100006", // monthPart 60 (just below 61)
            "90730100002", // monthPart 73 (just above 72)
            "90800100002", // monthPart 80 (just below 81)
            "90930100008", // monthPart 93 (just above 92)
            "90990100004", // monthPart 99 (max 2-digit invalid month)
            "90010000002", // day 00 (below 01)
            "90013200003", // day 32 in January (above 31)
            "90043100009", // day 31 in April (above 30)
            "90023000000", // Feb 30
            "00022900003", // 1900-02-29 (non-leap century)
            "01222900006", // 2001-02-29 (non-leap year)
            "00422900005", // 2100-02-29 (non-leap century)
            "00622900001", // 2200-02-29 (non-leap century)
            "00822900007"  // 1800-02-29 (non-leap century)
    })
    void shouldThrowExceptionWhenBirthDateIsInvalid(String invalidValue) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Pesel(invalidValue)
        );
        assertEquals("PESEL contains an invalid birth date", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "44051401358", // expected 9, actual 8
            "90010100031", // expected 0, actual 1
            "90010100039", // expected 0, actual 9
            "99323100008", // expected 9, actual 8
            "99323100000"  // expected 9, actual 0
    })
    void shouldThrowExceptionWhenChecksumIsInvalid(String invalidValue) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Pesel(invalidValue)
        );
        assertEquals("PESEL has an invalid checksum", exception.getMessage());
    }

    @Test
    void shouldImplementValueEquality() {
        Pesel first = new Pesel("44051401359");
        Pesel second = new Pesel("44051401359");
        Pesel different = new Pesel("02270803624");

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
        assertNotEquals(first, null);
        assertNotEquals(first, "44051401359");
    }
}
