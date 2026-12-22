package pl.edu.agh.to.hospital.duty.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Dane nowego dyżuru")
public record CreateDutyRequest(
        @Schema(description = "Numer PWZ lekarza pełniącego dyżur",
                example = "3123456", requiredMode = Schema.RequiredMode.REQUIRED)
        String doctorPwz,
        @Schema(description = "Numer lub oznaczenie gabinetu, w którym odbywa się dyżur",
                example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
        String roomNumber,
        @Schema(description = "Dzień dyżuru (YYYY-MM-DD)",
                example = "2027-01-15", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate date,
        @Schema(description = "Godzina rozpoczęcia dyżuru (HH:mm)", type = "string",
                example = "08:00", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime startTime,
        @Schema(description = "Godzina zakończenia dyżuru (HH:mm), tego samego dnia i później niż rozpoczęcie",
                type = "string", example = "12:00", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime endTime
) {}
