package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDto;
import tn.esprit.autoloc.web.dto.VehiculeResponseDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.HashSet;
import java.time.LocalDate;
import java.util.EnumSet;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeResponseDto create(VehiculeRequestDto dto) {
        Vehicule vehicule = new Vehicule();
        applyDto(vehicule, dto);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeResponseDto findById(Long id) {
        return vehiculeMapper.toResponse(findVehiculeEntity(id));
    }

    @Override
    public List<VehiculeResponseDto> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public VehiculeResponseDto update(Long id, VehiculeRequestDto dto) {
        Vehicule existant = findVehiculeEntity(id);
        applyDto(existant, dto);
        return vehiculeMapper.toResponse(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findVehiculeEntity(idVehicule);
        Equipement equipement = findEquipementEntity(idEquipement);

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new HashSet<>());
        }
        vehicule.getEquipements().add(equipement);

        return vehiculeMapper.toVehiculeDto(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        List<Maintenance> maintenances = maintenanceRepository.findByDescriptionIgnoreCase(description);
        if (maintenances.isEmpty()) throw new ResourceNotFoundException("Maintenance", description);
        if (maintenances.size() > 1) throw new IllegalArgumentException("Plusieurs maintenances ont cette description");
        Maintenance maintenance = maintenances.get(0);
        Vehicule vehicule = vehiculeRepository.findFirstByImmatriculationIgnoreCase(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", "immatriculation: " + immatriculation));

        // Synchroniser les deux cotes de la relation pour le DTO renvoye.
        if (maintenance.getVehicule() != null && maintenance.getVehicule() != vehicule
                && maintenance.getVehicule().getMaintenances() != null) {
            maintenance.getVehicule().getMaintenances().remove(maintenance);
        }
        if (vehicule.getMaintenances() == null) vehicule.setMaintenances(new HashSet<>());
        vehicule.getMaintenances().add(maintenance);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toVehiculeDto(vehicule);
    }

    private void applyDto(Vehicule vehicule, VehiculeRequestDto dto) {
        vehicule.setImmatriculation(dto.immatriculation());
        vehicule.setMarque(dto.marque());
        vehicule.setModele(dto.modele());
        vehicule.setCategorie(dto.categorie());
        vehicule.setTarifJournalier(dto.tarifJournalier());
        vehicule.setStatut(dto.statut());
        vehicule.setAgence(findAgenceEntity(dto.agenceId()));
        vehicule.setEquipements(findEquipements(dto.equipementIds()));
    }

    private Vehicule findVehiculeEntity(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence findAgenceEntity(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Set<Equipement> findEquipements(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(ids.stream().map(this::findEquipementEntity).toList());
    }

    private Equipement findEquipementEntity(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDto> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                        LocalDate debut, LocalDate fin) {
        if (!fin.isAfter(debut)) throw new IllegalArgumentException("La fin doit etre posterieure au debut");
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, debut, fin,
                StatutVehicule.DISPONIBLE, EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))
                .stream().map(vehiculeMapper::toResponse).toList();
    }
}
