package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDto;
import tn.esprit.autoloc.web.dto.ContratResponseDto;
import tn.esprit.autoloc.web.dto.PaiementCreateDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final PaiementMapper paiementMapper;
    private final ContratMapper contratMapper;

    @Override
    public ContratResponseDto create(ContratRequestDto dto) {

        Contrat contrat = new Contrat();

        applyDto(contrat, dto, true);

        return contratMapper.toResponse(
                contratRepository.save(contrat));
    }

    @Override
    public ContratResponseDto findById(Long id) {

        return contratMapper.toResponse(
                findContratEntity(id));
    }

    @Override
    public List<ContratResponseDto> findAll() {

        return contratRepository.findAll()
                .stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @Override
    public ContratResponseDto update(
            Long id, ContratRequestDto dto) {

        Contrat existant = findContratEntity(id);

        applyDto(existant, dto, false);

        return contratMapper.toResponse(
                contratRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {

        Contrat contrat = findContratEntity(id);

        if (contrat.getReservation() != null) {

            contrat.getReservation().setContrat(null);

            contrat.setReservation(null);
        }

        contratRepository.delete(contrat);
    }

    @Override
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {

        List<Contrat> contrats =
                contratRepository.findByDateSignature(
                        dateSignature);

        List<Reservation> reservations =
                reservationRepository.findByDateDebutAndDateFin(
                        dateDebut, dateFin);

        if (contrats.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Contrat", dateSignature.toString());
        }

        if (reservations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Reservation", dateDebut + " -> " + dateFin);
        }

        if (contrats.size() != 1 || reservations.size() != 1) {
            throw new IllegalArgumentException(
                    "Affectation ambigue : plusieurs contrats ou reservations correspondent");
        }

        Contrat contrat = contrats.get(0);
        Reservation reservation = reservations.get(0);

        if (reservation.getContrat() != null
                && reservation.getContrat() != contrat) {

            throw new IllegalArgumentException(
                    "Cette reservation possede deja un contrat");
        }

        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }

        contrat.setReservation(reservation);
        reservation.setContrat(contrat);

        return contratMapper.toContratDto(
                contratRepository.save(contrat));
    }

    private void applyDto(
            Contrat contrat,
            ContratRequestDto dto,
            boolean includePaiements) {

        contrat.setDateSignature(dto.dateSignature());
        contrat.setMontantTotal(dto.montantTotal());
        contrat.setValide(dto.valide());

        if (includePaiements || dto.reservationId() != null) {

            contrat.setReservation(
                    findReservation(dto.reservationId()));
        }

        if (includePaiements) {

            contrat.setPaiements(
                    buildPaiements(dto.paiements(), contrat));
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

    private Reservation findReservation(Long reservationId) {

        if (reservationId == null) {
            return null;
        }

        return reservationRepository.findById(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation", reservationId));
    }

    private Contrat findContratEntity(Long id) {

        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Contrat", id));
    }

    @Value("${scheduler.timezone}")
    private String schedulerTimezone;

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDto> contratsParClient(
            String nom, String prenom) {

        return contratRepository
                .findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
                        nom, prenom)
                .stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDto> contratsArrivantAEcheance(
            long heures) {

        if (heures <= 0 || heures > 87600) {

            throw new IllegalArgumentException(
                    "Le nombre d'heures doit etre compris entre 1 et 87600");
        }

        ZonedDateTime maintenant =
                ZonedDateTime.now(
                        ZoneId.of(schedulerTimezone));

        // L'echeance est fixee a 00h00 le jour du retour.
        LocalDate debut =
                maintenant.toLocalTime().equals(LocalTime.MIDNIGHT)
                        ? maintenant.toLocalDate()
                        : maintenant.toLocalDate().plusDays(1);

        LocalDate fin =
                maintenant.plusHours(heures).toLocalDate();

        if (fin.isBefore(debut)) {
            return List.of();
        }

        return contratRepository
                .findContratsArrivantAEcheance(
                        debut,
                        fin,
                        EnumSet.of(
                                StatutReservation.EN_ATTENTE,
                                StatutReservation.CONFIRMEE))
                .stream()
                .map(contratMapper::toResponse)
                .toList();
    }
}