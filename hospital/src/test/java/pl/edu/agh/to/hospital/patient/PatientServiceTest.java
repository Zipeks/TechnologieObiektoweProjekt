package pl.edu.agh.to.hospital.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.patient.dto.CreatePatientRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    private static final String VALID_PESEL = "44051401359";

    @Mock
    private PatientRepository patientRepository;
    @InjectMocks
    private PatientService patientService;

    private final Patient patient = new Patient("Jan", "Kowalski", new Pesel(VALID_PESEL));

    @Test
    void shouldCreatePatientWhenPeselIsUnique() {
        when(patientRepository.existsByPesel(new Pesel(VALID_PESEL))).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Patient created = patientService.createPatient(new CreatePatientRequest("Jan", "Kowalski", VALID_PESEL));

        ArgumentCaptor<Patient> saved = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(saved.capture());
        assertSame(saved.getValue(), created);
        assertEquals("Jan", created.getName());
        assertEquals("Kowalski", created.getSurname());
        assertEquals(new Pesel(VALID_PESEL), created.getPesel());
    }

    @Test
    void shouldThrowAlreadyExistsWhenCreatingPatientWithDuplicatePesel() {
        when(patientRepository.existsByPesel(new Pesel(VALID_PESEL))).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> patientService.createPatient(new CreatePatientRequest("Anna", "Nowak", VALID_PESEL))
        );

        assertEquals("Patient with PESEL " + VALID_PESEL + " already exists", exception.getMessage());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentAndNotQueryRepositoryWhenCreatingPatientWithInvalidPesel() {
        CreatePatientRequest request = new CreatePatientRequest("Jan", "Kowalski", "44051401358");

        assertThrows(IllegalArgumentException.class, () -> patientService.createPatient(request));

        verifyNoInteractions(patientRepository);
    }

    @Test
    void shouldThrowIllegalArgumentAndNotSaveWhenCreatingPatientWithBlankName() {
        when(patientRepository.existsByPesel(new Pesel(VALID_PESEL))).thenReturn(false);
        CreatePatientRequest request = new CreatePatientRequest("  ", "Kowalski", VALID_PESEL);

        assertThrows(IllegalArgumentException.class, () -> patientService.createPatient(request));

        verify(patientRepository, never()).save(any());
    }

    @Test
    void shouldReturnPatientByPesel() {
        when(patientRepository.findByPesel(new Pesel(VALID_PESEL))).thenReturn(Optional.of(patient));

        assertSame(patient, patientService.getPatientByPesel(VALID_PESEL));
    }

    @Test
    void shouldThrowNotFoundWhenGettingNonExistentPatient() {
        when(patientRepository.findByPesel(new Pesel(VALID_PESEL))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.getPatientByPesel(VALID_PESEL));
    }

    @Test
    void shouldDeleteExistingPatient() {
        when(patientRepository.findByPesel(new Pesel(VALID_PESEL))).thenReturn(Optional.of(patient));

        patientService.deletePatientByPesel(VALID_PESEL);

        verify(patientRepository).delete(patient);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentPatient() {
        when(patientRepository.findByPesel(new Pesel(VALID_PESEL))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.deletePatientByPesel(VALID_PESEL));

        verify(patientRepository, never()).delete(any());
    }

    @Test
    void shouldThrowIllegalArgumentWhenDeletingPatientWithInvalidPesel() {
        assertThrows(IllegalArgumentException.class, () -> patientService.deletePatientByPesel("invalid"));

        verifyNoInteractions(patientRepository);
    }
}
