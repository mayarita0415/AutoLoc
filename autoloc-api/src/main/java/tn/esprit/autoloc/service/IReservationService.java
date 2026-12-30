package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ReservationRequestDto;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.util.List;
import java.time.LocalDate;

public interface IReservationService {
    ReservationResponseDTO create(ReservationRequestDto reservation);
    ReservationResponseDTO findById(Long id);
    List<ReservationResponseDTO> findAll();
    ReservationResponseDTO update(Long id, ReservationRequestDto reservation);
    void deleteById(Long id);
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);

    List<ReservationResponseDTO> reservationsParClientVehicule(Long idClient, Long idVehicule,
                                                             LocalDate debut, LocalDate fin);
}
