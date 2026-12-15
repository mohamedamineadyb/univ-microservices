package com.ecommerce.univ.commande;

import com.ecommerce.univ.commande.client.CatalogueClient;
import com.ecommerce.univ.commande.domain.Commande;
import com.ecommerce.univ.commande.dto.*;
import com.ecommerce.univ.commande.exception.ResourceNotFoundException;
import com.ecommerce.univ.commande.repository.CommandeRepository;
import com.ecommerce.univ.commande.service.CommandeService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service commande : repository et client Feign mockes. */
class CommandeServiceTest {

    private CommandeRepository repository;
    private CatalogueClient catalogueClient;
    private CommandeService service;

    @BeforeEach
    void setUp() {
        repository = mock(CommandeRepository.class);
        catalogueClient = mock(CatalogueClient.class);
        service = new CommandeService(repository, new CommandeMapper(), catalogueClient);
        when(repository.save(any(Commande.class))).thenAnswer(inv -> { Commande c = inv.getArgument(0); c.setId(1L); return c; });
    }

    @Test
    void createCommande_recupereLesPrixViaFeignEtCalculeLeTotal() {
        when(catalogueClient.getProduitById(1L)).thenReturn(new ProduitDTO(1L, "Clavier", "USB", 25.5, 10));
        when(catalogueClient.getProduitById(2L)).thenReturn(new ProduitDTO(2L, "Souris", "USB", 10.0, 10));

        CommandeResponseDTO res = service.createCommande(new CommandeRequestDTO(List.of(
                new LigneCommandeRequestDTO(1L, 2), new LigneCommandeRequestDTO(2L, 3))));

        assertEquals(81.0, res.getMontantTotal(), 0.001);
        assertEquals("EN_ATTENTE", res.getStatut());
        assertEquals(2, res.getLignes().size());
        verify(catalogueClient, times(2)).getProduitById(any());
    }

    @Test
    void getCommandeById_inexistante_leveResourceNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getCommandeById(42L));
    }

    @Test
    void updateStatut_changeLeStatut() {
        Commande c = new Commande();
        c.setId(1L); c.setStatut(Commande.StatutCommande.EN_ATTENTE); c.setMontantTotal(10.0);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        assertEquals("CONFIRMEE", service.updateStatut(1L, "CONFIRMEE").getStatut());
    }

    @Test
    void validation_refuseUneCommandeSansLigneOuAvecQuantiteNulle() {
        Validator v = Validation.buildDefaultValidatorFactory().getValidator();
        assertFalse(v.validate(new CommandeRequestDTO(List.of())).isEmpty());
        assertFalse(v.validate(new CommandeRequestDTO(List.of(new LigneCommandeRequestDTO(1L, 0)))).isEmpty());
        assertTrue(v.validate(new CommandeRequestDTO(List.of(new LigneCommandeRequestDTO(1L, 1)))).isEmpty());
    }
}
