package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;
import sn.ism.badwallet_api.wallet.data.enums.ServicePaymentName;

@Data
public class PaymentRequestDTO {
    private String phoneNumber;
    private ServicePaymentName servicePaymentName;
    private double amount;
}
