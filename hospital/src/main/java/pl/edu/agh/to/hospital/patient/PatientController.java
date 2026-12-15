package pl.edu.agh.to.hospital.patient;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.hospital.patient.dto.CreatePatientRequest;
import pl.edu.agh.to.hospital.patient.dto.PatientResponse;

import java.util.List;

@RestController
@RequestMapping(path = "patients")
@Tag(name = "Pacjenci", description = "Dodawanie, przeglądanie i usuwanie pacjentów przychodni")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    @Operation(summary = "Lista pacjentów", description = "Zwraca wszystkich pacjentów zapisanych w systemie.")
    @ApiResponse(responseCode = "200", description = "Lista pacjentów (może być pusta)")
    public List<PatientResponse> getPatients(){
        return patientService.getPatients().stream()
                .map(PatientResponse::from)
                .toList();
    }

    @GetMapping("/{pesel}")
    @Operation(summary = "Szczegóły pacjenta", description = "Zwraca pacjenta o podanym numerze PESEL.")
    @ApiResponse(responseCode = "200", description = "Znaleziony pacjent")
    @ApiResponse(responseCode = "400", description = "Niepoprawny numer PESEL",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Pacjent o podanym numerze PESEL nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public PatientResponse getPatientByPesel(
            @Parameter(description = "Numer PESEL pacjenta", example = "44051401359") @PathVariable String pesel){
        return PatientResponse.from(patientService.getPatientByPesel(pesel));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodanie pacjenta",
            description = "Dodaje nowego pacjenta. Wszystkie pola są wymagane, PESEL musi być poprawny i unikalny.")
    @ApiResponse(responseCode = "201", description = "Pacjent został dodany")
    @ApiResponse(responseCode = "400", description = "Brakujące lub niepoprawne dane (np. niepoprawny PESEL, puste imię)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Pacjent o podanym numerze PESEL już istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public PatientResponse createPatient(@RequestBody CreatePatientRequest request){
        return PatientResponse.from(patientService.createPatient(request));
    }

    @DeleteMapping("/{pesel}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usunięcie pacjenta", description = "Usuwa pacjenta o podanym numerze PESEL.")
    @ApiResponse(responseCode = "204", description = "Pacjent został usunięty")
    @ApiResponse(responseCode = "400", description = "Niepoprawny numer PESEL",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Pacjent o podanym numerze PESEL nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public void deletePatientByPesel(
            @Parameter(description = "Numer PESEL pacjenta", example = "44051401359") @PathVariable String pesel){
        patientService.deletePatientByPesel(pesel);
    }
}