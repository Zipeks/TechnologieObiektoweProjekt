package pl.edu.agh.to.hospital.patient;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    @Test
    void shouldReturnTrueWhenPatientWithPeselExists() {
        patientRepository.saveAndFlush(new Patient("Jan", "Kowalski", new Pesel("44051401359")));

        assertTrue(patientRepository.existsByPesel(new Pesel("44051401359")));
    }

    @Test
    void shouldReturnFalseWhenNoPatientsExist() {
        assertFalse(patientRepository.existsByPesel(new Pesel("44051401359")));
    }

    @Test
    void shouldReturnFalseWhenOnlyOtherPatientExists() {
        patientRepository.saveAndFlush(new Patient("Jan", "Kowalski", new Pesel("44051401359")));

        assertFalse(patientRepository.existsByPesel(new Pesel("02270803624")));
    }

    @Test
    void shouldReturnFalseAfterPatientIsDeleted() {
        Patient patient = patientRepository.saveAndFlush(
                new Patient("Jan", "Kowalski", new Pesel("44051401359"))
        );
        assertTrue(patientRepository.existsByPesel(new Pesel("44051401359")));

        patientRepository.delete(patient);
        patientRepository.flush();

        assertFalse(patientRepository.existsByPesel(new Pesel("44051401359")));
    }
}
