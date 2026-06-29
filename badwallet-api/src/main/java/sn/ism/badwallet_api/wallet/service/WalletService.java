package sn.ism.badwallet_api.wallet.service;

import org.springframework.stereotype.Service;
import sn.ism.badwallet_api.wallet.repository.WalletRepository;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }


}
