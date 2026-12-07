package com.trainday.health_service.api.DTO.Response;

public record TecLabResponse(
        String userId,
        String name,
        String email,
        String cpf,
        String bornDate,
        String address,
        String phone,
        Boolean active,
        String role
) {
}
