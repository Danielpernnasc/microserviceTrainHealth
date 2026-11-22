package com.trainday.health_service.api.controller;

import com.trainday.health_service.api.DTO.Request.LoginRequest;
import com.trainday.health_service.api.DTO.Request.RegisterRequestTL;
import com.trainday.health_service.api.DTO.Response.LoginTLResponse;
import com.trainday.health_service.aplication.service.LoginTecLabService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final LoginTecLabService loginTecLabService;

    public AuthController(LoginTecLabService loginTecLabService) {
        this.loginTecLabService = loginTecLabService;
    }

    @PostMapping("/register")
    public LoginTLResponse register(@RequestBody RegisterRequestTL request) {
        return loginTecLabService.createLoginTL(request.cpf(), request);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        String token = loginTecLabService.authenticate(request);
        return ResponseEntity.ok(token);
    }
}
