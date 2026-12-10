package pl.edu.agh.to.hospital.doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    boolean existsByPwz(Pwz pwz);

    Optional<Doctor> findByPwz(Pwz pwz);


}
