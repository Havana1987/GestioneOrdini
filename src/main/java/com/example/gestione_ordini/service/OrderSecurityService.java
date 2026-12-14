package com.example.gestione_ordini.service;

import com.example.gestione_ordini.repository.ClienteRepository;
import com.example.gestione_ordini.repository.OrdineRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("orderSecurity")
public class OrderSecurityService {

    private final OrdineRepository ordineRepository;
    private final ClienteRepository clienteRepository;

    public OrderSecurityService(OrdineRepository ordineRepository, ClienteRepository clienteRepository) {
        this.ordineRepository = ordineRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public boolean canAccessOrder(Long ordineId, Authentication authentication) {
        if (isAdmin(authentication)) return true;

        return ordineRepository.findById(ordineId)
                .map(ordine -> ordine.getCliente().getEmail().equalsIgnoreCase(authentication.getName()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean canAccessCliente(Long clienteId, Authentication authentication) {
        if (isAdmin(authentication)) return true;

        return clienteRepository.findById(clienteId)
                .map(cliente -> cliente.getEmail().equalsIgnoreCase(authentication.getName()))
                .orElse(false);
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
