package pl.edu.agh.to.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.hospital.doctor.dto.CreateDoctorRequest;
import pl.edu.agh.to.hospital.duty.DutyRepository;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceInUseException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    void shouldCreateDoctorWhenPwzIsUnique() {
        when(doctorRepository.existsByPwz(new Pwz(VALID_PWZ))).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Doctor created = doctorService.createDoctor(
                new CreateDoctorRequest("Anna", "Nowak", VALID_PWZ, MedicalSpecialty.CARDIOLOGY)
        );

        ArgumentCaptor<Doctor> saved = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorRepository).save(saved.capture());
        assertSame(saved.getValue(), created);
        assertEquals("Anna", created.getName());
        assertEquals("Nowak", created.getSurname());
        assertEquals(new Pwz(VALID_PWZ), created.getPwz());
        assertEquals(MedicalSpecialty.CARDIOLOGY, created.getMedicalSpecialty());
    }

    @Test
    void shouldThrowAlreadyExistsWhenCreatingDoctorWithDuplicatePwz() {
        when(doctorRepository.existsByPwz(new Pwz(VALID_PWZ))).thenReturn(true);
        CreateDoctorRequest request = new CreateDoctorRequest("Jan", "Kowalski", VALID_PWZ, MedicalSpecialty.NEUROLOGY);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> doctorService.createDoctor(request)
        );

        assertEquals("Doctor with PWZ " + VALID_PWZ + " already exists", exception.getMessage());
        verify(doctorRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentAndNotQueryRepositoryWhenCreatingDoctorWithInvalidPwz() {
        CreateDoctorRequest request = new CreateDoctorRequest("Anna", "Nowak", "1123456", MedicalSpecialty.CARDIOLOGY);

        assertThrows(IllegalArgumentException.class, () -> doctorService.createDoctor(request));

        verifyNoInteractions(doctorRepository, dutyRepository);
    }

    @Test
    void shouldThrowIllegalArgumentAndNotSaveWhenCreatingDoctorWithoutSpecialty() {
        when(doctorRepository.existsByPwz(new Pwz(VALID_PWZ))).thenReturn(false);
        CreateDoctorRequest request = new CreateDoctorRequest("Anna", "Nowak", VALID_PWZ, null);

        assertThrows(IllegalArgumentException.class, () -> doctorService.createDoctor(request));

        verify(doctorRepository, never()).save(any());
    }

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
