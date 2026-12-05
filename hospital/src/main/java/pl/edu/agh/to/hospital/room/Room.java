package pl.edu.agh.to.hospital.room;

import jakarta.persistence.*;

@Entity
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String number;

    public Room(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be blank");
        }
        this.number = number.trim();
    }

    protected Room() {
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }
}
