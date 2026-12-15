package pl.edu.agh.to.hospital.room.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.hospital.room.Room;

@Schema(description = "Dane gabinetu zwracane przez API")
public record RoomResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "123a") String number
) {
    public static RoomResponse from(Room room){
        return new RoomResponse(
                room.getId(),
                room.getNumber()
        );
    }
}
