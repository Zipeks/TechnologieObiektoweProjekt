package pl.edu.agh.to.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class DoctorRepositoryTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Test
    void shouldReturnTrueWhenDoctorWithPwzExists() {
        doctorRepository.saveAndFlush(
                new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY)
        );

        assertTrue(doctorRepository.existsByPwz(new Pwz("3123456")));
    }

    @Test
    void shouldReturnFalseWhenNoDoctorsExist() {
        assertFalse(doctorRepository.existsByPwz(new Pwz("3123456")));
    }

    @Test
    void shouldReturnFalseWhenOnlyOtherDoctorExists() {
        doctorRepository.saveAndFlush(
                new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY)
        );

        assertFalse(doctorRepository.existsByPwz(new Pwz("6000001")));
    }

    @Test
    void shouldReturnFalseAfterDoctorIsDeleted() {
        Doctor doctor = doctorRepository.saveAndFlush(
                new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY)
        );
        assertTrue(doctorRepository.existsByPwz(new Pwz("3123456")));

        doctorRepository.delete(doctor);
        doctorRepository.flush();

        assertFalse(doctorRepository.existsByPwz(new Pwz("3123456")));
    }
}
