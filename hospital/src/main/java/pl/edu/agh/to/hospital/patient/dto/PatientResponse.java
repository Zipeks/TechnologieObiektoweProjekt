package pl.edu.agh.to.hospital.patient.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.hospital.patient.Patient;

@Schema(description = "Dane pacjenta zwracane przez API")
public record PatientResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Jan") String name,
        @Schema(example = "Kowalski") String surname,
        @Schema(example = "44051401359") String pesel
) {
    public static PatientResponse from(Patient patient){
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getSurname(),
                patient.getPesel().getValue()
        );
    }
}
