package sn.ism.badwallet_api.wallet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/external")
public class ExternalProxyController {

    private final RestTemplate restTemplate;

    public ExternalProxyController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/factures/{code}/current")
    public ResponseEntity<String> getUnpaidFacturesProxy(@PathVariable String code, @RequestParam(required = false) String unite) {
        String paymentServiceUrl = "http://localhost:8081/api/external-payments/factures/" + code + "/current";
        if (unite != null && !unite.isEmpty()) {
            paymentServiceUrl += "?unite=" + unite;
        }
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(paymentServiceUrl, String.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la connexion au service externe : " + e.getMessage());
        }
    }

    @GetMapping("/factures/{code}/periode")
    public ResponseEntity<String> getUnpaidFacturesByPeriodProxy(
            @PathVariable String code, 
            @RequestParam String debut, 
            @RequestParam String fin) {
        String paymentServiceUrl = "http://localhost:8081/api/external-payments/factures/" + code + "/periode?debut=" + debut + "&fin=" + fin;
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(paymentServiceUrl, String.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la connexion au service externe : " + e.getMessage());
        }
    }
}
