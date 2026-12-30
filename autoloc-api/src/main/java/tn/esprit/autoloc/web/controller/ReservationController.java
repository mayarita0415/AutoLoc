package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequestDto;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion des reservations")
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister toutes les reservations")
    @ApiResponse(responseCode = "200", description = "Liste des reservations recuperee")
    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une reservation")
    @ApiResponse(responseCode = "200", description = "Reservation trouvee")
    @ApiResponse(responseCode = "404", description = "Reservation introuvable")
    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@Parameter(description = "Identifiant de la reservation") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Creer une reservation")
    @ApiResponse(responseCode = "201", description = "Reservation creee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequestDto reservation) {
        return reservationService.create(reservation);
    }

    @Operation(summary = "Modifier une reservation")
    @ApiResponse(responseCode = "200", description = "Reservation modifiee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @ApiResponse(responseCode = "404", description = "Reservation introuvable")
    @PutMapping("/{id}")
    public ReservationResponseDTO update(@PathVariable Long id, @Valid @RequestBody ReservationRequestDto reservation) {
        return reservationService.update(id, reservation);
    }

    @Operation(summary = "Supprimer une reservation")
    @ApiResponse(responseCode = "204", description = "Reservation supprimee")
    @ApiResponse(responseCode = "404", description = "Reservation introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }

    @Operation(summary = "Affecter une reservation a un client")
    @ApiResponse(responseCode = "200", description = "Reservation affectee")
    @ApiResponse(responseCode = "404", description = "Reservation ou client introuvable")
    @PatchMapping("/{idReservation}/affecter-client")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Creer une reservation et son contrat associe")
    @ApiResponse(responseCode = "201", description = "Reservation et contrat crees")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @ApiResponse(responseCode = "404", description = "Client ou vehicule introuvable")
    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(@Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }

    @Operation(summary = "Keyword 2 - Reservations par client, vehicule et periode")
    @GetMapping("/par-client-vehicule")
    public List<ReservationResponseDTO> reservationsParClientVehicule(
            @RequestParam Long idClient, @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reservationService.reservationsParClientVehicule(idClient, idVehicule, debut, fin);
    }
}
