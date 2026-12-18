package pl.edu.agh.to.hospital.room;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.duty.DutyRepository;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceInUseException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.room.dto.CreateRoomRequest;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final DutyRepository dutyRepository;

    public RoomService(RoomRepository roomRepository, DutyRepository dutyRepository) {
        this.roomRepository = roomRepository;
        this.dutyRepository = dutyRepository;
    }

    public List<Room> getRooms(){
        return roomRepository.findAll();
    }

    public Room getRoomByNumber(String number){
        String validatedNumber = validateNumber(number);
        return roomRepository.findByNumber(validatedNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room with number " + validatedNumber + " does not exist"));
    }

    @Transactional
    public Room createRoom(CreateRoomRequest request){
        String validatedNumber = validateNumber(request.number());
        if (roomRepository.existsByNumber(validatedNumber)){
            throw new ResourceAlreadyExistsException("Room with number " + validatedNumber + " already exists");
        }
        Room room = new Room(validatedNumber);
        return roomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(String number){
        String validatedNumber = validateNumber(number);
        Room room = roomRepository.findByNumber(validatedNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room with number " + validatedNumber + " does not exist"));
        if (dutyRepository.existsByRoom(room)) {
            throw new ResourceInUseException("Cannot delete room with number " + validatedNumber + " because it has assigned duties");
        }
        roomRepository.delete(room);
    }

    private static String validateNumber(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be blank");
        }
        return number.trim();
    }
}
