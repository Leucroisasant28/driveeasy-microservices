package tn.sesame.driveeasy.client.dto;

import jakarta.validation.constraints.NotNull;
import tn.sesame.driveeasy.client.model.CategorieClient;

public class CategorieUpdateRequest {
    @NotNull(message = "La catégorie est obligatoire")
    private CategorieClient categorie;

    public CategorieUpdateRequest() {
    }

    public CategorieUpdateRequest(CategorieClient categorie) {
        this.categorie = categorie;
    }

    public CategorieClient getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieClient categorie) {
        this.categorie = categorie;
    }
}
