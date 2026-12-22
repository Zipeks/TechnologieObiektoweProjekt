package pl.edu.agh.to.hospital.duty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.doctor.DoctorService;
import pl.edu.agh.to.hospital.doctor.MedicalSpecialty;
import pl.edu.agh.to.hospital.doctor.Pwz;
import pl.edu.agh.to.hospital.duty.dto.CreateDutyRequest;
import pl.edu.agh.to.hospital.exception.DutyConflictException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.room.Room;
import pl.edu.agh.to.hospital.room.RoomService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DutyServiceTest {

    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    private static final LocalTime START = LocalTime.of(8, 0);
    private static final LocalTime END = LocalTime.of(12, 0);
    private static final CreateDutyRequest REQUEST = new CreateDutyRequest("3123456", "101", TOMORROW, START, END);

    @Mock
    private DutyRepository dutyRepository;
    @Mock
    private DoctorService doctorService;
    @Mock
    private RoomService roomService;
    @InjectMocks
    private DutyService dutyService;

    private final Doctor doctor = new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY);
    private final Room room = new Room("101");

    @BeforeEach
    void setUp() {
        lenient().when(doctorService.getDoctorByPwz("3123456")).thenReturn(doctor);
        lenient().when(roomService.getRoomByNumber("101")).thenReturn(room);
    }

    @Test
    void shouldCreateDutyWhenDoctorAndRoomAreFree() {
        when(dutyRepository.save(any(Duty.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Duty duty = dutyService.createDuty(REQUEST);
        assertSame(doctor, duty.getDoctor());
        assertSame(room, duty.getRoom());
        verify(dutyRepository).existsDoctorConflict(doctor, TOMORROW, START, END);
        verify(dutyRepository).existsRoomConflict(room, TOMORROW, START, END);
    }

    @Test
    void shouldThrowExceptionWhenDoctorDoesNotExist() {
        when(doctorService.getDoctorByPwz("3123456")).thenThrow(new ResourceNotFoundException("Doctor not found"));
        assertThrows(ResourceNotFoundException.class, () -> dutyService.createDuty(REQUEST));
        verifyNoInteractions(dutyRepository);
    }

    @Test
    void shouldThrowExceptionWhenRoomDoesNotExist() {
        when(roomService.getRoomByNumber("101")).thenThrow(new ResourceNotFoundException("Room not found"));
        assertThrows(ResourceNotFoundException.class, () -> dutyService.createDuty(REQUEST));
        verifyNoInteractions(dutyRepository);
    }

    @Test
    void shouldNotTouchRepositoryWhenTimeRangeIsInvalid() {
        CreateDutyRequest invalid = new CreateDutyRequest("3123456", "101", TOMORROW, END, START);
        assertThrows(IllegalArgumentException.class, () -> dutyService.createDuty(invalid));
        verifyNoInteractions(dutyRepository);
    }

    @Test
    void shouldThrowConflictWhenDoctorHasOverlappingDuty() {
        when(dutyRepository.existsDoctorConflict(doctor, TOMORROW, START, END)).thenReturn(true);
        DutyConflictException exception = assertThrows(DutyConflictException.class, () -> dutyService.createDuty(REQUEST));
        assertTrue(exception.getMessage().startsWith("Doctor"));
        verify(dutyRepository, never()).save(any());
    }

    @Test
    void shouldThrowConflictWhenRoomIsOccupied() {
        when(dutyRepository.existsRoomConflict(room, TOMORROW, START, END)).thenReturn(true);
        DutyConflictException exception = assertThrows(DutyConflictException.class, () -> dutyService.createDuty(REQUEST));
        assertTrue(exception.getMessage().startsWith("Room"));
        verify(dutyRepository, never()).save(any());
    }

    @Test
    void shouldDeleteExistingDuty() {
        Duty duty = new Duty(doctor, room, TOMORROW, START, END);
        when(dutyRepository.findById(1L)).thenReturn(Optional.of(duty));
        dutyService.deleteDuty(1L);
        verify(dutyRepository).delete(duty);
    }

    @Test
    void shouldThrowExceptionWhenDutyDoesNotExist() {
        when(dutyRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> dutyService.getDutyById(1L));
        assertThrows(ResourceNotFoundException.class, () -> dutyService.deleteDuty(1L));
        verify(dutyRepository, never()).delete(any());
    }
}
