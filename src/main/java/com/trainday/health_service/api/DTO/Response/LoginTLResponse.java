package com.trainday.health_service.api.DTO.Response;

import com.trainday.health_service.domain.models.enums.Role;

public record LoginTLResponse(
        String id,
        String name,
        String email,
        String cpf,
        Role role
) {
}
