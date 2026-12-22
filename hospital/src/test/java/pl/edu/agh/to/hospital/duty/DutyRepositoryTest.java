package pl.edu.agh.to.hospital.duty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.doctor.DoctorRepository;
import pl.edu.agh.to.hospital.doctor.MedicalSpecialty;
import pl.edu.agh.to.hospital.doctor.Pwz;
import pl.edu.agh.to.hospital.room.Room;
import pl.edu.agh.to.hospital.room.RoomRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DutyRepositoryTest {

    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);

    @Autowired
    private DutyRepository dutyRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private RoomRepository roomRepository;

    private Doctor doctor;
    private Room room;

    @BeforeEach
    void setUp() {
        doctor = doctorRepository.saveAndFlush(new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY));
        room = roomRepository.saveAndFlush(new Room("101"));
    }

    private Duty saveDuty(LocalDate date, int startHour, int endHour) {
        return dutyRepository.saveAndFlush(
                new Duty(doctor, room, date, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0)));
    }

    @ParameterizedTest
    @CsvSource({
            "10:00, 12:00, true",   // identyczny przedział
            "09:00, 11:00, true",   // nachodzi z lewej
            "11:00, 13:00, true",   // nachodzi z prawej
            "10:30, 11:30, true",   // zawarty w istniejącym
            "09:00, 13:00, true",   // zawiera istniejący
            "08:00, 10:00, false",  // kończy się, gdy istniejący się zaczyna
            "12:00, 14:00, false"   // zaczyna się, gdy istniejący się kończy
    })
    void shouldDetectConflictWithExistingDuty(LocalTime start, LocalTime end, boolean expected) {
        saveDuty(TOMORROW, 10, 12);
        assertEquals(expected, dutyRepository.existsDoctorConflict(doctor, TOMORROW, start, end));
        assertEquals(expected, dutyRepository.existsRoomConflict(room, TOMORROW, start, end));
    }

    @Test
    void shouldNotDetectConflictForOtherDoctorOrRoom() {
        saveDuty(TOMORROW, 10, 12);
        Doctor otherDoctor = doctorRepository.saveAndFlush(
                new Doctor("Jan", "Kowalski", new Pwz("6000001"), MedicalSpecialty.CARDIOLOGY));
        Room otherRoom = roomRepository.saveAndFlush(new Room("102"));
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(12, 0);
        assertFalse(dutyRepository.existsDoctorConflict(otherDoctor, TOMORROW, start, end));
        assertFalse(dutyRepository.existsRoomConflict(otherRoom, TOMORROW, start, end));
    }

    @Test
    void shouldNotDetectConflictOnDifferentDay() {
        saveDuty(TOMORROW, 10, 12);
        LocalDate nextDay = TOMORROW.plusDays(1);
        assertFalse(dutyRepository.existsDoctorConflict(doctor, nextDay, LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    @Test
    void shouldReturnDutiesSortedByDateAndStartTime() {
        Duty third = saveDuty(TOMORROW.plusDays(1), 8, 9);
        Duty second = saveDuty(TOMORROW, 14, 15);
        Duty first = saveDuty(TOMORROW, 8, 9);
        List<Long> expected = List.of(first.getId(), second.getId(), third.getId());
        assertEquals(expected, dutyRepository.findByDoctorOrderByDateAscStartTimeAsc(doctor).stream().map(Duty::getId).toList());
        assertEquals(expected, dutyRepository.findByRoomOrderByDateAscStartTimeAsc(room).stream().map(Duty::getId).toList());
    }

    @Test
    void shouldReturnWhetherDoctorOrRoomHasDuties() {
        assertFalse(dutyRepository.existsByDoctor(doctor));
        assertFalse(dutyRepository.existsByRoom(room));
        saveDuty(TOMORROW, 10, 12);
        assertTrue(dutyRepository.existsByDoctor(doctor));
        assertTrue(dutyRepository.existsByRoom(room));
    }

    @Test
    void shouldReturnFalseForDoctorAndRoomAfterDutyIsDeleted() {
        Duty duty = saveDuty(TOMORROW, 10, 12);
        assertTrue(dutyRepository.existsByDoctor(doctor));
        assertTrue(dutyRepository.existsByRoom(room));

        dutyRepository.delete(duty);
        dutyRepository.flush();

        assertFalse(dutyRepository.existsByDoctor(doctor));
        assertFalse(dutyRepository.existsByRoom(room));
    }
}
