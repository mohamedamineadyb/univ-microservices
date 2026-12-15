package com.ecommerce.univ.catalogue.dto;

import jakarta.validation.constraints.*;


public class ProduitRequestDTO {


    @NotBlank(message = "le nom est obligatoire")
    @Size(max = 150)
    private String nom;

    private String description;


    @NotNull(message = "le prix est obligatoire")
    @Positive(message = "le prix doit etre positif")
    private Double prix;

    @NotNull(message = "la quantite en stock est obligatoire")
    @PositiveOrZero(message = "le stock ne peut pas etre negatif")
    private Integer quantiteStock;

    public ProduitRequestDTO() {}

    public ProduitRequestDTO(String nom, String description, Double prix, Integer quantiteStock) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantiteStock = quantiteStock;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }
    public Integer getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(Integer quantiteStock) { this.quantiteStock = quantiteStock; }
}
