package pl.edu.agh.to.hospital.room.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dane nowego gabinetu")
public record CreateRoomRequest(
        @Schema(description = "Numer lub oznaczenie gabinetu, unikalne w obrębie przychodni",
                example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
        String number
){}