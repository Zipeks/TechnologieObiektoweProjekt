package pl.edu.agh.to.hospital.duty;

import jakarta.persistence.*;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.room.Room;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Duty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Doctor doctor;

    @ManyToOne(optional = false)
    private Room room;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime startTime;

    // endTime -> has to be minimum startTime + 30min
    @Column(nullable = false)
    private LocalTime endTime;

    static final int MIN_DUTY_TIMESPAN_IN_MIN = 30;

    public Duty(Doctor doctor, Room room, LocalDate date,
                  LocalTime startTime, LocalTime endTime){
        if (doctor == null){
            throw new IllegalArgumentException("Doctor cannot be null");
        }
        if (room == null){
            throw new IllegalArgumentException("Room cannot be null");
        }
        if (date.isBefore(LocalDate.now())){
            throw new IllegalArgumentException("Date cannot be before today");
        }
        if (endTime.isBefore(startTime)){
            LocalTime tmp = startTime;
            startTime = endTime;
            endTime = tmp;
        }
        if (endTime.compareTo(startTime) < MIN_DUTY_TIMESPAN_IN_MIN){
            throw new IllegalArgumentException("Minimum duty duration has to be longer than "+MIN_DUTY_TIMESPAN_IN_MIN+" min");
        }
        this.doctor = doctor;
        this.room = room;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    protected Duty(){

    }
    public Long getId() {return this.id;}
    public Doctor getDoctor() {return this.doctor;}
    public Room getRoom() {return this.room;}
    public LocalDate getDate() {return this.date;}
    public LocalTime getStartTime() {return this.startTime;}
    public LocalTime getEndTime() {return  this.endTime;}
}
