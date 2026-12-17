package pl.edu.agh.to.hospital.duty;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.doctor.MedicalSpecialty;
import pl.edu.agh.to.hospital.doctor.Pwz;
import pl.edu.agh.to.hospital.room.Room;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DutyTest {

    private static final Doctor DOCTOR = new Doctor("Anna", "Nowak", new Pwz("3123456"), MedicalSpecialty.CARDIOLOGY);
    private static final Room ROOM = new Room("101");
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    private static final LocalTime START = LocalTime.of(8, 0);
    private static final LocalTime END = LocalTime.of(12, 0);

    @Test
    void shouldCreateDutyWhenDataIsValid() {
        Duty duty = new Duty(DOCTOR, ROOM, TOMORROW, START, END);
        assertNull(duty.getId());
        assertSame(DOCTOR, duty.getDoctor());
        assertSame(ROOM, duty.getRoom());
        assertEquals(TOMORROW, duty.getDate());
        assertEquals(START, duty.getStartTime());
        assertEquals(END, duty.getEndTime());
    }

    @Test
    void shouldCreateDutyLastingExactlyMinimumDuration() {
        assertDoesNotThrow(() -> new Duty(DOCTOR, ROOM, TOMORROW, START, START.plusMinutes(30)));
    }

    static Stream<Arguments> nullArguments() {
        return Stream.of(
                Arguments.of(null, ROOM, TOMORROW, START, END),
                Arguments.of(DOCTOR, null, TOMORROW, START, END),
                Arguments.of(DOCTOR, ROOM, null, START, END),
                Arguments.of(DOCTOR, ROOM, TOMORROW, null, END),
                Arguments.of(DOCTOR, ROOM, TOMORROW, START, null)
        );
    }

    @ParameterizedTest
    @MethodSource("nullArguments")
    void shouldThrowExceptionWhenAnyArgumentIsNull(Doctor doctor, Room room, LocalDate date,
                                                    LocalTime start, LocalTime end) {
        assertThrows(IllegalArgumentException.class, () -> new Duty(doctor, room, date, start, end));
    }

    @Test
    void shouldThrowExceptionWhenEndEqualsStart() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Duty(DOCTOR, ROOM, TOMORROW, START, START));
        assertEquals("End time has to be later than start time", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"12:00, 08:00", "23:30, 00:00", "22:00, 06:00"})
    void shouldThrowExceptionWhenDutyCrossesMidnight(LocalTime start, LocalTime end) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Duty(DOCTOR, ROOM, TOMORROW, start, end));
        assertTrue(exception.getMessage().startsWith("Duty has to start and end on the same day"));
    }

    @Test
    void shouldCreateDutyEndingAtLatestPossibleTime() {
        assertDoesNotThrow(() -> new Duty(DOCTOR, ROOM, TOMORROW, LocalTime.of(23, 0), LocalTime.of(23, 59)));
    }

    @ParameterizedTest
    @CsvSource({"08:00, 08:01", "08:00, 08:29:59"})
    void shouldThrowExceptionWhenDutyIsShorterThanMinimumDuration(LocalTime start, LocalTime end) {
        assertThrows(IllegalArgumentException.class, () -> new Duty(DOCTOR, ROOM, TOMORROW, start, end));
    }

    @Test
    void shouldThrowExceptionWhenDutyStartsInThePast() {
        assertThrows(IllegalArgumentException.class,
                () -> new Duty(DOCTOR, ROOM, LocalDate.now().minusDays(1), START, END));
        assertThrows(IllegalArgumentException.class,
                () -> new Duty(DOCTOR, ROOM, LocalDate.now(), LocalTime.MIN, LocalTime.MAX));
    }
}
