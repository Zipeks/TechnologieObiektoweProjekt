package pl.edu.agh.to.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PwzTest {

    @ParameterizedTest
    @ValueSource(strings = {"3123456", "6000001"})
    void shouldCreatePwzWhenValid(String value) {
        Pwz pwz = new Pwz(value);

        assertEquals(value, pwz.getValue());
        assertEquals(value, pwz.toString());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "0123456",  // leading zero
            "312345",   // too short (6 digits)
            "31234567", // too long (8 digits)
            "312345A",  // non-digit character
            "3123456P", // letter suffix
            "4123456",  // invalid checksum
            "1000101"   // checksum remainder 10 (invalid)
    })
    void shouldThrowExceptionWhenPwzIsInvalid(String invalidValue) {
        assertThrows(IllegalArgumentException.class, () -> new Pwz(invalidValue));
    }

    @Test
    void shouldImplementValueEquality() {
        Pwz first = new Pwz("3123456");
        Pwz second = new Pwz("3123456");
        Pwz different = new Pwz("6000001");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
