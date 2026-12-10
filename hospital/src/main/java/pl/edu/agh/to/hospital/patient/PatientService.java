package pl.edu.agh.to.hospital.patient;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.to.hospital.exception.ResourceAlreadyExistsException;
import pl.edu.agh.to.hospital.exception.ResourceNotFoundException;
import pl.edu.agh.to.hospital.patient.dto.CreatePatientRequest;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getPatients(){
        return patientRepository.findAll();
    }

    public Patient getPatientByPesel(String pesel){
        Pesel validPesel = new Pesel(pesel);
        return patientRepository.findByPesel(validPesel)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with PESEL " + pesel));
    }

    @Transactional
    public Patient createPatient(CreatePatientRequest request){
        Pesel pesel = new Pesel(request.pesel());
        if(patientRepository.existsByPesel(pesel)) {
            throw new ResourceAlreadyExistsException("Patient with PESEL " + pesel + " already exists");
        }
        Patient patient = new Patient(
                request.name(),
                request.surname(),
                pesel
        );
        return patientRepository.save(patient);
    }

    @Transactional
    public void deletePatientByPesel(String pesel){
        Pesel validPesel = new Pesel(pesel);
        Patient patient = patientRepository.findByPesel(validPesel)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with PESEL " + pesel));
        patientRepository.delete(patient);
    }

}
