package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;
import sn.ism.badwallet_api.wallet.data.enums.ServicePaymentName;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@Data
public class PaymentFacturesRequestDTO {
    private String phoneNumber;
    
    @JsonProperty("serviceName")
    private ServicePaymentName servicePaymentName;
    
    private List<String> factureReferences;
}
