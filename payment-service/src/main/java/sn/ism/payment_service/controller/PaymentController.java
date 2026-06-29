package sn.ism.payment_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/external-payments")
public class PaymentController {

    @PostMapping
    public ResponseEntity<String> processPayment(@RequestBody Map<String, Object> paymentData) {
        System.out.println("Paiement reçu via payment-service : " + paymentData);
        return ResponseEntity.ok("Paiement externe validé avec succès.");
    }
}
