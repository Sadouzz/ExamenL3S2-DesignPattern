package sn.ism.badwallet_api.wallet.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import sn.ism.badwallet_api.wallet.data.enums.TypeTransaction;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
public class WalletTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;
    
    @Enumerated(EnumType.STRING)
    private TypeTransaction type; 
    private double amount;
    private LocalDateTime eventDate;
}
