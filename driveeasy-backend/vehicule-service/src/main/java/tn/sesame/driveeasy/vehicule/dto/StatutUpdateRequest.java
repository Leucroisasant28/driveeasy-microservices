package tn.sesame.driveeasy.vehicule.dto;

import jakarta.validation.constraints.NotNull;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;

public class StatutUpdateRequest {
    @NotNull(message = "Le statut est obligatoire")
    private StatutVehicule statut;

    public StatutUpdateRequest() {
    }

    public StatutUpdateRequest(StatutVehicule statut) {
        this.statut = statut;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }
}
