package tn.sesame.driveeasy.location.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class RetourRequest {
    @NotNull(message = "Le kilométrage au retour est obligatoire")
    private Integer kmRetour;

    private LocalDate dateRetour;

    public RetourRequest() {
    }

    public RetourRequest(Integer kmRetour, LocalDate dateRetour) {
        this.kmRetour = kmRetour;
        this.dateRetour = dateRetour;
    }

    public Integer getKmRetour() {
        return kmRetour;
    }

    public void setKmRetour(Integer kmRetour) {
        this.kmRetour = kmRetour;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(LocalDate dateRetour) {
        this.dateRetour = dateRetour;
    }
}
