package pl.edu.agh.to.hospital.duty;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.hospital.duty.dto.CreateDutyRequest;
import pl.edu.agh.to.hospital.duty.dto.DutyResponse;

import java.util.List;

@RestController
@RequestMapping(path = "duties")
@Tag(name = "Dyżury", description = "Planowanie, przeglądanie i usuwanie dyżurów lekarzy w gabinetach")
public class DutyController {

    private final DutyService dutyService;

    public DutyController(DutyService dutyService) {
        this.dutyService = dutyService;
    }

    @GetMapping
    @Operation(summary = "Lista dyżurów", description = "Zwraca wszystkie dyżury zapisane w systemie.")
    @ApiResponse(responseCode = "200", description = "Lista dyżurów (może być pusta)")
    public List<DutyResponse> getDuties(){
        return dutyService.getDuties().stream()
                .map(DutyResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Szczegóły dyżuru",
            description = "Zwraca dyżur o podanym identyfikatorze wraz z danymi lekarza, gabinetu i terminem.")
    @ApiResponse(responseCode = "200", description = "Znaleziony dyżur")
    @ApiResponse(responseCode = "404", description = "Dyżur o podanym identyfikatorze nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public DutyResponse getDutyById(
            @Parameter(description = "Identyfikator dyżuru", example = "1") @PathVariable Long id){
        return DutyResponse.from(dutyService.getDutyById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodanie dyżuru",
            description = """
                    Dodaje nowy dyżur lekarza w gabinecie. Lekarz i gabinet muszą istnieć w systemie. \
                    Dyżur musi zaczynać się i kończyć tego samego dnia, nie może zaczynać się w przeszłości \
                    i musi trwać co najmniej 30 minut. Lekarz ani gabinet nie mogą mieć w tym czasie innego dyżuru \
                    (dopuszczalne jest rozpoczęcie dokładnie w chwili zakończenia innego dyżuru).""")
    @ApiResponse(responseCode = "201", description = "Dyżur został dodany")
    @ApiResponse(responseCode = "400", description = "Brakujące lub niepoprawne dane (np. niepoprawny PWZ, niepoprawny przedział czasu)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Lekarz lub gabinet nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Lekarz ma już dyżur w tym czasie lub gabinet jest w tym czasie zajęty",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public DutyResponse createDuty(@RequestBody CreateDutyRequest request){
        return DutyResponse.from(dutyService.createDuty(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usunięcie dyżuru",
            description = "Usuwa dyżur o podanym identyfikatorze i zwalnia zajmowany przez niego termin lekarza i gabinetu.")
    @ApiResponse(responseCode = "204", description = "Dyżur został usunięty")
    @ApiResponse(responseCode = "404", description = "Dyżur o podanym identyfikatorze nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteDuty(
            @Parameter(description = "Identyfikator dyżuru", example = "1") @PathVariable Long id){
        dutyService.deleteDuty(id);
    }
}
