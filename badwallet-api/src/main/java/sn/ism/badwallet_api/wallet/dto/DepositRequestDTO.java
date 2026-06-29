package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;
import sn.ism.badwallet_api.wallet.data.enums.DepotPaymentMethod;

@Data
public class DepositRequestDTO {
    private double amount;
    private DepotPaymentMethod paymentMethod;
}
