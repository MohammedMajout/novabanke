package com.novabank.novabank.account.repository;

import com.novabank.novabank.account.entity.AccountMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountMovementRepository  extends JpaRepository<AccountMovement , Long> {
    Page<AccountMovement> findByAccountId(Long accountId, Pageable pageable);
}
