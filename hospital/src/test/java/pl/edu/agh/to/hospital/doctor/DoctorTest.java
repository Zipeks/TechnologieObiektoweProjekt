package pl.edu.agh.to.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DoctorTest {

    private static final Pwz VALID_PWZ = new Pwz("3123456");

    @Test
    void shouldCreateDoctorAndTrimFields() {
        Doctor doctor = new Doctor("  Anna  ", "  Nowak  ", VALID_PWZ, MedicalSpecialty.CARDIOLOGY);
        assertNull(doctor.getId());
        assertEquals("Anna", doctor.getName());
        assertEquals("Nowak", doctor.getSurname());
        assertEquals(new Pwz("3123456"), doctor.getPwz());
        assertEquals(MedicalSpecialty.CARDIOLOGY, doctor.getMedicalSpecialty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldThrowExceptionWhenNameIsBlank(String invalidName) {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor(invalidName, "Nowak", VALID_PWZ, MedicalSpecialty.CARDIOLOGY));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldThrowExceptionWhenSurnameIsBlank(String invalidSurname) {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor("Anna", invalidSurname, VALID_PWZ, MedicalSpecialty.CARDIOLOGY));
    }

    @Test
    void shouldThrowExceptionWhenPwzIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor("Anna", "Nowak", null, MedicalSpecialty.CARDIOLOGY));
    }

    @Test
    void shouldThrowExceptionWhenMedicalSpecialtyIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Doctor("Anna", "Nowak", VALID_PWZ, null));
    }
}
