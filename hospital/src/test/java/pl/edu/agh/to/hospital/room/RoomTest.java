package pl.edu.agh.to.hospital.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @ParameterizedTest
    @ValueSource(strings = {"101", "101A", "B-12"})
    void shouldCreateRoomWhenNumberIsValid(String number) {
        Room room = new Room(number);
        assertNull(room.getId());
        assertEquals(number, room.getNumber());
    }

    @Test
    void shouldTrimRoomNumber() {
        Room room = new Room("  204B  ");
        assertEquals("204B", room.getNumber());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldThrowExceptionWhenRoomNumberIsBlank(String invalidNumber) {
        assertThrows(IllegalArgumentException.class, () -> new Room(invalidNumber));
    }
}
