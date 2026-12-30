package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.AgenceRequestDto;
import tn.esprit.autoloc.web.dto.AgenceResponseDto;

import java.util.List;
import java.math.BigDecimal;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceService {
    AgenceResponseDto create(AgenceRequestDto agence);
    AgenceResponseDto findById(Long id);
    List<AgenceResponseDto> findAll();
    AgenceResponseDto update(Long id, AgenceRequestDto agence);
    void deleteById(Long id);

    List<AgenceResponseDto> agencesAvecContratSuperieurA(BigDecimal montant);
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
