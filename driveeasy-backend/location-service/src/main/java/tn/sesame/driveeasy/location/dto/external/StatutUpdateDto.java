package tn.sesame.driveeasy.location.dto.external;

public class StatutUpdateDto {
    private String statut;

    public StatutUpdateDto() {
    }

    public StatutUpdateDto(String statut) {
        this.statut = statut;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
