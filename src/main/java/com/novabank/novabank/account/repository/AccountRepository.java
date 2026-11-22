package com.novabank.novabank.account.repository;

import com.novabank.novabank.account.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByCustomerIdOrderByIdAsc(Long customerId);

    boolean existsByCustomerId(Long customerId);

    boolean existsByIdAndCustomerId(Long id, Long customerId);

    /** SELECT ... FOR UPDATE : verrouille la ligne jusqu'à la fin de la transaction. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    @Query(value = "SELECT SEQ_ACCOUNT_NUMBER.NEXTVAL FROM DUAL", nativeQuery = true)
    BigDecimal nextAccountNumberSequence();
}
