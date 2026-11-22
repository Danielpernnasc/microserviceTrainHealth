package com.trainday.health_service.aplication.service;

import com.trainday.health_service.api.DTO.Request.TecLabRequest;
import com.trainday.health_service.domain.models.LoginTecLab;
import com.trainday.health_service.domain.models.TecLab;
import com.trainday.health_service.domain.repository.LoginTecLabRepository;
import com.trainday.health_service.domain.repository.TecLabRepository;

import java.time.LocalDate;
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
        tecLab.setBornDate(LocalDate.parse(request.bornDate()).atStartOfDay());
        tecLab.setAddress(request.address());
        tecLab.setPhone(request.phone());
        tecLab.setActive(request.active());
        tecLab.setActive(request.active());


        try{
            return tecLabRepository.save(tecLab);

        }catch (Exception e){
            throw new RuntimeException("Error creating Doctor " + e.getMessage());
        }
    }
}
