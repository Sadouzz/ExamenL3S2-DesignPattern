package sn.ism.badwallet_api.wallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.ism.badwallet_api.wallet.data.entity.WalletTransaction;
import java.util.List;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    List<WalletTransaction> findByWallet_PhoneNumber(String phoneNumber);
}
