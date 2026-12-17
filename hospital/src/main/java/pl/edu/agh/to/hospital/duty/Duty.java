package pl.edu.agh.to.hospital.duty;

import jakarta.persistence.*;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.room.Room;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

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
        if (date == null){
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (startTime == null){
            throw new IllegalArgumentException("Start time cannot be null");
        }
        if (endTime == null){
            throw new IllegalArgumentException("End time cannot be null");
        }
        var dateValidationResult = validateDateAndTime(date, startTime, endTime);
        if (!dateValidationResult.isSuccessful){
            throw new IllegalArgumentException(String.join("; ", dateValidationResult.messages()));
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


    public record DateValidationResult(boolean isSuccessful, List<String> messages){}
    public static DateValidationResult validateDateAndTime(
        LocalDate date, LocalTime startTime, LocalTime endTime
    ){
        ArrayList<String> messages = new ArrayList<>();
        boolean isSuccessful = true;
        if (date.isBefore(LocalDate.now())){
            messages.add("Date cannot be before today");
            isSuccessful = false;
        }
        if (LocalDateTime.of(date, startTime).isBefore(LocalDateTime.now())
                || LocalDateTime.of(date, endTime).isBefore(LocalDateTime.now())){
            messages.add("Starting/ending time has to be later than now");
            isSuccessful = false;
        }
        if (!startTime.isBefore(endTime)){
            messages.add("Ending time has to be later than starting date");
            isSuccessful = false;
        }
        if (Duration.between(startTime, endTime).toMinutes() < MIN_DUTY_TIMESPAN_IN_MIN){
            messages.add("Minimum duty duration has to be longer or equal "+MIN_DUTY_TIMESPAN_IN_MIN+" min");
            isSuccessful = false;
        }
        return new DateValidationResult(isSuccessful, messages);
    }
}
