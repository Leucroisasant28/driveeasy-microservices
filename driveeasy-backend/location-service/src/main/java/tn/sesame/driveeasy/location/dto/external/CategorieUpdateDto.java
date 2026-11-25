package tn.sesame.driveeasy.location.dto.external;

public class CategorieUpdateDto {
    private String categorie;

    public CategorieUpdateDto() {
    }

    public CategorieUpdateDto(String categorie) {
        this.categorie = categorie;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }
}
