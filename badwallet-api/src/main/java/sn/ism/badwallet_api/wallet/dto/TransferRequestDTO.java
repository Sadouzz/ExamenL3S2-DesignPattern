package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;

@Data
public class TransferRequestDTO {
    private String senderPhone;
    private String receiverPhone;
    private double amount;
}
