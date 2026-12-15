package com.ecommerce.univ.catalogue;

import com.ecommerce.univ.catalogue.domain.Produit;
import com.ecommerce.univ.catalogue.dto.ProduitMapper;
import com.ecommerce.univ.catalogue.dto.ProduitRequestDTO;
import com.ecommerce.univ.catalogue.dto.ProduitResponseDTO;
import com.ecommerce.univ.catalogue.exception.ResourceNotFoundException;
import com.ecommerce.univ.catalogue.repository.ProduitRepository;
import com.ecommerce.univ.catalogue.service.ProduitService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires du service catalogue : repository mocke, mapper reel. */
class ProduitServiceTest {

    private ProduitRepository repository;
    private ProduitService service;

    @BeforeEach
    void setUp() {
        repository = mock(ProduitRepository.class);
        service = new ProduitService(repository, new ProduitMapper());
    }

    private static Produit produit(long id) {
        Produit p = new Produit();
        p.setId(id); p.setNom("Clavier"); p.setDescription("USB"); p.setPrix(25.5); p.setQuantiteStock(10);
        return p;
    }

    @Test
    void getAllProduits_mappeLesEntitesEnDTO() {
        when(repository.findAll()).thenReturn(List.of(produit(1), produit(2)));
        List<ProduitResponseDTO> res = service.getAllProduits();
        assertEquals(2, res.size());
        assertEquals("Clavier", res.get(0).getNom());
    }

    @Test
    void getProduitById_inexistant_leveResourceNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getProduitById(99L));
    }

    @Test
    void createProduit_sauvegardeEtRenvoieLeDTO() {
        when(repository.save(any(Produit.class))).thenAnswer(inv -> { Produit p = inv.getArgument(0); p.setId(7L); return p; });
        ProduitResponseDTO res = service.createProduit(new ProduitRequestDTO("Souris", "sans fil", 12.0, 5));
        assertEquals(7L, res.getId());
        assertEquals(12.0, res.getPrix());
        verify(repository).save(any(Produit.class));
    }

    @Test
    void updateProduit_metAJourLesChamps() {
        when(repository.findById(1L)).thenReturn(Optional.of(produit(1)));
        when(repository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));
        ProduitResponseDTO res = service.updateProduit(1L, new ProduitRequestDTO("Clavier RGB", "USB-C", 40.0, 3));
        assertEquals("Clavier RGB", res.getNom());
        assertEquals(3, res.getQuantiteStock());
    }

    @Test
    void deleteProduit_inexistant_leveResourceNotFound() {
        when(repository.existsById(5L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteProduit(5L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void validation_refuseUnPrixNegatifEtUnNomVide() {
        Validator v = Validation.buildDefaultValidatorFactory().getValidator();
        assertEquals(2, v.validate(new ProduitRequestDTO("", "x", -1.0, 1)).size());
        assertTrue(v.validate(new ProduitRequestDTO("Ok", "x", 1.0, 0)).isEmpty());
    }
}
