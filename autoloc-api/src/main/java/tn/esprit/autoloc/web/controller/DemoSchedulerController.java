package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.ContratSchedulerService;
import tn.esprit.autoloc.service.VehiculeSchedulerService;
import tn.esprit.autoloc.web.dto.ClotureLocationsDTO;
import tn.esprit.autoloc.web.dto.ContratResponseDto;
import java.util.List;

// Uniquement pour la validation du TP, jamais expose dans le profil MySQL normal.
@Profile("demo")
@RestController
@RequestMapping("/demo/schedulers")
@RequiredArgsConstructor
public class DemoSchedulerController {
    private final ContratSchedulerService contratSchedulerService;
    private final VehiculeSchedulerService vehiculeSchedulerService;

    @Operation(summary = "Demo - Executer maintenant la verification quotidienne des contrats")
    @PostMapping("/contrats")
    public List<ContratResponseDto> contrats() {
        return contratSchedulerService.identifierContratsProchesEcheance();
    }

    @Operation(summary = "Demo - Executer maintenant la cloture quotidienne des locations")
    @PostMapping("/vehicules")
    public ClotureLocationsDTO vehicules() {
        return vehiculeSchedulerService.cloturerLocationsEtLibererVehicules();
    }
}
