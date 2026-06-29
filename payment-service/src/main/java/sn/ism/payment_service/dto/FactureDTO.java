package sn.ism.payment_service.dto;

import java.util.List;

public class FactureDTO {
    private List<String> factureReferences;

    public List<String> getFactureReferences() {
        return factureReferences;
    }

    public void setFactureReferences(List<String> factureReferences) {
        this.factureReferences = factureReferences;
    }
}
