package pl.edu.agh.to.hospital.doctor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.doctor.MedicalSpecialty;

@Schema(description = "Dane lekarza zwracane przez API")
public record DoctorResponse (
        @Schema(example = "1") Long id,
        @Schema(example = "Anna") String name,
        @Schema(example = "Nowak") String surname,
        @Schema(example = "3123456") String pwz,
        @Schema(example = "CARDIOLOGY") MedicalSpecialty medicalSpecialty
) {
    public static DoctorResponse from(Doctor doctor){
        return new DoctorResponse(
                doctor.getId(),
                doctor.getName(),
                doctor.getSurname(),
                doctor.getPwz().getValue(),
                doctor.getMedicalSpecialty()
        );
    }
}
