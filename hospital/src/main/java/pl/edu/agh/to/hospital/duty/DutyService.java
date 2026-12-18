package pl.edu.agh.to.hospital.duty;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.doctor.Doctor;
import pl.edu.agh.to.hospital.doctor.DoctorService;
import pl.edu.agh.to.hospital.duty.dto.CreateDutyRequest;
import pl.edu.agh.to.hospital.exception.DutyConflictException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.room.Room;
import pl.edu.agh.to.hospital.room.RoomService;

import java.util.List;

@Service
public class DutyService {

    private final DutyRepository dutyRepository;
    private final DoctorService doctorService;
    private final RoomService roomService;

    public DutyService(DutyRepository dutyRepository, DoctorService doctorService, RoomService roomService) {
        this.dutyRepository = dutyRepository;
        this.doctorService = doctorService;
        this.roomService = roomService;
    }

    public List<Duty> getDuties() {
        return dutyRepository.findAll();
    }

    public Duty getDutyById(Long id) {
        return dutyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Duty not found with id: " + id));
    }

    public List<Duty> getDutiesByDoctorPwz(String pwz) {
        Doctor doctor = doctorService.getDoctorByPwz(pwz);
        return dutyRepository.findByDoctorOrderByDateAscStartTimeAsc(doctor);
    }

    public List<Duty> getDutiesByRoomNumber(String number) {
        Room room = roomService.getRoomByNumber(number);
        return dutyRepository.findByRoomOrderByDateAscStartTimeAsc(room);
    }

    @Transactional
    public Duty createDuty(CreateDutyRequest request) {
        Doctor doctor = doctorService.getDoctorByPwz(request.doctorPwz());
        Room room = roomService.getRoomByNumber(request.roomNumber());
        Duty duty = new Duty(
                doctor,
                room,
                request.date(),
                request.startTime(),
                request.endTime()
        );
        if (dutyRepository.existsDoctorConflict(doctor, duty.getDate(), duty.getStartTime(), duty.getEndTime())) {
            throw new DutyConflictException("Doctor with PWZ " + doctor.getPwz() + " already has a duty in this time slot");
        }
        if (dutyRepository.existsRoomConflict(room, duty.getDate(), duty.getStartTime(), duty.getEndTime())) {
            throw new DutyConflictException("Room with number " + room.getNumber() + " is already occupied in this time slot");
        }
        return dutyRepository.save(duty);
    }

    @Transactional
    public void deleteDuty(Long id) {
        Duty duty = dutyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Duty not found with id: " + id));
        dutyRepository.delete(duty);
    }
}
