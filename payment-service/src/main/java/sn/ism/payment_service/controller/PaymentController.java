package sn.ism.payment_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.List;
import sn.ism.payment_service.dto.FactureDTO;

@RestController
@RequestMapping("/api/external-payments")
public class PaymentController {

    @PostMapping
    public ResponseEntity<String> processPayment(@RequestBody Map<String, Object> paymentData) {
        System.out.println("Paiement reçu via payment-service : " + paymentData);
        return ResponseEntity.ok("Paiement externe validé avec succès.");
    }

    @PostMapping("/factures/calculate")
    public ResponseEntity<Double> calculateFactures(@RequestBody FactureDTO factureDTO) {
        List<String> references = factureDTO.getFactureReferences();
        if (references == null || references.isEmpty()) {
            return ResponseEntity.badRequest().body(0.0);
        }
        double totalAmount = references.size() * 5000.0;
        return ResponseEntity.ok(totalAmount);
    }

    @PostMapping("/factures/pay")
    public ResponseEntity<String> payFactures(@RequestBody FactureDTO factureDTO) {
        System.out.println("Factures payées : " + factureDTO.getFactureReferences());
        return ResponseEntity.ok("Les factures ont été marquées comme payées.");
    }
}
