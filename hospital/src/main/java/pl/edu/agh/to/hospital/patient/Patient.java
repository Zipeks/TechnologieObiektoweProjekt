package pl.edu.agh.to.hospital.patient;

import jakarta.persistence.*;

@Entity
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    @Embedded
    private Pesel pesel;


    public Patient(String name, String surname, Pesel pesel) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (surname == null || surname.isBlank()) {
            throw new IllegalArgumentException("Surname cannot be blank");
        }
        if (pesel == null) {
            throw new IllegalArgumentException("PESEL cannot be null");
        }

        this.name = name.trim();
        this.surname = surname.trim();
        this.pesel = pesel;
    }

    protected Patient() {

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

    public Pesel getPesel() {
        return pesel;
    }

}
