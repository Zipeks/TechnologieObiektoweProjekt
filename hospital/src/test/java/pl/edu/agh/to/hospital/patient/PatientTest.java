package pl.edu.agh.to.hospital.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    private static final Pesel VALID_PESEL = new Pesel("44051401359");

    @Test
    void shouldCreatePatientAndTrimFields() {
        Patient patient = new Patient("  Jan  ", "  Kowalski  ", VALID_PESEL);

        assertNull(patient.getId());
        assertEquals("Jan", patient.getName());
        assertEquals("Kowalski", patient.getSurname());
        assertEquals(new Pesel("44051401359"), patient.getPesel());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldThrowExceptionWhenNameIsBlank(String invalidName) {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient(invalidName, "Kowalski", VALID_PESEL));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldThrowExceptionWhenSurnameIsBlank(String invalidSurname) {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("Jan", invalidSurname, VALID_PESEL));
    }

    @Test
    void shouldThrowExceptionWhenPeselIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("Jan", "Kowalski", null));
    }
}
