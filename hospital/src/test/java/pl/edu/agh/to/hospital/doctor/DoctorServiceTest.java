package pl.edu.agh.to.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.hospital.duty.DutyRepository;
import pl.edu.agh.to.hospital.exception.ResourceInUseException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    private static final String VALID_PWZ = "3123456";

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DutyRepository dutyRepository;
    @InjectMocks
    private DoctorService doctorService;

    private final Doctor doctor = new Doctor("Anna", "Nowak", new Pwz(VALID_PWZ), MedicalSpecialty.CARDIOLOGY);

    @Test
    void shouldDeleteDoctorWhenNoDutiesAssigned() {
        when(doctorRepository.findByPwz(new Pwz(VALID_PWZ))).thenReturn(Optional.of(doctor));
        when(dutyRepository.existsByDoctor(doctor)).thenReturn(false);

        doctorService.deleteDoctorByPwz(VALID_PWZ);

        verify(dutyRepository).existsByDoctor(doctor);
        verify(doctorRepository).delete(doctor);
    }

    @Test
    void shouldThrowResourceInUseWhenDeletingDoctorWithAssignedDuties() {
        when(doctorRepository.findByPwz(new Pwz(VALID_PWZ))).thenReturn(Optional.of(doctor));
        when(dutyRepository.existsByDoctor(doctor)).thenReturn(true);

        assertThrows(ResourceInUseException.class, () -> doctorService.deleteDoctorByPwz(VALID_PWZ));

        verify(doctorRepository, never()).delete(any());
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentDoctor() {
        when(doctorRepository.findByPwz(new Pwz(VALID_PWZ))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> doctorService.deleteDoctorByPwz(VALID_PWZ));

        verifyNoInteractions(dutyRepository);
        verify(doctorRepository, never()).delete(any());
    }

    @Test
    void shouldThrowIllegalArgumentWhenDeletingDoctorWithInvalidPwz() {
        assertThrows(IllegalArgumentException.class, () -> doctorService.deleteDoctorByPwz("invalid"));

        verifyNoInteractions(doctorRepository, dutyRepository);
    }
}
