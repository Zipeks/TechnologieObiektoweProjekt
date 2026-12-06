package pl.edu.agh.to.hospital.patient;

public record CreatePatientRequest (
    String name,
    String surname,
    String pesel
){}

