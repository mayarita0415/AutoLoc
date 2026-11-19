package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.PaiementCreateDto;
import tn.esprit.autoloc.web.dto.ReservationRequestDto;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final PaiementMapper paiementMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponseDto create(ReservationRequestDto dto) {
        validateBusinessRules(dto);
        Reservation reservation = new Reservation();
        applyDto(reservation, dto);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponseDto findById(Long id) {
        return reservationMapper.toResponse(findReservationEntity(id));
    }

    @Override
    public List<ReservationResponseDto> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    public ReservationResponseDto update(Long id, ReservationRequestDto dto) {
        validateBusinessRules(dto);
        Reservation existante = findReservationEntity(id);
        applyDto(existante, dto);
        return reservationMapper.toResponse(reservationRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    public ReservationResponseDto affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = findReservationEntity(idReservation);
        Client client = clientRepository.findFirstByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "nom/prenom: " + nom + " " + prenom));
        reservation.setClient(client);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponseDto creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        if (requestDTO.dateFin().isBefore(requestDTO.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas etre anterieure a la date de debut");
        }

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(requestDTO.statut());
        reservation.setVehicule(findVehiculeEntity(requestDTO.vehiculeId()));
        reservation.setClient(findClientEntity(requestDTO.clientId()));
        Reservation savedReservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(requestDTO.montantTotal());
        contrat.setValide(requestDTO.valide());
        contrat.setReservation(savedReservation);
        contrat.setPaiements(buildPaiements(requestDTO.paiements(), contrat));
        contratRepository.save(contrat);

        return reservationMapper.toResponse(savedReservation);
    }

    private void applyDto(Reservation reservation, ReservationRequestDto dto) {
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());
        reservation.setVehicule(findVehiculeEntity(dto.vehiculeId()));
        reservation.setClient(findClientEntity(dto.clientId()));
    }

    private void validateBusinessRules(ReservationRequestDto dto) {
        if (dto.dateFin().isBefore(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas etre anterieure a la date de debut");
        }
    }

    private Set<Paiement> buildPaiements(Set<PaiementCreateDto> paiementsDto, Contrat contrat) {
        if (paiementsDto == null || paiementsDto.isEmpty()) {
            return new HashSet<>();
        }

        Set<Paiement> paiements = new HashSet<>();
        for (PaiementCreateDto paiementDto : paiementsDto) {
            Paiement paiement = paiementMapper.toEntity(paiementDto);
            paiement.setContrat(contrat);
            paiements.add(paiement);
        }
        return paiements;
    }

    private Reservation findReservationEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Vehicule findVehiculeEntity(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Client findClientEntity(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
