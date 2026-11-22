package com.trainday.health_service.api.DTO.Request;

import com.trainday.health_service.domain.models.enums.Role;

public record RegisterRequestTL(
        String cpf,
        String name,
        String email,
        Role role,
        String password) {
}
