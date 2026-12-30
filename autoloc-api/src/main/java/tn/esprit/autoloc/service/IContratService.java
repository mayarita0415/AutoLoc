package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratRequestDto;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    ContratResponseDto create(ContratRequestDto contrat);
    ContratResponseDto findById(Long id);
    List<ContratResponseDto> findAll();
    ContratResponseDto update(Long id, ContratRequestDto contrat);
    void deleteById(Long id);
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<ContratResponseDto> contratsParClient(String nom, String prenom);
    List<ContratResponseDto> contratsArrivantAEcheance(long heures);
}
