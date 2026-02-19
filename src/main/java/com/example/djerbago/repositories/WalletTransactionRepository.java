package com.example.djerbago.repositories;

import com.example.djerbago.entities.WalletTransaction;
import com.example.djerbago.entities.enumirations.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    Page<WalletTransaction> findByWalletWalletId(Long walletId, Pageable pageable);

    @Query("SELECT SUM(wt.amount) FROM WalletTransaction wt WHERE wt.type = :type")
    BigDecimal sumAmountByType(@Param("type") TransactionType type);

    @Query("SELECT wt FROM WalletTransaction wt ORDER BY wt.createdAt DESC")
    Page<WalletTransaction> findAllOrderByCreatedAtDesc(Pageable pageable);
}
