package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.web.dto.ContratResponseDto;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {
    private final IContratService contratService;

    // Le planificateur ignore la valeur retour ; le profil demo la rend visible.
    @Scheduled(cron = "${scheduler.contrat.expiration.cron}", zone = "${scheduler.timezone}")
    public List<ContratResponseDto> identifierContratsProchesEcheance() {
        List<ContratResponseDto> contrats = contratService.contratsArrivantAEcheance(48);
        log.info("[Scheduler-Contrat] {} contrat(s) arrivent a echeance sous 48h.", contrats.size());
        for (ContratResponseDto contrat : contrats) {
            log.info("[Scheduler-Contrat] contratId={} reservationId={} dateFin={}",
                    contrat.idContrat(), contrat.reservationId(), contrat.dateFinReservation());
        }
        return contrats;
    }
}
