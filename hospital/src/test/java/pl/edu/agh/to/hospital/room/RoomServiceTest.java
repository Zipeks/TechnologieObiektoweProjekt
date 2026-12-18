package pl.edu.agh.to.hospital.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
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
class RoomServiceTest {

    private static final String ROOM_NUMBER = "101";

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private DutyRepository dutyRepository;
    @InjectMocks
    private RoomService roomService;

    private final Room room = new Room(ROOM_NUMBER);

    @Test
    void shouldDeleteRoomWhenNoDutiesAssigned() {
        when(roomRepository.findByNumber(ROOM_NUMBER)).thenReturn(Optional.of(room));
        when(dutyRepository.existsByRoom(room)).thenReturn(false);

        roomService.deleteRoom(ROOM_NUMBER);

        verify(dutyRepository).existsByRoom(room);
        verify(roomRepository).delete(room);
    }

    @Test
    void shouldThrowResourceInUseWhenDeletingRoomWithAssignedDuties() {
        when(roomRepository.findByNumber(ROOM_NUMBER)).thenReturn(Optional.of(room));
        when(dutyRepository.existsByRoom(room)).thenReturn(true);

        assertThrows(ResourceInUseException.class, () -> roomService.deleteRoom(ROOM_NUMBER));

        verify(roomRepository, never()).delete(any());
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonExistentRoom() {
        when(roomRepository.findByNumber(ROOM_NUMBER)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> roomService.deleteRoom(ROOM_NUMBER));

        verifyNoInteractions(dutyRepository);
        verify(roomRepository, never()).delete(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowIllegalArgumentWhenRoomNumberIsBlank(String invalidNumber) {
        assertThrows(IllegalArgumentException.class, () -> roomService.getRoomByNumber(invalidNumber));
        assertThrows(IllegalArgumentException.class, () -> roomService.deleteRoom(invalidNumber));

        verifyNoInteractions(roomRepository, dutyRepository);
    }
}
