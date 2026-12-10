package pl.edu.agh.to.hospital.room;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.room.dto.CreateRoomRequest;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<Room> getRooms(){
        return roomRepository.findAll();
    }

    public Room getRoomByNumber(String number){
        return roomRepository.findByNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Room with number " + number + " does not exist"));
    }

    @Transactional
    public Room createRoom(CreateRoomRequest request){
        if (roomRepository.existsByNumber(request.number())){
            throw  new ResourceAlreadyExistsException("Room with number " + request.number() + " already exists");
        }
        Room room = new Room(request.number());
        return roomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(String number){
        Room room = roomRepository.findByNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Room with number " + number + " does not exist"));
        roomRepository.delete(room);
    }
}
