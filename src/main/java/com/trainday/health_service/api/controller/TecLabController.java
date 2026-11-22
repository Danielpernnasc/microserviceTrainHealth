package com.trainday.health_service.api.controller;


import com.trainday.health_service.api.DTO.Request.TecLabRequest;
import com.trainday.health_service.aplication.service.TecLabService;
import com.trainday.health_service.domain.models.TecLab;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/TecLabs")
public class TecLabController {
    private final TecLabService tecLabService;

    public TecLabController(TecLabService tecLabService){
        this.tecLabService = tecLabService;
    }


    @PostMapping("/{cpf}")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    public TecLab createTL(
            @PathVariable("cpf") String cpf,
            @RequestBody TecLabRequest request) {
        return tecLabService.createTec(cpf, request);
    }
}
