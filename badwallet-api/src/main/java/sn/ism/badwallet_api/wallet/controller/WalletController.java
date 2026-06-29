package sn.ism.badwallet_api.wallet.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sn.ism.badwallet_api.wallet.data.entity.Wallet;
import sn.ism.badwallet_api.wallet.dto.WalletDTO;
import sn.ism.badwallet_api.wallet.dto.DepositRequestDTO;
import sn.ism.badwallet_api.wallet.dto.WithdrawRequestDTO;
import sn.ism.badwallet_api.wallet.dto.TransferRequestDTO;
import sn.ism.badwallet_api.wallet.dto.PaymentRequestDTO;
import sn.ism.badwallet_api.wallet.dto.PaymentFacturesRequestDTO;
import sn.ism.badwallet_api.wallet.data.entity.WalletTransaction;
import java.util.List;
import sn.ism.badwallet_api.wallet.service.DatabaseSeederService;
import sn.ism.badwallet_api.wallet.service.WalletService;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;
    private final DatabaseSeederService databaseSeederService;

    public WalletController(WalletService walletService, DatabaseSeederService databaseSeederService) {
        this.walletService = walletService;
        this.databaseSeederService = databaseSeederService;
    }

    @PostMapping("/seed")
    public ResponseEntity<String> seedDatabase(@RequestParam(defaultValue = "10") int numWallets,
                                               @RequestParam(defaultValue = "100") int eventsPerWallet) {
        databaseSeederService.seed(numWallets, eventsPerWallet);
        return ResponseEntity.ok("Seeding process started asynchronously.");
    }

    @PostMapping
    public ResponseEntity<Wallet> createWallet(@RequestBody WalletDTO walletDTO) {
        return ResponseEntity.ok(walletService.createWallet(walletDTO));
    }

    @GetMapping
    public ResponseEntity<Page<Wallet>> getWallets(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(walletService.getAllWallets(PageRequest.of(page, size)));
    }

    @GetMapping("/{phoneNumber}")
    public ResponseEntity<Wallet> getWalletByPhoneNumber(@PathVariable String phoneNumber) {
        if (phoneNumber.startsWith(" ")) {
            phoneNumber = "+" + phoneNumber.substring(1);
        }
        return walletService.getWalletByPhoneNumber(phoneNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{phoneNumber}/balance")
    public ResponseEntity<Double> getWalletBalance(@PathVariable String phoneNumber) {
        if (phoneNumber.startsWith(" ")) {
            phoneNumber = "+" + phoneNumber.substring(1);
        }
        return walletService.getWalletByPhoneNumber(phoneNumber)
                .map(wallet -> ResponseEntity.ok(wallet.getCurrentBalance()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{phoneNumber}/transactions")
    public ResponseEntity<List<WalletTransaction>> getTransactionsByPhoneNumber(@PathVariable String phoneNumber) {
        if (phoneNumber.startsWith(" ")) {
            phoneNumber = "+" + phoneNumber.substring(1);
        }
        List<WalletTransaction> transactions = walletService.getTransactionsByPhoneNumber(phoneNumber);
        if (transactions.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Wallet> deposit(@PathVariable Long id, @RequestBody DepositRequestDTO request) {
        try {
            return ResponseEntity.ok(walletService.deposit(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody WithdrawRequestDTO request) {
        try {
            return ResponseEntity.ok(walletService.withdraw(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequestDTO request) {
        try {
            walletService.transfer(request);
            return ResponseEntity.ok("Transfert effectué avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/pay")
    public ResponseEntity<?> payInvoice(@RequestBody PaymentRequestDTO request) {
        try {
            walletService.payInvoice(request);
            return ResponseEntity.ok("Facture payée avec succès via le service externe");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/pay-factures")
    public ResponseEntity<?> paySpecificFactures(@RequestBody PaymentFacturesRequestDTO request) {
        try {
            walletService.paySpecificFactures(request);
            return ResponseEntity.ok("Factures payées avec succès via le service externe");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
