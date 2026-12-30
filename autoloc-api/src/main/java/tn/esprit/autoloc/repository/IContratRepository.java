package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Collection;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByDateSignature(LocalDate dateSignature);

    // Keyword 1 : navigation Contrat -> Reservation -> Client.
    List<Contrat> findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom, String prenom);

    // JPQL 3 : le contrat n'a pas de dateFin propre ; celle de sa reservation fait foi.
    @Query("""
        select c from Contrat c join c.reservation r
        where c.valide = true and r.statut in :statuts
        and r.dateFin between :debut and :fin
        order by r.dateFin asc, c.idContrat asc
        """)
    List<Contrat> findContratsArrivantAEcheance(
            @Param("debut") LocalDate debut, @Param("fin") LocalDate fin,
            @Param("statuts") Collection<StatutReservation> statuts);
}
