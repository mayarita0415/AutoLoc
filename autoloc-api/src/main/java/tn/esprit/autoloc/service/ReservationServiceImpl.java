package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.HashSet;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final PaiementMapper paiementMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponseDTO create(
            ReservationRequestDto dto) {

        validateBusinessRules(dto);

        Reservation reservation = new Reservation();

        applyDto(reservation, dto);

        return reservationMapper.toResponse(
                reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponseDTO findById(Long id) {

        return reservationMapper.toResponse(
                findReservationEntity(id));
    }

    @Override
    public List<ReservationResponseDTO> findAll() {

        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Override
    public ReservationResponseDTO update(
            Long id, ReservationRequestDto dto) {

        validateBusinessRules(dto);

        Reservation existante = findReservationEntity(id);

        applyDto(existante, dto);

        return reservationMapper.toResponse(
                reservationRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {

        Reservation reservation = findReservationEntity(id);

        if (reservation.getContrat() != null) {

            throw new IllegalArgumentException(
                    "Supprimez d'abord le contrat associe");
        }

        if (reservation.getVehicule() != null) {

            reservation.getVehicule()
                    .getReservations()
                    .remove(reservation);

            reservation.setVehicule(null);
        }

        if (reservation.getClient() != null) {

            reservation.getClient()
                    .getReservations()
                    .remove(reservation);

            reservation.setClient(null);
        }

        reservationRepository.delete(reservation);
    }

    @Override
    public ReservationResponseDTO affecterReservationAClient(
            Long idReservation,
            String nom,
            String prenom) {

        Reservation reservation =
                findReservationEntity(idReservation);

        List<Client> clients =
                clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(
                        nom, prenom);

        if (clients.isEmpty()) {

            throw new ResourceNotFoundException(
                    "Client", nom + " " + prenom);
        }

        if (clients.size() > 1) {

            throw new IllegalArgumentException(
                    "Plusieurs clients correspondent a ce nom et prenom");
        }

        Client client = clients.get(0);

        reservation.setClient(client);

        return reservationMapper.toResponse(
                reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO) {

        if (!requestDTO.dateFin().isAfter(requestDTO.dateDebut())) {

            throw new IllegalArgumentException(
                    "La date de fin doit etre strictement posterieure a la date de debut");
        }

        Reservation reservation = new Reservation();

        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(requestDTO.statut());

        reservation.setVehicule(
                findVehiculeEntity(requestDTO.vehiculeId()));

        reservation.setClient(
                findClientEntity(requestDTO.clientId()));

        Reservation savedReservation =
                reservationRepository.save(reservation);

        Contrat contrat = new Contrat();

        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(requestDTO.montantTotal());
        contrat.setValide(requestDTO.valide());
        contrat.setReservation(savedReservation);

        contrat.setPaiements(
                buildPaiements(requestDTO.paiements(), contrat));

        Contrat savedContrat =
                contratRepository.save(contrat);

        savedReservation.setContrat(savedContrat);

        return reservationMapper.toResponse(savedReservation);
    }

    private void applyDto(
            Reservation reservation,
            ReservationRequestDto dto) {

        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());

        reservation.setVehicule(
                findVehiculeEntity(dto.vehiculeId()));

        reservation.setClient(
                dto.clientId() == null
                        ? null
                        : findClientEntity(dto.clientId()));
    }

    private void validateBusinessRules(
            ReservationRequestDto dto) {

        if (!dto.dateFin().isAfter(dto.dateDebut())) {

            throw new IllegalArgumentException(
                    "La date de fin doit etre strictement posterieure a la date de debut");
        }
    }

    private Set<Paiement> buildPaiements(
            Set<PaiementCreateDto> paiementsDto,
            Contrat contrat) {

        if (paiementsDto == null || paiementsDto.isEmpty()) {
            return new HashSet<>();
        }

        Set<Paiement> paiements = new HashSet<>();

        for (PaiementCreateDto paiementDto : paiementsDto) {

            Paiement paiement =
                    paiementMapper.toEntity(paiementDto);

            paiement.setContrat(contrat);

            paiements.add(paiement);
        }

        return paiements;
    }

    private Reservation findReservationEntity(Long id) {

        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation", id));
    }

    private Vehicule findVehiculeEntity(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicule", id));
    }

    private Client findClientEntity(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> reservationsParClientVehicule(
            Long idClient,
            Long idVehicule,
            LocalDate debut,
            LocalDate fin) {

        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException(
                    "Periode invalide");
        }

        return reservationRepository
                .findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient,
                        idVehicule,
                        debut,
                        fin)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }
}