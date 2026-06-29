package sn.ism.badwallet_api.wallet.service;

import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
import sn.ism.badwallet_api.wallet.data.entity.WalletTransaction;
import sn.ism.badwallet_api.wallet.data.enums.TypeTransaction;
import sn.ism.badwallet_api.wallet.dto.DepositRequestDTO;
import sn.ism.badwallet_api.wallet.dto.WithdrawRequestDTO;
import sn.ism.badwallet_api.wallet.dto.TransferRequestDTO;
import sn.ism.badwallet_api.wallet.dto.PaymentRequestDTO;
import sn.ism.badwallet_api.wallet.dto.PaymentFacturesRequestDTO;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import sn.ism.badwallet_api.wallet.repository.WalletTransactionRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sn.ism.badwallet_api.wallet.data.entity.Wallet;
import sn.ism.badwallet_api.wallet.dto.WalletDTO;
import sn.ism.badwallet_api.wallet.repository.WalletRepository;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final RestTemplate restTemplate;

    public WalletService(WalletRepository walletRepository, WalletTransactionRepository walletTransactionRepository, RestTemplate restTemplate) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.restTemplate = restTemplate;
    }

    public Wallet createWallet(WalletDTO dto) {
        Wallet wallet = new Wallet();
        wallet.setPhoneNumber(dto.getPhoneNumber());
        wallet.setEmail(dto.getEmail());
        wallet.setInitialBalance(dto.getInitialBalance());
        wallet.setCurrentBalance(dto.getInitialBalance());
        wallet.setCode(dto.getCode());
        wallet.setCurrency(dto.getCurrency());
        return walletRepository.save(wallet);
    }

    public Page<Wallet> getAllWallets(Pageable pageable) {
        return walletRepository.findAll(pageable);
    }

    public Optional<Wallet> getWalletByPhoneNumber(String phoneNumber) {
        return walletRepository.findByPhoneNumber(phoneNumber);
    }

    public List<WalletTransaction> getTransactionsByPhoneNumber(String phoneNumber) {
        return walletTransactionRepository.findByWallet_PhoneNumber(phoneNumber);
    }

    @Transactional
    public Wallet deposit(Long walletId, DepositRequestDTO dto) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé pour l'ID : " + walletId));
        
        wallet.setCurrentBalance(wallet.getCurrentBalance() + dto.getAmount());
        wallet = walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TypeTransaction.DEPOSIT);
        transaction.setAmount(dto.getAmount());
        transaction.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(transaction);

        return wallet;
    }

    @Transactional
    public Wallet withdraw(WithdrawRequestDTO dto) {
        Wallet wallet = walletRepository.findByPhoneNumber(dto.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé pour le numéro : " + dto.getPhoneNumber()));

        double fees = Math.min(dto.getAmount() * 0.01, 5000.0);
        double totalDeduction = dto.getAmount() + fees;

        if (wallet.getCurrentBalance() < totalDeduction) {
            throw new RuntimeException("Solde insuffisant pour le retrait (Frais inclus: " + fees + ")");
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance() - totalDeduction);
        wallet = walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TypeTransaction.WITHDRAWAL);
        transaction.setAmount(dto.getAmount());
        transaction.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(transaction);

        return wallet;
    }

    @Transactional
    public void transfer(TransferRequestDTO dto) {
        Wallet sender = walletRepository.findByPhoneNumber(dto.getSenderPhone())
                .orElseThrow(() -> new RuntimeException("Expéditeur introuvable : " + dto.getSenderPhone()));

        Wallet receiver = walletRepository.findByPhoneNumber(dto.getReceiverPhone())
                .orElseThrow(() -> new RuntimeException("Destinataire introuvable : " + dto.getReceiverPhone()));

        if (sender.getCurrentBalance() < dto.getAmount()) {
            throw new RuntimeException("Solde insuffisant pour le transfert");
        }

        sender.setCurrentBalance(sender.getCurrentBalance() - dto.getAmount());
        walletRepository.save(sender);

        WalletTransaction senderTx = new WalletTransaction();
        senderTx.setWallet(sender);
        senderTx.setType(TypeTransaction.TRANSFER);
        senderTx.setAmount(dto.getAmount());
        senderTx.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(senderTx);

        receiver.setCurrentBalance(receiver.getCurrentBalance() + dto.getAmount());
        walletRepository.save(receiver);

        WalletTransaction receiverTx = new WalletTransaction();
        receiverTx.setWallet(receiver);
        receiverTx.setType(TypeTransaction.TRANSFER);
        receiverTx.setAmount(dto.getAmount());
        receiverTx.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(receiverTx);
    }

    @Transactional
    public void payInvoice(PaymentRequestDTO dto) {
        Wallet wallet = walletRepository.findByPhoneNumber(dto.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable : " + dto.getPhoneNumber()));

        if (wallet.getCurrentBalance() < dto.getAmount()) {
            throw new RuntimeException("Solde insuffisant pour payer la facture");
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance() - dto.getAmount());
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TypeTransaction.PAYMENT);
        transaction.setAmount(dto.getAmount());
        transaction.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(transaction);

        String paymentUrl = "http://localhost:8081/api/external-payments";
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(paymentUrl, dto, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Erreur lors de la validation par le service externe");
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de joindre le service de paiement externe: " + e.getMessage());
        }
    }

    @Transactional
    public void paySpecificFactures(PaymentFacturesRequestDTO dto) {
        Wallet wallet = walletRepository.findByPhoneNumber(dto.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable : " + dto.getPhoneNumber()));

        String calculateUrl = "http://localhost:8081/api/external-payments/factures/calculate";
        java.util.Map<String, Object> requestBody = new java.util.HashMap<>();
        requestBody.put("factureReferences", dto.getFactureReferences());

        double totalAmount = 0.0;
        try {
            ResponseEntity<Double> calcResponse = restTemplate.postForEntity(calculateUrl, requestBody, Double.class);
            if (calcResponse.getStatusCode().is2xxSuccessful() && calcResponse.getBody() != null) {
                totalAmount = calcResponse.getBody();
            } else {
                throw new RuntimeException("Erreur de calcul du montant des factures");
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de joindre le service de paiement pour le calcul : " + e.getMessage());
        }

        if (wallet.getCurrentBalance() < totalAmount) {
            throw new RuntimeException("Solde insuffisant pour payer ces factures. Montant requis : " + totalAmount);
        }
        wallet.setCurrentBalance(wallet.getCurrentBalance() - totalAmount);
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TypeTransaction.PAYMENT);
        transaction.setAmount(totalAmount);
        transaction.setEventDate(LocalDateTime.now());
        walletTransactionRepository.save(transaction);

        String payUrl = "http://localhost:8081/api/external-payments/factures/pay";
        try {
            ResponseEntity<String> payResponse = restTemplate.postForEntity(payUrl, requestBody, String.class);
            if (!payResponse.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Erreur lors de la validation finale des factures par le service externe");
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible de valider le paiement final : " + e.getMessage());
        }
    }

}
