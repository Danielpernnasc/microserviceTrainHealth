package com.trainday.health_service.api.controller;


import com.trainday.health_service.api.DTO.Request.TecLabRequest;
import com.trainday.health_service.api.DTO.Response.TecLabResponse;
import com.trainday.health_service.aplication.service.TecLabService;
import com.trainday.health_service.domain.models.TecLab;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/TecLabs")
@SecurityRequirement(name = "bearerAuth")
public class TecLabController {
    private final TecLabService tecLabService;

    public TecLabController(TecLabService tecLabService){
        this.tecLabService = tecLabService;
    }


    @PostMapping("/{cpf}")
    public ResponseEntity<TecLab> createTL(

            @RequestBody TecLabRequest request, Authentication authentication) {
        String tecLabId = authentication.getName();
        System.out.println("Authenticated user: " + authentication.getName());

       TecLab createdTecLab = tecLabService.createTec(tecLabId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdTecLab);
    }

    @GetMapping("/{cpf}")
    public ResponseEntity<TecLabResponse> getTecByCpf(Authentication authentication) {
        System.out.println("Authenticated user: " + authentication.getName());
        String authenticatedCpf = authentication.getName();
        TecLabResponse tecLab = tecLabService.getTecByCpf(authenticatedCpf);
        TecLabResponse response = new TecLabResponse(
                tecLab.userId(),
                tecLab.name(),
                tecLab.email(),
                tecLab.cpf(),
                tecLab.bornDate(),
                tecLab.address(),
                tecLab.phone(),
                tecLab.active(),
                tecLab.role()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cpf}")
    public TecLab updateTec(Authentication authentication, @RequestBody TecLabRequest updateTecLab) {
        String authenticatedCpf = authentication.getName();
        return tecLabService.updateTec(authenticatedCpf, updateTecLab);
    }

    @PatchMapping("/{cpf}")
    public TecLab partialUpdateTec(   Authentication authentication,
                                      @RequestBody TecLabRequest patchAthlete) {
        String authenticatedCpf = authentication.getName();
        return tecLabService.patchTec(authenticatedCpf, patchAthlete);
    }

    @DeleteMapping("/{id}")
    public void deleteTec(Authentication authentication) {
        String cpf = authentication.getName();
        tecLabService.deleteTec(cpf);
    }
}
