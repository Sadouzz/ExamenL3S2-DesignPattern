package sn.ism.payment_service.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class FactureUnpaidDTO {
    private String reference;
    private double amount;
    private String serviceName;
    private LocalDate dueDate;

    public FactureUnpaidDTO(String reference, double amount, String serviceName, LocalDate dueDate) {
        this.reference = reference;
        this.amount = amount;
        this.serviceName = serviceName;
        this.dueDate = dueDate;
    }
}
