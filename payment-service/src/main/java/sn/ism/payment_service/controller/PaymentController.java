package sn.ism.payment_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;
import java.util.List;
import sn.ism.payment_service.dto.FactureDTO;
import sn.ism.payment_service.dto.FactureUnpaidDTO;
import org.springframework.web.bind.annotation.RequestParam;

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

    @GetMapping("/factures/{walletCode}/current")
    public ResponseEntity<List<FactureUnpaidDTO>> getUnpaidFactures(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        System.out.println("Demande de factures impayées pour le wallet : " + walletCode + (unite != null ? " filtré par : " + unite : ""));
        List<FactureUnpaidDTO> factures = java.util.Arrays.asList(
            new FactureUnpaidDTO("FAC-ISM-3-1", 5000.0, "ISM", java.time.LocalDate.now().plusDays(10)),
            new FactureUnpaidDTO("FAC-WOYAFAL-9", 12500.0, "WOYAFAL", java.time.LocalDate.now().plusDays(15))
        );
        
        if (unite != null && !unite.isEmpty()) {
            factures = factures.stream()
                .filter(f -> f.getServiceName().equalsIgnoreCase(unite))
                .collect(java.util.stream.Collectors.toList());
        }
        
        return ResponseEntity.ok(factures);
    }

    @GetMapping("/factures/{walletCode}/periode")
    public ResponseEntity<List<FactureUnpaidDTO>> getUnpaidFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam String debut,
            @RequestParam String fin) {
        System.out.println("Demande de factures impayées pour le wallet : " + walletCode + " sur la période : " + debut + " à " + fin);
        java.time.LocalDate startDate = java.time.LocalDate.parse(debut);
        java.time.LocalDate endDate = java.time.LocalDate.parse(fin);

        List<FactureUnpaidDTO> factures = java.util.Arrays.asList(
            new FactureUnpaidDTO("FAC-ISM-4", 15000.0, "ISM", startDate.plusDays(5)),
            new FactureUnpaidDTO("FAC-WOYAFAL-10", 8000.0, "WOYAFAL", endDate.minusDays(2))
        );
        
        return ResponseEntity.ok(factures);
    }
}
