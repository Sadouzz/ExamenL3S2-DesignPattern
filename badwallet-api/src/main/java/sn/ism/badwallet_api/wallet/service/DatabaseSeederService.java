package sn.ism.badwallet_api.wallet.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import sn.ism.badwallet_api.wallet.data.entity.Wallet;
import sn.ism.badwallet_api.wallet.data.entity.WalletTransaction;
import sn.ism.badwallet_api.wallet.data.enums.TypeTransaction;
import sn.ism.badwallet_api.wallet.repository.WalletRepository;
import sn.ism.badwallet_api.wallet.repository.WalletTransactionRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class DatabaseSeederService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public DatabaseSeederService(WalletRepository walletRepository, WalletTransactionRepository walletTransactionRepository) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Async
    public CompletableFuture<Void> seed(int numWallets, int eventsPerWallet) {
        System.out.println("Seed en cours...");
        for (int i = 0; i < numWallets; i++) {
            Wallet wallet = new Wallet();
            wallet.setPhoneNumber("+221" + (700000000 + (long) (Math.random() * 99999999)));
            wallet.setEmail("user" + i + "@example.com");
            wallet.setInitialBalance(10000);
            wallet.setCurrentBalance(10000);
            wallet.setCode("WLT-SEED" + UUID.randomUUID().toString().substring(0, 8));
            wallet.setCurrency("XOF");

            Wallet savedWallet = walletRepository.save(wallet);

            List<WalletTransaction> events = new ArrayList<>();
            for (int j = 0; j < eventsPerWallet; j++) {
                WalletTransaction event = new WalletTransaction();
                event.setWallet(savedWallet);
                event.setType(Math.random() > 0.5 ? TypeTransaction.DEPOSIT : TypeTransaction.WITHDRAWAL);
                event.setAmount(Math.random() * 5000);
                event.setEventDate(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
                events.add(event);

                if (event.getType() == TypeTransaction.DEPOSIT) {
                    savedWallet.setCurrentBalance(savedWallet.getCurrentBalance() + event.getAmount());
                } else {
                    savedWallet.setCurrentBalance(savedWallet.getCurrentBalance() - event.getAmount());
                }
            }
            walletTransactionRepository.saveAll(events);
            walletRepository.save(savedWallet);
        }
        System.out.println("Seeding complété!");
        return CompletableFuture.completedFuture(null);
    }
}
