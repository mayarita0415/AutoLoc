package tn.esprit.autoloc.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;
    @Value("${scheduler.timezone}")
    private String schedulerTimezone;

    @Scheduled(cron = "${scheduler.vehicule.cloture.cron}", zone = "${scheduler.timezone}")
    @Transactional
    public void cloturerLocationsEtLibererVehicules() {
        LocalDate dateReference = LocalDate.now(ZoneId.of(schedulerTimezone));
        Set<StatutReservation> statutsExclus = EnumSet.of(StatutReservation.TERMINEE, StatutReservation.ANNULEE);

        List<Reservation> reservations = reservationRepository.findReservationsToClose(dateReference, statutsExclus);
        if (reservations.isEmpty()) {
            log.info("[Scheduler-Vehicule] Aucune reservation a cloturer.");
            return;
        }

        Set<Vehicule> vehicules = new HashSet<>();
        for (Reservation reservation : reservations) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehicules.add(vehicule);
            }
        }

        reservationRepository.saveAll(reservations);
        vehiculeRepository.saveAll(vehicules);

        log.info("[Scheduler-Vehicule] {} reservation(s) cloturee(s), {} vehicule(s) repasse(s) a DISPONIBLE.",
                reservations.size(), vehicules.size());
    }
}


