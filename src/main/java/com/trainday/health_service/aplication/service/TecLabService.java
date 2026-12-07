package com.trainday.health_service.aplication.service;

import com.mongodb.DuplicateKeyException;
import com.trainday.health_service.api.DTO.Request.TecLabRequest;
import com.trainday.health_service.api.DTO.Response.TecLabResponse;
import com.trainday.health_service.domain.models.LoginTecLab;
import com.trainday.health_service.domain.models.TecLab;
import com.trainday.health_service.domain.models.enums.Role;
import com.trainday.health_service.domain.repository.LoginTecLabRepository;
import com.trainday.health_service.domain.repository.TecLabRepository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TecLabService {
    private final TecLabRepository tecLabRepository;
    private final LoginTecLabRepository loginTecLabRepository;
    public TecLabService(
            TecLabRepository tecLabRepository,
            LoginTecLabRepository loginTecLabRepository
    ){
        this.tecLabRepository = tecLabRepository;
        this.loginTecLabRepository = loginTecLabRepository;

    }

    public TecLab createTec(String cpf, TecLabRequest request){
        LoginTecLab user = loginTecLabRepository.findByCpf(cpf)
                .orElseThrow(() -> new RuntimeException("LoginDoctor not found"));
        if(tecLabRepository.findByCpf(user.getCpf()).isPresent()){
            throw  new ResponseStatusException(HttpStatus.CONFLICT, "Este login já possui um médico cadastrado");
        }

        TecLab tecLab = new TecLab();
        String name = user.getName();
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome do médico é obrigatório");
        }
        tecLab.setName(name);
        tecLab.setEmail(user.getEmail());
        tecLab.setEmail(user.getEmail());
        tecLab.setCpf(user.getCpf());
        tecLab.setUserId(user.getId());
        tecLab.setBornDate(LocalDate.parse(request.bornDate()).atStartOfDay());
        tecLab.setAddress(request.address());
        tecLab.setPhone(request.phone());
        tecLab.setActive(request.active());
        tecLab.setActive(request.active());
        tecLab.setRole(Optional.ofNullable(user.getRole()).orElse(Role.LAB_TECHNIC));


        try{
            return tecLabRepository.save(tecLab);

        }catch (Exception e){
            throw new RuntimeException("Error creating Doctor " + e.getMessage());
        }
    }

    public TecLabResponse getTecByCpf(String cpf) {
        TecLab tecLab = tecLabRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico não encontrado"));
        String userId = resolveUserId(tecLab);
        Role role = resolveRole(tecLab);

        return new TecLabResponse(
                userId,
                tecLab.getName(),
                tecLab.getEmail(),
                tecLab.getCpf(),
                tecLab.getBornDate().toString(),
                tecLab.getAddress(),
                tecLab.getPhone(),
                tecLab.getActive(),
                role.name()
        );
    }

    private String resolveUserId(TecLab tecLab) {
        if (tecLab.getUserId() != null && !tecLab.getUserId().isBlank()) {
            return tecLab.getUserId();
        }

        String userId = loginTecLabRepository.findByCpf(tecLab.getCpf())
                .map(LoginTecLab::getId)
                .orElse(null);

        if (userId != null && !userId.isBlank()) {
            tecLab.setUserId(userId);
            tecLabRepository.save(tecLab);
        }

        return userId;
    }

    private Role resolveRole(TecLab tecLab) {
        if (tecLab.getRole() != null) {
            return tecLab.getRole();
        }

        Role role = loginTecLabRepository.findByCpf(tecLab.getCpf())
                .map(LoginTecLab::getRole)
                .orElse(Role.LAB_TECHNIC);

        tecLab.setRole(role);
        tecLabRepository.save(tecLab);
        return role;
    }

    public TecLab updateTec(String cpf, TecLabRequest request) {
        TecLab existtecLab = tecLabRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico não encontrado"));
        resolveUserId(existtecLab);
        resolveRole(existtecLab);

        Optional.ofNullable(request.name())
                .ifPresent(existtecLab::setName);
        Optional.ofNullable(request.email())
                .ifPresent(existtecLab::setEmail);
        Optional.ofNullable(request.cpf())
                .ifPresent(existtecLab::setCpf);
        Optional.ofNullable(request.bornDate())
                .ifPresent(bornDate -> existtecLab.setBornDate(LocalDate.parse(bornDate).atStartOfDay()));
        Optional.ofNullable(request.address())
                .ifPresent(existtecLab::setAddress);
        Optional.ofNullable(request.phone())
                .ifPresent(existtecLab::setPhone);
        Optional.ofNullable(request.active())
                .ifPresent(existtecLab::setActive);

        try {
            return tecLabRepository.save(existtecLab);
        } catch (DuplicateKeyException e) {
            throw new TechLabCpfAlreadyExistsException(existtecLab.getCpf());
        }
    }

   public TecLab patchTec(String cpf, TecLabRequest request) {
        TecLab tecLab = tecLabRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico não encontrado"));
       resolveUserId(tecLab);
       resolveRole(tecLab);

        if(request.name() != null) {
            tecLab.setName(request.name());
        }

        if(request.email() != null) {
            tecLab.setEmail(request.email());
        }
        if(request.cpf() != null) {
            tecLab.setCpf(request.cpf());
        }
        if(request.bornDate() != null) {
            tecLab.setBornDate(LocalDate.parse(request.bornDate()).atStartOfDay());
        }
        if(request.address() != null) {
            tecLab.setAddress(request.address());
        }
        if(request.phone() != null) {
            tecLab.setPhone(request.phone());
        }
        if(request.active() != null) {
            tecLab.setActive(request.active());
        }

        return tecLabRepository.save(tecLab);

    }

   public void deleteTec(String id) {
        TecLab tecLab = tecLabRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico não encontrado"));
       String userId = tecLab.getUserId();

      tecLabRepository.deleteById(id);   // 👈 primeiro
       loginTecLabRepository.deleteById(userId); // 👈 depois
    }
}
