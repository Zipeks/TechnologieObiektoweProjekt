package pl.edu.agh.to.hospital.doctor;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.hospital.doctor.dto.CreateDoctorRequest;
import pl.edu.agh.to.hospital.doctor.dto.DoctorResponse;
import pl.edu.agh.to.hospital.duty.DutyService;
import pl.edu.agh.to.hospital.duty.dto.DutyResponse;

import java.util.List;

@RestController
@RequestMapping(path = "doctors")
@Tag(name = "Lekarze", description = "Dodawanie, przeglądanie i usuwanie lekarzy przychodni")
public class DoctorController {

    private final DoctorService doctorService;
    private final DutyService dutyService;

    public DoctorController(DoctorService doctorService, DutyService dutyService) {
        this.doctorService = doctorService;
        this.dutyService = dutyService;
    }

    @GetMapping
    @Operation(summary = "Lista lekarzy", description = "Zwraca wszystkich lekarzy zapisanych w systemie.")
    @ApiResponse(responseCode = "200", description = "Lista lekarzy (może być pusta)")
    public List<DoctorResponse> getDoctors(){
        return doctorService.getDoctors().stream()
                .map(DoctorResponse::from)
                .toList();
    }

    @GetMapping("/{pwz}")
    @Operation(summary = "Szczegóły lekarza", description = "Zwraca lekarza o podanym numerze prawa wykonywania zawodu (PWZ).")
    @ApiResponse(responseCode = "200", description = "Znaleziony lekarz")
    @ApiResponse(responseCode = "400", description = "Niepoprawny numer PWZ",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Lekarz o podanym numerze PWZ nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public DoctorResponse getDoctorByPwz(
            @Parameter(description = "Numer PWZ lekarza", example = "3123456") @PathVariable String pwz){
        return DoctorResponse.from(doctorService.getDoctorByPwz(pwz));
    }

    @GetMapping("/{pwz}/duties")
    @Operation(summary = "Dyżury lekarza",
            description = "Zwraca dyżury lekarza o podanym numerze PWZ wraz z gabinetem i terminem, posortowane chronologicznie.")
    @ApiResponse(responseCode = "200", description = "Lista dyżurów lekarza (może być pusta)")
    @ApiResponse(responseCode = "400", description = "Niepoprawny numer PWZ",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Lekarz o podanym numerze PWZ nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public List<DutyResponse> getDoctorDuties(
            @Parameter(description = "Numer PWZ lekarza", example = "3123456") @PathVariable String pwz){
        return dutyService.getDutiesByDoctorPwz(pwz).stream()
                .map(DutyResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodanie lekarza",
            description = "Dodaje nowego lekarza. Wszystkie pola są wymagane, PWZ musi być poprawny i unikalny.")
    @ApiResponse(responseCode = "201", description = "Lekarz został dodany")
    @ApiResponse(responseCode = "400", description = "Brakujące lub niepoprawne dane (np. niepoprawny PWZ, brak lub nieznana specjalizacja)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Lekarz o podanym numerze PWZ już istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public DoctorResponse createDoctor(@RequestBody CreateDoctorRequest request) {
        return DoctorResponse.from(doctorService.createDoctor(request));
    }

    @DeleteMapping("/{pwz}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usunięcie lekarza", description = "Usuwa lekarza o podanym numerze PWZ.")
    @ApiResponse(responseCode = "204", description = "Lekarz został usunięty")
    @ApiResponse(responseCode = "400", description = "Niepoprawny numer PWZ",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Lekarz o podanym numerze PWZ nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Lekarz o podanym numerze PWZ ma przypisany dyżur",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteDoctorByPwz(
            @Parameter(description = "Numer PWZ lekarza", example = "3123456") @PathVariable String pwz) {
        doctorService.deleteDoctorByPwz(pwz);
    }

}