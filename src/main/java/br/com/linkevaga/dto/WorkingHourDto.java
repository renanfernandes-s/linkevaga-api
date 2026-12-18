package br.com.linkevaga.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record WorkingHourDto(
    @NotNull @Min(0) @Max(6) Short dayOfWeek,
    @NotNull LocalTime startTime,
    @NotNull LocalTime endTime,
    LocalTime breakStart,
    LocalTime breakEnd,
    @NotNull Boolean active
) {}
