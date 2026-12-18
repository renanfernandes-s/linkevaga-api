package br.com.linkevaga.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeBlockRequest(
    @NotNull LocalDate blockDate,
    LocalTime startTime,
    LocalTime endTime,
    String reason
) {}
