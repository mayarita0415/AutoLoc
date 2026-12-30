package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceRequestDto;
import tn.esprit.autoloc.web.dto.AgenceResponseDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;
import java.math.BigDecimal;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

@Service
@Transactional
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceResponseDto create(AgenceRequestDto dto) {
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    public AgenceResponseDto findById(Long id) {
        return agenceMapper.toResponse(findAgenceEntity(id));
    }

    @Override
    public List<AgenceResponseDto> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    public AgenceResponseDto update(Long id, AgenceRequestDto dto) {
        Agence existante = findAgenceEntity(id);
        existante.setNom(dto.nom());
        existante.setVille(dto.ville());
        existante.setAdresse(dto.adresse());
        existante.setTelephone(dto.telephone());
        return agenceMapper.toResponse(agenceRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    private Agence findAgenceEntity(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDto> agencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return agenceRepository.chiffreAffairesParAgence();
    }
}
