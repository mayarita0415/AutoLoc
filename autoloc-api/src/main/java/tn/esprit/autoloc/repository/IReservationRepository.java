package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.util.Collection;
import java.time.LocalDate;
import java.util.List;


public interface IReservationRepository extends JpaRepository<Reservation, Long> {
	List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

	@Query("""
		select r from Reservation r
		where r.dateFin <= :dateReference
		and r.statut not in :statutsExclus
		""")
	List<Reservation> findReservationsToClose(
			@Param("dateReference") LocalDate dateReference,
			@Param("statutsExclus") Collection<StatutReservation> statutsExclus);

    // Keyword 2 : filtre sur client, vehicule et date de fin, tri decroissant.
    List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);

    boolean existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThan(
            Long idVehicule, StatutReservation statut, LocalDate debut, LocalDate fin);
}
