package pl.edu.agh.to.hospital.patient;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    boolean existsByPesel(Pesel pesel);

    Optional<Patient> findByPesel(Pesel pesel);
}
