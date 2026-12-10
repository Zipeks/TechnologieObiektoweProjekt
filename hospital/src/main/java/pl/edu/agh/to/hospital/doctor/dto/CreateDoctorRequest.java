package pl.edu.agh.to.hospital.doctor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.hospital.doctor.MedicalSpecialty;

@Schema(description = "Dane nowego lekarza")
public record CreateDoctorRequest(
        @Schema(description = "Imię", example = "Anna", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "Nazwisko", example = "Nowak", requiredMode = Schema.RequiredMode.REQUIRED)
        String surname,
        @Schema(description = "Numer prawa wykonywania zawodu: 7 cyfr, nie zaczyna się od 0, poprawna cyfra kontrolna",
                example = "3123456", requiredMode = Schema.RequiredMode.REQUIRED)
        String pwz,
        @Schema(description = "Specjalizacja lekarza", example = "CARDIOLOGY", requiredMode = Schema.RequiredMode.REQUIRED)
        MedicalSpecialty medicalSpecialty
) {}