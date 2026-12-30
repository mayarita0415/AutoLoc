package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.*;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findFirstByImmatriculationIgnoreCase(String immatriculation);

    // JPQL 1 : intervalles [debut, fin[ ; deux locations successives peuvent se toucher.
    @Query("""
        select v from Vehicule v join v.agence a
        where lower(a.ville) = lower(:ville) and v.categorie = :categorie and v.statut = :statut
        and not exists (
            select r.idReservation from Reservation r
            where r.vehicule = v and r.statut in :statutsBloquants
              and r.dateDebut < :fin and r.dateFin > :debut
        )
        order by v.idVehicule
        """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville, @Param("categorie") CategorieVehicule categorie,
            @Param("debut") LocalDate debut, @Param("fin") LocalDate fin,
            @Param("statut") StatutVehicule statut,
            @Param("statutsBloquants") Collection<StatutReservation> statutsBloquants);
}
