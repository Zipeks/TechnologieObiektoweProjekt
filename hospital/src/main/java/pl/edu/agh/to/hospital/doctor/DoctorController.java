package pl.edu.agh.to.hospital.doctor;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Doctor> getDoctors(){
        return doctorService.getDoctors();
    }

    @GetMapping("/{pwz}")
    public Doctor getDoctorByPwz(@PathVariable String pwz){
        return doctorService.getDoctorByPwz(pwz);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Doctor createDoctor(@RequestBody CreateDoctorRequest request) {
        return doctorService.createDoctor(request);
    }

    @DeleteMapping("/{pwz}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDoctorByPwz(@PathVariable String pwz) {
        doctorService.deleteDoctorByPwz(pwz);
    }

}
