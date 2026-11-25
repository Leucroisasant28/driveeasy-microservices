package tn.sesame.driveeasy.location.dto;

import java.math.BigDecimal;

public class SimulationResponse {
    private long nbJours;
    private BigDecimal prixJournalier;
    private BigDecimal montantBrut;
    private BigDecimal tauxRemise;
    private BigDecimal montantRemise;
    private BigDecimal montantTotalEstime;
    private String categorieClient;

    public SimulationResponse() {
    }

    public SimulationResponse(long nbJours, BigDecimal prixJournalier, BigDecimal montantBrut,
                              BigDecimal tauxRemise, BigDecimal montantRemise,
                              BigDecimal montantTotalEstime, String categorieClient) {
        this.nbJours = nbJours;
        this.prixJournalier = prixJournalier;
        this.montantBrut = montantBrut;
        this.tauxRemise = tauxRemise;
        this.montantRemise = montantRemise;
        this.montantTotalEstime = montantTotalEstime;
        this.categorieClient = categorieClient;
    }

    public long getNbJours() {
        return nbJours;
    }

    public void setNbJours(long nbJours) {
        this.nbJours = nbJours;
    }

    public BigDecimal getPrixJournalier() {
        return prixJournalier;
    }

    public void setPrixJournalier(BigDecimal prixJournalier) {
        this.prixJournalier = prixJournalier;
    }

    public BigDecimal getMontantBrut() {
        return montantBrut;
    }

    public void setMontantBrut(BigDecimal montantBrut) {
        this.montantBrut = montantBrut;
    }

    public BigDecimal getTauxRemise() {
        return tauxRemise;
    }

    public void setTauxRemise(BigDecimal tauxRemise) {
        this.tauxRemise = tauxRemise;
    }

    public BigDecimal getMontantRemise() {
        return montantRemise;
    }

    public void setMontantRemise(BigDecimal montantRemise) {
        this.montantRemise = montantRemise;
    }

    public BigDecimal getMontantTotalEstime() {
        return montantTotalEstime;
    }

    public void setMontantTotalEstime(BigDecimal montantTotalEstime) {
        this.montantTotalEstime = montantTotalEstime;
    }

    public String getCategorieClient() {
        return categorieClient;
    }

    public void setCategorieClient(String categorieClient) {
        this.categorieClient = categorieClient;
    }
}
