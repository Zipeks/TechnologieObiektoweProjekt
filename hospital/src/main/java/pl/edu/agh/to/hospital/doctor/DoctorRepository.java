package pl.edu.agh.to.hospital.doctor;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    boolean existsByPwz(Pwz pwz);
}
