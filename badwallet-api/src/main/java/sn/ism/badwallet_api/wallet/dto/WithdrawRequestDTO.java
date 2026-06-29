package sn.ism.badwallet_api.wallet.dto;

import lombok.Data;

@Data
public class WithdrawRequestDTO {
    private String phoneNumber;
    private double amount;
}
