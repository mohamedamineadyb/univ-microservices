package com.ecommerce.univ.paiement.dto;

import jakarta.validation.constraints.*;


public class PaiementRequestDTO {


    @NotNull(message = "commandeId est obligatoire")
    private Long commandeId;

    @NotBlank(message = "modePaiement est obligatoire")
    @Pattern(regexp = "CARTE_BANCAIRE|VIREMENT|PAYPAL|ESPECES", message = "modePaiement doit valoir CARTE_BANCAIRE, VIREMENT, PAYPAL ou ESPECES")
    private String modePaiement;

    public PaiementRequestDTO() {}

    public PaiementRequestDTO(Long commandeId, String modePaiement) {
        this.commandeId = commandeId;
        this.modePaiement = modePaiement;
    }

    public Long getCommandeId() { return commandeId; }
    public void setCommandeId(Long commandeId) { this.commandeId = commandeId; }
    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
}
