package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDto;
import tn.esprit.autoloc.web.dto.ContratResponseDto;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister tous les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats recuperee")
    @GetMapping
    public List<ContratResponseDto> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Consulter un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat trouve")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public ContratResponseDto findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Creer un contrat")
    @ApiResponse(responseCode = "201", description = "Contrat cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponseDto create(@Valid @RequestBody ContratRequestDto contrat) {
        return contratService.create(contrat);
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public ContratResponseDto update(@PathVariable Long id, @Valid @RequestBody ContratRequestDto contrat) {
        return contratService.update(id, contrat);
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprime")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Affecter un contrat a une reservation")
    @ApiResponse(responseCode = "200", description = "Affectation realisee")
    @ApiResponse(responseCode = "404", description = "Contrat ou reservation introuvable")
    @PatchMapping("/affecter-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Keyword 1 - Contrats par nom et prenom du client")
    @GetMapping("/par-client")
    public List<ContratResponseDto> contratsParClient(@RequestParam String nom, @RequestParam String prenom) {
        return contratService.contratsParClient(nom, prenom);
    }

    @Operation(summary = "JPQL 3 - Contrats arrivant a echeance sous N heures")
    @GetMapping("/echeances")
    public List<ContratResponseDto> contratsArrivantAEcheance(@RequestParam(defaultValue = "48") long heures) {
        return contratService.contratsArrivantAEcheance(heures);
    }
}
