package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.domain.Client;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {
	List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByNumPermisIgnoreCase(String numPermis);

    // JPQL 4 : limite par Pageable (JPQL n'a pas de LIMIT).
    @Query("""
        select new tn.esprit.autoloc.web.dto.TopClientDTO(c.idClient, c.nom, c.prenom, count(r))
        from Client c join c.reservations r
        group by c.idClient, c.nom, c.prenom
        order by count(r) desc, c.idClient asc
        """)
    List<TopClientDTO> topClients(Pageable pageable);
}
