package pl.edu.agh.to.hospital.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dane nowego pacjenta")
public record CreatePatientRequest (
        @Schema(description = "Imię", example = "Jan", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "Nazwisko", example = "Kowalski", requiredMode = Schema.RequiredMode.REQUIRED)
        String surname,
        @Schema(description = "Numer PESEL: 11 cyfr, poprawna data urodzenia i cyfra kontrolna",
                example = "44051401359", requiredMode = Schema.RequiredMode.REQUIRED)
        String pesel
){}