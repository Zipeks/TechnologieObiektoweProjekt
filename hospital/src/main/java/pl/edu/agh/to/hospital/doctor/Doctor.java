package pl.edu.agh.to.hospital.doctor;

import jakarta.persistence.*;

@Entity
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String surname;

    @Embedded
    private Pwz pwz;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MedicalSpecialty medicalSpecialty;

    public Doctor(String name, String surname, Pwz pwz, MedicalSpecialty medicalSpecialty) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (surname == null || surname.isBlank()) {
            throw new IllegalArgumentException("Surname cannot be blank");
        }
        if (medicalSpecialty == null) {
            throw new IllegalArgumentException("Medical specialty cannot be null");
        }
        if (pwz == null) {
            throw new IllegalArgumentException("PWZ cannot be null");
        }
        this.name = name.trim();
        this.surname = surname.trim();
        this.pwz = pwz;
        this.medicalSpecialty = medicalSpecialty;
    }

    protected Doctor() {

    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public Pwz getPwz() {
        return pwz;
    }

    public MedicalSpecialty getMedicalSpecialty() {
        return medicalSpecialty;
    }

}
