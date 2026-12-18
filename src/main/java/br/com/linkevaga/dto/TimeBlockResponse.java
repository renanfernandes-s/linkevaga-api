package br.com.linkevaga.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record TimeBlockResponse(
    UUID id,
    LocalDate blockDate,
    LocalTime startTime,
    LocalTime endTime,
    String reason
) {}
