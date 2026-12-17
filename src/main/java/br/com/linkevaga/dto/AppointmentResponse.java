package br.com.linkevaga.dto;

import br.com.linkevaga.domain.enums.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentResponse(
    UUID id,
    String serviceName,
    Integer priceCents,
    String clientName,
    String clientPhone,
    LocalDate appointmentDate,
    LocalTime startTime,
    LocalTime endTime,
    AppointmentStatus status,
    String notes
) {}
