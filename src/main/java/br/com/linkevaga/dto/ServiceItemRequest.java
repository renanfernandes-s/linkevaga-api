package br.com.linkevaga.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ServiceItemRequest(
    @NotBlank String category,
    @NotBlank String name,
    String description,
    @NotNull @Min(10) Integer durationMinutes,
    @NotNull @Min(0) Integer priceCents,
    Boolean active
) {}
