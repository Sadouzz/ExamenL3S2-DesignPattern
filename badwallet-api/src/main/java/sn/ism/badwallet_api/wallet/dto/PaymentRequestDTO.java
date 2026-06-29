package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;
import sn.ism.badwallet_api.wallet.data.enums.ServicePaymentName;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class PaymentRequestDTO {
    private String phoneNumber;
    @JsonProperty("serviceName")
    private ServicePaymentName servicePaymentName;
    private double amount;
}
