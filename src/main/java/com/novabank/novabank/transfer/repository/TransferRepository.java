package com.novabank.novabank.transfer.repository;

import com.novabank.novabank.transfer.entity.Transfer;
import com.novabank.novabank.transfer.entity.TransferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer , Long> {
    Optional<Transfer> findByFromCustomerIdAndIdempotencyKey(Long fromCustomerId, String idempotencyKey);

    Page<Transfer> findByFromCustomerId(Long fromCustomerId, Pageable pageable);

    Page<Transfer> findByStatus(TransferStatus status, Pageable pageable);

    long countByFromAccountIdAndCreatedAtAfter(Long fromAccountId, LocalDateTime since);

    /** Renvoie null s'il n'y a aucun virement : le service gère ce cas. */
    @Query("select sum(t.amount) from Transfer t "
            + "where t.fromCustomerId = :customerId and t.createdAt >= :since and t.status in :statuses")
    BigDecimal sumAmountSince(@Param("customerId") Long customerId,
                              @Param("since") LocalDateTime since,
                              @Param("statuses") Collection<TransferStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transfer t where t.id = :id")
    Optional<Transfer> findByIdForUpdate(@Param("id") Long id);
}
