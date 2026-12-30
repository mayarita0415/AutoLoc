package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.web.dto.ClientRequestDto;
import tn.esprit.autoloc.web.dto.ClientResponseDto;
import tn.esprit.autoloc.web.mapper.ClientMapper;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import tn.esprit.autoloc.web.dto.TopClientDTO;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public ClientResponseDto create(ClientRequestDto dto) {
        validateUniqueFields(dto.email(), dto.numPermis(), null);
        Client client = clientMapper.toEntity(dto);
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Override
    public ClientResponseDto findById(Long id) {
        return clientMapper.toResponse(findClientEntity(id));
    }

    @Override
    public List<ClientResponseDto> findAll() {
        return clientRepository.findAll().stream().map(clientMapper::toResponse).toList();
    }

    @Override
    public ClientResponseDto update(Long id, ClientRequestDto dto) {
        Client existant = findClientEntity(id);
        validateUniqueFields(dto.email(), dto.numPermis(), id);
        existant.setNom(dto.nom());
        existant.setPrenom(dto.prenom());
        existant.setEmail(dto.email());
        existant.setTelephone(dto.telephone());
        existant.setNumPermis(dto.numPermis());
        existant.setDateInscription(dto.dateInscription());
        return clientMapper.toResponse(clientRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client", id);
        }
        clientRepository.deleteById(id);
    }

    private Client findClientEntity(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private void validateUniqueFields(String email, String numPermis, Long currentClientId) {
        boolean emailExists = clientRepository.existsByEmailIgnoreCase(email);
        boolean permisExists = clientRepository.existsByNumPermisIgnoreCase(numPermis);

        if (currentClientId == null) {
            if (emailExists) {
                throw new IllegalArgumentException("Email deja utilise");
            }
            if (permisExists) {
                throw new IllegalArgumentException("Numero de permis deja utilise");
            }
            return;
        }

        Client current = findClientEntity(currentClientId);
        if (!current.getEmail().equalsIgnoreCase(email) && emailExists) {
            throw new IllegalArgumentException("Email deja utilise");
        }
        if (!current.getNumPermis().equalsIgnoreCase(numPermis) && permisExists) {
            throw new IllegalArgumentException("Numero de permis deja utilise");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> top5Clients() {
        return clientRepository.topClients(PageRequest.of(0, 5));
    }
}
