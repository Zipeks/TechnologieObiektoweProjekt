package pl.edu.agh.to.hospital.patient;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<Patient> getPatients(){
        return patientService.getPatients();
    }

    @GetMapping("/{pesel}")
    public Patient getPatientByPesel(@PathVariable String pesel){
        return patientService.getPatientByPesel(pesel);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient createPatient(@RequestBody CreatePatientRequest request){
        return patientService.createPatient(request);
    }

    @DeleteMapping("/{pesel}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePatientByPesel(@PathVariable String pesel){
        patientService.deletePatientByPesel(pesel);
    }
}
