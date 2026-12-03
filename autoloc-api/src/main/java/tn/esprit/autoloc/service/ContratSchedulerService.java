package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;
    @Value("${scheduler.timezone}")
    private String schedulerTimezone;

    @Scheduled(cron = "${scheduler.contrat.expiration.cron}", zone = "${scheduler.timezone}")
    public void identifierContratsProchesEcheance() {
        LocalDate dateDebutFenetre = LocalDate.now(ZoneId.of(schedulerTimezone));
        LocalDate dateFinFenetre = dateDebutFenetre.plusDays(2);

        List<Contrat> contrats = contratRepository.findByReservationDateFinBetween(dateDebutFenetre, dateFinFenetre);
        if (contrats.isEmpty()) {
            log.info("[Scheduler-Contrat] Aucun contrat n'arrive a echeance sous 48h.");
            return;
        }

        log.info("[Scheduler-Contrat] {} contrat(s) arrivent a echeance sous 48h.", contrats.size());
        for (Contrat contrat : contrats) {
            Long idReservation = contrat.getReservation() != null ? contrat.getReservation().getIdReservation() : null;
            LocalDate dateFinReservation = contrat.getReservation() != null ? contrat.getReservation().getDateFin() : null;
            log.info("[Scheduler-Contrat] Contrat id={} reservationId={} dateFin={}",
                    contrat.getIdContrat(), idReservation, dateFinReservation);
        }
    }
}


