package com.trainday.health_service.aplication.service;

import com.trainday.health_service.api.DTO.Request.LoginRequest;
import com.trainday.health_service.api.DTO.Request.RegisterRequestTL;
import com.trainday.health_service.api.DTO.Response.LoginTLResponse;
import com.trainday.health_service.domain.models.LoginTecLab;
import com.trainday.health_service.domain.models.enums.Role;
import com.trainday.health_service.domain.repository.LoginTecLabRepository;
import com.trainday.health_service.infra.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class LoginTecLabService {

    private final LoginTecLabRepository loginTecLabRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginTecLabService(
            LoginTecLabRepository loginTecLabRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ){
        this.loginTecLabRepository = loginTecLabRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginTLResponse createLoginTL(String cpf, RegisterRequestTL requestTL){
       if(loginTecLabRepository.existsByCpf(cpf) || loginTecLabRepository.existsByEmail(requestTL.email())){
           throw new RuntimeException("LoginDoctor with this CRM or Email already exists");
       }

        LoginTecLab loginTecLab = new LoginTecLab();
        loginTecLab.setCpf(cpf);
        loginTecLab.setName(requestTL.name());
        loginTecLab.setEmail(requestTL.email());
        loginTecLab.setRole(requestTL.role());
        loginTecLab.setPassword(requestTL.password());
        loginTecLab.setPassword(passwordEncoder.encode(requestTL.password()));

        LoginTecLab saved = loginTecLabRepository.save(loginTecLab);

        return new LoginTLResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getCpf(),
                saved.getRole()
        );

    }

    public String authenticate(LoginRequest request){
        Optional<LoginTecLab> user = loginTecLabRepository.findByEmail(request.login());

        if(user.isEmpty()){
            user = loginTecLabRepository.findByCpf(request.login());
        }

        LoginTecLab login = user.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario não encontrado"));

        if(!passwordEncoder.matches(request.password(), login.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Senha incorreta");
        }

        Role role = Optional.ofNullable(login.getRole())
                .orElse(Role.LAB_TECHNIC);
        return jwtService.generateToken(
                login.getEmail(),
                login.getCpf(),
                login.getId(),
                login.getCpf(),
                role.name());


    }
}
