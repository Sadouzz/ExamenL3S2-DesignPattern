package sn.ism.badwallet_api.wallet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sn.ism.badwallet_api.wallet.service.DatabaseSeederService;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final DatabaseSeederService databaseSeederService;

    public WalletController(DatabaseSeederService databaseSeederService) {
        this.databaseSeederService = databaseSeederService;
    }

    @PostMapping("/seed")
    public ResponseEntity<String> seedDatabase(@RequestParam(defaultValue = "10") int numWallets,
                                               @RequestParam(defaultValue = "100") int eventsPerWallet) {
        databaseSeederService.seed(numWallets, eventsPerWallet);
        return ResponseEntity.ok("Seeding process started asynchronously.");
    }

}
