package pl.edu.agh.to.hospital.doctor;

public record CreateDoctorRequest(
        String name,
        String surname,
        String pwz,
        MedicalSpecialty medicalSpecialty
) {}