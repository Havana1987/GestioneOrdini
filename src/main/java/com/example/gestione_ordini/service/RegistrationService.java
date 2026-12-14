package com.example.gestione_ordini.service;

import com.example.gestione_ordini.model.request.RegisterRequest;
import com.example.gestione_ordini.model.response.RegisterResponse;
import com.example.gestione_ordini.repository.AppUserRepository;
import com.example.gestione_ordini.repository.model.AppUserEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username già utilizzato"
            );
        }

        AppUserEntity user = new AppUserEntity();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        user.setEnabled(true);

        AppUserEntity savedUser = userRepository.save(user);

        return new RegisterResponse(savedUser.getUsername(), savedUser.getRole());
    }
}
