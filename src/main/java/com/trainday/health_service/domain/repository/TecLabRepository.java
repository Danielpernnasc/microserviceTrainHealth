package com.trainday.health_service.domain.repository;

import com.trainday.health_service.domain.models.TecLab;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TecLabRepository extends MongoRepository<TecLab, String> {
    Optional<TecLab> findByCpf(String cpf);
    Optional<TecLab> findByEmail(String email);
}
