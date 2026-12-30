package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

public record ClotureLocationsDTO(LocalDate dateReference, int reservationsCloturees, int vehiculesLiberes) {}
