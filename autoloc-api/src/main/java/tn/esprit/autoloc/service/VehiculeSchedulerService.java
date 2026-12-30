package tn.esprit.autoloc.service;

import org.springframework.transaction.annotation.Transactional;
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
import tn.esprit.autoloc.web.dto.ClotureLocationsDTO;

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

    @Value("${scheduler.timezone}")
    private String schedulerTimezone;

    @Scheduled(cron = "${scheduler.vehicule.cloture.cron}", zone = "${scheduler.timezone}")
    @Transactional
    public ClotureLocationsDTO cloturerLocationsEtLibererVehicules() {
        LocalDate dateReference = LocalDate.now(ZoneId.of(schedulerTimezone));
        List<Reservation> reservations = reservationRepository.findReservationsToClose(
                dateReference, EnumSet.of(StatutReservation.TERMINEE, StatutReservation.ANNULEE));

        Set<Vehicule> vehicules = new HashSet<>();
        for (Reservation reservation : reservations) {
            reservation.setStatut(StatutReservation.TERMINEE);
            if (reservation.getVehicule() != null) vehicules.add(reservation.getVehicule());
            log.info("[Scheduler-Vehicule] reservationId={} -> TERMINEE", reservation.getIdReservation());
        }
        reservationRepository.saveAllAndFlush(reservations);

        int liberes = 0;
        for (Vehicule vehicule : vehicules) {
            // Ne pas rendre disponible un vehicule en maintenance ou deja reloue.
            boolean encoreLoue = reservationRepository
                    .existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThan(
                            vehicule.getIdVehicule(), StatutReservation.CONFIRMEE, dateReference, dateReference);
            if (vehicule.getStatut() == StatutVehicule.LOUE && !encoreLoue) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                liberes++;
                log.info("[Scheduler-Vehicule] vehiculeId={} -> DISPONIBLE", vehicule.getIdVehicule());
            }
        }
        log.info("[Scheduler-Vehicule] {} reservation(s) cloturee(s), {} vehicule(s) libere(s).",
                reservations.size(), liberes);
        return new ClotureLocationsDTO(dateReference, reservations.size(), liberes);
    }
}
