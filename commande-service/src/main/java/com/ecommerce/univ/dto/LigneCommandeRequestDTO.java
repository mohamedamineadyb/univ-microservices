package com.ecommerce.univ.commande.dto;

import jakarta.validation.constraints.*;


public class LigneCommandeRequestDTO {

    @NotNull(message = "produitId est obligatoire")
    private Long produitId;

    @NotNull(message = "la quantite est obligatoire")
    @Positive(message = "la quantite doit etre positive")
    private Integer quantite;

    public LigneCommandeRequestDTO() {}

    public LigneCommandeRequestDTO(Long produitId, Integer quantite) {
        this.produitId = produitId;
        this.quantite = quantite;
    }

    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
}
