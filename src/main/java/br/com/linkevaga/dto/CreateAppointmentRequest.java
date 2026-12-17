package br.com.linkevaga.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateAppointmentRequest(
    @NotNull UUID serviceId,
    @NotBlank String clientName,
    @NotBlank String clientPhone,
    @NotNull LocalDate appointmentDate,
    @NotNull LocalTime startTime,
    String notes
) {}
