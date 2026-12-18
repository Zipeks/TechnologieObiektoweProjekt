package pl.edu.agh.to.hospital.duty.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.hospital.doctor.dto.DoctorResponse;
import pl.edu.agh.to.hospital.duty.Duty;
import pl.edu.agh.to.hospital.room.dto.RoomResponse;

import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Dane dyżuru zwracane przez API")
public record DutyResponse(
        @Schema(example = "1") Long id,
        @Schema(description = "Lekarz pełniący dyżur") DoctorResponse doctor,
        @Schema(description = "Gabinet, w którym odbywa się dyżur") RoomResponse room,
        @Schema(example = "2027-01-15") LocalDate date,
        @Schema(type = "string", example = "08:00:00") LocalTime startTime,
        @Schema(type = "string", example = "12:00:00") LocalTime endTime
) {
    public static DutyResponse from(Duty duty) {
        return new DutyResponse(
                duty.getId(),
                DoctorResponse.from(duty.getDoctor()),
                RoomResponse.from(duty.getRoom()),
                duty.getDate(),
                duty.getStartTime(),
                duty.getEndTime()
        );
    }
}
