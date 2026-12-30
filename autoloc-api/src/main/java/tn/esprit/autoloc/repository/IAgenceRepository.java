package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    // Keyword 3 : DISTINCT evite les agences dupliquees.
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    // JPQL 2 : inclut les agences sans contrat, avec un total de zero.
    @Query("""
        select new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(
            a.idAgence, a.nom, coalesce(sum(c.montantTotal), 0))
        from Agence a left join a.vehicules v left join v.reservations r left join r.contrat c
        group by a.idAgence, a.nom
        order by coalesce(sum(c.montantTotal), 0) desc, a.idAgence asc
        """)
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
