package br.com.linkevaga.dto;

import java.util.UUID;

public record ServiceItemResponse(
    UUID id,
    String category,
    String name,
    String description,
    Integer durationMinutes,
    Integer priceCents
) {}
