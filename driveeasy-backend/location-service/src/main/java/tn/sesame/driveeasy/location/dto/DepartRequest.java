package tn.sesame.driveeasy.location.dto;

public class DepartRequest {
    private Integer kmDepart;

    public DepartRequest() {
    }

    public DepartRequest(Integer kmDepart) {
        this.kmDepart = kmDepart;
    }

    public Integer getKmDepart() {
        return kmDepart;
    }

    public void setKmDepart(Integer kmDepart) {
        this.kmDepart = kmDepart;
    }
}
