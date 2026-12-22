package pl.edu.agh.to.hospital.doctor;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.doctor.dto.CreateDoctorRequest;
import pl.edu.agh.to.hospital.duty.DutyRepository;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceInUseException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DutyRepository dutyRepository;

    public DoctorService(DoctorRepository doctorRepository, DutyRepository dutyRepository) {
        this.doctorRepository = doctorRepository;
        this.dutyRepository = dutyRepository;
    }

    public List<Doctor> getDoctors(){
        return doctorRepository.findAll();
    }

    public Doctor getDoctorByPwz(String pwz) {
        Pwz validatedPwz = new Pwz(pwz);
        return doctorRepository.findByPwz(validatedPwz)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with PWZ: " + pwz));
    }

    @Transactional
    public Doctor createDoctor(CreateDoctorRequest request) {
        Pwz pwz = new Pwz(request.pwz());
        if (doctorRepository.existsByPwz(pwz)) {
            throw new ResourceAlreadyExistsException("Doctor with PWZ " + pwz + " already exists");
        }
        Doctor doctor = new Doctor(
                request.name(),
                request.surname(),
                pwz,
                request.medicalSpecialty()
        );
        return doctorRepository.save(doctor);
    }

    @Transactional
    public void deleteDoctorByPwz(String pwz) {
        Pwz validatedPwz = new Pwz(pwz);
        Doctor doctor = doctorRepository.findByPwz(validatedPwz)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with PWZ: " + pwz));

        if (dutyRepository.existsByDoctor(doctor)) {
            throw new ResourceInUseException("Cannot delete doctor with PWZ " + pwz + " because they have assigned duties");
        }

        doctorRepository.delete(doctor);
    }

}
