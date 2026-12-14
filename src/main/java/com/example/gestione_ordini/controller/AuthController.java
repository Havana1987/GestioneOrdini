package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.request.RegisterRequest;
import com.example.gestione_ordini.model.response.RegisterResponse;
import com.example.gestione_ordini.repository.AppUserRepository;
import com.example.gestione_ordini.repository.model.AppUserEntity;
import com.example.gestione_ordini.service.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Gestione Utenti", description = "Registrazione degli utenti e visualizzazione dei dati relativi all'utente loggato")
public class AuthController {

    private final RegistrationService registrationService;


    public AuthController(AppUserRepository userRepository, PasswordEncoder passwordEncoder, RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrazione di un utente.",
            description = "Viene Effettuata la registrazione di un utente. Il profilo di default è sempre \"USER\"." +
                    "La username corrisponde all'indirizzo email di un cliente")
    @ApiResponse(responseCode = "201", description = "Utente Registrato")
    @ApiResponse(responseCode = "409", description = "Username già utilizzata",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request) {

        RegisterResponse response = registrationService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Richiesta dati utente loggato",
            description = "Vengono estratte la username e la lista dei privilegi dell'utente loggato")
    @ApiResponse(responseCode = "200", description = "Informazioni disponibili")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        ));
    }
}
