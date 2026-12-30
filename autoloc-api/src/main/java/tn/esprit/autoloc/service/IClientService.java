package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ClientRequestDto;
import tn.esprit.autoloc.web.dto.ClientResponseDto;

import java.util.List;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientService {
    ClientResponseDto create(ClientRequestDto client);
    ClientResponseDto findById(Long id);
    List<ClientResponseDto> findAll();
    ClientResponseDto update(Long id, ClientRequestDto client);
    void deleteById(Long id);

    List<TopClientDTO> top5Clients();
}
