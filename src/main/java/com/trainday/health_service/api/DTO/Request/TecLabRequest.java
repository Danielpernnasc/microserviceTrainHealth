package com.trainday.health_service.api.DTO.Request;

import com.trainday.health_service.domain.models.enums.Role;

public record TecLabRequest(
        String name,
        String email,
        String bornDate,
        String cpf,
        String phone,
        String address,
        Role role,
        Boolean active
) {
}
