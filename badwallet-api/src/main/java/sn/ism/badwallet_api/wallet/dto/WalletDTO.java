package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;

@Data
public class WalletDTO {
    private String phoneNumber;
    private String email;
    private double initialBalance;
    private String code;
    private String currency;
}
