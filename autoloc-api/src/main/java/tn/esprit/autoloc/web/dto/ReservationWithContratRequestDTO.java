package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record ReservationWithContratRequestDTO(
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull StatutReservation statut,
        @NotNull Long vehiculeId,
        @NotNull Long clientId,
        @NotNull LocalDate dateSignature,
        @NotNull @DecimalMin("0.0") BigDecimal montantTotal,
        @NotNull Boolean valide,
        Set<@NotNull @Valid PaiementCreateDto> paiements
) {
}