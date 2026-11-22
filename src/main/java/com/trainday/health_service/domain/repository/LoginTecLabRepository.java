package com.trainday.health_service.domain.repository;

import com.trainday.health_service.domain.models.LoginTecLab;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LoginTecLabRepository extends MongoRepository<LoginTecLab, String> {

    Optional<LoginTecLab> findByEmail(String email);

    Optional<LoginTecLab> findByCpf(String cpf);

    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);
}
