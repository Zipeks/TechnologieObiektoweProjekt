package pl.edu.agh.to.hospital.duty;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.room.Room;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface DutyRepository extends JpaRepository<Duty, Long> {

    @Query("""
            select case when count(d) > 0 then true else false end
            from Duty d
            where d.doctor = :doctor
              and d.date = :date
              and d.startTime < :endTime
              and d.endTime > :startTime
            """)
    boolean existsDoctorConflict(@Param("doctor") Doctor doctor,
                                 @Param("date") LocalDate date,
                                 @Param("startTime") LocalTime startTime,
                                 @Param("endTime") LocalTime endTime);

    @Query("""
            select case when count(d) > 0 then true else false end
            from Duty d
            where d.room = :room
              and d.date = :date
              and d.startTime < :endTime
              and d.endTime > :startTime
            """)
    boolean existsRoomConflict(@Param("room") Room room,
                               @Param("date") LocalDate date,
                               @Param("startTime") LocalTime startTime,
                               @Param("endTime") LocalTime endTime);

    List<Duty> findByDoctorOrderByDateAscStartTimeAsc(Doctor doctor);

    List<Duty> findByRoomOrderByDateAscStartTimeAsc(Room room);

    boolean existsByDoctor(Doctor doctor);

    boolean existsByRoom(Room room);
}
