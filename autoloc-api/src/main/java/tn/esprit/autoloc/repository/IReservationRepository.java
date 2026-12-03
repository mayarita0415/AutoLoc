package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.util.Collection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
	Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

	@Query("""
		select r from Reservation r
		where r.dateFin <= :dateReference
		and r.statut not in :statutsExclus
		""")
	List<Reservation> findReservationsToClose(
			@Param("dateReference") LocalDate dateReference,
			@Param("statutsExclus") Collection<StatutReservation> statutsExclus);
}

