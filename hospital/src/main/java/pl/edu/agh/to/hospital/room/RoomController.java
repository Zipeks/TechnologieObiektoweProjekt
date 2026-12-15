package pl.edu.agh.to.hospital.room;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import pl.edu.agh.to.hospital.room.dto.CreateRoomRequest;
import pl.edu.agh.to.hospital.room.dto.RoomResponse;

import java.util.List;

@RestController
@RequestMapping(path = "rooms")
@Tag(name = "Gabinety", description = "Dodawanie, przeglądanie i usuwanie gabinetów przychodni")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    @Operation(summary = "Lista gabinetów", description = "Zwraca wszystkie gabinety zapisane w systemie.")
    @ApiResponse(responseCode = "200", description = "Lista gabinetów (może być pusta)")
    public List<RoomResponse> getRooms(){
        return roomService.getRooms().stream()
                .map(RoomResponse::from)
                .toList();
    }

    @GetMapping("/{number}")
    @Operation(summary = "Szczegóły gabinetu", description = "Zwraca gabinet o podanym numerze lub oznaczeniu.")
    @ApiResponse(responseCode = "200", description = "Znaleziony gabinet")
    @ApiResponse(responseCode = "404", description = "Gabinet o podanym numerze nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public RoomResponse getRoomByNumber(
            @Parameter(description = "Numer lub oznaczenie gabinetu", example = "101") @PathVariable String number){
        return RoomResponse.from(roomService.getRoomByNumber(number));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodanie gabinetu",
            description = "Dodaje nowy gabinet. Numer jest wymagany i musi być unikalny w obrębie przychodni.")
    @ApiResponse(responseCode = "201", description = "Gabinet został dodany")
    @ApiResponse(responseCode = "400", description = "Brak numeru gabinetu",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Gabinet o podanym numerze już istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public RoomResponse createRoom(@RequestBody CreateRoomRequest request){
        return RoomResponse.from(roomService.createRoom(request));
    }

    @DeleteMapping("/{number}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usunięcie gabinetu", description = "Usuwa gabinet o podanym numerze lub oznaczeniu.")
    @ApiResponse(responseCode = "204", description = "Gabinet został usunięty")
    @ApiResponse(responseCode = "404", description = "Gabinet o podanym numerze nie istnieje",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public void deleteRoom(
            @Parameter(description = "Numer lub oznaczenie gabinetu", example = "101") @PathVariable String number){
        roomService.deleteRoom(number);
    }
}