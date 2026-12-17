package br.com.linkevaga.dto;

import java.util.List;
import java.util.UUID;

public record ProfessionalProfileResponse(
    UUID id,
    String name,
    String slug,
    String roleTitle,
    String bio,
    String avatarUrl,
    String phone,
    List<ServiceItemResponse> services
) {}
