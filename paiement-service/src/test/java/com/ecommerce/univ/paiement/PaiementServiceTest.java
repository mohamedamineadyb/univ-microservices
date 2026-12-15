package com.ecommerce.univ.paiement;

import com.ecommerce.univ.paiement.client.CommandeClient;
import com.ecommerce.univ.paiement.domain.Paiement;
import com.ecommerce.univ.paiement.dto.CommandeDTO;
import com.ecommerce.univ.paiement.dto.PaiementMapper;
import com.ecommerce.univ.paiement.dto.PaiementRequestDTO;
import com.ecommerce.univ.paiement.dto.PaiementResponseDTO;
import com.ecommerce.univ.paiement.exception.ResourceNotFoundException;
import com.ecommerce.univ.paiement.repository.PaiementRepository;
import com.ecommerce.univ.paiement.service.PaiementService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service paiement : repository et client Feign mockes. */
class PaiementServiceTest {

    private PaiementRepository repository;
    private CommandeClient commandeClient;
    private PaiementService service;

    @BeforeEach
    void setUp() {
        repository = mock(PaiementRepository.class);
        commandeClient = mock(CommandeClient.class);
        service = new PaiementService(repository, new PaiementMapper(), commandeClient);
    }

    @Test
    void createPaiement_reprendLeMontantDeLaCommandeObtenueViaFeign() {
        when(commandeClient.getCommandeById(1L)).thenReturn(new CommandeDTO(1L, LocalDateTime.now(), "EN_ATTENTE", 51.0));
        when(repository.save(any(Paiement.class))).thenAnswer(inv -> { Paiement p = inv.getArgument(0); p.setId(3L); return p; });

        PaiementResponseDTO res = service.createPaiement(new PaiementRequestDTO(1L, "CARTE_BANCAIRE"));

        assertEquals(3L, res.getId());
        assertEquals(51.0, res.getMontant());
        assertEquals("ACCEPTE", res.getStatut());
        verify(commandeClient).getCommandeById(1L);
    }

    @Test
    void getPaiementById_inexistant_leveResourceNotFound() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getPaiementById(9L));
    }

    @Test
    void validation_refuseUnModeDePaiementInconnu() {
        Validator v = Validation.buildDefaultValidatorFactory().getValidator();
        assertFalse(v.validate(new PaiementRequestDTO(1L, "CARTE")).isEmpty());
        assertFalse(v.validate(new PaiementRequestDTO(null, "PAYPAL")).isEmpty());
        assertTrue(v.validate(new PaiementRequestDTO(1L, "PAYPAL")).isEmpty());
    }
}
