package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.VehiculeRequestDto;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDto;

import java.util.List;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.CategorieVehicule;

public interface IVehiculeService {
    VehiculeResponseDto create(VehiculeRequestDto vehicule);
    VehiculeResponseDto findById(Long id);
    List<VehiculeResponseDto> findAll();
    VehiculeResponseDto update(Long id, VehiculeRequestDto vehicule);
    void deleteById(Long id);
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    List<VehiculeResponseDto> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                 LocalDate debut, LocalDate fin);
}
